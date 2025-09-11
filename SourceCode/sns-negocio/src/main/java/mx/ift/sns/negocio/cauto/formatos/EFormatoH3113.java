package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

import javax.ejb.EJB;
import javax.inject.Named;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.negocio.cauto.*;
import mx.ift.sns.negocio.utils.FuncionesGenerales;
import mx.ift.sns.negocio.utils.ValidaGeneralHelper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.NumeracionSolicitadaNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.SerieNng;
import mx.ift.sns.modelo.nng.SolicitudAsignacionNng;
import mx.ift.sns.modelo.nng.TipoAsignacion;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.INngRangoSerieService;
import mx.ift.sns.negocio.nng.IClaveServicioService;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.negocio.nng.ISolicitudesNngService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;


/**
 * Clase de implementación que contiene la lógica para el procesamiento del
 * formato H3113 que pertenece a la asignación de numeraciones
 * 
 * @author Mayra Victoria
 * @version 2.0
 * @since 10 de Julio de 2023
 */
@Named
public class EFormatoH3113 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 6014175857427122078L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3113.class);

	@EJB(name = "ProveedoresService")
	private IProveedoresService proveedoresService;

	@EJB(mappedName = "OrganizacionTerritorialService")
	private IOrganizacionTerritorialService otService;

	@EJB(name = "SolicitudesNngService")
	private ISolicitudesNngService solSolicitudesNng;

	@EJB(name = "SeriesNngService")
	private ISeriesNngService seriesNngService;

	@EJB(name = "ClaveServicioService")
	private IClaveServicioService claveServicioService;

	@EJB(name = "NngRangoSerieService")
	private INngRangoSerieService nngRangoSerieService;
	
	/** Servicio de códigos de PST. */
	@EJB
	private IAsignacionCodIdnService codigosPstService;

	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;

	@EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solicitudesService;

	/** Se definen las constantes dentro de la clase */

	// Código del formato de asignación de numeraciones
	private static final String CODIGO_FORMATO = "H3113";
	// Constantes de posición de fila
	private static final int FILA_DATOS = 6;

	// Variables para manejo de errores
	List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
	UserErrorManager msjsError = new UserErrorManager();

	// Variable para validaciones de IDO e IDA
	ValidacionesIdoIda manejaIdoIda = new ValidacionesIdoIda();

	// Constantes de posiciones de columnas
	private static final int CELDA_A = 0;
	private static final int CELDA_B = 1;
	private static final int CELDA_C = 2;
	private static final int CELDA_D = 3;
	private static final int CELDA_E = 4;
	private static final int CELDA_F = 5;
	private static final int CELDA_G = 6;
	private static final int CELDA_H = 7;

	Sheet primerHoja = null;
	Sheet segundaHoja = null;
	int cantNumeraciones = 0;
	ValidacionesAutomaticas validaciones = null;
	Proveedor concesionario = null;
	Proveedor proveedor = null;
	CatalogoCodigosPst codigoPST;
	String fet;
	/**
	 * Método para procesar el formato
	 * 
	 * @param file:        el archivo como tal
	 * @param cargaAutoEntity: identificador del registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormato(FileInputStream file, CargaAutoEntity cargaAutoEntity) throws Exception {

		LOGGER.debug("Inicio del procesamiento del eFormato " + CODIGO_FORMATO);
		/**
		 * variable de la Clase en donde se encuentran las validaciones para el formato
		 */
		validaciones = new ValidacionesAutomaticas();
		FormatoDTO H3113 = new FormatoDTO();
		try {
			H3113.setFormato(CODIGO_FORMATO);
			Workbook archivo = new XSSFWorkbook(file);

			// 1.- Se valida la infomación que se encuentra en el archivo

			primerHoja = archivo.getSheetAt(0);
			this.validaPrimeraPestania(cargaAutoEntity.getSolicitud());

			segundaHoja = archivo.getSheetAt(1);
			this.validaSegundaPestania();

			if (catalogoErrores.isEmpty()) {
				// 2.- Se procesa la información para guardar en objeto
				SolicitudAsignacionNng solicitud = (SolicitudAsignacionNng) cargaAutoEntity.getSolicitud();
				this.generaSolicitudAsignacion(solicitud);
				this.generaListaNumeracionesSolicitadas(solicitud);

				// 3.- Se almacenan los objetos en la BD
				return this.guardaSolicitudEnBd(H3113, archivo, solicitud);
			} else {
				H3113.setErrores(catalogoErrores);
				archivo.close();
				return H3113;
			}
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 1, 4, e.getMessage(), "");
			LOGGER.error("Error al generar la solicitud ", e);
			H3113.setErrores(catalogoErrores);
			return H3113;
		}
	}

	/***
	 * Método que permite realizar las validaciones de las filas y celdas de la
	 * primer pestania del archivo en caso de haber error, agrega elementos a la
	 * lista de errores En el formato H3113, en la pestaña 1 la única fila que tiene
	 * datos de ventanilla es la fila 7, la fila 6 contiene todos los encabezados de
	 * cada celda aunque no tengan valores, por lo que se obtienen los valores de
	 * las celdas de la la fila 7 para validarlos
	 */
	private void validaPrimeraPestania(Solicitud solicitud) {

		catalogoErrores.clear();
		/** El nombre de la primera hoja debe de ser eFormato */
		try {
			LOGGER.info("Comienza a validar hoja 1");

			// Se valida el nombre de la pestaña de la hoja 1
			ValidaGeneralHelper.validaNombreHojaUno(primerHoja, catalogoErrores);

			//Celda A
			ValidaGeneralHelper.validaCeldaFolioVE(primerHoja.getRow(FILA_DATOS).getCell(CELDA_A), catalogoErrores, solicitud.getId(), solicitudesService);
			
			//Celda B
			ValidaGeneralHelper.validaCeldaFecha(primerHoja.getRow(FILA_DATOS).getCell(CELDA_B), catalogoErrores);
			
			//Celda C
			proveedor = ValidaGeneralHelper.validaCeldaFET(primerHoja.getRow(FILA_DATOS).getCell(CELDA_C), catalogoErrores, proveedoresService);
			if (Objects.nonNull(proveedor)){
				fet = proveedor.getFet();
			}

			//celda D
			ValidaGeneralHelper.validaCeldaNombreProveedor(primerHoja.getRow(FILA_DATOS).getCell(CELDA_D), proveedor, catalogoErrores, proveedoresService);


			setStringTypeCell(primerHoja.getRow(FILA_DATOS).getCell(CELDA_E));
			setStringTypeCell(primerHoja.getRow(FILA_DATOS).getCell(CELDA_F));
			setStringTypeCell(primerHoja.getRow(FILA_DATOS).getCell(CELDA_G));
			setStringTypeCell(primerHoja.getRow(FILA_DATOS).getCell(CELDA_H));
			// Validaciones de las celdas E, F, G, H
			validaCeldasConcesionarios();
			
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), "");
			LOGGER.error("3,4", e);
		}

	}

	private void setStringTypeCell(Cell celda){
		if (Objects.nonNull(celda)){
			celda.setCellType(Cell.CELL_TYPE_STRING);
		}
	}

	private void validaCeldasConcesionarios() throws Exception {
		Cell celdaE7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_E);
		Cell celdaF7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_F);
		Cell celdaG7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_G);
		Cell celdaH7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_H);

		boolean idoIddConcecionarioRedValido = true;
		boolean idoValido = false;
		boolean idaValido = false;
		int NUMERO_CEROS_IDD = 3;
		CatalogoCodigosPst catalogoCodigosPstConcesionario = null;
		CatalogoCodigosPst catalogoCodigosPst = null;

		if (validaciones.validaSINull(celdaE7) && validaciones.validaSINull(celdaG7)) {
			agregarError("No se ingresó 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT', ni 'IDA' de 'TIPO DE PST COMERCIALIZADORA O CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL'.",
					"Verifique que de las celdas E7 y G7 solo una tenga valor.");
		}

		if (validaciones.validaSINull(celdaG7) && !validaciones.validaSINull(celdaH7)) {
			agregarError("Se ingreso '(IDO/IDD)-CONCESIONARIO DE RED' y no se tiene valor para 'IDA'.",
					"Favor de ingresar ambos valores de las celdas G7 y H7 o ninguno según corresponda al tipo de concesionario.");
		}

		if (!validaciones.validaSINull(celdaE7)) {
			idoValido = validarCeldaNumerica(celdaE7, NUMERO_CEROS_IDD, "IDO sin valor numérico", "La celda E7 de la primera hoja debe tener un valor numérico");
			if (validaciones.validaSINull(celdaF7)) {
				agregarError("Falta el 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT' para el 'CONCESIONARIO DE RED (IDO/IDD)'.",
						"El valor de la celda F7 viene en blanco. Favor de ingresar el Concesionario de uso comercial.");
				idoIddConcecionarioRedValido = false;
			} else {
				idoIddConcecionarioRedValido = validarCeldaNumerica(celdaF7, NUMERO_CEROS_IDD, "Concesionario de red (IDO) sin valor numérico",
						"La celda F7 de la primera hoja debe tener un valor numérico");
			}

			if (idoIddConcecionarioRedValido) {
				BigDecimal idoConcecionario = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());
				catalogoCodigosPstConcesionario = proveedoresService.findCodigoPstByCodigo(idoConcecionario);
				if (Objects.isNull(catalogoCodigosPstConcesionario)) {
					agregarError("El PST del campo F7 es invalido.", "Indicar un PST valido para el campo F7.");
					idoIddConcecionarioRedValido = false;
				}
			}

			if (!validaciones.validaSINull(celdaG7) || !validaciones.validaSINull(celdaH7)) {
				agregarError("Se ingreso 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT', por lo que no se debe ingresar 'IDA' de 'TIPO DE PST COMERCIALIZADORA O CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL'",
						"Verifique que de las celdas E7 y G7 solo una tenga valor.");
			}
		} else if (!validaciones.validaSINull(celdaG7)) {
			idaValido = validarCeldaNumerica(celdaG7, NUMERO_CEROS_IDD, "IDA sin valor numérico", "La celda G7 de la primera hoja debe tener un valor numérico");

			if (validaciones.validaSINull(celdaH7)) {
				agregarError("Se ingreso valor para 'IDA' y no se tiene valor para '(IDO/IDD)-CONCESIONARIO DE RED'",
						"Favor de ingresar ambos valores de las celdas G7 y H7 o ninguno según corresponda al tipo de concesionario.");
				idoIddConcecionarioRedValido = false;
			} else {
				idoIddConcecionarioRedValido = validarCeldaNumerica(celdaH7, NUMERO_CEROS_IDD,
						"'(IDO/IDD)-CONCESIONARIO DE RED' sin valor numérico",
						"La celda H7 de la primera hoja debe tener un valor numérico");
			}

			if (idoIddConcecionarioRedValido) {
				BigDecimal idoConcecionario = FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
				catalogoCodigosPstConcesionario = proveedoresService.findCodigoPstByCodigo(idoConcecionario);
				if (Objects.isNull(catalogoCodigosPstConcesionario)) {
					agregarError("El PST del campo G7 es invalido.", "Indicar un PST valido para el campo G7.");
					idoIddConcecionarioRedValido = false;
				}
			}

			if (!validaciones.validaSINull(celdaE7) || !validaciones.validaSINull(celdaF7)) {
				agregarError("Si la celda G7 contine dato las celdas E7 y F7 debe estar vacía", "Las celdas E7 y F7 de la primera hoja no deben tener valores debido a que las celdas G7 y H7 ya los tienen");
			}
		}

		if (Objects.nonNull(proveedor) && (idoValido || idaValido)) {
			BigDecimal codigo = (idoValido ? FuncionesGenerales.convertStringToDouble(celdaE7.getStringCellValue()) : FuncionesGenerales.convertStringToDouble(celdaG7.getStringCellValue()));
			Integer tipoCodigo = (idoValido ? CatalogoTipoCodigo.IDO_ID : CatalogoTipoCodigo.IDA_ID);
			catalogoCodigosPst = proveedoresService.findCatalogoCodPstByFetAndCodigo(fet, codigo.intValue(), tipoCodigo);

			if (idoValido && Objects.isNull(catalogoCodigosPst)) {
				agregarError("El 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT' no está relacionado con el FET o FER de la solicitud.",
						"El campo IDO de la celda E7 no corresponde al FET solicitante.");
				idoValido = false;
			}else if (idaValido && Objects.isNull(catalogoCodigosPst) ) {
				agregarError("El “IDA” de “COMERCIALIZADORA O CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL” no está relacionado con el FET o FER de la solicitud.",
						"El campo IDA de la celda G7 no corresponde al FET solicitante.");
				idaValido = false;
			}else{
				proveedor = catalogoCodigosPst.getPst();
				codigoPST = catalogoCodigosPst;
			}
			// Validar convenios
			validaConvenios(idoValido,idaValido,fet, idoIddConcecionarioRedValido, celdaE7, celdaF7, celdaG7, celdaH7, catalogoCodigosPst);
		}

	}

	private void validaConvenios(boolean idoValido, boolean idaValido,String fet,  boolean idoIddConcecionarioRedValido, Cell celdaE7, Cell celdaF7, Cell celdaG7, Cell celdaH7, CatalogoCodigosPst catalogoCodigosPst) {
		if (idoValido && idoIddConcecionarioRedValido) {
			BigDecimal idoConcecionarioValue = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());
			CatalogoCodigosPst pstConcesionario = asigacionesService.getCodigoByFETAndCodigo(fet, idoConcecionarioValue);

			if (Objects.isNull(catalogoCodigosPst.getUso()) || Objects.isNull(catalogoCodigosPst.getTipo())
					|| Objects.isNull(pstConcesionario)) {
				boolean existeConvenio = proveedoresService.validaConvenioPstAndConcesionario(idoConcecionarioValue, proveedor);
				if (!existeConvenio) {
					agregarError("Valor de las celdas E7 y F7 diferentes, favor revisar los convenios existentes.",
							"No existe convenio entre los valores de la celda E7 y F7, registrar el convenio o indicar los PSTs que tengan convenio.");
				}
			}
		} else if (idaValido && idoIddConcecionarioRedValido) {
			BigDecimal idaValue = FuncionesGenerales.convertStringToDouble(celdaG7.getStringCellValue());
			BigDecimal idaConcecionarioValue = FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
			if (Objects.equals(idaValue, idaConcecionarioValue)) {
				agregarError("El 'IDA' de 'CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL' es el mismo que el '(IDO/IDD)-CONCESIONARIO DE RED'.",
						"El valor de las celdas G7 y H7 debe ser diferente.");
			} else {
				if (Objects.isNull(catalogoCodigosPst.getUso()) || Objects.isNull(catalogoCodigosPst.getTipo())) {

					CatalogoCodigosPst pstConcesionario = asigacionesService.getCodigoByFETAndCodigo(fet, idaConcecionarioValue);
					if (Objects.isNull(pstConcesionario)){
						boolean existeCOnvenio = proveedoresService.validaConvenioPstAndConcesionario(idaConcecionarioValue, proveedor);
						if (!existeCOnvenio) {
							agregarError("El 'IDA' de 'TIPO DE PST COMERCIALIZADORA O CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL' no tiene convenio con el '(IDO/IDD)-CONCESIONARIO DE RED'.",
									"No existe convenio entre los valores de las celdas G7 y H7. Favor de validar existencia del convenio.");
						}
					}
				}
			}
		}
	}

	/**
	 * Método que permite validar la segunda hoja del formato específico H3113
	 * 
	 * En el formato H3113, en la pestaña 2 solo se tienen 4 columnas y N filas, la
	 * columna A es un consecutivo que viene llenado aunque no haya información en
	 * las otras tres columnas por lo que se obtienen los valores de 3 columnas (B,C
	 * y D) para validarlos
	 * 
	 */
	private void validaSegundaPestania() {
		// ************************************************* SEGUNDA HOJA*************************************************/

		try {

			LOGGER.debug("inicia la validación de hoja2");
			int i = 2;
			cantNumeraciones= 0;
			// comienza el recorrido de cada fila validando cada celda
			while ( i <= segundaHoja.getLastRowNum()) {

				Row fila = segundaHoja.getRow(i);
				// la fila no está vacía
				// valida que ninguna celdas de la fila esté vacía
				boolean celdaAIsEmpty = validaciones.validaSINull(fila.getCell(CELDA_A));
				boolean celdaBIsEmpty = validaciones.validaSINull(fila.getCell(CELDA_B));
				boolean celdaCIsEmpty = validaciones.validaSINull(fila.getCell(CELDA_C));
				boolean celdaDIsEmpty = validaciones.validaSINull(fila.getCell(CELDA_D));

				// valida que la fila completa tenga datos
				if (celdaBIsEmpty && celdaCIsEmpty && celdaDIsEmpty) {
					// si la fila está vacía
					break;
				} else {
					validarCelda(fila.getCell(CELDA_A), "Identificador sin valor", "El campo viene vacío, favor de indicar el valor en el archivo");
					validarCelda(fila.getCell(CELDA_B),"Clave del servicio no geografico sin valor", "El campo viene vacío, favor de indicar el valor en el archivo");
					validarCelda(fila.getCell(CELDA_C),"Número(s) no geográficos específico(s) solicitado(s) sin valor", "El campo viene vacío, favor de indicar el valor en el archivo");
					validarCelda(fila.getCell(CELDA_D),"El campo 'NOMBRE, DENOMINACIÓN O RAZÓN SOCIAL DEL CONTRATANTE' no contiene información", "El campo viene vacío, indicar el nombre del contratante ");

					// comienza recorrido de cada columna
					validarCeldaNumericoSegundaHoja(fila.getCell(CELDA_A), "Identificador sin valor numérico", "La campo debe tener un valor numérico", true, i);

					// comienza recorrido de cada columna
					validarCeldaNumericoSegundaHoja(fila.getCell(CELDA_B), "Clave del servicio no geografico sin valor numérico", "El campo debe tener un valor numérico", false, i);

					if (!celdaCIsEmpty)
						validarNumeroNoGeografico(fila.getCell(CELDA_C));

					if (!celdaDIsEmpty)
						validarNombreContratante(fila.getCell(CELDA_D));

					cantNumeraciones = cantNumeraciones + 1;
				}
				i++;
			}
			if (cantNumeraciones == 0){
				agregarMensagesCeroRegistros();
			}

			LOGGER.debug("el número de filas es:" + cantNumeraciones);

		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), "");
			LOGGER.error("3,4", e);
		}

	}

	private void agregarMensagesCeroRegistros(){
		agregarError( "Identificador sin valor", "El campo viene vacío, favor de indicar el valor en el archivo");
		agregarError("Clave del servicio no geografico sin valor", "El campo viene vacío, favor de indicar el valor en el archivo");
		agregarError("Número(s) no geográficos específico(s) solicitado(s) sin valor", "El campo viene vacío, favor de indicar el valor en el archivo");
		agregarError("El campo 'NOMBRE, DENOMINACIÓN O RAZÓN SOCIAL DEL CONTRATANTE' no contiene información", "El campo viene vacío, indicar el nombre del contratante ");
	}

	private void validarNumeroNoGeografico(Cell celda) {
		if (!validaciones.validaCelNumOTextConNumero(celda)) {
			agregarError("Número(s) no geográficos específico(s) solicitado(s) sin valor numérico", "El campo debe tener un valor numérico");
		}
		if (!numeracionEstaDisponible(celda)) {
			msjsError.agregaError(catalogoErrores, 57, 3, celda.toString(), msjsError.posicionCelda(celda));
			LOGGER.warn("Número(s) no geográficos específico(s) solicitado(s) ya se encuentra asignado(s)");
		}
	}

	private void validarNombreContratante(Cell celda) {
		if (celda.getStringCellValue().length() > 124) {
			msjsError.agregaError(catalogoErrores, 102, 2, celda.toString(), msjsError.posicionCelda(celda));
		}
		if (!validaciones.validaCeldaNombreProveedor(celda) || validaciones.tieneMinusculas(celda.getStringCellValue())) {
			agregarError("El nombre del contratante debe estar en mayúsculas.", "El nombre debe estar todo en mayúsculas.");
		}
	}

	private void validarCeldaNumericoSegundaHoja(Cell celda, String errorTitle, String errorMessage, boolean aplicaConsecutivo, int index) {
		if (!validaciones.validaSINull(celda)){
			if (!validaciones.validaCelNumOTextConNumero(celda)) {
				agregarError(errorTitle, errorMessage);
			} else if (aplicaConsecutivo && celda.getNumericCellValue() != (index - 1)) {
				agregarError("Número consecutivo incorrecto","La celda A  de la hoja 2 no es correcto");
			}
		}
	}

	private boolean validarCelda(Cell celda, String errorTitle, String errorMessage) {
		boolean isEmpty = validaciones.validaSINull(celda);
		if (isEmpty) {
			agregarError(errorTitle, errorMessage);
		}
		return isEmpty;
	}

	/**
	 * Método que permite generar la lista de numeraciones solicitadas
	 *
	 * Los siguientes datos no se llenaraán en la numeración, ya sque en el momento
	 * de la solicitud no se cuenta con ellos: abc.- ya no se usará en la nueva
	 * versión cantidadAsignada .- vacío porque aun no ha ocurrido el proceso de
	 * asignación arrendatario .-vacío rangos.- vacío porque se llena en la
	 * asignación numeracionesAsignadas.- vacío
	 */
	private void generaListaNumeracionesSolicitadas(SolicitudAsignacionNng solicitud) {
		try {
			/** Se obtienen las numeraciones */

			List<NumeracionSolicitadaNng> numeracionSolicitadaNng = new ArrayList<NumeracionSolicitadaNng>();
			// comienza recorrido de filas
			int limite =cantNumeraciones+2;
			
			for (int i = 2; i < limite; i++) {

				// inicializa valores de cada fila
				Row fila = segundaHoja.getRow(i);
				if (fila.getCell(CELDA_B) != null) {
					NumeracionSolicitadaNng nSol = new NumeracionSolicitadaNng();

					nSol.setSolicitudAsignacion(solicitud);

					// bdc .- es el IDO
					//TODO quitar el parche temporal del else cuando el catálogo contenga los BCD
					nSol.setBcd(this.concesionario.getIdo());

					nSol.setCantidadSolicitada(new BigDecimal(cantNumeraciones));

					// Cliente.- dato que está en cada fila de la hoja 2 del formato
					nSol.setCliente(fila.getCell(CELDA_D).getStringCellValue());

					// numSolicitado .-la columna de numeración (C en el formato)
					String valNumSol = null;
					if (fila.getCell(CELDA_C).getCellType() == Cell.CELL_TYPE_STRING) {
						valNumSol = fila.getCell(CELDA_C).getStringCellValue();

					}
					if (fila.getCell(CELDA_C).getCellType() == Cell.CELL_TYPE_NUMERIC) {
						fila.getCell(CELDA_C).setCellType(Cell.CELL_TYPE_STRING);
						valNumSol = fila.getCell(CELDA_C).getStringCellValue();
					}
					String numSolicitado = valNumSol;

					Map<String, String> numeracionDescompuestaInicio = this.descomponerNumeracion(numSolicitado);
					BigDecimal clvServ = new BigDecimal(numeracionDescompuestaInicio.get("NIR"));
					BigDecimal snaServ = new BigDecimal(numeracionDescompuestaInicio.get("SNA"));
					String numServ = numeracionDescompuestaInicio.get("NUMERACION");
					
					// numInicial .-los últimos 4 digitos de la columna de numeración (C en el
					// formato)
					nSol.setNumeroInicial(numServ);

					// numFinal .-los últimos 4 digitos de la columna de numeración (C en el
					// formato)
					nSol.setNumeroFinal(numServ);
					
					nSol.setIdCodigo(codigoPST);
					
					BigDecimal claveServicio = clvServ;
					// clave servicio.- viene del formato, hoja 2 y se valida que exista en el catálogo
					ClaveServicio clvSrv = claveServicioService.findClaveServicioCodigo(claveServicio);
					if (clvSrv == null) {
						msjsError.agregaError(catalogoErrores, 53, 3, claveServicio.toString(), "en la base de datos");
					} else {
						nSol.setClaveServicio(clvSrv);
					}


					// sna .- los 3 digitos de enmedio de la columna de numeración (C en el
					// formato), validar con BD (cat_serie_nng)
					BigDecimal sna = snaServ;

					// se valida que el sna se encuentre en el catálogo de series
					SerieNng snaBase = seriesNngService.getSerie(claveServicio, sna);

					if (snaBase == null) {
						msjsError.agregaError(catalogoErrores, 52, 3, " clave " + claveServicio + " y sna " + sna,
								"en la base de datos");
					} else {
						nSol.setSna(sna);
					}

					// concesionario.- se toma del formato
					nSol.setConcesionario(concesionario);

				
					// proveedorSolicitante.- viene en el formato el nombre
					nSol.setProveedorSolicitante(proveedor);
				
					// se agrega la numeración a la lista
					numeracionSolicitadaNng.add(nSol);
				}
			}
			solicitud.setNumeracionesSolicitadas(numeracionSolicitadaNng);
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 1, 4, e.getMessage(), "");
			LOGGER.error("Error al generaListaNumeracionesSolicitadas ", e);
		}
	}

	/**
	 * Método que permite asignar los valores al objeto solicitud
	 * 
	 * @param solicitud
	 */
	private void generaSolicitudAsignacion(SolicitudAsignacionNng solicitud) {

		EstadoSolicitud estadoSolicitud = null;
		TipoSolicitud objTipoSolicitud = null;
		TipoAsignacion tipoAsignacion = null;
		Contacto representanteLegal = null;
		List<Contacto> representantes = null;

		String concesionarioRed="";

		try {
			// Se calculan los datos para la solicitud y para algunos casos se buscan en la
			// BD

			// estado de la solicitud porque el dato está en la clase padre
			estadoSolicitud = new EstadoSolicitud();
			estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);

			// Tipo de solicitud porque el dato está en la clase padre
			objTipoSolicitud = new TipoSolicitud();
			objTipoSolicitud.setCdg(TipoSolicitud.ASIGNACION_NNG);

			// Tipo de asignación porque el dato está en la clase padre
			tipoAsignacion = new TipoAsignacion();
			tipoAsignacion.setCdg(TipoAsignacion.ESPECIFICA);

			// Llena IDO e IDA que se encuentran en el formato
			if (proveedor.getTipoProveedor().getCdg().equalsIgnoreCase(TipoProveedor.COMERCIALIZADORA)) {
				concesionarioRed =  primerHoja.getRow(FILA_DATOS).getCell(CELDA_H).getStringCellValue();
			}else {
				concesionarioRed =  primerHoja.getRow(FILA_DATOS).getCell(CELDA_F).getStringCellValue();  
			}


			// Obtiene los datos del consesionario de red indicado en el formato
			List<Proveedor> concesionarios = proveedoresService.getProveedorByIDO(new BigDecimal(concesionarioRed));
			if (Objects.isNull(concesionarios) || concesionarios.isEmpty()) {
				msjsError.agregaError(catalogoErrores, 55, 3,
						"no se encontró el consesionario "
								+ primerHoja.getRow(FILA_DATOS).getCell(CELDA_H).getStringCellValue(),
						" en la base de datos");
			}else{
				concesionario = concesionarios.get(0);
			}

			// Obtiene los datos del representante legal
			if (proveedor != null)
				representantes = proveedoresService.getRepresentantesLegales("RL", proveedor.getId());
			if (representantes != null)
				representanteLegal = proveedoresService.getRepresentantesLegales("RL", proveedor.getId()).get(0);
			if (representanteLegal == null) {
				msjsError.agregaError(catalogoErrores, 56, 3,
						"no se encontró el representante legal del proveedor en la base de datos", "");
			}
			// Genera Clasificación archivistica
			ClasificacionArchivistica clasif = new ClasificacionArchivistica();
			clasif.setId(new BigDecimal(13));

			LOGGER.debug("inicia llenado de la solicitud");

			/** Se pasan datos al objeto solicitud */
			BigDecimal valFolio = null;
			if (primerHoja.getRow(FILA_DATOS).getCell(CELDA_A).getCellType() == Cell.CELL_TYPE_STRING) {
				valFolio = new BigDecimal(primerHoja.getRow(FILA_DATOS).getCell(CELDA_A).getStringCellValue());

			} else if (primerHoja.getRow(FILA_DATOS).getCell(CELDA_A).getCellType() == Cell.CELL_TYPE_NUMERIC) {
				valFolio = new BigDecimal(primerHoja.getRow(FILA_DATOS).getCell(CELDA_A).getNumericCellValue());
			}
			solicitud.setIdTramiteControl(valFolio);
			solicitud.setEstadoSolicitud(estadoSolicitud);
			Date valorFecha = null;
			if (primerHoja.getRow(FILA_DATOS).getCell(CELDA_B).getCellType() == Cell.CELL_TYPE_STRING) {
				SimpleDateFormat formatter = new SimpleDateFormat("ddMMyyyyHHmmss");
				String datos = primerHoja.getRow(FILA_DATOS).getCell(CELDA_B).getStringCellValue();
				valorFecha = formatter.parse(datos);
			} else {
				DataFormatter dataFormatter = new DataFormatter();
				dataFormatter.formatCellValue(primerHoja.getRow(FILA_DATOS).getCell(CELDA_B));
				valorFecha = primerHoja.getRow(FILA_DATOS).getCell(CELDA_B).getDateCellValue();
			}
			solicitud.setFechaSolicitud(valorFecha);
			solicitud.setProveedorSolicitante(proveedor);
			solicitud.setFET(primerHoja.getRow(FILA_DATOS).getCell(CELDA_C).toString());
			solicitud.setClasificacionArchivistica(clasif);
			// tipoAsignacion.-Viene de catálogo, puede ser Series o Específica
			solicitud.setTipoSolicitud(objTipoSolicitud);
			solicitud.setTipoAsignacion(tipoAsignacion);
			solicitud.setRepresentanteLegal(representanteLegal);
			
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 1, 4, e.getMessage(), "");
			LOGGER.error("Error al generaListaNumeracionesSolicitadas ", e);
		}

	}

	/**
	 * Método que permite que los datos ya validados y asignados a los objetos sean
	 * insertados o actualizados en la BD
	 * 
	 * @param objeto que contiene los datos del excel transformados en un DTO
	 * @param datos  del archivo de excel
	 * @param datos  de la solicitud que se va a guardar
	 * 
	 * @return objeto DTO ya validados e insertados en la BD
	 * 
	 */
	private FormatoDTO guardaSolicitudEnBd(FormatoDTO H3113, Workbook archivo, SolicitudAsignacionNng solicitud) {
		// ******************************INSERCCIÓN DE
		// DATOS************************************
		try {
			LOGGER.debug("inicia la guardado de objetos");
			solSolicitudesNng.saveSolicitudAsignacion(solicitud);
			LOGGER.debug("finaliza guardado");
			H3113.setErrores(catalogoErrores);
			archivo.close();
			LOGGER.debug("Final del procesamiento del eFormato " + CODIGO_FORMATO);
		} catch (SQLException sqle) {
			//msjsError.agregaError(catalogoErrores, 54, 3, sqle.getMessage(), "Error en la insercción de datos");
			LOGGER.error("54,3", sqle);
			H3113.setErrores(catalogoErrores);
			return H3113;
		} catch (Exception e) {
			//msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), "Error en la insercción de datos");
			LOGGER.error("3,4", e);
			H3113.setErrores(catalogoErrores);
			return H3113;
		}
		return H3113;
	}

	/**
	 * Método que permite conocer si una numeración está disponible o ya fue
	 * asignada
	 * 
	 * @param celda
	 * @return true para saber si está disponible, false para cuando ya fue asignada
	 */
	private boolean numeracionEstaDisponible(Cell celda) {
		try {
			String valNumeracion = null;
			if (celda.getCellType() == Cell.CELL_TYPE_STRING) {
				valNumeracion = celda.getStringCellValue();

			}
			if (celda.getCellType() == Cell.CELL_TYPE_NUMERIC) {
				celda.setCellType(Cell.CELL_TYPE_STRING);
				valNumeracion = celda.getStringCellValue();
			}

			RangoSerieNng rango = null;
			boolean disponible = false;
			Map<String, String> numeracionDescompuestaInicio = this.descomponerNumeracion(valNumeracion);
			BigDecimal claveServicio = new BigDecimal(numeracionDescompuestaInicio.get("NIR"));
			BigDecimal sna = new BigDecimal(numeracionDescompuestaInicio.get("SNA"));
			String numeracion = numeracionDescompuestaInicio.get("NUMERACION");

			rango = nngRangoSerieService.findNumeracionAsignada(claveServicio, sna, numeracion);
			//Se valida que la numeración no esté asignada
			RangoSerieNng rangoAsignado = seriesNngService.getRangoSeriePertenece(claveServicio, sna, numeracion);
			RangoSerieNng rangoEnFracc =seriesNngService.getRangoSerieAsignadoByFraccion(claveServicio, sna, numeracion, numeracion);
			
			
		
			if (rango == null && rangoAsignado == null && rangoEnFracc == null)
				disponible = true;
			else
				disponible = false;

			return disponible;
		} catch (Exception e) {
			return false;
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

	private void agregarError(String error, String descripcion) {
		ErroresFormato errorFormato = new ErroresFormato();
		errorFormato.setError(error);
		errorFormato.setDescripcion(descripcion);
		catalogoErrores.add(errorFormato);
	}

	private boolean validarCeldaNumerica(Cell celda, int numeroCeros, String error, String descripcion) {
		if (!validaciones.validaFormatoNumericoConCeros(celda, numeroCeros)) {
			agregarError(error, descripcion);
			return false;
		}
		return true;
	}

}