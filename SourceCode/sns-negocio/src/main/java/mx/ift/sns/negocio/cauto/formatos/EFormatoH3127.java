package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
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

import mx.ift.sns.dao.cpsn.ICodigoCPSNDao;
import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cpsn.CesionSolicitadaCPSN;
import mx.ift.sns.modelo.cpsn.CodigoCPSN;
import mx.ift.sns.modelo.cpsn.EquipoSenalCPSNVETmp;
import mx.ift.sns.modelo.cpsn.NumeracionAsignadaCpsn;
import mx.ift.sns.modelo.cpsn.SolicitudCesionCPSN;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.cpsn.ICodigoCPSNFacade;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.utils.FuncionesGenerales;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3127 que pertenece a la cesión de codigos de puntos de señalización NACIONALES (CPSN)
 * 
 * @author Silvia Miranda Bravo
 *
 */
@Named
public class EFormatoH3127 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 5819045862949330381L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3127.class);

	/** Código del formato de cesión de CPSN */
	private static final String CODIGO_FORMATO = "H3127";
	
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
	
	/** Posiciones de las filas*/
	private static final int FILA_CON_DATOS_7 = 6;


	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;
	
	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;
	
	/** Servicio de Códigos Nacionales. */
	@Inject
    private ICodigoCPSNDao codigoCPSNDao;
    
    /** Servicio de CPSN. */
    @EJB(mappedName = "CodigoCPSNFacade")
    private ICodigoCPSNFacade cpsnFacade;
	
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
        Proveedor cesionario = null;
        Proveedor cedente = null;
        Sheet primerHoja = null;
        Sheet segundaHoja = null;
        FormatoDTO H3127 = new FormatoDTO();
        H3127.setFormato(CODIGO_FORMATO);
        int ultimaFilaConDatos = 0;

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
	        	cedente = proveedoresService.getProveedorByFET(celdaC7.toString());
	        	
	        	if (cedente == null) {
		        	ErroresFormato errorProveedor = new ErroresFormato();
		        	errorProveedor.setError("Proveedor inexistente");
		        	errorProveedor.setDescripcion("No se encontro el proveedor (celda C7) con el FET proporcionado, verifique la información");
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
	        	cesionario = proveedoresService.getProveedorByFET(celdaD7.toString());
	        	
	        	if (cesionario == null) {
		        	ErroresFormato errorProveedor = new ErroresFormato();
		        	errorProveedor.setError("Proveedor inexistente");
		        	errorProveedor.setDescripcion("No se encontro el proveedor (celda D7) con el FET proporcionado, verifique la información");
		            catalogoErrores.add(errorProveedor);
		        }
	        }

	        /** la celda E7 debe estan en la base de datos **/
	        Cell celdaE7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_E);
	        if (!validaciones.validaCeldaNombreProveedor(celdaE7)) {
	        	ErroresFormato errorE7 = new ErroresFormato();
	        	errorE7.setError("Nombre del proveedor inexistente");
	        	errorE7.setDescripcion("No se encontro el nombre del proveedor (celda E7)");
	            catalogoErrores.add(errorE7);
	        }
	        
	        /** la celda F7 debe de tener un valor numerico **/
	        Cell celdaF7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_F);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaF7)) {
	            ErroresFormato errorF7 = new ErroresFormato();
	            errorF7.setError("Código IDO/IDD DEL CONCESIONARIO QUE RECIBE sin valor numérico");
	            errorF7.setDescripcion("La celda F7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorF7);
	        }else {
				CatalogoCodigosPst proveedorSolicitanteIdoIda = null;
				celdaF7.setCellType(Cell.CELL_TYPE_STRING);
	        	BigDecimal idoIdaSolicitante = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());
				//proveedorSolicitanteIdoIda = this.proveedoresService.findCodigoPstByCodigo(idoIdaSolicitante);
	        	proveedorSolicitanteIdoIda = this.asigacionesService.getCodigoByFETAndCodigo(celdaD7.toString(), idoIdaSolicitante);
	        	if(proveedorSolicitanteIdoIda != null)
	        		cesionario = proveedorSolicitanteIdoIda.getPst();
				if ( Objects.isNull(proveedorSolicitanteIdoIda) || !Objects.equals(cesionario.getId(), proveedorSolicitanteIdoIda.getPst().getId())){
					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("El 'CÓDIGO IDO/IDD DEL CONCESIONARIO QUE RECIBE EL (LOS) CPSN' no corresponde con el FET o FER que recibe indicado");
					errorF7.setDescripcion("Validar que el Código IDO/IDD (celda F7) corresponda al FET o FER que recibe el (los) CPSN (celda D7)");
					catalogoErrores.add(errorF7);
				}
	        }
	        
	        /** la celda G7 debe estan en la base de datos **/
	        Cell celdaG7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_G);
	        if (!validaciones.validaCeldaNombreProveedor(celdaG7)) {
	        	ErroresFormato errorG7 = new ErroresFormato();
	        	errorG7.setError("Nombre del cedente inexistente");
	        	errorG7.setDescripcion("No se encontro el nombre del cedente (celda G7)");
	            catalogoErrores.add(errorG7);
	        }
	        
	        /** la celda H7 debe de tener un valor numerico **/
	        Cell celdaH7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_H);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaH7)) {
	            ErroresFormato errorH7 = new ErroresFormato();
	            errorH7.setError("Código IDO/IDD DEL CONCESIONARIO cedente sin valor numérico");
	            errorH7.setDescripcion("La celda H7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorH7);
	        }else {
				CatalogoCodigosPst proveedorSolicitanteIdoIda = null;
				celdaH7.setCellType(Cell.CELL_TYPE_STRING);
	        	BigDecimal idoIdaSolicitante = FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
				//proveedorSolicitanteIdoIda = this.proveedoresService.findCodigoPstByCodigo(idoIdaSolicitante);
				proveedorSolicitanteIdoIda = this.asigacionesService.getCodigoByFETAndCodigo(celdaC7.toString(), idoIdaSolicitante);
				if(proveedorSolicitanteIdoIda != null)
					cedente = proveedorSolicitanteIdoIda.getPst();
				if ( Objects.isNull(proveedorSolicitanteIdoIda) || !Objects.equals(cedente.getId(), proveedorSolicitanteIdoIda.getPst().getId())){
					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("El 'CÓDIGO IDO/IDD DEL CONCESIONARIO QUE CEDE EL (LOS) CPSN' no corresponde con el FET o FER que cede indicado");
					errorF7.setDescripcion("Validar que el Código IDO/IDD (celda H7) corresponda al FET o FER que cede el (los) CPSN (celda C7)");
					catalogoErrores.add(errorF7);
				}
	        }
	           
	        Cell celdaI7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_I);
	        if(validaciones.validaSINullCero(celdaI7)){
	        	/**A petición se modifica el campo para hacerlo opcional conforme al lineamiento de llenado del eFormato del trámite*/
//            	ErroresFormato errorJ7 = new ErroresFormato();
//            	errorJ7.setError("Folio de inscripción sin valor alfanumérico");
//				errorJ7.setDescripcion("La celda I7 de la primera hoja debe tener un valor alfanumérico");
//            	catalogoErrores.add(errorJ7);
	        }else {
				String folio = String.valueOf((celdaI7.getCellType() == Cell.CELL_TYPE_NUMERIC ? (long)celdaI7.getNumericCellValue() : celdaI7.getStringCellValue()));
	        	if (!validaciones.esAlfanumericoNumerosYletras(folio)) {
	            	ErroresFormato errorI7 = new ErroresFormato();
		            errorI7.setError("Folio de inscripción sin valor alfanumérico");
		            errorI7.setDescripcion("La celda I7 de la primera hoja debe de ser tener un valor alfanumérico");
	            	catalogoErrores.add(errorI7);
	        	}
	        }
	        
	        /** La celda J7 debe tener un valor ACEPTO **/
	        Cell celdaJ7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_J);
	        if (celdaJ7.getStringCellValue().trim().equalsIgnoreCase("NO ACEPTO")) {

	        	ErroresFormato errorJ7 = new ErroresFormato();
	        	errorJ7.setError("Celda con valor 'NO ACEPTO'");
	        	errorJ7.setDescripcion("La celda J7 de la primera hoja tiene el valor 'NO ACEPTO' "
	            		+ "por lo que no se puede llevar acabo el proceso de extracción y validación del formato");
	            catalogoErrores.add(errorJ7);
	            H3127.setErrores(catalogoErrores);
	            archivo.close();

	        	return H3127;

	        } else if (!celdaJ7.getStringCellValue().trim().equalsIgnoreCase("ACEPTO")) {

	        	ErroresFormato errorJ7 = new ErroresFormato();
	        	errorJ7.setError("Celda sin valor 'ACEPTO'");
	        	errorJ7.setDescripcion("La celda J7 de la primera hoja debe tener el valor ACEPTO");
	            catalogoErrores.add(errorJ7);
	        }
	        
	        //************************************************* SEGUNDA HOJA *************************************************/
	        segundaHoja = archivo.getSheetAt(1);
	        int recorrer=0;

	        for (int indiceFila = 2; indiceFila < segundaHoja.getLastRowNum(); indiceFila++) {
	        	
	        	Row fila = segundaHoja.getRow(indiceFila);
	            Boolean celdaB = false;
	            Boolean celdaC = false;
	            Boolean celdaD = false;
	
	            try {
	            	int cellType = fila.getCell(COLUMNA_B).getCellType();
	                celdaB = cellType != Cell.CELL_TYPE_BLANK;
	                
	                if (cellType == Cell.CELL_TYPE_STRING) {

	                	String valorEnLaCelda = fila.getCell(1).getStringCellValue();
	                	if(valorEnLaCelda.trim().isEmpty()) {
	                		celdaB = false;
	                	}
	                }
	            } catch (NullPointerException e) {
	                LOGGER.debug("Ultima fila con datos (columna B): " + indiceFila);
	            }
	
	            try {
	            	int cellType = fila.getCell(COLUMNA_C).getCellType();
	                celdaC = cellType != Cell.CELL_TYPE_BLANK;
	                
	                if (cellType == Cell.CELL_TYPE_STRING) {

	                	String valorEnLaCelda = fila.getCell(2).getStringCellValue();
	                	if(valorEnLaCelda.trim().isEmpty()) {
	                		celdaC = false;
	                	}
	                }
	            } catch (NullPointerException e) {
	            	LOGGER.debug("Ultima fila con datos (columna C): " + indiceFila);
	            }
	
	            try {
	            	int cellType = fila.getCell(COLUMNA_D).getCellType();
	                celdaD = cellType != Cell.CELL_TYPE_BLANK;
	                
	                if (cellType == Cell.CELL_TYPE_STRING) {

	                	String valorEnLaCelda = fila.getCell(3).getStringCellValue();
	                	if(valorEnLaCelda.trim().isEmpty()) {
	                		celdaD = false;
	                	}
	                }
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

				    /** la celda B# debe ser notación de número binario **/
		        	Cell celdaBx = fila.getCell(COLUMNA_B);
			        celdaBx.setCellType(Cell.CELL_TYPE_STRING);
		        	if (!validaciones.validarNumeroBinario(celdaBx)) {
                		ErroresFormato errorB = new ErroresFormato();
                		errorB.setError("Número inicial sin valor numérico");
                		errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja 2 debe ser notación de número binario");
                		catalogoErrores.add(errorB);
                	}
		            	
//			        /** la celda B# debe de tener un valor de tipo NUMERICO **/
//                	/** la celda B# debe de tener un valor de longitug 14*/
                	if (celdaBx.getStringCellValue().length() != 14) {
                		ErroresFormato errorB = new ErroresFormato();
                		errorB.setError("Binario sin longitud de 14 digitos");
                		errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja 2 debe tener una longitud de 14");
                		catalogoErrores.add(errorB);
                	}

                	//COLUMNA (C) - Validamos la informacion de la segunda columna (C) donde se encuentra el NOMBRE DEL EQUIPO
                	/** la celda B# debe de tener un valor de tipo CADENA no mayor a 100**/
			        Cell celdaCx = fila.getCell(COLUMNA_C);
			        if(validaciones.validaSINullCero(celdaCx)){
			            	ErroresFormato errorC7 = new ErroresFormato();
			            	errorC7.setError("Campo C"+(indiceFila+1)+" sin valor");
			            	errorC7.setDescripcion("El campo C"+(indiceFila+1)+" viene vacío, favor de indicar el valor en el archivo");
			            	catalogoErrores.add(errorC7);
			        }else {	
			        	String folio = String.valueOf((celdaCx.getCellType() == Cell.CELL_TYPE_NUMERIC ? (long)celdaCx.getNumericCellValue() : celdaCx.getStringCellValue()));
			        if (!validaciones.esAlfanumericoNumerosYletras(folio)) {
			        		ErroresFormato errorC7 = new ErroresFormato();
			        		errorC7.setError("Nombre del Equipo sin valor alfanumérico");
			        		errorC7.setDescripcion("La celda C"+(indiceFila+1)+" de la hoja 2 debe tener un valor alfanumérico");
			        		catalogoErrores.add(errorC7);
		        	}else {
		        		if (celdaCx.getStringCellValue().length() > 100) {			        		
			        		ErroresFormato errorC = new ErroresFormato();
	             			errorC.setError("Nombre del equipo excede el número de caracteres permitido");
	             			errorC.setDescripcion("La celda C"+(indiceFila+1)+" de la hoja 2 donde se encuentra el nombre del equipo no puede ser mayor a 100 caracteres");
	             			catalogoErrores.add(errorC);
			        	}
		        	}}
			        	
    	        	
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
	                		errorD.setDescripcion("La celda D"+(indiceFila+1)+" de la hoja 2 debe tener un valor de 1,2 o 3");
	                		catalogoErrores.add(errorD);

	                	}
	                }
	             	 
	             	//Si ya hubo errores en el formato ya no continuamos con las validaciones de la BD porque todas van a salir mal
		           	if (!catalogoErrores.isEmpty()) {
		           		continue;
		           	}
		           	
		           	//VALIDACIONES SOBRE LOS PUNTOS DE CEÑALIZACION SOBRE LA FILA
		           	this.validarPuntosCParaCesionar(celdaBx.getStringCellValue(), cedente, catalogoErrores, indiceFila);
	            }
	        }

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CESION CPSN) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3127.setErrores(catalogoErrores);
            archivo.close();

        	return H3127;
        }
        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());


        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {
        	
        	archivo.close();
        	H3127.setErrores(catalogoErrores);
        	
        	return H3127;
        }

        try {
        	
        	SolicitudCesionCPSN solicitudCesion = (SolicitudCesionCPSN)cargaAutoEntity.getSolicitud();
        	List<CesionSolicitadaCPSN> codigosCenializacion = new ArrayList<CesionSolicitadaCPSN>();
        	
        	//ID_TRAMITE CONTROL - la celda A7 se almacena en tabla sol_solcitud campo ID_TRAMITE_CONTROL
        	solicitudCesion.setIdTramiteControl(new BigDecimal((int) primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_A).getNumericCellValue()));

        	//CENDENTE Y SU REPRESENTANTE
        	solicitudCesion.setProveedorSolicitante(cedente);
        	List<Contacto> representantesLegales = proveedoresService.getRepresentantesLegales("RL",cedente.getId());
        	solicitudCesion.setRepresentanteLegal(representantesLegales.get(0));
        	
        	//FET CEDENTE
        	solicitudCesion.setFET(primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_C).toString());

        	//CESIONARIO Y SU REPRESENTANTE
        	solicitudCesion.setProveedorCesionario(cesionario);
        	representantesLegales = proveedoresService.getRepresentantesLegales("RL",cesionario.getId());
        	solicitudCesion.setRepresentanteLegalCesionario(representantesLegales.get(0));
        	
        	//FET CESIONARIO
        	solicitudCesion.setFET(primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_D).toString());
        	
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = cpsnFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitudCesion.setClasificacionArchivistica(clasArch);
            
        	//PUNTOS DE CEÑALIZACION
            int columnaB = 1;
            int columnaC = 2;
            int columnaD = 3;
            
            for (int i = 2; i <= ultimaFilaConDatos; i++) {
            	
            	Row fila = segundaHoja.getRow(i);
            	CesionSolicitadaCPSN cpsnCesionSolicitada = new CesionSolicitadaCPSN();
            	
            	//SOLICITUD
            	cpsnCesionSolicitada.setSolicitudCesionCPSN(solicitudCesion);

            	//ESTATUS
            	EstadoCesionSolicitada estado = new EstadoCesionSolicitada();
            	estado.setCodigo(EstadoCesionSolicitada.PENDIENTE);
            	estado.setDescripcion(EstadoCesionSolicitada.TXT_PENDIENTE);
            	cpsnCesionSolicitada.setEstatus(estado);
            	
            	//INFORMACION DEL PUNTO DE CEÑALIZACION DESDE LA BD
            	Cell celdaBx = fila.getCell(columnaB);
                this.obtenerInformacionPuntosCenializacion(cpsnCesionSolicitada, celdaBx.getStringCellValue());
                
                codigosCenializacion.add(cpsnCesionSolicitada);
                
                
                //INFORMACION DEL EQUIPO
                EquipoSenalCPSNVETmp equipo = new EquipoSenalCPSNVETmp();
                Cell celdaCx = fila.getCell(columnaC);
                equipo.setNombre(celdaCx.getStringCellValue());
                Cell celdaDx = fila.getCell(columnaD);
                equipo.setTipo(String.valueOf((Double.valueOf(celdaDx.getNumericCellValue()).intValue())));
                equipo.setIdSolicitud(solicitudCesion.getId());
                equipo.setCps(Integer.parseInt(celdaBx.getStringCellValue(), 2));
                
                cpsnFacade.saveEquipoSenalCPSNVETmp(equipo);
            }

            solicitudCesion.setCesionesSolicitadasCPSN(codigosCenializacion);
            //cpsnFacade.saveSolicitudCesion(solicitudCesion);
            cargaAutoEntity.setSolicitud(solicitudCesion);

        	
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CESION CPSN) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3127.setErrores(catalogoErrores);
            archivo.close();

        	return H3127;
        }
        
        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);
        
        return H3127;
	}

	/**
	 * Método que valida que un punto de ceñalización este asignado al proveedor
	 * 
	 * @param codigoBinario: Codigo binario con el que se hace la busqueda
	 * @param cedente: Proveedor que debe tener asignado el punto
	 * @param catalogoErrores: Lista donde se guardan los errores
	 * @param fila: Numero de fila del formato que se esta validando
	 * @throws Exception
	 */
	private void validarPuntosCParaCesionar(String codigoBinario, Proveedor cedente, List<ErroresFormato> catalogoErrores, int fila) throws Exception {

		Integer idPunto = Integer.parseInt(codigoBinario, 2);
		
		if(!codigoCPSNDao.existCPSNPST(idPunto.toString(), cedente.getId().toString())) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Error: Código no pertenece al proveedor");
        	error.setDescripcion("El código de la fila " + (fila+1) + 
                	" de la hoja 2 solicitado para cesión no se encuentra asignado al proveedor capturado en el formato, favor de validar");
        	catalogoErrores.add(error);
            return;
		}
		
		/** Busca CPSN del cedente por asignación de primera vez**/
		if(!codigoCPSNDao.existCPSNCedentePorAsignacion(idPunto.toString()))
			/** En caso de que no existan registros busca los CPSN del cedente por cesión **/
			if(!codigoCPSNDao.existCPSNCedentePorCesion(idPunto.toString())) {
				ErroresFormato error = new ErroresFormato();
	        	error.setError("Error: No se encuentran los CPSN");
	        	error.setDescripcion("Inconsistencia en la información del PST con respecto a los códigos CPSN a ceder");
	        	catalogoErrores.add(error);
	            return;
			}
	}

	/**
	 * Método para obtener la información del punto de ceñalizacion de la base de datos para pasarla a la solicitud del punto
	 * @param cpsnCesionSolicitada
	 * @param codigoBinario
	 */
	private void obtenerInformacionPuntosCenializacion(CesionSolicitadaCPSN cpsnCesionSolicitada, String codigoBinario) {

		Integer idPunto = Integer.parseInt(codigoBinario, 2);
		CodigoCPSN codigoEncontrado = codigoCPSNDao.getCodigoCPSNById(idPunto.toString());
		
		//BINARIO
		cpsnCesionSolicitada.setBinario(codigoBinario);

		//ID_CPSN
		cpsnCesionSolicitada.setIdCpsn(codigoEncontrado.getId());

		//TIPO_BLOQUE
		cpsnCesionSolicitada.setTipoBloqueCpsn(codigoEncontrado.getTipoBloqueCPSN());

		//DECIMAL_RED
		cpsnCesionSolicitada.setDecimalRed(codigoEncontrado.getDecimalRed());
		
		//DECIMAL_TOTAL
		cpsnCesionSolicitada.setDecimalTotal(codigoEncontrado.getDecimalTotal());

		//DECIMAL_DESDE
		cpsnCesionSolicitada.setDecimalDesde(codigoEncontrado.getDecimalDesde());

		//DECIMAL_HASTA
		cpsnCesionSolicitada.setDecimalHasta(codigoEncontrado.getDecimalHasta());
	}
}
