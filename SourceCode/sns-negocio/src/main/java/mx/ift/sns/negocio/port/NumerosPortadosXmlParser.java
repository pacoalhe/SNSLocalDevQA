package mx.ift.sns.negocio.port;

import java.io.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import mx.ift.sns.modelo.port.NumeroPortado;

import mx.ift.sns.negocio.port.modelo.ResultadoParser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/**
 * Parser XML del fichero Numeros Ported.
 */
public class NumerosPortadosXmlParser extends DefaultHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(NumerosPortadosXmlParser.class);

    private BufferedWriter writer;
    private NumeroPortado currentNumero;
    private StringBuilder currentValue = new StringBuilder();

    private int totalDeclarados = 0;
    private int totalGenerados = 0;
    private int invalidosXml = 0;

    // === Constructor vacío (legacy) ===
    public NumerosPortadosXmlParser() {
        // writer se inicializará en parse(File outFile,...)
    }

    // === Constructor nuevo (refactor) ===
    public NumerosPortadosXmlParser(Writer writer) {
        this.writer = new BufferedWriter(writer);
    }

    // Setter opcional
    public void setWriter(Writer writer) {
        this.writer = new BufferedWriter(writer);
    }

    // === Método parse (soporta legacy y refactor) ===
    public void parse(String xmlPath, File outFile, ResultadoParser res) throws Exception {
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();

        // Si se usó constructor vacío, inicializamos aquí el writer
        if (this.writer == null && outFile != null) {
            this.writer = new BufferedWriter(new FileWriter(outFile));
        }

        saxParser.parse(xmlPath, this);

        if (this.writer != null) {
            this.writer.flush();
            this.writer.close();
        }

    }

    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) {
        currentValue.setLength(0);
        if ("PortData".equalsIgnoreCase(qName)) {
            currentNumero = new NumeroPortado();
            totalDeclarados++;
        }
    }

    @Override
    public void characters(char[] ch, int start, int length) {
        currentValue.append(ch, start, length);
    }

    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        String value = currentValue.toString().trim();

        if (currentNumero != null) {

            if ("PortID".equalsIgnoreCase(qName)) {
                currentNumero.setPortId(value);

            } else if ("PortType".equalsIgnoreCase(qName)) {
                currentNumero.setPortType(value);

            } else if ("Action".equalsIgnoreCase(qName)) {
                currentNumero.setAction(value);

            } else if ("NumberFrom".equalsIgnoreCase(qName)) {
                currentNumero.setNumberFrom(value);

            } else if ("NumberTo".equalsIgnoreCase(qName)) {
                currentNumero.setNumberTo(value);

            } else if ("isMPP".equalsIgnoreCase(qName)) {
                currentNumero.setIsMpp(value);

            } else if ("RIDA".equalsIgnoreCase(qName)) {
                currentNumero.setRida(toBigDecimal(value));

            } else if ("RCR".equalsIgnoreCase(qName)) {
                currentNumero.setRcr(toBigDecimal(value));

            } else if ("DIDA".equalsIgnoreCase(qName)) {
                currentNumero.setDida(toBigDecimal(value));

            } else if ("DCR".equalsIgnoreCase(qName)) {
                currentNumero.setDcr(toBigDecimal(value));

            } else if ("ActionDate".equalsIgnoreCase(qName)) {
                // Guardar siempre el valor crudo del XML
                currentNumero.setRawActionDate(value);

                // Intentar parsear solo si son exactamente 14 dígitos
                try {
                    if (value != null && value.matches("^\\d{14}$")) {
                        String formatted = value.replaceFirst(
                                "(\\d{4})(\\d{2})(\\d{2})(\\d{2})(\\d{2})(\\d{2})",
                                "$1-$2-$3 $4:$5:$6"
                        );
                        Timestamp ts = Timestamp.valueOf(formatted);
                        currentNumero.setActionDate(ts);
                    } else {
                        currentNumero.setActionDate((Timestamp) null);
                    }
                } catch (Exception e) {
                    currentNumero.setActionDate((Timestamp) null);
                }
            } else if ("PortData".equalsIgnoreCase(qName)) {
                if (isRegistroValido(currentNumero)) {
                    try {
                        if (writer != null) {
                            writer.write(toCsvRow(currentNumero));
                            writer.newLine();
                        }
                        totalGenerados++;
                    } catch (IOException e) {
                        throw new SAXException("Error escribiendo fila CSV", e);
                    }
                } else {
                    invalidosXml++;
                    LOGGER.warn("Registro Portado inválido descartado: {}", currentNumero);
                }
                currentNumero = null;

            } else {
                //String msg = "Etiqueta XML inesperada encontrada: <" + qName + "> con valor='" + value + "'";
                //LOGGER.warn(msg);
                //if (registrosInvalidosGlobal != null) registrosInvalidosGlobal.add(msg);
            }
        }
    }

    // Conversión segura
    private BigDecimal toBigDecimal(String value) {
        try {
            if (value != null && !value.isEmpty()) {
                return new BigDecimal(value);
            }
        } catch (NumberFormatException e) {
            LOGGER.warn("Valor no numérico para campo BigDecimal en Portados: '{}'", value);
        }
        return null;
    }

    /**
     * Valida únicamente que el bloque <PortData> de portados tenga estructura mínima,
     * sin exigir que los campos obligatorios tengan contenido.
     *
     * Los vacíos se escribirán en el CSV como "", y se marcarán después
     * en mapeaRowANumeroPortado con el motivo específico.
     */
    private boolean isRegistroValido(NumeroPortado np) {
        return np != null
                // Etiquetas obligatorias de texto: deben existir, aunque estén vacías
                && np.getPortId()      != null
                && np.getPortType()    != null
                && np.getAction()      != null
                && np.getNumberFrom()  != null
                && np.getNumberTo()    != null
                && np.getIsMpp()       != null
                // Fecha: basta con que la etiqueta exista (contenido vacío se maneja en CSV)
                && np.getRawActionDate() != null;
        // Nota: NO validamos RIDA, RCR, DIDA, DCR aquí.
        // Si vienen vacíos o inválidos, se registran como error en la fase CSV.
    }

    private String toCsvRow(NumeroPortado np) {
        String[] cols = new String[11];
        cols[0]  = safe(np.getPortId());
        cols[1]  = safe(np.getPortType());
        cols[2]  = safe(np.getAction());
        cols[3]  = safe(np.getNumberFrom());
        cols[4]  = safe(np.getNumberTo());
        cols[5]  = safe(np.getIsMpp());
        cols[6]  = safeBD(np.getRida());
        cols[7]  = safeBD(np.getRcr());
        cols[8]  = safeBD(np.getDida());
        cols[9]  = safeBD(np.getDcr());
        cols[10] = safe(np.getRawActionDate()); // siempre crudo del XML

        return String.join("|", cols);

    }


    private String safe(String v) {
        return v != null ? v : "";
    }

    private String safeBD(BigDecimal v) {
        return v != null ? v.toString() : "";
    }

    private String safeDate(Timestamp ts) {
        if (ts != null) {
            return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(ts);
        }
        return "";
    }

    private List<String> registrosInvalidosGlobal;

    public void setRegistrosInvalidosGlobal(List<String> registrosInvalidosGlobal) {
        this.registrosInvalidosGlobal = registrosInvalidosGlobal;
    }

    // === Getters para validación externa ===
    public int getTotalDeclarados() { return totalDeclarados; }
    public int getTotalGenerados() { return totalGenerados; }
    public int getInvalidosXml() { return invalidosXml; }

}
