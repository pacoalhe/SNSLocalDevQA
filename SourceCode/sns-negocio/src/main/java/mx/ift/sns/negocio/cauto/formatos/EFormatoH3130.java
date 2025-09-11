package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import javax.ejb.EJB;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.cpsi.ICodigoCpsiDao;
import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cpsi.CesionSolicitadaCpsi;
import mx.ift.sns.modelo.cpsi.CodigoCPSI;
import mx.ift.sns.modelo.cpsi.EquipoSenalCPSIVETmp;
import mx.ift.sns.modelo.cpsi.SolicitudCesionCpsi;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.cpsi.ICodigoCPSIFacade;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.utils.FuncionesGenerales;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3130 que pertenece a la cesión de codigos de puntos de señalización INTERNACIONALES (CPSI)
 * 
 * @author Silvia Miranda Bravo
 *
 */
@Named
public class EFormatoH3130 implements Serializable {


	/** Número serializable de la clase */
	private static final long serialVersionUID = -4448308518515308063L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3130.class);

	/** Código del formato de cesión de CPSI */
	private static final String CODIGO_FORMATO = "H3130";
	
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
	
	/** Posiciones de las filas*/
	private static final int FILA_CON_DATOS_7 = 6;

	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;
	
	/** Servicio de Códigos Nacionales. */
	@Inject
    private ICodigoCpsiDao codigoCPSIDao;
	
	/** Servicio de CPSN. */
    @EJB(mappedName = "CodigoCPSIFacade")
	private ICodigoCPSIFacade cpsiFacade;
    
	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;
	
	
	/**
	 * Método para procesar el formato
	 * 
	 * @param file: el archivo como tal
	 * @param idSolicitud: identificador del registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormato(FileInputStream file, CargaAutoEntity cargaAutoEntity) throws Exception {
		
		LOGGER.info("Inicio del procesamiento del eFormato "+CODIGO_FORMATO);

		List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
		ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
        Workbook archivo = new XSSFWorkbook(file);
        Proveedor cesionariod = null;
        //Proveedor cesionario = null;
        //Proveedor cedente = null;
        Proveedor cedented = null;
        Sheet primerHoja = null;
        Sheet segundaHoja = null;
        FormatoDTO H3130 = new FormatoDTO();
        H3130.setFormato(CODIGO_FORMATO);
        int ultimaFilaConDatos = 0;

        try {

	        //1.- Se valida la infomación que se encuentra en el archivo
	        
	        //************************************************* PRIMERA HOJA *************************************************/
	        /** El nombre de la primera hoja debe de ser eFormato */
	        primerHoja = archivo.getSheetAt(0);
	        if (!(primerHoja.getSheetName().equals("eFormato"))) {
	        	ErroresFormato errorNombreHoja = new ErroresFormato();
	        	errorNombreHoja.setError("Nombre del formato erroneo");
	        	errorNombreHoja.setDescripcion("La primera hoja del archivo tiene un nombre diferente a 'eFormato'");
	            catalogoErrores.add(errorNombreHoja);
	        }
        	
	        /** la celda A7 debe de tener un valor numerico **/
	        Cell celdaA7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_A);
	        if (validaciones.validarCeldaTipoNumerico(celdaA7)) {
	        	ErroresFormato errorA7 = new ErroresFormato();
	        	errorA7.setError("Folio ventanilla sin valor numérico");
	        	errorA7.setDescripcion("La celda A7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorA7);
	        }

	        /** la celda B7 debe de tener un valor de tipo fecha **/
	        Cell celdaB7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_B);
	        if (validaciones.validarCeldaTipoFecha(celdaB7)) {
	        	ErroresFormato errorB7 = new ErroresFormato();
	        	errorB7.setError("Fecha solicitud sin valor tipo fecha");
	        	errorB7.setDescripcion("La celda B7 de la primera hoja debe tener un valor tipo fecha dd/mm/yyyy");
	            catalogoErrores.add(errorB7);
	        }

	        /** la celda C7 debe de tener un valor de tipo FORMATO **/
	        Cell celdaC7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_C);
	        if (validaciones.validarCeldaFET(celdaC7)) {
	        	ErroresFormato errorC7 = new ErroresFormato();
	        	errorC7.setError("Folio expediente sin valor tipo XXX######XX-######");
	        	errorC7.setDescripcion("La celda C7 de la primera hoja no cumple con el tipo de dato especifico [A-Z]{3}[0-9]{6}[A-Z]{2}-[0-9]{6}");
	            catalogoErrores.add(errorC7);
	        }else {
	        	cedented = proveedoresService.getProveedorByFET(celdaC7.toString());
	        	
	        	if (cedented == null) {
		        	ErroresFormato errorProveedor = new ErroresFormato();
		        	errorProveedor.setError("Proveedor inexistente");
		        	errorProveedor.setDescripcion("No se encontró el proveedor (celda C7) con el FET proporcionado");
		            catalogoErrores.add(errorProveedor);
		        }
	        	
	        	String[] parts = cargaAutoEntity.getNombreArchivo().split("_");
	            String nombreArchivo = null;
	            for(String nArchivoCompleto : parts) {
	            	if(nArchivoCompleto.contains("FET")) {
	            		nombreArchivo = nArchivoCompleto;
	            	}
	            }
	        	if (!nombreArchivo.equals(celdaC7.toString())) {
		        	ErroresFormato errorProveedor = new ErroresFormato();
		        	errorProveedor.setError("Error: Inconsistencia en la clave  FET o FER del nombre del archivo");
		        	errorProveedor.setDescripcion("La clave FET o FER de la Celda “C7” no corresponde con la clave FET o FER en el nombre del archivo");
		            catalogoErrores.add(errorProveedor);
		        }
	        }
	        
	        /** la celda D7 debe de tener un valor de tipo FORMATO **/
	        Cell celdaD7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_D);
	        if (validaciones.validarCeldaFET(celdaD7)) {
	        	ErroresFormato errorD7 = new ErroresFormato();
	        	errorD7.setError("Folio expediente sin valor tipo XXX######XX-######");
	        	errorD7.setDescripcion("La celda D7 de la primera hoja no cumple con el tipo de dato especifico [A-Z]{3}[0-9]{6}[A-Z]{2}-[0-9]{6}");
	            catalogoErrores.add(errorD7);
	        }else {
	        	cesionariod = proveedoresService.getProveedorByFET(celdaD7.toString());
	        	
	        	if (cesionariod == null) {
		        	ErroresFormato errorProveedor = new ErroresFormato();
		        	errorProveedor.setError("Proveedor inexistente");
		        	errorProveedor.setDescripcion("No se encontró el proveedor (celda D7) con el FET proporcionado");
		            catalogoErrores.add(errorProveedor);
		        }
	        	
	        	 
	        }

	        /** la celda E7 debe estan en la base de datos **/
	        Cell celdaE7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_E);
	        //cesionario = proveedoresService.getProveedorByNombre(celdaE7.toString().trim());
	        if (!validaciones.validaCeldaNombreProveedor(celdaE7)) {
	        	ErroresFormato errorE7 = new ErroresFormato();
	        	errorE7.setError("Nombre del proveedor inexistente");
	        	errorE7.setDescripcion("No se encontró el nombre del proveedor (celda E7)");
	            catalogoErrores.add(errorE7);
	        }

	        
	        /** la celda F7 debe de tener un valor numerico **/
	        Cell celdaF7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_F);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaF7)) {
	            ErroresFormato errorF7 = new ErroresFormato();
	            errorF7.setError("Código IDO o IDA del proveedor cesionario sin valor numérico");
	            errorF7.setDescripcion("La celda F7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorF7);
	        }else {
				CatalogoCodigosPst proveedorSolicitanteIdoIda = null;
				celdaF7.setCellType(Cell.CELL_TYPE_STRING);
	        	BigDecimal idoIdaSolicitante = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());
				if(cesionariod!=null) {
				//proveedorSolicitanteIdoIda = this.proveedoresService.findCodigoPstByCodigo(idoIdaSolicitante);
	        	proveedorSolicitanteIdoIda = asigacionesService.getCodigoByFETAndCodigo(celdaD7.toString() ,idoIdaSolicitante);
	        		if(proveedorSolicitanteIdoIda!=null) {
	        			cesionariod = proveedorSolicitanteIdoIda.getPst();
	        		}
	        	}
				if ( Objects.isNull(proveedorSolicitanteIdoIda) || !Objects.equals(cesionariod.getId(), proveedorSolicitanteIdoIda.getPst().getId())){
					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("El Código IDO/IDD del concesionario que recibe los CPSI no corresponde con el FET o FER que recibe indicado");
					errorF7.setDescripcion("Validar que el Código IDO/IDD (celda F7) corresponda al FET o FER que recibe el CPSI (celda D7)");
					catalogoErrores.add(errorF7);
					}
	        }
	        
	        /** la celda G7 debe estan en la base de datos **/
	        Cell celdaG7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_G);
	        //cedente = proveedoresService.getProveedorByNombre(celdaG7.toString().trim());

	        if (!validaciones.validaCeldaNombreProveedor(celdaG7)) {
	        	ErroresFormato errorG7 = new ErroresFormato();
	        	errorG7.setError("Nombre del cedente inexistente");
	        	errorG7.setDescripcion("No se encontró el nombre del cedente (celda G7)");
	            catalogoErrores.add(errorG7);
	        }
	        
	        /** la celda H7 debe de tener un valor numerico **/
	        Cell celdaH7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_H);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaH7)) {
	            ErroresFormato errorH7 = new ErroresFormato();
	            errorH7.setError("Código IDO/IDD del proveedor cedente sin valor numérico");
	            errorH7.setDescripcion("La celda H7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorH7);
	        }else {
				CatalogoCodigosPst proveedorSolicitanteIdoIda = null;
				celdaH7.setCellType(Cell.CELL_TYPE_STRING);
	        	BigDecimal idoIdaSolicitante = FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
	        	
	        	if(cedented!=null) {
				//proveedorSolicitanteIdoIda = this.proveedoresService.findCodigoPstByCodigo(idoIdaSolicitante);
        		proveedorSolicitanteIdoIda = asigacionesService.getCodigoByFETAndCodigo(celdaC7.toString() ,idoIdaSolicitante);
        			if(proveedorSolicitanteIdoIda!=null) {
        				cedented = proveedorSolicitanteIdoIda.getPst();
        			}
	        	}
	        	
				if ( Objects.isNull(proveedorSolicitanteIdoIda) || !Objects.equals(cedented.getId(), proveedorSolicitanteIdoIda.getPst().getId())){
					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("El Código IDO/IDD del concesionario que cede o transfiere los CPSI no corresponde con el FET o FER que cede indicado");
					errorF7.setDescripcion("Validar que el Código IDO/IDD (celda H7) corresponda al FET o FER que cede el CPSI (celda C7)");
					catalogoErrores.add(errorF7);
					}
	        }
	        
	        
	        /** la celda I7 debe de tener un valor numerico **/
	        Cell celdaI7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_I);
	        if(!validaciones.validaSINullCero(celdaI7)){
				String folio = String.valueOf((celdaI7.getCellType() == Cell.CELL_TYPE_NUMERIC ? (long)celdaI7.getNumericCellValue() : celdaI7.getStringCellValue()));
	        	if (!validaciones.esAlfanumericoNumerosYletras(folio)) {
	            	ErroresFormato errorI7 = new ErroresFormato();
	            	errorI7.setError("Folio de inscripción sin valor alfanumérico");
	            	errorI7.setDescripcion("La celda I7 de la primera hoja debe tener un valor alfanumérico");
	            	catalogoErrores.add(errorI7);
	        	}
	        }
	        
	        Cell celdaJ7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_J);
	        if (validaciones.validaSINull(celdaJ7)) {
	        	ErroresFormato errorJ7 = new ErroresFormato();
	        	errorJ7.setError("Campo J7 sin valor");
				errorJ7.setDescripcion("El campo J7 viene vacío, favor de indicar el valor en el archivo");
	            catalogoErrores.add(errorJ7);
	        }else {
	        	celdaJ7.setCellType(Cell.CELL_TYPE_STRING);
	        	String celdaj = celdaJ7.getStringCellValue();
	        	if (!validaciones.esAlfanumericoNumerosslash(celdaj)) {
	            	ErroresFormato errorI7 = new ErroresFormato();
	            	errorI7.setError("Número(s) de oficio sin valor alfanumérico");
	            	errorI7.setDescripcion("La celda J7 de la primera hoja debe tener un valor alfanumérico");
	            	catalogoErrores.add(errorI7);
	        	}
	        }
	        
	        /** la celda K7 debe de tener un valor de tipo fecha **/
	        Cell celdaK7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_K);
	        if (validaciones.validarCeldaTipoFecha(celdaK7)) {
	        	ErroresFormato errorK7 = new ErroresFormato();
	        	errorK7.setError("Fecha de emisión sin valor tipo fecha");
	        	errorK7.setDescripcion("La celda K7 de la primera hoja debe tener un valor tipo fecha dd/mm/yyyy");
	            catalogoErrores.add(errorK7);
	        }
	        
	        /** La celda L7 debe tener un valor ACEPTO **/
	        Cell celdaL7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_L);
	        if(celdaL7!=null) {
	        	if (celdaL7.getStringCellValue().trim().equalsIgnoreCase("NO ACEPTO")) {
	        		ErroresFormato errorL7 = new ErroresFormato();
	        		errorL7.setError("Celda con valor 'NO ACEPTO'");
	        		errorL7.setDescripcion("La celda L7 de la primera hoja tiene el valor 'NO ACEPTO' "
	            		+ "por lo que no se puede llevar acabo el proceso de extracción y validación del formato");
	            	catalogoErrores.add(errorL7);

	        	} else if (!celdaL7.getStringCellValue().trim().equalsIgnoreCase("ACEPTO")) {
	        		ErroresFormato errorL7 = new ErroresFormato();
	        		errorL7.setError("Celda sin valor 'ACEPTO'");
	        		errorL7.setDescripcion("La celda L7 de la primera hoja debe tener el valor ACEPTO");
	        		catalogoErrores.add(errorL7);
	        	}
	        }else {
	        	ErroresFormato errorL7 = new ErroresFormato();
	        	errorL7.setError("Celda sin valor 'ACEPTO'");
	        	errorL7.setDescripcion("La celda L7 de la primera hoja debe tener el valor ACEPTO");
	            catalogoErrores.add(errorL7);
	        }
	        
	        //************************************************* SEGUNDA HOJA *************************************************/
	        segundaHoja = archivo.getSheetAt(1);
	        int recorrer=0;
	        for (int indiceFila = 2; indiceFila < segundaHoja.getLastRowNum(); indiceFila++) {
	        	
	        	Row fila = segundaHoja.getRow(indiceFila);
	            Boolean celdaA = false;
	            Boolean celdaB = false;
	            Boolean celdaC = false;
	            Boolean celdaD = false;
	            
	            try {
	                celdaA = fila.getCell(COLUMNA_A).getCellType() != Cell.CELL_TYPE_BLANK;
	            } catch (NullPointerException e) {
	                LOGGER.debug("Ultima fila con datos (columna B): " + indiceFila);
	            }
	
	            try {
	                celdaB = fila.getCell(COLUMNA_B).getCellType() != Cell.CELL_TYPE_BLANK;
	            } catch (NullPointerException e) {
	                LOGGER.debug("Ultima fila con datos (columna B): " + indiceFila);
	            }
	
	            try {
	                celdaC = fila.getCell(COLUMNA_C).getCellType() != Cell.CELL_TYPE_BLANK;
	            } catch (NullPointerException e) {
	            	LOGGER.debug("Ultima fila con datos (columna C): " + indiceFila);
	            }
	
	            try {
	                celdaD = fila.getCell(COLUMNA_D).getCellType() != Cell.CELL_TYPE_BLANK;
	            } catch (NullPointerException e) {
	            	LOGGER.debug("Ultima fila con datos (columna D): " + indiceFila);
	            }
	            
			    recorrer++; 
				
	            if (!celdaB && !celdaC && !celdaD && recorrer!=1) {
	            	ultimaFilaConDatos = indiceFila-1; //para saber cual fue la ultima fila con datos
	            	indiceFila = segundaHoja.getLastRowNum();
	
	            } else {
					recorrer++; 
		        	 //valida secuencial 
		        	 if (validaciones.validarCeldaTipoNumerico(fila.getCell(COLUMNA_A))) {
							ErroresFormato errorA = new ErroresFormato();
							errorA.setError(String.format("Numero consecutivo sin valor numérico", (indiceFila+1)));
							errorA.setDescripcion("La celda A" + (indiceFila + 1) + " de la segunda hoja debe de ser numérico");
							catalogoErrores.add(errorA);
						} else {
							/** debe ser consecutivo */
							if (fila.getCell(COLUMNA_A).getNumericCellValue() != (indiceFila - 1)) {
								ErroresFormato errorA = new ErroresFormato();
								errorA.setError(String.format("La celda A%s no contiene el consecutivo correspondiente.", (indiceFila+1)));
								errorA.setDescripcion("Ingrese el valor consecutivo que corresponde a la línea");
								catalogoErrores.add(errorA);

							}
					}
	            	
	            	//COLUMNA (B) - Validamos la informacion de la segunda columna (B) donde se encuentra el CPSN
			        /** la celda B# debe de tener un valor de tipo NUMERICO **/
			        Cell celdaBx = fila.getCell(COLUMNA_B);
			        celdaBx.setCellType(Cell.CELL_TYPE_STRING);
                	/** la celda B# debe de tener un valor de longitug 14*/
                	if (celdaBx.getStringCellValue().length() != 14) {
                		ErroresFormato errorB = new ErroresFormato();
                		errorB.setError("CPSI sin valor numérico");
                		errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja 2 debe tener una longitud de 14");
                		catalogoErrores.add(errorB);

                	}

                	//COLUMNA (C) - Validamos la informacion de la segunda columna (C) donde se encuentra el NOMBRE DEL EQUIPO
                	/** la celda B# debe de tener un valor de tipo CADENA no mayor a 100**/
			        Cell celdaCx = fila.getCell(COLUMNA_C);
			        if(validaciones.validaSINull(celdaCx)){
		            	ErroresFormato errorJ7 = new ErroresFormato();
		            	errorJ7.setError("Nombre del equipo no informado");
						errorJ7.setDescripcion("La celda C de la segunda hoja viene vacío");
		            	catalogoErrores.add(errorJ7);
			        }else if(celdaCx.getStringCellValue().length() > 100) {
			        	ErroresFormato errorC = new ErroresFormato();
	             		errorC.setError("Nombre del equipo excede el número de caracteres permitido");
	             		errorC.setDescripcion("La celda C"+(indiceFila+1)+" de la hoja 2 donde se encuentra el nombre del equipo no puede ser mayor a 100 caracteres");
	                    catalogoErrores.add(errorC);
			        }
	             	
	             	//COLUMNA (D) - Validamos la informacion de la segunda columna (D) donde se encuentra el TIPO DEL EQUIPO
			        /** la celda D# debe de tener un valor de tipo NUMERICO **/
			        Cell celdaDx = fila.getCell(COLUMNA_D);
	             	if (validaciones.validarCeldaTipoNumerico(celdaDx)) {
	             		ErroresFormato errorD = new ErroresFormato();
	             		errorD.setError("Tipo de equipo sin valor numérico");
	             		errorD.setDescripcion("La celda D"+(indiceFila+1)+" de la hoja 2 debe ser numérico");
	                    catalogoErrores.add(errorD);
	                } else {
	                	/** la celda D# debe de tener un valor de 1,2 o 3*/
	                	if (validaciones.validarValorEntre1y3(celdaDx)) {
	                		ErroresFormato errorD = new ErroresFormato();
	                		errorD.setError("Tipo de equipo con valor diferente a 1,2 o 3");
	                		errorD.setDescripcion("La celda D"+(indiceFila+1)+" de la segunda hoja contiene un valor numérico diferente de “1”, “2” o “3”");
	                		catalogoErrores.add(errorD);
	                	}
	                }
	             	 
	             	//Si ya hubo errores en el formato ya no continuamos con las validaciones de la BD porque todas van a salir mal
		           	if (!catalogoErrores.isEmpty()) {
		           		continue;
		           	}
		           	
		           	//VALIDACIONES SOBRE LOS PUNTOS DE CEÑALIZACION SOBRE LA FILA
		           	this.validarPuntosCParaCesionar(celdaBx.getStringCellValue(), cedented, catalogoErrores, indiceFila);
	            }
	        }
	       

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CESION CPSN) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3130.setErrores(catalogoErrores);
            archivo.close();

        	return H3130;
        }
        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());


        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {
        	
        	archivo.close();
        	H3130.setErrores(catalogoErrores);
        	
        	return H3130;
        }

        try {
        	
        	SolicitudCesionCpsi solicitudCesion = (SolicitudCesionCpsi) cargaAutoEntity.getSolicitud();
        	List<CesionSolicitadaCpsi> codigosCenializacion = new ArrayList<CesionSolicitadaCpsi>();
        	
        	//ID_TRAMITE CONTROL - la celda A7 se almacena en tabla sol_solcitud campo ID_TRAMITE_CONTROL
        	solicitudCesion.setIdTramiteControl(new BigDecimal((int) primerHoja.getRow(FILA_CON_DATOS_7).getCell(0).getNumericCellValue()));
        	
        	//CENDENTE Y SU REPRESENTANTE
        	solicitudCesion.setProveedorSolicitante(cedented);
        	List<Contacto> representantesLegales = proveedoresService.getRepresentantesLegales("RL",cedented.getId());
        	solicitudCesion.setRepresentanteLegal(representantesLegales.get(0));
        	
        	//FET CEDENTE
        	solicitudCesion.setFET(primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_C).toString());

        	//CESIONARIO Y SU REPRESENTANTE
        	solicitudCesion.setProveedorCesionario(cesionariod);
        	representantesLegales = proveedoresService.getRepresentantesLegales("RL",cesionariod.getId());
        	solicitudCesion.setRepresentanteLegalCesionario(representantesLegales.get(0));
        	
        	//FET CESIONARIO
        	solicitudCesion.setFET(primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_D).toString());
        	
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = cpsiFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitudCesion.setClasificacionArchivistica(clasArch);
        	
        	//PUNTOS DE CEÑALIZACION
            for (int i = 2; i <= ultimaFilaConDatos; i++) {
            	
            	Row fila = segundaHoja.getRow(i);
            	CesionSolicitadaCpsi cpsiCesionSolicitada = new CesionSolicitadaCpsi();
            	
            	//SOLICITUD
            	cpsiCesionSolicitada.setSolicitudCesion(solicitudCesion);
            	
            	//ESTATUS
            	EstadoCesionSolicitada estado = new EstadoCesionSolicitada();
            	estado.setCodigo(EstadoCesionSolicitada.PENDIENTE);
            	estado.setDescripcion(EstadoCesionSolicitada.TXT_PENDIENTE);
            	cpsiCesionSolicitada.setEstatus(estado);
            	
            	//INFORMACION DEL PUNTO DE CEÑALIZACION DESDE LA BD
            	Cell celdaBx = fila.getCell(COLUMNA_B);
                this.obtenerInformacionPuntosCenializacion(cpsiCesionSolicitada, celdaBx.getStringCellValue(), cedented);
                
                codigosCenializacion.add(cpsiCesionSolicitada);
                
                //INFORMACION DEL EQUIPO
                EquipoSenalCPSIVETmp equipo = new EquipoSenalCPSIVETmp();
                Cell celdaCx = fila.getCell(COLUMNA_C);
                equipo.setNombre(celdaCx.getStringCellValue());
                Cell celdaDx = fila.getCell(COLUMNA_D);
                equipo.setTipo(String.valueOf((Double.valueOf(celdaDx.getNumericCellValue()).intValue())));
                equipo.setIdSolicitud(solicitudCesion.getId());
                equipo.setCps(Integer.parseInt(celdaBx.getStringCellValue(), 2));
                
                cpsiFacade.saveEquipoSenalCPSIVETmp(equipo);
            }
            
            solicitudCesion.setCesionesSolicitadas(codigosCenializacion);
            //cpsiFacade.saveSolicitudCesion(solicitudCesion);
            cargaAutoEntity.setSolicitud(solicitudCesion);

        	
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CESION CPSN) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3130.setErrores(catalogoErrores);
            archivo.close();

        	return H3130;
        }
        
        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);
        
        return H3130;
	}

	/**
	 * Método que valida que un punto de ceñalización este asignado al proveedor
	 * 
	 * @param codigoBinario: Codigo binario con el que se hace la busqueda
	 * @param cedente: Proveedor que debe tener asignado el punto
	 * @param catalogoErrores: Lista donde se guardan los errores
	 * @param fila: Número de fila del formato que se esta validando
	 * @throws Exception
	 */
	private void validarPuntosCParaCesionar(String codigoBinario, Proveedor cedente, List<ErroresFormato> catalogoErrores, int fila) throws Exception {

		Integer idPunto = Integer.parseInt(codigoBinario, 2);
		CodigoCPSI codigoEncontrado = codigoCPSIDao.getCodigoCpsiEstatus(BigDecimal.valueOf(idPunto), cedente);
		String ok=null;
		if (codigoEncontrado == null) {
			ErroresFormato error = new ErroresFormato();
        	error.setError("Código de señalización no encontrado");
        	error.setDescripcion("El código de la fila " + (fila+1) + 
        	" de la hoja 2 solicitado para cesión no se encuentra registrado en el sistema o no esta asignado para el proveedor, favor de validar la información");
        	catalogoErrores.add(error);
            return;
		}else {
			if(codigoEncontrado.getSolicitud()==null) {
				ErroresFormato error = new ErroresFormato();
	        	error.setError("CPSI no encontrado");
	        	error.setDescripcion("Inconsistencia en la información del PST con respecto al CPSI a ceder");
	        	catalogoErrores.add(error);
	            return;
			}else if (codigoEncontrado.getSolicitud().getTipoSolicitud().getCdg().equals(14) && codigoEncontrado.getSolicitud().getEstadoSolicitud().getCodigo().equals("T")){
					ok="ok";
			}else if (codigoEncontrado.getSolicitud().getTipoSolicitud().getCdg().equals(15) && codigoEncontrado.getSolicitud().getEstadoSolicitud().getCodigo().equals("T")){
					CesionSolicitadaCpsi cesionSolicitadaCpsi = asigacionesService.getCesionSolicitadaCpsi(BigDecimal.valueOf(idPunto),codigoEncontrado.getSolicitud());
				if(cesionSolicitadaCpsi==null) {
						ErroresFormato error = new ErroresFormato();
			        	error.setError("CPSI no encontrado");
			        	error.setDescripcion("Inconsistencia en la información del PST con respecto al CPSI a ceder");
			        	catalogoErrores.add(error);
			            return;
					}
			}else {
				ErroresFormato error = new ErroresFormato();
	        	error.setError("CPSI no encontrado");
	        	error.setDescripcion("Inconsistencia en la información del PST con respecto al CPSI a ceder");
	        	catalogoErrores.add(error);
	            return;
			}
		}

		if (cedente.getId().compareTo(codigoEncontrado.getProveedor().getId()) != 0) {
			ErroresFormato error = new ErroresFormato();
        	error.setError("Código no pertenece al proveedor");
        	error.setDescripcion("El código de la fila " + (fila+1) + 
                	" de la hoja 2 solicitado para cesión no se encuentra asignado al proveedor capturado en el formato, favor de validar");
        	catalogoErrores.add(error);
            return;
		}
	}

	/**
	 * Método para obtener la información del punto de ceñalizacion de la base de datos para pasarla a la solicitud del punto
	 * @param cpsnCesionSolicitada
	 * @param codigoBinario
	 */
	private void obtenerInformacionPuntosCenializacion(CesionSolicitadaCpsi cpsnCesionSolicitada, String codigoBinario, Proveedor cedente) {

		Integer idPunto = Integer.parseInt(codigoBinario, 2);
		CodigoCPSI codigoEncontrado = codigoCPSIDao.getCodigoCpsiEstatus(BigDecimal.valueOf(idPunto), cedente);
		
		//BINARIO
		cpsnCesionSolicitada.setBinario(codigoBinario);

		//ID_CPSN
		cpsnCesionSolicitada.setIdCpsi(codigoEncontrado.getId());

		cpsnCesionSolicitada.setFechaImplementacion(new Date());
	}
}
