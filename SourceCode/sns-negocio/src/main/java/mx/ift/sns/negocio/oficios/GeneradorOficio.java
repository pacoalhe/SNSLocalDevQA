package mx.ift.sns.negocio.oficios;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TextAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFHeader;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.xmlbeans.XmlCursor;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STMerge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.pst.TipoModalidad;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.cpsi.ICodigoCPSIService;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.utils.date.FechasUtils;

/**
 * Proporciona la lógica base para la generación de oficios.
 * 
 * @author X53490DE
 */
public abstract class GeneradorOficio implements ITFGeneradorOficio {

	/** Servicio de Parámetros. */
	private IParametrosService paramService;

	/** Servicio de Series de Numeración No Geográfica. */
	private ISeriesNngService seriesNngService;

	/** Servicio de Códigos CPSI. */
	private ICodigoCPSIService codigosCpsiService;

	/** Variables de sustitución en el documento. */
	public static final String VACIO = "";

	/** Variables de sustitución en el documento. */
	public static final String NUM_OFICIO = "varNumOficio";

	/** Variable con el numero de la clasificacion archivistica seleccionada */
	public static final String CLASIFICACION_ARCHIVISTICA = "varClasificacionArchivistica";

	/** Variables de sustitución en el documento. */
	public static final String FECHA_OFICIO = "varFechaOficio";

	/** Variables de sustitución en el documento. */
	public static final String CONCESIONARIO = "varConcesionario";

	/** Variables de sustitución en el documento. */
	public static final String CONCESIONARIO_RED = "varConcesionarioRed";
	
	public static final String CONCESIONARIO_RED_CONVENIO = "varConcesionarioRedConvenio";
	
	/** Variables de sustitución en el documento. */
	public static final String CONCESIONARIO_CORTO = "varConcesionarioCorto";

	/** Variables de sustitución en el documento. */
	public static final String CALLE = "varCalle";

	/** Variables de sustitución en el documento. */
	public static final String COLONIA = "varColonia";

	/** Variables de sustitución en el documento. */
	public static final String CP = "varCP";

	/** Variables de sustitución en el documento. */
	public static final String CP_CESIONARIO = "varCPCes";

	/** Variables de sustitución en el documento. */
	public static final String SOLICITUD = "varSolicitud";

	/** Variables de sustitución en el documento. */
	public static final String REFERENCIA_SOLICITUD = "varReferencia";

	/** Variables de sustitución en el documento. */
	public static final String FECHA_SOLICITUD = "varFecha";

	/** Variables de sustitución en el documento. */
	public static final String FECHA_ACTUAL = "varFechaHoy";

	/** Variables de sustitución en el documento. */
	public static final String ENTIDAD = "varEntidad";

	/** Variables de sustitución en el documento. */
	public static final String ATENCION = "varAtencion";

	/** Variables de sustitución en el documento. */
	public static final String REPRESENTANTE_LEGAL = "varRepLegal";

	/** Variables de sustitución en el documento. */
	public static final String REPRESENTANTE_LEGAL_SUPLENTE = "varRepLegalSupl";

	/** Variables de sustitución en el documento. */
	public static final String REPRESENTANTE_LEGAL_SUPLENTE_CESIONARIO = "varRepLegalSuplCes";

	/** Variables de sustitución en el documento. */
	public static final String ASIGNADOS = "varAsignados";

	/** Variables de sustitución en el documento. */
	public static final String LEYENDA = "varLeyenda";

	/** Variables de sustitución en el documento. */
	public static final String FECHA_INICIO_UTILIZACION = "varFechaInicioUtilizacion";

	/** Variables de sustitución en el documento. */
	public static final String FECHA_IMPLEMENTACION = "varFechaImpl";

	/** Variables de sustitución en el documento. */
	public static final String MES_ANIO = "varMesYAño";

	/** Variables de sustitución en el documento. */
	public static final String MES = "varMes";

	/** Variables de sustitución en el documento. */
	public static final String CESIONARIO = "varCesionario";

	/** Variables de sustitución en el documento. */
	public static final String CALLE_CESIONARIO = "varCalleCes";

	/** Variables de sustitución en el documento. */
	public static final String COLONIA_CESIONARIO = "varColoniaCes";

	/** Variables de sustitución en el documento. */
	public static final String ENTIDAD_CESIONARIO = "varEntidadCes";

	/** Variables de sustitución en el documento. */
	public static final String REPRESENTANTE_LEGAL_CESIONARIO = "varRepLegalCes";

	/** Variables de sustitución en el documento. */
	public static final String CESIONARIO_CORTO = "varCesionarioCorto";

	/** Variables de sustitución en el documento. */
	public static final String CEDENTE = "varCedente";

	/** Variables de sustitución en el documento. */
	public static final String CEDENTE_CORTO = "varCedenteCorto";

	/** Variables de sustitución en el documento. */
	public static final String ESTADO = "varEstado";

	/** Variables de sustitución en el documento. */
	public static final String ESTADO_CESIONARIO = "varEstadoCes";

	/** Variables de sustitución en el documento. */
	public static final String NUM_EXT = "varNExt";

	/** Variables de sustitución en el documento. */
	public static final String NUM_EXT_CESIONARIO = "varNExtCes";

	/** Variables de sustitución en el documento. */
	public static final String NUM_INT = "varNInt";

	/** Variables de sustitución en el documento. */
	public static final String NUM_INT_CESIONARIO = "varNIntCes";

	/** Variables de sustitución en el documento. */
	public static final String TEXTO_ADICIONAL = "varTextoAdicional";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_ASIGNACION = "varExcelAsignacion";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_ASIGNACION_ESP = "varExcelAsignacionNNGE";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_ASIGNACION_BLOQUE = "varExcelAsignacionNNGB";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_NO_ASIGNADOS = "varExcelNoAsignados";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_LIBERACIONES = "varExcelLiberaciones";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_CESIONES_CEDENTE = "varExcelCedente";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_CESIONES_CESIONARIO = "varExcelCesionario";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_CESIONES_MNC = "varExcelCodigosMNC";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_CLAVESERVICIO_CREACION = "varExcelCreacion";

	/** Variables de sustitución en el documento. */
	public static final String HORA = "varHora";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_REDIST_ANTES = "varExcelRedistAntes";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_REDIST_DESPUES = "varExcelRedistDespues";

	/** Variables de sustitución en el documento. */
	public static final String TITULO_FIRMANTE = "varTituloFirmante";
    public static final String TITULO_FIRMANTE_OTRO = "varOtroTituloFirmante";


	/** Variables de sustitución en el documento. */
	public static final String FIRMANTE_OFICIO = "varFirmanteOficio";
    public static final String FIRMANTE_OFICIO_OTRO = "varOtroFirmanteOficio";

	/** Texto variable de asignacion nng 1. */
	public static final String TEXTO_ASIGNACION_NNG_1 = "varTextoAsignacion1";

	/** Texto variable de asignacion nng 2. */
	public static final String TEXTO_ASIGNACION_NNG_2 = "varTextoAsignacion2";

	/** Texto variable de asignacion nng 3. */
	public static final String TEXTO_ASIGNACION_NNG_3 = "varTextoAsignacion3";

	/** Texto variable de asignacion nng 4. */
	public static final String TEXTO_ASIGNACION_NNG_4 = "varTextoAsignacion4";

	/** Texto variable de asignacion nng 5. */
	public static final String TEXTO_ASIGNACION_NNG_5 = "varTextoAsignacion5";

	/** Texto variable de asignacion otros pst nng 5. */
	public static final String TEXTO_ASIGNACION_OTROS_NNG_1 = "varTextoAsignacionOtros1";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_ASIGANCION_CPSN = "varExcelBloquesCPSN";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_ASIGANCION_CPSI = "varExcelCodigosCPSI";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_ASIGANCION_MNC = "varExcelCodigosMNC";

	/** Variables de sustitución en el documento. */
	public static final String EXCEL_LIBERACION_CODIGO = "varExcelLiberacionCodigo";

	/** Variables de sustitución en el documento. */
	public static final String CPSI_CATALOGO = "varCpsiAsignados";

	/** Variables de sustitución en el documento. */
	public static final String CPSI_PORCENTAJE = "varCpsiPorcentaje";

	/** Texto variable de asignacion nng 5. */
	public static final String FOLIO_VE = "varFolioVE";

	/** Texto variable de asignacion de codigos para parrafo 1. */
	public static final String PARRAFO_1 = "varParrafoUno";

	/** Texto variable de asignacion de codigos para parrafo 2. */
	public static final String PARRAFO_2 = "varParrafo2";

	/** Texto variable de asignacion de codigos para parrafo 3. */
	public static final String PARRAFO_3 = "varParrafo3";

	/** Texto variable de asignacion de codigos para parrafo 2.1. */
	public static final String PARRAFO_21 = "varParrafo21";

	/** Texto variable de asignacion de codigos para parrafo 2.2. */
	public static final String PARRAFO_22 = "varParrafo22";

	/** Texto variable de asignacion de codigos para parrafo 2.3. */
	public static final String PARRAFO_23 = "varParrafo23";

	/** Variable de tabla de liberación de código */
	public static final String EXCEL_LIBERACION_MNC = "varExcelLiberacionCodigo";

	/** Variable de tabla Integración CIR ido */
	public static final String EXCEL_INTEG_CIR_IDO_NNG_PRE = "varExcelIdoAntes";

	/** Variable de tabla Integración CIR ida */
	public static final String EXCEL_INTEG_CIR_IDO_NNG_POST = "varExcelIdoDespues";

	/**
	 * Variable de integración de códigos que indica el tipo de código al que se
	 * estará haciendo el cambio
	 **/
	public static final String INTEGRACION_TIPO_CODIGO = "varTipoCodigo";

	/** Variable de de integración que hace referencia al código original **/
	public static final String CODIGO_ANTERIOR = "varIdoAnterior";

	/** Variable de de integración que hace referencia al código nuevo **/
	public static final String CODIGO_NUEVO = "varIdoNuevo";
	
	/** Texto variable de asignacion de codigos para parrafo 3. */
	public static final String PARRAFO_AVISOPST = "varParrafoAvisoPst";

	/** Contenedor de variables a sustituir en el cuerpo de la plantilla. */
	protected HashMap<String, String> variables = new HashMap<>(1);

	/** Contenedor de variables a sustituir en el header de la plantilla. */
	protected HashMap<String, String> header = new HashMap<>(1);

	/** Contenedor de tablas a sustituir en el cuerpo de la plantilla. */
	protected HashMap<String, XWPFTable> tablas = new HashMap<>(1);

    /** Variables de sustitución en el documento. */
    public static final String UCS = "varUCS";
    
    /** Variables de sustitución en el documento. */
    public static final String DGAUSE = "varDGAUSE";

    public static final String REQUE = "varREQ";

    public static final String FECHAREQ = "varFechaReq";

    public static final String FECHANOTIFICACIONREQ = "varFechaNotifReq";

    /** Variables de sustitución en el documento. */
    public static final Integer FOLIO_VE_DEFAULT = new Integer(0000);
    
	private static final Logger LOGGER = LoggerFactory.getLogger(GeneradorOficio.class);

	/**
	 * Genera una instancia derivada de ITFGeneradorOficio en función del tipo de
	 * solicitud.
	 * 
	 * @param pParametros Información del oficio.
	 * @return ITFGeneradorOficio
	 */
	public static ITFGeneradorOficio getGeneradorOficio(ParametrosOficio pParametros) {

		ITFGeneradorOficio generadorOficio;
		Integer tipoSolicitud = pParametros.getSolicitud().getTipoSolicitud().getCdg();

		if (tipoSolicitud.equals(TipoSolicitud.ASIGNACION)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudAsignacionNg(pParametros);
			} else {
				generadorOficio = new OficioSolicitudAsignacionVENg(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.LIBERACION)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudLiberacionNg(pParametros);
			} else {
				generadorOficio = new OficioSolicitudLiberacionVENg(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.CESION_DERECHOS)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudCesionNg(pParametros);
			} else {
				generadorOficio = new OficioSolicitudCesionVENg(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.REDISTRIBUCION)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudRedistribucionNg(pParametros);
			} else {
				generadorOficio = new OficioSolicitudRedistribucionVENg(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.ASIGNACION_NUMERACION_BLOQUE)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				// Registros NNG bloque de sistema
				generadorOficio = new OficioSolicitudAsignacionNngBloque(pParametros);
			} else {
				// Registros NNG bloque de ventanilla
				generadorOficio = new OficioSolicitudAsignacionNngVEBloque(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.ASIGNACION_NNG)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				// Registros NNG específicos de sistema
				generadorOficio = new OficioSolicitudAsignacionNng(pParametros);
			} else {
				// Registros NNG específicos de ventanilla
				generadorOficio = new OficioSolicitudAsignacionVENng(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.LIBERACION_DEVOLUCION_NNG)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudLiberacionDevolucionNng(pParametros);
			} else { // Registros de ventanilla
				generadorOficio = new OficioSolicitudLiberacionDevolucionVENng(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.LIBERACION_CANCELACION_NNG)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudLiberacionCancelacionNng(pParametros);
			} else {
				generadorOficio = new OficioSolicitudLiberacionCancelacionVENng(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.CESION_DERECHOS_NNG)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudCesionNng(pParametros);
			} else { // Registros de ventanilla
				generadorOficio = new OficioSolicitudCesionVENng(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.CESION_DERECHOS_ESPECIFICOS_NNG)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudCesionNngEspecifico(pParametros);
			} else { // Registros de ventanilla
				generadorOficio = new OficioSolicitudCesionNngVEEspecifico(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.REDISTRIBUCION_NNG)) {
			generadorOficio = new OficioSolicitudRedistribucionNng(pParametros);
		} else if (tipoSolicitud.equals(TipoSolicitud.ASIGNACION_CPSN)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudAsignacionCpsn(pParametros);
			} else {
				generadorOficio = new OficioSolicitudAsignacionVECpsn(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.CESION_CPSN)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudCesionCpsn(pParametros);
			} else {
				generadorOficio = new OficioSolicitudCesionVECpsn(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.LIBERACION_CPSN)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudLiberacionCpsn(pParametros);
			} else {
				generadorOficio = new OficioSolicitudLiberacionVECpsn(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.ASIGNACION_CPSI)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudAsignacionCpsi(pParametros);
			} else {
				generadorOficio = new OficioSolicitudAsignacionVECpsi(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.CESION_CPSI)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudCesionCpsi(pParametros);
			} else {
				generadorOficio = new OficioSolicitudCesionVECpsi(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.LIBERACION_CPSI)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudLiberacionCpsi(pParametros);
			} else {
				generadorOficio = new OficioSolicitudLiberacionVECpsi(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.SOLICITUD_CPSI_UIT)) {
			generadorOficio = new OficioSolicitudCpsiUIT(pParametros);
		} else if (tipoSolicitud.equals(TipoSolicitud.ASIGNACION_CODIGOS_PST)) {
			generadorOficio = new OficioSolicitudAsignacionCodIdn(pParametros);
		} else if (tipoSolicitud.equals(TipoSolicitud.CLAVE_SERVICIO_NO_GEOGRAFICO)) {
			generadorOficio = new OficioSolicitudClaveServicioNng(pParametros);
		} else if (tipoSolicitud.equals(TipoSolicitud.DEVOLUCION_LIBERACION_CODIGOS_IDENTIFICACION_PSTS)) {
			generadorOficio = new OficioSolicitudDevLiberacionCodId(pParametros);
		} else if (tipoSolicitud.equals(TipoSolicitud.ASIGNACION_CODIGO_RED_MOVIL)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudAsignacionMnc(pParametros);
			} else {
				generadorOficio = new OficioSolicitudAsignacionVEMnc(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.DEVOLUCION_LIBERACION_CODIGOS_RED_MOVIL)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudLiberacionMNC(pParametros);
			} else {
				generadorOficio = new OficioSolicitudLiberacionVeMNC(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.CESION_CODIGOS_RED_MOVIL)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudCesionMnc(pParametros);
			} else {
				generadorOficio = new OficioSolicitudCesionVEMnc(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.CAMBIO_CODIGO_IDO_ASOCIADO_NUMERACION_ASIGNADA)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudRedistribucionCambioRedNn(pParametros);
			} else {
				generadorOficio = new OficioSolicitudRedistribucionCambioRedVENn(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDO_IDD)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudIntegracionIdoCIR(pParametros);
			} else {
				generadorOficio = new OficioSolicitudIntegracionIdoCIRVE(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDO_IDD_NN)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudRedistribucionCambioIdoNn(pParametros);
			} else {
				generadorOficio = new OficioSolicitudRedistribucionCambioIdoVENn(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDA_NN)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudRedistribucionCambioIdaNn(pParametros);
			} else {
				generadorOficio = new OficioSolicitudRedistribucionCambioIdaVENn(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.CAMBIO_CONCESIONARIO_RED_ESPECIFICAS_NNG)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudRedistribucionCambioRedEspNng(pParametros);
			} else {
				generadorOficio = new OficioSolicitudRedistribucionCambioRedEspVENng(pParametros);
			}
		} else if (tipoSolicitud.equals(TipoSolicitud.CAMBIO_CONCESIONARIO_RED_BLOQUE_NNG)) {
			if (pParametros.getSolicitud().getIdTramiteControl() == null) {
				generadorOficio = new OficioSolicitudRedistribucionCambioRedBloNng(pParametros);
			} else {
				generadorOficio = new OficioSolicitudRedistribucionCambioRedBloVENng(pParametros);
			}
		} else {
			// No debería darse el caso.
			generadorOficio = null;
		}

		return generadorOficio;
	}

	/**
	 * Carga las variables a sustituir en todos los oficios.
	 * 
	 * @param pSolicitud   Información de la Solicitud genérica.
	 * @param pNumOficio   Número de oficio indicado por el usuario.
	 * @param pFechaOficio Fecha de oficio indicada por el usuario.
	 */
	protected void cargaVariablesComunes(Solicitud pSolicitud, String pNumOficio, Date pFechaOficio) {
		VariablesParaTablasExcel();
		
		if (LOGGER.isDebugEnabled()) {
			StringBuffer sbTrace = new StringBuffer("Revision de variables en el oficio.");
			sbTrace.append(" Solicitud: ").append(pSolicitud.getId());
			LOGGER.debug(sbTrace.toString());
		}
        if (pSolicitud.getRepresentanteLegal() != null) {
            variables.put(REPRESENTANTE_LEGAL, pSolicitud.getRepresentanteLegal().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL, VACIO);
        }

        if (pSolicitud.getRepresentanteSuplente() != null) {
            variables.put(REPRESENTANTE_LEGAL_SUPLENTE,
            		pSolicitud.getRepresentanteSuplente().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL_SUPLENTE, VACIO);
        }
        if (pSolicitud.getIdTramiteControl() == null) { 
            variables.put(FOLIO_VE, String.valueOf(FOLIO_VE_DEFAULT));
        } else {
            variables.put(FOLIO_VE, pSolicitud.getIdTramiteControl().toString());
        }
		header.put(NUM_OFICIO, pNumOficio);
		variables.put(NUM_OFICIO, pNumOficio);
		variables.put(FECHA_OFICIO, FechasUtils.fechaToString(pFechaOficio, "dd 'de' MMMM 'de' yyyy"));
		variables.put(SOLICITUD, String.valueOf(pSolicitud.getId()));
		variables.put(CONCESIONARIO, this.getStringNullProof(pSolicitud.getProveedorSolicitante().getNombre()));
		variables.put(CALLE, this.getStringNullProof(pSolicitud.getProveedorSolicitante().getCalle()));
		variables.put(NUM_EXT, this.getStringNullProof(pSolicitud.getProveedorSolicitante().getNumExt()));
		variables.put(NUM_INT, this.getStringNullProof(pSolicitud.getProveedorSolicitante().getNumInt()));
		variables.put(CP, this.getStringNullProof(pSolicitud.getProveedorSolicitante().getCp()));
		variables.put(COLONIA, this.getStringNullProof(pSolicitud.getProveedorSolicitante().getColonia()));
		variables.put(ENTIDAD, this.getStringNullProof(pSolicitud.getProveedorSolicitante().getCiudad()));
		variables.put(ESTADO, this.getStringNullProof(pSolicitud.getProveedorSolicitante().getEstado().getNombre()));
		variables.put(FECHA_ACTUAL, FechasUtils.fechaToString(new Date(), "dd 'de' MMMM 'de' yyyy"));
		variables.put(FECHA_SOLICITUD,
				FechasUtils.fechaToString(pSolicitud.getFechaSolicitud(), "dd 'de' MMMM 'de' yyyy"));
        variables.put(FECHA_INICIO_UTILIZACION,
                FechasUtils.fechaToString(pSolicitud.getFechaIniUtilizacion(), "dd 'de' MMMM 'de' yyyy"));

		header.put(UCS, "UNIDAD DE CONCESIONES Y SERVICIOS");
		// Variables cargadas de la tabla de Parámetros
        try {
        	if(pNumOficio.contains("IFT/223/UCS/DG-AUSE")) {
    			variables.put(TITULO_FIRMANTE, paramService.getParamByName(TITULO_FIRMANTE).toUpperCase());
    			header.put(DGAUSE, "DIRECCIÓN GENERAL DE AUTORIZACIONES Y SERVICIOS");
        	}else if(pNumOficio.contains("IFT/223/UCS") ){
    			variables.put(TITULO_FIRMANTE, paramService.getParamByName(TITULO_FIRMANTE_OTRO).toUpperCase());
    			header.put(DGAUSE, "");
    			
        	}else {
    			header.put(DGAUSE, "");
    			variables.put(TITULO_FIRMANTE, paramService.getParamByName(TITULO_FIRMANTE).toUpperCase());
        	}
        	} catch (Exception ex) {
			variables.put(TITULO_FIRMANTE, VACIO);
		}
        
		try {
        	if(pNumOficio.contains("IFT/223/UCS/DG-AUSE")) {
			variables.put(FIRMANTE_OFICIO, paramService.getParamByName(FIRMANTE_OFICIO).toUpperCase());
			} else if(pNumOficio.contains("IFT/223/UCS") ){
				variables.put(FIRMANTE_OFICIO, paramService.getParamByName(FIRMANTE_OFICIO_OTRO).toUpperCase());
			}else {
				variables.put(FIRMANTE_OFICIO, paramService.getParamByName(FIRMANTE_OFICIO).toUpperCase());
			}
		} catch (Exception ex) {
			variables.put(FIRMANTE_OFICIO, VACIO);
		}
	}
	
	public void VariablesParaTablasExcel(){
		variables.put(EXCEL_ASIGNACION, "");
		variables.put(EXCEL_ASIGNACION_BLOQUE, "");
		variables.put(EXCEL_NO_ASIGNADOS, "");
		variables.put(EXCEL_LIBERACIONES, "");
		variables.put(EXCEL_CESIONES_CEDENTE, "");
		variables.put(EXCEL_CESIONES_CESIONARIO, "");
		variables.put(EXCEL_CESIONES_MNC, "");
		variables.put(EXCEL_CLAVESERVICIO_CREACION, "");
		variables.put(EXCEL_REDIST_ANTES, "");
		variables.put(EXCEL_REDIST_DESPUES, "");
		variables.put(EXCEL_ASIGANCION_CPSN, "");
		variables.put(EXCEL_ASIGANCION_CPSI, "");
		variables.put(EXCEL_ASIGANCION_MNC, "");
		variables.put(EXCEL_LIBERACION_CODIGO, "");
		variables.put(EXCEL_LIBERACION_MNC, "");
		variables.put(EXCEL_INTEG_CIR_IDO_NNG_PRE, "");
		variables.put(EXCEL_INTEG_CIR_IDO_NNG_POST, "");
	}
	

	/**
	 * Carga las variables a sustituir en los documentos de cédula de notificación.
	 * 
	 * @param pFechaOficio Fecha de oficio indicada por el usuario.
	 */
	protected void cargaVariablesCedula(Date pFechaOficio) {

		variables.put(MES, FechasUtils.fechaToString(pFechaOficio, "MMMM"));
		variables.put(MES_ANIO, FechasUtils.fechaToString(pFechaOficio, "MMMM yyyy"));
		// variables.put(FECHA_OFICIO, FechasUtils.fechaToString(pFechaOficio, "dd 'de'
		// MMMM 'de' yyyy"));
	}

	/**
	 * Carga las variables a sustituir en los documentos de acta circunstanciada.
	 * 
	 * @param pSolicitud   Información de la Solicitud genérica.
	 * @param pFechaOficio Date
	 */
	protected void cargaVariablesActa(Solicitud pSolicitud, Date pFechaOficio) {

		// variables.put(CONCESIONARIO,
		// pSolicitud.getProveedorSolicitante().getNombre()); // Ya Cargado en comunes
		variables.put(REPRESENTANTE_LEGAL, pSolicitud.getRepresentanteLegal().getNombre());
		// variables.put(FECHA_OFICIO, FechasUtils.fechaToString(pFechaOficio, "dd 'de'
		// MMMM 'de' yyyy"));
	}

	/**
	 * Carga las variables a sustituir en los documentos de Pst Solicitante.
	 * 
	 * @param pSolicitud   Información de la Solicitud genérica.
	 * @param pNumOficio   Número de oficio indicado por el usuario.
	 * @param pFechaOficio Fecha de oficio indicada por el usuario.
	 */
	protected void cargaDatosSolicitante(Solicitud pSolicitud, String pNumOficio, Date pFechaOficio) {
		header.put(NUM_OFICIO, pNumOficio);
		variables.put(NUM_OFICIO, pNumOficio);
		variables.put(FECHA_OFICIO, FechasUtils.fechaToString(pFechaOficio, "dd 'de' MMMM 'de' yyyy"));
		variables.put(CONCESIONARIO, this.getStringNullProof(pSolicitud.getProveedorSolicitante().getNombre()));
		// Variables cargadas de la tabla de Parámetros
		try {
			variables.put(TITULO_FIRMANTE, paramService.getParamByName(TITULO_FIRMANTE).toUpperCase());
		} catch (Exception ex) {
			variables.put(TITULO_FIRMANTE, VACIO);
		}

		try {
			variables.put(FIRMANTE_OFICIO, paramService.getParamByName(FIRMANTE_OFICIO).toUpperCase());
		} catch (Exception ex) {
			variables.put(FIRMANTE_OFICIO, VACIO);
		}
	}

	/**
	 * Genera un fichero serializado con la plantilla actualizada usando los valores
	 * recibidos del sistema.
	 * 
	 * @param pPlantillaSerializada Bytes de la Plantilla almacenada en BBDD
	 * @param pVarContent           Lista de Variables para actualizar en la
	 *                              plantilla
	 * @param pTables               Lista de Tablas para actualizar en la plantilla
	 * @param pVarHeader            Lista de Variables para actualizar en el header
	 * @return Bytes del Oficio
	 * @throws Exception En caso de Error
	 */
	protected byte[] actualizarVariablesOficio(byte[] plantillaSerializada,
											   HashMap<String, String> varContent,
											   HashMap<String, XWPFTable> tables,
											   HashMap<String, String> varHeader) throws Exception {

		ByteArrayInputStream bais = null;
		ByteArrayOutputStream baos = null;
		HashMap<XWPFParagraph, Integer> marcadores = new HashMap<>();
		int tablas = 0;

		try {
			bais = new ByteArrayInputStream(plantillaSerializada);
			XWPFDocument doc = new XWPFDocument(bais);

			// Reemplazo en el header
			for (XWPFHeader headerVar : doc.getHeaderList()) {
				for (XWPFParagraph paragraph : headerVar.getParagraphs()) {
					reemplazarVariablesEnRuns(paragraph, varHeader, tables, doc, marcadores);
				}
			}

			// Reemplazo en el cuerpo del documento
			for (XWPFParagraph paragraph : doc.getParagraphs()) {
				reemplazarVariablesEnRuns(paragraph, varContent, tables, doc, marcadores);
			}

			// Eliminar marcadores de tablas Excel
			for (XWPFParagraph paragraph : marcadores.keySet()) {
				paragraph.removeRun(marcadores.get(paragraph));
			}

			baos = new ByteArrayOutputStream();
			doc.write(baos);

		} finally {
			if (bais != null) bais.close();
			if (baos != null) baos.close();
		}

		return baos.toByteArray();
	}


	private void reemplazarVariablesEnRuns(XWPFParagraph paragraph,
										   HashMap<String, String> variables,
										   HashMap<String, XWPFTable> tables,
										   XWPFDocument doc,
										   HashMap<XWPFParagraph, Integer> marcadores) {

		List<XWPFRun> runs = paragraph.getRuns();
		if (runs == null || runs.isEmpty()) return;

		// Concatenar texto completo
		StringBuilder fullText = new StringBuilder();
		for (XWPFRun run : runs) {
			String text = run.getText(0);
			if (text != null) fullText.append(text);
		}

		// Reemplazo de variables
		String text = fullText.toString();
		Matcher matcher = Pattern.compile("var\\w+").matcher(text);
		StringBuffer newText = new StringBuffer();

		while (matcher.find()) {
			String variable = matcher.group();
			String replacement = variables.getOrDefault(variable, variable);

			if (variable.contains("Excel") && tables.containsKey(variable)) {
				XmlCursor cursor = paragraph.getCTP().newCursor();
				paragraph.getBody().insertNewTbl(cursor);
				doc.setTable(doc.getTables().size() - 1, tables.get(variable));
				marcadores.put(paragraph, 0); // marcador para eliminar texto
				replacement = ""; // no mostrar texto de variable
			}

			matcher.appendReplacement(newText, Matcher.quoteReplacement(replacement));
		}
		matcher.appendTail(newText);

		// Reemplazar solo runs con texto
		int runIndex = 0;
		String replaced = newText.toString();
		for (XWPFRun run : runs) {
			String originalText = run.getText(0);
			if (originalText != null && runIndex < replaced.length()) {
				int length = originalText.length();
				String subText = replaced.substring(runIndex, Math.min(runIndex + length, replaced.length()));
				run.setText(subText, 0);
				runIndex += length;
			} else if (originalText != null) {
				run.setText("", 0); // limpiar texto sobrante
			}
		}

		// Si queda texto sin asignar, crear un nuevo run copiando estilo del último run con texto
		if (runIndex < replaced.length()) {
			XWPFRun lastStyledRun = null;
			for (int i = runs.size() - 1; i >= 0; i--) {
				if (runs.get(i).getText(0) != null) {
					lastStyledRun = runs.get(i);
					break;
				}
			}

			XWPFRun extraRun = paragraph.createRun();
			extraRun.setText(replaced.substring(runIndex));

			// Copiar estilo si existe
			if (lastStyledRun != null) {
				extraRun.setFontSize(lastStyledRun.getFontSize());
				extraRun.setFontFamily(lastStyledRun.getFontFamily());
				extraRun.setBold(lastStyledRun.isBold());
				extraRun.setItalic(lastStyledRun.isItalic());
				extraRun.setColor(lastStyledRun.getColor());
				extraRun.setUnderline(lastStyledRun.getUnderline());
			}
		}
	}




	/**
	 * Fusiona columnas de una fila horizontalmente.
	 * 
	 * @param pTabla        Instancia de la tabla.
	 * @param pFila         Fila seleccionada cuyas celdas se van a fusionar.
	 * @param pDesdeColumna Columna de inicio de fusión.
	 * @param pHastaColumna Columna final de Fusión.
	 */
	protected static void fusionarCeldas(XWPFTable pTabla, int pFila, int pDesdeColumna, int pHastaColumna) {

		for (int cellIndex = pDesdeColumna; cellIndex < pHastaColumna; cellIndex++) {
			XWPFTableCell cell = pTabla.getRow(pFila).getCell(cellIndex);
			if (cellIndex == pDesdeColumna) {
				// The first merged cell is set with RESTART merge value
				cell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.RESTART);
			} else {
				// Cells which join (merge) the first one, are set with CONTINUE
				cell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.CONTINUE);
			}
		}
	}

	/**
	 * Genera una celda con el texto y estilo indicado.
	 * 
	 * @param pCell     Celda a formatear.
	 * @param pTexto    Texto de la celda.
	 * @param pFontSize Tamaño de fuente.
	 * @param pBold     Negrita.
	 */
	protected static void generaCelda(XWPFTableCell pCell, String pTexto, int pFontSize, boolean pBold) {

		XWPFParagraph cellParagraph = pCell.getParagraphs().get(0);
		cellParagraph.setAlignment(ParagraphAlignment.CENTER);
		XWPFRun cellRun = cellParagraph.createRun();
		cellRun.setFontFamily("Arial");
		cellRun.setFontSize(pFontSize);
		cellRun.setBold(pBold);
		cellRun.setText(pTexto);
	}

	/**
	 * Genera una celda con el texto, estilo y alineación indicada.
	 * 
	 * @param pCell                    Celda a formatear.
	 * @param pTexto                   Texto de la celda.
	 * @param pFontSize                Tamaño de fuente.
	 * @param pBold                    si es o no en negrita.
	 * @param tipoAlineacionHorizontal tipo de alineación para el texto en
	 *                                 horizontal (centro, derecha, izquierda)
	 * @param tipoAlineacionVertical   tipo de alineación para el texto en vertical
	 *                                 (arriba, al centro, abajo)
	 * @author Roberto Shirásago Domínguez
	 */
	protected static void generaCeldaAlineada(XWPFTableCell pCell, String pTexto, int pFontSize, boolean pBold,
			ParagraphAlignment tipoAlineacionHorizontal, TextAlignment tipoAlineacionVertical) {

		XWPFParagraph cellParagraph = pCell.getParagraphs().get(0);
		cellParagraph.setAlignment(tipoAlineacionHorizontal);
		cellParagraph.setVerticalAlignment(tipoAlineacionVertical);
		XWPFRun cellRun = cellParagraph.createRun();
		cellRun.setFontFamily("Arial");
		cellRun.setFontSize(pFontSize);
		cellRun.setBold(pBold);
		cellRun.setText(pTexto);
	}

	/**
	 * Devuelve el String del tipo de Red para las tablas de numeración.
	 * 
	 * @param pTipoRed       Información del tipo de Red
	 * @param pTipoModalidad Información del tipo de Modalidad
	 * @return String
	 */
	protected static String getTipoRed(TipoRed pTipoRed, TipoModalidad pTipoModalidad) {

		if (pTipoRed.getCdg().equals(TipoRed.FIJA)) {
			return pTipoRed.getDescripcion().toUpperCase();

		} else if (pTipoRed.getCdg().equals(TipoRed.MOVIL)) {
			StringBuffer sbTipoRed = new StringBuffer();
			sbTipoRed.append(pTipoRed.getDescripcion());
			if (pTipoModalidad != null) {
				sbTipoRed.append("-").append(pTipoModalidad.getDescripcion());
			}
			return sbTipoRed.toString().toUpperCase();

		} else {
			return pTipoRed.getDescripcion().toUpperCase();
		}
	}

	/**
	 * Recupera el valor del String o un "" si es nulo.
	 * 
	 * @param pValue String
	 * @return String pasado como parámetro o "" si es nulo.
	 */
	private String getStringNullProof(String pValue) {
		if (pValue != null) {
			return pValue;
		}
		return VACIO;
	}

	@Override
	public void setParamService(IParametrosService paramService) {
		this.paramService = paramService;
	}

	/**
	 * Devuelve la instancia del servicio de parámetros.
	 * 
	 * @return IParametrosService
	 */
	protected IParametrosService getParamService() {
		return paramService;
	}

	@Override
	public void setSeriesNngService(ISeriesNngService seriesNngService) {
		this.seriesNngService = seriesNngService;
	}

	/**
	 * Devuelve la instancia del servicio de series de numeración no geográfica.
	 * 
	 * @return ISeriesNngService
	 */
	protected ISeriesNngService getSeriesNngService() {
		return seriesNngService;
	}

	@Override
	public void setCodigosCpsiService(ICodigoCPSIService codigosCpsiService) {
		this.codigosCpsiService = codigosCpsiService;
	}

	/**
	 * Recupera el servicio de Códigos CPSI para oficios de Solicitudes UIT.
	 * 
	 * @return the codigosCpsiService Instancia del servicio de códigos CPSI.
	 */
	protected ICodigoCPSIService getCodigosCpsiService() {
		return codigosCpsiService;
	}

}
