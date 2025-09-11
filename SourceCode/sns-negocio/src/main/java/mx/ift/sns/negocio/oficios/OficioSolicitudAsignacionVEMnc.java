package mx.ift.sns.negocio.oficios;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TextAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.mnc.AsignacionCodigoAsignadoMNC;
import mx.ift.sns.modelo.mnc.SolicitudAsignacionMNC;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.EstadoAsignacionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.utils.date.FechasUtils;

/** Proporciona los métodos para la generación del oficio de Solicitud de Asignación de MNC. */
public class OficioSolicitudAsignacionVEMnc extends GeneradorOficio {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioSolicitudAsignacionVEMnc.class);

    /** Tamaño de letra del titulo de la tabla del archivo */
    private static final int FONT_SIZE_TITULO = 12;
    
    /** Tamaño de letra del contenido de la tabla del archivo */
    private static final int FONT_SIZE_CONTENIDO = 10;
    
    /** Información de la solicitud. */
    private SolicitudAsignacionMNC solicitud;

    /** Información del destinatario. */
    private TipoDestinatario destinatario;

    /** Número de oficio asignado. */
    private String numeroOficio;

    /** Fecha de Oficio seleccionada. */
    private Date fechaOficio;

    /** Información Adicional. */
    private String textoAdicional;

    /**
     * Constructor específico con la información requerida.
     * @param pParametros Información del oficio.
     */
    public OficioSolicitudAsignacionVEMnc(ParametrosOficio pParametros) {
        solicitud = (SolicitudAsignacionMNC) pParametros.getSolicitud();
        destinatario = pParametros.getTipoDestinatario();
        numeroOficio = pParametros.getNumOficio();
        fechaOficio = pParametros.getFechaOficio();
        textoAdicional = pParametros.getTextoAdicional();
    }

    @Override
    public byte[] getDocumentoOficio(byte[] pPlantilla) throws Exception {

        // Carga de Variables comunes.
        cargaVariablesComunes((Solicitud) solicitud, numeroOficio, fechaOficio);

        // Carga de Variables específicas de cada tipo de documento.
        switch (destinatario.getCdg()) {
        case TipoDestinatario.CEDULA_NOTIFICACION:
            super.cargaVariablesCedula(fechaOficio);
            break;
        case TipoDestinatario.ACTA_CIRCUNSTANCIADA:
            super.cargaVariablesActa(solicitud, fechaOficio);
            break;
        case TipoDestinatario.RESTO_PST: // Mismas que PST Solicitante
        case TipoDestinatario.PST_SOLICITANTE:
            this.cargaVariablesOficio();
            tablas.put(GeneradorOficio.EXCEL_ASIGANCION_CPSI, getTablaAsignacionesMNC());
            break;
        default:
            break;
        }

        // Documento de Oficio
        byte[] documentoOficio = actualizarVariablesOficio(pPlantilla.clone(), variables, tablas, header);
        return documentoOficio;
    }

    /**
     * Carga las variables a sustituir en los oficios de PST Solicititante y Resto PSTs.
     */
    private void cargaVariablesOficio() {

    	variables.put(FOLIO_VE, solicitud.getIdTramiteControl().toString());
    	
        variables.put(REFERENCIA_SOLICITUD, solicitud.getReferencia());
        variables.put(FECHA_INICIO_UTILIZACION,
                FechasUtils.fechaToString(solicitud.getFechaIniUtilizacion(), "dd 'de' MMMM 'de' yyyy"));

        if (solicitud.getRepresentanteLegal() != null) {
            variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL, GeneradorOficio.VACIO);
        }

        if (!StringUtils.isEmpty(textoAdicional)) {
            variables.put(TEXTO_ADICIONAL, textoAdicional);
        } else {
            variables.put(TEXTO_ADICIONAL, GeneradorOficio.VACIO);
        }

        //Clasificacion archivistica
        if (solicitud.getClasificacionArchivistica() != null) {
        	variables.put(CLASIFICACION_ARCHIVISTICA, solicitud.getClasificacionArchivistica().getClasificacion());
        } else {
        	variables.put(CLASIFICACION_ARCHIVISTICA, GeneradorOficio.VACIO);
        }
    }

    /**
     * Crea la tabla de Información de Asginaciones de MNC en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getTablaAsignacionesMNC() {
        // Cabecera
        String[] headerText = 
        	{"Indicativo de país para el Servicio de Red Móvil", "Código de Red Móvil", "Número de Identificación de Suscripción al Servicio"};

        // Tamaño de tabla
        int tableSize = 2; // Cabecera y nombre de columnas
        for (AsignacionCodigoAsignadoMNC mncAsig : solicitud.getAsignacionesSolicitadas()) {
            if (!mncAsig.getEstatus().getCodigo().equals(EstadoAsignacionSolicitada.CANCELADO)) {
                tableSize++;
            }
        }

        // Tablas
        XWPFDocument doc = new XWPFDocument();
        XWPFTable table = doc.createTable(tableSize, headerText.length);

        try {
            // Cabecera
        	XWPFTableCell firstCell = table.getRow(0).getCell(0);
            XWPFParagraph cellParagraph = firstCell.getParagraphs().get(0);
            cellParagraph.setAlignment(ParagraphAlignment.CENTER);
            generaCelda(firstCell, "IDENTIDADES INTERNACIONALES DE SUSCRIPCIÓN AL SERVICIO MÓVIL (IMSI) ASOCIADAS AL MNC", 
            		FONT_SIZE_TITULO, true);

            // Titulos columnas
            for (int i = 0; i < headerText.length; i++) {
            	generaCeldaAlineada(table.getRow(1).getCell(i), headerText[i], 10, true, ParagraphAlignment.CENTER, TextAlignment.CENTER);
            }

            // Contenido de la tabla
            int fila = 2; // Empezamos despúes de los titulos de las columnas
            for (AsignacionCodigoAsignadoMNC mncAsig : solicitud.getAsignacionesSolicitadas()) {
                if (!mncAsig.getEstatus().getCodigo().equals(EstadoAsignacionSolicitada.CANCELADO)) {
                	
                    // MCC
                	generaCeldaAlineada(table.getRow(fila).getCell(0), mncAsig.getMnc().getId().getIdMCC().toString(), 
                			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // MCC
                	generaCeldaAlineada(table.getRow(fila).getCell(1), mncAsig.getMnc().getId().getIdMNC().toString(), 
                			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // Rango MSIN
                	generaCeldaAlineada(table.getRow(fila).getCell(2), mncAsig.getMsinInicio() + " al " + mncAsig.getMsinFin(), 
                			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    fila++;
                }
            }
            
            // Aplicamos Merge a las filas de cabecera
            fusionarCeldas(table, 0, 0, headerText.length);

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e.getMessage());
        }

        return table;
    }

}
