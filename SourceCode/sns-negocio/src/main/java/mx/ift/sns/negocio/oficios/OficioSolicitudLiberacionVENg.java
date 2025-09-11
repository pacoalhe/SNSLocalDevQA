package mx.ift.sns.negocio.oficios;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TextAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTJc;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STJc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.LiberacionSolicitadaNg;
import mx.ift.sns.modelo.ng.SolicitudLiberacionNg;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.utils.date.FechasUtils;

/** Proporciona los métodos para la generación del oficio de Solicitud de Liberación Geográfica. */
public class OficioSolicitudLiberacionVENg extends GeneradorOficio {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioSolicitudLiberacionVENg.class);
    
    /** Tamaño de letra del contenido de la tabla del archivo */
    private static final int FONT_SIZE_CONTENIDO = 10;

    /** Información de la solicitud. */
    private SolicitudLiberacionNg solicitud;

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
    public OficioSolicitudLiberacionVENg(ParametrosOficio pParametros) {
        solicitud = (SolicitudLiberacionNg) pParametros.getSolicitud();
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
            tablas.put(GeneradorOficio.EXCEL_LIBERACIONES, getTablaLiberaciones());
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

        if (solicitud.getRepresentanteLegal() != null) {
            variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL, VACIO);
        }

        // Fecha de Implementación. Cogemos la fecha más alta de todas las liberaciones.
        Date fImplementacion = solicitud.getLiberacionesSolicitadas().get(0).getFechaLiberacion();
        for (LiberacionSolicitadaNg libSol : solicitud.getLiberacionesSolicitadas()) {
            if (libSol.getFechaLiberacion().after(fImplementacion)) {
                fImplementacion = libSol.getFechaLiberacion();
            }
        }
        variables.put(FECHA_IMPLEMENTACION, FechasUtils.fechaToString(fImplementacion, "dd 'de' MMMM 'de' yyyy"));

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
     * Crea la tabla de Información de Liberaciones en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getTablaLiberaciones() {
        // Cabecera
        String[] headerText = {"Zona", "Desde el número (10 DÍGITOS)", "Hasta el número (10 DÍGITOS)", "TIPO", "IDO", "IDA"};

        // Tamaño de tabla
        int tableSize = 1; // Cabecera
        for (LiberacionSolicitadaNg libSol : solicitud.getLiberacionesSolicitadas()) {
            if (!libSol.getEstado().getCodigo().equals(EstadoLiberacionSolicitada.CANCELADO)) {
                tableSize++;
            }
        }

        // Tablas
        XWPFDocument doc = new XWPFDocument();
        XWPFTable table = doc.createTable(tableSize, headerText.length);
        CTTblPr tblPr = table.getCTTbl().getTblPr();
        CTJc jc = (tblPr.isSetJc() ? tblPr.getJc() : tblPr.addNewJc());
        jc.setVal(STJc.CENTER);

        try {
            // Cabecera
            for (int i = 0; i < headerText.length; i++) {
                generaCelda(table.getRow(0).getCell(i), headerText[i], 10, true);
            }

            // Contenido de la tabla
            int fila = 1; // Empezamos despúes de la cabecera
            for (LiberacionSolicitadaNg libSol : solicitud.getLiberacionesSolicitadas()) {
                if (!libSol.getEstado().getCodigo().equals(EstadoLiberacionSolicitada.CANCELADO)) {
                    
                	// Zona
                	generaCeldaAlineada(table.getRow(fila).getCell(0), libSol.getRegion() != null && libSol.getRegion().getIdRegion() != null ?
                    		libSol.getRegion().getIdRegion().toString() : "", 
                    		FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    
                    // Inicio de Serie
                    generaCeldaAlineada(table.getRow(fila).getCell(1), 
                    		String.valueOf(libSol.getCdgNir()) + libSol.getIdSerieAsString() + StringUtils.leftPad(libSol.getNumInicio(), 4, '0'),
                    		FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    
                    generaCeldaAlineada(table.getRow(fila).getCell(2), 
                    		String.valueOf(libSol.getCdgNir()) + libSol.getIdSerieAsString() + StringUtils.leftPad(libSol.getNumFinal(), 4, '0'), 
                    		FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // Tipo de Red
                    String tipoRed = getTipoRed(libSol.getTipoRed(), libSol.getTipoModalidad());
                    generaCeldaAlineada(table.getRow(fila).getCell(3), tipoRed, 
                    		FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // IDO_PNN
                    if (libSol.getIdoPnn() != null) {
                    	generaCeldaAlineada(table.getRow(fila).getCell(4), libSol.getIdoPnn().toString(), 
                    			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    } else {
                    	generaCeldaAlineada(table.getRow(fila).getCell(4), "", 
                    			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    }

                    // IDA_PNN
                    if (libSol.getIdaPnn() != null) {
                    	generaCeldaAlineada(table.getRow(fila).getCell(5), libSol.getIdaPnn().toString(), 
                    			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    } else {
                    	generaCeldaAlineada(table.getRow(fila).getCell(5), "", 
                    			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    }

                    fila++;
                }
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e.getMessage());
        }

        return table;
    }
}
