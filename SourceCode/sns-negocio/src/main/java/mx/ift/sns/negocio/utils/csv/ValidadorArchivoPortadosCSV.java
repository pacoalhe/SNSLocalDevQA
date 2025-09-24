package mx.ift.sns.negocio.utils.csv;

import java.io.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;


import mx.ift.sns.modelo.port.NumeroPortado;
import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.ng.model.ResultadoValidacionArrendamiento;
import mx.ift.sns.negocio.ng.model.ResultadoValidacionCSV;
import mx.ift.sns.negocio.port.PortadosDAO;
import mx.ift.sns.negocio.port.ProcesarRegistrosCancelados;
import mx.ift.sns.negocio.port.ProcesarRegistrosPortados;
import mx.ift.sns.utils.date.FechasUtils;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.opencsv.CSVReader;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

/**
 * Validador de archivos csv.
 */

@Stateless
public class ValidadorArchivoPortadosCSV {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ValidadorArchivoPortadosCSV.class);

    public ValidadorArchivoPortadosCSV() {
        // Constructor vacío requerido por EJB
    }

    final int BATCH_SIZE = 5000;

    @EJB
    private PortadosDAO portadosDAO;

    /** Servicio configuracion. */
    @EJB
    private IParametrosService paramService;

    /** Delimitador del fichero CSV. */
    private static final char DELIMITADOR = ',';

    /** Lector de ficheros en formato CSV. */
    private CSVReader cvsReader = null;

    /** Resultado de la validacion. */
    private ResultadoValidacionCSV res = new ResultadoValidacionCSV();

    /** Indica si se ha encontrado un error. */
    private boolean hayError = false;

    /** Indica si se ha de terminar la lectura de las filas. */
    private boolean terminar = false;

    /** Numero total de filas del archivo, sin la cabecera. */
    private int totalFilas = 0;

    @EJB
    private ProcesarRegistrosPortados procesadorPortados;

    /**
     * Comprueba la cabecera del fichero.
     * @param headers cabeceras
     * @return true si es correcto, false eoc
     * @throws IOException error leyendo
     */
    public boolean checkHeader(String[] headers) throws IOException {

        return true;
    }

    /**
     * Valida una fila del archivo.
     * @param valores d
     */
    public void checkFila(String[] valores) {

    }

    /**
     * Valida el fichero de rangos de numeracion del pst arrendador.
     * @param fileName nombre del archivo
     * @return res resultado de la validacion
     * @throws Exception error
     */

    public ResultadoValidacionCSV validar(String fileName) throws Exception {
        LOGGER.info("fichero {}", fileName);

        ResultadoValidacionCSV res = new ResultadoValidacionCSV();
        int totalFilas = 0;
        int failCount = 0;

        String actionDateLote = null;
        String timestampOriginal = null;

        List<String> registrosInvalidos = new ArrayList<String>();
        List<NumeroPortado> loteTotal = new ArrayList<NumeroPortado>();

        // Intentar obtener timestamp SOLO si es XML
        if (fileName != null && fileName.toLowerCase().endsWith(".xml")) {
            try {
                timestampOriginal = obtenerTimestampDeXml(fileName);
            } catch (Exception e) {
                LOGGER.warn("No se pudo obtener timestamp del XML original: {}", e.getMessage());
            }
        }
        if (timestampOriginal == null) {
            timestampOriginal = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        }

        if (StringUtils.isEmpty(fileName)) {
            LOGGER.debug("nombre fichero vacio");
            res.setError(ResultadoValidacionArrendamiento.ERROR_FICHERO);
            return res;
        }

        File f1 = new File(fileName);
        if (!f1.exists()) {
            LOGGER.debug("fichero no existe");
            res.setError(ResultadoValidacionArrendamiento.ERROR_FICHERO);
            return res;
        }

        CSVReader cvsReader = null;
        try (FileReader freader = new FileReader(fileName)) {
            res.setError(ResultadoValidacionArrendamiento.VALIDACION_OK);
            //cvsReader = new CSVReader(freader, DELIMITADOR, '"', 1);
            cvsReader = new CSVReader(freader, '|', '"', 0);

            List<String[]> allRows = cvsReader.readAll();
            LOGGER.debug("--------------------------- tamaño del fichero csvportados {}", allRows.size());

            if (!allRows.isEmpty()) {
                LOGGER.info("<-- Inicia el recorrido del csv {}", FechasUtils.getActualDate());

                // Paso 0: armar lote ORIGEN
                for (String[] row : allRows) {
                    NumeroPortado np = mapeaRowANumeroPortado(row, registrosInvalidos);
                    if (np != null && np.getNumberFrom() != null) {
                        loteTotal.add(np);
                        totalFilas++;
                        if (actionDateLote == null && np.getActionDate() != null) {
                            actionDateLote = String.valueOf(np.getActionDate());
                        }
                    } else {
                        failCount++;
                        registrosInvalidos.add(Arrays.toString(row));
                    }
                }

                // Paso Sub0: limpiar snapshots persistentes
                LOGGER.info("<--- Paso Sub0: limpiar snapshots SS ---->");
                portadosDAO.limpiarSnapshotPortado();

                // Paso 1: snapshot ORIGEN
                LOGGER.info("<--- Paso 1: guardar snapshot ORIGEN ---->");
                portadosDAO.insertSnapshotOrigen(loteTotal);

                // Paso 2: clasificar registros (INSERTAR / ACTUALIZAR)
                LOGGER.info("<--- Paso 2: clasificar registros ---->");
                portadosDAO.clasificarSnapshot();

                // Paso 3: ejecutar MERGE con fallback por lotes
                LOGGER.info("<--- Paso 3: ejecutar MERGE ---->");
                //TODO Caso de prueba 1 bloquear llamado
                int procesados = portadosDAO.upsertHibrido(loteTotal, loteTotal.size());

                // Paso 4: actualizar ESTADO_FINAL
                LOGGER.info("<--- Paso 4: actualizar ESTADO_FINAL ---->");
                portadosDAO.actualizarEstadoFinalInsertar();
                portadosDAO.actualizarEstadoFinalActualizar();

                // Paso 5: obtener totales
                LOGGER.info("<--- Paso 5: obtener totales ---->");
                ResultadoValidacionCSV totales = portadosDAO.getTotalesSnapshotPortados();
                res.setTotalProcesados(totales.getTotalProcesados());
                res.setTotalInsertados(totales.getTotalInsertados());
                res.setTotalActualizados(totales.getTotalActualizados());
                res.setTotalNoPersistidos(totales.getTotalNoPersistidos());
                res.setTotalPendientesInsertar(totales.getTotalPendientesInsertar());
                res.setTotalPendientesActualizar(totales.getTotalPendientesActualizar());
                res.setTotalErrorEstructura(registrosInvalidos.size());

                // Paso 6: generar log de inválidos
                LOGGER.info("<--- Paso 6: generar log de inválidos ---->");
                if (!registrosInvalidos.isEmpty()) {
                    generarLogInvalidos(registrosInvalidos);
                }

                // Paso 7: generar XML de fallidos
                try {
                    portadosDAO.generarXmlFallidosBatch();
                } catch (Exception e) {
                    LOGGER.error("Error generando XML de no persistidos (fallidos).", e);
                }


            } else {
                res.setError(ResultadoValidacionArrendamiento.ERROR_FICHERO_VACIO);
            }
        } finally {
            if (cvsReader != null) {
                cvsReader.close();
            }
        }

        res.setActionDateLote(actionDateLote);
        return res;
    }

    /**
     * Obtiene el valor del <Timestamp> del XML original.
     */
    private String obtenerTimestampDeXml(String fileName) {
        try {
            File xmlFile = new File(fileName.replace(".csv", ".xml"));
            if (!xmlFile.exists()) {
                LOGGER.warn("Archivo XML original no encontrado para extraer Timestamp: {}", xmlFile.getAbsolutePath());
                return null;
            }

            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(xmlFile);
            doc.getDocumentElement().normalize();

            NodeList list = doc.getElementsByTagName("Timestamp");
            if (list.getLength() > 0) {
                return list.item(0).getTextContent().trim();
            }
        } catch (Exception e) {
            LOGGER.error("Error obteniendo Timestamp del XML original", e);
        }
        return null;
    }

    // Mapear fila CSV a NumeroPortado
    // helper para validar números
    private boolean isNumeric(String str) {
        if (str == null || str.trim().isEmpty()) {
            return false;
        }
        try {
            new BigDecimal(str.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static final SimpleDateFormat ACTIONDATE_FORMAT_COMPACT = new SimpleDateFormat("yyyyMMddHHmmss");
    static {
        ACTIONDATE_FORMAT_COMPACT.setLenient(false);
    }

    private NumeroPortado mapeaRowANumeroPortado(String[] valores, List<String> registrosInvalidos) {
        try {
            if (valores == null) {
                return invalid("Fila nula.", valores, registrosInvalidos);
            }

            // === Normalizar: asegurar que siempre haya al menos 11 columnas ===
            if (valores.length < 11) {
                valores = Arrays.copyOf(valores, 11); // rellena con "" hasta índice 10
            }

            // ==== Validación de vacíos obligatorios (STRING) ====
            if (StringUtils.isBlank(valores[0])) {
                return invalid("PortID vacío.", valores, registrosInvalidos);
            }
            if (StringUtils.isBlank(valores[1])) {
                return invalid("PortType vacío.", valores, registrosInvalidos);
            }
            if (StringUtils.isBlank(valores[2])) {
                return invalid("Action vacío.", valores, registrosInvalidos);
            }
            if (StringUtils.isBlank(valores[3])) {
                return invalid("NumberFrom vacío.", valores, registrosInvalidos);
            }
            if (StringUtils.isBlank(valores[4])) {
                return invalid("NumberTo vacío.", valores, registrosInvalidos);
            }
            if (StringUtils.isBlank(valores[5])) {
                return invalid("isMPP vacío.", valores, registrosInvalidos);
            }

            // ==== Validación de longitudes según BD ====
            if (valores[0].length() > 22) {
                return invalid("PortID.", valores, registrosInvalidos);
            }
            if (valores[1].length() > 1) {
                return invalid("PortType.", valores, registrosInvalidos);
            }
            if (valores[2].length() > 20) {
                return invalid("Action.", valores, registrosInvalidos);
            }
            if (valores[3].length() > 10) {
                return invalid("NumberFrom.", valores, registrosInvalidos);
            }
            if (valores[4].length() > 20) {
                return invalid("NumberTo.", valores, registrosInvalidos);
            }
            if (valores[5].length() > 1) {
                return invalid("isMPP.", valores, registrosInvalidos);
            }

            NumeroPortado num = new NumeroPortado();
            num.setPortId(StringUtils.trim(valores[0]));
            num.setPortType(StringUtils.trim(valores[1]));
            num.setAction(StringUtils.trim(valores[2]));
            num.setNumberFrom(StringUtils.trim(valores[3]));
            num.setNumberTo(StringUtils.trim(valores[4]));
            num.setIsMpp(StringUtils.defaultIfBlank(StringUtils.trim(valores[5]), "N"));

            // ==== Validar RIDA, RCR obligatorios ====
            if (!StringUtils.defaultString(valores[6]).matches("^[0-9]{1,3}$")) {
                return invalid("RIDA.", valores, registrosInvalidos);
            }
            if (!StringUtils.defaultString(valores[7]).matches("^[0-9]{1,3}$")) {
                return invalid("RCR.", valores, registrosInvalidos);
            }

            // ==== Validar opcionales DIDA, DCR ====
            if (StringUtils.isNotBlank(valores[8]) && !"null".equalsIgnoreCase(valores[8])) {
                if (!valores[8].matches("^[0-9]{1,3}$")) {
                    return invalid("DIDA.", valores, registrosInvalidos);
                }
            }
            if (StringUtils.isNotBlank(valores[9]) && !"null".equalsIgnoreCase(valores[9])) {
                if (!valores[9].matches("^[0-9]{1,3}$")) {
                    return invalid("DCR.", valores, registrosInvalidos);
                }
            }

            // ==== Asignar numéricos ====
            num.setRida(new BigDecimal(valores[6]));
            num.setRcr(new BigDecimal(valores[7]));
            num.setDida(StringUtils.isNotBlank(valores[8]) && !"null".equalsIgnoreCase(valores[8]) ? new BigDecimal(valores[8]) : null);
            num.setDcr(StringUtils.isNotBlank(valores[9]) && !"null".equalsIgnoreCase(valores[9]) ? new BigDecimal(valores[9]) : null);

            // ==== Fecha (col 10) ====
            String rawDate = StringUtils.trimToNull(valores[10]);
            Date parsed = validarActionDate(rawDate, registrosInvalidos);
            if (parsed == null) {
                return invalid("ActionDate.", valores, registrosInvalidos);
            }
            num.setActionDate(new Timestamp(parsed.getTime()));

            return num;

        } catch (Exception e) {
            return invalid("Error inesperado", valores, registrosInvalidos);
        }
    }

    /**
     * Método auxiliar para marcar fila inválida en formato estándar.
     * Guarda primero el mensaje de error y después la fila CSV limpia.
     */
    private NumeroPortado invalid(String motivo, String[] valores, List<String> registrosInvalidos) {
        String msg = "Error mapeando fila CSV: " + motivo;

        if (registrosInvalidos != null) {
            registrosInvalidos.add(msg); // encabezado del error
            if (valores != null && valores.length > 0) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < valores.length; i++) {
                    if (i > 0) sb.append("|");
                    sb.append(valores[i] != null ? valores[i].trim() : "");
                }
                registrosInvalidos.add(sb.toString()); // fila limpia como CSV
            }
        }
        return null;
    }

    /**
     * Validación de ActionDate: solo acepta yyyyMMddHHmmss (14 dígitos exactos).
     */
    private Date validarActionDate(String valor, List<?> registrosInvalidos) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        if (!valor.matches("^\\d{14}$")) {
            return null; // formato incorrecto
        }
        try {
            return ACTIONDATE_FORMAT_COMPACT.parse(valor);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * Paso 6: Genera un archivo .log con los registros inválidos de contenido CSV (Portados).
     * Con filtro para descartar duplicados tipo [col0, col1, ...]
     */
    private void generarLogInvalidos(List<String> registrosInvalidos) {
        if (registrosInvalidos == null || registrosInvalidos.isEmpty()) {
            LOGGER.info("No se generó archivo de inválidos CSV (Portados): no se detectaron errores.");
            return;
        }

        try {
            String basePath = paramService.getParamByName("port_XMLLOG_path.portados");
            if (StringUtils.isEmpty(basePath)) {
                LOGGER.warn("Parametro port_XMLLOG_path.portados no definido, usando directorio actual");
                basePath = ".";
            }

            File dir = new File(basePath);
            if (!dir.exists()) {
                LOGGER.warn("Directorio {} no existe, verificar configuración de parámetros", basePath);
            }

            String fechaStr = new SimpleDateFormat("yyyyMMdd").format(new Date());
            File logFile = new File(dir, "port_num_portados_CSVinvalidos_" + fechaStr + ".log");

            BufferedWriter bw = null;
            try {
                bw = new BufferedWriter(new FileWriter(logFile));
                bw.write("==== Registros inválidos detectados en portados ====\n\n");

                for (String row : registrosInvalidos) {
                    if (row.startsWith("Error mapeando")) {
                        // Encabezado del error, fuera del PortData
                        bw.write(row);
                        bw.newLine();
                    } else if (row.startsWith("[")) {

                    } else {
                        // Registro CSV → mostrar en formato PortData
                        String[] cols = row.split("\\|", -1);

                        bw.write("<PortData>\n");
                        bw.write("   <PortID>"     + safe(cols,0)  + "</PortID>\n");
                        bw.write("   <PortType>"   + safe(cols,1)  + "</PortType>\n");
                        bw.write("   <Action>"     + safe(cols,2)  + "</Action>\n");

                        bw.write("   <NumberRanges>\n");
                        bw.write("      <NumberRange>\n");
                        bw.write("         <NumberFrom>" + safe(cols,3) + "</NumberFrom>\n");
                        bw.write("         <NumberTo>"   + safe(cols,4) + "</NumberTo>\n");
                        bw.write("         <isMPP>"      + safe(cols,5) + "</isMPP>\n");
                        bw.write("      </NumberRange>\n");
                        bw.write("   </NumberRanges>\n");

                        bw.write("   <RIDA>"      + safe(cols,6)  + "</RIDA>\n");
                        bw.write("   <RCR>"       + safe(cols,7)  + "</RCR>\n");
                        bw.write("   <DIDA>"      + safe(cols,8)  + "</DIDA>\n");
                        bw.write("   <DCR>"       + safe(cols,9)  + "</DCR>\n");
                        bw.write("   <ActionDate>"+ safe(cols,10) + "</ActionDate>\n");
                        bw.write("</PortData>\n\n");
                    }
                }
            } finally {
                if (bw != null) {
                    bw.close();
                }
            }

            LOGGER.info("Archivo de inválidos CSV generado: {}", logFile.getAbsolutePath());
        } catch (Exception e) {
            LOGGER.error("Error al generar archivo de inválidos CSV", e);
        }
    }

    // Utilidad segura para evitar IndexOutOfBounds
    private String safe(String[] cols, int idx) {
        return (cols != null && idx < cols.length && cols[idx] != null) ? cols[idx].trim() : "";
    }

    /**
     * Paso 7: genera un XML con los no persistidos,
     * idéntico a la estructura del insumo original de PORTADOS.
     * Solo se genera cuando hay registros fallidos.
     */
    private void generarXmlNoPersistidos(List<NumeroPortado> noPersistidos, String timestampOriginal) throws Exception {
        if (noPersistidos == null || noPersistidos.isEmpty()) {
            LOGGER.info("No se generó XML de no persistidos (Portados): no hay registros fallidos.");
            return;
        }

        LOGGER.info("Iniciando generación de XML con no persistidos (Portados)...");

        // Path desde parámetros
        String basePath = paramService.getParamByName("port_XMLLOG_path.portados");
        if (StringUtils.isEmpty(basePath)) {
            LOGGER.warn("Parametro port_XMLLOG_path.portados no definido, usando directorio actual");
            basePath = ".";
        }
        File dir = new File(basePath);
        if (!dir.exists()) {
            LOGGER.warn("Directorio {} no existe, verificar configuración de parámetros", basePath);
        }

        // Nombre con solo la fecha
        String fechaStr = new SimpleDateFormat("yyyyMMdd").format(new Date());
        File outFile = new File(dir, "port_num_portados_fallidos_" + fechaStr + ".xml");

        // Formato correcto para ActionDate
        SimpleDateFormat sdfActionDate = new SimpleDateFormat("yyyyMMddHHmmss");

        XMLOutputFactory factory = XMLOutputFactory.newInstance();
        try (OutputStream out = new FileOutputStream(outFile)) {
            XMLStreamWriter writer = factory.createXMLStreamWriter(out, "UTF-8");

            // Encabezado XML
            writer.writeStartDocument("UTF-8", "1.0");
            writer.writeStartElement("NPCData");

            // Encabezado
            writer.writeStartElement("MessageName");
            writer.writeCharacters("Porting Data");
            writer.writeEndElement();

            writer.writeStartElement("Timestamp");
            writer.writeCharacters(timestampOriginal != null ? timestampOriginal : "");
            writer.writeEndElement();

            writer.writeStartElement("NumberOfMessages");
            writer.writeCharacters(String.valueOf(noPersistidos.size()));
            writer.writeEndElement();

            // Lista de PortData
            writer.writeStartElement("PortDataList");

            for (NumeroPortado n : noPersistidos) {
                writer.writeStartElement("PortData");

                writer.writeStartElement("PortID");
                writer.writeCharacters(n.getPortId() != null ? n.getPortId() : "");
                writer.writeEndElement();

                writer.writeStartElement("PortType");
                writer.writeCharacters(n.getPortType() != null ? n.getPortType() : "");
                writer.writeEndElement();

                writer.writeStartElement("Action");
                writer.writeCharacters(n.getAction() != null ? n.getAction() : "");
                writer.writeEndElement();

                // NumberRanges -> NumberRange
                writer.writeStartElement("NumberRanges");
                writer.writeStartElement("NumberRange");

                writer.writeStartElement("NumberFrom");
                writer.writeCharacters(n.getNumberFrom() != null ? n.getNumberFrom() : "");
                writer.writeEndElement();

                writer.writeStartElement("NumberTo");
                writer.writeCharacters(n.getNumberTo() != null ? n.getNumberTo() : "");
                writer.writeEndElement();

                writer.writeStartElement("isMPP");
                writer.writeCharacters(n.getIsMpp() != null ? n.getIsMpp() : "");
                writer.writeEndElement();

                writer.writeEndElement(); // </NumberRange>
                writer.writeEndElement(); // </NumberRanges>

                writer.writeStartElement("RIDA");
                writer.writeCharacters(n.getRida() != null ? n.getRida().toString() : "");
                writer.writeEndElement();

                writer.writeStartElement("RCR");
                writer.writeCharacters(n.getRcr() != null ? n.getRcr().toString() : "");
                writer.writeEndElement();

                writer.writeStartElement("DIDA");
                writer.writeCharacters(n.getDida() != null ? n.getDida().toString() : "");
                writer.writeEndElement();

                writer.writeStartElement("DCR");
                writer.writeCharacters(n.getDcr() != null ? n.getDcr().toString() : "");
                writer.writeEndElement();

                writer.writeStartElement("ActionDate");
                if (n.getActionDate() != null) {
                    writer.writeCharacters(sdfActionDate.format(n.getActionDate()));
                } else {
                    writer.writeCharacters("");
                }
                writer.writeEndElement();

                writer.writeEndElement(); // </PortData>
            }

            writer.writeEndElement(); // </PortDataList>
            writer.writeEndElement(); // </NPCData>
            writer.writeEndDocument();
            writer.flush();
        }

        LOGGER.info("Archivo XML de no persistidos (Portados) generado: {} (Total={})", outFile.getAbsolutePath(), noPersistidos.size());
    }

    /**
     * Utilidad para agregar hijos de texto a un elemento.
     */
    private void appendChild(Document doc, Element parent, String name, String value) {
        Element e = doc.createElement(name);
        e.appendChild(doc.createTextNode(value != null ? value : ""));
        parent.appendChild(e);
    }

    /**
     * @return the hayError
     */
    public boolean isHayError() {
        return hayError;
    }

    /**
     * @param hayError the hayError to set
     */
    public void setHayError(boolean hayError) {
        this.hayError = hayError;
    }

    /**
     * @return the res
     */
    public ResultadoValidacionCSV getRes() {
        return res;
    }

    /**
     * @param res the res to set
     */
    public void setRes(ResultadoValidacionCSV res) {
        this.res = res;
    }

    /**
     * @return the totalFilas
     */
    public int getTotalFilas() {
        return totalFilas;
    }

    /**
     * @param totalFilas the totalFilas to set
     */
    public void setTotalFilas(int totalFilas) {
        this.totalFilas = totalFilas;
    }

    /**
     * @return the terminar
     */
    public boolean isTerminar() {
        return terminar;
    }

    /**
     * @param terminar the terminar to set
     */
    public void setTerminar(boolean terminar) {
        this.terminar = terminar;
    }
}
