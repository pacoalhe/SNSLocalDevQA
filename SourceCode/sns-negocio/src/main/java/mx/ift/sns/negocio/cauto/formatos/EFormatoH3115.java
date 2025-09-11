package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.ejb.EJB;
import javax.inject.Named;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.ng.RedistribucionSolicitadaNg;
import mx.ift.sns.modelo.nng.CesionSolicitadaNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.SolicitudCesionNng;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.ProveedorConvenio;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.utils.FuncionesGenerales;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3115 que pertenece a la cesión de numeraciones no geograficas POR BLOQUE
 * 
 * @author Silvia Miranda
 *
 */
@Named
public class EFormatoH3115 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 1812080586172651708L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3115.class);

	/** Código del formato de cesión de numeraciones */
	private static final String CODIGO_FORMATO = "H3115";
	
	/** Valor que indica que no existe fraccionamiento para la serie que se esta liberando */
	private static final String NO_HAY_FRACCIONAMIENTO = "N";

	/** Valor que indica que existe fraccionamiento para la serie que se esta liberando */
	private static final String SI_HAY_FRACCIONAMIENTO = "S";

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

	/** Datos de la fila en hoja 1 eformato */
    private static final int FILA_DATOS = 6;

    /** Constantes de hojas del formato */
    private static final int HOJA_1 = 0;
    private static final int HOJA_2 = 1;

	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;
	
	@EJB
	private ISeriesNngService seriesNngService;

	@EJB(name = "NumeracionNoGeograficaFacade")
    private INumeracionNoGeograficaFacade numeracionNoGeograficaService;
	
	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;
	
	@EJB
	private IAsignacionCodIdnService codigosPstService;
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
        Sheet primerHoja = null;
        Sheet segundaHoja = null;
        Proveedor solicitanteCesionario = null;
        Proveedor cedente = null;
        Proveedor concesionarioRed = null;
        FormatoDTO H3115 = new FormatoDTO();
        H3115.setFormato(CODIGO_FORMATO);
        int ultimaFilaConDatos = 0;
        CatalogoCodigosPst codigoConcesionarioNuevo = null;
        List<ProveedorConvenio> conveniosConcesionario = new ArrayList<ProveedorConvenio>();
        boolean siCumple=false;

        try {

	        //1.- Se valida la infomación que se encuentra en el archivo
        	

	        //************************************************* PRIMERA HOJA *************************************************/
	        /** El nombre de la primera hoja debe de ser eFormato */
	        primerHoja = archivo.getSheetAt(HOJA_1);
	        if (!(primerHoja.getSheetName().equals("eFormato"))) {
	        	ErroresFormato errorNombreHoja = new ErroresFormato();
	        	errorNombreHoja.setError("Nombre del formato erroneo");
	        	errorNombreHoja.setDescripcion("La primera hoja del archivo tiene un nombre diferente a 'eFormato'");
	            catalogoErrores.add(errorNombreHoja);
	        }

	        /** la celda A7 debe de tener un valor numerico **/
	        Cell celdaA7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_A);
	        if (validaciones.validarCeldaTipoNumerico(celdaA7)) {
	        	ErroresFormato errorA7 = new ErroresFormato();
	        	errorA7.setError("Folio ventanilla sin valor numérico");
	        	errorA7.setDescripcion("La celda A7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorA7);
	        }

	        /** la celda B7 debe de tener un valor de tipo fecha **/
	        Cell celdaB7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_B);
	        if (validaciones.validarCeldaTipoFecha(celdaB7)) {
	        	ErroresFormato errorB7 = new ErroresFormato();
	        	errorB7.setError("Fecha solicitud sin valor tipo fecha");
	        	errorB7.setDescripcion("La celda B7 de la primera hoja debe tener un valor tipo fecha dd/mm/yyyy");
	            catalogoErrores.add(errorB7);
	        }
	        
	        /** la celda C7 debe de tener un valor de tipo FORMATO **/
	        Cell celdaC7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_C);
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
			        	errorProveedor.setDescripcion("La clave FET o FER de la Celda “C7” no se corresponde con la clave FET o FER en el nombre del archivo");
			            catalogoErrores.add(errorProveedor);
			        }
	        }

	        
	        /** la celda D7 debe de tener un valor de tipo FORMATO **/
	        Cell celdaD7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_D);
	        if (validaciones.validarCeldaFET(celdaD7)) {
	        	ErroresFormato errorD7 = new ErroresFormato();
	        	errorD7.setError("Folio expediente sin valor tipo XXX######XX-######");
	        	errorD7.setDescripcion("La celda D7 de la primera hoja no cumple con el tipo de dato especifico [A-Z]{3}[0-9]{6}[A-Z]{2}-[0-9]{6}");
	            catalogoErrores.add(errorD7);
	        }else {
	        	solicitanteCesionario = proveedoresService.getProveedorByFET(celdaD7.toString());
	        	
	        	if (solicitanteCesionario == null) {
		        	ErroresFormato errorProveedor = new ErroresFormato();
		        	errorProveedor.setError("Proveedor inexistente");
		        	errorProveedor.setDescripcion("No se encontro el proveedor (celda D7) con el FET proporcionado, verifique la información");
		            catalogoErrores.add(errorProveedor);
		        }
	           
	            
	        }

	        /** la celda E7 debe estan en la base de datos **/
	        Cell celdaE7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_E);
	        if (!validaciones.validaCeldaNombreProveedor(celdaE7)) {
	        	ErroresFormato errorE7 = new ErroresFormato();
	        	errorE7.setError("Nombre del proveedor inexistente");
	        	errorE7.setDescripcion("No se encontro el nombre del proveedor (celda E7)");
	            catalogoErrores.add(errorE7);
	        }
	        
	        /** la celda F7 debe de tener un valor numerico **/
	        Cell celdaF7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_F);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaF7)) {
	            ErroresFormato errorF7 = new ErroresFormato();
	            errorF7.setError("Código IDO o IDA del proveedor cesionario sin valor numérico");
	            errorF7.setDescripcion("La celda F7 de la primera hoja debe de ser tener un valor numérico");
	            catalogoErrores.add(errorF7);
	        }else {
				CatalogoCodigosPst proveedorSolicitanteIdoIda = null;
				celdaF7.setCellType(Cell.CELL_TYPE_STRING);
	        	BigDecimal idoIdaSolicitante = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());
				//proveedorSolicitanteIdoIda = this.proveedoresService.findCodigoPstByCodigo(idoIdaSolicitante);
	        	if(solicitanteCesionario!=null) {
	        	proveedorSolicitanteIdoIda = asigacionesService.getCodigoByFETAndCodigo(celdaD7.toString() ,idoIdaSolicitante);
	        		if(proveedorSolicitanteIdoIda!=null) {
	        			solicitanteCesionario = proveedorSolicitanteIdoIda.getPst();
	        		}
	        	}
				if ( Objects.isNull(proveedorSolicitanteIdoIda) || !Objects.equals(solicitanteCesionario.getId(), proveedorSolicitanteIdoIda.getPst().getId())){
					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("Error: El 'CÓDIGO IDO O IDA DEL PROVEEDOR QUE RECIBE LA NNGB' no corresponde con el FET o FER que recibe indicado");
					errorF7.setDescripcion("Validar que el Código IDO o IDA (celda F7) corresponda al FET o FER que recibe la NNGB (celda D7)");
					catalogoErrores.add(errorF7);
					}
	        }

	        /** la celda G7 debe estan en la base de datos **/
	        Cell celdaG7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_G);
	        if (!validaciones.validaCeldaNombreProveedor(celdaG7)) {
	        	ErroresFormato errorG7 = new ErroresFormato();
	        	errorG7.setError("Nombre del cedente inexistente");
	        	errorG7.setDescripcion("No se encontro el nombre del cedente (celda G7)");
	            catalogoErrores.add(errorG7);
	        }

	        /** la celda H7 debe de tener un valor numerico **/
	        boolean tieneConcesion = false;
	        Cell celdaH7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_H);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaH7)) {
	            ErroresFormato errorH7 = new ErroresFormato();
	            errorH7.setError("Código IDO o IDA del proveedor cedente sin valor numérico");
	            errorH7.setDescripcion("La celda H7 de la primera hoja debe de ser tener un valor numérico");
	            catalogoErrores.add(errorH7);
	        }else {
				CatalogoCodigosPst proveedorSolicitanteIdoIda = null;
				celdaH7.setCellType(Cell.CELL_TYPE_STRING);
	        	BigDecimal idoIdaSolicitante = FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
	        	if(cedente!=null) {
	        		proveedorSolicitanteIdoIda = asigacionesService.getCodigoByFETAndCodigo(celdaC7.toString() ,idoIdaSolicitante);
	        		if(proveedorSolicitanteIdoIda!=null) {
	        			cedente = proveedorSolicitanteIdoIda.getPst();
	        			 tieneConcesion = proveedorSolicitanteIdoIda.getTipo().equals("CONCESION") && proveedorSolicitanteIdoIda.getUso().equals("COMERCIAL");
	        		}
	        	}
				if ( Objects.isNull(proveedorSolicitanteIdoIda) || !Objects.equals(cedente.getId(), proveedorSolicitanteIdoIda.getPst().getId())){
					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("Error: El 'CÓDIGO IDO O IDA DEL PROVEEDOR QUE CEDE LA NNGB' no corresponde con el FET o FER que cede");
					errorF7.setDescripcion("Validar que el Código IDO o IDA (celda H7) corresponda al FET o FER que cede la NNGB (celda C7)");
					catalogoErrores.add(errorF7);
					}
	        }
	        
	        /** la celda I7 debe de tener un valor numerico **/
	        Cell celdaI7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_I);
	        if(!validaciones.validaSINullCero(celdaI7)){
				String folio = String.valueOf((celdaI7.getCellType() == Cell.CELL_TYPE_NUMERIC ? (long)celdaI7.getNumericCellValue() : celdaI7.getStringCellValue()));
	        	if (!validaciones.esAlfanumericoNumerosYletras(folio)) {
	            	ErroresFormato errorI7 = new ErroresFormato();
	            	errorI7.setError("Folio de inscripción sin valor alfanumérico");
	            	errorI7.setDescripcion("La celda I7 de la primera hoja debe tener un valor alfanumérico");
	            	catalogoErrores.add(errorI7);
	        	}
	        }
	        /** la celda J7 debe de tener un valor numerico **/
	        Cell celdaJ7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_J);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaJ7)) {
	            ErroresFormato errorJ7 = new ErroresFormato();
	            errorJ7.setError("Código IDO o IDA que se asociará a la númeración sin valor numérico");
	            errorJ7.setDescripcion("La celda J7 de la primera hoja debe de tener un valor numérico");
	            catalogoErrores.add(errorJ7);
	        }else {
				CatalogoCodigosPst proveedorSolicitanteIdoIda = null;
				celdaJ7.setCellType(Cell.CELL_TYPE_STRING);
	        	BigDecimal idoIdaSolicitante = FuncionesGenerales.convertStringToDouble(celdaJ7.getStringCellValue());
				//proveedorSolicitanteIdoIda = this.proveedoresService.findCodigoPstByCodigo(idoIdaSolicitante);
	        	if(solicitanteCesionario!=null) {
	        	proveedorSolicitanteIdoIda = asigacionesService.getCodigoByFETAndCodigo(celdaD7.toString() ,idoIdaSolicitante);
	        	}
	      	
				if ( Objects.isNull(proveedorSolicitanteIdoIda) || !Objects.equals(solicitanteCesionario.getId(), proveedorSolicitanteIdoIda.getPst().getId())){
					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("Error: no corresponde con el FET o FER que recibe indicado");
					errorF7.setDescripcion("Validar que el Código IDO o IDA (celda J7) corresponda al FET o FER que recibe la NNGB (celda D7)");
					catalogoErrores.add(errorF7);
					}
	        }

	        /** la celda K7 debe de tener un valor numerico **/
	        Cell celdaK7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_K);
	       // if (celdaK7 != null && celdaK7.getCellType() != Cell.CELL_TYPE_BLANK) {
	        	
	        	if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaK7)) {
	 	            ErroresFormato errorK7 = new ErroresFormato();
	 	            errorK7.setError("Código IDO del concesionario de red sin valor numérico");
	 	            errorK7.setDescripcion("La celda K7 de la primera hoja debe de ser tener un valor numérico");
	 	            catalogoErrores.add(errorK7);
	 	        } else {
	 	        	codigoConcesionarioNuevo = codigosPstService.getCodigoByCodigoTipoCodigo(
		        			new BigDecimal(celdaK7.getNumericCellValue()), new BigDecimal(CatalogoTipoCodigo.IDO_ID));
	 	        
	 	   		if (codigoConcesionarioNuevo==null) {
		        			ErroresFormato errorK7 = new ErroresFormato();
		        			errorK7.setError("Concesionario de red inexistente");
		        			errorK7.setDescripcion("No se encontro el concesionario de red (celda K7) activo en el sistema");
		        			catalogoErrores.add(errorK7);
				} else {
					
					if ((celdaC7.toString().contains("CO") && celdaD7.toString().contains("CO"))){
								if(celdaJ7.equals(celdaK7)){
									siCumple=true;
								}
					}
					
					boolean noConvenios = true;
					if (solicitanteCesionario != null) {
						if (celdaC7 != null && celdaD7 != null) {
							if ((celdaC7.toString().contains("CO") && celdaD7.toString().contains("CO"))
									|| (celdaC7.toString().contains("AU") && celdaD7.toString().contains("CO"))
									|| (celdaC7.toString().contains("PE") && celdaD7.toString().contains("CO"))
									) {
								if (Objects.equals(codigoConcesionarioNuevo.getPst().getId(),
										solicitanteCesionario.getId())) {
									noConvenios = false;
								}
							}
							if (noConvenios) {
								conveniosConcesionario = numeracionNoGeograficaService
										.findConveniosByComercializadorAndConcesionario(
												codigoConcesionarioNuevo.getPst(), solicitanteCesionario);

								
								if (conveniosConcesionario.isEmpty()) {
									ErroresFormato errorI7 = new ErroresFormato();
									errorI7.setError(
											"Error: No convenios registrados con el concesionario de red a cambiar");
									errorI7.setDescripcion(
											"Validar que el código IDO (celda K7) se corresponde al del concesionario mayorista que otorga el convenio y este vigente");
									catalogoErrores.add(errorI7);
								} 

							}
						}
					}
				}
	 	    }
	        

	        /** la celda L7 debe de tener un valor numerico **/
	        Cell celdaL7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_L);
	        if (validaciones.validarCeldaTipoNumerico(celdaL7)) {
	            ErroresFormato errorL7 = new ErroresFormato();
	            errorL7.setError("Clave de servicios sin valor numérico");
	            errorL7.setDescripcion("La celda L7 de la primera hoja debe de ser tener un valor numérico");
	            catalogoErrores.add(errorL7);
	        }

	        /** La celda N7 debe tener un valor ACEPTO **/
	        Cell celdaM7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_M);
	         if (!(celdaM7.getStringCellValue().trim().equalsIgnoreCase("NO") || celdaM7.getStringCellValue().trim().equalsIgnoreCase("SI"))) {
	        	ErroresFormato errorM7 = new ErroresFormato();
	        	errorM7.setError("Error: Celda sin valor “SI” o “NO”");
	        	errorM7.setDescripcion("La Celda M7 contiene un valor diferente de “SI” o “NO”");
	            catalogoErrores.add(errorM7);
	        }
	        
	        /** La celda N7 debe tener un valor ACEPTO **/
	        Cell celdaN7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_N);
	        if (celdaN7.getStringCellValue().toUpperCase().trim().equalsIgnoreCase("NO ACEPTO")) {
	
	        	ErroresFormato errorN7 = new ErroresFormato();
	            errorN7.setError("Error: Celda con valor 'NO ACEPTO'");
	            errorN7.setDescripcion("La celda N7 de la primera hoja tiene el valor 'NO ACEPTO' "
	            		+ "por lo que no se puede llevar acabo el proceso de extracción y validación del formato");
	            catalogoErrores.add(errorN7);
	            archivo.close();
	
	            
	        } else if (!celdaN7.getStringCellValue().toUpperCase().trim().equalsIgnoreCase("ACEPTO")) {
	
	        	ErroresFormato errorN7 = new ErroresFormato();
	            errorN7.setError("Error: Celda sin valor ACEPTO");
	            errorN7.setDescripcion("La celda N7 de la primera hoja debe tener el valor ACEPTO");
	            catalogoErrores.add(errorN7);
	        }
	        
	        //************************************************* SEGUNDA HOJA *************************************************/
	        segundaHoja = archivo.getSheetAt(HOJA_2);
	        int recorrer=0;

	        for (int indiceFila = 2; indiceFila < segundaHoja.getLastRowNum(); indiceFila++) {
	        	
	        	 Row fila = segundaHoja.getRow(indiceFila);
		         Boolean celdaB = false;
		         Boolean celdaC = false;
		         
		         try {
		        	int cellType = fila.getCell(COLUMNA_B).getCellType();
	                celdaB = cellType != Cell.CELL_TYPE_BLANK;
	                
	                if (cellType == Cell.CELL_TYPE_STRING) {

	                	String valorEnLaCelda = fila.getCell(COLUMNA_B).getStringCellValue();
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

	                	String valorEnLaCelda = fila.getCell(COLUMNA_C).getStringCellValue();
	                	if(valorEnLaCelda.trim().isEmpty()) {
	                		celdaC = false;
	                	}
	                }
		         } catch (NullPointerException e) {
		        	 LOGGER.debug("Ultima fila con datos (columna C): " + indiceFila);
		         }
		         recorrer++; 
		         if (!celdaB && !celdaC && recorrer!=1) {
		        		
		            	ultimaFilaConDatos = indiceFila-1; //para saber cual fue la ultima fila con datos
		            	indiceFila = segundaHoja.getLastRowNum();
		
		         } else {
		        	 recorrer++;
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
		        	 
		        	 //COLUMNA (B) - Validamos la informacion de la segunda columna (B) donde se encuentra la numeracion INICIAL
		        	 /** la celda B# debe de tener un valor de tipo NUMERICO **/
		        	 Cell celdaBx = fila.getCell(COLUMNA_B);
		        	 if (validaciones.validarCeldaTipoNumerico(celdaBx)) {
		        		 ErroresFormato errorB = new ErroresFormato();
		        		 errorB.setError("Número inicial sin valor numérico");
		        		 errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja 2 debe ser numérico");
		        		 catalogoErrores.add(errorB);
		        	 } else {
		        		 /** la celda B# debe de tener un valor de longitug 3*/
		        		 if (validaciones.validarLongitud10Digitos(celdaBx)) {
		        			 ErroresFormato errorB = new ErroresFormato();
		        			 errorB.setError("Número inicial sin longitud de 10 digitos");
		        			 errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja 2 debe tener una longitud de 10");
		        			 catalogoErrores.add(errorB);
		        		 }
			            	celdaBx.setCellType(Cell.CELL_TYPE_STRING);
		        			String celdaBxString = celdaBx.getStringCellValue();
		        			Integer ultimosDigitos = Integer.parseInt(celdaBxString.substring(celdaBxString.length() - 4, celdaBxString.length()));
		        			
		        		 if (!validaciones.validarValorMultiploMil10Digitos(ultimosDigitos)) {
								ErroresFormato errorD = new ErroresFormato();
								errorD.setError("Error: Total numeración sin valor múltiplo de 1000");
								errorD.setDescripcion("El campo B"+(indiceFila+1)+" de la hoja Tabla_Numeración_No_Geográfica su numeración no se encuentra en rangos de millar");
								catalogoErrores.add(errorD);
						 }
		        	 }
		        	 
		        	 //COLUMNA (C) - Validamos la informacion de la segunda columna (C) donde se encuentra la numeracion FINAL
			         /** la celda C# debe de tener un valor de tipo NUMERICO **/
			         Cell celdaCx = fila.getCell(COLUMNA_C);
	             	 if (validaciones.validarCeldaTipoNumerico(celdaCx)) {
	             		 ErroresFormato errorC = new ErroresFormato();
	             		 errorC.setError("Número final sin valor numérico");
	             		 errorC.setDescripcion("La celda C"+(indiceFila+1)+" de la hoja 2 debe ser numérico");
	                     catalogoErrores.add(errorC);
	                 } else {

	                 	/** la celda C# debe de tener un valor de longitug 3*/
	                	if (validaciones.validarLongitud10Digitos(celdaCx)) {
	                		ErroresFormato errorC = new ErroresFormato();
	                		errorC.setError("Número final sin longitud de 10 digitos");
	                		errorC.setDescripcion("La celda C"+(indiceFila+1)+" de la hoja 2 debe tener una longitud de 10");
	                		catalogoErrores.add(errorC);
	                	}
	                	celdaCx.setCellType(Cell.CELL_TYPE_STRING);
	        			String celdaCxString = celdaCx.getStringCellValue();
	        			Integer ultimosDigitos = Integer.parseInt(celdaCxString.substring(celdaCxString.length() - 4, celdaCxString.length()));
	        	
		        		 if (!validaciones.validarValorMultiploMil10Digitos(ultimosDigitos)) {
								ErroresFormato errorD = new ErroresFormato();
								errorD.setError("Error: Total numeración sin valor múltiplo de 1000");
								errorD.setDescripcion("El campo C"+(indiceFila+1)+" de la hoja Tabla_Numeración_No_Geográfica su numeración no se encuentra en rangos de millar");
								catalogoErrores.add(errorD);
						 }
	                }
	             	 
	             	//Si ya hubo errores en el formato ya no continuamos con las validaciones de la BD porque todas van a salir mal
		           	if (!catalogoErrores.isEmpty()) {
		           		continue;
		           	}
		           	
		           	//VALIDACIONES SOBRE LA NUMERACION COMPLETA DE LA FILA
	            	celdaBx.setCellType(Cell.CELL_TYPE_STRING);
	            	celdaCx.setCellType(Cell.CELL_TYPE_STRING);
	            	this.validarNumeracionesSolicitadasParaCesionar(
	            			celdaBx.getStringCellValue(), celdaCx.getStringCellValue(), cedente, catalogoErrores, indiceFila);
		         }
	        }

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CESION NUMEROS NO GEOGRAFICOS) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3115.setErrores(catalogoErrores);
            archivo.close();

        	return H3115;
        }
        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());


        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {
        	
        	archivo.close();
        	H3115.setErrores(catalogoErrores);

        	return H3115;
        }

        try {

        	SolicitudCesionNng solicitudCesion = (SolicitudCesionNng)cargaAutoEntity.getSolicitud();
        	List<CesionSolicitadaNng> cesionesSolicitadas = new ArrayList<CesionSolicitadaNng>();
        	
        	//CENDENTE Y SU REPRESENTANTE
        	solicitudCesion.setProveedorSolicitante(cedente);
        	List<Contacto> representantesLegales = proveedoresService.getRepresentantesLegales("RL",cedente.getId());
        	solicitudCesion.setRepresentanteLegal(representantesLegales.get(0));
        	
        	//FET CEDENTE
        	solicitudCesion.setFET(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_C).toString());
        	
        	//CESIONARIO Y SU REPRSENTANTE
        	solicitudCesion.setProveedorCesionario(solicitanteCesionario);
        	representantesLegales = proveedoresService.getRepresentantesLegales("RL",solicitanteCesionario.getId());
        	solicitudCesion.setRepresentanteLegalCesionario(representantesLegales.get(0));
        	
        	//FET CESIONARIO
        	solicitudCesion.setFETCesionario(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_D).toString());
        	
        	//TIPO DE NUMERACION - Indica que es una solicitud de liberación de numeración por bloque
        	solicitudCesion.setTipoNumeracion(SolicitudCesionNng.TIPO_NUMERACION_BLOQUE);
        	
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = numeracionNoGeograficaService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitudCesion.setClasificacionArchivistica(clasArch);

        	//NUMERACIONES
            for (int i = 2; i <= ultimaFilaConDatos; i++) {
            	
            	Row fila = segundaHoja.getRow(i);
            	CesionSolicitadaNng nngCesionSolicitada = new CesionSolicitadaNng();
            	
            	//SOLICITUD
            	nngCesionSolicitada.setSolicitudCesion(solicitudCesion);
            	
            	//NUMERACION INICIAL - COLUMNA (B)
            	Cell celdaBx = fila.getCell(COLUMNA_B);
                String valorNumeracionI = celdaBx.getStringCellValue();
                Map<String,String> numeracionDescompuestaI = this.descomponerNumeracion(valorNumeracionI);
                BigDecimal claveI = new BigDecimal(numeracionDescompuestaI.get("CLAVE"));
                BigDecimal idSerieI = new BigDecimal(numeracionDescompuestaI.get("SNA"));
                String cadenaNumeracionI = numeracionDescompuestaI.get("NUMERACION");
                
                //NUMERACION FINAL - COLUMNA (C)
            	Cell celdaCx = fila.getCell(COLUMNA_C);
                String valorNumeracionF = celdaCx.getStringCellValue();
                Map<String,String> numeracionDescompuestaF = this.descomponerNumeracion(valorNumeracionF);
                String cadenaNumeracionF = numeracionDescompuestaF.get("NUMERACION");

                //CLAVE
                nngCesionSolicitada.setIdClaveServicio(claveI);

                //SERIE
                nngCesionSolicitada.setSna(idSerieI);
                
                //NUMERACION INICIAL
                nngCesionSolicitada.setNumInicio(cadenaNumeracionI);
                
                //NUMERACION FINAL
                nngCesionSolicitada.setNumFinal(cadenaNumeracionF);

                //NUMERACION - ESTATUS CESION
                EstadoCesionSolicitada estadoCesionSolicitada = new EstadoCesionSolicitada();
                estadoCesionSolicitada.setCodigo(EstadoCesionSolicitada.PENDIENTE);
                estadoCesionSolicitada.setDescripcion(EstadoCesionSolicitada.TXT_PENDIENTE);
                nngCesionSolicitada.setEstatus(estadoCesionSolicitada);

                //CEDENTE
                nngCesionSolicitada.setProveedorCedente(cedente);

                //CESIONARIO
                nngCesionSolicitada.setProveedorCesionario(solicitanteCesionario);
                
                //CONCESIONARIO RED
               // nngCesionSolicitada.setProveedorConcesionario(concesionarioRed);
                if(siCumple) {
                    nngCesionSolicitada.setProveedorConcesionario(null);
                }else {
                    nngCesionSolicitada.setProveedorConcesionario(codigoConcesionarioNuevo.getPst());
                }

                
                //INFORMACION DEL RANGO SERIE
                this.obtenerInformacionRangoSerieParaLaNumeracion(nngCesionSolicitada);
                
                cesionesSolicitadas.add(nngCesionSolicitada);
            }
            
           /* for(CesionSolicitadaNng redistribucionSolicitada : cesionesSolicitadas) {
            	LOGGER.info("entro al for "  + redistribucionSolicitada );
            	numeracionNoGeograficaService.saveOrUpdateCesionesSolicitadas(redistribucionSolicitada);
            }*/
            solicitudCesion.setCesionesSolicitadas(cesionesSolicitadas);
            cargaAutoEntity.setSolicitud(solicitudCesion);
           // solicitudCesion.setCesionesSolicitadas(cesionesSolicitadas);
           // numeracionNoGeograficaService.saveSolicitudCesion(solicitudCesion);
        	
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CESION NUMEROS NO GEOGRAFICOS) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);
        	
        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3115.setErrores(catalogoErrores);
            archivo.close();

        	return H3115;
        }
        
        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);
        
        return H3115;
	}
	
	/**
	 * Método para validar la información del formato en cuanto a las series que se piden cesionar (hoja 2)
	 * 
	 * @param numeracionCompletaInicial: cadena que contiene la numeración inicial completa a 10 dígitos
	 * @param numeracionCompletaFinal: cadena que contiene la numeración final completa a 10 dígitos
	 * @param catalogoErrores: lista donde se agregan los errores en caso de haberlos
	 * @param pagina: Número de pagina a la que pertenece el registro
	 * @param fila: Número de fila a la que pertenece el registro
	 * @throws Exception: Excepcion no controlada
	 */
	@SuppressWarnings("unlikely-arg-type")
	private void validarNumeracionesSolicitadasParaCesionar(
			String numeracionCompletaInicial, String numeracionCompletaFinal, Proveedor cedente, 
			List<ErroresFormato> catalogoErrores, int fila) throws Exception {
		
		//Sirve para saber si las validaciones mas sencillas no se completan y no tener que hacer la búsqueda en la base de datos
		boolean erroresAlInicio = false;

		Map<String,String> numeracionDescompuestaI = this.descomponerNumeracion(numeracionCompletaInicial);
        BigDecimal claveI = new BigDecimal(numeracionDescompuestaI.get("CLAVE"));
        BigDecimal idSerieI = new BigDecimal(numeracionDescompuestaI.get("SNA"));
        int numeracionInicioI = Integer.valueOf(numeracionDescompuestaI.get("NUMERACION"));
        
        Map<String,String> numeracionDescompuestaF = this.descomponerNumeracion(numeracionCompletaFinal);
        BigDecimal claveF = new BigDecimal(numeracionDescompuestaF.get("CLAVE"));
        BigDecimal idSerieF = new BigDecimal(numeracionDescompuestaF.get("SNA"));
        int numeracionInicioF = Integer.valueOf(numeracionDescompuestaF.get("NUMERACION"));
        
        if (claveI.compareTo(claveF) != 0) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Clave Servicio de numeración inicio y fin diferentes");
        	error.setDescripcion("La clave de servicio de la numeración inicio y de la numeración final no concuerdan para la fila " + (fila+1) + " de la hoja 2");
        	catalogoErrores.add(error);
            erroresAlInicio = true;
        }
        
        if (idSerieI.compareTo(idSerieF) != 0) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Error: No se encontraron resultados de acuerdo con la búsqueda");
        	error.setDescripcion("La serie de numeración inicio y de la numeración final no concuerda para la " + (fila+1) + " de la hoja 2");
        	catalogoErrores.add(error);
            erroresAlInicio = true;
        }
        
        if (erroresAlInicio) {
        	return;
        }
        
        List<RangoSerieNng> rangoSeries = seriesNngService.findAllRangosSerieByClaveSnaAsignatarioNumInicioNumFinal(claveI, idSerieI, cedente,
        		String.valueOf(numeracionDescompuestaI.get("NUMERACION")),String.valueOf(numeracionDescompuestaF.get("NUMERACION")));
        
        if(!rangoSeries.isEmpty()) {
        CesionSolicitadaNng cesionSolicitadaNng = seriesNngService.getCesionSolicitadaNngbyIdSolicitud(rangoSeries.get(0).getSolicitud().getId(), claveI, idSerieI, cedente,
        		String.valueOf(numeracionDescompuestaI.get("NUMERACION")),String.valueOf(numeracionDescompuestaF.get("NUMERACION")));    	
        // if(rangoSeries.get(0).getSolicitud().getTipoSolicitud().equals(20) || rangoSeries.get(0).getSolicitud().getTipoSolicitud().equals(8)) {
        boolean tipoSoliCesion = rangoSeries.get(0).getSolicitud().getTipoSolicitud().getCdg().equals(8);
        boolean iguales=false;
        if(cesionSolicitadaNng!=null) {
        	iguales = cesionSolicitadaNng.getProveedorCesionario().getId().equals(cedente.getId());
        }
        boolean asignacion = rangoSeries.get(0).getSolicitud().getTipoSolicitud().getCdg().equals(20);
        if(!asignacion) {
        	if(!(iguales && tipoSoliCesion)) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Error: No se encuentran los Rangos de series");
        	error.setDescripcion("Inconsistencia en la información del PST con respecto a su NNGB de series a ceder");
        	catalogoErrores.add(error);
            return;
            }
        }
        
        }

        if (rangoSeries == null || rangoSeries.isEmpty()) {

        	ErroresFormato error = new ErroresFormato();
        	error.setError("Numeración no encontrada");
        	error.setDescripcion("La numeración de la fila " + (fila+1) + " de la hoja 2" + 
                    " solicitada para ceder no se encuentra registrada en el sistema o no esta asignada para el proveedor, favor de validar la información");
        	catalogoErrores.add(error);
            return;
        }

        boolean existe = false;
        for (RangoSerieNng rangoSerie : rangoSeries) {

			//2.1.1.- Validamos si es una numeracion COMPLETA
			if (numeracionInicioI == rangoSerie.getNumInicioAsInt()
			&& numeracionInicioF == rangoSerie.getNumFinalAsInt()) {
				
				existe = true;
				break;
					
			//2.1.2.- Validamos si es una numeracion FRACCIONADA
			} else if (
			   numeracionInicioI >= rangoSerie.getNumInicioAsInt()
			&& numeracionInicioI < rangoSerie.getNumFinalAsInt()
			&& numeracionInicioF <= rangoSerie.getNumFinalAsInt()
			&& numeracionInicioF > rangoSerie.getNumInicioAsInt()) {

				existe = true;
				break;
			}
		}
        
        if(!existe) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Numeración no encontrada");
        	error.setDescripcion("La numeración de la fila " + (fila+1) + " de la hoja 2" + 
                    " solicitada para ceder no se encuentra registrada en el sistema, favor de validar la información");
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
		String clave = "";
		String idSerie = "";
		String numeracion = "";
		
		clave = numeracionCompleta.substring(0, 3);
		idSerie = numeracionCompleta.substring(3, 6);
		numeracion = numeracionCompleta.substring(6, 10);

		numeracionPartes.put("CLAVE", clave);
		numeracionPartes.put("SNA", idSerie);
		numeracionPartes.put("NUMERACION", numeracion);
		
		return numeracionPartes;
	}

	/**
	 * Método que obtiene la información del rango_serienng en base a la información generada 
	 * para el registro de la númeración y que complementara este último
	 * 
	 * @param numeracionSolicitada objeto con la información al momento de la númeración a liberar
	 * @throws Exception 
	 */
	private void obtenerInformacionRangoSerieParaLaNumeracion(CesionSolicitadaNng numeracionSolicitada) throws Exception {

		//1.- Buscamos las series registradas para ese nir y sna
		List<RangoSerieNng> series = seriesNngService.findAllRangosSerieByClaveSnaAsignatario(
				numeracionSolicitada.getIdClaveServicio(), numeracionSolicitada.getSna(), numeracionSolicitada.getProveedorCedente());

		//2.- Recorremos las series encontradas para encontrar la correcta y obtener la información
		for (RangoSerieNng rangoSerie : series) {

			//2.1.1.- Validamos si es una numeracion COMPLETA
			if (numeracionSolicitada.getNumInicioAsInt() == rangoSerie.getNumInicioAsInt()
			&& numeracionSolicitada.getNumFinalAsInt() == rangoSerie.getNumFinalAsInt()) {

				numeracionSolicitada.setFraccionamientoRango(NO_HAY_FRACCIONAMIENTO);
				numeracionSolicitada.setFechaAsignacion(rangoSerie.getFechaAsignacion());
				numeracionSolicitada.setConsecutivoAsignacion(rangoSerie.getConsecutivoAsignacion());
				numeracionSolicitada.setAbc(rangoSerie.getAbc());
				numeracionSolicitada.setBcd(rangoSerie.getBcd());
				numeracionSolicitada.setProveedorArrendatario(rangoSerie.getArrendatario());
				numeracionSolicitada.setCliente(rangoSerie.getCliente());
				numeracionSolicitada.setNumOficioAsigRango(rangoSerie.getOficioAsignacion());
				numeracionSolicitada.setIda(numeracionSolicitada.getProveedorCesionario().getIda());
				break;

			//2.1.2.- Validamos si es una numeracion FRACCIONADA
			} else if (
			   numeracionSolicitada.getNumInicioAsInt() >= rangoSerie.getNumInicioAsInt()
			&& numeracionSolicitada.getNumInicioAsInt() < rangoSerie.getNumFinalAsInt()
			&& numeracionSolicitada.getNumFinalAsInt() <= rangoSerie.getNumFinalAsInt()
			&& numeracionSolicitada.getNumFinalAsInt() > rangoSerie.getNumInicioAsInt()) {

				numeracionSolicitada.setFraccionamientoRango(SI_HAY_FRACCIONAMIENTO);
				numeracionSolicitada.setFechaAsignacion(rangoSerie.getFechaAsignacion());
				numeracionSolicitada.setConsecutivoAsignacion(rangoSerie.getConsecutivoAsignacion());
				numeracionSolicitada.setAbc(rangoSerie.getAbc());
				numeracionSolicitada.setBcd(rangoSerie.getBcd());
				numeracionSolicitada.setProveedorArrendatario(rangoSerie.getArrendatario());
				numeracionSolicitada.setCliente(rangoSerie.getCliente());
				numeracionSolicitada.setNumOficioAsigRango(rangoSerie.getOficioAsignacion());
				numeracionSolicitada.setIda(numeracionSolicitada.getProveedorCesionario().getIda());
				break;
			}
		}
		
		//Validamos que se haya encontrado la información si no tiramos una excepcion (en base al valor de fraccionamiento_rango)
		if (numeracionSolicitada.getFraccionamientoRango() == null || numeracionSolicitada.getFraccionamientoRango().isEmpty()) {

			throw new Exception(
					"NO SE ENCONTRO LA INFORMACIÓN de la numeración que se quiere liberar, " +
							"aun que ya paso la validación, datos: CLAVE " + numeracionSolicitada.getIdClaveServicio() + " SERIE " + numeracionSolicitada.getSna());
		}
	}
}
