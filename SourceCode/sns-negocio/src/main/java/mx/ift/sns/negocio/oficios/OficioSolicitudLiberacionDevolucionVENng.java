package mx.ift.sns.negocio.oficios;

import java.util.Calendar;
import java.util.Date;

import mx.ift.sns.modelo.nng.LiberacionSolicitadaNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionNng;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.utils.date.FechasUtils;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TextAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Proporciona los métodos para la generación del oficio de Solicitud de Liberación No Geográfica. */
public class OficioSolicitudLiberacionDevolucionVENng extends GeneradorOficio {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioSolicitudLiberacionDevolucionVENng.class);
    
    /** Tamaño de letra del contenido de la tabla del archivo */
    private static final int FONT_SIZE_CONTENIDO = 10;

    /** Información de la solicitud. */
    private SolicitudLiberacionNng solicitud;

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
    public OficioSolicitudLiberacionDevolucionVENng(ParametrosOficio pParametros) {
        solicitud = (SolicitudLiberacionNng) pParametros.getSolicitud();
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

        if (solicitud.getRepresentanteSuplente() != null) {
            variables.put(REPRESENTANTE_LEGAL_SUPLENTE, solicitud.getRepresentanteSuplente().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL_SUPLENTE, VACIO);
        }

        // Fecha de Implementación. Cogemos la fecha más alta de todas las liberaciones.
        Date fImplementacion = solicitud.getLiberacionesSolicitadas().get(0).getFechaLiberacion();
        for (LiberacionSolicitadaNng libSol : solicitud.getLiberacionesSolicitadas()) {
            if (libSol.getFechaLiberacion().after(fImplementacion)) {
                fImplementacion = libSol.getFechaLiberacion();
            }
        }
               
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(fImplementacion);
        calendar.add(Calendar.DATE, 1); 
        Date fImplementacionDiaExtra = calendar.getTime();
        variables.put(FECHA_IMPLEMENTACION, FechasUtils.fechaToString(fImplementacionDiaExtra, "dd 'de' MMMM 'de' yyyy"));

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
        String[] headerText = {"CLAVE DE SERVICIO", "NUM. INICIAL (10 DÍGITOS)", "NUM. FINAL(10 DÍGITOS)", "IDO/IDA PST ASIGNATARIO", "IDO/IDD CONCESIONARIO RED"};

        // Tamaño de tabla
        int tableSize = 1; // Cabecera
        for (LiberacionSolicitadaNng libSol : solicitud.getLiberacionesSolicitadas()) {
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
            for (LiberacionSolicitadaNng libSol : solicitud.getLiberacionesSolicitadas()) {
                if (!libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.CANCELADO)) {

                    // Clave de Servicio
                	generaCeldaAlineada(table.getRow(fila).getCell(0), libSol.getIdClaveServicio().toString(), 
                    		FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // Numeracion inicio a 10 digitos
                    generaCelda(table.getRow(fila).getCell(1), libSol.getIdClaveServicio().toString()+
                    		StringUtils.leftPad(libSol.getSna().toString(), 3, '0')+libSol.getNumInicio(), FONT_SIZE_CONTENIDO, false);

                    // Numeracion final a 10 digitos
                    generaCelda(table.getRow(fila).getCell(2), libSol.getIdClaveServicio().toString()+
                    		StringUtils.leftPad(libSol.getSna().toString(), 3, '0')+libSol.getNumFinal(), FONT_SIZE_CONTENIDO, false);

                    // IDO
                    if (libSol.getProveedorCesionario().getIdo() != null) {
                    	generaCeldaAlineada(table.getRow(fila).getCell(3), String.valueOf(libSol.getProveedorCesionario().getIdo()), 
                    			FONT_SIZE_CONTENIDO, false,ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    // IDA
                    } else if (libSol.getProveedorCesionario().getIda() != null) {
                    	generaCeldaAlineada(table.getRow(fila).getCell(3), String.valueOf(libSol.getProveedorCesionario().getIda()), 
                    			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    } else {
                    	generaCeldaAlineada(table.getRow(fila).getCell(3), "", 
                    			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    }
                    
                    // CONCESIONARIO DE RED
                    if (libSol.getProveedorConcesionario().getIdo() != null) {
                    	generaCeldaAlineada(table.getRow(fila).getCell(4), String.valueOf(libSol.getProveedorConcesionario().getIdo()), 
                    			FONT_SIZE_CONTENIDO, false,ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    }  else {
                    	generaCeldaAlineada(table.getRow(fila).getCell(4), "", 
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
