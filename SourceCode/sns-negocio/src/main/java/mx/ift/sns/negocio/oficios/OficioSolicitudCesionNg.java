package mx.ift.sns.negocio.oficios;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;

import mx.ift.sns.modelo.ng.CesionSolicitadaNg;
import mx.ift.sns.modelo.ng.SolicitudCesionNg;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.oficios.TipoRol;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.utils.FuncionesGenerales;
import mx.ift.sns.utils.date.FechasUtils;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TextAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Proporciona los métodos para la generación del oficio de Solicitud de Cesión. */
public class OficioSolicitudCesionNg extends GeneradorOficio {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioSolicitudCesionNg.class);

    /** Tamaño de letra del contenido de la tabla del archivo */
    private static final int FONT_SIZE_CONTENIDO = 10;
    
    /** Información de la solicitud. */
    private SolicitudCesionNg solicitud;

    /** Información del destinatario. */
    private TipoDestinatario destinatario;

    /** TIpo de Rol. */
    private TipoRol tipoRol;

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
    public OficioSolicitudCesionNg(ParametrosOficio pParametros) {
        solicitud = (SolicitudCesionNg) pParametros.getSolicitud();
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
            this.cargaVariablesCedula();
            break;
        case TipoDestinatario.ACTA_CIRCUNSTANCIADA:
            this.cargaVariablesActa();
            break;
        case TipoDestinatario.AVISO_PST: // Mismas que PST Solicitante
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
     * Carga las variables a sustituir en los documentos de cédula de notificación para Cesiones.
     */
    private void cargaVariablesCedula() {
        variables.put(MES, FechasUtils.fechaToString(fechaOficio, "MMMM"));
        variables.put(MES_ANIO, FechasUtils.fechaToString(fechaOficio, "MMMM yyyy"));
        // variables.put(FECHA_OFICIO, FechasUtils.fechaToString(fechaOficio, "dd 'de' MMMM 'de' yyyy"));

        if (tipoRol != null && tipoRol.getCdg().equals(TipoRol.TIPO_ROL_CESIONARIO)) {
            variables.put(CONCESIONARIO, solicitud.getProveedorCesionario().getNombre());
            variables.put(CALLE, solicitud.getProveedorCesionario().getCalle());
            variables.put(COLONIA, solicitud.getProveedorCesionario().getColonia());
            variables.put(CP, solicitud.getProveedorCesionario().getCp());
            variables.put(ENTIDAD, solicitud.getProveedorCesionario().getCiudad());
        } else {
            variables.put(CONCESIONARIO, solicitud.getProveedorSolicitante().getNombre());
            variables.put(CALLE, solicitud.getProveedorSolicitante().getCalle());
            variables.put(COLONIA, solicitud.getProveedorSolicitante().getColonia());
            variables.put(CP, solicitud.getProveedorSolicitante().getCp());
            variables.put(ENTIDAD, solicitud.getProveedorSolicitante().getCiudad());
        }
    }

    /**
     * Carga las variables a sustituir en los documentos de acta circunstanciada para Cesiones.
     */
    private void cargaVariablesActa() {
        // variables.put(FECHA_OFICIO, FechasUtils.fechaToString(fechaOficio, "dd 'de' MMMM 'de' yyyy"));

        if (tipoRol != null && tipoRol.getCdg().equals(TipoRol.TIPO_ROL_CESIONARIO)) {
            variables.put(CONCESIONARIO, solicitud.getProveedorCesionario().getNombre());
            variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegalCesionario().getNombre());
        } else {
            variables.put(CONCESIONARIO, solicitud.getProveedorSolicitante().getNombre());
            variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
        }
    }

    /**
     * Carga las variables a sustituir en los oficios de PST Solicititante y Resto PSTs.
     */
    private void cargaVariablesOficio() {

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
            variables.put(REPRESENTANTE_LEGAL, VACIO);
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
     * Crea la tabla de Información de Cesiones en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getTablaCesionesCedente() {
        // Cabecera
        String[] headerText = {"Zona", "NUM. INICIAL", "NUM. FINAL", "TIPO", "IDO", "IDA"};

        // Tamaño de tabla
        int tableSize = 3; // Cabeceras
        for (CesionSolicitadaNg cesSol : solicitud.getCesionesSolicitadas()) {
            if (!cesSol.getEstado().getCodigo().equals(EstadoCesionSolicitada.CANCELADO)) {
                tableSize++;
            }
        }

        // Tablas
        XWPFDocument doc = new XWPFDocument();
        XWPFTable table = doc.createTable(tableSize, headerText.length);

        try {
            XWPFTableCell firstCell = table.getRow(0).getCell(0);
            XWPFParagraph cellParagraph = firstCell.getParagraphs().get(0);
            cellParagraph.setAlignment(ParagraphAlignment.CENTER);
            generaCelda(firstCell, "TABLA 1", 12, true);

            XWPFTableCell secondCell = table.getRow(1).getCell(0);
            cellParagraph = secondCell.getParagraphs().get(0);
            cellParagraph.setAlignment(ParagraphAlignment.CENTER);
            String empresa = "NUMERACIÓN ASIGNADA A LA EMPRESA "
                    + solicitud.getProveedorSolicitante().getNombre().toUpperCase();
            generaCelda(secondCell, empresa, 12, true);

            for (int i = 0; i < headerText.length; i++) {
                generaCelda(table.getRow(2).getCell(i), headerText[i], 10, true);
            }

            // Contenido de la tabla
            int fila = 3; // Empezamos despúes de la cabecera
            for (CesionSolicitadaNg cesSol : solicitud.getCesionesSolicitadas()) {
                if (!cesSol.getEstado().getCodigo().equals(EstadoCesionSolicitada.CANCELADO)) {

                    // Zona
                	generaCeldaAlineada(table.getRow(fila).getCell(0), cesSol.getRegion() != null && cesSol.getRegion().getIdRegion() != null ?
                    		cesSol.getRegion().getIdRegion().toString() : "", FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // Inicio de Serie
                    generaCelda(table.getRow(fila).getCell(1), 
                    		String.valueOf(cesSol.getCdgNir()) + cesSol.getSnaAsString() + StringUtils.leftPad(cesSol.getNumInicio(), 4, '0'), 
                    		FONT_SIZE_CONTENIDO, false);

                    // Final de Serie
                    generaCelda(table.getRow(fila).getCell(2), 
                    		String.valueOf(cesSol.getCdgNir()) + cesSol.getSnaAsString() + StringUtils.leftPad(cesSol.getNumFinal(), 4, '0'), 
                    		FONT_SIZE_CONTENIDO, false);

                    // Tipo de Red
                    String tipoRed = getTipoRed(cesSol.getTipoRed(), cesSol.getTipoModalidad());
                    generaCeldaAlineada(table.getRow(fila).getCell(3), tipoRed, 
                    		FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // IDO_PNN
                    if (cesSol.getIdoPnn() != null) {
                    	generaCeldaAlineada(table.getRow(fila).getCell(4), String.valueOf(FuncionesGenerales.formatIdoIdaToSring(cesSol.getIdoPnn())), 
                    			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    } else {
                    	generaCeldaAlineada(table.getRow(fila).getCell(4), "", 
                    			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    }

                    // IDA_PNN
                    if (cesSol.getIdaPnn() != null) {
                    	generaCeldaAlineada(table.getRow(fila).getCell(5), String.valueOf(FuncionesGenerales.formatIdoIdaToSring(cesSol.getIdaPnn())), 
                    			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    } else {
                    	generaCeldaAlineada(table.getRow(fila).getCell(5), "", 
                    			FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    }

                    fila++;
                }
            }

            // Aplicamos Merge a las filas de cabecera
            fusionarCeldas(table, 0, 0, headerText.length);
            fusionarCeldas(table, 1, 0, headerText.length);

        } catch (Exception e) {
            LOGGER.debug("Error inesperado", e.getMessage());
        }

        return table;
    }

    /**
     * Crea la tabla de Información de Cesiones en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getTablaCesionesCesionario() {
        // Cabecera
        String[] headerText = {"Zona", "NUM. INICIAL", "NUM. FINAL", "TIPO", "IDO", "IDA",
                "*FECHA DE APLICACIÓN DE LA CESIÓN EN EL PLAN NACIONAL DE NUMERACIÓN"};

        // Tamaño de tabla
        int tableSize = 3; // Cabeceras
        for (CesionSolicitadaNg cesSol : solicitud.getCesionesSolicitadas()) {
            if (!cesSol.getEstado().getCodigo().equals(EstadoCesionSolicitada.CANCELADO)) {
                tableSize++;
            }
        }

        XWPFDocument doc = new XWPFDocument();
        XWPFTable table = doc.createTable(tableSize, headerText.length);
        try {
            XWPFTableCell firstCell = table.getRow(0).getCell(0);
            XWPFParagraph cellParagraph = firstCell.getParagraphs().get(0);
            cellParagraph.setAlignment(ParagraphAlignment.CENTER);
            generaCelda(firstCell, "TABLA 2", 12, true);

            XWPFTableCell secondCell = table.getRow(1).getCell(0);
            cellParagraph = secondCell.getParagraphs().get(0);
            cellParagraph.setAlignment(ParagraphAlignment.CENTER);
            String emprea = "NUMERACIÓN ASIGNADA A LA EMPRESA "
                    + solicitud.getProveedorCesionario().getNombre().toUpperCase();
            generaCelda(secondCell, emprea, 12, true);

            for (int i = 0; i < headerText.length; i++) {
                generaCelda(table.getRow(2).getCell(i), headerText[i], 10, true);
            }

            // Contenido de la tabla
            int fila = 3; // Empezamos despúes de la cabecera
            for (CesionSolicitadaNg cesSol : solicitud.getCesionesSolicitadas()) {
                if (!cesSol.getEstado().getCodigo().equals(EstadoCesionSolicitada.CANCELADO)) {
                    
                    // Zona
                	generaCeldaAlineada(table.getRow(fila).getCell(0), cesSol.getRegion() != null && cesSol.getRegion().getIdRegion() != null ?
                    		cesSol.getRegion().getIdRegion().toString() : "", FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // Inicio de Serie
                    generaCelda(table.getRow(fila).getCell(1), 
                    		String.valueOf(cesSol.getCdgNir()) + cesSol.getSnaAsString() + StringUtils.leftPad(cesSol.getNumInicio(), 4, '0'), 
                    		FONT_SIZE_CONTENIDO, false);

                    // Final de Serie
                    generaCelda(table.getRow(fila).getCell(2), 
                    		String.valueOf(cesSol.getCdgNir()) + cesSol.getSnaAsString() + StringUtils.leftPad(cesSol.getNumFinal(), 4, '0'), 
                    		FONT_SIZE_CONTENIDO, false);

                    // Tipo de Red
                    String tipoRed = getTipoRed(cesSol.getTipoRed(), cesSol.getTipoModalidad());
                    generaCeldaAlineada(table.getRow(fila).getCell(3), tipoRed, FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // Enrutamiento final de la numeración
                    String[] enrutamiento = getEnrutamientoProgramado(cesSol);
                    
                    String enrutamientoCero = null;
                    if(!enrutamiento[0].isEmpty()) {
                    	enrutamientoCero = String.valueOf(FuncionesGenerales.formatIdoIdaToSring(new BigDecimal(enrutamiento[0])));
                    }
                    LOGGER.info("paso enrutamiento");

                    String enrutamientoUno = null;
                    if(!enrutamiento[1].isEmpty()) {
                    	enrutamientoUno = String.valueOf(FuncionesGenerales.formatIdoIdaToSring(new BigDecimal(enrutamiento[1])));
                    }
                    LOGGER.info("paso enrutamientouno");

                    // IDO_PNN que va a tener cuando se aplique la cesión.
                    generaCeldaAlineada(table.getRow(fila).getCell(4), enrutamientoCero, FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    // IDA_PNN que va a tener cuando se aplique la cesión.
                    generaCeldaAlineada(table.getRow(fila).getCell(5), enrutamientoUno, FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);
                    

            		Calendar calendar = Calendar.getInstance();  //crea un objeto de tipo Calendar con fecha y hora actuales
            		calendar.setTime(cesSol.getFechaCesion());  //se establece la fecha deseada en el objeto Calendar
            		calendar.add(Calendar.DAY_OF_YEAR, 1);  //se suma un día a la fecha establecida
            		Date nuevaFecha = calendar.getTime();

                 // Fecha de Implementación
                    generaCeldaAlineada(table.getRow(fila).getCell(6),
                            FechasUtils.fechaToString(nuevaFecha), FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                    fila++;
                }
            }

            // Aplicamos Merge a las filas de cabecera
            fusionarCeldas(table, 0, 0, headerText.length);
            fusionarCeldas(table, 1, 0, headerText.length);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e.getMessage());
        }

        return table;
    }

    /**
     * Indica el IDO_PNN que va a tener la numeración cuando se aplique la cesión programada.
     * @param pCesSol Información de la solicitud de cesión.
     * @return IDO_PNN(1) e IDA_PNN(2) futuro de la numeración.
     */
    private String[] getEnrutamientoProgramado(CesionSolicitadaNg pCesSol) {
        String[] enrutamiento = {"", ""};
        Proveedor pst = pCesSol.getProveedorCesionario();
        try {
            // Diferenciamos entre Proveedor Cesionario Concesionario o Comercialziadora
            if (pst.getTipoProveedor().getCdg().equals(TipoProveedor.COMERCIALIZADORA)) {

                // Cesión Comercializadora - Comercializadora
                // Ida del Cesionario, Ido del Concesionario del Convenio del Ceseionario.
                enrutamiento[1] = String.valueOf(pCesSol.getProveedorCesionario().getIda());
                enrutamiento[0] = String.valueOf(pCesSol.getConvenioCesionario().getProveedorConcesionario().getIdo());

            } else if (pst.getTipoProveedor().getCdg().equals(TipoProveedor.CONCESIONARIO)) {

                // Cesión Comercializadora - Concesionario
                // Ido e Ida de Rango igual al Ido del Proveedor Cesionario
                enrutamiento[1] = String.valueOf(pCesSol.getProveedorCesionario().getIdo());
                enrutamiento[0] = String.valueOf(pCesSol.getProveedorCesionario().getIdo());

            } else {

                // Cesión Comercializadora - Ambos
                enrutamiento[1] = String.valueOf(pCesSol.getProveedorCesionario().getIdo());

                if (pCesSol.getUsarIdoCesionario() != null) {
                    // Se puede utilizar el IDO Propio
                    if (pCesSol.getUsarIdoCesionario().equals("S")) {
                        enrutamiento[0] = String.valueOf(pCesSol.getProveedorCesionario().getIdo());
                    }
                }

                if (pCesSol.getUsarConvenioConcesionario() != null) {
                    // Se puede utilizar el IDO de un Concesionario con el que se tenga convenio
                    if (pCesSol.getUsarConvenioConcesionario().equals("S")) {
                        enrutamiento[0] =
                                String.valueOf(pCesSol.getConvenioCesionario().getProveedorConcesionario().getIdo());

                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado: ", e.getMessage());
        }

        return enrutamiento;
    }
}
