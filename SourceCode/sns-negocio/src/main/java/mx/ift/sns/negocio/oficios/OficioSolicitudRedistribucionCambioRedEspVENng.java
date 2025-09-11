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

import mx.ift.sns.modelo.nng.IntegracionCIRRedistribuidosRedEspNg;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosRedEspNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedEspNng;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.EstadoRedistribucionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.utils.date.FechasUtils;

/** Proporciona los métodos para la generación del oficio de Solicitud de Redistribución. */
public class OficioSolicitudRedistribucionCambioRedEspVENng extends GeneradorOficio {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioSolicitudRedistribucionCambioRedEspVENng.class);

    /** Información de la solicitud. */
    private SolicitudIntegracionCIRRedEspNng solicitud;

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
    public OficioSolicitudRedistribucionCambioRedEspVENng(ParametrosOficio pParametros) {
        solicitud = (SolicitudIntegracionCIRRedEspNng) pParametros.getSolicitud();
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
        case TipoDestinatario.AVISO_PST: // Mismas que PST Solicitante
        case TipoDestinatario.PST_SOLICITANTE:
            this.cargaVariablesOficio();
            tablas.put(GeneradorOficio.EXCEL_REDIST_DESPUES, this.getTablaRedistDespues());
            tablas.put(GeneradorOficio.EXCEL_REDIST_ANTES, this.getTablaRedistAntes());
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
    	
    	variables.put(FOLIO_VE, String.valueOf(solicitud.getIdTramiteControl()));
    	
    	//Se comenta dado que la fecha de la fecha de utilización se mostraba la fecha de solicitud.
    	//Se mapea correctamente debido a que el trámite H3120 presentaba mal la fecha
//    	variables.put(FECHA_INICIO_UTILIZACION,
//                FechasUtils.fechaToString(solicitud.getFechaAsignacion(), "dd 'de' MMMM 'de' yyyy"));

        if (solicitud.getRepresentanteLegal() != null) {
            variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL, VACIO);
        }

        if (!StringUtils.isEmpty(textoAdicional)) {
            variables.put(TEXTO_ADICIONAL, textoAdicional);
        } else {
            variables.put(TEXTO_ADICIONAL, GeneradorOficio.VACIO);
        }
        
        /* se añade al varClasificacionArchivistica */
        if (solicitud.getClasificacionArchivistica() != null) {
            variables.put(CLASIFICACION_ARCHIVISTICA, solicitud.getClasificacionArchivistica().getClasificacion());
        } else {
            variables.put(CLASIFICACION_ARCHIVISTICA, GeneradorOficio.VACIO);
        }

    }

    /**
     * Crea la tabla de Información de Redistribuciones en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getTablaRedistDespues() {
        // Cabecera
        String[] headerText = {"CLAVE", "NUM. INICIAL",
                "NUM. FINAL", "CANTIDAD", "IDO", "IDA"};

        // Tamaño de tabla
        int tableSize = 2; // Cabeceras
        for (IntegracionCIRSolicitadosRedEspNng redSol : solicitud.getIntegracionCIRSolicitadosRedEspNng()) {
            if (!redSol.getEstatus().getCodigo().equals(EstadoRedistribucionSolicitada.CANCELADO)) {
                tableSize++;
            }
        }

        // Tablas
        XWPFDocument doc = new XWPFDocument();
        XWPFTable table = doc.createTable(tableSize, headerText.length);

        try {
            // Primera cabecera de la tabla
            XWPFTableCell firstCell = table.getRow(0).getCell(0);
            XWPFParagraph cellParagraph = firstCell.getParagraphs().get(0);
            cellParagraph.setAlignment(ParagraphAlignment.CENTER);
            generaCelda(firstCell, "NUMERACIÓN CAMBIADA", 12, true);

            // Cabecera
            for (int i = 0; i < headerText.length; i++) {
                generaCelda(table.getRow(1).getCell(i), headerText[i], 10, true);
            }

            // Contenido de la tabla
            int fila = 2; // Empezamos despúes de la cabecera
            for (IntegracionCIRSolicitadosRedEspNng redSol : solicitud.getIntegracionCIRSolicitadosRedEspNng()) {
                if (!redSol.getEstatus().getCodigo().equals(EstadoRedistribucionSolicitada.CANCELADO)) {

                	// Clave de Servicio
                    generaCelda(table.getRow(fila).getCell(0), redSol.getIdClaveServicio().toString(), 10, false);

                    // Numeración a 10 digitos inicio
                    generaCelda(table.getRow(fila).getCell(1), redSol.getIdClaveServicio().toString()+
                    		StringUtils.leftPad(redSol.getSna().toString(), 3, '0')+redSol.getNumInicio(), 10, false);

                    // Numeración a 10 digitos final
                    generaCelda(table.getRow(fila).getCell(2), redSol.getIdClaveServicio().toString()+
                    		StringUtils.leftPad(redSol.getSna().toString(), 3, '0')+redSol.getNumFinal(), 10, false);
                    
                    // Cantidad
                    int cantidad = (redSol.getNumFinalAsInt() - redSol.getNumInicioAsInt()) + 1;
                    generaCeldaAlineada(table.getRow(fila).getCell(3), String.valueOf(cantidad), 10, false, 
                    		ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    
                    // IDO
                    generaCeldaAlineada(table.getRow(fila).getCell(4), String.valueOf(redSol.getCodigoConcesionario().getCodigo()), 10, false, 
                    		ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    
                    // IDA
                   	generaCeldaAlineada(table.getRow(fila).getCell(5), String.valueOf(redSol.getCodigoPst().getCodigo()), 10, false, 
                   			ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    fila++;
                }
            }

            // Aplicamos Merge a las filas de cabecera
            fusionarCeldas(table, 0, 0, headerText.length);

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
        }

        return table;
    }

    /**
     * Crea la tabla de Información de Redistribuciones en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getTablaRedistAntes() {
        // Cabecera
        String[] headerText = {"CLAVE", "NUM. INICIAL",
                "NUM. FINAL", "CANTIDAD", "IDO", "IDA"};

        // Tamaño de tabla
        int tableSize = solicitud.getIntegracionesCIRRedistribuidasRedEspNng().size() + 2;

        // Tablas
        XWPFDocument doc = new XWPFDocument();
        XWPFTable table = doc.createTable(tableSize, headerText.length);

        try {
            // Primera cabecera de la tabla
            XWPFTableCell firstCell = table.getRow(0).getCell(0);
            XWPFParagraph cellParagraph = firstCell.getParagraphs().get(0);
            cellParagraph.setAlignment(ParagraphAlignment.CENTER);
            generaCelda(firstCell, "NUMERACIÓN A CAMBIAR", 12, true);

            // Cabecera
            for (int i = 0; i < headerText.length; i++) {
                generaCelda(table.getRow(1).getCell(i), headerText[i], 10, true);
            }

            // Contenido de la tabla
            int fila = 2; // Empezamos despúes de la cabecera
            for (IntegracionCIRRedistribuidosRedEspNg numRed : solicitud.getIntegracionesCIRRedistribuidasRedEspNng()) {

            	// Clave de Servicio
                generaCelda(table.getRow(fila).getCell(0), numRed.getRedistribucionSolicitada().getIdClaveServicio().toString(), 10, false);

                // Numeración a 10 digitos inicio
                generaCelda(table.getRow(fila).getCell(1), numRed.getRedistribucionSolicitada().getIdClaveServicio().toString()+
                		StringUtils.leftPad(numRed.getRedistribucionSolicitada().getSna().toString(), 3, '0')+
                		numRed.getRedistribucionSolicitada().getNumInicio(), 10, false);

                // Numeración a 10 digitos final
                generaCelda(table.getRow(fila).getCell(2), numRed.getRedistribucionSolicitada().getIdClaveServicio().toString()+
                		StringUtils.leftPad(numRed.getRedistribucionSolicitada().getSna().toString(), 3, '0')+
                		numRed.getRedistribucionSolicitada().getNumFinal(), 10, false);
                
                // Cantidad
                int cantidad = (numRed.getRedistribucionSolicitada().getNumFinalAsInt() - numRed.getRedistribucionSolicitada().getNumInicioAsInt()) + 1;
                generaCeldaAlineada(table.getRow(fila).getCell(3), String.valueOf(cantidad), 10, false, 
                		ParagraphAlignment.CENTER, TextAlignment.CENTER);
                
                // IDO
//                generaCeldaAlineada(table.getRow(fila).getCell(4), String.valueOf(numRed.getCodigoConcesionario().getCodigo()), 10, false, 
//                		ParagraphAlignment.CENTER, TextAlignment.CENTER);
                
                generaCeldaAlineada(table.getRow(fila).getCell(4), String.valueOf(numRed.getConcesionarioAnterior().getIdo()), 10, false, 
                		ParagraphAlignment.CENTER, TextAlignment.CENTER);
                
                // IDA
               	generaCeldaAlineada(table.getRow(fila).getCell(5), String.valueOf(numRed.getRedistribucionSolicitada().getCodigoPst().getCodigo()), 10, false, 
               			ParagraphAlignment.CENTER, TextAlignment.CENTER);

                fila++;
            }

            // Aplicamos Merge a las filas de cabecera
            fusionarCeldas(table, 0, 0, headerText.length);

        } catch (Exception e) {
            LOGGER.error("Error inesperado: ", e);
        }

        return table;
    }
}
