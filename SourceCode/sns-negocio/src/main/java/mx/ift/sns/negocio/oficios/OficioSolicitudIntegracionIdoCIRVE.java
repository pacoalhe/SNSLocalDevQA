
package mx.ift.sns.negocio.oficios;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TextAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.nng.EstatusIntegracionNngCIR;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;
import mx.ift.sns.utils.date.FechasUtils;

/**
 * Clase que contiene los métodos para la generación de oficio de integración
 * CIR ido
 * 
 * @author MAVO
 *
 */
public class OficioSolicitudIntegracionIdoCIRVE extends GeneradorOficio {

	private static final Logger logger = LoggerFactory.getLogger(OficioSolicitudIntegracionIdoCIRVE.class);

	/** Tamaño de letra del contenido de la tabla del archivo */
	private static final int FONT_SIZE_CONTENIDO = 10;

	private SolicitudIntegracionCIR solicitud;

	/** Información del destinatario. */
	private TipoDestinatario destinatario;

	/** Número de oficio asignado. */
	private String numeroOficio;

	/** Fecha de Oficio seleccionada. */
	private Date fechaOficio;

	/** Información Adicional. */
	private String textoAdicional;

	/**
	 * 
	 */
	public OficioSolicitudIntegracionIdoCIRVE(ParametrosOficio pParametros) {
		solicitud = (SolicitudIntegracionCIR) pParametros.getSolicitud();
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
			this.cargaVariablesOficio();
			tablas.put(GeneradorOficio.EXCEL_INTEG_CIR_IDO_NNG_PRE, getTablaPreIntegracion(solicitante));
			tablas.put(GeneradorOficio.EXCEL_INTEG_CIR_IDO_NNG_POST, getTablaPostIntegracion(solicitante));
		case TipoDestinatario.PST_SOLICITANTE:
			this.cargaVariablesOficio();
			tablas.put(GeneradorOficio.EXCEL_INTEG_CIR_IDO_NNG_PRE, getTablaPreIntegracion(solicitante));
			tablas.put(GeneradorOficio.EXCEL_INTEG_CIR_IDO_NNG_POST, getTablaPostIntegracion(solicitante));
			break;
		default:
			break;
		}
		// Documento de Oficio
		byte[] documentoOficio = actualizarVariablesOficio(pPlantilla, variables, tablas, header);
		return documentoOficio;
	}

	/**
	 * Carga las variables a sustituir en los oficios de PST Solicititante y Resto
	 * PSTs.
	 * 
	 * @throws Exception error
	 */
	private void cargaVariablesOficio() throws Exception {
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

		if (!StringUtils.isEmpty(textoAdicional)) {
			variables.put(TEXTO_ADICIONAL, textoAdicional);
		} else {
			variables.put(TEXTO_ADICIONAL, GeneradorOficio.VACIO);
		}

		// Clasificacion archivistica
		if (solicitud.getClasificacionArchivistica() != null) {
			variables.put(CLASIFICACION_ARCHIVISTICA, solicitud.getClasificacionArchivistica().getClasificacion());
		} else {
			variables.put(CLASIFICACION_ARCHIVISTICA, GeneradorOficio.VACIO);
		}

		if (!StringUtils.isEmpty(textoAdicional)) {
			variables.put(TEXTO_ADICIONAL, textoAdicional);
		} else {
			variables.put(TEXTO_ADICIONAL, GeneradorOficio.VACIO);
		}

		if (solicitud.getIdTipoCodigo().getTipoCodigo().equalsIgnoreCase(CatalogoTipoCodigo.IDA_STR)) {
			variables.put(INTEGRACION_TIPO_CODIGO, "IDA/PNN");
		} else {
			variables.put(INTEGRACION_TIPO_CODIGO, "IDO/IDD");
		}

		if (solicitud.getClasificacionArchivistica() != null) {
			variables.put(CLASIFICACION_ARCHIVISTICA, solicitud.getClasificacionArchivistica().getClasificacion());
		} else {
			variables.put(CLASIFICACION_ARCHIVISTICA, GeneradorOficio.VACIO);
		}

		if (solicitud.getFechaSolicitud() != null) {
			variables.put(FECHA_SOLICITUD,
					FechasUtils.fechaToString(solicitud.getFechaSolicitud(), "dd 'de' MMMM 'de' yyyy"));
		} else {
			variables.put(FECHA_SOLICITUD, GeneradorOficio.VACIO);
		}

		if (solicitud.getProveedorSolicitante() != null) {
			variables.put(CONCESIONARIO, solicitud.getProveedorSolicitante().getNombre());
		} else {
			variables.put(CONCESIONARIO, GeneradorOficio.VACIO);
		}
		if (solicitud.getIdTramiteControl() != null) {
			variables.put(FOLIO_VE, solicitud.getIdTramiteControl().toString());
		} else {
			variables.put(FOLIO_VE, VACIO);
		}
		String IdoAnterior = null;
		String idoNuevo = null;
		for (IntegracionCIRSolicitadosNng integracionNng : solicitud.getIntegracionesSolicitadas()) {
			if (integracionNng.getEstatusIntegracion()
					.getIdEstatusIntegracion() == EstatusIntegracionNngCIR.INTEGRADO) {
				IdoAnterior = integracionNng.getIdCodigoAnterior().getCodigo().toString();
				idoNuevo = integracionNng.getIdCodigoNuevo().getCodigo().toString();
				break;
			}
		}

		if (IdoAnterior != null) {
			variables.put(CODIGO_ANTERIOR, IdoAnterior);
		} else {
			variables.put(CODIGO_ANTERIOR, GeneradorOficio.VACIO);
		}

		if (idoNuevo != null) {
			variables.put(CODIGO_NUEVO, idoNuevo);
		} else {
			variables.put(CODIGO_NUEVO, GeneradorOficio.VACIO);
		}

	}

	/**
	 * Crea la tabla de por integrar por bloque formato Word (.docx). usando la
	 * librería Apache POI:
	 * 
	 * @param solicitante
	 * @return XWPFTable Tabla Word.
	 * 
	 *         Nos llevamos la variable solicitante en caso de que la tabla sea
	 *         diferente para pst que para otros.
	 */
	private XWPFTable getTablaPreIntegracion(boolean solicitante) {

		// Cabecera
		String[] headerTextIdo = { "CLAVE", "NUM. INICIAL", "NUM. FINAL", "IDO" };
		String[] headerTextIda = { "CLAVE", "NUM. INICIAL", "NUM. FINAL", "IDA" };

		String[] headerText = null;
		if (solicitud.getIdTipoCodigo().getTipoCodigo().equalsIgnoreCase(CatalogoTipoCodigo.IDA_STR)) {
			headerText = headerTextIda;
		} else {
			headerText = headerTextIdo;
		}

		// Tamaño de tabla
		int tableSize = 1; // Cabecera
		for (IntegracionCIRSolicitadosNng integracionNng : solicitud.getIntegracionesSolicitadas()) {
			if (integracionNng.getEstatusIntegracion()
					.getIdEstatusIntegracion() == EstatusIntegracionNngCIR.INTEGRADO) {
				tableSize++;
			}
		}

		// Tabla
		XWPFDocument doc = new XWPFDocument();
		XWPFTable table = doc.createTable(tableSize, headerText.length);

		try {
			// Cabecera
			for (int i = 0; i < headerText.length; i++) {
				generaCelda(table.getRow(0).getCell(i), headerText[i], 10, true);
			}

			// Contenido de la tabla
			int fila = 1; // Empezamos despúes de la cabecera
			for (IntegracionCIRSolicitadosNng integracionNng : solicitud.getIntegracionesSolicitadas()) {
				if (integracionNng.getEstatusIntegracion()
						.getIdEstatusIntegracion() == EstatusIntegracionNngCIR.INTEGRADO) {
					// CLAVE
					generaCeldaAlineada(table.getRow(fila).getCell(0), integracionNng.getClaveServicio().toString(),
							FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

					// NUM. INICIAL = CLAVE+SNA+RANGO INICIAL
					generaCeldaAlineada(table.getRow(fila).getCell(1),
							(integracionNng.getClaveServicio().toString() + integracionNng.getSna().toString()
									+ integracionNng.getInicioRango().toString()),
							FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

					// NUM. FINAL= CLAVE+SNA+RANGO FINAL
					generaCelda(
							table.getRow(fila).getCell(2), (integracionNng.getClaveServicio().toString()
									+ integracionNng.getSna().toString() + integracionNng.getFinRango().toString()),
							FONT_SIZE_CONTENIDO, false);
					// IDO o IDA
					generaCelda(table.getRow(fila).getCell(3),
							integracionNng.getIdCodigoAnterior().getCodigo().toString(), FONT_SIZE_CONTENIDO, false);

					fila++;
				}
			}

		} catch (Exception e) {
			logger.error("Error inesperado", e.getMessage());
		}

		return table;
	}

	/**
	 * Crea la tabla de integrados por bloque n formato Word (.docx). usando la
	 * librería Apache POI:
	 * 
	 * @param solicitante
	 * @return XWPFTable Tabla Word.
	 * 
	 *         Nos llevamos la variable solicitante en caso de que la tabla sea
	 *         diferente para pst que para otros.
	 */
	private XWPFTable getTablaPostIntegracion(boolean solicitante) {
		// Cabecera
		// Cabecera
		String[] headerTextIdo = { "CLAVE", "NUM. INICIAL", "NUM. FINAL", "IDO", "FECHA DE APLICACIÓN " };
		String[] headerTextIda = { "CLAVE", "NUM. INICIAL", "NUM. FINAL", "IDA", "FECHA DE APLICACIÓN " };

		String[] headerText = null;
		if (solicitud.getIdTipoCodigo().getTipoCodigo().equalsIgnoreCase(CatalogoTipoCodigo.IDA_STR)) {
			headerText = headerTextIda;
		} else {
			headerText = headerTextIdo;
		}
		// Tamaño de tabla
		int tableSize = 1; // Cabecera
		for (IntegracionCIRSolicitadosNng integracionNng : solicitud.getIntegracionesSolicitadas()) {
			if (integracionNng.getEstatusIntegracion()
					.getIdEstatusIntegracion() == EstatusIntegracionNngCIR.INTEGRADO) {
				tableSize++;
			}
		}

		// Tabla
		XWPFDocument doc = new XWPFDocument();
		XWPFTable table = doc.createTable(tableSize, headerText.length);

		try {
			// Cabecera
			for (int i = 0; i < headerText.length; i++) {
				generaCelda(table.getRow(0).getCell(i), headerText[i], 10, true);
			}

			// Contenido de la tabla
			int fila = 1; // Empezamos despúes de la cabecera
			for (IntegracionCIRSolicitadosNng integracionNng : solicitud.getIntegracionesSolicitadas()) {
				if (integracionNng.getEstatusIntegracion()
						.getIdEstatusIntegracion() == EstatusIntegracionNngCIR.INTEGRADO) {
					// CLAVE
					generaCeldaAlineada(table.getRow(fila).getCell(0), integracionNng.getClaveServicio().toString(),
							FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

					// NUM. INICIAL = CLAVE+SNA+RANGO INICIAL
					generaCeldaAlineada(table.getRow(fila).getCell(1),
							(integracionNng.getClaveServicio().toString() + integracionNng.getSna().toString()
									+ integracionNng.getInicioRango().toString()),
							FONT_SIZE_CONTENIDO, false, ParagraphAlignment.CENTER, TextAlignment.CENTER);

					// NUM. FINAL= CLAVE+SNA+RANGO FINAL
					generaCelda(
							table.getRow(fila).getCell(2), (integracionNng.getClaveServicio().toString()
									+ integracionNng.getSna().toString() + integracionNng.getFinRango().toString()),
							FONT_SIZE_CONTENIDO, false);
					// IDO O ida
					generaCelda(table.getRow(fila).getCell(3), integracionNng.getIdCodigoNuevo().getCodigo().toString(),
							FONT_SIZE_CONTENIDO, false);

					// fecha de aplicación
					generaCelda(
							table.getRow(fila).getCell(4), FechasUtils
									.fechaToString(integracionNng.getFechaImplementacion(), "dd 'de' MMMM 'de' yyyy"),
							FONT_SIZE_CONTENIDO, false);

					fila++;
				}
			}

		} catch (Exception e) {
			logger.error("Error inesperado", e.getMessage());
		}

		return table;

	}
}
