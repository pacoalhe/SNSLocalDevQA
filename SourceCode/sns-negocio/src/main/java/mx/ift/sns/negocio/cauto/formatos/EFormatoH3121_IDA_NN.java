package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.cauto.UserErrorConstants;
import mx.ift.sns.negocio.utils.FuncionesGenerales;
import mx.ift.sns.negocio.utils.ValidaGeneralHelper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.ng.EstatusIntegracionNnCIR;
import mx.ift.sns.modelo.ng.IntegracionCIRSolicitadosIDANg;
import mx.ift.sns.modelo.ng.RangoSerie;
import mx.ift.sns.modelo.ng.SolicitudIntegracionCIRIdaNn;
import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.series.Nir;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.cauto.UserErrorManager;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.ISeriesService;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase de implementación que contiene la lógica para el procesamiento del
 * formato H3121 que pertenece a la integración de códigos IDA
 * 
 * @author Roberto Shirásago Domínguez
 * @since 21 de diciembre de 2023
 */
public class EFormatoH3121_IDA_NN implements Serializable {

	/**
	 * Identificador único de clase para serializar el objeto.
	 */
	private static final long serialVersionUID = 6903817620026144439L;

	/** Constante del log de la clase */
	private static final Logger logger = LoggerFactory.getLogger(EFormatoH3121_IDA_NN.class);

	/** Código del formato de asignación de numeraciones */
	private static final String CODIGO_FORMATO = "H3121";

	/** Constante de posición de fila de la pestaña 1 */
	private static final int FILA_DATOS = 6;

	/** Identifica el tipo de numeración que se procesa en el eformato */
	private static final int TIPO_NUMERACION_CON_ERROR = 0;

	/** Indica las hojas del archivo excel por posicion */
	private static final int POSICION_HOJA_1 = 0;
	private static final int POSICION_HOJA_2 = 1;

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

	/** Valores que indican si existe o no fraccionamiento para la serie */
	private static final String NO_HAY_FRACCIONAMIENTO = "N";
	private static final String SI_HAY_FRACCIONAMIENTO = "S";

	private static final String EMPTY_STRING = "";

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

	/** Servicio para rango serie. */
	@EJB(name = "NumeracionGeograficaService")
	private INumeracionGeograficaService numeracionNacionalService;

	/** Servicio para obtener las zonas */
	@EJB(mappedName = "OrganizacionTerritorialService")
	private IOrganizacionTerritorialService otService;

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
	private BigDecimal idaPstCambio;
	private List<String[]> numeracionList;
	private Date fechaSolicitud;
	private BigDecimal folio;
	private CatalogoCodigosPst codigoPstAnterior;
	private CatalogoCodigosPst codigoPstCambio;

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
		idaPstCambio = null;
		numeracionList = null;
		fechaSolicitud = null;
		folio = null;
		codigoPstAnterior = null;
		codigoPstCambio= null;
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

		// Inicializa variables
		catalogoErrores = new ArrayList<ErroresFormato>();
		msjsError = new UserErrorManager();
		validaciones = new ValidacionesAutomaticas();
		tipoNumeracion = 0;

		// Se sacan los datos del excel y se pasan al DTO
		FormatoDTO H3121 = new FormatoDTO();
		H3121.setFormato(CODIGO_FORMATO);
		Workbook archivo = new XSSFWorkbook(file);

		// 1.- Se valida la primera pestaña del archivo
		this.validaPrimeraPestania(archivo, cargaAutoEntity.getSolicitud());
		
		// 2.- Se valida si hay errores, si hay se termina el flujo
		if (!catalogoErrores.isEmpty()) {
			archivo.close();
			H3121.setErrores(catalogoErrores);
			return H3121;
		}

		// 3.- Se valida la segunda pestaña del archivo
		this.validaSegundaPestania(archivo);

		// 4.- Se valida si hay errores, si hay se termina el flujo
		if (!catalogoErrores.isEmpty()) {
			archivo.close();
			H3121.setErrores(catalogoErrores);
			return H3121;
		}

		// 5.- Se procesa la información para guardar en objeto que llegará a BD
		SolicitudIntegracionCIRIdaNn solicitud = (SolicitudIntegracionCIRIdaNn) cargaAutoEntity.getSolicitud();
		this.generaSolicitudIntegracion(solicitud);
		this.generaListaCodigosNN(solicitud);


		// 6.- Se valida si hay errores, si hay se termina el flujo
		if (!catalogoErrores.isEmpty()) {
			archivo.close();
			H3121.setErrores(catalogoErrores);
			return H3121;
		}

		// 7.- Se almacena el objeto en BD
		return this.guardaSolicitudEnBd(H3121, archivo, solicitud);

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
			validaIdoIddConvenio(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_F), fet);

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
			msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_FORMATO_FET,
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
				codigoPstAnterior= codigoBuscado;
			}
		}
	}

	private void validaIdoIddConvenio(Cell celda, String fet) throws Exception {
		if (validaciones.validaSINull(celda)) {
			agregarError("Falta el 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT' para el 'CONCESIONARIO DE RED (IDO/IDD)'.",
					"El valor de la celda F7 viene en blanco. Favor de ingresar el Concesionario de uso comercial.");
		} else if(!validaciones.validaFormatoNumericoConCeros(celda,3)){
			agregarError( "Concesionario de red (IDO) sin valor numérico",
					"La celda F7 de la primera hoja debe tener un valor numérico");
		}else {
			BigDecimal idoConcecionario = ValidaGeneralHelper.converTextNumericToBigdecimal(celda);
			CatalogoCodigosPst catalogoCodigosPstConcesionario = proveedoresService.findCodigoPstByCodigo(idoConcecionario);
			if (Objects.isNull(catalogoCodigosPstConcesionario)) {
				agregarError("El PST del campo F7 es invalido.", "Indicar un PST valido para el campo F7.");
			}else if (Objects.nonNull(fet)){
				BigDecimal idoConcecionarioValue = ValidaGeneralHelper.converTextNumericToBigdecimal(celda);
				CatalogoCodigosPst pstConcesionario = asigacionesService.getCodigoByFETAndCodigo(fet, idoConcecionarioValue);

				if (Objects.isNull(pstConcesionario)) {
					boolean existeConvenio = proveedoresService.validaConvenioPstAndConcesionario(idoConcecionarioValue, proveedor);
					if (!existeConvenio) {
						agregarError("Valor de las celdas E7 y F7 diferentes, favor revisar los convenios existentes.",
								"No existe convenio entre los valores de la celda E7 y F7, registrar el convenio o indicar los PSTs que tengan convenio.");
					}else {
						codigoPstCambio = catalogoCodigosPstConcesionario;
						idaPstCambio = catalogoCodigosPstConcesionario.getCodigo();
					}
				}else{
					codigoPstCambio = pstConcesionario;
					idaPstCambio = pstConcesionario.getCodigo();
				}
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
				if ((posicionCelda == COLUMNA_A || posicionCelda == COLUMNA_E || posicionCelda == COLUMNA_F)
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
				if (posicionCelda == COLUMNA_E && proveedor != null) {
					celda.setCellType(Cell.CELL_TYPE_STRING);
					String codigoActual = celda.getStringCellValue();
					List<CatalogoCodigosPst> listaIdos = codigosPstService.findCodigosPstByIdProvedor(proveedor.getId());
					boolean idoDentroLista = false;
					for (CatalogoCodigosPst codigo : listaIdos) {
						if (codigo.getCodigo().compareTo(new BigDecimal(codigoActual)) == 0) {
							idoDentroLista = true;
							codigoPstAnterior = codigo;
							break;
						}
					}
					if (!idoDentroLista) {
						msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_IDO_EFORMATO_INCORRECTO,
								UserErrorManager.TIPO_ERROR_BASE, celda.toString(), msjsError.posicionCelda(celda));
					}
				}

				// Se valida que el ido a cambiar del archivo se encuentre dentro de la lista de
				// IDOs del PST solicitante
				if (posicionCelda == COLUMNA_F && proveedor != null) {
					celda.setCellType(Cell.CELL_TYPE_STRING);
					idaPstCambio = new BigDecimal(celda.getStringCellValue());
					List<CatalogoCodigosPst> listaIdos = codigosPstService.findCodigosPstByIdProvedor(proveedor.getId());
					boolean validaCodigoLista = true;
					for (CatalogoCodigosPst codigo : listaIdos) {
						if (codigo.getCodigo().compareTo(idaPstCambio) == 0) {
							validaCodigoLista = false;
							codigoPstCambio= codigo;
							break;
						}
					}
					if (validaCodigoLista) {
						msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_IDO_EFORMATO_INCORRECTO,
								UserErrorManager.TIPO_ERROR_BASE, celda.toString(), msjsError.posicionCelda(celda));
					}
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
					msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_FORMATO_INVALIDO,
							UserErrorManager.TIPO_ERROR_FORMATO, celda.toString(), msjsError.posicionCelda(celda));
				}

			}
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_INESPERADO, UserErrorManager.TIPO_ERROR_JAVA,
					e.getMessage(), EMPTY_STRING);
			logger.error("Error al generar la solicitud " + e);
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
	private void validaSegundaPestania(Workbook archivo) {

		Sheet segundaHoja = archivo.getSheetAt(POSICION_HOJA_2);
		numeracionList = new ArrayList<String[]>();

		try {
			boolean hojaConDatos = false;
			int numeroHoja = 2;
			for (int i = 2; i <= segundaHoja.getLastRowNum(); i++) {

				Row fila = segundaHoja.getRow(i);
				if (Objects.isNull(fila)){
					break;
				}
				Cell celdaColumnaA = fila.getCell(COLUMNA_A);
				Cell celdaColumnaB = fila.getCell(COLUMNA_B);
				Cell celdaColumnaC = fila.getCell(COLUMNA_C);
				boolean errorEnLaFila = false;

				if (validaciones.validaCeldaConDatos(celdaColumnaB)
						|| validaciones.validaCeldaConDatos(celdaColumnaC)) {

					hojaConDatos = true;
					if (validaciones.validaSINull(celdaColumnaA)){
						agregarError("Identificador sin valor", "El campo viene vacío, favor de indicar el valor en el archivo");
						errorEnLaFila = true;
					}else if (!validaciones.validarSiCeldaEsTipoNumerico(celdaColumnaA)) {
						agregarError("Identificador sin valor numérico", "La campo debe tener un valor numérico");
						errorEnLaFila = true;
					} else if (celdaColumnaA.getNumericCellValue() != (i - 1)) {
						agregarError("Número consecutivo incorrecto", "La celda A" + (i + 1) + " de la hoja " + numeroHoja + " no es correcto");
						errorEnLaFila = true;
					}

					if (validaciones.validaSINull(celdaColumnaB)){
						ErroresFormato errorA = new ErroresFormato();
						errorA.setError("Columna B sin valor");
						errorA.setDescripcion("La celda B" + (i + 1) + " de la hoja " + numeroHoja + " sin valor");
						catalogoErrores.add(errorA);
						errorEnLaFila = true;
					}else if (!validaciones.validarSiCeldaEsTipoNumerico(celdaColumnaB)) {
						agregarError("La celda debe ser numerica", "La celda debe tener un valor numérico.");
						errorEnLaFila = true;
					}else{
						/** la celda B# debe de tener un valor de longitug 3*/
						if (validaciones.validarLongitud10Digitos(celdaColumnaB)) {
							agregarError("Número inicial sin longitud de 10 digitos",
									"La celda B"+(i+1)+" de la hoja 2 debe tener una longitud de 10");
							errorEnLaFila = true;
						}
					}

					if (validaciones.validaSINull(celdaColumnaC)){
						ErroresFormato errorA = new ErroresFormato();
						errorA.setError("Columna C sin valor");
						errorA.setDescripcion("La celda C" + (i + 1) + " de la hoja " + numeroHoja + " sin valor");
						catalogoErrores.add(errorA);
						errorEnLaFila = true;
					}else if (!validaciones.validarSiCeldaEsTipoNumerico(celdaColumnaC)) {
						agregarError("La celda debe ser numerica", "La celda debe tener un valor numérico.");
						errorEnLaFila = true;
					}else{
						/** la celda B# debe de tener un valor de longitug 3*/
						if (validaciones.validarLongitud10Digitos(celdaColumnaC)) {
							agregarError("Número final sin longitud de 10 digitos",
									"La celda C"+(i+1)+" de la hoja 2 debe tener una longitud de 10");
							errorEnLaFila = true;
						}
					}

					// Si ya hubo errores en el formato ya no continuamos con las validaciones de la
					// comparación de numeraciones
					if (errorEnLaFila) {
						continue;
					}

					// Descomponemos la numeracion inicial
					celdaColumnaB.setCellType(Cell.CELL_TYPE_STRING);
					celdaColumnaC.setCellType(Cell.CELL_TYPE_STRING);
					Map<String, String> numeracionDescompuestaInicio = this
							.descomponerNumeracion(celdaColumnaB.getStringCellValue());
					int codigoNirI = Integer.valueOf(numeracionDescompuestaInicio.get("NIR"));
					int idSerieI = Integer.valueOf(numeracionDescompuestaInicio.get("SNA"));
					int numeracionInicioI = Integer.valueOf(numeracionDescompuestaInicio.get("NUMERACION"));
					String numeracionInicioIString = numeracionDescompuestaInicio.get("NUMERACION");

					// Descomponemos la numeracion final
					Map<String, String> numeracionDescompuestaFinal = this
							.descomponerNumeracion(celdaColumnaC.getStringCellValue());
					int codigoNirF = Integer.valueOf(numeracionDescompuestaFinal.get("NIR"));
					int idSerieF = Integer.valueOf(numeracionDescompuestaFinal.get("SNA"));
					int numeracionInicioF = Integer.valueOf(numeracionDescompuestaFinal.get("NUMERACION"));

					// Validamos que los NIR sean iguales para ambas numeraciones
					if (codigoNirI != codigoNirF) {
						agregarError("La clave es diferente en los dos números", "La clave del número inicial es diferente a la clave del número final");
						errorEnLaFila = true;
					}

					// Validamos que las SERIES sean iguales para ambas numeraciones
					if (idSerieI != idSerieF) {
						agregarError("La SNA es diferente en los dos números","La SNA del número inicial es diferente a la SNA del número final");
						errorEnLaFila = true;
					}

					//validamos millar
					int rango= numeracionInicioF+1-numeracionInicioI;
					if(rango % 1000 != 0){
						agregarError("Rango sin bloques de millar",
								"La diferencia del rango final contra el rango inicial no es un múltiplo de mil en la fila " + (i+1) + " de la hoja " + 2 +
										", favor de validar la información");
						errorEnLaFila=true;
					}

					// Si ya hubo errores en las numeraciones ya no continuamos, no tiene caso
					// buscar en la BD
					if (errorEnLaFila) {
						continue;
					}

					// Buscamos el NIR
					Nir nir = seriesService.getNirByCodigo(codigoNirI);

					// Realizamos la busqueda para encontrar la serie que se quiere
					RangoSerie rangoSerie =
							numeracionNacionalService.getRangoSerieIda(nir.getId(), new BigDecimal(idSerieI),
									numeracionInicioIString, proveedor, codigoPstAnterior.getCodigo());

					// Validamos que al menos encuentre un registro si no terminamos el proceso
					if (rangoSerie == null) {
						agregarError("Rango no existente", "El rango no existe en la base de datos");
						continue;
					}

					// Buscamos que entre las series registradas se encuentre la que esta en el
					// formato para liberar
					boolean existe = false;
					boolean fraccionado = false;
					// Validamos si es una numeracion COMPLETA
					if (numeracionInicioI == rangoSerie.getNumInicioAsInt()
							&& numeracionInicioF == rangoSerie.getNumFinalAsInt()) {

						existe = true;

						// Validamos si es una numeracion FRACCIONADA
					} else if (numeracionInicioI >= rangoSerie.getNumInicioAsInt()
							&& numeracionInicioI < rangoSerie.getNumFinalAsInt()
							&& numeracionInicioF <= rangoSerie.getNumFinalAsInt()
							&& numeracionInicioF > rangoSerie.getNumInicioAsInt()) {

						existe = true;
						fraccionado = true;
					}

					// Validamos que si no existe regrese error
					if (!existe) {
						agregarError("Rango no existente", "El rango no existe en la base de datos");
						continue;
					}

					// Validamos que el rango no este en un estatus diferente de ASIGNADO
					if (!rangoSerie.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
						ErroresFormato error = new ErroresFormato();
						error.setError("Estatus númeración diferente de asignada");
						error.setDescripcion("La numeración de la fila " + (i + 1) + " de la segunda hoja "
								+ "se encuentra en un estatus " + rangoSerie.getEstadoRango().getDescripcion() + ", favor de validar la información");
						catalogoErrores.add(error);
						continue;
					}

					// Agregamos el registro que paso todas las validaciones
					String numeraciones[] = new String[3];
					numeraciones[0] = celdaColumnaB.getStringCellValue();
					numeraciones[1] = celdaColumnaC.getStringCellValue();
					numeraciones[2] = fraccionado ? SI_HAY_FRACCIONAMIENTO : NO_HAY_FRACCIONAMIENTO;
					numeracionList.add(numeraciones);
				}else{
					break;
				}
			}

			if (!hojaConDatos){
				agregarError("Identificador sin valor", "El campo viene vacío, favor de indicar el valor en el archivo");
				agregarError("Columna B sin valor", "La celda B  de la hoja " + numeroHoja + " sin valor");
				agregarError("Columna C sin valor","La celda C de la hoja " + numeroHoja + " sin valor");
			}

		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_INESPERADO, UserErrorManager.TIPO_ERROR_JAVA,
					e.getMessage(), EMPTY_STRING);
			logger.error("Error al generar la solicitud " + e);
		}
	}

	/**
	 * Método que permite asignar los valores del archivo al objeto solicitud
	 * 
	 * @param solicitud
	 */
	private void generaSolicitudIntegracion(SolicitudIntegracionCIRIdaNn solicitud) {

		try {

			EstadoSolicitud estadoSolicitud = null;
			TipoSolicitud objTipoSolicitud = null;
			Contacto representanteLegal = null;
			List<Contacto> representantes = null;

			// Folio de ventanilla
			solicitud.setIdTramiteControl(folio);

			// FET
			solicitud.setFET(proveedor.getFet());

			// Tipo de solicitud porque el dato está en la clase padre
			objTipoSolicitud = new TipoSolicitud();
			objTipoSolicitud.setCdg(TipoSolicitud.INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDA_NN);
			solicitud.setTipoSolicitud(objTipoSolicitud);
			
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
			ClasificacionArchivistica clasif = numeracionNacionalService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
			solicitud.setClasificacionArchivistica(clasif);

		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), EMPTY_STRING);
			logger.error("Error al generar la solicitud " + e);
		}
	}

	/**
	 * *Método que permite generar la lista de códigos nacionales a integrar
	 * 
	 * @param solicitud
	 * @return regresa la solicitud con la lista de códigos a integrar.
	 */
	private void generaListaCodigosNN(SolicitudIntegracionCIRIdaNn solicitud) {

		List<IntegracionCIRSolicitadosIDANg> numeracionesNSolicitadas = new ArrayList<IntegracionCIRSolicitadosIDANg>();

		try {

			for (int i = 0; i < numeracionList.size(); i++) {

				IntegracionCIRSolicitadosIDANg numeracion = new IntegracionCIRSolicitadosIDANg();

				// SOLICITUD
				numeracion.setSolicitudIntegracionNNacional(solicitud);

				// ESTATUS
				EstatusIntegracionNnCIR estatus = new EstatusIntegracionNnCIR();
				estatus.setCodigo(EstatusIntegracionNnCIR.PENDIENTE);
				numeracion.setEstatusIntegracion(estatus);

				// SOLICITANTE
				numeracion.setProveedorSolicitante(proveedor);

				// IDA que se va a actualizar
				numeracion.setCodigoIda(codigoPstCambio);

				// NUMERACION INICIAL
				String numeracion10DigitosInicial = numeracionList.get(i)[0];
				Map<String, String> numeracionDescompuestaInicio = this
						.descomponerNumeracion(numeracion10DigitosInicial);
				int codigoNir = Integer.valueOf(numeracionDescompuestaInicio.get("NIR"));
				int idSerie = Integer.valueOf(numeracionDescompuestaInicio.get("SNA"));
				String numeracionInicio = numeracionDescompuestaInicio.get("NUMERACION");
				numeracion.setNumInicio(numeracionInicio);

				// NUMERACION FINAL
				String numeracion10DigitosFinal = numeracionList.get(i)[1];
				Map<String, String> numeracionDescompuestaFinal = this.descomponerNumeracion(numeracion10DigitosFinal);
				String numeracionFin = numeracionDescompuestaFinal.get("NUMERACION");
				numeracion.setNumFinal(numeracionFin);

				// NIR
				Nir nir = seriesService.getNirByCodigo(codigoNir);
				numeracion.setIdNir(nir.getId());
				numeracion.setCdgNir(nir.getCodigo());

				// SERIE - columna (C)
				numeracion.setSna(new BigDecimal(idSerie));

				// Realizamos la busqueda para encontrar la serie
				RangoSerie rangoSerie = 
						numeracionNacionalService.getRangoSerieIda(nir.getId(), new BigDecimal(idSerie), numeracionInicio,
								proveedor, codigoPstAnterior.getCodigo());

				// TIPO RED
				numeracion.setTipoRed(rangoSerie.getTipoRed());

				// TIPO MODALIDAD
				numeracion.setTipoModalidad(rangoSerie.getTipoModalidad());

				// FRACCIONAMIENTO RANGO
				numeracion.setFraccionamientoRango(numeracionList.get(i)[2]);

				// CONSECUTIVO ASIGNACION
				numeracion.setConsecutivoAsignacion(rangoSerie.getConsecutivoAsignacion());
				
				// IDO PNN
				numeracion.setIdoPnn(rangoSerie.getIdoPnn());

				// IDA PNN
				if (rangoSerie.getIdaPnn() != null) {
					numeracion.setIdaPnn(idaPstCambio);
				}

				// CONSECIONARIO DE RED
				numeracion.setProveedorConcesionario(rangoSerie.getConcesionario());

				// ID_REGION
				Region regionNum = new Region();
				String idRegionString = String.valueOf(numeracionDescompuestaInicio.get("NIR").charAt(0));
				regionNum = otService.getRegionById(new BigDecimal(idRegionString));
				numeracion.setIdRegion(regionNum);

				// FECHA ASIGNACION
				numeracion.setFechaAsignacion(rangoSerie.getFechaAsignacion());

				// OFICIO ASIGNACION
				numeracion.setOficioAsignacion(rangoSerie.getOficioAsignacion());

				// Se agrega el objeto creado con la información
				numeracionesNSolicitadas.add(numeracion);
			}

			solicitud.setIntegracionesSolicitadasNNacionales(numeracionesNSolicitadas);

		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, UserErrorManager.ERROR_INESPERADO, UserErrorManager.TIPO_ERROR_JAVA,
					e.getMessage(), EMPTY_STRING);
			logger.error("Error al generar la solicitud " + e);
		}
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
	private FormatoDTO guardaSolicitudEnBd(FormatoDTO H3121, Workbook archivo, SolicitudIntegracionCIRIdaNn solicitud) {

		try {
			logger.debug("inicia la guardado de objetos");
			numeracionNacionalService.saveSolicitudCambioIda(solicitud);
			logger.debug("finaliza guardado");
			H3121.setErrores(catalogoErrores);
			archivo.close();
			logger.debug("Final del procesamiento del eFormato " + CODIGO_FORMATO);
			return H3121;
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), "Error en la insercción de datos");
			logger.error("3,4", e);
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

		if (primerosDosDigitos.equals("55") || primerosDosDigitos.equals("56")
		|| primerosDosDigitos.equals("33") || primerosDosDigitos.equals("81")) {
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
