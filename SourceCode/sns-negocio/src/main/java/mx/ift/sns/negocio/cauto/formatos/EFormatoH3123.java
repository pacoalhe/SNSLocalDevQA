package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.ejb.EJB;
import javax.inject.Named;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.SolicitudAsignacionMNC;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.negocio.cauto.UserErrorManager;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.mnc.ICodigoMNCFacade;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.utils.ValidaGeneralHelper;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3123 que pertenece a la ASIGNACIÓN de codigos de red móvil (MNC)
 * 
 * @author Roberto Shirásago Domínguez
 *
 */
@Named
public class EFormatoH3123 implements Serializable {


	/** Número serializable de la clase */
	private static final long serialVersionUID = -8744515631606210697L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3130.class);
	
	
	// Variables para manejo de errores
	List<ErroresFormato> catalogoErrores;
	UserErrorManager msjsError = new UserErrorManager();
	
	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;
	

	/** Código del formato de asignación de MNC */
	private static final String CODIGO_FORMATO = "H3123";
	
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
	private static final int COLUMNA_M = 12;
	private static final int COLUMNA_N = 13;
	private static final int COLUMNA_O = 14;
	private static final int COLUMNA_Q = 16;
	private static final int COLUMNA_R = 17;
	
	/** Posiciones de las filas*/
	private static final int FILA_CON_DATOS_7 = 6;
	
	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;

	/** Servicio de CPSN. */
    @EJB(mappedName = "CodigoMNCFacade")
    private ICodigoMNCFacade mncFacade;
	
	/**
	 * Método para procesar el formato
	 * 
	 * @param file: el archivo como tal
	 * @param cargaAutoEntity: identificador del registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormato(FileInputStream file, CargaAutoEntity cargaAutoEntity) throws Exception {
		
		LOGGER.info("Inicio del procesamiento del eFormato "+CODIGO_FORMATO);
		
		catalogoErrores = null;
		catalogoErrores = new ArrayList<ErroresFormato>();
		
		List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
		ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
        Workbook archivo = new XSSFWorkbook(file);
        Proveedor proveedor = null;
        Sheet primerHoja = null;
        FormatoDTO H3123 = new FormatoDTO();
        String fet = null;
        H3123.setFormato(CODIGO_FORMATO);

        try {

	        //1.- Se valida la infomación que se encuentra en el archivo
	        
	        //************************************************* PRIMERA HOJA *************************************************/
	        /** El nombre de la primera hoja debe de ser eFormato */        	
        	LOGGER.info("LOGGER ----> Inicio del procesamiento del eFormato l nombre de la primera hoja debe de ser eFormato ");
        	
	        primerHoja = archivo.getSheetAt(0);
	        if (validaciones.validarValorNombreHoja1(primerHoja) || !(primerHoja.getSheetName().equals("eFormato"))) {
	        	ErroresFormato errorNombreHoja = new ErroresFormato();
	        	errorNombreHoja.setError("Nombre del formato erroneo");
	        	errorNombreHoja.setDescripcion("La primera hoja del archivo tiene un nombre diferente a 'eFormato'");
	            catalogoErrores.add(errorNombreHoja);
	        }
        	
	        /** la celda A7 no debe estar vacio o en blanco **/
	        Cell celdaA7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_A);
	        ErroresFormato errorA7 = null;
	        if (validaciones.validaSINull(celdaA7)) {
	        	errorA7 = new ErroresFormato();
	        	errorA7.setError("Folio ventanilla sin valor");
	        	errorA7.setDescripcion("El campo A7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorA7);
	        }else if (validaciones.validarCeldaTipoNumerico(celdaA7)) {/** la celda A7 debe de tener un valor numerico **/
	        	errorA7 = new ErroresFormato();
	        	errorA7.setError("Folio ventanilla sin valor numérico");
	        	errorA7.setDescripcion("La celda A7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorA7);
	        }

	        /** la celda B7 no debe estar vacio o en blanco **/
	        Cell celdaB7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_B);
	        ErroresFormato errorB7 = null;
	        if (validaciones.validaSINull(celdaB7)) {
	        	errorB7 = new ErroresFormato();
	        	errorB7.setError("Fecha solicitud sin valor");
	        	errorB7.setDescripcion("El campo B7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorB7);
	        
	        }else if (validaciones.validarCeldaTipoFecha(celdaB7)) { /** la celda B7 debe de tener un valor de tipo fecha **/
	        	errorB7 = new ErroresFormato();
	        	errorB7.setError("Fecha solicitud sin valor tipo fecha");
	        	errorB7.setDescripcion("La celda B7 de la primera hoja debe tener un valor tipo fecha dd/mm/yyyy");
	            catalogoErrores.add(errorB7);
	        }
	        
	        /** la celda C7 debe de tener un valor de tipo FORMATO **/
	      //Celda C
			proveedor = ValidaGeneralHelper.validaCeldaFET(primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_C), catalogoErrores, proveedoresService);
			if (Objects.nonNull(proveedor)){
				fet = proveedor.getFet();
			}
	        
	        /** la celda D7 debe estan en la base de datos **/
	        Cell celdaD7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_D);
	        ErroresFormato errorD7 = null;
	        if (validaciones.validaSINull(celdaD7)) {
	        	errorD7 = new ErroresFormato();
	        	errorD7.setError("Campo D7 sin valor");
	        	errorD7.setDescripcion("El campo D7 viene vacío, favor de indicar el valor en el archivo");
	            catalogoErrores.add(errorD7);
	            
	        }else{
	        	
	        	ValidaGeneralHelper.validaCeldaNombreProveedor(primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_D), proveedor, catalogoErrores, proveedoresService);

			}
	        
	        /** la celda E7 debe de tener un valor numerico **/
	        Cell celdaE7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_E);
	        ErroresFormato errorE7 = null;
	        if (validaciones.validaSINull(celdaE7)) {
	        	errorE7 = new ErroresFormato();
	        	errorE7.setError("Código IDO o IDA del proveedor solicitante sin valor");
	        	errorE7.setDescripcion("El campo E7 viene vacío, favor de indicar el valor en el archivo");
	            catalogoErrores.add(errorE7);
	            
	        } else if (!validaciones.validaFormatoNumericoConCeros(celdaE7,3)) {
	            errorE7 = new ErroresFormato();
	            errorE7.setError("Código IDO o IDA del proveedor solicitante sin valor numérico");
	            errorE7.setDescripcion("La celda E7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorE7);
			}else{
				BigDecimal codigo= ValidaGeneralHelper.converTextNumericToBigdecimal(celdaE7);
				CatalogoCodigosPst codigoBuscado = asigacionesService.getCodigoByFETAndCodigo(fet ,codigo);
				if (Objects.isNull(codigoBuscado)) {
					errorE7 = new ErroresFormato();
		            errorE7.setError("El 'IDO o IDA' del 'PROVEEDOR SOLICITANTE' no está relacionado con el FET o FER de la solicitud.");
		            errorE7.setDescripcion("El campo IDO de la celda E7 no corresponde al FET solicitante");
		            catalogoErrores.add(errorE7);
				} else {
					proveedor = codigoBuscado.getPst();
				}
			}
	        	        
	        /** La celda F7 debe tener un valor SI/NO **/
	        Cell celdaF7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_F);
	        ErroresFormato errorF7 = null;
	        if (validaciones.validaSINull(celdaF7)) {
	        	errorE7 = new ErroresFormato();
	        	errorE7.setError("Campo F7 sin valor");
	        	errorE7.setDescripcion("El campo F7 viene vacío, favor de indicar el valor en el archivo");
	            catalogoErrores.add(errorE7);
	            
	        }else if (!celdaF7.getStringCellValue().trim().equalsIgnoreCase("SI") && !celdaF7.getStringCellValue().trim().equalsIgnoreCase("NO")) {
	        	errorF7 = new ErroresFormato();
	        	errorF7.setError("Celda con valor diferente de 'SI' o 'NO'");	        	
	        	errorF7.setDescripcion("La celda F7 de la primera hoja tiene el valor diferente de 'SI' o 'NO' es necesario que se capture este valor para poder continuar");
	            catalogoErrores.add(errorF7);
	            archivo.close();
				H3123.setErrores(catalogoErrores);
	        	return H3123;

	        } else if (celdaF7.getStringCellValue().trim().equalsIgnoreCase("SI")) {
	        	/** la celda G7 debe de tener un valor y debe ser de tipo NUMERICO **/
	        	Cell celdaG7 = primerHoja.getRow(6).getCell(COLUMNA_G);
	        	if (validaciones.validaSINull(celdaG7)) {
	        		errorE7 = new ErroresFormato();
		        	errorE7.setError("MSIN utilizados en blanco");
		        	errorE7.setDescripcion("La celda G7 de la primera hoja no debe estar vacía ya que la celda F7 tiene un valor de 'SI'");
		            catalogoErrores.add(errorE7);
	        	}else {
	        		if (validaciones.validarCeldaTipoNumerico(celdaG7)) {
	        			errorF7 = new ErroresFormato();
	        			errorF7.setError("MSIN utilizados sin valor numérico");
	            		errorF7.setDescripcion("La celda G7 de la primera hoja debe tener un valor numérico");
	                    catalogoErrores.add(errorF7);
	                }
	        		
	        		if (validaciones.validarLongitudMaximo9Digitos(celdaG7)) {
	        			errorF7 = new ErroresFormato();
	        			errorF7.setError("MSIN utilizados excede máximo");
	            		errorF7.setDescripcion("La celda G7 de la primera hoja debe tener un valor numérico no mayor a 999,999,999");
	                    catalogoErrores.add(errorF7);
	        		}
	        	}
	        	
	        	/** la celda H7 debe de tener un valor y debe ser de tipo NUMERICO **/
	        	Cell celdaH7 = primerHoja.getRow(6).getCell(COLUMNA_H);
	        	int cellTypeCeldaH7 = primerHoja.getRow(6).getCell(COLUMNA_H).getCellType();
	        	if (cellTypeCeldaH7 == Cell.CELL_TYPE_BLANK) {
	        		ErroresFormato errorH7 = new ErroresFormato();
	        		errorH7.setError("MSIN no utilizados en blanco");
	        		errorH7.setDescripcion("La celda H7 de la primera hoja no debe estar vacía ya que la celda F7 tiene un valor de 'SI'");
	                catalogoErrores.add(errorH7);
	        	} else {
	        		if (validaciones.validarCeldaTipoNumerico(celdaH7)) {
	        			ErroresFormato errorH7 = new ErroresFormato();
	        			errorH7.setError("MSIN utilizados sin valor numérico");
	            		errorH7.setDescripcion("La celda H7 de la primera hoja debe tener un valor numérico");
	                    catalogoErrores.add(errorH7);
	                }
	        		
	        		if (validaciones.validarLongitudMaximo9Digitos(celdaH7)) {
	        			errorF7 = new ErroresFormato();
	        			errorF7.setError("MSIN utilizados excede máximo");
	            		errorF7.setDescripcion("La celda H7 de la primera hoja debe tener un valor numérico no mayor a 999,999,999");
	                    catalogoErrores.add(errorF7);
	        		}
	        	}
	        	
	        	/** la celda I7 debe de tener un valor y debe ser de tipo NUMERICO **/
	        	Cell celdaI7 = primerHoja.getRow(6).getCell(COLUMNA_I);
	        	int cellTypeCeldaI7 = primerHoja.getRow(6).getCell(COLUMNA_I).getCellType();
	        	if (cellTypeCeldaI7 == Cell.CELL_TYPE_BLANK) {
	        		ErroresFormato errorI7 = new ErroresFormato();
	        		errorI7.setError("Porcentaje de MSIN utilizados en blanco");
	        		errorI7.setDescripcion("La celda I7 de la primera hoja no debe estar vacía ya que la celda F7 tiene un valor de 'SI'");
	                catalogoErrores.add(errorI7);
	        	} else {
	        		if (validaciones.validarCeldaTipoNumerico(celdaI7)) {
	        			ErroresFormato errorI7 = new ErroresFormato();
	        			errorI7.setError("Porcentaje de MSIN utilizados sin valor numérico");
	            		errorI7.setDescripcion("La celda I7 de la primera hoja debe tener un valor numérico");
	                    catalogoErrores.add(errorI7);
	                }
	        	}

	        	//Validacion contra la base de datos
	        	//Validación en caso de que se requieran MSIN ADICIONALES
	        	List<MNC> mncIncompletosSolicitante = this.mncFacade.obtenerMNCIncompletosPorIdPSTAsignatario(proveedor.getId());
	        	
	        	if (mncIncompletosSolicitante.isEmpty()) {
	        		ErroresFormato error = new ErroresFormato();
        			error.setError("Error pst solicitante sin MNC asignados con MSIN incompletos");
            		error.setDescripcion("El proveedor solicitante no tiene MNC asignados con MSIN 'incompletos' " +
            							 "y esta solicitando MSIN Adicionales, por lo que la información es incorrecta " +
            							 "(No tiene que solicitar MSIN Adicionales, tiene que solicitar un MNC nuevo/completo)");
                    catalogoErrores.add(error);
	        	}
	           	
	        }

			/**Celda J7 alfanumerico obligatorio*/
			Cell celdaJ7 = primerHoja.getRow(6).getCell(COLUMNA_J);
			if(validaciones.validaSINull(celdaJ7)){
				ErroresFormato errorJ7 = new ErroresFormato();
				errorJ7.setError("Campo J7 sin valor");
				errorJ7.setDescripcion("El campo J7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorJ7);
			} else {
				if (!validaciones.validaCeldaNombreProveedor(celdaJ7) || validaciones.tieneMinusculas(celdaJ7.getStringCellValue()) || validaciones.tieneAcentos(celdaJ7.getStringCellValue())){
					ErroresFormato errorJ7 = new ErroresFormato();
					errorJ7.setError("Formato inválido");
					errorJ7.setDescripcion("Formato invalido (celda J7)");
					catalogoErrores.add(errorJ7);
				}
			}

			/**Celda K7 alfanumerico obligatorio*/
			Cell celdak7 = primerHoja.getRow(6).getCell(COLUMNA_K);
			if(validaciones.validaSINull(celdak7)){
				ErroresFormato errorK7 = new ErroresFormato();
				errorK7.setError("Campo K7 sin valor");
				errorK7.setDescripcion("El campo K7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorK7);
			} else if (!celdak7.getStringCellValue().trim().equals("SI") && !celdak7.getStringCellValue().trim().equalsIgnoreCase("NO")){
					ErroresFormato errorK7 = new ErroresFormato();
					errorK7.setError("Formato inválido");
					errorK7.setDescripcion("Formato invalido (celda K7)");
					catalogoErrores.add(errorK7);
			} else if (celdak7.getStringCellValue().trim().equals("SI")) {
				/**Celda M7 alfanumerico obligatorio*/
				Cell celdaM7 = primerHoja.getRow(6).getCell(COLUMNA_M);
				if(validaciones.validaSINull(celdaM7)){
					ErroresFormato errorM7 = new ErroresFormato();
					errorM7.setError("Campo M7 sin valor");
					errorM7.setDescripcion("El campo M7 viene vacío, favor de indicar el valor en el archivo");
					catalogoErrores.add(errorM7);
				}else if (!validaciones.validaCeldaNombreProveedor(celdaM7)){
					ErroresFormato errorM7 = new ErroresFormato();
					errorM7.setError("Formato inválido");
					errorM7.setDescripcion("Formato inválido (celda M7)");
					catalogoErrores.add(errorM7);
				}

				/**Celda L7 alfanumerico obligatorio*/
				Cell celdaL7 = primerHoja.getRow(6).getCell(COLUMNA_L);
				if(validaciones.validaSINull(celdaL7)){
					ErroresFormato errorL7 = new ErroresFormato();
					errorL7.setError("Campo L7 sin valor");
					errorL7.setDescripcion("El campo L7 viene vacío, favor de indicar el valor en el archivo");
					catalogoErrores.add(errorL7);
				}else if (!celdaL7.getStringCellValue().trim().equals("PROPIO") && !celdaL7.getStringCellValue().trim().equalsIgnoreCase("TERCERO")){
					ErroresFormato errorK7 = new ErroresFormato();
					errorK7.setError("Formato inválido");
					errorK7.setDescripcion("Formato invalido (celda L7)");
					catalogoErrores.add(errorK7);
				}  if(celdaL7.getStringCellValue().trim().equalsIgnoreCase("TERCERO")){
					/**Celda N7 alfanumerico obligatorio*/
					Cell celdaN7 = primerHoja.getRow(6).getCell(COLUMNA_N);
					if(validaciones.validaSINull(celdaN7)){
						ErroresFormato errorN7 = new ErroresFormato();
						errorN7.setError("Campo N7 sin valor");
						errorN7.setDescripcion("El campo N7 viene vacío, favor de indicar el valor en el archivo");
						catalogoErrores.add(errorN7);
					}else if (!validaciones.validaCeldaNombreProveedor(celdaN7)){
						ErroresFormato errorN7 = new ErroresFormato();
						errorN7.setError("Formato inválido");
						errorN7.setDescripcion("Formato inválido (celda N7)");
						catalogoErrores.add(errorN7);
					}
				}
			}
			
			/**Celda O7 alfanumerico obligatorio*/
			Cell celdaO7 = primerHoja.getRow(6).getCell(COLUMNA_O);
			if(validaciones.validaSINull(celdaO7)){
				ErroresFormato errorO7 = new ErroresFormato();
				errorO7.setError("Campo O7 sin valor");
				errorO7.setDescripcion("El campo O7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorO7);
			}else if (!validaciones.validaSINull(celdaO7) && !celdaO7.getStringCellValue().trim().equals("SI") && !celdaO7.getStringCellValue().trim().equalsIgnoreCase("NO")){
				ErroresFormato errorO7 = new ErroresFormato();
				errorO7.setError("Formato inválido");
				errorO7.setDescripcion("El campo O7 viene con valor invalido, favor de indicar el valor SI en el archivo");
				catalogoErrores.add(errorO7);
			}
			
			if (celdaO7.getStringCellValue().trim().equalsIgnoreCase("NO")){
				ErroresFormato errorO7 = new ErroresFormato();
				errorO7.setError("Formato inválido");
				errorO7.setDescripcion("El campo O7 viene con valor invalido, favor de indicar el valor SI en el archivo");
				catalogoErrores.add(errorO7);
			}



			/**Celda Q7 alfanumerico obligatorio*/
			Cell celdaQ7 = primerHoja.getRow(6).getCell(COLUMNA_Q);
			if(validaciones.validaSINull(celdaQ7)){
				ErroresFormato errorQ7 = new ErroresFormato();
				errorQ7.setError("Campo Q7 sin valor");
				errorQ7.setDescripcion("El campo Q7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorQ7);
			} else if(celdaQ7.getStringCellValue().trim().equalsIgnoreCase("Otro, menciónelo")){
				/**Celda R7 alfanumerico obligatorio*/
				Cell celdaR7 = primerHoja.getRow(6).getCell(COLUMNA_R);
				if(validaciones.validaSINull(celdaR7)){
					ErroresFormato errorR7 = new ErroresFormato();
					errorR7.setError("Campo R7 sin valor");
					errorR7.setDescripcion("El campo R7 viene vacío, favor de indicar el valor en el archivo");
					catalogoErrores.add(errorR7);
				}
			}

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (ASIGNACION MNC) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3123.setErrores(catalogoErrores);
            archivo.close();

        	return H3123;
        }
        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());


        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {
        	
        	archivo.close();
        	H3123.setErrores(catalogoErrores);
        	
        	return H3123;
        }

        try {

        	SolicitudAsignacionMNC solicitudAsignacionMNC = (SolicitudAsignacionMNC) cargaAutoEntity.getSolicitud();
        	
        	//ID_TRAMITE CONTROL - la celda A7 se almacena en tabla sol_solcitud campo ID_TRAMITE_CONTROL
        	solicitudAsignacionMNC.setIdTramiteControl(new BigDecimal((int) primerHoja.getRow(6).getCell(COLUMNA_A).getNumericCellValue()));

        	//FET
        	solicitudAsignacionMNC.setFET(primerHoja.getRow(6).getCell(COLUMNA_C).getStringCellValue());
        	
        	//PROVEEDOR Obtiene los datos del representante legal
        	solicitudAsignacionMNC.setProveedorSolicitante(proveedor);

        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = mncFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitudAsignacionMNC.setClasificacionArchivistica(clasArch);

            //MSIN Adicionales
            Cell celdaF7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_F);
            if (celdaF7.getStringCellValue().trim().equalsIgnoreCase("SI")) {

            	solicitudAsignacionMNC.setMsinUtilizados(
            			new BigDecimal((int) primerHoja.getRow(6).getCell(COLUMNA_G).getNumericCellValue()));
            	solicitudAsignacionMNC.setMsinNoUtilizados(
            			new BigDecimal((int) primerHoja.getRow(6).getCell(COLUMNA_H).getNumericCellValue()));
            	solicitudAsignacionMNC.setMsinPorcentajeUtilizados(
            			new BigDecimal((int) primerHoja.getRow(6).getCell(COLUMNA_I).getNumericCellValue()).setScale(2, BigDecimal.ROUND_UP));
            }
            solicitudAsignacionMNC.setMsinAdicionales(celdaF7.getStringCellValue().trim());

            cargaAutoEntity.setSolicitud(solicitudAsignacionMNC);

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (ASIGNACION MNC) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3123.setErrores(catalogoErrores);
            archivo.close();

        	return H3123;
        }
        
        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);
        
        return H3123;
	}

}
