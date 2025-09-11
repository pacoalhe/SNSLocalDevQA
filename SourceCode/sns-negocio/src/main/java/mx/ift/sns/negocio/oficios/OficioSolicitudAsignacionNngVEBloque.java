package mx.ift.sns.negocio.oficios;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import mx.ift.sns.negocio.utils.FuncionesGenerales;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.nng.NumeracionAsignadaNngBloque;
import mx.ift.sns.modelo.nng.NumeracionSolicitadaNngBloque;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.SolicitudAsignacionBloqueNng;
import mx.ift.sns.modelo.nng.TipoAsignacion;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.utils.date.FechasUtils;

/** Proporciona los métodos para la generación del oficio de Solicitud de Asignación no geográfica. */
public class OficioSolicitudAsignacionNngVEBloque extends GeneradorOficio {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioSolicitudAsignacionNngVEBloque.class);

    /** Información de la solicitud. */
    private SolicitudAsignacionBloqueNng solicitud;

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
    public OficioSolicitudAsignacionNngVEBloque(ParametrosOficio pParametros) {
        solicitud = (SolicitudAsignacionBloqueNng) pParametros.getSolicitud();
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
             tablas.put(GeneradorOficio.EXCEL_ASIGNACION_BLOQUE, getTablaAsignacionesSerie());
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

        Integer numAsignados = 0;

        for (RangoSerieNng rango : solicitud.getRangosNng()) {
            numAsignados += rango.getNumFinalAsInt() - rango.getNumInicioAsInt() + 1;
        }
        // Cargamos textos variables segun tipo asignacion
        String texto1 = GeneradorOficio.VACIO;
        String texto2 = GeneradorOficio.VACIO;
        String texto3 = GeneradorOficio.VACIO;
        String texto4 = GeneradorOficio.VACIO;
        String texto5 = GeneradorOficio.VACIO;

        String textoOtros1 = GeneradorOficio.VACIO;

        if (solicitud.getTipoAsignacion().getCdg().equals(TipoAsignacion.SERIES)) {

            texto1 = this.getParamService().getParamByName("textoAsignacionSerieNng1");
            texto3 = this.getParamService().getParamByName("textoAsignacionSerieNng2");

            texto1 = MessageFormat.format(texto1, solicitud.getReferencia(), numAsignados);
            texto3 = MessageFormat.format(texto3,
                    FechasUtils.fechaToString(solicitud.getFechaIniUtilizacion(), "dd 'de' MMMM 'de' yyyy"));

            textoOtros1 = texto3;
        } else {
            texto1 = this.getParamService().getParamByName("textoAsignacionEspecificoNng1");
            texto2 = this.getParamService().getParamByName("textoAsignacionEspecificoNng2");
            texto3 = this.getParamService().getParamByName("textoAsignacionEspecificoNng3")
                    + this.getParamService().getParamByName("textoAsignacionEspecificoNng3c");
            texto4 = this.getParamService().getParamByName("textoAsignacionEspecificoNng4");
            texto5 = this.getParamService().getParamByName("textoAsignacionEspecificoNng5")
                    + this.getParamService().getParamByName("textoAsignacionEspecificoNng5c");

            textoOtros1 = this.getParamService().getParamByName("textoAsignacionOtrosNng")
                    + this.getParamService().getParamByName("textoAsignacionOtrosNngC");

            texto1 = MessageFormat.format(texto1, solicitud.getReferencia(), solicitud.getProveedorSolicitante()
                    .getNombre());
            texto2 = MessageFormat.format(texto2, solicitud.getProveedorSolicitante().getNombre());
        }
        variables.put(FOLIO_VE, solicitud.getIdTramiteControl().toString());

        variables.put(TEXTO_ASIGNACION_NNG_1, texto1);
        variables.put(TEXTO_ASIGNACION_NNG_2, texto2);
        variables.put(TEXTO_ASIGNACION_NNG_3, texto3);
        variables.put(TEXTO_ASIGNACION_NNG_4, texto4);
        variables.put(TEXTO_ASIGNACION_NNG_5, texto5);

        variables.put(TEXTO_ASIGNACION_OTROS_NNG_1, textoOtros1);

        variables.put(ATENCION, solicitud.getProveedorSolicitante().getNombre());
        variables.put(REFERENCIA_SOLICITUD, solicitud.getReferencia());

        if (solicitud.getRepresentanteLegal() != null) {
            variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL, VACIO);
        }

        if (solicitud.getRepresentanteSuplente() != null) {
            variables.put(REPRESENTANTE_LEGAL_SUPLENTE, solicitud.getRepresentanteSuplente()
                    .getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL_SUPLENTE, VACIO);
        }

        variables.put(FECHA_INICIO_UTILIZACION,
                FechasUtils.fechaToString(solicitud.getFechaIniUtilizacion(), "dd 'de' MMMM 'de' yyyy"));

        if (!StringUtils.isEmpty(textoAdicional)) {
            variables.put(TEXTO_ADICIONAL, textoAdicional);
        } else {
            variables.put(TEXTO_ADICIONAL, VACIO);
        }
        
        //Clasificacion archivistica
        if (solicitud.getClasificacionArchivistica() != null) {
        	variables.put(CLASIFICACION_ARCHIVISTICA, solicitud.getClasificacionArchivistica().getClasificacion());
        } else {
        	variables.put(CLASIFICACION_ARCHIVISTICA, GeneradorOficio.VACIO);
        }
    }

    /**
     * Crea la tabla de Asignaciones por serie en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getTablaAsignacionesSerie() {
        // Cabecera
        String[] headerText = {"CLAVE DEL SERVICIO NO GEOGRÁFICO", "NÚMERO INICIAL (10 DÍGITOS)", "NÚMERO FINAL (10 DÍGITOS)", "IDO/IDA PST ASIGNATARIO",
                "IDO/IDD CONCESIONARIO RED"};

        // Tablas
        XWPFDocument doc = new XWPFDocument();

        // Creamos la lista de numeraciones asignadas
        List<NumeracionAsignadaNngBloque> listaAsignadas = new ArrayList<NumeracionAsignadaNngBloque>();
        for (NumeracionSolicitadaNngBloque numSol : solicitud.getNumeracionesSolicitadas()) {
            listaAsignadas.addAll(numSol.getNumeracionesAsignadas());
        }

        XWPFTable table = doc.createTable(listaAsignadas.size() + 1, headerText.length);

        try {
            // Cabecera de la tabla
            XWPFTableCell firstCell = table.getRow(0).getCell(0);
            XWPFParagraph cellParagraph = firstCell.getParagraphs().get(0);
            cellParagraph.setAlignment(ParagraphAlignment.CENTER);
            for (int i = 0; i < headerText.length; i++) {
                generaCelda(table.getRow(0).getCell(i), headerText[i], 10, true);
            }

            // Contenido de la tabla
            int fila = 1; // Empezamos despúes de la cabecera
            for (NumeracionAsignadaNngBloque numeracion : listaAsignadas) {

                // Clave servicio
                generaCelda(table.getRow(fila).getCell(0), numeracion.getClaveServicio().getCodigo().toString(), 10,
                        false);

                // NUMERACION INICIO
                generaCelda(table.getRow(fila).getCell(1), FuncionesGenerales.formatRango(numeracion.getClaveServicio().getCodigo(),numeracion.getSna(),numeracion.getInicioRango()), 10, false);

                // NUMERACION
                generaCelda(table.getRow(fila).getCell(2), FuncionesGenerales.formatRango(numeracion.getClaveServicio().getCodigo(),numeracion.getSna(),numeracion.getFinRango()), 10, false);

                // IDA
                if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg()
                        .equals(TipoProveedor.COMERCIALIZADORA)) {
                    generaCelda(table.getRow(fila).getCell(3), solicitud.getProveedorSolicitante().getIda()
                            .toString(),
                            10, false);
                } else {
                	// Agregado por VMHG
                	// Se incorpora la regla adicional para considerar los casos de concesionarios o
        		    // ambos y tomar el IDO como IDA
        		    if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg()
        			    .equals(TipoProveedor.CONCESIONARIO)
        			    || solicitud.getProveedorSolicitante().getTipoProveedor().getCdg()
        				    .equals(TipoProveedor.AMBOS)) {
        			generaCelda(table.getRow(fila).getCell(3), solicitud.getProveedorSolicitante().getIdo()
        	                            .toString(), 10, false);

        		    } else {
                                generaCelda(table.getRow(fila).getCell(3), numeracion.getNumeracionSolicitada().getBcd().toString(),
                                        10, false);
        		    }
                }

                // IDO CONCECIONARIO DE RED
                generaCelda(table.getRow(fila).getCell(4),
                        (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.CONCESIONARIO) ? "" :
                                numeracion.getNumeracionSolicitada().getBcd().toString())
                        , 10, false);
                fila++;

            }

        } catch (Exception e) {
            LOGGER.debug("Error inesperado", e.getMessage());
        }

        return table;
    }
}
