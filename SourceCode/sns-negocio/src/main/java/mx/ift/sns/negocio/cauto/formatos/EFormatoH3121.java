package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.transaction.Transactional;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.cauto.UserErrorConstants;
import mx.ift.sns.negocio.utils.ValidaGeneralHelper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.nng.EstatusIntegracionNngCIR;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.TipoIntegracionCIR;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;
import mx.ift.sns.modelo.solicitud.TipoNumeracionSol;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.cauto.UserErrorManager;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.ISeriesService;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.negocio.nng.ISolicitudesNngService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase de implementación que contiene la lógica para el procesamiento del
 * formato H3121 que pertenece a la integración de códigos IDO/IDD
 * 
 * @author MAVO
 * @since 14 de noviembre de 2023
 * @version 1.0
 * 
 */
public class EFormatoH3121 implements Serializable {

	/**
	 * Identificador único de clase para serializar el objeto.
	 */
	private static final long serialVersionUID = 2196816229933486908L;

	/** Constante del log de la clase */
	private static final Logger logger = LoggerFactory.getLogger(EFormatoH3121.class);

	/** Código del formato de asignación de numeraciones */
	private static final String CODIGO_FORMATO = "H3121";

	/** Constante de posición de fila de la pestaña 1 */
	private static final int FILA_DATOS = 6;

	/** Identifica el tipo de numeración que se procesa en el eformato */
	private static final int TIPO_NUMERACION_CON_ERROR = 0;
	private static final int TIPO_NUMERACION_NO_GEOGRAFICA = 2;

	/** Indica las hojas del archivo excel por posicion */
	private static final int POSICION_HOJA_1 = 0;
	private static final int POSICION_HOJA_3 = 2;

	// Constantes de posiciones de columnas
	private static final int COLUMNA_A = 0;
	private static final int COLUMNA_B = 1;
	private static final int COLUMNA_C = 2;
	private static final int COLUMNA_D = 3;
	private static final int COLUMNA_E = 4;
	private static final int COLUMNA_F = 5;
	private static final int COLUMNA_G = 6;
	private static final int COLUMNA_H = 7;
	private static final int COLUMNA_I = 8;
	private static final int COLUMNA_J = 9;
	private static final int COLUMNA_K = 10;

	private String EMPTY_STRING = "";

	/**
	 * Servicio de datos del proveedor
	 */
	@EJB(name = "ProveedoresService")
	private IProveedoresService proveedoresService;

	/** Servicio de Series NNG. */
	@EJB
	private ISeriesNngService seriesNngService;

	/** Servicio de códigos de PST. */
	@EJB
	private IAsignacionCodIdnService codigosPstService;

	/** Servicio para rango serie. */
	@EJB(name = "SeriesService")
	private ISeriesService seriesService;

	/** Servicio para obtener las zonas */
	@EJB(mappedName = "OrganizacionTerritorialService")
	private IOrganizacionTerritorialService otService;

	@EJB(mappedName = "SolicitudesNngService")
	private ISolicitudesNngService solicitudesNngService;

	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;

	@EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solicitudesService;

	/** Variables para manejo de errores */
	private List<ErroresFormato> catalogoErrores;
	private UserErrorManager msjsError;

	/**
	 * Variable de la Clase en donde se encuentran las validaciones para el formato
	 */
	private ValidacionesAutomaticas validaciones;

	/** Variables globales a usar en diferentes métodos */
	private Proveedor proveedor;
	private int cantNum;
	private List<String[]> numeracionList;
	private Date fechaSolicitud;
	private BigDecimal folio;
	private CatalogoCodigosPst codigoPst;

	/**
	 * Variable que toma el valor 1 para tipo de integración nacional o 2 para no
	 * geográfica ayuda a identificar cuál pestaña se validará y si la numeración es
	 * bloque o específica
	 */
	private int tipoNumeracion;

	/** Inicialización de variables */
	@PostConstruct
	public void init() {
		proveedor = null;
		numeracionList = null;
		fechaSolicitud = null;
		folio = null;
		codigoPst = null;
	}

	/**
	 * Método que procesa el eformato H3121 de integración de códigos IDO/IDD este
	 * método es llamado por medio de un job para su ejecución.
	 * 
	 * @param file:        el archivo excel del eFormato
	 * @param cargaAutoEntity: identificador del registro de la solicitud
	 * @return FormatoDTO: objeto con los datos del formato procesado
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormato(FileInputStream file, CargaAutoEntity cargaAutoEntity) throws Exception {
		FormatoDTO H3121 = new FormatoDTO();
		H3121.setFormato(CODIGO_FORMATO);
		try {
			// Inicializa variables
			catalogoErrores = new ArrayList<ErroresFormato>();
			msjsError = new UserErrorManager();
			validaciones = new ValidacionesAutomaticas();
			cantNum = 0;
			tipoNumeracion = 0;

			// Se sacan los datos del excel y se pasan al DTO

			Workbook archivo = new XSSFWorkbook(file);

			// 1.- Se valida la primera pestaña del archivo
			this.validaPrimeraPestania(archivo, cargaAutoEntity.getSolicitud());

			// 2.- Se valida si hay errores, si hay se termina el flujo
			if (!catalogoErrores.isEmpty()) {
				archivo.close();
				H3121.setErrores(catalogoErrores);
				return H3121;
			}

			// 3.- Se valida la tercera pestaña del archivo
			if (tipoNumeracion == TIPO_NUMERACION_NO_GEOGRAFICA) {
				this.validaTerceraPestania(archivo);
			}
			// 3.- Se valida si el tipo de numeración es incorrecta
			else {
				msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_NUMERACION_INEXISTENTE,
						UserErrorManager.TIPO_ERROR_NEGOCIO, "valor de la celda:" + tipoNumeracion,
						"Fila:" + FILA_DATOS + " Columna:" + COLUMNA_G);
				logger.error("Error en el tipo de solicitud");
			}

			// 4.- Se valida si hay errores, si hay se termina el flujo
			if (!catalogoErrores.isEmpty()) {
				archivo.close();
				H3121.setErrores(catalogoErrores);
				return H3121;
			}

			// 5.- Se procesa la información para guardar en objeto que llegará a BD
			SolicitudIntegracionCIR solicitud = (SolicitudIntegracionCIR) cargaAutoEntity.getSolicitud();
			this.generaSolicitudIntegracion(solicitud);
			solicitud = this.generaListaCodigosNNG(solicitud);

			// 6.- Se valida si hay errores, si hay se termina el flujo
			if (!catalogoErrores.isEmpty()) {
				archivo.close();
				H3121.setErrores(catalogoErrores);
				return H3121;
			}

			// 7.- Se almacena el objeto en BD
			return this.guardaSolicitudEnBd(H3121, archivo, solicitud);
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_INESPERADO, UserErrorManager.TIPO_ERROR_JAVA,
					e.getMessage(), EMPTY_STRING);
			logger.error("Error al generar la solicitud ", e);
			H3121.setErrores(catalogoErrores);
			return H3121;

		}

	}

	/**
	 * validaciones primera hoja
	 *
	 * @param archivo
	 */
	private void validaPrimeraPestania(Workbook archivo, Solicitud solicitud) {
		try {
			Sheet primerHoja = archivo.getSheetAt(POSICION_HOJA_1);
			String fet = null;

			// Se valida el nombre de la pestaña de la hoja 1
			ValidaGeneralHelper.validaNombreHojaUno(primerHoja, catalogoErrores);

			//Celda A
			folio = ValidaGeneralHelper.validaCeldaFolioVE(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_A), catalogoErrores, solicitud.getId(), solicitudesService);

			//Celda B
			fechaSolicitud = ValidaGeneralHelper.validaCeldaFecha(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_B), catalogoErrores);

			//Celda C
			proveedor = ValidaGeneralHelper.validaCeldaFET(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_C), catalogoErrores, proveedoresService);
			if (Objects.nonNull(proveedor)) {
				fet = proveedor.getFet();
			}

			//celda D
			ValidaGeneralHelper.validaCeldaNombreProveedor(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_D), proveedor, catalogoErrores, proveedoresService);

			//celda E
			validaIdoIDD(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_E), fet);

			//celda F
			validaIdoConcecionario(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_F), fet);

			//celda G
			validaTipoNumeracion(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_G));

			//celda H
			validaManifestacion(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_I));

		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_INESPERADO, UserErrorManager.TIPO_ERROR_JAVA,
					e.getMessage(), EMPTY_STRING);
			logger.error("Error al generar la solicitud " + e);
		}
	}

	private void validaManifestacion(Cell cell){
		if (validaciones.validaSINull(cell)) {
			agregarError("Manifestación sin valor", "El campo I7 viene vacío, favor de indicar el valor en el archivo");
		}else if (validaciones.validarValorAcepto(cell)) {
			msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_FORMATO_INVALIDO,
					UserErrorManager.TIPO_ERROR_FORMATO, cell.toString(), msjsError.posicionCelda(cell));
		}
	}

	private void validaTipoNumeracion(Cell cell){
		if (validaciones.validaSINull(cell)){
			agregarError("Tipo numeración sin valor", "La celda G7 no contiene un valor correcto. ");
		}else {
			tipoNumeracion = validaciones.validaTipoNumeracion(cell);
			if (tipoNumeracion == TIPO_NUMERACION_CON_ERROR) {
				msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_NUMERACION_INEXISTENTE,
						UserErrorManager.TIPO_ERROR_NEGOCIO, cell.toString(), msjsError.posicionCelda(cell));
			}
		}
	}

	private void validaIdoIDD(Cell celda, String fet){
		if (validaciones.validaSINull(celda)){
			agregarError("No se ingresó 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT'.",
					"Verifique que de las celdas E7 solo una tenga valor.");
		}else if (!validaciones.validaFormatoNumericoConCeros(celda,3)) {
			agregarError("IDO sin valor numérico", "La celda E7 de la primera hoja debe tener un valor numérico");
		}else if (Objects.nonNull(fet)){
			BigDecimal codigo= ValidaGeneralHelper.converTextNumericToBigdecimal(celda);
			CatalogoCodigosPst codigoBuscado = asigacionesService.getCodigoByFETAndCodigo(fet ,codigo);
			if (Objects.isNull(codigoBuscado)) {
				agregarError("El 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT' no está relacionado con el FET o FER de la solicitud.",
						"El campo IDO de la celda E7 no corresponde al FET solicitante");
			} else {
				proveedor = codigoBuscado.getPst();
			}
		}
	}

	private void validaIdoConcecionario(Cell celda, String fet){
		if (validaciones.validaSINull(celda)){
			agregarError("Falta el 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT' para el 'CONCESIONARIO DE RED (IDO/IDD)'.",
					"El valor de la celda F7 viene en blanco. Favor de ingresar el Concesionario de uso comercial.");
		}else if (!validaciones.validaFormatoNumericoConCeros(celda,3)) {
			agregarError( "Concesionario de red (IDO) sin valor numérico",
					"La celda F7 de la primera hoja debe tener un valor numérico");
		}else if (Objects.nonNull(fet)){
			BigDecimal codigo= ValidaGeneralHelper.converTextNumericToBigdecimal(celda);
			CatalogoCodigosPst codigoBuscado = asigacionesService.getCodigoByFETAndCodigo(fet ,codigo);
			if (Objects.isNull(codigoBuscado) || !codigoBuscado.getTipoCodigo().getTipoCodigo().equals(CatalogoTipoCodigo.IDO_STR)) {
				agregarError("El 'IDO' de 'TIPO DE PST CONCESIONARIO DE RED no está relacionado con el FET o FER de la solicitud.", "El campo IDO de la celda F7 no corresponde al FET solicitante.");
			} else {
				codigoPst = codigoBuscado;
			}
		}
	}

	public void agregarError(String error, String descripcion){
		ErroresFormato errorFormato = new ErroresFormato();
		errorFormato.setError(error);
		errorFormato.setDescripcion(descripcion);
		catalogoErrores.add(errorFormato);
	}

	/***
	 * Método que permite realizar las validaciones de las filas y celdas de la
	 * primer pestania del archivo en caso de haber error, agrega elementos a la
	 * lista de errores. En el formato H3121, en la pestaña 1 la única fila que
	 * tiene datos de ventanilla es la fila 7, la fila 6 contiene todos los
	 * encabezados de cada celda aunque no tengan valores, por lo que se obtienen
	 * los valores de las celdas de la la fila 7 para validarlos
	 * 
	 * @param hoja: pestaña del formato excel que se va a validar
	 * @return regresa el tipo de numeración que se está solicitando
	 */
	private void validaPrimeraPestania(Workbook archivo) {

		Sheet primerHoja = archivo.getSheetAt(POSICION_HOJA_1);
		Cell celda;
		Iterator<Cell> iteradorDeCeldas;
		String fet = "";

		try {

			// Se valida el nombre de la pestaña de la hoja 1
			if (!validaciones.validarNombreHoja1(primerHoja)) {
				msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_NOMBRE_HOJA_UNO,
						UserErrorManager.TIPO_ERROR_FORMATO, "", "");
			}

			iteradorDeCeldas = primerHoja.getRow(FILA_DATOS).cellIterator();
			while (iteradorDeCeldas.hasNext()) {

				// Se obtiene la celda en especifico
				celda = iteradorDeCeldas.next();
				int posicionCelda = celda.getColumnIndex();

				if (posicionCelda == COLUMNA_H || posicionCelda == COLUMNA_J || posicionCelda == COLUMNA_K) {
					continue;
				}

				// Valida que la celda tenga datos
				if (!validaciones.validaCeldaConDatos(celda)) {
					// La celda está vacía
					msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_CELDA_SIN_DATOS,
							UserErrorManager.TIPO_ERROR_NEGOCIO, celda.toString(), msjsError.posicionCelda(celda));
					continue;
				}

				// Valida que A, E y F sean numéricas
				if ((posicionCelda == COLUMNA_A )
						&& !validaciones.validaCelNumOTextConNumero(celda)) {
					// marca error cuando no es de tipo numérico
					msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_CELDA_NO_NUMERICA,
							UserErrorManager.TIPO_ERROR_FORMATO, celda.toString(), msjsError.posicionCelda(celda));
				} else {
					if (posicionCelda == COLUMNA_A) {
						folio = BigDecimal.valueOf(celda.getNumericCellValue());
					}
				}

				// Valida que B sea de tipo fecha
				if (posicionCelda == COLUMNA_B && validaciones.validarCeldaTipoFecha(celda)) {
					msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_FORMATO_FECHA,
							UserErrorManager.TIPO_ERROR_FORMATO, celda.toString(), msjsError.posicionCelda(celda));
				} else {
					if (posicionCelda == COLUMNA_B) {
						fechaSolicitud = celda.getDateCellValue();
					}
				}

				// Valida el FET y trae datos del proveedor
				if (posicionCelda == COLUMNA_C) {
					if (validaciones.validarCeldaFET(celda)) {
						msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_FORMATO_FET,
								UserErrorManager.TIPO_ERROR_FORMATO, celda.toString(), msjsError.posicionCelda(celda));
					} else {
						fet = celda.getStringCellValue();
						proveedor = proveedoresService.getProveedorByFET(fet);
						if (proveedor == null) {
							msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_NO_EXISTE_PROVEEDOR,
									UserErrorManager.TIPO_ERROR_BASE, celda.toString(), msjsError.posicionCelda(celda));
						}
					}
				}

				// Se valida IDO o IDA del solicitante del archivo contra el IDO del proveedor
				//actualizar la referencia del proveedor cuando se valida el IDO principal del proveedor
				if (posicionCelda == COLUMNA_E && proveedor != null) {
					proveedor = ValidaGeneralHelper.validaIdoIdaByFetAndCodigo(celda, proveedor, fet, asigacionesService, catalogoErrores,
							"IDO/IDD diferente al del proveedor registrado en el sistema",
							"El número contenido en el archivo no corresponde al que está registrado en el sistema para ese proveedor."+msjsError.posicionCelda(celda));
				}

				// Se valida que el ido a cambiar del archivo se encuentre dentro de la lista de
				// IDOs del PST solicitante
				if (posicionCelda == COLUMNA_F && proveedor != null) {
					ValidaGeneralHelper.validaIdoIdaByFetAndCodigo(celda, proveedor, fet, asigacionesService, catalogoErrores,
							"IDO/IDD diferente al del proveedor registrado en el sistema",
							"El número contenido en el archivo no corresponde al que está registrado en el sistema para ese proveedor."+msjsError.posicionCelda(celda));
				}

				// Valida y obtiene el tipo de numeración solcitada
				if (posicionCelda == COLUMNA_G) {
					tipoNumeracion = validaciones.validaTipoNumeracion(celda);
					if (tipoNumeracion == TIPO_NUMERACION_CON_ERROR) {
						msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_NUMERACION_INEXISTENTE,
								UserErrorManager.TIPO_ERROR_NEGOCIO, celda.toString(), msjsError.posicionCelda(celda));
					}
				}

				// Valida el manifiesto
				if (posicionCelda == COLUMNA_I && validaciones.validarValorAcepto(celda)) {
					msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_FORMATO_FET,
							UserErrorManager.TIPO_ERROR_FORMATO, celda.toString(), msjsError.posicionCelda(celda));
				}

			}
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_INESPERADO, UserErrorManager.TIPO_ERROR_JAVA,
					e.getMessage(), EMPTY_STRING);
			logger.error("Error al generar la solicitud ", e);
		}
	}

	/**
	 * Método que permite validar la segunda hoja del formato específico H3125
	 * 
	 * En el formato H3121, en la pestaña 2 solo se tienen 3 columnas y N filas, la
	 * columna A es un consecutivo que viene llenado aunque no haya información en
	 * la otra columna por lo que se obtienen los valores de las columnas B y C para
	 * validarlos
	 * 
	 * @param hoja: pestaña del formato excel que se va a validar
	 * 
	 */
	private void validaTerceraPestania(Workbook archivo) {

		Sheet terceraHoja = archivo.getSheetAt(POSICION_HOJA_3);
		numeracionList = new ArrayList<String[]>();
		cantNum = 0;

		boolean celdaConDatos = true;
		boolean tipoNumeracionElegido = true;
		RangoSerieNng rango = null;

		try {
			// Se valida el nombre de la pestaña de la hoja 1
			if (!validaciones.validarNombreHoja3(terceraHoja)) {
				msjsError.agregaError(catalogoErrores, 100, 2, "", "");
			}
			boolean hojaConDatos = false;
			int numeroHoja = 3;
			// comienza el recorrido de cada fila validando ambas celda
			for (int i = 2; i <= terceraHoja.getLastRowNum(); i++) {
				Row fila = terceraHoja.getRow(i);
				if (Objects.isNull(fila)){
					break;
				}
				Cell numConsecutivo = fila.getCell(COLUMNA_A);
				Cell numInicial = fila.getCell(COLUMNA_B);
				Cell numFinal = fila.getCell(COLUMNA_C);
				boolean errorEnLaFila = false;

				if (validaciones.validaCeldaConDatos(numFinal) ||
								validaciones.validaCeldaConDatos(numInicial)) {
					hojaConDatos = true;
					//sa valida que el indice sea numerico y consecutivo
					if (validaciones.validaSINull(numConsecutivo)) {
						agregarError("Identificador sin valor", "El campo viene vacío, favor de indicar el valor en el archivo");
						errorEnLaFila = true;
					} else if (!validaciones.validarSiCeldaEsTipoNumerico(numConsecutivo)) {
						agregarError("Identificador sin valor numérico", "La campo debe tener un valor numérico");
						errorEnLaFila = true;
					} else if (numConsecutivo.getNumericCellValue() != (i - 1)) {
						agregarError("Número consecutivo incorrecto", "La celda A" + (i + 1) + " de la hoja " + numeroHoja + " no es correcto");
						errorEnLaFila = true;
					}

					if (validaciones.validaSINull(numInicial)) {
						ErroresFormato errorA = new ErroresFormato();
						errorA.setError("Columna B sin valor");
						errorA.setDescripcion("La celda B" + (i + 1) + " de la hoja " + numeroHoja + " sin valor");
						catalogoErrores.add(errorA);
						errorEnLaFila = true;
					} else if (!validaciones.validarSiCeldaEsTipoNumerico(numInicial)) {
						agregarError("La celda debe ser numerica", "La celda debe tener un valor numérico.");
						errorEnLaFila = true;
					} else if (validaciones.validarLongitud10Digitos(numInicial)) {
						agregarError("Número inicial sin longitud de 10 digitos",
								"La celda B" + (i + 1) + " de la hoja 2 debe tener una longitud de 10");
						errorEnLaFila = true;
					}

					if (validaciones.validaSINull(numFinal)) {
						ErroresFormato errorA = new ErroresFormato();
						errorA.setError("Columna C sin valor");
						errorA.setDescripcion("La celda C" + (i + 1) + " de la hoja " + numeroHoja + " sin valor");
						catalogoErrores.add(errorA);
						errorEnLaFila = true;
					} else if (!validaciones.validarSiCeldaEsTipoNumerico(numFinal)) {
						agregarError("La celda debe ser numerica", "La celda debe tener un valor numérico.");
						errorEnLaFila = true;
					} else if (validaciones.validarLongitud10Digitos(numFinal)) {
						agregarError("Número final sin longitud de 10 digitos",
								"La celda C" + (i + 1) + " de la hoja 2 debe tener una longitud de 10");
						errorEnLaFila = true;
					}

					// Si ya hubo errores en el formato ya no continuamos con las validaciones de la
					// comparación de numeraciones
					if (errorEnLaFila) {
						continue;
					}


					numInicial.setCellType(Cell.CELL_TYPE_STRING);
					numFinal.setCellType(Cell.CELL_TYPE_STRING);
					// Si las dos celdas son numéricas, crea una lista de numeraciones para no
					// iterar el archivo nuevamente

					Map<String, String> numeracionDescompuestaInicio = this
							.descomponerNumeracion(numInicial.getStringCellValue());
					BigDecimal claveServicioI = new BigDecimal(numeracionDescompuestaInicio.get("NIR"));
					BigDecimal idSnaI = new BigDecimal(numeracionDescompuestaInicio.get("SNA"));
					String numeracionInicioIString = numeracionDescompuestaInicio.get("NUMERACION");
					int numeracionInicioI = Integer.valueOf(numeracionDescompuestaInicio.get("NUMERACION"));

					// Descomponemos la numeracion final
					Map<String, String> numeracionDescompuestaFinal = this
							.descomponerNumeracion(numFinal.getStringCellValue());
					BigDecimal claveServicioF = new BigDecimal(numeracionDescompuestaFinal.get("NIR"));
					BigDecimal idSnaF = new BigDecimal(numeracionDescompuestaFinal.get("SNA"));
					String numeracionInicioFString = numeracionDescompuestaFinal.get("NUMERACION");
					int numeracionInicioF = Integer.valueOf(numeracionDescompuestaFinal.get("NUMERACION"));

					// Valida que la clave sea la misma en ambos números
					if (claveServicioI.compareTo(claveServicioF) != 0) {
						agregarError("La clave es diferente en los dos números", "La clave del número inicial es diferente a la clave del número final");
						errorEnLaFila = true;
					}
					// Valida que la sna sea el misma para ambos números
					if (idSnaI.compareTo(idSnaF) != 0) {
						agregarError("La SNA es diferente en los dos números","La SNA del número inicial es diferente a la SNA del número final");
						errorEnLaFila = true;
					}

					//validamos millar
					int rangoAux = numeracionInicioF+1-numeracionInicioI;
					if(rangoAux % 1000 != 0){
						agregarError("Rango sin bloques de millar",
								"La diferencia del rango final contra el rango inicial no es un múltiplo de mil en la fila " + (i+1) + " de la hoja " + 2 +
										", favor de validar la información");
						errorEnLaFila=true;
					}

					if (errorEnLaFila) {
						continue;
					}
					// Se revisa que los rangos coincidan con los registrados en el Plan Nacional de
					// Numeración o que correspondan a bloques de millar completos que puedan
					// fraccionarse

					// Se agrega a la lista
					String[] numeracion = new String[3];
					numeracion[0] = numInicial.getStringCellValue();
					numeracion[1] = numFinal.getStringCellValue();
					// Se selecciona el tipo de numeración
					if (tipoNumeracionElegido) {
						if (numeracion[0].equalsIgnoreCase(numeracion[1])) {
							tipoNumeracion = 3;
							tipoNumeracionElegido = false;
						} else {
							tipoNumeracion = 4;
							tipoNumeracionElegido = false;
						}
					}
					// Valida que la fila sea del mismo tipo que la anterior
					if (tipoNumeracion == 4 && numeracion[0].equalsIgnoreCase(numeracion[1])) {
						msjsError.agregaError(catalogoErrores, 209, 1, String.valueOf(tipoNumeracion),
								msjsError.posicionCelda(numFinal));
					} else if (tipoNumeracion == 3 && !numeracion[0].equalsIgnoreCase(numeracion[1])) {
						msjsError.agregaError(catalogoErrores, 208, 1, String.valueOf(tipoNumeracion),
								msjsError.posicionCelda(numFinal));
					}
					// Validar que el rango exista
					rango = seriesNngService.getRangoSerieByFraccion(claveServicioI, idSnaI,
							numeracionInicioIString, numeracionInicioFString, proveedor);
					if (rango == null) {
						// No existe el rango
						agregarError("Rango no existente", "El rango no existe en la base de datos");
					} else {
						// Si existe el rango
						numeracion[2] = String.valueOf(rango.getId().getId());
						numeracionList.add(numeracion);
						cantNum = cantNum + 1;
					}
				} else {
					break;
				}
			}

			if (!hojaConDatos){
				agregarError("Identificador sin valor", "El campo viene vacío, favor de indicar el valor en el archivo");
				agregarError("Columna B sin valor", "La celda B  de la hoja " + numeroHoja + " sin valor");
				agregarError("Columna C sin valor","La celda C de la hoja " + numeroHoja + " sin valor");
			}

		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), EMPTY_STRING);
			logger.error("Error al generar la solicitud ", e);
		}
	}

	/**
	 * Método que permite asignar los valores del archivo al objeto solicitud
	 * 
	 * @param solicitud
	 */
	private void generaSolicitudIntegracion(SolicitudIntegracionCIR solicitud) {

		try {

			EstadoSolicitud estadoSolicitud = null;
			TipoSolicitud objTipoSolicitud = null;
			Contacto representanteLegal = null;
			List<Contacto> representantes = null;

			// Folio de ventanilla
			solicitud.setIdTramiteControl(folio);

			// Fecha de solicitud
			solicitud.setFechaSolicitud(fechaSolicitud);

			// FET
			solicitud.setFET(proveedor.getFet());

			// Tipo de numeración
			TipoNumeracionSol tipoNum = new TipoNumeracionSol();

			switch (tipoNumeracion) {
			case 3:
				tipoNum.setIdTipoNumeracion(TipoNumeracionSol.NNGESPECIFICA);
				break;
			case 4:
				tipoNum.setIdTipoNumeracion(TipoNumeracionSol.NNGBLOQUE);
				break;
			default:
				break;
			}
			solicitud.setIdTipoNumeracion(tipoNum);

			// Tipo de solicitud porque el dato está en la clase padre
			objTipoSolicitud = new TipoSolicitud();
			objTipoSolicitud.setCdg(TipoSolicitud.INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDO_IDD);
			solicitud.setTipoSolicitud(objTipoSolicitud);

			// tipo de código para identificar si la solicitud es IDO o IDA
			CatalogoTipoCodigo tipoCodigo = new CatalogoTipoCodigo();
			if (proveedor.getTipoProveedor().getCdg().equalsIgnoreCase(TipoProveedor.COMERCIALIZADORA)) {
				tipoCodigo.setId(new BigDecimal(CatalogoTipoCodigo.IDA_ID));
			} else {
				tipoCodigo.setId(new BigDecimal(CatalogoTipoCodigo.IDO_ID));
			}
			solicitud.setIdTipoCodigo(tipoCodigo);

			// estado de la solicitud porque el dato está en la clase padre
			estadoSolicitud = new EstadoSolicitud();
			estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
			solicitud.setEstadoSolicitud(estadoSolicitud);

			// Obtiene los datos del representante legal
			solicitud.setProveedorSolicitante(proveedor);
			representantes = proveedoresService.getRepresentantesLegales("RL", proveedor.getId());

			if (representantes != null) {
				representanteLegal = proveedoresService.getRepresentantesLegales("RL", proveedor.getId()).get(0);
				solicitud.setRepresentanteLegal(representanteLegal);
			}

			if (representanteLegal == null) {
				msjsError.agregaError(catalogoErrores, 56, 3,
						"no se encontró el representante legal del proveedor en la base de datos", "");
			}

			// Genera Clasificación archivistica
			ClasificacionArchivistica clasif = new ClasificacionArchivistica();
			clasif.setId(ClasificacionArchivistica.INTEGRACION_CIR_IDO);
			solicitud.setClasificacionArchivistica(clasif);

		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), EMPTY_STRING);
			logger.error("Error al generar la solicitud ", e);
		}
	}

	/**
	 * *Método que permite generar la lista de códigos no geográficos a integrar
	 * 
	 * @param solicitud
	 * @return regresa la solicitud con la lista de códigos a integrar.
	 */
	private SolicitudIntegracionCIR generaListaCodigosNNG(SolicitudIntegracionCIR solicitud) {
		try {
			// Se itera la lista de numeraciones
			List<IntegracionCIRSolicitadosNng> integracionesSolicitadas = new ArrayList<IntegracionCIRSolicitadosNng>();

			for (String[] numeracion : numeracionList) {
				// Creamos objetos y tomamos valores de la lista
				IntegracionCIRSolicitadosNng integracion = new IntegracionCIRSolicitadosNng();

				// Dato de la solicitud
				integracion.setSolicitudIntegracion(solicitud);

				// tipoIntegracion
				TipoIntegracionCIR tipoInte = new TipoIntegracionCIR();
				tipoInte.setIdTipoIntegracion(TipoIntegracionCIR.IDO_ASIGNATARIO);
				integracion.setTipoIntegracion(tipoInte);

				Map<String, String> numeracionDescompuestaInicio = this.descomponerNumeracion(numeracion[0]);
				BigDecimal claveServicioI = new BigDecimal(numeracionDescompuestaInicio.get("NIR"));
				BigDecimal idSnaI = new BigDecimal(numeracionDescompuestaInicio.get("SNA"));
				String numeracionInicioIString = numeracionDescompuestaInicio.get("NUMERACION");

				// Descomponemos la numeracion final
				Map<String, String> numeracionDescompuestaFinal = this.descomponerNumeracion(numeracion[1]);
				String numeracionInicioFString = numeracionDescompuestaFinal.get("NUMERACION");

				// Obtenemos el rango
				RangoSerieNng rango = seriesNngService.getRangoSerieByFraccion(claveServicioI, idSnaI,
						numeracionInicioIString, numeracionInicioFString, proveedor);

				// claveServicio
				integracion.setClaveServicio(claveServicioI);
				// sna
				integracion.setSna(idSnaI);
				// inicioRango
				integracion.setInicioRango(numeracionInicioIString);
				// finRango
				integracion.setFinRango(numeracionInicioFString);
				// idRangoSerieNng
				integracion.setIdRangoSerieNng(rango);
				// asignatario
				integracion.setAsignatario(proveedor);
				// Datos del IDO a anterior
				integracion.setIdCodigoAnterior(rango.getIdCodigo());

				// estatusIntegracion
				EstatusIntegracionNngCIR estatusIntegracion = new EstatusIntegracionNngCIR();
				estatusIntegracion.setIdEstatusIntegracion(EstatusIntegracionNngCIR.SOLICITADA);
				integracion.setEstatusIntegracion(estatusIntegracion);
				// Datos del IDO a nuevo
				integracion.setIdCodigoNuevo(codigoPst);

				// agregamos a la solicitud
				integracionesSolicitadas.add(integracion);
			}
			solicitud.setIntegracionesSolicitadas(integracionesSolicitadas);
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), EMPTY_STRING);
			logger.error("Error al generar la solicitud ", e);
		}
		return solicitud;
	}

	/**
	 * Método que permite que los datos ya validados y asignados a los objetos sean
	 * insertados o actualizados en la BD
	 *
	 * @param H3121:     objeto que contiene los datos del excel transformados en un
	 *                   DTO
	 * @param archivo:   datos del archivo de excel
	 * @param solicitud: datos de la solicitud que se va a guardar
	 * @return objeto DTO ya validado e insertados en la BD
	 */
	private FormatoDTO guardaSolicitudEnBd(FormatoDTO H3121, Workbook archivo, SolicitudIntegracionCIR solicitud) {

		try {
			logger.debug("inicia la guardado de objetos");
			solicitudesNngService.saveSolicitudCambioIdoBloque(solicitud);
			logger.debug("finaliza guardado");
			H3121.setErrores(catalogoErrores);
			archivo.close();
			logger.debug("Final del procesamiento del eFormato " + CODIGO_FORMATO);
			H3121.setErrores(catalogoErrores);
			return H3121;
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), "Error en la insercción de datos");
			logger.error("3,4", e);
			H3121.setErrores(catalogoErrores);
			return H3121;
		}
	}

	/**
	 * Método para descomponer una numeracion que contiene nir/sna/numeracin
	 * 
	 * @param numeracionCompleta: cadena con la numeracion completa
	 * @return mapa con los valores descompuestos
	 */
	private Map<String, String> descomponerNumeracion(String numeracionCompleta) {

		Map<String, String> numeracionPartes = new HashMap<String, String>();
		String codigoNir = "";
		String idSerie = "";
		String numeracion = "";

		String primerosDosDigitos = numeracionCompleta.substring(0, 2);

		if (primerosDosDigitos.equals("55") || primerosDosDigitos.equals("56") || primerosDosDigitos.equals("33")
				|| primerosDosDigitos.equals("81")) {
			codigoNir = numeracionCompleta.substring(0, 2);
			idSerie = numeracionCompleta.substring(2, 6);
			numeracion = numeracionCompleta.substring(6, 10);
		} else {
			codigoNir = numeracionCompleta.substring(0, 3);
			idSerie = numeracionCompleta.substring(3, 6);
			numeracion = numeracionCompleta.substring(6, 10);
		}

		numeracionPartes.put("NIR", codigoNir);
		numeracionPartes.put("SNA", idSerie);
		numeracionPartes.put("NUMERACION", numeracion);

		return numeracionPartes;
	}
}
