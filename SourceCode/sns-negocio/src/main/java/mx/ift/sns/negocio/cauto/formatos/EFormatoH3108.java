package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

import javax.ejb.EJB;
import javax.inject.Named;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.pst.*;
import mx.ift.sns.negocio.utils.FuncionesGenerales;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.CesionSolicitadaNg;
import mx.ift.sns.modelo.ng.RangoSerie;
import mx.ift.sns.modelo.ng.SolicitudCesionNg;
import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.series.Nir;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.ISeriesService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3108 que pertenece a la cesión de numeraciones
 *
 * @author Silvia Miranda Bravo
 *
 */
@Named
public class EFormatoH3108 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = -8826464617313309541L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3108.class);

	/** Código del formato de cesión de numeraciones */
	private static final String CODIGO_FORMATO = "H3108";

	/** Valor que indica que no existe fraccionamiento para la serie que se esta cediendo */
	private static final String NO_HAY_FRACCIONAMIENTO = "N";

	/** Valor que indica que existe fraccionamiento para la serie que se esta cediendo */
	private static final String SI_HAY_FRACCIONAMIENTO = "S";

	/**Valor para indicar el numero de ceros para los tipos IDO IDA IDD**/
	private static final int NUMERO_CEROS_IDD = 3;

	/** Posiciones de las columnas*/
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
	private static final int COLUMNA_L = 11;
	private static final int COLUMNA_N = 13;

	/** Posiciones de las filas*/
	private static final int FILA_CON_DATOS_7 = 6;

	@EJB(name = "ProveedoresService")
	private IProveedoresService proveedoresService;

	@EJB(name = "SeriesService")
	private ISeriesService seriesService;

	@EJB(mappedName = "OrganizacionTerritorialService")
	private IOrganizacionTerritorialService otService;

	@EJB(name = "NumeracionGeograficaService")
	private INumeracionGeograficaService numeracionNacionalService;

	/**
	 * Método para procesar el formato
	 *
	 * @param file: el archivo como tal
	 * @param solicitudObj: Objeto con el registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormato(FileInputStream file, Solicitud solicitudObj, String fileName) throws Exception {

		LOGGER.info("Inicio del procesamiento del eFormato " + CODIGO_FORMATO);

		List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
		Workbook archivo = FuncionesGenerales.getWorkBook(file,fileName);
		ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
		FormatoDTO H3108 = new FormatoDTO();
		H3108.setFormato(CODIGO_FORMATO);
		Sheet primerHoja = null;
		Sheet segundaHoja = null;
		Proveedor cesionarioRecibe = null;
		Proveedor cedente = null;
		Proveedor concesionarioRed = null;
		List<ProveedorConvenio> convenios = new ArrayList<>();
		int ultimaFilaConDatos = 0;

		try {

			/** El nombre de la primera hoja debe de ser eFormato */
			primerHoja = archivo.getSheetAt(0);
			if (validaciones.validarValorNombreHoja1(primerHoja) || !(primerHoja.getSheetName().equals("eFormato"))) {
				ErroresFormato errorNombreHoja = new ErroresFormato();
				errorNombreHoja.setError("Nombre del formato erroneo");
				errorNombreHoja.setDescripcion("La primera hoja del archivo tiene un nombre diferente a 'eFormato'");
				catalogoErrores.add(errorNombreHoja);
			}

			/** la celda A7 debe de tener un valor numerico **/
			Cell celdaA7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_A);
			if (validaciones.validaSINull(celdaA7)){
				ErroresFormato errorA7 = new ErroresFormato();
				errorA7.setError("Campo A7 sin valor");
				errorA7.setDescripcion("El campo A7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorA7);
			}else if (validaciones.validarCeldaTipoNumerico(celdaA7)) {
				ErroresFormato errorA7 = new ErroresFormato();
				errorA7.setError("Folio ventanilla sin valor numérico");
				errorA7.setDescripcion("La celda A7 de la primera hoja debe tener un valor numérico");
				catalogoErrores.add(errorA7);
			}


			/** la celda B7 debe de tener un valor de tipo fecha **/
			Cell celdaB7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_B);
			if (validaciones.validaSINull(celdaB7)){
				ErroresFormato errorB7 = new ErroresFormato();
				errorB7.setError("Campo B7 sin valor");
				errorB7.setDescripcion("El campo B7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorB7);
			}else if (validaciones.validarCeldaTipoFecha(celdaB7)) {
				ErroresFormato errorB7 = new ErroresFormato();
				errorB7.setError("Fecha solicitud sin valor tipo fecha");
				errorB7.setDescripcion("La celda B7 de la primera hoja debe tener un valor tipo fecha dd/mm/yyyy");
				catalogoErrores.add(errorB7);
			}

			/** la celda C7 debe de tener un valor de tipo FORMATO **/
			Cell celdaC7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_C);
			boolean fetCedenteValido = true;
			if (validaciones.validaSINull(celdaC7)) {
				ErroresFormato errorC7 = new ErroresFormato();
				errorC7.setError("Campo C7 sin valor");
				errorC7.setDescripcion("El campo C7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorC7);
				fetCedenteValido = false;
			}else  if (validaciones.validarCeldaFET(celdaC7)) {
				ErroresFormato errorC7 = new ErroresFormato();
				errorC7.setError("Folio expediente sin valor tipo XXX######XX-######");
				errorC7.setDescripcion("La celda C7 de la primera hoja no cumple con el tipo de dato especifico [A-Z]{3}[0-9]{6}[A-Z]{2}-[0-9]{6}");
				catalogoErrores.add(errorC7);
				fetCedenteValido = false;
			}else {
				boolean findedFet = false;
				//validar el fet del archivo
				for (CatalogoCodigosPst catalogoCodigosPst: solicitudObj.getProveedorSolicitante().getCodigosPst()){
						if (Objects.nonNull(catalogoCodigosPst.getFet()) && catalogoCodigosPst.getFet().equals(celdaC7.getStringCellValue())){
							findedFet = true;
							break;
						}
				}

				if(!findedFet){
					ErroresFormato errorC7 = new ErroresFormato();
					errorC7.setError("El FET o FER indicado no corresponde al nombre indicado en el archivo.");
					errorC7.setDescripcion("El FET o FER indicado en el campo C7 de la primera hoja no corresponde con el FET o FER indicado en el archivo. Verifique el 'FOLIO DEL EXPEDIENTE ELECTRÓNICO (FET	o FER)' del archivo.");
					catalogoErrores.add(errorC7);
					fetCedenteValido = false;
				}


				cedente = proveedoresService.getProveedorByFET(celdaC7.toString());
				if (cedente == null) {
					ErroresFormato errorProveedor = new ErroresFormato();
					errorProveedor.setError("Proveedor inexistente");
					errorProveedor.setDescripcion("No se encontró el proveedor (celda C7) con el FET proporcionado, verifique la información");
					catalogoErrores.add(errorProveedor);
					fetCedenteValido = false;
				}
			}

			/** la celda D7 debe de tener un valor de tipo FORMATO **/
			Cell celdaD7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_D);
			boolean	fetSolicitanteValido = true;
			if (validaciones.validaSINull(celdaD7)) {
				ErroresFormato errorD7 = new ErroresFormato();
				errorD7.setError("Campo D7 sin valor");
				errorD7.setDescripcion("El campo D7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorD7);
				fetSolicitanteValido = false;
			}else  if (validaciones.validarCeldaFET(celdaD7)) {
				ErroresFormato errorD7 = new ErroresFormato();
				errorD7.setError("Folio expediente sin valor tipo XXX######XX-######");
				errorD7.setDescripcion("La celda D7 de la primera hoja no cumple con el tipo de dato especifico [A-Z]{3}[0-9]{6}[A-Z]{2}-[0-9]{6}");
				catalogoErrores.add(errorD7);
				fetSolicitanteValido = false;
			}else {
				cesionarioRecibe = proveedoresService.getProveedorByFET(celdaD7.toString());

				if (cesionarioRecibe == null) {
					ErroresFormato errorCedente = new ErroresFormato();
					errorCedente.setError("Proovedor inexistente");
					errorCedente.setDescripcion("No se encontró el que recibe (celda D7) con el FET o FER proporcionado, verifique la información");
					catalogoErrores.add(errorCedente);
					fetSolicitanteValido = false;
				}

				if (fetCedenteValido && fetSolicitanteValido && celdaC7.getStringCellValue().equals(celdaD7.getStringCellValue())) {
					ErroresFormato errorCedente = new ErroresFormato();
					errorCedente.setError("El campo C7 de FET que cede es el mismo que D7 FET que recibe");
					errorCedente.setDescripcion("Ingresar un FET diferente");
					catalogoErrores.add(errorCedente);
					fetSolicitanteValido = false;
					fetCedenteValido = false;
				}
			}

			/** la celda E7 debe estan en la base de datos **/
			Cell celdaE7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_E);
			boolean	nombreSolicitanteValido = true;
			if (validaciones.validaSINull(celdaE7)) {
				ErroresFormato errorD7 = new ErroresFormato();
				errorD7.setError("El campo “NOMBRE, DENOMINACIÓN O RAZÓN SOCIAL DEL PROVEEDOR QUE RECIBE LA NUMERACIÓN NACIONAL” no contiene información.");
				errorD7.setDescripcion("La celda E7 debe de tener un valor y debe corresponder al FET o FER que recibe proporcionado.");
				catalogoErrores.add(errorD7);
				nombreSolicitanteValido = false;
			} else {
				if (!validaciones.validaCeldaNombreProveedor(celdaE7)) {
					ErroresFormato errorE7 = new ErroresFormato();
					errorE7.setError("Nombre del proveedor inexistente");
					errorE7.setDescripcion("No se encontro el nombre del proveedor (celda E7)");
					catalogoErrores.add(errorE7);
					nombreSolicitanteValido = false;
				}
				if (validaciones.tieneMinusculas(celdaE7.getStringCellValue()) ||
						validaciones.tieneAcentos(celdaE7.getStringCellValue())){
					ErroresFormato errorE7 = new ErroresFormato();
					errorE7.setError("El 'NOMBRE, DENOMINACIÓN O RAZÓN SOCIAL DEL PROVEEDOR QUE RECIBE LA NUMERACIÓN NACIONAL' no tiene el formato de solo mayúsculas y sin acentos");
					errorE7.setDescripcion("El proveedor que recibe la numeración nacional (celda E7) debe estar en mayúsculas y no debe tener acentos");
					catalogoErrores.add(errorE7);
					nombreSolicitanteValido = false;
				}
				if (nombreSolicitanteValido && fetSolicitanteValido){
					String namePstDb = StringUtils.stripAccents(cesionarioRecibe.getNombre());
					String namePstFile = StringUtils.stripAccents(celdaE7.getStringCellValue());
					if (!namePstDb.equals(namePstFile)){
						ErroresFormato errorD7 = new ErroresFormato();
						errorD7.setError("'El NOMBRE, DENOMINACIÓN O RAZÓN SOCIAL DEL PROVEEDOR QUE RECIBE LA NUMERACIÓN NACIONAL' no corresponde al FET o FER que recibe la numeración nacional");
						errorD7.setDescripcion("El nombre del proveedor que recibe (celda E7) debe corresponder con el FET o FER que recibe la numeración nacional (celda D7)");
						catalogoErrores.add(errorD7);
					}
				}
			}

			/** la celda F7 debe de tener un valor numerico **/
			Cell celdaF7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_F);
			CatalogoCodigosPst proveedorSolicitanteIdoIda = null;
			boolean idoIdaSolicitanteValido = true;
			if (validaciones.validaSINull(celdaF7)){
				ErroresFormato errorF7 = new ErroresFormato();
				errorF7.setError("Campo F7 sin valor");
				errorF7.setDescripcion("El campo F7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorF7);
				idoIdaSolicitanteValido = false;
			}else {
				if (!validaciones.validaFormatoNumericoConCeros(celdaF7, NUMERO_CEROS_IDD)) {
					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("Código IDO o IDA del proveedor solicitante sin valor numérico");
					errorF7.setDescripcion("La celda F7 de la primera hoja debe de ser tener un valor numérico");
					catalogoErrores.add(errorF7);
					idoIdaSolicitanteValido = false;
				}

				if (fetSolicitanteValido && idoIdaSolicitanteValido){
					BigDecimal idoIdaSolicitante = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());
					proveedorSolicitanteIdoIda = this.proveedoresService.findCodigoPstByCodigo(idoIdaSolicitante);
					if ( Objects.isNull(proveedorSolicitanteIdoIda) || !Objects.equals(cesionarioRecibe.getId(), proveedorSolicitanteIdoIda.getPst().getId())){
						ErroresFormato errorF7 = new ErroresFormato();
						errorF7.setError("El 'CÓDIGO IDO O IDA DEL PROVEEDOR QUE RECIBE LA NUMERACIÓN NACIONAL' no corresponde con el FET o FER que recibe indicado");
						errorF7.setDescripcion("Validar que el Código IDO o IDA (celda F7) corresponda al FET o FER que recibe la numeración nacional (celda D7)");
						catalogoErrores.add(errorF7);
						idoIdaSolicitanteValido = false;
					}
				}
			}

			/** la celda G7 debe estan en la base de datos **/
			Cell celdaG7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_G);
			boolean	nombreCedenteValido = true;
			if (validaciones.validaSINull(celdaG7)) {
				ErroresFormato errorG7 = new ErroresFormato();
				errorG7.setError("Campo G7 sin valor");
				errorG7.setDescripcion("El campo G7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorG7);
				nombreCedenteValido = false;
			}else {
				if (!validaciones.validaCeldaNombreProveedor(celdaG7)) {
					ErroresFormato errorG7 = new ErroresFormato();
					errorG7.setError("Nombre del cedente inexistente");
					errorG7.setDescripcion("No se encontro el nombre del proveedor (errorG7)");
					catalogoErrores.add(errorG7);
					nombreCedenteValido = false;
				}
				if (validaciones.tieneMinusculas(celdaG7.getStringCellValue()) ||
						validaciones.tieneAcentos(celdaG7.getStringCellValue())){
					ErroresFormato errorG7 = new ErroresFormato();
					errorG7.setError("El 'NOMBRE, DENOMINACIÓN O RAZÓN SOCIAL DEL PROVEEDOR QUE CEDE LA NUMERACIÓN NACIONAL' no tiene el formato de solo mayúsculas y sin acentos");
					errorG7.setDescripcion("El proveedor que cede la numeración nacional (celda G7) debe estar en mayúsculas y no debe tener acentos");
					catalogoErrores.add(errorG7);
					nombreCedenteValido = false;
				}
				if (nombreCedenteValido && fetCedenteValido){
					String namePstDb = StringUtils.stripAccents(cedente.getNombre());
					String namePstFile = StringUtils.stripAccents(celdaG7.getStringCellValue());
					if (!namePstDb.equals(namePstFile)){
						ErroresFormato errorG7 = new ErroresFormato();
						errorG7.setError("El 'NOMBRE, DENOMINACIÓN O RAZÓN SOCIAL DEL PROVEEDOR QUE CEDE LA NUMERACIÓN NACIONAL' no corresponde al FET o FER que cede");
						errorG7.setDescripcion("El nombre del proveedor que cede (celda G7) debe corresponder con el FET o FER que cede la numeración nacional (celda C7)");
						catalogoErrores.add(errorG7);
						nombreCedenteValido=false;
					}
				}
			}

			/** la celda H7 debe de tener un valor numerico **/
			Cell celdaH7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_H);
			CatalogoCodigosPst proveedorIdoIdaCedente = null;
			boolean idoIdaCedenteValido = true;
			if (validaciones.validaSINull(celdaH7)){
				ErroresFormato errorF7 = new ErroresFormato();
				errorF7.setError("Campo H7 sin valor");
				errorF7.setDescripcion("El campo H7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorF7);
				idoIdaCedenteValido = false;
			}else  {
				if (!validaciones.validaFormatoNumericoConCeros(celdaH7, NUMERO_CEROS_IDD)) {
					ErroresFormato errorH7 = new ErroresFormato();
					errorH7.setError("Código IDO o IDA del proveedor cedente sin valor numérico");
					errorH7.setDescripcion("La celda H7 de la primera hoja debe de ser tener un valor numérico");
					catalogoErrores.add(errorH7);
					idoIdaCedenteValido = false;
				}
				if (idoIdaSolicitanteValido && idoIdaCedenteValido){
					BigDecimal idoIdaSolicitante = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());
					BigDecimal idoIdaCedente = FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
					if (idoIdaSolicitante.equals(idoIdaCedente)){
						ErroresFormato errorH7 = new ErroresFormato();
						errorH7.setError("Los códigos IDO o IDA de los proveedores que cede y que recibe son iguales, y deben ser diferentes");
						errorH7.setDescripcion("Validar que el IDO o IDA del proveedor que cede (celda H7) sea diferente del IDO o IDA del proveedor que recibe (celda F7)");
						catalogoErrores.add(errorH7);
						idoIdaCedenteValido = false;
						idoIdaSolicitanteValido = false;
					}
				}

				if (fetCedenteValido && idoIdaCedenteValido){
					BigDecimal idoIdaCedente = FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
					proveedorIdoIdaCedente = this.proveedoresService.findCodigoPstByCodigo(idoIdaCedente);
					if (Objects.isNull(proveedorIdoIdaCedente) || !Objects.equals(cedente.getId(), proveedorIdoIdaCedente.getPst().getId())){
						ErroresFormato errorF7 = new ErroresFormato();
						errorF7.setError("El 'CÓDIGO IDO O IDA DEL PROVEEDOR QUE CEDE LA NUMERACIÓN NACIONAL' no corresponde con el FET o FER que cede indicado");
						errorF7.setDescripcion("Validar que el Código IDO o IDA (celda H7) corresponda al FET o FER que cede la numeración nacional (celda C7)");
						catalogoErrores.add(errorF7);
						idoIdaCedenteValido = false;
					}
				}


			}

			/** la celda I7 debe de tener un valor alfanumerico **/
			Cell celdaI7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_I);
			if(!validaciones.validaSINull(celdaI7)){
				String folio = String.valueOf((celdaI7.getCellType() == Cell.CELL_TYPE_NUMERIC ? (long)celdaI7.getNumericCellValue() : celdaI7.getStringCellValue()));
				if (!validaciones.esAlfanumerico(folio)){
					ErroresFormato errorI7 = new ErroresFormato();
					errorI7.setError("El campo 'FOLIO DE INSCRIPCIÓN EN EL RPC' no es alfanumérico");
					errorI7.setDescripcion("Ingrese un valor alfanumérico");
					catalogoErrores.add(errorI7);
				}
			}

			/** la celda J7 debe de tener un valor alfanumerico **/
			Cell celdaJ7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_J);
			CatalogoCodigosPst proveedorSolicitanteIdo = null;
			boolean idoIdaToAsociarValido = true;
			if (validaciones.validaSINull(celdaJ7)){
				ErroresFormato errorJ7 = new ErroresFormato();
				errorJ7.setError("Campo J7 sin valor");
				errorJ7.setDescripcion("El campo J7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorJ7);
				idoIdaToAsociarValido = false;
			}else {
				if (!validaciones.validaFormatoNumericoConCeros(celdaJ7, NUMERO_CEROS_IDD)) {
					ErroresFormato errorJ7 = new ErroresFormato();
					errorJ7.setError("El campo 'CÓDIGO IDO o IDA QUE SE ASOCIARÁ A LA NUMERACIÓN NACIONAL' sin valor numérico");
					errorJ7.setDescripcion("La celda J7 de la primera hoja debe de tener un valor numérico");
					catalogoErrores.add(errorJ7);
					idoIdaToAsociarValido = false;
				}

				if (fetSolicitanteValido && idoIdaToAsociarValido){
					BigDecimal idoIdaToSolicitar = FuncionesGenerales.convertStringToDouble(celdaJ7.getStringCellValue());
					proveedorSolicitanteIdo = this.proveedoresService.findCodigoPstByCodigo(idoIdaToSolicitar);
					if (Objects.isNull(proveedorSolicitanteIdo) || !Objects.equals(cesionarioRecibe.getId(), proveedorSolicitanteIdo.getPst().getId())){
						ErroresFormato errorJ7 = new ErroresFormato();
						errorJ7.setError("El campo 'CÓDIGO IDO o IDA QUE SE ASOCIARÁ A LA NUMERACIÓN NACIONAL' no está asignado al FET o FER que recibirá la numeración nacional");
						errorJ7.setDescripcion("El código IDO o IDA de celda J7 de la primera hoja debe estar asignado al FET que recibe");
						catalogoErrores.add(errorJ7);
						idoIdaToAsociarValido = false;
					}
				}
			}


			/** la celda K7 debe de tener un valor numerico **/
			Cell celdaK7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_K);
			boolean idoIddConcesionarioToAsiciarValidao = true;
			if (validaciones.validaSINull(celdaK7)) {
				ErroresFormato errorK7 = new ErroresFormato();
				errorK7.setError("Campo K7 sin valor");
				errorK7.setDescripcion("El campo K7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorK7);
				idoIddConcesionarioToAsiciarValidao = false;
			}else {
				if (!validaciones.validaFormatoNumericoConCeros(celdaK7, NUMERO_CEROS_IDD)) {
					ErroresFormato errorK7 = new ErroresFormato();
					errorK7.setError("Código IDO del concesionario de red sin valor numérico");
					errorK7.setDescripcion("La celda K7 de la primera hoja debe de tener un valor numérico");
					catalogoErrores.add(errorK7);
					idoIddConcesionarioToAsiciarValidao = false;
				}
				if (idoIddConcesionarioToAsiciarValidao){
					BigDecimal idoIddConcesionarioToSolicitar = FuncionesGenerales.convertStringToDouble(celdaK7.getStringCellValue());
					CatalogoCodigosPst codigosPst = this.proveedoresService.findCodigoPstByCodigo(idoIddConcesionarioToSolicitar);
					if (Objects.isNull(codigosPst) || !codigosPst.getTipoCodigo().getTipoCodigo().equals(CatalogoTipoCodigo.IDO_STR)){
						ErroresFormato errorK7 = new ErroresFormato();
						errorK7.setError("El concesionario de red no puede ser IDA");
						errorK7.setDescripcion("La celda K7 de la primera hoja debe ser un IDO/IDD");
						catalogoErrores.add(errorK7);
						idoIddConcesionarioToAsiciarValidao = false;
					}
				}

				if (idoIddConcesionarioToAsiciarValidao && idoIdaToAsociarValido){
					BigDecimal idoIdaToSolicitar = FuncionesGenerales.convertStringToDouble(celdaJ7.getStringCellValue());
					BigDecimal idoIddConcesionarioToSolicitar = FuncionesGenerales.convertStringToDouble(celdaK7.getStringCellValue());
					if (!idoIdaToSolicitar.equals(idoIddConcesionarioToSolicitar)){
						boolean existeConvenio =false;
						if(idoIddConcesionarioToSolicitar!=null && proveedorSolicitanteIdo!=null) {
							 existeConvenio = proveedoresService.validaConvenioPstAndConcesionario(idoIddConcesionarioToSolicitar, proveedorSolicitanteIdo.getPst());
						}
						if (!existeConvenio){
							ErroresFormato errorK7 = new ErroresFormato();
							errorK7.setError("El campo 'CÓDIGO IDO/IDD DEL CONCESIONARIO DE RED QUE SE ASOCIARÁ A LA NUMERACIÓN NACIONAL' no es igual al campo 'CÓDIGO IDO o IDA QUE SE ASOCIARÁ A LA NUMERACIÓN NACIONAL' o no existe convenio entre ellos.");
							errorK7.setDescripcion("La celda K7 debe ser igual a la celda J7 de la primera hoja o debe existir un convenio entre ellos");
							catalogoErrores.add(errorK7);
							idoIddConcesionarioToAsiciarValidao = false;
						}else{
							CatalogoCodigosPst concesionario = proveedoresService.findCodigoPstByCodigo(idoIddConcesionarioToSolicitar);
							convenios = proveedoresService.findConveniosByComercializadorAndConcesionario(concesionario.getPst(), proveedorSolicitanteIdo.getPst());
							concesionarioRed =  this.proveedoresService.findCodigoPstByCodigo(idoIddConcesionarioToSolicitar).getPst();
						}
					}
				}
			}

			/** La celda LM7 debe tener un valor NO/SI **/
			Cell celdaLM7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_L);
			if (validaciones.validaSINull(celdaLM7)) {
				ErroresFormato errorLM7 = new ErroresFormato();
				errorLM7.setError("Campo M7 sin valor");
				errorLM7.setDescripcion("El campo M7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorLM7);
			}else if (validaciones.validarValorSioNo(celdaLM7)) {
				ErroresFormato errorLM7 = new ErroresFormato();
				errorLM7.setError("Celda con valor diferente de 'NO' o 'SI'");
				errorLM7.setDescripcion("La celda L/M7 de la primera hoja tiene un valor diferente de 'NO' o 'SI' favor de verificarlo");
				catalogoErrores.add(errorLM7);
				H3108.setErrores(catalogoErrores);
				archivo.close();
				return H3108;
			}

			/** La celda N7 debe tener un valor ACEPTO **/
			Cell celdaN7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_N);
			if (validaciones.validaSINull(celdaN7) || !celdaN7.getStringCellValue().trim().equalsIgnoreCase("ACEPTO")) {
				ErroresFormato errorN7 = new ErroresFormato();
				errorN7.setError("Celda sin valor 'ACEPTO'");
				errorN7.setDescripcion("La celda N7 de la primera hoja debe tener el valor ACEPTO");
				catalogoErrores.add(errorN7);
				H3108.setErrores(catalogoErrores);
				archivo.close();
				return H3108;
			}

			//************************************************* SEGUNDA HOJA Y TERCER HOJA *************************************************/
			segundaHoja = archivo.getSheetAt(1);
			List<String> listValues = new ArrayList<>();
			HashMap<Integer, String[]> valuesForTraslape= new HashMap<>();
			int recorrer=0;//si es la primera vez deja pasar cuando sea vacio los campos 
			for (int indiceFila = 2; indiceFila < segundaHoja.getLastRowNum(); indiceFila++) {
				Row fila = segundaHoja.getRow(indiceFila);
				boolean celdaANotNUll = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_A)));
				boolean celdaBNotNUll = (!Objects.isNull(fila) && !validaciones.validaSINullCero(fila.getCell(COLUMNA_B)));
				boolean celdaCNotNUll = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_C)));
				boolean celdaDNotNUll = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_D)));
				boolean celdaENotNUll = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_E)));

				boolean celdaBvalida = true;
				boolean celdaCvalida = true;
				boolean celdaDvalida = true;
				boolean celdaEvalida = true;
				if (!celdaBNotNUll && !celdaCNotNUll && !celdaDNotNUll && !celdaENotNUll && recorrer!=0) {
					break;
				}
				recorrer++; //
				if (!celdaANotNUll) {
					ErroresFormato errorA = new ErroresFormato();
					errorA.setError("Campo A" + (indiceFila + 1) + " sin valor");
					errorA.setDescripcion("El campo A" + (indiceFila + 1) + " viene vacío, favor de indicar el valor en el archivo");
					catalogoErrores.add(errorA);
				}
				if (!celdaBNotNUll) {
					ErroresFormato errorB = new ErroresFormato();
					errorB.setError("Falta ingresar la zona en la solicitud.");
					errorB.setDescripcion("La celda B" + (indiceFila + 1) + " no puede venir vacío si los otros campos tienen valor.");
					catalogoErrores.add(errorB);
					celdaBvalida = false;
				}
				if (!celdaCNotNUll) {
					ErroresFormato errorC = new ErroresFormato();
					errorC.setError("Campo C" + (indiceFila + 1) + " sin valor");
					errorC.setDescripcion("El campo C" + (indiceFila + 1) + " viene vacío, favor de indicar el valor en el archivo");
					catalogoErrores.add(errorC);
					celdaCvalida = false;
				}
				if (!celdaDNotNUll) {
					ErroresFormato errorD = new ErroresFormato();
					errorD.setError("Campo D" + (indiceFila + 1) + " sin valor");
					errorD.setDescripcion("El campo D" + (indiceFila + 1) + " viene vacío, favor de indicar el valor en el archivo");
					catalogoErrores.add(errorD);
					celdaDvalida = false;
				}
				if (!celdaENotNUll) {
					ErroresFormato errorE = new ErroresFormato();
					errorE.setError("Campo E" + (indiceFila + 1) + " sin valor");
					errorE.setDescripcion("El campo E" + (indiceFila + 1) + " viene vacío, favor de indicar el valor en el archivo");
					catalogoErrores.add(errorE);
					celdaEvalida = false;
				}

				//COLUMNA (A) - Validacion de nullo y consecutivo
				if (celdaANotNUll) {
					Cell celdaAx = fila.getCell(COLUMNA_A);
					/** debe ser consecutivo */
					if (celdaAx.getNumericCellValue() != (indiceFila - 1)) {
						ErroresFormato errorA = new ErroresFormato();
						errorA.setError(String.format("La celda A%d de la hoja 2 no contiene el consecutivo correspondiente.", (indiceFila + 1)));
						errorA.setDescripcion("Ingrese el valor consecutivo que corresponde a la línea.");
						catalogoErrores.add(errorA);
					}
				}

				//COLUMNA (B) - Validamos la informacion de la segunda columna (B) donde se encuentra la ZONA
				/** la celda B# debe de tener un valor de tipo NUMERICO **/
				if (celdaBNotNUll) {
					Cell celdaBx = fila.getCell(COLUMNA_B);
					if (validaciones.validarCeldaTipoNumerico(celdaBx)) {
						ErroresFormato errorB = new ErroresFormato();
						errorB.setError("Zona sin valor numérico");
						errorB.setDescripcion("La celda B" + (indiceFila + 1) + " de la hoja 2 debe de ser numérico");
						catalogoErrores.add(errorB);
						celdaBvalida = false;
					}
					/** la celda B# debe de tener un valor de entre el 2 y el 9 */
					if (validaciones.validarValorEntre2y9(celdaBx)) {
						ErroresFormato errorB = new ErroresFormato();
						errorB.setError("Zona sin valor entre 2 y 9");
						errorB.setDescripcion("La celda B" + (indiceFila + 1) + " de la hoja 2 debe tener un valor del 2 al 9");
						catalogoErrores.add(errorB);
						celdaBvalida = false;
					}
				}

				//COLUMNA (C) - Validamos la informacion de la segunda columna (C) donde se encuentra la NUMERACION INICIAL

				if (celdaCNotNUll) {
					Cell celdaCx = fila.getCell(COLUMNA_C);
					if (validaciones.validarCeldaTipoNumerico(celdaCx)) {
						ErroresFormato errorC = new ErroresFormato();
						errorC.setError("Número inicial sin valor numérico");
						errorC.setDescripcion("La celda C" + (indiceFila + 1) + " de la hoja 2 debe ser numérico");
						catalogoErrores.add(errorC);
						celdaCvalida = false;
					}
					/** la celda C# debe de tener un valor de 10 dígitos */
					if (validaciones.validarLongitud10Digitos(celdaCx)) {
						ErroresFormato errorC = new ErroresFormato();
						errorC.setError("Número inicial sin longitud de 10 dígitos");
						errorC.setDescripcion("La celda C" + (indiceFila + 1) + " de la hoja 2 debe tener una longitud de 10");
						catalogoErrores.add(errorC);
						celdaCvalida = false;
					}
					if (celdaBvalida && celdaCvalida) {
						String numeroStr = Long.toString((long) celdaCx.getNumericCellValue());
						int primerDigito = Character.getNumericValue(numeroStr.charAt(0));

						if (primerDigito != ((int) fila.getCell(COLUMNA_B).getNumericCellValue())) {
							ErroresFormato errorD = new ErroresFormato();
							errorD.setError("El dígito inicial no corresponde a la zona.");
							errorD.setDescripcion("El dígito inicial de la celda C"+(indiceFila+1)+" de la hoja 2 debe ser el mismo que el de la zona de la misma línea.");
							catalogoErrores.add(errorD);
						}
					}
				}

				//COLUMNA (D) - Validamos la informacion de la segunda columna (D) donde se encuentra la NUMERACION FINAL
				if (celdaDNotNUll) {
					/** la celda D# debe de tener un valor de tipo NUMERICO **/
					Cell celdaDx = fila.getCell(COLUMNA_D);

					if (validaciones.validarCeldaTipoNumerico(celdaDx)) {
						ErroresFormato errorD = new ErroresFormato();
						errorD.setError("Número final sin valor numérico");
						errorD.setDescripcion("La celda D" + (indiceFila + 1) + " de la hoja 2 debe ser numérico");
						catalogoErrores.add(errorD);
						celdaDvalida = false;
					}

					if (validaciones.validarLongitud10Digitos(celdaDx)) {
						ErroresFormato errorD = new ErroresFormato();
						errorD.setError("Número final sin longitud de 10 dígitos");
						errorD.setDescripcion("La celda D" + (indiceFila + 1) + " de la hoja 2 debe tener una longitud de 10");
						catalogoErrores.add(errorD);
						celdaDvalida = false;
					}
					if (celdaBvalida && celdaDvalida) {
						String numeroStr = Long.toString((long) celdaDx.getNumericCellValue());
						int primerDigito = Character.getNumericValue(numeroStr.charAt(0));

						if (primerDigito != ((int) fila.getCell(COLUMNA_B).getNumericCellValue())) {
							ErroresFormato errorD = new ErroresFormato();
							errorD.setError("El dígito inicial del número final no corresponde a la zona.");
							errorD.setDescripcion("El dígito inicial de la celda D" + (indiceFila + 1) + " de la hoja 2 debe ser el mismo que el de la zona de la misma línea.");
							catalogoErrores.add(errorD);
						}
					}
					if (celdaCvalida && celdaDvalida) {
						if (fila.getCell(COLUMNA_C).getNumericCellValue() > celdaDx.getNumericCellValue()) {
							ErroresFormato errorC = new ErroresFormato();
							errorC.setError("El número inicial es mayor que el número final.");
							errorC.setDescripcion("El número inicial de la celda C"+(indiceFila+1)+" de la hoja 2 es mayor que el número final. Verifique el rango.");
							catalogoErrores.add(errorC);
							celdaCvalida = false;
							celdaDvalida = false;
						}
					}
				}


				//COLUMNA (E) - Validamos la informacion de la segunda columna (E) donde se encuentra la MODALIDAD
				if (celdaENotNUll) {
					/** la celda E# debe de tener un valor de MODALIDAD **/
					Cell celdaEx = fila.getCell(COLUMNA_E);
					if (validaciones.validarCeldaTipoNumerico(celdaEx)) {
						ErroresFormato errorE = new ErroresFormato();
						errorE.setError("Modalidad sin valor numérico");
						errorE.setDescripcion("La celda E" + (indiceFila + 1) + " de la hoja 2 debe de ser numérico");
						catalogoErrores.add(errorE);
						celdaEvalida = false;
					}
					if (validaciones.validarValorEntre1y3(celdaEx)) {
						ErroresFormato errorE = new ErroresFormato();
						errorE.setError("Modalidad sin valor entre 1 y 3");
						errorE.setDescripcion("El campo E" + (indiceFila + 1) + " de la hoja 2 debe tener un valor del 1 al 3");
						catalogoErrores.add(errorE);
						celdaEvalida = false;
					}
				}
				if (celdaBNotNUll && celdaCNotNUll && celdaDNotNUll && celdaENotNUll
						&& celdaBvalida && celdaCvalida && celdaDvalida && celdaEvalida) {
					Long valueB =(long) fila.getCell(COLUMNA_B).getNumericCellValue();
					Long valueC =(long) fila.getCell(COLUMNA_C).getNumericCellValue();
					Long valueD =(long) fila.getCell(COLUMNA_D).getNumericCellValue();
					Long valueE =(long) fila.getCell(COLUMNA_E).getNumericCellValue();

					String valueConcat =String.format("%d%d%d%d", valueB, valueC, valueD, valueE);
					//validar si hay alguna conbinacion repedita
					if (validaciones.existValorInList(listValues, valueConcat)) {
						ErroresFormato errorD = new ErroresFormato();
						errorD.setError("Se encuentra repetida la combinación modalidad, zona y rango");
						errorD.setDescripcion("La celda B" + (indiceFila + 1) + " en combinación con las celdas C, D y E de la misma línea se encuentran repetidas.");
						catalogoErrores.add(errorD);
					}else{
						listValues.add(valueConcat);
					}
					valuesForTraslape.put(indiceFila, new String[]{String.valueOf((long)fila.getCell(COLUMNA_C).getNumericCellValue()),String.valueOf((long)fila.getCell(COLUMNA_D).getNumericCellValue()) });
				}

				ultimaFilaConDatos = indiceFila;
				//Si ya hubo errores en el formato ya no continuamos con las validaciones de la BD porque todas van a salir mal
				if (!catalogoErrores.isEmpty()) {
					continue;
				}

				//VALIDACIONES SOBRE LA NUMERACION COMPLETA DE LA FILA
				fila.getCell(COLUMNA_C).setCellType(Cell.CELL_TYPE_STRING);
				fila.getCell(COLUMNA_D).setCellType(Cell.CELL_TYPE_STRING);
				fila.getCell(COLUMNA_E).setCellType(Cell.CELL_TYPE_STRING);
				this.validarNumeracionesSolicitadasParaCesionar(
						fila.getCell(COLUMNA_C).getStringCellValue(), fila.getCell(COLUMNA_D).getStringCellValue(),
						fila.getCell(COLUMNA_E).getStringCellValue(), cedente, cesionarioRecibe, catalogoErrores, indiceFila);

			}
			//validamos si los rangos tienen traslapes
			catalogoErrores.addAll(validarTraslapesDeRango(valuesForTraslape));

		} catch (Exception e) {
			LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CESION DE NUMERACIONES) en la VALIDACION de la información");
			LOGGER.error("",e);

			ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
			catalogoErrores.add(errorE);
			H3108.setErrores(catalogoErrores);
			archivo.close();

			return H3108;
		}

		LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());


		//Si hubo errores terminamos el proceso
		if (!catalogoErrores.isEmpty()) {

			archivo.close();
			H3108.setErrores(catalogoErrores);

			return H3108;
		}


		//NUMERACIONES
		SolicitudCesionNg solicitud = (SolicitudCesionNg) solicitudObj;
		List<CesionSolicitadaNg> numeracionesSolicitadas = new ArrayList<CesionSolicitadaNg>();

		try {

			//FOLIO VE - ID_TRAMITE_CONTROL
			solicitud.setIdTramiteControl(new BigDecimal(primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_A).toString()));

			//Clasificacion Archivistica
			ClasificacionArchivistica clasArch = numeracionNacionalService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
			solicitud.setClasificacionArchivistica(clasArch);


			//ID_PST_SOLICITANTE la celda D7 se busca el ID y se almacena en tabla sol_solcitud campo ID_PST_SOLICITANTE
			solicitud.setProveedorSolicitante(cedente);

			//REPRESENTANTE LEGAL CEDENTE
			List<Contacto> representanteLegal = proveedoresService.getRepresentantesLegales("RL",
					cedente.getId());
			Contacto representante = representanteLegal.get(0);
			solicitud.setRepresentanteLegal(representante);

			//FET CEDENTE
			solicitud.setFET(primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_C).toString());


			//ID_PST_CESIONARIO la celda F7 se busca el ID y se almacena en tabla NG_SOLICITUD_CESION campo ID_PST_CESIONARIO
			solicitud.setProveedorCesionario(cesionarioRecibe);

			//REPRESENTANTE LEGAL CESIONARIO
			List<Contacto> representanteLegalCesionario = proveedoresService.getRepresentantesLegales("RL",
					cesionarioRecibe.getId());
			Contacto representanteCesionario = representanteLegalCesionario.get(0);
			solicitud.setRepresentanteLegalCesionario(representanteCesionario);

			//FET CESIONARIO
			solicitud.setFETCesionario(primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_D).toString());

			//Eliminamos las numeracionesSolicitadas previas si tubiera
			if (Objects.nonNull(solicitudObj.getId())){
				this.numeracionNacionalService.deleteCesionSolicitadaByIdSolicitud(solicitudObj.getId());
			}

			//NUMERACIONES
			for (int i = 2; i <= ultimaFilaConDatos; i++) {

				Row fila = segundaHoja.getRow(i);
				CesionSolicitadaNg ngCesionSolicitada = new CesionSolicitadaNg();

				//SOLICITUD
				ngCesionSolicitada.setSolicitudCesion(solicitud);

				//ZONA - columna (B)
				Cell celdaBx = fila.getCell(COLUMNA_B);
				Region regionNum = new Region();
				regionNum = otService.getRegionById(new BigDecimal((int) celdaBx.getNumericCellValue()));
				ngCesionSolicitada.setRegion(regionNum);

				//COLUMNA (C)
				Cell celdaCx = fila.getCell(COLUMNA_C);
				String valorNumeracion = celdaCx.getStringCellValue();
				Map<String,String> numeracionDescompuestaInicio = this.descomponerNumeracion(valorNumeracion);
				int codigoNir = Integer.valueOf(numeracionDescompuestaInicio.get("NIR"));
				int idSerie = Integer.valueOf(numeracionDescompuestaInicio.get("SNA"));
				String numeracionInicio = numeracionDescompuestaInicio.get("NUMERACION");

				//NUMERACION INICIAL - columna (C)
				ngCesionSolicitada.setNumInicio(numeracionInicio);

				//NIR - columna (C)
				Nir nir = seriesService.getNirByCodigo(codigoNir);
				ngCesionSolicitada.setCdgNir(codigoNir);
				ngCesionSolicitada.setIdNir(nir.getId());

				//SERIE - columna (C)
				ngCesionSolicitada.setSna(new BigDecimal(idSerie));
				ngCesionSolicitada.setIdSerieInicial(new BigDecimal(idSerie));

				//ABN - columna (C)
				ngCesionSolicitada.setIdAbn(nir.getAbn().getCodigoAbn());

				//COLUMNA (D)
				Cell celdaDx = fila.getCell(COLUMNA_D);
				valorNumeracion = celdaDx.getStringCellValue();
				Map<String,String> numeracionDescompuestaFinal = this.descomponerNumeracion(valorNumeracion);
				String numeracionFin = numeracionDescompuestaFinal.get("NUMERACION");

				//NUMERACION FINAL - columna (D)
				ngCesionSolicitada.setNumFinal(numeracionFin);

				//TIPO MODALIDAD - columna (E)
				Cell celdaEx = fila.getCell(COLUMNA_E);
				if (celdaEx.getStringCellValue().equals("1")) {
					ngCesionSolicitada.setTipoModalidad(null);
					TipoRed tipoRed = new TipoRed();
					tipoRed.setCdg(TipoRed.FIJA);
					tipoRed.setDescripcion(TipoRed.FIJA_DESC);
					ngCesionSolicitada.setTipoRed(tipoRed);
				} else if (celdaEx.getStringCellValue().equals("2")) {
					TipoModalidad tipoModalidad = proveedoresService.getTipoModalidadById("CPP");
					ngCesionSolicitada.setTipoModalidad(tipoModalidad);
					TipoRed tipoRed = new TipoRed();
					tipoRed.setCdg(TipoRed.MOVIL);
					tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
					ngCesionSolicitada.setTipoRed(tipoRed);
				} else if (celdaEx.getStringCellValue().equals("3")) {
					TipoModalidad tipoModalidad = proveedoresService.getTipoModalidadById("MPP");
					ngCesionSolicitada.setTipoModalidad(tipoModalidad);
					TipoRed tipoRed = new TipoRed();
					tipoRed.setCdg(TipoRed.MOVIL);
					tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
					ngCesionSolicitada.setTipoRed(tipoRed);
				}

				//CEDENTE
				ngCesionSolicitada.setProveedorCedente(cedente);

				//PROVEEDOR
				ngCesionSolicitada.setProveedorCesionario(cesionarioRecibe);

				//CONCESIONARIO DE RED
				if(Objects.nonNull(concesionarioRed)){
					ngCesionSolicitada.setProveedorConcesionario(concesionarioRed);
					ngCesionSolicitada.setUsarIdoCesionario("N");
					ngCesionSolicitada.setUsarConvenioConcesionario("S");
					ngCesionSolicitada.setConvenioCesionario((convenios.isEmpty() ? null : convenios.get(0)));
				}else{
					ngCesionSolicitada.setUsarIdoCesionario("S");
					ngCesionSolicitada.setUsarConvenioConcesionario("N");
				}


				//ESTATUS
				EstadoCesionSolicitada estadoCesionSolicitada = new EstadoCesionSolicitada();
				estadoCesionSolicitada.setCodigo(EstadoCesionSolicitada.PENDIENTE);
				estadoCesionSolicitada.setDescripcion(EstadoCesionSolicitada.TXT_PENDIENTE);
				ngCesionSolicitada.setEstado(estadoCesionSolicitada);

				//INFORMACION DEL RANGO SERIE
				this.obtenerInformacionRangoSerieParaLaNumeracion(ngCesionSolicitada);
				numeracionNacionalService.saveOrUpdateCecionSolicitada(ngCesionSolicitada);
				//numeracionesSolicitadas.add(ngCesionSolicitada);
			}

			//solicitud.setCesionesSolicitadas(numeracionesSolicitadas);
			//numeracionNacionalService.saveSolicitudCesion(solicitud);

		} catch (Exception e) {
			LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CESION DE NUMERACIONES) en la INSERCION de la información en la BD");
			LOGGER.error("",e);

			ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
			catalogoErrores.add(errorE);
			H3108.setErrores(catalogoErrores);
			archivo.close();

			return H3108;
		}

		archivo.close();
		LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);

		return H3108;
	}

	/**
	 * Método para validar la información del formato en cuanto a las series que se piden cesionar (hoja 2)
	 *
	 * @param numeracionCompletaInicial: cadena que contiene la numeración inicial completa a 10 dígitos
	 * @param numeracionCompletaFinal: cadena que contiene la numeración final completa a 10 dígitos
	 * @param modalidad: cadena que contiene la modalidad de la serie a liberar
	 * @param catalogoErrores: lista donde se agregan los errores en caso de haberlos
	 * @param fila: Número de fila a la que pertenece el registro
	 * @throws Exception: Excepcion no controlada
	 */
	private void validarNumeracionesSolicitadasParaCesionar(
			String numeracionCompletaInicial, String numeracionCompletaFinal, String modalidad, Proveedor cendete, Proveedor concesionario,
			List<ErroresFormato> catalogoErrores, int fila) throws Exception {

		//Sirve para saber si las validaciones mas sencillas no se completan y no tener que hacer la búsqueda en la base de datos
		boolean erroresAlInicio = false;

		//1.- Descomponemos la numeracion inicial
		Map<String,String> numeracionDescompuestaInicio = this.descomponerNumeracion(numeracionCompletaInicial);
		int codigoNirI = Integer.valueOf(numeracionDescompuestaInicio.get("NIR"));
		int idSerieI = Integer.valueOf(numeracionDescompuestaInicio.get("SNA"));
		int numeracionInicioI = Integer.valueOf(numeracionDescompuestaInicio.get("NUMERACION"));

		//2.- Descomponemos la numeracion final
		Map<String,String> numeracionDescompuestaFinal = this.descomponerNumeracion(numeracionCompletaFinal);
		int codigoNirF = Integer.valueOf(numeracionDescompuestaFinal.get("NIR"));
		int idSerieF = Integer.valueOf(numeracionDescompuestaFinal.get("SNA"));
		int numeracionInicioF = Integer.valueOf(numeracionDescompuestaFinal.get("NUMERACION"));

		//3.- Validamos que los NIR sean iguales para ambas numeraciones
		if (codigoNirI != codigoNirF) {
			ErroresFormato error = new ErroresFormato();
			error.setError("NIR numeración inicio y fin diferentes");
			error.setDescripcion("El código NIR de la numeración inicio y de la numeración final no concuerdan para la fila " + (fila+1) + " de la hoja 2 ");
			catalogoErrores.add(error);
			erroresAlInicio = true;
		}

		//4.- Validamos que las SERIES sean iguales para ambas numeraciones
		if (idSerieI != idSerieF) {
			ErroresFormato error = new ErroresFormato();
			error.setError("SERIE numeración inicio y fin diferentes");
			error.setDescripcion("La serie de la numeración inicio y de la numeración final no concuerdan para la fila " + (fila+1) + " de la hoja 2 ");
			catalogoErrores.add(error);
			erroresAlInicio = true;
		}


		//5.- Si no pasa las primeras 2 validaciones regresamos ya que no tendrían caso las subsecuentes
		if (erroresAlInicio) {
			return;
		}

		//6.- Generamos la modalidad
		TipoRed tipoRed = null;
		TipoModalidad tipoModalidad = null;
		if (modalidad.equals("1")) {
			tipoRed = new TipoRed();
			tipoRed.setCdg(TipoRed.FIJA);
			tipoRed.setDescripcion(TipoRed.FIJA_DESC);
		} else if (modalidad.equals("2")) {
			tipoModalidad = proveedoresService.getTipoModalidadById("CPP");
			tipoRed = new TipoRed();
			tipoRed.setCdg(TipoRed.MOVIL);
			tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
		} else if (modalidad.equals("3")) {
			tipoModalidad = proveedoresService.getTipoModalidadById("MPP");
			tipoRed = new TipoRed();
			tipoRed.setCdg(TipoRed.MOVIL);
			tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
		}

		//7.- Buscamos el NIR
		Nir nir = seriesService.getNirByCodigo(codigoNirI);

		//8.- Realizamos la busqueda para encontrar la serie que se quiere cesionar en base a las series encontradas
		List<RangoSerie> series = seriesService.findNumeracionesAsignadasSerieByNirSnaProveedorTipoRedTipoModalidad(
				nir.getId(), new BigDecimal(idSerieI), cendete, tipoRed, tipoModalidad);

		//Validamos que la modalidad corresponda con el cesionario
		if ((concesionario.getTipoRed().getCdg().equals(TipoRed.FIJA) && Objects.nonNull(tipoRed) && !tipoRed.getCdg().equals(TipoRed.FIJA))
		|| (concesionario.getTipoRed().getCdg().equals(TipoRed.MOVIL) && Objects.nonNull(tipoRed) && !tipoRed.getCdg().equals(TipoRed.MOVIL))) {
			ErroresFormato error = new ErroresFormato();
			error.setError("No es posible hacer cesiones a PST con tipo de red diferente.");
			error.setDescripcion("El tipo de Red debe ser del mismo tipo o el PST Cedente o del PST Cesionario debe ser 'Ambos'");
			catalogoErrores.add(error);
			return;
		}

			//9.- Validamos que al menos encuentre un registro si no terminamos el proceso
		if (series == null || series.isEmpty()) {
			ErroresFormato error = new ErroresFormato();
			error.setError("El rango no está asignado al PST cedente.");
			error.setDescripcion("El rango indicado en la línea "+(fila+1)+" debe estar asignado el PST cedente. Verifique el rango.");
			catalogoErrores.add(error);
			return;
		}

		//10.- Buscamos que entre las series registradas se encuentre la que esta en el formato para liberar
		boolean existe = false;
		for (RangoSerie rangoSerie : series) {

			//2.1.1.- Validamos si es una numeracion COMPLETA
			if (numeracionInicioI == rangoSerie.getNumInicioAsInt()
					&& numeracionInicioF == rangoSerie.getNumFinalAsInt()) {

				existe = true;

				// Validamos que el rango no este en un estatus diferente de ASIGNADO
				if (!rangoSerie.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
					ErroresFormato error = new ErroresFormato();
					error.setError("Estatus númeración diferente de asignada");
					error.setDescripcion("La numeración de la fila " + (fila + 1) + " de la segunda hoja "
							+ "se encuentra en un estatus "+rangoSerie.getEstadoRango().getDescripcion()+", favor de validar la información");
					catalogoErrores.add(error);
					break;
				}

				//2.1.2.- Validamos si es una numeracion FRACCIONADA
			} else if (
					numeracionInicioI >= rangoSerie.getNumInicioAsInt()
							&& numeracionInicioI < rangoSerie.getNumFinalAsInt()
							&& numeracionInicioF <= rangoSerie.getNumFinalAsInt()
							&& numeracionInicioF > rangoSerie.getNumInicioAsInt()) {

				existe = true;

				// Validamos que el rango no este en un estatus diferente de ASIGNADO
				if (!rangoSerie.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
					ErroresFormato error = new ErroresFormato();
					error.setError("Estatus númeración diferente de asignada");
					error.setDescripcion("La numeración de la fila " + (fila + 1) + " de la segunda hoja "
							+ "se encuentra en un estatus "+rangoSerie.getEstadoRango().getDescripcion()+", favor de validar la información");
					catalogoErrores.add(error);
					break;
				}
			}
		}

		//11.- Validamos que si no existe regrese error
		if(!existe) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Numeración no encontrada");
			error.setDescripcion("La numeración de la fila " + (fila+1) + " de la hoja 2" +
					" solicitada para cesionar no se encuentra registrada en el sistema, favor de validar la información");
			catalogoErrores.add(error);
			return;
		}
	}

	/**
	 * Método para descomponer una numeracion que contiene nir/sna/numeracin
	 *
	 * @param numeracionCompleta: cadena con la numeracion completa
	 * @return mapa con los valores descompuestos
	 */
	private Map<String,String> descomponerNumeracion(String numeracionCompleta) {

		Map<String,String> numeracionPartes = new HashMap<String, String>();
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

	/**
	 * Método que obtiene la información del rango_serie en base a la información generada
	 * para el registro de la númeración y que complementara este último
	 *
	 * @param numeracionSolicitada objeto con la información al momento de la númeración a liberar
	 */
	private void obtenerInformacionRangoSerieParaLaNumeracion(CesionSolicitadaNg numeracionSolicitada) throws Exception {

		//1.- Buscamos las series registradas para ese nir y sna
		List<RangoSerie> series =
				seriesService.findNumeracionesAsignadasSerieByNirSnaProveedorTipoRedTipoModalidad(
						numeracionSolicitada.getIdNir(), numeracionSolicitada.getSna(),
						numeracionSolicitada.getProveedorCedente(),
						numeracionSolicitada.getTipoRed(), numeracionSolicitada.getTipoModalidad());

		//2.- Recorremos las series encontradas para encontrar la correcta y obtener la información
		for (RangoSerie rangoSerie : series) {

			//2.1.1.- Validamos si es una numeracion COMPLETA
			if (numeracionSolicitada.getNumInicioAsInt() == rangoSerie.getNumInicioAsInt()
					&& numeracionSolicitada.getNumFinalAsInt() == rangoSerie.getNumFinalAsInt()) {

				numeracionSolicitada.setFraccionamientoRango(NO_HAY_FRACCIONAMIENTO);
				numeracionSolicitada.setFechaAsignacion(rangoSerie.getFechaAsignacion());
				numeracionSolicitada.setIdaPnn(rangoSerie.getIdaPnn());
				numeracionSolicitada.setIdoPnn(rangoSerie.getIdoPnn());
				numeracionSolicitada.setConsecutivoAsignacion(rangoSerie.getConsecutivoAsignacion());
				numeracionSolicitada.setNumOficioRango(rangoSerie.getOficioAsignacion());

				//2.1.2.- Validamos si es una numeracion FRACCIONADA
			} else if (
					numeracionSolicitada.getNumInicioAsInt() >= rangoSerie.getNumInicioAsInt()
							&& numeracionSolicitada.getNumInicioAsInt() < rangoSerie.getNumFinalAsInt()
							&& numeracionSolicitada.getNumFinalAsInt() <= rangoSerie.getNumFinalAsInt()
							&& numeracionSolicitada.getNumFinalAsInt() > rangoSerie.getNumInicioAsInt()) {

				numeracionSolicitada.setFraccionamientoRango(SI_HAY_FRACCIONAMIENTO);
				numeracionSolicitada.setFechaAsignacion(rangoSerie.getFechaAsignacion());
				numeracionSolicitada.setIdaPnn(rangoSerie.getIdaPnn()); //TODO validar
				numeracionSolicitada.setIdoPnn(rangoSerie.getIdoPnn()); //TODO validar
				numeracionSolicitada.setConsecutivoAsignacion(rangoSerie.getConsecutivoAsignacion());
				numeracionSolicitada.setNumOficioRango(rangoSerie.getOficioAsignacion());
			}
		}

		//Validamos que se haya encontrado la información si no tiramos una excepcion (en base al valor de fraccionamiento_rango)
		if (numeracionSolicitada.getFraccionamientoRango() == null || numeracionSolicitada.getFraccionamientoRango().isEmpty()) {

			throw new Exception(
					"NO SE ENCONTRO LA INFORMACIÓN de la numeración que se quiere ceder, " +
							"aun que ya paso la validación, datos: CODIGO NIR " + numeracionSolicitada.getCdgNir() + " SERIE " + numeracionSolicitada.getSna());
		}
	}

	public List<ErroresFormato> validarTraslapesDeRango(HashMap<Integer, String[]> rangos){
		List<ErroresFormato> errores= new ArrayList<>();
		if (rangos.isEmpty()){
			return errores;
		}
		List<Map.Entry<Integer, String[]>> lista = new ArrayList<>(rangos.entrySet());
		// Ordenar la lista de entradas usando un Comparator
		Collections.sort(lista, new Comparator<Map.Entry<Integer, String[]>>() {
			@Override
			public int compare(Map.Entry<Integer, String[]> entry1, Map.Entry<Integer, String[]> entry2) {
				// Comparar por el primer valor del arreglo de cada entrada
				return entry1.getValue()[0].compareTo(entry2.getValue()[0]);
			}
		});
		for (int i=0; i < lista.size()-1; i++){
			Map.Entry<Integer, String[]> entry1 = lista.get(i);
			Map.Entry<Integer, String[]> entry2 = lista.get(i+1);
			if (new BigDecimal(entry2.getValue()[0]).compareTo(new BigDecimal(entry1.getValue()[1])) < 0){
				ErroresFormato error = new ErroresFormato();
				error.setError("Hay traslape en los rangos indicados en el archivo.");
				error.setDescripcion("El rango de la línea ("+(entry2.getKey()+1)+")  se traslapa con otro rango del archivo. Verifique los rangos para que no haya traslapes.");
				errores.add(error);
			}
		}
		return errores;
	}
}
