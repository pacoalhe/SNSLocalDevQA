package mx.ift.sns.negocio.oficios;

import java.text.SimpleDateFormat;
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

import mx.ift.sns.modelo.mnc.CesionSolicitadaMNC;
import mx.ift.sns.modelo.mnc.SolicitudCesionMNC;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;

/** Proporciona los métodos para la generación del oficio de Solicitud de Cesión de MNC. */
public class OficioSolicitudCesionVEMnc extends GeneradorOficio {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioSolicitudCesionVEMnc.class);

    /** Tamaño de letra del titulo de la tabla del archivo */
    private static final int FONT_SIZE_TITULO = 12;
    
    /** Tamaño de letra del contenido de la tabla del archivo */
    private static final int FONT_SIZE_CONTENIDO = 10;
    
    /** Información de la solicitud. */
    private SolicitudCesionMNC solicitud;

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
    public OficioSolicitudCesionVEMnc(ParametrosOficio pParametros) {
        solicitud = (SolicitudCesionMNC) pParametros.getSolicitud();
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
            tablas.put(GeneradorOficio.EXCEL_CESIONES_CEDENTE, getTablaCesionesCedente());
            tablas.put(GeneradorOficio.EXCEL_CESIONES_CESIONARIO, getTablaCesionesCesionario());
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
    	
    	variables.put(CEDENTE, solicitud.getProveedorSolicitante().getNombre());
        variables.put(CEDENTE_CORTO, solicitud.getProveedorSolicitante().getNombreCorto());
        variables.put(CESIONARIO, solicitud.getProveedorCesionario().getNombre());
        variables.put(CESIONARIO_CORTO, solicitud.getProveedorCesionario().getNombreCorto());
        variables.put(CALLE_CESIONARIO, solicitud.getProveedorCesionario().getCalle());
        variables.put(COLONIA_CESIONARIO, solicitud.getProveedorCesionario().getColonia());
        variables.put(ENTIDAD_CESIONARIO, solicitud.getProveedorCesionario().getCiudad());
        variables.put(NUM_EXT_CESIONARIO, solicitud.getProveedorCesionario().getNumExt());
        variables.put(CP_CESIONARIO, solicitud.getProveedorCesionario().getCp());
        variables.put(ESTADO_CESIONARIO, solicitud.getProveedorCesionario().getEstado().getNombre());

        if (solicitud.getProveedorCesionario().getNumInt() != null) {
            variables.put(NUM_INT_CESIONARIO, solicitud.getProveedorCesionario().getNumInt());
        } else {
            variables.put(NUM_INT_CESIONARIO, VACIO);
        }

        if (solicitud.getRepresentanteLegal() != null) {
            variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL, GeneradorOficio.VACIO);
        }
        
        if (solicitud.getRepresentanteLegalCesionario() != null) {
            variables.put(REPRESENTANTE_LEGAL_CESIONARIO, solicitud.getRepresentanteLegalCesionario().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL_CESIONARIO, VACIO);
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
     * Crea la tabla de Información de cesion de MNC para el cedente en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getTablaCesionesCedente() {
        // Cabecera
        String[] headerText = 
        	{"Indicativo de país para el Servicio de Red Móvil", "Código de Red Móvil", "Número de Identificación de Suscripción al Servicio"};

        // Tamaño de tabla
        int tableSize = 2; // Cabecera y nombre de columnas
        for (CesionSolicitadaMNC mncCesion : solicitud.getCesionesSolicitadas()) {
            if (!mncCesion.getEstatus().getCodigo().equals(EstadoCesionSolicitada.CANCELADO)) {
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
            generaCelda(firstCell, "CÓDIGO DE RED MÓVIL ASIGNADA A LA EMPRESA", FONT_SIZE_TITULO, true);

            // Titulos columnas
            for (int i = 0; i < headerText.length; i++) {
            	generaCeldaAlineada(table.getRow(1).getCell(i), headerText[i], 10, true, ParagraphAlignment.CENTER, TextAlignment.CENTER);
            }

            // Contenido de la tabla
            int fila = 2; // Empezamos despúes de los titulos de las columnas
            for (CesionSolicitadaMNC mncCesion : solicitud.getCesionesSolicitadas()) {
                if (!mncCesion.getEstatus().getCodigo().equals(EstadoCesionSolicitada.CANCELADO)) {
                	
                    // MCC
                	generaCeldaAlineada(table.getRow(fila).getCell(0), mncCesion.getMnc().getId().getIdMCC().toString(), 
                			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // MCC
                	generaCeldaAlineada(table.getRow(fila).getCell(1), mncCesion.getMnc().getId().getIdMNC().toString(), 
                			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // Rango MSIN
                	generaCeldaAlineada(table.getRow(fila).getCell(2), mncCesion.getMsinInicio() + " al " + mncCesion.getMsinFin(), 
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

    /**
     * Crea la tabla de Información de cesion de MNC para el cesionario en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getTablaCesionesCesionario() {

    	SimpleDateFormat formateador = new SimpleDateFormat("dd/MM/yyyy");
    	
        // Cabecera
        String[] headerText = 
        	{"Indicativo de país para el Servicio de Red Móvil", "Código de Red Móvil", 
        	 "Número de Identificación de Suscripción al Servicio", "*FECHA DE APLICACIÓN DE LA CESIÓN EN EL PLAN NACIONAL DE NUMERACIÓN"};

        // Tamaño de tabla
        int tableSize = 2; // Cabecera y nombre de columnas
        for (CesionSolicitadaMNC mncCesion : solicitud.getCesionesSolicitadas()) {
            if (!mncCesion.getEstatus().getCodigo().equals(EstadoCesionSolicitada.CANCELADO)) {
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
            generaCelda(firstCell, "CÓDIGO DE RED MÓVIL ASIGNADA A LA EMPRESA", FONT_SIZE_TITULO, true);

            // Titulos columnas
            for (int i = 0; i < headerText.length; i++) {
            	generaCeldaAlineada(table.getRow(1).getCell(i), headerText[i], 10, true, ParagraphAlignment.CENTER, TextAlignment.CENTER);
            }

            // Contenido de la tabla
            int fila = 2; // Empezamos despúes de los titulos de las columnas
            for (CesionSolicitadaMNC mncCesion : solicitud.getCesionesSolicitadas()) {
                if (!mncCesion.getEstatus().getCodigo().equals(EstadoCesionSolicitada.CANCELADO)) {
                	
                    // MCC
                	generaCeldaAlineada(table.getRow(fila).getCell(0), mncCesion.getMnc().getId().getIdMCC().toString(), 
                			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // MCC
                	generaCeldaAlineada(table.getRow(fila).getCell(1), mncCesion.getMnc().getId().getIdMNC().toString(), 
                			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // Rango MSIN
                	generaCeldaAlineada(table.getRow(fila).getCell(2), mncCesion.getMsinInicio() + " al " + mncCesion.getMsinFin(), 
                			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                	// Fecha de aplicación
                	generaCeldaAlineada(table.getRow(fila).getCell(3), formateador.format(mncCesion.getFechaImplementacion()), 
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
