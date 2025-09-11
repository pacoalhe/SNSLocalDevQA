
package mx.ift.sns.negocio.oficios;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TextAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.utils.date.FechasUtils;

/**
 * Clase que permite la generación de oficios MNC
 * @author MAVO
 *
 */
public class OficioSolicitudLiberacionVeMNC extends GeneradorOficio {

	/** Logger de la clase. */
    private static final Logger logger = LoggerFactory.getLogger(OficioSolicitudLiberacionVeMNC.class);
    
    /** Tamaño de letra del contenido de la tabla del archivo */
    private static final int FONT_SIZE_CONTENIDO = 10;
    
    /**Solicitud de liberación**/
    private SolicitudLiberacionMnc solicitud;
    
    /** Información del destinatario. */
    private TipoDestinatario destinatario;

    /** Número de oficio asignado. */
    private String numeroOficio;

    /** Fecha de Oficio seleccionada. */
    private Date fechaOficio;

    /** Información Adicional. */
    private String textoAdicional;
    
    
	/**
	 * Constructor de la clase que permite inicializar los valores.
	 */
	public OficioSolicitudLiberacionVeMNC(ParametrosOficio pParametros) {
		solicitud = (SolicitudLiberacionMnc) pParametros.getSolicitud();
        destinatario = pParametros.getTipoDestinatario();
        numeroOficio = pParametros.getNumOficio();
        fechaOficio = pParametros.getFechaOficio();
        textoAdicional = pParametros.getTextoAdicional();
	}

	@Override
    public byte[] getDocumentoOficio(byte[] pPlantilla) throws Exception {

        // Carga de Variables comunes.
        cargaVariablesComunes(solicitud, numeroOficio, fechaOficio);

        // Indicador si el documento es para el solicitante
        boolean solicitante = true;
        // Carga de Variables específicas de cada tipo de documento.
        switch (destinatario.getCdg()) {
        case TipoDestinatario.CEDULA_NOTIFICACION:
            super.cargaVariablesCedula(fechaOficio);
            break;
        case TipoDestinatario.ACTA_CIRCUNSTANCIADA:
            super.cargaVariablesActa(solicitud, fechaOficio);
            break;
        case TipoDestinatario.RESTO_PST:
            solicitante = false;
        case TipoDestinatario.PST_SOLICITANTE:
            this.cargaVariablesOficio();
            tablas.put(GeneradorOficio.EXCEL_LIBERACION_MNC, getTablaLiberaciones());
            break;
        default:
            break;
        }

        // Documento de Oficio
        byte[] documentoOficio = actualizarVariablesOficio(pPlantilla, variables, tablas, header);
        return documentoOficio;
    }

   
    /**
     * Carga las variables a sustituir en los oficios de PST Solicititante y Resto PSTs.
     * @throws Exception error
     */
    private void cargaVariablesOficio() throws Exception {
    	
    	 if (solicitud.getIdTramiteControl() != null) {
    		 variables.put(FOLIO_VE, solicitud.getIdTramiteControl().toString());
         } else {
             variables.put(FOLIO_VE, VACIO);
         }
    	 
    	 if (solicitud.getRepresentanteLegal() != null) {
             variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
         } else {
             variables.put(REPRESENTANTE_LEGAL, VACIO);
         }

         if (solicitud.getRepresentanteSuplente() != null) {
             variables.put(REPRESENTANTE_LEGAL_SUPLENTE, solicitud.getRepresentanteSuplente().getNombre());
         } else {
             variables.put(REPRESENTANTE_LEGAL_SUPLENTE, VACIO);
         }

         // Fecha de Implementación. Cogemos la fecha más alta de todas las liberaciones.
         Date fImplementacion = solicitud.getLiberacionesSolicitadas().get(0).getFechaLiberacion();
         for (LiberacionSolicitadaMnc libSol : solicitud.getLiberacionesSolicitadas()) {
             if (libSol.getFechaLiberacion().after(fImplementacion)) {
                 fImplementacion = libSol.getFechaLiberacion();
             }
         }
         if (fImplementacion != null) {
        	 variables.put(FECHA_IMPLEMENTACION, FechasUtils.fechaToString(fImplementacion, "dd 'de' MMMM 'de' yyyy"));
         }else {
        	 variables.put(FECHA_IMPLEMENTACION, GeneradorOficio.VACIO);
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
     * Crea la tabla de Información de Liberaciones en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getTablaLiberaciones() {
        // Cabecera
        String[] headerText = {"MCC", "MNC", "MSIN"};

        // Tamaño de tabla
        int tableSize = 1; // Cabecera
        for (LiberacionSolicitadaMnc libSol : solicitud.getLiberacionesSolicitadas()) {
            if (!libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.CANCELADO)) {
                tableSize++;
            }
        }

        // Tablas
        XWPFDocument doc = new XWPFDocument();
        XWPFTable table = doc.createTable(tableSize, headerText.length);

        try {
            // Cabecera
            for (int i = 0; i < headerText.length; i++) {
                generaCelda(table.getRow(0).getCell(i), headerText[i], 10, true);
            }

            // Contenido de la tabla
            int fila = 1; // Empezamos despúes de la cabecera
            for (LiberacionSolicitadaMnc libSol : solicitud.getLiberacionesSolicitadas()) {
                if (!libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.CANCELADO)) {
                    // MCC
                	generaCeldaAlineada(table.getRow(fila).getCell(0), libSol.getMnc().getId().getIdMCC().toString(), 
                    		FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // MNC
                	generaCeldaAlineada(table.getRow(fila).getCell(1), libSol.getMnc().getId().getIdMNC().toString(), 
                			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // MSIN
                    generaCelda(table.getRow(fila).getCell(2), libSol.getMsinInicio(), FONT_SIZE_CONTENIDO, false);


                    fila++;
                }
            }

        } catch (Exception e) {
            logger.error("Error inesperado", e.getMessage());
        }

        return table;
    }
}
