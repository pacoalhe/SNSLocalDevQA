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

import mx.ift.sns.modelo.ng.NumeracionRedistribuida;
import mx.ift.sns.modelo.ng.RedistribucionSolicitadaNg;
import mx.ift.sns.modelo.ng.SolicitudRedistribucionNg;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.EstadoRedistribucionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.utils.date.FechasUtils;

/** Proporciona los métodos para la generación del oficio de Solicitud de Redistribución. */
public class OficioSolicitudRedistribucionVENg extends GeneradorOficio {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioSolicitudRedistribucionVENg.class);

    /** Información de la solicitud. */
    private SolicitudRedistribucionNg solicitud;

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
    public OficioSolicitudRedistribucionVENg(ParametrosOficio pParametros) {
        solicitud = (SolicitudRedistribucionNg) pParametros.getSolicitud();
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

    	variables.put(FECHA_INICIO_UTILIZACION,
                FechasUtils.fechaToString(solicitud.getFechaAsignacion(), "dd 'de' MMMM 'de' yyyy"));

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
        String[] headerText = {"ZONA", "NUM. INICIAL",
                "NUM. FINAL", "CANTIDAD", "IDO", "IDA", "MODALIDAD"};

        // Tamaño de tabla
        int tableSize = 2; // Cabeceras
        for (RedistribucionSolicitadaNg redSol : solicitud.getRedistribucionesSolicitadas()) {
            if (!redSol.getEstado().getCodigo().equals(EstadoRedistribucionSolicitada.CANCELADO)) {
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
            for (RedistribucionSolicitadaNg redSol : solicitud.getRedistribucionesSolicitadas()) {
                if (!redSol.getEstado().getCodigo().equals(EstadoRedistribucionSolicitada.CANCELADO)) {
                    // Nir
                	generaCeldaAlineada(table.getRow(fila).getCell(0), "" + String.valueOf(redSol.getCdgNir()).charAt(0), 10,
                            false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // Inicio de Serie
                    int numeroDeCeros = redSol.getNumInicio().equalsIgnoreCase("0") ? 5 : 4;
                    String nInicial = String.valueOf(redSol.getCdgNir()) + redSol.getSna() + StringUtils
                            .leftPad(redSol.getNumInicio(), numeroDeCeros - redSol.getNumInicio().length(), '0');
                    generaCeldaAlineada(table.getRow(fila).getCell(1), nInicial, 10, false, 
                    		ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // Final de Serie
                    String nFinal = String.valueOf(redSol.getCdgNir()) + redSol.getSna()
                            + StringUtils.leftPad(redSol.getNumFinal(), 4 - redSol.getNumFinal().length(), '0');
                    generaCeldaAlineada(table.getRow(fila).getCell(2), nFinal, 10, false, 
                    		ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // Cantidad
                    int cantidad = (redSol.getNumFinalAsInt() - redSol.getNumInicioAsInt()) + 1;
                    generaCeldaAlineada(table.getRow(fila).getCell(3), String.valueOf(cantidad), 10, false, 
                    		ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // IDO_PNN
                    if (redSol.getIdoPnn() != null) {
                        generaCeldaAlineada(table.getRow(fila).getCell(4), String.valueOf(redSol.getIdoPnn()), 10, false, 
                        		ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    } else {
                    	generaCeldaAlineada(table.getRow(fila).getCell(4), "", 10, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    }

                    // IDA_PNN
                    if (redSol.getIdaPnn() != null) {
                    	generaCeldaAlineada(table.getRow(fila).getCell(5), String.valueOf(redSol.getIdaPnn()), 10, 
                    			false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    } else {
                    	generaCeldaAlineada(table.getRow(fila).getCell(5), "", 10, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    }

                    // Tipo de Modalidad
                    String tipoRed = getTipoRed(redSol.getTipoRed(), redSol.getTipoModalidad());
                    generaCeldaAlineada(table.getRow(fila).getCell(6), tipoRed, 10, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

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
        String[] headerText = {"ZONA", "NUM. INICIAL",
                "NUM. FINAL", "CANTIDAD", "IDO", "IDA", "MODALIDAD"};

        // Tamaño de tabla
        int tableSize = solicitud.getNumeracionesRedistribuidas().size() + 2;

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
            for (NumeracionRedistribuida numRed : solicitud.getNumeracionesRedistribuidas()) {
                // Nir
            	generaCeldaAlineada(table.getRow(fila).getCell(0),
                        "" + String.valueOf(numRed.getRedistribucionSolicitada().getCdgNir()).charAt(0), 10, 
                        false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                // Inicio de Serie
                int numeroDeCeros = numRed.getInicioRango().equalsIgnoreCase("0") ? 5 : 4;
                String nInicioR = String.valueOf(numRed.getRedistribucionSolicitada().getCdgNir())
                        + numRed.getRedistribucionSolicitada().getSna()
                        + StringUtils.leftPad(String.valueOf(numRed.getInicioRango()),
                                numeroDeCeros - String.valueOf(numRed.getInicioRango()).length(), '0');
                generaCeldaAlineada(table.getRow(fila).getCell(1), nInicioR, 10, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                // Final de Serie
                String nFinalR = String.valueOf(numRed.getRedistribucionSolicitada().getCdgNir())
                        + numRed.getRedistribucionSolicitada().getSna()
                        + StringUtils.leftPad(String.valueOf(numRed.getFinRango()),
                                4 - String.valueOf(numRed.getFinRango()).length(), '0');
                generaCeldaAlineada(table.getRow(fila).getCell(2), nFinalR, 10, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                // Cantidad
                int cantidad = (numRed.getNumFinalAsInt() - numRed.getNumInicioAsInt()) + 1;
                generaCeldaAlineada(table.getRow(fila).getCell(3), String.valueOf(cantidad), 10, 
                		false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                // IDO_PNN
                if (numRed.getRedistribucionSolicitada().getIdoPnn() != null) {
                	generaCeldaAlineada(table.getRow(fila).getCell(4),
                            String.valueOf(numRed.getRedistribucionSolicitada().getIdoPnn()), 10, 
                            false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                } else {
                	generaCeldaAlineada(table.getRow(fila).getCell(4), "", 10, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                }

                // IDA_PNN
                if (numRed.getRedistribucionSolicitada().getIdaPnn() != null) {
                	generaCeldaAlineada(table.getRow(fila).getCell(5),
                            String.valueOf(numRed.getRedistribucionSolicitada().getIdaPnn()), 10, 
                            false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                } else {
                	generaCeldaAlineada(table.getRow(fila).getCell(5), "", 10, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                }

                // Tipo de Modalidad
                String tipoRed = getTipoRed(numRed.getTipoRed(), numRed.getTipoModalidad());
                generaCeldaAlineada(table.getRow(fila).getCell(6), tipoRed, 10, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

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
