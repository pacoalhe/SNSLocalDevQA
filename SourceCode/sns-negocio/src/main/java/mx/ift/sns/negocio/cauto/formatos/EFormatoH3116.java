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
import mx.ift.sns.modelo.nng.CesionSolicitadaEspecificosNng;
import mx.ift.sns.modelo.nng.CesionSolicitadaNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.SolicitudCesionEspecificosNng;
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
import mx.ift.sns.negocio.nng.ISolicitudesNngService;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.utils.FuncionesGenerales;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3116 que pertenece a la cesión de numeraciones no geograficas ESPECIFICAS
 * 
 * @author Silvia Miranda
 *
 */
@Named
public class EFormatoH3116 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = -4646444962647966445L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3116.class);

	/** Código del formato de cesión de numeraciones */
	private static final String CODIGO_FORMATO = "H3116";
	
	/** Valor que indica que no existe fraccionamiento para la serie que se esta liberando */
	private static final String NO_HAY_FRACCIONAMIENTO = "N";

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

	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;
	
	@EJB
	private ISeriesNngService seriesNngService;

	@EJB(name = "SolicitudesNngService")
    private ISolicitudesNngService solSolicitudesNng;

	@EJB(name = "NumeracionNoGeograficaFacade")
    private INumeracionNoGeograficaFacade numeracionNoGeograficaService;
	
	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;
	
	List<ProveedorConvenio> conveniosConcesionario = new ArrayList<ProveedorConvenio>();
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
        FormatoDTO H3116 = new FormatoDTO();
        H3116.setFormato(CODIGO_FORMATO);
        int ultimaFilaConDatos = 0;
        CatalogoCodigosPst codigoConcesionarioNuevo = null;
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
	        Cell celdaA7 = primerHoja.getRow(6).getCell(COLUMNA_A);
	        if (validaciones.validarCeldaTipoNumerico(celdaA7)) {
	        	ErroresFormato errorA7 = new ErroresFormato();
	        	errorA7.setError("Folio ventanilla sin valor numérico");
	        	errorA7.setDescripcion("La celda A7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorA7);
	        }
	        
	        /** la celda B7 debe de tener un valor de tipo fecha **/
	        Cell celdaB7 = primerHoja.getRow(6).getCell(COLUMNA_B);
	        if (validaciones.validarCeldaTipoFecha(celdaB7)) {
	        	ErroresFormato errorB7 = new ErroresFormato();
	        	errorB7.setError("Fecha solicitud sin valor tipo fecha");
	        	errorB7.setDescripcion("La celda B7 de la primera hoja debe tener un valor tipo fecha dd/mm/yyyy");
	            catalogoErrores.add(errorB7);
	        }
	        
	        /** la celda C7 debe de tener un valor de tipo FORMATO **/
	        Cell celdaC7 = primerHoja.getRow(6).getCell(COLUMNA_C);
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
	        Cell celdaD7 = primerHoja.getRow(6).getCell(COLUMNA_D);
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
		        	errorProveedor.setDescripcion("No se encontró el proveedor (celda D7) con el FET proporcionado");
		            catalogoErrores.add(errorProveedor);
		        }
	            
	        }
	   
	        /** la celda E7 debe estan en la base de datos **/
	        Cell celdaE7 = primerHoja.getRow(6).getCell(COLUMNA_E);
	        if (!validaciones.validaCeldaNombreProveedor(celdaE7)) {
	        	ErroresFormato errorE7 = new ErroresFormato();
	        	errorE7.setError("Nombre del proveedor inexistente");
	        	errorE7.setDescripcion("No se encontró el nombre del proveedor (celda E7)");
	            catalogoErrores.add(errorE7);
	        }
	        
	        /** la celda F7 debe de tener un valor numerico **/
	        Cell celdaF7 = primerHoja.getRow(6).getCell(COLUMNA_F);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaF7)) {
	            ErroresFormato errorF7 = new ErroresFormato();
	            errorF7.setError("Código IDO o IDA del proveedor cesionario sin valor numérico");
	            errorF7.setDescripcion("La celda F7 de la primera hoja debe tener un valor numérico");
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
					errorF7.setError("Error: El 'CÓDIGO IDO O IDA DEL PROVEEDOR QUE RECIBE LA NNGE' no corresponde con el FET o FER que recibe indicado");
					errorF7.setDescripcion("Validar que el Código IDO o IDA (celda F7) corresponda al FET o FER que recibe la NNGE (celda D7)");
					catalogoErrores.add(errorF7);
					}
	        }

	        /** la celda G7 debe estan en la base de datos **/
	        Cell celdaG7 = primerHoja.getRow(6).getCell(COLUMNA_G);
	        if (!validaciones.validaCeldaNombreProveedor(celdaG7)) {
	        	ErroresFormato errorG7 = new ErroresFormato();
	        	errorG7.setError("Nombre del cedente inexistente");
	        	errorG7.setDescripcion("No se encontró el nombre del cedente (celda G7)");
	            catalogoErrores.add(errorG7);
	        }

	        /** la celda H7 debe de tener un valor numerico **/
	        Cell celdaH7 = primerHoja.getRow(6).getCell(COLUMNA_H);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaH7)) {
	            ErroresFormato errorH7 = new ErroresFormato();
	            errorH7.setError("Código IDO o IDA del proveedor cedente sin valor numérico");
	            errorH7.setDescripcion("La celda H7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorH7);
	        }else {
				CatalogoCodigosPst proveedorSolicitanteIdoIda = null;
				celdaH7.setCellType(Cell.CELL_TYPE_STRING);
	        	BigDecimal idoIdaSolicitante = FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
				//proveedorSolicitanteIdoIda = this.proveedoresService.findCodigoPstByCodigo(idoIdaSolicitante);
	        	if(cedente!=null) {
	        		proveedorSolicitanteIdoIda = asigacionesService.getCodigoByFETAndCodigo(celdaC7.toString() ,idoIdaSolicitante);
	        		if(proveedorSolicitanteIdoIda!=null) {
	        			cedente = proveedorSolicitanteIdoIda.getPst();
	        			}
	        		}
				if ( Objects.isNull(proveedorSolicitanteIdoIda) || !Objects.equals(cedente.getId(), proveedorSolicitanteIdoIda.getPst().getId())){
					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("Error: El 'CÓDIGO IDO O IDA DEL PROVEEDOR QUE CEDE LA NNGE' no corresponde con el FET o FER que cede indicado");
					errorF7.setDescripcion("Validar que el Código IDO o IDA (celda H7) corresponda al FET o FER que cede la NNGE (celda C7)");
					catalogoErrores.add(errorF7);
					}
	        }

	        /** la celda I7 debe de tener un valor numerico **/
	        Cell celdaI7 = primerHoja.getRow(6).getCell(COLUMNA_I);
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
	        Cell celdaJ7 = primerHoja.getRow(6).getCell(COLUMNA_J);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaJ7)) {
	            ErroresFormato errorJ7 = new ErroresFormato();
	            errorJ7.setError("Código IDO o IDA que se asociará a la númeración sin valor numérico");
	            errorJ7.setDescripcion("La celda J7 de la primera hoja debe tener un valor numérico");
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
					errorF7.setDescripcion("Validar que el Código IDO o IDA (celda J7) corresponda al FET o FER que recibe la NNGE (celda D7)");
					catalogoErrores.add(errorF7);
					}
	        }
	        
	        
	        /** la celda K7 debe de tener un valor numerico **/
	        Cell celdaK7 = primerHoja.getRow(6).getCell(COLUMNA_K);
	        	
	        	if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaK7)) {
	 	            ErroresFormato errorK7 = new ErroresFormato();
	 	            errorK7.setError("Código IDO del concesionario de red sin valor numérico");
	 	            errorK7.setDescripcion("La celda K7 de la primera hoja debe tener un valor numérico");
	 	            catalogoErrores.add(errorK7);
	 	        } else {
	 	        	codigoConcesionarioNuevo = asigacionesService.getCodigoByCodigoTipoCodigo(
		        			new BigDecimal(celdaK7.getNumericCellValue()), new BigDecimal(CatalogoTipoCodigo.IDO_ID));
	 	        
	 	   		if (codigoConcesionarioNuevo==null) {
		        			ErroresFormato errorK7 = new ErroresFormato();
		        			errorK7.setError("Concesionario de red inexistente");
		        			errorK7.setDescripcion("No se encontro el concesionario de red (celda K7) activo en el sistema");
		        			catalogoErrores.add(errorK7);
				} else {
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
	        Cell celdaL7 = primerHoja.getRow(6).getCell(COLUMNA_L);
	        if (validaciones.validarCeldaTipoNumerico(celdaL7)) {
	            ErroresFormato errorL7 = new ErroresFormato();
	            errorL7.setError("Clave de servicios sin valor numérico");
	            errorL7.setDescripcion("La celda L7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorL7);
	        }
	        
	        Cell celdaM7 = primerHoja.getRow(6).getCell(COLUMNA_M);
	        /** La celda N7 debe tener un valor ACEPTO **/
	         if (!(celdaM7.getStringCellValue().trim().equalsIgnoreCase("NO") || celdaM7.getStringCellValue().trim().equalsIgnoreCase("SI"))) {
	        	ErroresFormato errorM7 = new ErroresFormato();
	        	errorM7.setError("Error: Celda sin valor “SI” o “NO”");
	        	errorM7.setDescripcion("La celda M7 contiene un valor diferente de “SI” o “NO”");
	            catalogoErrores.add(errorM7);
	        }

	        /** La celda N7 debe tener un valor ACEPTO **/
	        Cell celdaN7 = primerHoja.getRow(6).getCell(COLUMNA_N);
	        if (celdaN7.getStringCellValue().toUpperCase().trim().equalsIgnoreCase("NO ACEPTO")) {

	        	ErroresFormato errorN7 = new ErroresFormato();
	            errorN7.setError("Error: Celda con valor 'NO ACEPTO'");
	            errorN7.setDescripcion("La celda N7 de la primera hoja tiene el valor 'NO ACEPTO' "
	            		+ "por lo que no se puede llevar acabo el proceso de extracción y validación del formato");
	            catalogoErrores.add(errorN7);
	            archivo.close();

	            
	        } else if (!celdaN7.getStringCellValue().toUpperCase().trim().equalsIgnoreCase("ACEPTO")) {

	        	ErroresFormato errorN7 = new ErroresFormato();
	        	errorN7.setError("Error: Celda sin valor 'ACEPTO'");
	        	errorN7.setDescripcion("La celda N7 de la primera hoja debe tener el valor ACEPTO");
	            catalogoErrores.add(errorN7);
	        }
	        
	        //************************************************* SEGUNDA HOJA *************************************************/
	        segundaHoja = archivo.getSheetAt(1);
	        int recorrer=0;

	        for (int indiceFila = 2; indiceFila < segundaHoja.getLastRowNum(); indiceFila++) {
	        	
	        	 Row fila = segundaHoja.getRow(indiceFila);
		         Boolean celdaB = false;
		         Boolean celdaC = false;
		         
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
		         recorrer++; 
		         if (!celdaB && !celdaC && recorrer!=1) {
		        		
		            	ultimaFilaConDatos = indiceFila-1; //para saber cual fue la ultima fila con datos
		            	indiceFila = segundaHoja.getLastRowNum();
		
		         } else {
		        	 recorrer++;
		        	 //valida secuencial 
		        	 if (validaciones.validarCeldaTipoNumerico(fila.getCell(COLUMNA_A))) {
							ErroresFormato errorA = new ErroresFormato();
							errorA.setError(String.format("Número consecutivo sin valor numérico", (indiceFila+1)));
							errorA.setDescripcion("La celda A" + (indiceFila + 1) + " de la segunda hoja debe tener un valor numérico");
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
		        	 
		        	 //COLUMNA (B) - Validamos la informacion de la segunda columna (B) donde se encuentra la numeracion
		        	 /** la celda B# debe de tener un valor de tipo NUMERICO **/
		        	 Cell celdaBx = fila.getCell(COLUMNA_B);
		        	 if (validaciones.validarCeldaTipoNumerico(celdaBx)) {
		        		 ErroresFormato errorB = new ErroresFormato();
		        		 errorB.setError("Número No Geográfico Específico sin valor numérico");
		        		 errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja 2 debe ser numérico");
		        		 catalogoErrores.add(errorB);
		        	 } else {
		        		 /** la celda B# debe de tener un valor de longitug 3*/
		        		 if (validaciones.validarLongitud10Digitos(celdaBx)) {
		        			 ErroresFormato errorB = new ErroresFormato();
		        			 errorB.setError("Número No Geográfico Específico sin longitud de 10 digitos");
		        			 errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja 2 debe tener una longitud de 10");
		        			 catalogoErrores.add(errorB);
		        		 }
		        	 }
		        	 
		        	 //COLUMNA (C) - Validamos la informacion de la segunda columna (C) donde se encuentra el CLIENTE
			         /** la celda C# debe de tener un valor de tipo NUMERICO **/
			         Cell celdaCx = fila.getCell(COLUMNA_C);
			         if (validaciones.validaSINull(celdaCx)){
							ErroresFormato errorA7 = new ErroresFormato();
							errorA7.setError("Nombre del cliente no informado");
							errorA7.setDescripcion("El campo C"+(indiceFila+1)+" de la hoja 2 viene vacío");
							catalogoErrores.add(errorA7);
						}
	             	//Si ya hubo errores en el formato ya no continuamos con las validaciones de la BD porque todas van a salir mal
		           	if (!catalogoErrores.isEmpty()) {
		           		continue;
		           	}
		           	
		           	//VALIDACIONES SOBRE LA NUMERACION COMPLETA DE LA FILA
	            	celdaBx.setCellType(Cell.CELL_TYPE_STRING);
	            	celdaCx.setCellType(Cell.CELL_TYPE_STRING);
	            	this.validarNumeracionesSolicitadasParaCesionar(
	            			celdaBx.getStringCellValue(), cedente, catalogoErrores, indiceFila,celdaCx);
		         }
	        }

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CESION NUMEROS NO GEOGRAFICOS ESPECIFICOS) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3116.setErrores(catalogoErrores);
            archivo.close();

        	return H3116;
        }
        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());


        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {
        	
        	archivo.close();
        	H3116.setErrores(catalogoErrores);

        	return H3116;
        }

        try {

        	SolicitudCesionEspecificosNng solicitudCesion = (SolicitudCesionEspecificosNng)cargaAutoEntity.getSolicitud();
        	List<CesionSolicitadaEspecificosNng> cesionesSolicitadas = new ArrayList<CesionSolicitadaEspecificosNng>();
        	
        	//CENDENTE Y SU REPRESENTANTE
        	solicitudCesion.setProveedorSolicitante(cedente);
        	List<Contacto> representantesLegales = proveedoresService.getRepresentantesLegales("RL",cedente.getId());
        	solicitudCesion.setRepresentanteLegal(representantesLegales.get(0));
        	
        	//FET CEDENTE
        	solicitudCesion.setFET(primerHoja.getRow(6).getCell(COLUMNA_C).toString());
        	
        	//CESIONARIO Y SU REPRSENTANTE
        	solicitudCesion.setProveedorCesionario(solicitanteCesionario);
        	representantesLegales = proveedoresService.getRepresentantesLegales("RL",solicitanteCesionario.getId());
        	solicitudCesion.setRepresentanteLegalCesionario(representantesLegales.get(0));
        	
        	//FET CESIONARIO
        	solicitudCesion.setFETCesionario(primerHoja.getRow(6).getCell(COLUMNA_D).toString());
        	
        	//TIPO DE NUMERACION - Indica que es una solicitud de liberación de numeración por bloque
        	solicitudCesion.setTipoNumeracion(SolicitudCesionEspecificosNng.TIPO_NUMERACION_ESPECIFICA);
        	
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = numeracionNoGeograficaService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitudCesion.setClasificacionArchivistica(clasArch);

        	
        	//NUMERACIONES
            int columnaB = 1;
            int columnaC = 2;
            
            for (int i = 2; i <= ultimaFilaConDatos; i++) {
            	
            	Row fila = segundaHoja.getRow(i);
            	CesionSolicitadaEspecificosNng nngCesionSolicitada = new CesionSolicitadaEspecificosNng();
            	
            	//SOLICITUD
            	nngCesionSolicitada.setSolicitudCesionEspecificos(solicitudCesion);
            	
            	//NUMERACION
            	Cell celdaBx = fila.getCell(columnaB);
                String valorNumeracionI = celdaBx.getStringCellValue();
                Map<String,String> numeracionDescompuestaI = this.descomponerNumeracion(valorNumeracionI);
                BigDecimal clave = new BigDecimal(numeracionDescompuestaI.get("CLAVE"));
                BigDecimal idSerie = new BigDecimal(numeracionDescompuestaI.get("SNA"));
                String cadenaNumeracion = numeracionDescompuestaI.get("NUMERACION");
                
                //NUMERACION FINAL - COLUMNA (C)
            	Cell celdaCx = fila.getCell(columnaC);
                String cliente = celdaCx.getStringCellValue();

                //CLAVE
                nngCesionSolicitada.setIdClaveServicio(clave);

                //SERIE
                nngCesionSolicitada.setSna(idSerie);
                
                //NUMERACION INICIAL
                nngCesionSolicitada.setNumInicio(cadenaNumeracion);
                
                //NUMERACION FINAL
                nngCesionSolicitada.setNumFinal(cadenaNumeracion);

                //CLIENTE
                nngCesionSolicitada.setCliente(cliente);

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
                nngCesionSolicitada.setProveedorConcesionario(concesionarioRed);

                //INFORMACION DEL RANGO SERIE
                this.obtenerInformacionRangoSerieParaLaNumeracion(nngCesionSolicitada);
                
                cesionesSolicitadas.add(nngCesionSolicitada);
            }
            
            solicitudCesion.setCesionesSolicitadasEspecificos(cesionesSolicitadas);
            //solSolicitudesNng.saveSolicitudCesionEspecificos(solicitudCesion);
            cargaAutoEntity.setSolicitud(solicitudCesion);
        	
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CESION NUMEROS NO GEOGRAFICOS ESPECIFICOS) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);
        	
        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3116.setErrores(catalogoErrores);
            archivo.close();

        	return H3116;
        }
        
        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);
        
        return H3116;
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
	private void obtenerInformacionRangoSerieParaLaNumeracion(CesionSolicitadaEspecificosNng numeracionSolicitada) throws Exception {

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
				numeracionSolicitada.setNumOficioAsigRango(rangoSerie.getOficioAsignacion());
				numeracionSolicitada.setIda(numeracionSolicitada.getProveedorCesionario().getIda());
				break;

			}
		}
		
		//Validamos que se haya encontrado la información si no tiramos una excepcion (en base al valor de fraccionamiento_rango)
		if (numeracionSolicitada.getFraccionamientoRango() == null || numeracionSolicitada.getFraccionamientoRango().isEmpty()) {

			throw new Exception(
					"NO SE ENCONTRO LA INFORMACIÓN de la numeración que se quiere cesionar, " +
							"aun que ya paso la validación, datos: CLAVE " + numeracionSolicitada.getIdClaveServicio() + " SERIE " + numeracionSolicitada.getSna());
		}
	}
	
	/**
	 * Método para validar la información del formato en cuanto a la numeración que se piden liberar
	 * @param celdaCx 
	 * 
	 * @param numeracionCompleta: cadena que contiene la numeración completa a 10 dígitos
	 * @throws Exception: Excepcion no controlada
	 */
	private void validarNumeracionesSolicitadasParaCesionar(String numeracionCompleta, Proveedor asignatario, List<ErroresFormato> catalogoErrores, int fila, Cell celdaCx) {

		//1.- Descomponemos la numeracion
		Map<String,String> numeracionDescompuesta = this.descomponerNumeracion(numeracionCompleta);
        BigDecimal clave = new BigDecimal(numeracionDescompuesta.get("CLAVE"));
        BigDecimal idSerie = new BigDecimal(numeracionDescompuesta.get("SNA"));
        String cadenaNumeracion = numeracionDescompuesta.get("NUMERACION");
        String clienteNombre = celdaCx.getStringCellValue();

        //2.- Buscamos el registro de la numeración
        RangoSerieNng rangoSerie = seriesNngService.getRangoSerieByFraccionH3116(clave, idSerie, cadenaNumeracion, cadenaNumeracion, asignatario,clienteNombre);
        if (rangoSerie != null ) {
            CesionSolicitadaNng cesionSolicitadaNng = seriesNngService.getCesionSolicitadaNngbyIdSolicitud(rangoSerie.getSolicitud().getId(), clave, idSerie, asignatario,
            		String.valueOf(numeracionDescompuesta.get("NUMERACION")),String.valueOf(numeracionDescompuesta.get("NUMERACION"))); 
            boolean tipoSoliCesion = rangoSerie.getSolicitud().getTipoSolicitud().getCdg().equals(22);
            boolean iguales=false;
            if(cesionSolicitadaNng!=null) {
            	iguales = cesionSolicitadaNng.getProveedorCesionario().getId().equals(asignatario.getId());
            }           
            boolean asignacion = rangoSerie.getSolicitud().getTipoSolicitud().getCdg().equals(7);
            if(!asignacion) {
            	if(!(iguales && tipoSoliCesion)) {
            	ErroresFormato error = new ErroresFormato();
            	error.setError("Error: Numeración no geográfica específica no encontrada");
            	error.setDescripcion("La numeración específica de la fila " + (fila+1) + " de la hoja 2" + "  solicitada para ceder no se encuentra registrada en el sistema o no esta asignada al proveedor");
            	catalogoErrores.add(error);
                return;
                }
            }
        }
        //3.- Validamos que al menos encuentre un registro si no terminamos el proceso
        if (rangoSerie == null ) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Error: Numeración no geográfica específica no encontrada");
        	error.setDescripcion("La numeración específica de la fila "+(fila+1)+" de la hoja 2 solicitada para ceder no se encuentra " +
        				"registrada en el sistema o no esta asignada al proveedor");
        	catalogoErrores.add(error);
            return;
        }
	}
}
