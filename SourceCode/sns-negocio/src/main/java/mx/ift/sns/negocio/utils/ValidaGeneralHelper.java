package mx.ift.sns.negocio.utils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.cauto.UserErrorManager;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.psts.IProveedoresService;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;

import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import org.apache.poi.ss.usermodel.Sheet;

public class ValidaGeneralHelper {
	private static ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas() ;
	private static UserErrorManager msjsError = new UserErrorManager();
	/**
	 * Valida si el valor de la celda es un número y si tiene el valor especificado
	 * 
	 * @param validaciones
	 * @param catalogoErrores
	 * @param celda
	 * @param indiceFila
	 * @param hoja
	 * @param posActual
	 */
	public static void validaConsecutivo(ValidacionesAutomaticas validaciones, List<ErroresFormato> catalogoErrores,
			Cell celda, int indiceFila, int hoja, int posActual) {
		if (!validaciones.validaCelNumOTextConNumero(celda)) {
			ErroresFormato errorA = new ErroresFormato();
			errorA.setError("Número consecutivo sin valor numérico");
			errorA.setDescripcion("La celda A" + (indiceFila + 1) + " de la hoja " + hoja + " debe ser numérico");
			catalogoErrores.add(errorA);
		} else {
			Integer pos = null;
			if (celda.getCellType() == Cell.CELL_TYPE_NUMERIC) {
				pos = (int) celda.getNumericCellValue();
			} else {
				pos = Integer.parseInt(celda.getStringCellValue());
			}
			if (pos != posActual) {
				ErroresFormato errorA = new ErroresFormato();
				errorA.setError("Número consecutivo incorrecto");
				errorA.setDescripcion("La celda A" + (indiceFila + 1) + " de la hoja " + hoja + " no es correcto");
				catalogoErrores.add(errorA);
			}
		}
	}

	
	/**
	 * validación general para el ido/ida
	 * @param validaciones
	 * @param catalogoErrores
	 * @param celdaIdoA
	 * @param proveedor
	 */
	

	public static Proveedor  validaIdoIdaByFetAndCodigo(Cell celda, Proveedor proveedor, String fet, IAsignacionCodIdnService asigacionesService, List<ErroresFormato> catalogoErrores,
														String msgError, String descripcionError){
		Proveedor proveedorRecuperado = null;
		if (!validaciones.validaFormatoNumericoConCeros(celda,3)) {
			ErroresFormato errorE7 = new ErroresFormato();
			errorE7.setError("Código del proveedor sin valor numérico");
			errorE7.setDescripcion("La celda "+ msjsError.posicionCelda(celda) +" de la primera hoja debe de tener un valor numérico a 3 dígitos");
			catalogoErrores.add(errorE7);
		}else{
			BigDecimal codigo= converTextNumericToBigdecimal(celda);
			CatalogoCodigosPst codigoBuscado = asigacionesService.getCodigoByFETAndCodigo(fet ,codigo);
			if (Objects.isNull(codigoBuscado)) {
				ErroresFormato error = new ErroresFormato();
				error.setError(msgError);
				error.setDescripcion(descripcionError);
				catalogoErrores.add(error);
			} else {
				proveedorRecuperado = codigoBuscado.getPst();
			}
		}
		return proveedorRecuperado;
	}

	public static void validaNombreHojaUno(Sheet primerHoja, List<ErroresFormato> catalogoErrores){
		// Se valida el nombre de la pestaña de la hoja 1
		if (!validaciones.validarNombreHoja1(primerHoja)) {
			ErroresFormato error = new ErroresFormato();
			error.setError("El nombre de la primera hoja debe de ser eFormato");
			error.setDescripcion("Nombre del formato erróneo, la primera hoja del archivo tiene un nombre diferente a 'eFormato'");
			catalogoErrores.add(error);
		}
	}


	public static BigDecimal validaCeldaFolioVE(Cell celda,List<ErroresFormato> catalogoErrores,BigDecimal idSolicitud,  ISolicitudService solicitudesService) {
		BigDecimal folio = BigDecimal.ZERO;
		//Celda A
		if (validaciones.validaSINull(celda)) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Folio ventanilla sin valor");
			error.setDescripcion("El campo A7 viene vacío, favor de indicar el valor en el archivo");
			catalogoErrores.add(error);
		}else if (!validaciones.validaCelNumOTextConNumero(celda)) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Folio ventanilla sin valor numérico");
			error.setDescripcion("La celda A7 de la primera hoja debe tener un valor numérico");
			catalogoErrores.add(error);
		} else {
			// 4.- Se busca la solicitud para saber si se genera un nuevo registro o actualice el que ya existe
			BigDecimal bdFolio = BigDecimal.valueOf(celda.getNumericCellValue());
			boolean existSolicitud =  solicitudesService.existSolByFolioVEAndDiferentSolicitud(bdFolio, idSolicitud);
			if (existSolicitud) {
				ErroresFormato error = new ErroresFormato();
				error.setError("Folio ventanilla ya existe");
				error.setDescripcion(String.format("El folio de ventanilla %s de la hoja %s ya existe en trámite", bdFolio.intValue(), "eFormato"));
				catalogoErrores.add(error);
			}
			folio = BigDecimal.valueOf(celda.getNumericCellValue());
		}
		return folio;
	}

	public static Date validaCeldaFecha(Cell celda,List<ErroresFormato> catalogoErrores){
		Date fecha = null;
		if (validaciones.validaSINull(celda)){
			ErroresFormato error = new ErroresFormato();
			error.setError("Fecha solicitud sin valor");
			error.setDescripcion("El campo B7 viene vacío, favor de indicar el valor en el archivo");
			catalogoErrores.add(error);
		}else if (validaciones.validarCeldaTipoFecha(celda)) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Fecha solicitud sin valor tipo fecha");
			error.setDescripcion("La celda B7 de la primera hoja debe tener un valor tipo fecha dd/mm/yyyy");
			catalogoErrores.add(error);
		}else {
			fecha = celda.getDateCellValue() ;
		}
		return fecha;
	}

	/**
	 * Valida la estructura del fet, si es valida regresa el proveedor al que le corresponde
	 * @param celda
	 * @param catalogoErrores
	 * @param proveedoresService
	 * @return
	 */
	public static Proveedor validaCeldaFET(Cell celda,List<ErroresFormato> catalogoErrores, IProveedoresService proveedoresService){
		Proveedor proveedor = null;
		if (validaciones.validaSINull(celda)) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Folio expediente sin valor");
			error.setDescripcion("El campo C7 viene vacío, favor de indicar el valor en el archivo");
			catalogoErrores.add(error);
		}else if (validaciones.validarCeldaFET(celda)) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Folio expediente sin valor tipo XXX######XX-######");
			error.setDescripcion("La celda C7 de la primera hoja no cumple con el tipo de dato especifico [A-Z]{3}[0-9]{6}[A-Z]{2}-[0-9]{6}");
			catalogoErrores.add(error);
		} else {
			String fet = celda.getStringCellValue();
			proveedor = proveedoresService.getProveedorByFET(fet.trim());

			if (proveedor == null) {
				ErroresFormato error = new ErroresFormato();
				error.setError("El Folio del expediente electrónico (FET) no se encuentra en el catálogo de PST. (Celda C7)");
				error.setDescripcion("No se encontró la FET indicada en el catálogo de PSTs. Validar la FET indicada");
				catalogoErrores.add(error);
			}
		}
		return proveedor;
	}

	public static void validaCeldaNombreProveedor(Cell celda,Proveedor proveedor, List<ErroresFormato> catalogoErrores, IProveedoresService proveedoresService){
		boolean nombreValido = true;
		if (validaciones.validaSINull(celda)) {
			ErroresFormato errorD7 = new ErroresFormato();
			errorD7.setError("El campo 'NOMBRE, DENOMINACIÓN O RAZÓN SOCIAL DEL PROVEEDOR SOLICITANTE' del Proveedor solicitante no contiene información.");
			errorD7.setDescripcion("La celda D7 debe de tener un valor y debe corresponder al FET o FER proporcionado.");
			catalogoErrores.add(errorD7);
			nombreValido = false;
		}else {

			if (validaciones.tieneMinusculas(celda.getStringCellValue())){
				ErroresFormato errorD7 = new ErroresFormato();
				errorD7.setError("El nombre del PST debe estar en mayúsculas.");
				errorD7.setDescripcion("El valor de la celda D7 debe estar todo en mayúsculas.");
				catalogoErrores.add(errorD7);
				nombreValido = false;
			}

			if (validaciones.tieneAcentos(celda.getStringCellValue())){
				ErroresFormato errorD7 = new ErroresFormato();
				errorD7.setError("El nombre del PST contiene acentos");
				errorD7.setDescripcion("El valor de la celda D7 no debe contener acentos.");
				catalogoErrores.add(errorD7);
				nombreValido = false;
			}
			if (nombreValido){
				try{
					Proveedor proveedorName = proveedoresService.getProveedorByNombre(celda.getStringCellValue());
					if (Objects.isNull(proveedorName)){
						ErroresFormato errorD7 = new ErroresFormato();
						errorD7.setError("Nombre del proveedor inexistente");
						errorD7.setDescripcion("No se encontro el nombre del proveedor (celda D7)");
						catalogoErrores.add(errorD7);
					}
				}catch (Exception e){
					ErroresFormato errorD7 = new ErroresFormato();
					errorD7.setError("Nombre del proveedor inexistente");
					errorD7.setDescripcion("No se encontro el nombre del proveedor (celda D7)");
					catalogoErrores.add(errorD7);
				}
			}
		}
	}
	
	public static BigDecimal converTextNumericToBigdecimal(Cell celda) {
		BigDecimal value;

		if (celda.getCellType() == Cell.CELL_TYPE_NUMERIC) {
			value = BigDecimal.valueOf(celda.getNumericCellValue());

		} else {
			value = new BigDecimal(celda.getStringCellValue());
		}
		return new BigDecimal(value.intValue());

	}
}
