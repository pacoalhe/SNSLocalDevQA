package mx.ift.sns.negocio.oficios;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TextAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTJc;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STJc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.NumeracionAsignada;
import mx.ift.sns.modelo.ng.SolicitudAsignacion;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.negocio.utils.FuncionesGenerales;
import mx.ift.sns.utils.date.FechasUtils;

/** Proporciona los métodos para la generación del oficio de Solicitud de Asignación. */
public class OficioSolicitudAsignacionVENg extends GeneradorOficio {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioSolicitudAsignacionVENg.class);

    /** Tamaño de letra del titulo de la tabla del archivo */
    private static final int FONT_SIZE_TITULO = 12;
    
    /** Tamaño de letra del subtitulo de la tabla del archivo */
    private static final int FONT_SIZE_SUBTITULO = 10;
    
    /** Tamaño de letra del contenido de la tabla del archivo */
    private static final int FONT_SIZE_CONTENIDO = 10;

    /** Información de la solicitud. */
    private SolicitudAsignacion solicitud;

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
    public OficioSolicitudAsignacionVENg(ParametrosOficio pParametros) {
        solicitud = (SolicitudAsignacion) pParametros.getSolicitud();
        destinatario = pParametros.getTipoDestinatario();
        numeroOficio = pParametros.getNumOficio();
        fechaOficio = pParametros.getFechaOficio();
        textoAdicional = pParametros.getTextoAdicional();
    }

    @Override
    public byte[] getDocumentoOficio(byte[] pPlantilla) throws Exception {

        // Carga de Variables comunes.
        cargaVariablesComunes(solicitud, numeroOficio, fechaOficio);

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
            tablas.put(GeneradorOficio.EXCEL_ASIGNACION, getTablaAsignaciones());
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

    	variables.put(FOLIO_VE, solicitud.getIdTramiteControl().toString());
    	
        variables.put(ATENCION, solicitud.getProveedorSolicitante().getNombre());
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

        if (solicitud.getProveedorSolicitante().getTipoRed().getCdg().equals(TipoRed.FIJA)) {
            variables.put(LEYENDA, "Telefonía Fija");
        } else if (solicitud.getProveedorSolicitante().getTipoRed().getCdg().equals(TipoRed.MOVIL)) {
            variables.put(LEYENDA, "Telefonía Móvil");
        } else {
            variables.put(LEYENDA, "Telefonía Fija/Móvil");
        }

        // Cantidad de numeración asignada
        int cantidadNumAsignada = 0;

        for (NumeracionAsignada numAsig : solicitud.getNumeracionAsignadas()) {
            cantidadNumAsignada += numAsig.getFinRangoAsInt() - numAsig.getInicioRangoAsInt() + 1;
        }

        variables.put(ASIGNADOS, String.valueOf(cantidadNumAsignada));
        
        //Clasificacion archivistica
        if (solicitud.getClasificacionArchivistica() != null) {
        	variables.put(CLASIFICACION_ARCHIVISTICA, solicitud.getClasificacionArchivistica().getClasificacion());
        } else {
        	variables.put(CLASIFICACION_ARCHIVISTICA, GeneradorOficio.VACIO);
        }
    }

    /**
     * Crea la tabla de Asignaciones en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getTablaAsignaciones() {
        // Cabecera
        String[] headerText = {"Zona", "Desde el número", "Hasta el número",
                "TIPO", "IDO", "IDA"};

        // Tablas
        XWPFDocument doc = new XWPFDocument();
        XWPFTable table = doc.createTable(solicitud.getNumeracionAsignadas().size() + 2, headerText.length);
        CTTblPr tblPr = table.getCTTbl().getTblPr();
        CTJc jc = (tblPr.isSetJc() ? tblPr.getJc() : tblPr.addNewJc());
        jc.setVal(STJc.CENTER);

        try {
            // Primera cabecera de la tabla
            XWPFTableCell firstCell = table.getRow(0).getCell(0);
            XWPFParagraph cellParagraph = firstCell.getParagraphs().get(0);
            cellParagraph.setAlignment(ParagraphAlignment.CENTER);
            generaCelda(firstCell, "Numeración asignada", FONT_SIZE_TITULO, true);

            // Segunda cabecera de la tabla
            for (int i = 0; i < headerText.length; i++) {

                generaCelda(table.getRow(1).getCell(i), headerText[i], FONT_SIZE_SUBTITULO, true);

            }

            // Contenido de la tabla
            int fila = 2; // Empezamos despúes de la cabecera
            for (NumeracionAsignada numAsig : solicitud.getNumeracionAsignadas()) {

                // Zona
            	generaCeldaAlineada(table.getRow(fila).getCell(0), numAsig.getRegion() != null && numAsig.getRegion().getIdRegion() != null ?
                		numAsig.getRegion().getIdRegion().toString() : "", FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                // Inicio de Rango
                generaCelda(table.getRow(fila).getCell(1), 
                		String.valueOf(numAsig.getNir().getCodigo()) + numAsig.getIdSerieInicialAsString() + 
                		StringUtils.leftPad(numAsig.getInicioRango(), 4, '0'), 
                		FONT_SIZE_CONTENIDO, false);

                // Final de Rango
                generaCelda(table.getRow(fila).getCell(2), 
                		String.valueOf(numAsig.getNir().getCodigo()) + numAsig.getIdSerieInicialAsString() + 
                		StringUtils.leftPad(numAsig.getFinRango(), 4, '0'), 
                		FONT_SIZE_CONTENIDO, false);

                // Tipo de Red
                generaCelda(table.getRow(fila).getCell(3), getTipoRed(
                					numAsig.getNumeracionSolicitada().getTipoRed(), 
                        			numAsig.getNumeracionSolicitada().getTipoModalidad()), FONT_SIZE_CONTENIDO, false);

                // IDO
                if (numAsig.getNumeracionSolicitada().getIdoPnn() != null) {
                	generaCeldaAlineada(table.getRow(fila).getCell(4),
                			FuncionesGenerales.formatIdoIdaToSring(numAsig.getNumeracionSolicitada().getIdoPnn()), FONT_SIZE_CONTENIDO, false, 
                            ParagraphAlignment.CENTER, TextAlignment.CENTER);
                } else {
                	generaCeldaAlineada(table.getRow(fila).getCell(4), "", FONT_SIZE_CONTENIDO, false, 
                			ParagraphAlignment.CENTER, TextAlignment.CENTER);
                }

                // IDA
                if (numAsig.getNumeracionSolicitada().getIdaPnn() != null) {
                	generaCeldaAlineada(table.getRow(fila).getCell(5),
                			FuncionesGenerales.formatIdoIdaToSring(numAsig.getNumeracionSolicitada().getIdaPnn()), FONT_SIZE_CONTENIDO, false, 
                            ParagraphAlignment.CENTER, TextAlignment.CENTER);
                } else {
                	generaCeldaAlineada(table.getRow(fila).getCell(5), "", FONT_SIZE_CONTENIDO, false, 
                			ParagraphAlignment.CENTER, TextAlignment.CENTER);
                }

                fila++;
            }

            // Aplicamos Merge a las filas de cabecera
            fusionarCeldas(table, 0, 0, headerText.length);

        } catch (Exception e) {
            LOGGER.debug("Error inesperado: " + e.getMessage());
        }

        return table;
    }

}
