package mx.ift.sns.negocio.port;

import java.io.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;

import mx.ift.sns.modelo.port.NumeroCancelado;

import mx.ift.sns.negocio.port.modelo.ResultadoParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

/**
 * Parser XML del fichero Numeros Deleted.
 */
public class NumerosDeletedXmlParser extends DefaultHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(NumerosDeletedXmlParser.class);
    private BufferedWriter writer;
    private NumeroCancelado currentNumero;
    private StringBuilder currentValue = new StringBuilder();

    private int totalDeclarados = 0;
    private int totalGenerados = 0;
    private int invalidosXml = 0;

    // === Constructor vacío (legacy, usado en ParseTest) ===
    public NumerosDeletedXmlParser() {
        // writer se inicializará en parse(File outFile,...)
    }

    // === Constructor nuevo (refactor, usado en flujo actual) ===
    public NumerosDeletedXmlParser(Writer writer) {
        this.writer = new BufferedWriter(writer);
    }

    // Setter opcional
    public void setWriter(Writer writer) {
        this.writer = new BufferedWriter(writer);
    }

    // === Método parse (nuevo, recibe File directamente) ===
    public void parse(String xmlPath, File outFile, ResultadoParser res) throws Exception {
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();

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
            currentNumero = new NumeroCancelado();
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

            } else if ("FolioID".equalsIgnoreCase(qName)) {
                // En Cancelados NO existe este campo en la tabla.
                // Se ignora para no romper el CSV.
                LOGGER.debug("FolioID ignorado en Cancelados: {}", value);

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
                if (value != null && !value.isEmpty()) {
                    currentNumero.setDida(toBigDecimal(value));
                } else {
                    currentNumero.setDida(null); // opcional
                }

            } else if ("DCR".equalsIgnoreCase(qName)) {
                if (value != null && !value.isEmpty()) {
                    currentNumero.setDcr(toBigDecimal(value));
                } else {
                    currentNumero.setDcr(null); // opcional
                }

            } else if ("AssigneeIDA".equalsIgnoreCase(qName)) {
                currentNumero.setAssigneeIda(toBigDecimal(value));

            } else if ("AssigneeCR".equalsIgnoreCase(qName)) {
                currentNumero.setAssigneeCr(toBigDecimal(value));

            } else if ("ActionDate".equalsIgnoreCase(qName)) {
                // Guardar siempre el valor crudo, sea válido o no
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
            }
            else if ("PortData".equalsIgnoreCase(qName)) {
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
                    //LOGGER.warn("Registro Cancelado inválido descartado: {}", currentNumero);
                }
                currentNumero = null;

            } else if ("NumberRanges".equalsIgnoreCase(qName) || "NumberRange".equalsIgnoreCase(qName)) {
                // ignoramos contenedores vacíos
            } else {
                // ignorar silenciosamente otras etiquetas ya validadas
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
            //LOGGER.warn("Valor no numérico para campo BigDecimal en Cancelados: '{}'", value);
        }
        return null;
    }

    /**
     * Valida únicamente que el bloque <PortData> tenga estructura mínima,
     * sin exigir que los campos obligatorios tengan contenido.
     *
     * Los vacíos se escribirán en el CSV como "", y se marcarán después
     * en mapRowANumeroCancelado con el motivo específico.
     */
    private boolean isRegistroValido(NumeroCancelado nc) {
        return nc != null
                // Etiquetas obligatorias de texto: deben existir, aunque estén vacías
                && nc.getPortId()       != null
                && nc.getPortType()     != null
                && nc.getAction()       != null
                && nc.getNumberFrom()   != null
                && nc.getNumberTo()     != null
                && nc.getIsMpp()        != null
                // Fecha: basta con que la etiqueta exista (contenido vacío se maneja en CSV)
                && nc.getRawActionDate() != null;
        // Nota: NO validamos RIDA, RCR, AssigneeIDA ni AssigneeCR aquí.
        // Si vienen vacíos o inválidos, se registran como error en la fase CSV.
    }

    private String toCsvRow(NumeroCancelado n) {
        String[] cols = new String[13];
        cols[0]  = safe(n.getPortId());
        cols[1]  = safe(n.getPortType());
        cols[2]  = safe(n.getAction());
        cols[3]  = safe(n.getNumberFrom());
        cols[4]  = safe(n.getNumberTo());
        cols[5]  = safe(n.getIsMpp());
        cols[6]  = safeNumber(n.getRida());
        cols[7]  = safeNumber(n.getRcr());
        cols[8]  = safeNumber(n.getDida());
        cols[9]  = safeNumber(n.getDcr());
        cols[10] = safe(n.getRawActionDate());   // crudo del XML
        cols[11] = safeNumber(n.getAssigneeIda());
        cols[12] = safeNumber(n.getAssigneeCr());

        return String.join("|", cols);
    }


    private String safe(Object value) {
        return (value == null) ? "" : value.toString().trim();
    }

    private String safeNumber(Object value) {
        try {
            return (value == null) ? "" : new BigDecimal(value.toString()).toPlainString();
        } catch (Exception e) {
            //LOGGER.warn("Valor no numérico encontrado en Cancelados: {}", value);
            return "";
        }
    }

    private String formatDate(java.util.Date date) {
        if (date == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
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

