package mx.ift.sns.negocio.oficios;

import java.util.Date;

import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TextAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTJc;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STJc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.negocio.cidn.devolucion.ISolicitudDevolucionService;
import mx.ift.sns.negocio.cidn.devolucion.SolicitudDevolucionService;
import mx.ift.sns.utils.date.FechasUtils;

/** Proporciona los métodos para la generación del oficio de Solicitud de Devolucion-Liberacion de Codigos Id Pst. */
public class OficioSolicitudDevLiberacionCodId extends GeneradorOficio {

    private ISolicitudDevolucionService devolucionService;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioSolicitudDevLiberacionCodId.class);

    /** Tamaño de letra del subtitulo de la tabla del archivo */
    private static final int FONT_SIZE_SUBTITULO = 11;

    /** Tamaño de letra del contenido de la tabla del archivo */
    private static final int FONT_SIZE_CONTENIDO = 10;

    /** Variables de sustitución en el documento. */
    private static final String DIRECCION_GENERAL = "varDireccionGeneral";

    /** Variables de sustitución en el documento. */
    private static final String CONCESIONARIO_DOS = "varProveedorConcesionario";

    /** Variables de sustitución en el documento. */
    private static final String PROVEEDOR_TITULO_UNO = "varProveedorTituloUno";

    /** Variables de sustitución en el documento. */
    private static final String PROVEEDOR_TITULO_DOS = "varProveedorTituloDos";

    /** Variables de sustitución en el documento. */
    private static final String PROVEEDOR_TITULO_TRES = "varProveedorTituloTres";

    /** Variables de sustitución en el documento. */
    private static final String PARRAFO_UNO_INMEDIATA = "varParrafoUnoInmediata";

    /** Variables de sustitución en el documento. */
    private static final String PARRAFO_DOS_INMEDIATA = "varParrafoDosInmediata";

    /** Variables de sustitución en el documento. */
    private static final String PARRAFO_TRES_INMEDIATA = "varParrafoTresInmediata";

    /** Variables de sustitución en el documento. */
    private static final String REPRESENTANTE_LEGAL_VALUE = "varRepresententateLegalValue";

    /** Variables de sustitución en el documento. */
    private static final String CP_VALUE = "varValueCP";

    /** Variables de sustitución en el documento. */
    private static final String ATTE_VALUE = "varAtte";

    /** Variables de sustitución en el documento. */
    private static final String PARRAFO_RESERVA_UNO = "varParrafoReservaUno";

    /** Variables de sustitución en el documento. */
    private static final String PARRAFO_RESERVA_DOS = "varParrafoReservaDos";

    /** Variables de sustitución en el documento. */
    private static final String PARRAFO_RESERVA_TRES = "varParrafoReservaTres";

    /** Variables de sustitución en el documento. */
    private static final String CLASIFICACION_ARCHIVISTICA_VALUE = "varClasificacionArchivoValue";

    /** Variables de sustitución en el documento. */
    private static final String FOLIO_VALUE = "varFolioValue";

    /** Variables de sustitución en el documento. */
    private static final String CODIGO_P = "varCodigoPostal";

    /** Variables de sustitución en el documento. */
    private static final String FECHA_RESERVA = "varReservaFecha";

    /** Variables de sustitución en el documento. */
    private static final String FECHA_IMPL = "varImplFecha";

    /** Información de la solicitud. */
    private SolicitudDevolucionCodId solicitud;

    /** Información del destinatario. */
    private TipoDestinatario destinatario;

    /** Número de oficio asignado. */
    private String numeroOficio;

    /** Fecha de Oficio seleccionada. */
    private Date fechaOficio;

    /** Identifica el estado de la liberacion, en Reserva o Liberad. */
    private String estadoLiberacion;

    /** Solicitud al momento. */
    private SolicitudDevolucionCodId solicitudDev;

    /**
     * Constructor específico con la información requerida.
     * @param pParametros Información del oficio.
     */
    public OficioSolicitudDevLiberacionCodId(ParametrosOficio pParametros) {
        solicitud = (SolicitudDevolucionCodId) pParametros.getSolicitud();
        destinatario = pParametros.getTipoDestinatario();
        numeroOficio = pParametros.getNumOficio();
        fechaOficio = pParametros.getFechaOficio();
        devolucionService = new SolicitudDevolucionService();
    }

    @Override
    public byte[] getDocumentoOficio(byte[] pPlantilla) throws Exception {

        if (solicitud.getDevolucionesSolicitadas() != null) {
            solicitudDev = devolucionService.getSolicitudDevolucion(solicitud.getId());
            estadoLiberacion = solicitudDev.getDevolucionesSolicitadas().get(0).getEstatus().getCodigo();
            LOGGER.debug("Estado actual de Liberacion: " + estadoLiberacion);
        }

        // Carga de Variables específicas de cada tipo de documento.
        switch (destinatario.getCdg()) {

        case TipoDestinatario.PST_SOLICITANTE:
            tablas.put(GeneradorOficio.EXCEL_LIBERACIONES, getCodigosTabla());
            // Plantilla para implementacion con Periodo reserva.
            if (estadoLiberacion.equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
                super.cargaVariablesComunes(solicitud, numeroOficio, fechaOficio);
                this.cargaVariablesOficio();
                this.cargarVariablesImplReserva(solicitudDev);

                // Plantilla para implementacion inmediata.
            } else {
                super.cargaDatosSolicitante(solicitud, numeroOficio, fechaOficio);
                this.cargarVariablesImplInmediata(solicitudDev);
            }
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
     * @param solicitudDevolucion
     */
    private void cargaVariablesOficio() {
        if (solicitud.getRepresentanteLegal() != null) {
            variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL, VACIO);
        }

        if (solicitud.getRepresentanteSuplente() != null) {
            variables.put(REPRESENTANTE_LEGAL_SUPLENTE,
                    solicitud.getRepresentanteSuplente().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL_SUPLENTE, VACIO);
        }
    }

    /**
     * Carga las variables de Implementacion.
     * @param solicitudDevolucion
     */
    private void cargaVariablesImpl(SolicitudDevolucionCodId solicitudDevolucion) {
        if (solicitudDevolucion.getDevolucionesSolicitadas().get(0).getFechaImplementacion() != null) {
            variables.put(
                    FECHA_IMPL,
                    FechasUtils.fechaToString(
                            solicitudDevolucion.getDevolucionesSolicitadas().get(0).getFechaImplementacion(),
                            "dd 'de' MMMM 'de' yyyy"));
        } else {
            variables.put(FECHA_IMPL, VACIO);
        }
    }

    /**
     * Metodo para cargar variables para plantilla impl periodo de reserva.
     * @param solicitudDev2
     */
    private void cargarVariablesImplReserva(SolicitudDevolucionCodId solicitudDevolucion) {
        this.cargaVariablesImpl(solicitudDevolucion);

        if (solicitudDevolucion.getDevolucionesSolicitadas().get(0).getFechaImplementacion() != null) {
            variables.put(FECHA_RESERVA,
                    FechasUtils.fechaToString(solicitudDevolucion.getDevolucionesSolicitadas().get(0).getFechaReserva(),
                            "dd 'de' MMMM 'de' yyyy"));
        } else {
            variables.put(FECHA_RESERVA, VACIO);
        }

        if (solicitudDevolucion.getClasificacionArchivistica() != null) {
            variables.put(CLASIFICACION_ARCHIVISTICA,
                    solicitudDevolucion.getClasificacionArchivistica().getClasificacion());
            variables.put(CLASIFICACION_ARCHIVISTICA_VALUE, "Clasificación archivística: ");
        } else {
            variables.put(CLASIFICACION_ARCHIVISTICA_VALUE, VACIO);
            variables.put(CLASIFICACION_ARCHIVISTICA, VACIO);
        }

        if (solicitud.getIdTramiteControl() != null) {
            variables.put(FOLIO_VE, String.valueOf(solicitud.getIdTramiteControl()));
            variables.put(FOLIO_VALUE, "Folio: ");
        } else {
            variables.put(FOLIO_VE, VACIO);
            variables.put(FOLIO_VALUE, VACIO);
        }

        if (!(solicitud.getProveedorSolicitante().getNombre() == null)) {
            variables.put(CONCESIONARIO_DOS, solicitud.getProveedorSolicitante().getNombre());

            variables.put(ATTE_VALUE, "At´n:");
            variables.put(REPRESENTANTE_LEGAL_VALUE, "Representante Legal");
        } else {
            variables.put(CONCESIONARIO_DOS, VACIO);
            variables.put(CP_VALUE, VACIO);
            variables.put(ATTE_VALUE, VACIO);
            variables.put(REPRESENTANTE_LEGAL_VALUE, VACIO);
        }

        if (!(solicitud.getProveedorSolicitante().getCp() == null)) {
            variables.put(CODIGO_P, solicitud.getProveedorSolicitante().getCp());
            variables.put(CP_VALUE, "C.P.");
        } else {
            variables.put(CODIGO_P, VACIO);
            variables.put(CP_VALUE, VACIO);
        }

        if (estadoLiberacion.equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
            variables.put(PARRAFO_RESERVA_UNO,
                    "En referencia a su solicitud de devolución de Códigos de Identificación de Proveedores de Servicios de "
                            + "Telecomunicaciones presentada a través de la Ventanilla Electrónica del Instituto Federal de Telecomunicaciones con "
                            + "folio " + variables.get(FOLIO_VE) + ", de fecha "
                            + variables.get(FECHA_RESERVA)
                            + ", mediante el cual, la empresa "
                            + variables.get(CONCESIONARIO) + " solicita reintegrar a la reserva de códigos "
                            + "de identificación de este Instituto el siguiente código de identificación asignada a su favor:");
            variables.put(PARRAFO_RESERVA_DOS,
                    "Al respecto y tomando en consideración que los códigos son un recurso limitado que debe ser utilizado en la forma más "
                            + "eficiente posible, esta Unidad de Concesiones y Servicios ha reintegrado a la reserva de Códigos de Identificación del "
                            + "Instituto el código antes listado, misma que podrá asignarse nuevamente a partir del "
                            + variables.get(FECHA_IMPL) + ".");
            variables.put(PARRAFO_RESERVA_TRES,
                    "Lo anterior con fundamento en los artículos 28 de la Constitución Política de los Estados Unidos Mexicanos; 123 y 124 "
                            + "de la Ley Federal de Telecomunicaciones y Radiodifusión; 32, 35, fracción XII del Estatuto Orgánico del Instituto Federal "
                            + "de Telecomunicaciones, publicado en el Diario Oficial de la Federación el 4 de septiembre de 2014 y en el numeral 11.8. "
                            + "del Plan Técnico Fundamental de Numeración, publicado en el Diario Oficial de la Federación el 11 de mayo de 2018.");
        } else {
            variables.put(PARRAFO_RESERVA_UNO, VACIO);
            variables.put(PARRAFO_RESERVA_DOS, VACIO);
            variables.put(PARRAFO_RESERVA_TRES, VACIO);
        }

    }

    /**
     * Metodo para cargar variables para plantilla impl inmediata.
     */
    private void cargarVariablesImplInmediata(SolicitudDevolucionCodId solicitudDevolucion) {
        this.cargaVariablesImpl(solicitudDevolucion);
        if (estadoLiberacion.equals(EstadoLiberacionSolicitada.PENDIENTE)
                || estadoLiberacion.equals(EstadoLiberacionSolicitada.LIBERADO)) {
            header.put(DIRECCION_GENERAL, "DIRECCIÓN GENERAL DE AUTORIZACIONES Y SERVICIOS");
            variables.put(DIRECCION_GENERAL, "DIRECCIÓN GENERAL DE AUTORIZACIONES Y SERVICIOS");
            variables.put(PROVEEDOR_TITULO_UNO, "A LOS PROVEEDORES ");
            variables.put(PROVEEDOR_TITULO_DOS, "DE SERVICIOS DE TELECOMUNICACIONES ");
            variables.put(PROVEEDOR_TITULO_TRES, "P R E S E N T E");
            variables.put(PARRAFO_UNO_INMEDIATA,
                    "Para su información y con el fin de que realicen oportunamente los ajustes necesarios en su infraestructura, me permito informales "
                            + "que el Código de Identificación de Proveedores de Servicios de Telecomunicaciones originalmente asignado a la empresa "
                            + variables.get(CONCESIONARIO)
                            + " para la prestación de los servicios de Telefonía Local Inalámbrica Fija o Móvil ha sido reintegrada a la "
                            + "reserva de Códigos de Identificación del Instituto:");
            variables.put(PARRAFO_DOS_INMEDIATA,
                    "El código antes listado podrá asignarse nuevamente a partir del "
                            + variables.get(FECHA_IMPL) + ".");
            variables.put(PARRAFO_TRES_INMEDIATA,
                    "Lo anterior con fundamento en los artículos 28 de la Constitución Política de los Estados Unidos Mexicanos; 123 y 124 de la Ley "
                            + "Federal de Telecomunicaciones y Radiodifusión; 35, fracción XII del Estatuto Orgánico del Instituto Federal de Telecomunicaciones, "
                            + "publicado en el Diario Oficial de la Federación el 4 de septiembre de 2014 y en el numeral 11.8. del Plan Técnico Fundamental de "
                            + "Numeración, publicado en el Diario Oficial de la Federación el 11 de mayo de 2018.");
        } else {
            variables.put(DIRECCION_GENERAL, VACIO);
            variables.put(PROVEEDOR_TITULO_UNO, VACIO);
            variables.put(PROVEEDOR_TITULO_DOS, VACIO);
            variables.put(PROVEEDOR_TITULO_TRES, VACIO);
            variables.put(PARRAFO_UNO_INMEDIATA, VACIO);
            variables.put(PARRAFO_DOS_INMEDIATA, VACIO);
            variables.put(PARRAFO_TRES_INMEDIATA, VACIO);
        }

    }

    /**
     * Crea la tabla de Información de Liberacion en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getCodigosTabla() {
        LOGGER.debug("ENTRO en getCodigosTabla()...");
        // Cabecera
        String[] headerText = {"Proveedor de Servicios de Telecomunicaciones",
                "Código de Identificación Administrativo"};

        // Tablas
        XWPFDocument doc = new XWPFDocument();
        XWPFTable table = doc.createTable(solicitud.getDevolucionesSolicitadas().size() + 1, headerText.length);
        CTTblPr tblPr = table.getCTTbl().getTblPr();
        CTJc jc = (tblPr.isSetJc() ? tblPr.getJc() : tblPr.addNewJc());
        jc.setVal(STJc.CENTER);

        try {
            // Cabecera de la tabla
            for (int i = 0; i < headerText.length; i++) {
                generaCelda(table.getRow(0).getCell(i), headerText[i], FONT_SIZE_SUBTITULO, true);
            }

            // Contenido de la tabla
            int fila = 1; // Empezamos despúes de la cabecera
            for (DevolucionSolicitud lib : solicitud.getDevolucionesSolicitadas()) {
                // Proveedor
                generaCeldaAlineada(table.getRow(fila).getCell(0), lib.getProveedorSolicitante().getNombre(),
                        FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

                // Codigo
                XWPFParagraph cellParagraphCode = table.getRow(fila).getCell(1).getParagraphs().get(0);
                cellParagraphCode.setAlignment(ParagraphAlignment.CENTER);
                generaCelda(table.getRow(fila).getCell(1), String.valueOf(lib.getCodigosPst().getCodigo()),
                        FONT_SIZE_CONTENIDO, false);
                fila++;
            }

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error inesperado: ", e);
        }

        return table;
    }

    public String getEstadoLiberacion() {
        return estadoLiberacion;
    }

    public void setEstadoLiberacion(String estadoLiberacion) {
        this.estadoLiberacion = estadoLiberacion;
    }

    public ISolicitudDevolucionService getDevolucionService() {
        return devolucionService;
    }

    public void setDevolucionService(ISolicitudDevolucionService devolucionService) {
        this.devolucionService = devolucionService;
    }

}
