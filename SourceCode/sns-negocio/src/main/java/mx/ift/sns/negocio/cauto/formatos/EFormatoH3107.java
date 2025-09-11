package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

import javax.ejb.EJB;
import javax.inject.Inject;
import javax.inject.Named;

import mx.ift.sns.modelo.cauto.SolicitudAutoEntity;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.utils.FuncionesGenerales;
import mx.ift.sns.negocio.utils.TipoFET;
import mx.ift.sns.negocio.utils.UsoFET;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.NumeracionSolicitada;
import mx.ift.sns.modelo.ng.SolicitudAsignacion;
import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoModalidad;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3107 que pertenece a la asignación de numeraciones nacionales
 * 
 * @author Roberto Shirásago Domínguez
 *
 */
@Named
public class EFormatoH3107 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 6014175857427122078L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3107.class);
	
	/** Código del formato de asignación de numeraciones */
	private static final String CODIGO_FORMATO = "H3107";

	/**Ultima fila con datos. 24 datos validos y 2 de titulos**/
	private static final int LAST_ROW_VALID = 26;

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

	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;
	
	@EJB(mappedName = "OrganizacionTerritorialService")
    private IOrganizacionTerritorialService otService;

	@EJB(name = "NumeracionGeograficaService")
    private INumeracionGeograficaService numeracionNacionalService;

	@EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solicitudesService;
	
	/**
	 * Método para procesar el formato
	 * 
	 * @param file: el archivo como tal
	 * @param solicitudObj: Objeto con el registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormato(FileInputStream file, Solicitud solicitudObj, String fileName) throws Exception {
		
		LOGGER.info("Inicio del procesamiento del eFormato "+CODIGO_FORMATO);
		
		List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
        FormatoDTO H3107 = new FormatoDTO();
        H3107.setFormato(CODIGO_FORMATO);
        Workbook archivo = FuncionesGenerales.getWorkBook(file, fileName);
        ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
        Proveedor proveedor = null;
        Sheet primerHoja = null;
        Sheet segundaHoja = null;
        int ultimaFilaConDatos = 0;
		CatalogoCodigosPst catalogoCodigosPst = null;
		boolean idoValido = false;
		boolean idaValido = false;
		CatalogoCodigosPst catalogoCodigosPstConcesionario = null;

        try {
	        //1.- Se valida la infomación que se encuentra en el archivo
	        
	        //************************************************* PRIMERA HOJA *************************************************/
	        /** El nombre de la primera hoja debe de ser eFormato */
	        primerHoja = archivo.getSheetAt(0);
	        if (validaciones.validarValorNombreHoja1(primerHoja) || !(primerHoja.getSheetName().equals("eFormato"))) {
	        	ErroresFormato errorNombreHoja = new ErroresFormato();
	        	errorNombreHoja.setError("Nombre del formato erroneo");
	        	errorNombreHoja.setDescripcion("La primera hoja del archivo tiene un nombre diferente a 'eFormato'");
	            catalogoErrores.add(errorNombreHoja);
	        }
	
	        /** la celda A7 debe de tener un valor numerico **/
	        Cell celdaA7 = primerHoja.getRow(6).getCell(COLUMNA_A);
			boolean folioVEValido = true;
			if (validaciones.validaSINull(celdaA7)){
				ErroresFormato errorA7 = new ErroresFormato();
				errorA7.setError("Campo A7 sin valor");
				errorA7.setDescripcion("El campo A7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorA7);
				folioVEValido = false;
			}else if(validaciones.validarCeldaTipoNumerico(celdaA7)) {
	        	ErroresFormato errorA7 = new ErroresFormato();
	        	errorA7.setError("Folio ventanilla sin valor numérico");
	        	errorA7.setDescripcion("La celda A7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorA7);
				folioVEValido = false;
	        }

			if (folioVEValido){
				// 4.- Se busca la solicitud para saber si se genera un nuevo registro o actualice el que ya existe
				BigDecimal bdFolio = new BigDecimal(celdaA7.getNumericCellValue());
				boolean existSolicitud =  solicitudesService.existSolByFolioVEAndDiferentSolicitud(bdFolio, solicitudObj.getId());
				LOGGER.debug("existSolicitud FolioVE: " + existSolicitud);
				if (existSolicitud) {
					ErroresFormato errorA7 = new ErroresFormato();
					errorA7.setError("El Folio ventanilla ya existe");
					errorA7.setDescripcion(String.format("El folio de ventanilla %s de la hoja %s ya existe en trámite", bdFolio, "eFormato"));
					catalogoErrores.add(errorA7);
				}
			}
	
	        /** la celda B7 debe de tener un valor de tipo fecha **/
	        Cell celdaB7 = primerHoja.getRow(6).getCell(COLUMNA_B);
			if (validaciones.validaSINull(celdaB7)){
				ErroresFormato errorB7 = new ErroresFormato();
				errorB7.setError("Campo B7 sin valor");
				errorB7.setDescripcion("El campo B7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorB7);
			}else  if (validaciones.validarCeldaTipoFecha(celdaB7)) {
	        	ErroresFormato errorB7 = new ErroresFormato();
	        	errorB7.setError("Fecha solicitud sin valor tipo fecha");
	        	errorB7.setDescripcion("La celda B7 de la primera hoja debe tener un valor tipo fecha dd/mm/yyyy");
	            catalogoErrores.add(errorB7);
	        }
	
	        /** la celda C7 debe de tener un formato **/
	        Cell celdaC7 = primerHoja.getRow(6).getCell(COLUMNA_C);
			boolean fetValido = true;
			if (validaciones.validaSINull(celdaC7)) {
				ErroresFormato errorC7 = new ErroresFormato();
				errorC7.setError("Campo C7 sin valor");
				errorC7.setDescripcion("El campo C7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorC7);
				fetValido = false;
			}else  if (validaciones.validarCeldaFET(celdaC7)) {
	        	ErroresFormato errorC7 = new ErroresFormato();
	        	errorC7.setError("Folio expediente sin valor tipo XXX######XX-######");
	        	errorC7.setDescripcion("La celda C7 de la primera hoja no cumple con el tipo de dato especifico [A-Z]{3}[0-9]{6}[A-Z]{2}-[0-9]{6}");
	            catalogoErrores.add(errorC7);
				fetValido = false;
	        }else {
				proveedor = proveedoresService.getProveedorByFET(celdaC7.getStringCellValue());
				if (proveedor == null) {
					ErroresFormato errorProveedor = new ErroresFormato();
					errorProveedor.setError("El Folio del expediente electrónico (FET) no se encuentra en el catálogo de PST. (Celda C7)");
					errorProveedor.setDescripcion("No se encontró la FET indicada en el catálogo de PSTs. Validar la FET indicada");
					catalogoErrores.add(errorProveedor);
					H3107.setErrores(catalogoErrores);
					archivo.close();
					return H3107;
				}
			}
	
	        /** la celda D7 NOMBRE DE PST debe estan en la base de datos **/
	        Cell celdaD7 = primerHoja.getRow(6).getCell(COLUMNA_D);
			boolean	nombreValido = true;
			if (validaciones.validaSINull(celdaD7)) {
				ErroresFormato errorD7 = new ErroresFormato();
				errorD7.setError("El campo 'NOMBRE, DENOMINACIÓN O RAZÓN SOCIAL DEL PROVEEDOR SOLICITANTE' del Proveedor solicitante no contiene información.");
				errorD7.setDescripcion("La celda D7 debe de tener un valor y debe corresponder al FET o FER proporcionado.");
				catalogoErrores.add(errorD7);
				nombreValido = false;
			}else {
				if (!validaciones.validaCeldaNombreProveedor(celdaD7)) {
					ErroresFormato errorD7 = new ErroresFormato();
					errorD7.setError("Nombre del proveedor inexistente");
					errorD7.setDescripcion("No se encontro el nombre del proveedor (celda D7)");
					catalogoErrores.add(errorD7);
					nombreValido = false;
				}

				if (validaciones.tieneMinusculas(celdaD7.getStringCellValue())){
					ErroresFormato errorD7 = new ErroresFormato();
					errorD7.setError("El nombre del PST debe estar en mayúsculas.");
					errorD7.setDescripcion("El valor de la celda D7 debe estar todo en mayúsculas.");
					catalogoErrores.add(errorD7);
					nombreValido = false;
				}

				if (validaciones.tieneAcentos(celdaD7.getStringCellValue())){
					ErroresFormato errorD7 = new ErroresFormato();
					errorD7.setError("El nombre del PST contiene acentos");
					errorD7.setDescripcion("El valor de la celda D7 no debe contener acentos.");
					catalogoErrores.add(errorD7);
					nombreValido = false;
				}
			}
	
	        /** validaciones para la celda E7, F7, G7 y H7 **/
			setStringTypeCell(primerHoja.getRow(6).getCell(COLUMNA_E));
			setStringTypeCell(primerHoja.getRow(6).getCell(COLUMNA_F));
			setStringTypeCell(primerHoja.getRow(6).getCell(COLUMNA_G));
			setStringTypeCell(primerHoja.getRow(6).getCell(COLUMNA_H));
	        Cell celdaE7 = primerHoja.getRow(6).getCell(COLUMNA_E);
	        Cell celdaF7 = primerHoja.getRow(6).getCell(COLUMNA_F);
			Cell celdaG7 = primerHoja.getRow(6).getCell(COLUMNA_G);
			Cell celdaH7 = primerHoja.getRow(6).getCell(COLUMNA_H);


			boolean idoIddConcecionarioRedValido = true;

			if (validaciones.validaSINull(celdaE7) && validaciones.validaSINull(celdaG7)){
				ErroresFormato errorG7 = new ErroresFormato();
				errorG7.setError("No se ingresó 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT', ni 'IDA' de 'TIPO DE PST COMERCIALIZADORA O CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL'.");
				errorG7.setDescripcion("Verifique que de las celdas E7 y G7 solo una tenga valor.");
				catalogoErrores.add(errorG7);
			}
			if (validaciones.validaSINull(celdaG7) && !validaciones.validaSINull(celdaH7)){
				ErroresFormato errorH7 = new ErroresFormato();
				errorH7.setError("Se ingreso '(IDO/IDD)-CONCESIONARIO DE RED' y no se tiene valor para 'IDA'.");
				errorH7.setDescripcion("Favor de ingresar ambos valores de las celdas G7 y H7 o ninguno según corresponda al tipo de concesionario.");
				catalogoErrores.add(errorH7);
			}
			if (!validaciones.validaSINull(celdaE7)){
				idoValido = true;
				/** la celda E7 debe de tener un valor de tipo NUMERICO **/
				if (!validaciones.validaFormatoNumericoConCeros(celdaE7, NUMERO_CEROS_IDD)) {
					ErroresFormato errorE7 = new ErroresFormato();
					errorE7.setError("IDO sin valor numérico");
					errorE7.setDescripcion("La celda E7 de la primera hoja debe tener un valor numérico");
					catalogoErrores.add(errorE7);
					idoValido = false;
				}
				/** la celda F7 debe de tener un valor y debe ser de tipo NUMERICO **/
				if (validaciones.validaSINull(celdaF7)) {
					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("Falta el 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT' para el 'CONCESIONARIO DE RED (IDO/IDD)'.");
					errorF7.setDescripcion("El valor de la celda F7 viene en blanco. Favor de ingresar el Concesionario de uso comercial.");
					catalogoErrores.add(errorF7);
					idoIddConcecionarioRedValido = false;
				} else {
					if (!validaciones.validaFormatoNumericoConCeros(celdaF7, NUMERO_CEROS_IDD)) {
						ErroresFormato errorF7 = new ErroresFormato();
						errorF7.setError("Concesionario de red (IDO) sin valor numérico");
						errorF7.setDescripcion("La celda F7 de la primera hoja debe tener un valor numérico");
						catalogoErrores.add(errorF7);
						idoIddConcecionarioRedValido = false;
					}
				}

				if (idoIddConcecionarioRedValido){
					BigDecimal idoConcecionario = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());
					//validar si se encuentra en BD
					catalogoCodigosPstConcesionario = proveedoresService.findCodigoPstByCodigo(idoConcecionario);
					if (Objects.isNull(catalogoCodigosPstConcesionario)){
						ErroresFormato errorE7 = new ErroresFormato();
						errorE7.setError("El PST del campo F7 es invalido.");
						errorE7.setDescripcion("Indicar un PST valido para el campo F7.");
						catalogoErrores.add(errorE7);
						idoIddConcecionarioRedValido = false;
					}
				}

				/** Si la celda E7 contine dato las celdas G7 y H7 deben de estar vacias */
				if (!validaciones.validaSINull(celdaG7) || !validaciones.validaSINull(celdaH7)) {
					ErroresFormato errorE7 = new ErroresFormato();
					errorE7.setError("Se ingreso 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT', por lo que no se debe ingresar 'IDA' de 'TIPO DE PST COMERCIALIZADORA O CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL'");
					errorE7.setDescripcion("No se deben ingresar valores para ambos tipos de concesionarios. Verifique que de las celdas E7 y G7 solo una tenga valor.");
					catalogoErrores.add(errorE7);
				}
			} else  if (!validaciones.validaSINull(celdaG7)) {
				idaValido = true;
				/** La celda G7 debe de tener un valor de tipo NUMERICO **/
				if (!validaciones.validaFormatoNumericoConCeros(celdaG7, NUMERO_CEROS_IDD)) {
					ErroresFormato errorG7 = new ErroresFormato();
					errorG7.setError("IDA sin valor numérico");
					errorG7.setDescripcion("La celda G7 de la primera hoja debe tener un valor numérico");
					catalogoErrores.add(errorG7);
					idaValido = false;
				}


				/**La celda H7 debe de tener un valor de tipo NUMERICO **/
				if (validaciones.validaSINull(celdaH7)) {
					ErroresFormato errorH7 = new ErroresFormato();
					errorH7.setError("Se ingreso valor para 'IDA' y no se tiene valor para '(IDO/IDD)-CONCESIONARIO DE RED'");
					errorH7.setDescripcion("Favor de ingresar ambos valores de las celdas G7 y H7 o ninguno según corresponda al tipo de concesionario.");
					catalogoErrores.add(errorH7);
					idoIddConcecionarioRedValido = false;
				}

				if (!validaciones.validaFormatoNumericoConCeros(celdaH7, NUMERO_CEROS_IDD)) {
					ErroresFormato errorH7 = new ErroresFormato();
					errorH7.setError("'(IDO/IDD)-CONCESIONARIO DE RED' sin valor numérico");
					errorH7.setDescripcion("La celda H7 de la primera hoja debe tener un valor numérico");
					catalogoErrores.add(errorH7);
					idoIddConcecionarioRedValido = false;
				}

				if (idoIddConcecionarioRedValido){
					//validar si es valido
					BigDecimal idoConcecionario = FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
					catalogoCodigosPstConcesionario = proveedoresService.findCodigoPstByCodigo(idoConcecionario);
					if (Objects.isNull(catalogoCodigosPstConcesionario)){
						ErroresFormato errorG7 = new ErroresFormato();
						errorG7.setError("El PST del campo G7 es invalido.");
						errorG7.setDescripcion("Indicar un PST valido para el campo G7.");
						catalogoErrores.add(errorG7);
						idoIddConcecionarioRedValido = false;
					}
				}

				/** Si la celda G7 contine dato las celdas E7 y F7 debe estar vacia */
				if (!validaciones.validaSINull(celdaE7) || !validaciones.validaSINull(celdaF7)) {
					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("IDA y Concesionario en red deben ir vacíos");
					errorF7.setDescripcion("Las celdas E7 y F7 de la primera hoja no deben tener valores debido a que las celdas G7 y H7 ya los tienen");
					catalogoErrores.add(errorF7);
				}
			}


			if(fetValido && (idoValido || idaValido)){

				BigDecimal codigo = (idoValido ? FuncionesGenerales.convertStringToDouble(celdaE7.getStringCellValue()):FuncionesGenerales.convertStringToDouble(celdaG7.getStringCellValue()));
				Integer tipoCodigo = (idoValido ? CatalogoTipoCodigo.IDO_ID : CatalogoTipoCodigo.IDA_ID);
				catalogoCodigosPst = proveedoresService.findCatalogoCodPstByFetAndCodigo(celdaC7.getStringCellValue(), codigo.intValue(), tipoCodigo);

				if (idoValido && Objects.isNull(catalogoCodigosPst)) {
						ErroresFormato errorProveedor = new ErroresFormato();
						errorProveedor.setError("El 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT' no está relacionado con el FET o FER de la solicitud.");
						errorProveedor.setDescripcion("El campo IDO de la celda E7 no corresponde al FET solicitante.");
						catalogoErrores.add(errorProveedor);
						idoValido = false;
				} else if (idaValido && Objects.isNull(catalogoCodigosPst)) {
						ErroresFormato errorProveedor = new ErroresFormato();
						errorProveedor.setError("El “IDA” de “COMERCIALIZADORA O CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL” no está relacionado con el FET o FER de la solicitud.");
						errorProveedor.setDescripcion("El campo IDA de la celda G7 no corresponde al FET solicitante.");
						catalogoErrores.add(errorProveedor);
						idaValido = false;
				}
				if ((idaValido || idoValido) && Objects.nonNull(catalogoCodigosPst)) {
					proveedor = catalogoCodigosPst.getPst();
				}

			}
			if (idoValido && idoIddConcecionarioRedValido) {
				BigDecimal idoValue = FuncionesGenerales.convertStringToDouble(celdaE7.getStringCellValue());
				BigDecimal idoConcecionarioValue = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());
				if (Objects.isNull(catalogoCodigosPst.getUso()) || Objects.isNull(catalogoCodigosPst.getTipo())
						|| !Objects.equals(idoValue, idoConcecionarioValue)){
					boolean existeConvenio = proveedoresService.validaConvenioPstAndConcesionario(idoConcecionarioValue, proveedor);
					if (!existeConvenio){
						ErroresFormato errorF7 = new ErroresFormato();
						errorF7.setError("No existe convenio entre el 'IDO' y 'CONCESIONARIO DE RED (IDO/IDD)', favor revisar los convenios existentes.");
						errorF7.setDescripcion("No existe convenio entre los valores de la celda E7 y F7, registrar el convenio o indicar los PSTs que tengan convenio.");
						catalogoErrores.add(errorF7);
					}
				}
			} else if (idaValido && idoIddConcecionarioRedValido){
				BigDecimal idaValue = FuncionesGenerales.convertStringToDouble(celdaG7.getStringCellValue());
				BigDecimal idaConcecionarioValue = FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
				//validar el convenio
				if (Objects.equals ( idaValue,idaConcecionarioValue)){
					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("El 'IDA' de 'CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL' es el mismo que el '(IDO/IDD)-CONCESIONARIO DE RED'.");
					errorF7.setDescripcion("El valor de las celdas G7 y H7 debe ser diferente.");
					catalogoErrores.add(errorF7);
				}else {
					if (Objects.isNull(catalogoCodigosPst.getUso()) || Objects.isNull(catalogoCodigosPst.getTipo())){
						boolean existeCOnvenio = proveedoresService.validaConvenioPstAndConcesionario(idaConcecionarioValue, proveedor);
						if (!existeCOnvenio){
							ErroresFormato errorF7 = new ErroresFormato();
							errorF7.setError("El 'IDO' de 'TIPO DE PST COMERCIALIZADORA O CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL' no tiene convenio con el '(IDO/IDD)-CONCESIONARIO DE RED'.");
							errorF7.setDescripcion("No existe convenio entre los valores de las celdas G7 y H7. Favor de validar existencia del convenio.");
							catalogoErrores.add(errorF7);
						}
					}
				}
	        }



	        //************************************************* SEGUNDA HOJA *************************************************/
	        segundaHoja = archivo.getSheetAt(1);
			List<String> listValues = new ArrayList<>();
			boolean filaVaciaEncontrada = false;
	        for (int i = 2; i <= segundaHoja.getLastRowNum(); i++) {
				if (i == LAST_ROW_VALID+1){
					break;
				}
	            Row fila = segundaHoja.getRow(i);

				boolean celdaANotNull = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_A)));
				boolean celdaBNotNull = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_B)));
				boolean celdaCNotNull = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_C)));
				boolean celdaDNotNull = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_D)));

				if(!celdaBNotNull && !celdaCNotNull && !celdaDNotNull){
					filaVaciaEncontrada = true;
				}

				if (!celdaANotNull && !filaVaciaEncontrada){
					ErroresFormato error = new ErroresFormato();
					error.setError(String.format("Campo A%d sin valor", i+1) );
					error.setDescripcion(String.format("El campo A%d viene vacío, favor de indicar el valor en el archivo", i+1));
					catalogoErrores.add(error);
				}
				if (!celdaBNotNull && !filaVaciaEncontrada){
					ErroresFormato error = new ErroresFormato();
					error.setError(String.format("Campo B%d sin valor", i+1) );
					error.setDescripcion(String.format("El campo B%d viene vacío, favor de indicar el valor en el archivo", i+1));
					catalogoErrores.add(error);
				}
				if (!celdaCNotNull && !filaVaciaEncontrada){
					ErroresFormato error = new ErroresFormato();
					error.setError(String.format("Campo C%d sin valor", i+1) );
					error.setDescripcion(String.format("El campo C%d viene vacío, favor de indicar el valor en el archivo", i+1));
					catalogoErrores.add(error);
				}
				if (!celdaDNotNull && !filaVaciaEncontrada){
					ErroresFormato error = new ErroresFormato();
					error.setError(String.format("Campo D%d sin valor", i+1) );
					error.setDescripcion(String.format("El campo D%d viene vacío, favor de indicar el valor en el archivo", i+1));
					catalogoErrores.add(error);
				}
				if(filaVaciaEncontrada && (celdaBNotNull || celdaCNotNull || celdaDNotNull)){
					ErroresFormato error = new ErroresFormato();
					error.setError("La línea en blanco se considera como el final de los datos, por lo que no se permiten datos posteriores a una línea en blanco.");
					error.setDescripcion("Verifique que no existan líneas en blanco en medio de los datos de la solicitud de numeración.");
					catalogoErrores.add(error);
					break;
				} else if (!filaVaciaEncontrada){
					if (celdaANotNull) {
						//validaciones para la columna A
						Cell celdaAx = fila.getCell(COLUMNA_A);
						try {
							if (validaciones.validarCeldaTipoNumerico(celdaAx)) {
								ErroresFormato errorA = new ErroresFormato();
								errorA.setError(String.format("Identificador sin valor numérico", (i+1)));
								errorA.setDescripcion("La celda A" + (i + 1) + " de la segunda hoja debe de ser numérico");
								catalogoErrores.add(errorA);
							} else {
								/** debe ser consecutivo */
								if (celdaAx.getNumericCellValue() != (i - 1)) {
									ErroresFormato errorA = new ErroresFormato();
									errorA.setError(String.format("La celda A%s no contiene el consecutivo correspondiente.", (i+1)));
									errorA.setDescripcion("Ingrese el valor consecutivo que corresponde a la línea");
									catalogoErrores.add(errorA);

								}
							}

						} catch (Exception e) {
							LOGGER.error("ERROR al procesar el formato " + CODIGO_FORMATO +
									" (ASIGNACION DE NUMERACIONES) en la segunda hoja para la columna B (ZONA) de la fila: " + i);
						}
					}

					boolean celdaBValida = true;
					boolean celdaCValida = true;
					if (celdaBNotNull) {
						//Validamos la informacion de la segunda columna (B) donde se encuentra la ZONA
						/** la celda B# debe de tener un valor de tipo NUMERICO **/
						Cell celdaBx = fila.getCell(COLUMNA_B);
						try {

							if (validaciones.validarCeldaTipoNumerico(celdaBx)) {
								ErroresFormato errorB = new ErroresFormato();
								errorB.setError("Zona sin valor numérico");
								errorB.setDescripcion("La celda B" + (i + 1) + " de la segunda hoja debe de ser numérico");
								catalogoErrores.add(errorB);
								celdaBValida = false;
							} else {
								/** la celda B# debe de tener un valor de entre el 2 y el 9 */
								if (validaciones.validarValorEntre2y9(celdaBx)) {
									ErroresFormato errorB = new ErroresFormato();
									errorB.setError("Zona sin valor entre 2 y 9");
									errorB.setDescripcion("La celda B" + (i + 1) + " de la segunda hoja debe tener un valor del 2 al 9");
									catalogoErrores.add(errorB);
									celdaBValida = false;
								}
							}

						} catch (Exception e) {
							LOGGER.error("ERROR al procesar el formato " + CODIGO_FORMATO +
									" (ASIGNACION DE NUMERACIONES) en la segunda hoja para la columna B (ZONA) de la fila: " + i);
						}
					}

					if (celdaCNotNull) {
						//Validamos la informacion de la segunda columna (C) donde se encuentra la MODALIDAD
						Cell celdaCx = fila.getCell(COLUMNA_C);
						try {

							/** la celda C# debe de tener un valor de tipo NUMERICO **/
							if (validaciones.validarCeldaTipoNumerico(celdaCx)) {
								ErroresFormato errorC = new ErroresFormato();
								errorC.setError("Modalidad sin valor numérico");
								errorC.setDescripcion("La celda C" + (i + 1) + " de la segunda hoja debe de ser numérico");
								catalogoErrores.add(errorC);
								celdaCValida = false;
							} else if (validaciones.validarValorEntre1y3(celdaCx)) {
								/** la celda C# debe de tener un valor de entre el 1 y el 3 */
									ErroresFormato errorC = new ErroresFormato();
									errorC.setError("Modalidad sin valor entre 1 y 3");
									errorC.setDescripcion("El campo C" + (i + 1) + " de la hoja 2 debe tener un valor del 1 al 3");
									catalogoErrores.add(errorC);
									celdaCValida = false;

							}else {
								/** Validar que el pst tenga permitido la modalidad*/
								BigDecimal fijo = BigDecimal.ONE;
								BigDecimal movilCpp = new BigDecimal(2);
								BigDecimal movilMpp = new BigDecimal(3);
								Double valueC = fila.getCell(COLUMNA_C).getNumericCellValue();
								if ((proveedor.getTipoRed().getCdg().equals(TipoRed.FIJA) && !valueC.equals(fijo.doubleValue()))
								|| (proveedor.getTipoRed().getCdg().equals(TipoRed.MOVIL) && !(valueC.equals(movilCpp.doubleValue()) ||
										valueC.equals(movilMpp.doubleValue())))){
									ErroresFormato errorC = new ErroresFormato();
									errorC.setError("El tipo de modalidad permitido para el PST no corresponde a la modalidad indicada en el archivo.");
									errorC.setDescripcion(String.format("La celda C%d de la segunda hoja debe tener una modalidad permitida para el PST.", (i+1)));
									catalogoErrores.add(errorC);
									celdaCValida = false;
								}
							}
						} catch (Exception e) {
							LOGGER.error("ERROR al procesar el formato " + CODIGO_FORMATO +
									" (ASIGNACION DE NUMERACIONES) en la segunda hoja para la columna C (TOTAL DE NUMERACIONES) de la fila: " + i);
						}
					}
					if (celdaBNotNull && celdaCNotNull && celdaBValida && celdaCValida){
						Double valueB =fila.getCell(COLUMNA_B).getNumericCellValue();
						Double valueC = fila.getCell(COLUMNA_C).getNumericCellValue();
						listValues.add(valueB.intValue()+""+valueC.intValue());
					}
					if (celdaDNotNull){
						//Validamos la informacion de la segunda columna (D) donde se encuentra la TOTAL DE NUMERACIONES
						/** la celda D# debe de tener un valor de tipo NUMERICO **/
						Cell celdaDx = fila.getCell(COLUMNA_D);
						try {

							if (validaciones.validarCeldaTipoNumerico(celdaDx)) {
								ErroresFormato errorD = new ErroresFormato();
								errorD.setError("Total numeración sin valor múltiplo de 1000");
								errorD.setDescripcion("El campo D"+(i+1)+" de la hoja 2 debe de ser un numero múltiplo de 1000");
								catalogoErrores.add(errorD);
							}
							if (celdaDx.getNumericCellValue() == 0) {
								ErroresFormato errorD = new ErroresFormato();
								errorD.setError("Total numeración sin valor múltiplo de 1000");
								errorD.setDescripcion("El campo D"+(i+1)+" de la hoja 2 debe de ser un numero múltiplo de 1000");
								catalogoErrores.add(errorD);
							}
							if (validaciones.validarValorMultiploMil(celdaDx)) {
								ErroresFormato errorD = new ErroresFormato();
								errorD.setError("Total numeración sin valor múltiplo de 1000");
								errorD.setDescripcion("El campo D"+(i+1)+" de la hoja 2 debe de ser un numero múltiplo de 1000");
								catalogoErrores.add(errorD);
							}

						} catch (Exception e) {
							LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+
									" (ASIGNACION DE NUMERACIONES) en la segunda hoja para la columna D (TOTAL DE NUMERACIONES) de la fila: " + i);
						}
					}

					ultimaFilaConDatos = i;
				}

			}
			//validar si hay alguna conbinacion repedita
			if (validaciones.tieneDuplicados(listValues)){
				ErroresFormato errorD = new ErroresFormato();
				errorD.setError("Se encontró una modalidad repetida para una zona.");
				errorD.setDescripcion("Se repite una modalidad para una zona, favor de eliminar el registro duplicado.");
				catalogoErrores.add(errorD);
			}
        
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (ASIGNACION DE NUMERACIONES) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
			errorE.setDescripcion("Ocurrió un error inesperado en la lectura y validación del archivo por parte del CRON.");
            catalogoErrores.add(errorE);
            H3107.setErrores(catalogoErrores);
            archivo.close();

        	return H3107;
        }
	        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());
        
        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {
        	
        	archivo.close();
        	H3107.setErrores(catalogoErrores);
        	
        	return H3107;
        }
        
        //3.- Se hace la insercion de datos
        try {
            
            //ID_TRAMITE CONTROL - la celda A7 se almacena en tabla sol_solcitud campo ID_TRAMITE_CONTROL
			solicitudObj.setIdTramiteControl(new BigDecimal((int) primerHoja.getRow(6).getCell(COLUMNA_A).getNumericCellValue()));
            
            
            //ID_PST_SOLICITANTE la celda D7 se busca el ID y se almacena en tabla sol_solcitud campo ID_PST_SOLICITANTE
			solicitudObj.setProveedorSolicitante(proveedor);

            //REPRESENTANTE LEGAL
            List<Contacto> representanteLegal = proveedoresService.getRepresentantesLegales("RL", proveedor.getId());
            Contacto representante = (representanteLegal.isEmpty()?null : representanteLegal.get(0));
			solicitudObj.setRepresentanteLegal(representante);
            
            //FET la celda C7 se almacena en tabla sol_solcitud campo FET
			solicitudObj.setFET(primerHoja.getRow(6).getCell(COLUMNA_C).toString());
            
            
            //IDO_PNN && IDA_PNN && CONCESIONARIO DE RED
            BigDecimal idoPnn = BigDecimal.ZERO;
			BigDecimal idaPnn = BigDecimal.ZERO;
			Proveedor concesionarioRed = null;
            if (idoValido) {

            	Cell celdaE7 = primerHoja.getRow(6).getCell(COLUMNA_E);
    	        Cell celdaF7 = primerHoja.getRow(6).getCell(COLUMNA_F);
				BigDecimal ido = FuncionesGenerales.convertStringToDouble(celdaE7.getStringCellValue());
            	BigDecimal concensionarioRed = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());

            	//Validamos si lo valores son iguales o si son diferentes para saber que setear
            	if (ido.equals(concensionarioRed)) {
            		idoPnn = ido;
            		idaPnn = ido;
					concesionarioRed = null;
            	} else {
            		
            		idoPnn = concensionarioRed;
            		idaPnn = ido;
					concesionarioRed = catalogoCodigosPstConcesionario.getPst();
            	}
            	
            } else if (idaValido) {
				Cell celdaG7 = primerHoja.getRow(6).getCell(COLUMNA_G);
				Cell celdaH7 = primerHoja.getRow(6).getCell(COLUMNA_H);
				BigDecimal ida = FuncionesGenerales.convertStringToDouble(celdaG7.getStringCellValue());
            	BigDecimal concensionarioRed =FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
            	
            	//NOTA: Los valores siempre van a ser diferentes
            	idoPnn = concensionarioRed;
            	idaPnn = ida;
				concesionarioRed = catalogoCodigosPstConcesionario.getPst();
            }

			//Eliminamos las numeracionesSolicitadas previas si tubiera
			if (Objects.nonNull(solicitudObj.getId())){
				this.numeracionNacionalService.deleteNumeracionSolicitadaByIdSolicitud(solicitudObj.getId());
			}
			//recorreremos las nuevas numeraciones solicitadas
            for (int i = 2; i <= ultimaFilaConDatos; i++) {
            	
            	Row fila = segundaHoja.getRow(i);
            	NumeracionSolicitada ng = new NumeracionSolicitada();
            	
            	//IDO_PNN && IDA_PNN && CONCESIONARIO DE RED
            	ng.setIdoPnn(idoPnn);
        		ng.setIdaPnn(idaPnn);
        		ng.setConcesionario(concesionarioRed);
            	
            	//ZONA - columna (B)
                Cell celdaBx = fila.getCell(COLUMNA_B);
            	Region regionNum = new Region();
                regionNum = otService.getRegionById(BigDecimal.valueOf(celdaBx.getNumericCellValue()));
                ng.setIdRegion(regionNum);

                //TIPO MODALIDAD - columna (C)
                Cell celdaCx = fila.getCell(COLUMNA_C);
                if ((int) celdaCx.getNumericCellValue() == 1) {
                    ng.setTipoModalidad(null);
                    TipoRed tipoRed = new TipoRed();
                    tipoRed.setCdg(TipoRed.FIJA);
                    tipoRed.setDescripcion(TipoRed.FIJA_DESC);
                    ng.setTipoRed(tipoRed);
                } else if ((int) celdaCx.getNumericCellValue() == 2) {
                    TipoModalidad tipoModalidad = proveedoresService.getTipoModalidadById("CPP");
                    ng.setTipoModalidad(tipoModalidad);
                    TipoRed tipoRed = new TipoRed();
                    tipoRed.setCdg(TipoRed.MOVIL);
                    tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
                    ng.setTipoRed(tipoRed);
                } else if ((int) celdaCx.getNumericCellValue() == 3) {
                    TipoModalidad tipoModalidad = proveedoresService.getTipoModalidadById("MPP");
                    ng.setTipoModalidad(tipoModalidad);
                    TipoRed tipoRed = new TipoRed();
                    tipoRed.setCdg(TipoRed.MOVIL);
                    tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
                    ng.setTipoRed(tipoRed);
                }
                
                //NUMERACION SOLICITADA - columna (D)
                Cell celdaDx = fila.getCell(COLUMNA_D);
                ng.setCantSolicitada(BigDecimal.valueOf(celdaDx.getNumericCellValue()));
                
                //SOLICITUD
                ng.setSolicitudAsignacion((SolicitudAsignacion) solicitudObj);
				//SALVAMOS LA INFORMACION
                numeracionNacionalService.saveOrUpdateNumeracionSolicitada(ng);
            }
            
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (ASIGNACION DE NUMERACIONES) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);
        	
        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
			errorE.setDescripcion("Ocurrió un error inesperado en la lectura y validación del archivo por parte del CRON.");
            catalogoErrores.add(errorE);
            H3107.setErrores(catalogoErrores);
            archivo.close();

            return H3107;
        }

        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);

        return H3107;
	}

	private void setStringTypeCell(Cell celda){
		if (Objects.nonNull(celda)){
			celda.setCellType(Cell.CELL_TYPE_STRING);
		}
	}
}