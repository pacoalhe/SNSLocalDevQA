package mx.ift.sns.negocio.utils.csv;

import java.io.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;


import mx.ift.sns.modelo.port.NumeroCancelado;
import mx.ift.sns.modelo.port.NumeroPortado;
import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.ng.model.ResultadoValidacionArrendamiento;
import mx.ift.sns.negocio.ng.model.ResultadoValidacionCSV;
import mx.ift.sns.negocio.port.CanceladosDAO;
import mx.ift.sns.negocio.port.ProcesarRegistrosCancelados;
import mx.ift.sns.utils.date.FechasUtils;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.opencsv.CSVReader;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;


/**
 * Validador de archivos csv.
 */

@Stateless
public class ValidadorArchivoDeletedCSV {

    //FJAH 26052025
    public ValidadorArchivoDeletedCSV() {
        // Constructor vacío requerido por EJB
    }

    final int BATCH_SIZE = 5000;

    /** DAO cancelados */
    @EJB
    private CanceladosDAO canceladosDAO;

    /** Servicio configuracion. */
    @EJB
    private IParametrosService paramService;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ValidadorArchivoDeletedCSV.class);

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

    //FJAH 24052025
    @EJB
    private ProcesarRegistrosCancelados procesadorCancelados;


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
        LOGGER.debug("fichero {}", fileName);

        ResultadoValidacionCSV res = new ResultadoValidacionCSV();
        int totalFilas = 0;
        int failCount = 0;
        String actionDateLote = null;
        String timestampOriginal = null;

        List<RegistroInvalido> registrosInvalidos = new ArrayList<>();
        List<NumeroCancelado> loteTotal = new ArrayList<>();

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

        try (FileReader freader = new FileReader(fileName);
             CSVReader cvsReader = new CSVReader(freader, '|', '"', 0)) {

            res.setError(ResultadoValidacionArrendamiento.VALIDACION_OK);
            List<String[]> allRows = cvsReader.readAll();
            LOGGER.info("----------------- Tamaño del fichero csvdeleted {}", allRows.size());

            // Debug: revisar columnas de cada fila
            for (int i = 0; i < allRows.size(); i++) {
                String[] row = allRows.get(i);
                LOGGER.debug("DEBUG Fila {} -> columnas={}, contenido={}", i + 1, row.length, Arrays.toString(row));
            }

            if (!allRows.isEmpty()) {
                LOGGER.info("<-- Inicia el recorrido del csv {}", FechasUtils.getActualDate());

                // Paso 0: armar lote ORIGEN
                LOGGER.info("<--- Paso 0: armar lote ORIGEN ---->");
                for (String[] row : allRows) {
                    NumeroCancelado nc = mapRowANumeroCancelado(row, registrosInvalidos);
                    if (nc != null && nc.getNumberFrom() != null) {
                        loteTotal.add(nc);
                        totalFilas++;
                        if (actionDateLote == null && nc.getActionDate() != null) {
                            actionDateLote = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(nc.getActionDate());
                        }
                    } else {
                        failCount++;
                    }
                }

                // Paso Sub0: limpiar snapshots persistentes
                LOGGER.info("<--- Paso Sub0: limpiar snapshots SS ---->");
                canceladosDAO.limpiarSnapshotCancelado();

                // Paso 1: snapshot ORIGEN
                LOGGER.info("<--- Paso 1: guardar snapshot ORIGEN ---->");
                canceladosDAO.insertSnapshotOrigen(loteTotal);

                // Paso 2: limpiar previos (delete en cancelados)
                //SE OMITE PASO POR TENER EL MERGE EN CANCELADOS
                /*
                LOGGER.info("<--- Paso 2: borrar previos en PORT_NUM_CANCELADO ---->");
                if (actionDateLote != null) {
                    Date fechaProceso = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(actionDateLote);
                    canceladosDAO.deleteCanceladosPorFecha(fechaProceso);
                } else {
                    LOGGER.warn("No se pudo determinar actionDate del lote, no se ejecuta borrado en PORT_NUM_CANCELADO");
                }
                 */

                // Paso 3: insertar en cancelados Fallback
                LOGGER.info("<--- Paso 3: insertar en PORT_NUM_CANCELADO ---->");
                //TODO Caso de prueba 1 bloquear llamado
                int insertados = canceladosDAO.upsertHibridoCancelados(loteTotal, loteTotal.size());

                // Paso 4: eliminar de portados Fallback
                LOGGER.info("<--- Paso 4: eliminar en PORT_NUM_PORTADO ---->");
                //TODO Caso de prueba 1 bloquear llamado
                int eliminados = canceladosDAO.deleteHibridoPortados(loteTotal, loteTotal.size());

                // Paso 5: actualizar snapshot -> ESTADO_FINAL_CANC
                canceladosDAO.updateSnapshotEstadoFinalCanc();

                // Paso 6: actualizar snapshot -> ESTADO_FINAL_PORT
                canceladosDAO.updateSnapshotEstadoFinalPort();

                // Paso 7: totales
                ResultadoValidacionCSV totales = canceladosDAO.getTotalesSnapshot();
                res.setTotalInsertadosCanc(totales.getTotalInsertadosCanc());
                res.setTotalEliminadosCanc(totales.getTotalEliminadosCanc());
                res.setTotalFallidosInsercionCanc(totales.getTotalFallidosInsercionCanc());
                res.setTotalFallidosEliminacionCanc(totales.getTotalFallidosEliminacionCanc());
                res.setTotalProcesadosCanc(totales.getTotalProcesadosCanc());
                res.setTotalErrorEstructuraCanc(registrosInvalidos.size());

                // Paso 8: generar log de inválidos
                if (!registrosInvalidos.isEmpty()) {
                    generarLogInvalidos(registrosInvalidos);
                }

                // Paso 9: generar XML de fallidos (cancelados)
                LOGGER.info("<--- Paso 9: generar XML de fallidos (cancelados) ---->");
                try {
                    canceladosDAO.generarXmlFallidosCanceladosBatch();
                } catch (Exception e) {
                    LOGGER.error("Error generando XML de no persistidos en cancelados.", e);
                }

            } else {
                res.setError(ResultadoValidacionArrendamiento.ERROR_FICHERO_VACIO);
            }

        } catch (Exception e) {
            res.setError(ResultadoValidacionArrendamiento.ERROR_FICHERO);
            LOGGER.error("Error validando archivo cancelados {}", fileName, e);
        }

        res.setActionDateLote(actionDateLote);
        return res;
    }

    private boolean isNumeric(String str) {
        if (str == null || str.trim().isEmpty()) return false;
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

    private NumeroCancelado mapRowANumeroCancelado(String[] valores, List<RegistroInvalido> registrosInvalidos) {
        try {
            if (valores == null) {
                return invalidCancelado("Fila nula.", valores, registrosInvalidos);
            }

            // === Normalizar: asegurar que siempre haya 13 columnas ===
            if (valores.length < 13) {
                valores = Arrays.copyOf(valores, 13); // rellena con "" hasta índice 12
            }

            // ==== Validación de vacíos obligatorios (STRING) ====
            if (StringUtils.isBlank(valores[0])) {
                return invalidCancelado("PortID vacío.", valores, registrosInvalidos);
            }
            if (StringUtils.isBlank(valores[1])) {
                return invalidCancelado("PortType vacío.", valores, registrosInvalidos);
            }
            if (StringUtils.isBlank(valores[2])) {
                return invalidCancelado("Action vacío.", valores, registrosInvalidos);
            }
            if (StringUtils.isBlank(valores[3])) {
                return invalidCancelado("NumberFrom vacío.", valores, registrosInvalidos);
            }
            if (StringUtils.isBlank(valores[4])) {
                return invalidCancelado("NumberTo vacío.", valores, registrosInvalidos);
            }
            if (StringUtils.isBlank(valores[5])) {
                return invalidCancelado("isMPP vacío.", valores, registrosInvalidos);
            }

            // ==== Validación de longitudes (VARCHAR2/CHAR) ====
            if (valores[0].length() > 22) {
                return invalidCancelado("PortID.", valores, registrosInvalidos);
            }
            if (valores[1].length() > 1) {
                return invalidCancelado("PortType.", valores, registrosInvalidos);
            }
            if (valores[2].length() > 20) {
                return invalidCancelado("Action.", valores, registrosInvalidos);
            }
            if (valores[3].length() > 10) {
                return invalidCancelado("NumberFrom.", valores, registrosInvalidos);
            }
            if (valores[4].length() > 20) {
                return invalidCancelado("NumberTo.", valores, registrosInvalidos);
            }
            if (valores[5].length() > 1) {
                return invalidCancelado("isMPP.", valores, registrosInvalidos);
            }

            NumeroCancelado num = new NumeroCancelado();
            num.setPortId(StringUtils.trimToEmpty(valores[0]));
            num.setPortType(StringUtils.trimToEmpty(valores[1]));
            num.setAction(StringUtils.trimToEmpty(valores[2]));
            num.setNumberFrom(StringUtils.trimToEmpty(valores[3]));
            num.setNumberTo(StringUtils.trimToEmpty(valores[4]));
            num.setIsMpp(StringUtils.defaultIfBlank(StringUtils.trim(valores[5]), "N"));

            // ==== Validación de numéricos obligatorios (RIDA, RCR, ASSIGNEEIDA, ASSIGNEECR) ====
            if (!StringUtils.defaultString(valores[6]).matches("^[0-9]{1,3}$")) {
                return invalidCancelado("RIDA.", valores, registrosInvalidos);
            }

            // Debug RCR antes de validar
            if (valores.length > 7) {
                LOGGER.debug("DEBUG RCR valor[7]='{}' (length={}, fila={})",
                        valores[7], valores.length, Arrays.toString(valores));
            } else {
                LOGGER.debug("DEBUG RCR SIN ÍNDICE -> length={}, fila={}", valores.length, Arrays.toString(valores));
            }

            if (!StringUtils.defaultString(valores[7]).matches("^[0-9]{1,3}$")) {
                return invalidCancelado("RCR.", valores, registrosInvalidos);
            }
            if (!StringUtils.defaultString(valores[11]).matches("^[0-9]{1,3}$")) {
                return invalidCancelado("AssigneeIDA.", valores, registrosInvalidos);
            }
            if (!StringUtils.defaultString(valores[12]).matches("^[0-9]{1,3}$")) {
                return invalidCancelado("AssigneeCR.", valores, registrosInvalidos);
            }

            // ==== Asignar obligatorios ====
            num.setRida(new BigDecimal(valores[6]));
            num.setRcr(new BigDecimal(valores[7]));
            num.setAssigneeIda(new BigDecimal(valores[11]));
            num.setAssigneeCr(new BigDecimal(valores[12]));

            // ==== Opcionales (DIDA, DCR) ====
            if (StringUtils.isNotBlank(valores[8])) {
                if (!valores[8].matches("^[0-9]{1,3}$")) {
                    return invalidCancelado("DIDA.", valores, registrosInvalidos);
                }
                num.setDida(new BigDecimal(valores[8]));
            }
            if (StringUtils.isNotBlank(valores[9])) {
                if (!valores[9].matches("^[0-9]{1,3}$")) {
                    return invalidCancelado("DCR.", valores, registrosInvalidos);
                }
                num.setDcr(new BigDecimal(valores[9]));
            }

            // ==== Fecha (col 10) ====
            String rawDate = StringUtils.trimToNull(valores[10]);
            Date parsed = validarActionDate(rawDate, registrosInvalidos);
            if (parsed == null) {
                return invalidCancelado("ActionDate.", valores, registrosInvalidos);
            }
            num.setActionDate(new java.sql.Timestamp(parsed.getTime()));

            return num;

        } catch (Exception ex) {
            return invalidCancelado("Error inesperado", valores, registrosInvalidos);
        }
    }

    // ==== Auxiliar: representar un registro inválido con motivo + fila cruda ====
    private static class RegistroInvalido {
        String motivo;
        String filaCsv;

        RegistroInvalido(String motivo, String filaCsv) {
            this.motivo = motivo;
            this.filaCsv = filaCsv;
        }
    }

    private Date validarActionDate(String valor, List<RegistroInvalido> registrosInvalidos) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }

        // Validar con regex: exactamente 14 dígitos
        if (!valor.matches("^\\d{14}$")) {
            return null; //No cumple con el formato yyyyMMddHHmmss
        }

        try {
            // Único formato válido: yyyyMMddHHmmss
            return ACTIONDATE_FORMAT_COMPACT.parse(valor);
        } catch (ParseException e) {
            return null; //Si no parsea bien → CSVError
        }
    }

    /**
     * Auxiliar para marcar fila inválida de Cancelados (mensaje + fila CSV limpia)
     */
    private NumeroCancelado invalidCancelado(String motivo, String[] valores, List<RegistroInvalido> registrosInvalidos) {
        try {
            StringBuilder sb = new StringBuilder();
            if (valores != null && valores.length > 0) {
                for (int i = 0; i < valores.length; i++) {
                    if (i > 0) sb.append("|");
                    sb.append(valores[i] != null ? valores[i].trim() : "");
                }
            }

            String filaCsv = sb.toString();
            String msg = "Error mapeando fila CSV: " + motivo;

            if (registrosInvalidos != null) {
                registrosInvalidos.add(new RegistroInvalido(msg, filaCsv));
            }

        } catch (Exception e) {
            //LOGGER.error("Error registrando inválido: {}", e.getMessage(), e);
        }

        // Devuelve null para marcar inválido
        return null;
    }

    /**
     * PASO 8: Genera un archivo .log con los registros inválidos de contenido CSV (Cancelados).
     * Con filtro para descartar duplicados tipo [col0, col1, ...]
     */
    private void generarLogInvalidos(List<RegistroInvalido> registrosInvalidos) {
        if (registrosInvalidos == null || registrosInvalidos.isEmpty()) {
            LOGGER.info("No se generó archivo de inválidos CSV (Cancelados): no se detectaron errores.");
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(
                new File(paramService.getParamByName("port_XMLLOG_path.portados"),
                        "port_num_cancelados_CSVinvalidos_" +
                                new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".log")))) {

            bw.write("==== Registros inválidos detectados en cancelados ====\n\n");

            for (RegistroInvalido reg : registrosInvalidos) {
                // mensaje de error
                bw.write(reg.motivo);
                bw.newLine();

                if (StringUtils.isNotBlank(reg.filaCsv)) {
                    String[] cols = reg.filaCsv.split("\\|", -1);

                    bw.write("<PortData>\n");
                    bw.write("   <PortID>"       + safe(cols,0)  + "</PortID>\n");
                    bw.write("   <PortType>"     + safe(cols,1)  + "</PortType>\n");
                    bw.write("   <Action>"       + safe(cols,2)  + "</Action>\n");

                    bw.write("   <NumberRanges>\n");
                    bw.write("      <NumberRange>\n");
                    bw.write("         <NumberFrom>" + safe(cols,3) + "</NumberFrom>\n");
                    bw.write("         <NumberTo>"   + safe(cols,4) + "</NumberTo>\n");
                    bw.write("         <isMPP>"      + safe(cols,5) + "</isMPP>\n");
                    bw.write("      </NumberRange>\n");
                    bw.write("   </NumberRanges>\n");

                    bw.write("   <RIDA>"        + safe(cols,6)  + "</RIDA>\n");
                    bw.write("   <RCR>"         + safe(cols,7)  + "</RCR>\n");
                    bw.write("   <DIDA>"        + safe(cols,8)  + "</DIDA>\n");
                    bw.write("   <DCR>"         + safe(cols,9)  + "</DCR>\n");
                    bw.write("   <ActionDate>"  + safe(cols,10) + "</ActionDate>\n");
                    bw.write("   <AssigneeIDA>" + safe(cols,11) + "</AssigneeIDA>\n");
                    bw.write("   <AssigneeCR>"  + safe(cols,12) + "</AssigneeCR>\n");
                    bw.write("</PortData>\n\n");
                }
            }

            LOGGER.info("Archivo de inválidos CSV (Cancelados) generado correctamente.");

        } catch (Exception e) {
            LOGGER.error("Error al generar log de inválidos CSV (Cancelados)", e);
        }
    }


    // Utilidad segura
    private String safe(String[] cols, int idx) {
        return (cols != null && idx < cols.length && cols[idx] != null) ? cols[idx].trim() : "";
    }

    public void generarXmlNoPersistidos(List<NumeroCancelado> noPersistidos, String timestampOriginal) throws Exception {
        LOGGER.info("Iniciando generación de XML con no persistidos de cancelados...");

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.newDocument();

        // Nodo raíz NPCData
        Element root = doc.createElement("NPCData");
        doc.appendChild(root);

        // Encabezado
        appendChild(doc, root, "MessageName", "Canceling Data");
        appendChild(doc, root, "Timestamp", timestampOriginal);

        // Número de mensajes = total fallidos
        appendChild(doc, root, "NumberOfMessages", String.valueOf(noPersistidos.size()));

        // Lista de PortData
        Element portDataList = doc.createElement("PortDataList");
        root.appendChild(portDataList);

        for (NumeroCancelado n : noPersistidos) {
            Element portData = doc.createElement("PortData");

            appendChild(doc, portData, "PortID", n.getPortId());
            appendChild(doc, portData, "PortType", n.getPortType());
            appendChild(doc, portData, "Action", n.getAction());

            // Subnodo NumberRanges -> NumberRange
            Element numberRanges = doc.createElement("NumberRanges");
            Element numberRange = doc.createElement("NumberRange");
            appendChild(doc, numberRange, "NumberFrom", n.getNumberFrom());
            appendChild(doc, numberRange, "NumberTo", n.getNumberTo());
            appendChild(doc, numberRange, "isMPP", n.getIsMpp());
            numberRanges.appendChild(numberRange);
            portData.appendChild(numberRanges);

            appendChild(doc, portData, "RIDA", n.getRida() != null ? n.getRida().toString() : "");
            appendChild(doc, portData, "RCR", n.getRcr() != null ? n.getRcr().toString() : "");
            appendChild(doc, portData, "DIDA", n.getDida() != null ? n.getDida().toString() : "");
            appendChild(doc, portData, "DCR", n.getDcr() != null ? n.getDcr().toString() : "");
            appendChild(doc, portData, "ActionDate", n.getActionDate() != null ? n.getActionDate().toString() : "");

            portDataList.appendChild(portData);
        }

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

        // Nombre con timestamp actual para diferenciar ejecuciones
        String fechaStr = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File outFile = new File(dir, "port_num_cancelados_fallidos_" + fechaStr + ".xml");

        // Escribir XML
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.transform(new DOMSource(doc), new StreamResult(outFile));

        LOGGER.info("Archivo XML de no persistidos de cancelados generado: {}", outFile.getAbsolutePath());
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



