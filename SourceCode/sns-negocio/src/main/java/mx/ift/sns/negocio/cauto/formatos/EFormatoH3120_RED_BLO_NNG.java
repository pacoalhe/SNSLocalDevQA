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
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosRedBloNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedBloNng;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.ProveedorConvenio;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoRedistribucionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase de implementación que contiene la lógica para el procesamiento del
 * formato H3120 que pertenece al cambio de concesionario de red para NNG por Bloque
 * 
 * @author Roberto Shirasago
 * @since 12 de febrero de 2024
 */
public class EFormatoH3120_RED_BLO_NNG implements Serializable { 

	/**
	 * Identificador único de clase para serializar el objeto.
	 */
	private static final long serialVersionUID = 93455633962213264L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3130.class);

	/** Código del formato de asignación de numeraciones */
	private static final String CODIGO_FORMATO = "H3120";

	/** Valor que indica que no existe fraccionamiento para la serie que se esta cambiando */
	private static final String NO_HAY_FRACCIONAMIENTO = "N";
	
	/** Valor que indica que existe fraccionamiento para la serie que se esta cambiando */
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
	private static final int COLUMNA_L = 11;

	/** Posiciones de las filas*/
	private static final int FILA_CON_DATOS_7 = 6;

	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;

	@EJB(name = "NumeracionNoGeograficaFacade")
    private INumeracionNoGeograficaFacade nngService;

	@EJB
	private ISeriesNngService seriesNngService;

	/** Servicio de códigos de PST. */
	@EJB
	private IAsignacionCodIdnService codigosPstService;
	
	
	
	/**
	 * Método que procesa el eformato H3121 de integración de códigos IDO/IDD este
	 * método es llamado por medio de un job para su ejecución.
	 * 
	 * @param file:        el archivo excel del eFormato
	 * @param idSolicitud: identificador del registro de la solicitud
	 * @return FormatoDTO: objeto con los datos del formato procesado
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormato(FileInputStream file, CargaAutoEntity cargaAutoEntity) throws Exception {

		LOGGER.info("Inicio del procesamiento del eFormato "+CODIGO_FORMATO);

		List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
		ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
        Workbook archivo = new XSSFWorkbook(file);
        Proveedor proveedorSolicitante = null;
        Proveedor solicitanteCesionario  = null;
        CatalogoCodigosPst codigoSolicitante = null;
        CatalogoCodigosPst codigoConcesionarioActual = null;
        CatalogoCodigosPst codigoConcesionarioNuevo = null;
        List<ProveedorConvenio> conveniosConcesionario = new ArrayList<ProveedorConvenio>();
        List<ProveedorConvenio> conveniosConcesionario2 = new ArrayList<ProveedorConvenio>();
        Sheet primerHoja = null;
        Sheet terceraHoja = null;
        FormatoDTO H3120 = new FormatoDTO();
        H3120.setFormato(CODIGO_FORMATO);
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
	        	proveedorSolicitante = proveedoresService.getProveedorByFET(celdaC7.toString());
	        	
	        	if (proveedorSolicitante == null) {
		        	ErroresFormato errorProveedor = new ErroresFormato();
		        	errorProveedor.setError("Proveedor inexistente");
		        	errorProveedor.setDescripcion("No se encontro el proveedor (celda C7) con el FET proporcionado, verifique la información");
		            catalogoErrores.add(errorProveedor);
		            archivo.close();

		        	return H3120;
		        }
	        	// metodo para validar el nombre del archivo contra el FET registrado en la celda C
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

	        /** la celda D7 debe estan en la base de datos **/
	        Cell celdaD7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_D);
	        if (!validaciones.validaCeldaNombreProveedor(celdaD7)) {
	        	ErroresFormato errorD7 = new ErroresFormato();
	        	errorD7.setError("Nombre del proveedor inexistente");
	        	errorD7.setDescripcion("No se encontro el nombre del proveedor (celda D7)");
	            catalogoErrores.add(errorD7);
	        }
	        
	        /** la celda E7 debe de tener un valor numerico **/
	        Cell celdaE7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_E);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaE7)) {
	            ErroresFormato errorE7 = new ErroresFormato();
	            errorE7.setError("Código IDO o IDA del proveedor solicitante sin valor numérico");
	            errorE7.setDescripcion("La celda E7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorE7);
	        } else {
	        	
	        	codigoSolicitante = codigosPstService.getCodigoByFETAndCodigo(
	        			celdaC7.getStringCellValue(), new BigDecimal(celdaE7.getNumericCellValue()));
	        	
	        	if (codigoSolicitante ==  null) {
	        		ErroresFormato errorE7 = new ErroresFormato();
	        		errorE7.setError("El 'CÓDIGO IDO O IDA DEL SOLICITANTE QUE RECIBE No corresponde con el FET o FER que recibe indicado");
	        		errorE7.setDescripcion("Validar que el Código IDO o IDA (celda E7) corresponda al FET o FER que recibe (celda C7)");
		            catalogoErrores.add(errorE7);
	        	} else {
	        		
	        		//validacion M21 concesión celda E
	        		if (codigoSolicitante.getConcesionVigente()== null || !codigoSolicitante.getConcesionVigente()){
	        			ErroresFormato errorE7 = new ErroresFormato();
		        		errorE7.setError("El código IDA no corresponde con el FET o FER del solicitante o no tiene concesión vigente");
		        		errorE7.setDescripcion("Validar que el código IDA (celda E7) corresponda al FET o FER del solicitante (celda C7) y que tenga concesión vigente");
			            catalogoErrores.add(errorE7);
	        		}
	        		
	        		else if (codigoSolicitante.getPst().getId().compareTo(proveedorSolicitante.getId()) != 0) {
	        			ErroresFormato errorE7 = new ErroresFormato();
		        		errorE7.setError("Código IDO no registrado al proveedor en el sistema");
		        		errorE7.setDescripcion("El IDO del proveedor solicitante (celda E7) no se encuentra relacionado al proveedor solicitante"
		        				+ ", se encuentra ligado a otro proveedor: " + codigoSolicitante.getPst().getNombre());
			            catalogoErrores.add(errorE7);
	        		}
	        	}
	        }
	        
	        /** la celda F7 debe estan en la base de datos **/
	        Cell celdaF7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_F);
	        if (!validaciones.validaCeldaNombreProveedor(celdaF7)) {
	        	ErroresFormato errorF7 = new ErroresFormato();
	        	errorF7.setError("Nombre del concesionario de red inexistente");
	        	errorF7.setDescripcion("No se encontro el nombre del concesionario de red actual (celda F7)");
	            catalogoErrores.add(errorF7);
	        }

	        /** la celda G7 debe de tener un valor numerico **/
	        Cell celdaG7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_G);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaG7)) {
	            ErroresFormato errorG7 = new ErroresFormato();
	            errorG7.setError("Código IDO del concesionario de red actual sin valor numérico");
	            errorG7.setDescripcion("La celda G7 de la primera hoja debe de ser tener un valor numérico");
	            catalogoErrores.add(errorG7);
	        } else {
	        	
	        	codigoConcesionarioActual = codigosPstService.getCodigoByCodigoTipoCodigo(
	        			new BigDecimal(celdaG7.getNumericCellValue()), new BigDecimal(CatalogoTipoCodigo.IDO_ID));
	        	
	        	if (codigoConcesionarioActual == null || !validaciones.equalsIgnorandoAcentos(codigoConcesionarioActual.getPst().getNombre(),celdaF7.getStringCellValue())) {
	        		ErroresFormato errorG7 = new ErroresFormato();
	        		errorG7.setError("El 'CÓDIGO IDO O IDA DEL CEDENTE DE LA NUMERACIÓN' QUE SE ASOCIARÁ AL CÓDIGO SOLICITANTE no corresponde con el FET o FER que cede");
	        		errorG7.setDescripcion("Validar que el Código IDO o IDA (celda G7) corresponda al NOMBRE, DENOMINACIÓN O RAZÓN SOCIAL ASOCIADA AL FET o FER que cede la numeración (celda F7)");
		            catalogoErrores.add(errorG7);
	        	}
	        }

	        /** la celda H7 debe estar llena **/
	        Cell celdaH7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_H);
	        if (!validaciones.validaCeldaNombreProveedor(celdaH7)) {
	        	ErroresFormato errorH7 = new ErroresFormato();
	        	errorH7.setError("Nombre del concesionario de red inexistente");
	        	errorH7.setDescripcion("No se encontro el nombre del concesionario de red actual (celda H7)");
	            catalogoErrores.add(errorH7);
	        }

	        /** la celda I7 debe de tener un valor numerico **/
	        Cell celdaI7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_I);
	        if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaI7)) {
	            ErroresFormato errorI7 = new ErroresFormato();
	            errorI7.setError("Código IDO del concesionario de red actual sin valor numérico");
	            errorI7.setDescripcion("La celda I7 de la primera hoja debe de ser tener un valor numérico");
	            catalogoErrores.add(errorI7);
	        } else {
	        	
	        	codigoConcesionarioNuevo = codigosPstService.getCodigoByCodigoTipoCodigo(
	        			new BigDecimal(celdaI7.getNumericCellValue()), new BigDecimal(CatalogoTipoCodigo.IDO_ID));
	        	
	        	if (codigoConcesionarioNuevo ==  null || !validaciones.equalsIgnorandoAcentos(codigoConcesionarioNuevo.getPst().getNombre(),celdaH7.getStringCellValue()))  {
	        		ErroresFormato errorI7 = new ErroresFormato();
	        		errorI7.setError(" El 'CÓDIGO IDO O IDA DEL SOLICITANTE QUE RECIBE No corresponde con el NOMBRE que recibe indicado.");
	        		errorI7.setDescripcion("Validar que el Código IDO o IDA (celda I7) corresponda al NOMBRE, DENOMINACIÓN O RAZÓN SOCIAL que recibe (celda H7)");
		            catalogoErrores.add(errorI7);
	        	} else {

	        		// SE RECUPERA FET DELA CELDA G7 "CONCESIONARIO DE RED AL CUAL TIENE ASOCIADA LA NUMERACIÓN QUE SE DESEA CAMBIAR DE CÓDIGO IDO"
	        		// POSTERIORMENTE SE VALIDAD SI EXISTE
	        		if(codigoConcesionarioActual.getFet()!=null && codigoConcesionarioActual.getFet() != "".trim()){
	        			
			        	if (proveedorSolicitante == null) {
				        	ErroresFormato errorProveedor = new ErroresFormato();
				        	errorProveedor.setError("Proveedor inexistente");
				        	errorProveedor.setDescripcion("No se encontro el proveedor (celda C7) con el FET proporcionado, verifique la información");
				            catalogoErrores.add(errorProveedor);
				        }else {
				        	
				        	boolean noConvenios = true;
				        	
				        	String fetCesionarioCeldaG = codigoConcesionarioActual.getFet().toString();
		        			solicitanteCesionario = proveedoresService.getProveedorByFET(fetCesionarioCeldaG);
				        	
				        	if (solicitanteCesionario != null) {
								if (celdaC7 != null && solicitanteCesionario != null) {
									if ((celdaC7.toString().contains("CO") && solicitanteCesionario.toString().contains("CO")) // LOS 2 SON MAYORISTAS
											|| (celdaC7.toString().contains("AU") && solicitanteCesionario.toString().contains("CO"))
											|| (celdaC7.toString().contains("PE") && solicitanteCesionario.toString().contains("CO"))
											) {
										if (Objects.equals(codigoConcesionarioNuevo.getPst().getId(),
												solicitanteCesionario.getId())) {
											noConvenios = false;
										}
									}
									
									if (noConvenios) {
										conveniosConcesionario = nngService
												.findConveniosByComercializadorAndConcesionario(
														codigoConcesionarioNuevo.getPst(), proveedorSolicitante);

										
										if (conveniosConcesionario.isEmpty()) {
											ErroresFormato errorI7_ = new ErroresFormato();
											errorI7_.setError("Error: No convenios registrados con el concesionario de red a cambiar");
											errorI7_.setDescripcion("Validar que el código IDO (celda I7) se corresponde al del concesionario mayorista que otorga el convenio y este vigente");
											catalogoErrores.add(errorI7_);
										} 

									}
									
									/*
									if (noConvenios) {
										//proveedorSolicitante // celda c
										//codigoConcesionarioActual.getPst(); celda g
										//codigoConcesionarioNuevo.getPst(); // celda I	
										
										conveniosConcesionario = proveedoresService.findConveniosH3120(proveedorSolicitante);
										
										boolean tieneConvenio = false;
										boolean tieneConvenio2 = false;
										for(ProveedorConvenio prov : conveniosConcesionario) {
											
											for(CatalogoCodigosPst cat : prov.getProveedorConcesionario().getCodigosPst()) {
												
												if(cat.getCodigo().equals(codigoConcesionarioActual.getCodigo()) 
														&& cat.getTipoCodigo().getTipoCodigo().equals(CatalogoTipoCodigo.IDO_STR)) {
													tieneConvenio = true;

												}
												
												if(cat.getCodigo().equals(codigoConcesionarioNuevo.getCodigo()) 
														&& cat.getTipoCodigo().getTipoCodigo().equals(CatalogoTipoCodigo.IDO_STR)) {
													tieneConvenio2 = true;
												}
												
												if(tieneConvenio2 && tieneConvenio) {
													break;
												}
											}
										}
										
										if (!tieneConvenio || !tieneConvenio2) {
											ErroresFormato errorI7_ = new ErroresFormato();
											errorI7_.setError("Error: No convenios registrados con el concesionario de red a cambiar");
											errorI7_.setDescripcion("Validar que el código IDO (celda I7) se corresponde al del concesionario mayorista que otorga el convenio y este vigente");
											catalogoErrores.add(errorI7_);
										}
									}*/
								}
							}
				        }
	        		}else {
	        			ErroresFormato errorProveedor2 = new ErroresFormato(); // nuevo
	        			errorProveedor2.setError("Proveedor inexistente");
	        			errorProveedor2.setDescripcion("No se encontro el proveedor (celda G7) con el IDO proporcionado, verifique la información");
			            catalogoErrores.add(errorProveedor2);
	        		}
	        		
//	        		conveniosConcesionario = nngService.findConveniosByComercializadorAndConcesionario(codigoConcesionarioNuevo.getPst(), proveedorSolicitante);
//	        		
//	        		if (conveniosConcesionario.isEmpty()) {
//	        			ErroresFormato errorI7 = new ErroresFormato();
//		        		errorI7.setError("No convenios registrados con el concesionario de red a cambiar");
//		        		errorI7.setDescripcion("Validar que el código IDO (celda I7) se corresponde al del concesionario mayorista que otorga el convenio y este vigente");
//			            catalogoErrores.add(errorI7);
//	        		}
	        	}
	        }
        	
	        /** La celda L7 debe tener un valor ACEPTO **/
	        Cell celdaL7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_L);
	        if (celdaL7.getStringCellValue().trim().equalsIgnoreCase("NO ACEPTO")) {

	        	ErroresFormato errorL7 = new ErroresFormato();
	        	errorL7.setError("Celda con valor 'NO ACEPTO'");
	        	errorL7.setDescripcion("La celda L7 de la primera hoja tiene el valor 'NO ACEPTO' "
	            		+ "por lo que no se puede llevar acabo el proceso de extracción y validación del formato");
	            catalogoErrores.add(errorL7);
	            archivo.close();

	        	return H3120;

	        } else if (!celdaL7.getStringCellValue().trim().equalsIgnoreCase("ACEPTO")) {

	        	ErroresFormato errorL7 = new ErroresFormato();
	        	errorL7.setError("Celda sin valor 'ACEPTO'");
	        	errorL7.setDescripcion("La celda L7 de la primera hoja debe tener el valor ACEPTO");
	            catalogoErrores.add(errorL7);
	        }
	        
	        //************************************************* TERCERA HOJA *************************************************/
	        terceraHoja = archivo.getSheetAt(2);
	        boolean hojaconDatos = false;
	        int recorrer = 0 ;

	        for (int indiceFila = 2; indiceFila <= terceraHoja.getLastRowNum(); indiceFila++) {

	        	Row fila = terceraHoja.getRow(indiceFila);
	            Boolean celdaB = false;
	            Boolean celdaC = false;

	            try{ 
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
	            recorrer ++;
	            if (!celdaB && !celdaC && recorrer != 1/*&& indiceFila > 2*/) {
	            	
	            	ultimaFilaConDatos = indiceFila-1; //para saber cual fue la ultima fila con datos
	            	indiceFila = terceraHoja.getLastRowNum();
	
	            } else {
	            	hojaconDatos = true;
	            	recorrer ++;
	            	//Secuancial y consecutivo- Inicio PGAJ Softtek
	            	//valida secuencial 
		        	 if (validaciones.validarCeldaTipoNumerico(fila.getCell(COLUMNA_A))) {
							ErroresFormato errorA = new ErroresFormato();
							errorA.setError(String.format("Numero consecutivo sin valor numérico, %d", (indiceFila+1)));
							errorA.setDescripcion("La celda A" + (indiceFila + 1) + " de la tercera hoja debe de ser numérico");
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
	            	//Secuancial y consecutivo- Fin PGAJ Softtek
	            	
	            	//COLUMNA (B) - Validamos la informacion de la segunda columna (B) donde se encuentra la numeracion FINAL
			        /** la celda B# debe de tener un valor de tipo NUMERICO **/
			        Cell celdaBx = fila.getCell(COLUMNA_B);
			        if (validaciones.validarCeldaTipoNumerico(celdaBx)) {
	             		ErroresFormato errorB = new ErroresFormato();
	             		errorB.setError("Número inicial sin valor numérico");
	             		errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja 3 debe ser numérico");
	                    catalogoErrores.add(errorB);
	                } else if (validaciones.validarLongitud10Digitos(celdaBx)) {
	                		/** la celda B# debe de tener un valor de longitug 10*/
	                		ErroresFormato errorB = new ErroresFormato();
	                		errorB.setError("Número inicial sin longitud de 10 dígitos");
	                		errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja 3 debe tener una longitud de 10");
	                		catalogoErrores.add(errorB);

	                	}else if (validaciones.validarValorTerminaEn000o999(celdaBx)) {
	                		//Revisar validacion mil con valores de celdas
	                		ErroresFormato errorB = new ErroresFormato();
	                		errorB.setError("Total numeración sin valor múltiplo de 1000");
	                		errorB.setDescripcion("El campo B"+(indiceFila+1)+" de la hoja Tabla_NNG_Cambio_IDO su numeración de NNGB no se encuentra en rangos de millar");
	                		catalogoErrores.add(errorB);
	                }
	             	
	             	//COLUMNA (C) - Validamos la informacion de la segunda columna (C) donde se encuentra la numeracion FINAL
			        /** la celda C# debe de tener un valor de tipo NUMERICO **/
			        Cell celdaCx = fila.getCell(COLUMNA_C);
			        if (validaciones.validarCeldaTipoNumerico(celdaCx)) {
	             		ErroresFormato errorC = new ErroresFormato();
	             		errorC.setError("Número final sin valor numérico");
	             		errorC.setDescripcion("La celda C"+(indiceFila+1)+" de la hoja 3 debe ser numérico");
	                    catalogoErrores.add(errorC);
	                } else if (validaciones.validarLongitud10Digitos(celdaCx)) {
	                		/** la celda C# debe de tener un valor de longitug 10*/
	                		ErroresFormato errorC = new ErroresFormato();
	                		errorC.setError("Número final sin longitud de 10 digitos");
	                		errorC.setDescripcion("La celda C"+(indiceFila+1)+" de la hoja 3 debe tener una longitud de 10");
	                		catalogoErrores.add(errorC);

	                } else if (validaciones.validarValorTerminaEn000o999(celdaCx)) { 
	                		//Revisar validacion mil con valores de celdas
	                		ErroresFormato errorC = new ErroresFormato();
	                		errorC.setError("Total numeración sin valor múltiplo de 1000");
	                		errorC.setDescripcion("El campo C"+(indiceFila+1)+" de la hoja Tabla_NNG_Cambio_IDO su numeración de NNGB no se encuentra en rangos de millar");
	                		catalogoErrores.add(errorC);
	                }
	    

	             	//Si ya hubo errores en el formato ya no continuamos con las validaciones de la BD porque todas van a salir mal
		           	if (!catalogoErrores.isEmpty()) {
		           		continue;
		           	}
		           	
		           	//VALIDACIONES SOBRE LA NUMERACION COMPLETA DE LA FILA
	            	celdaBx.setCellType(Cell.CELL_TYPE_STRING);
	            	celdaCx.setCellType(Cell.CELL_TYPE_STRING);
	            	this.validarNumeracionesSolicitadasParaRedistribuir(celdaBx.getStringCellValue(), 
	            			celdaCx.getStringCellValue(), proveedorSolicitante, catalogoErrores, codigoConcesionarioActual, indiceFila);
	            }
	        }
	        
//	        if (!hojaconDatos){
//        		ErroresFormato errorB = new ErroresFormato();
//         		errorB.setError("Hoja 3 sin valor");
//         		errorB.setDescripcion("No se encontraron registros");
//         		catalogoErrores.add(errorB); 
//        		}
	        
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CAMBIO DE RED NN) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3120.setErrores(catalogoErrores);
            archivo.close();

        	return H3120;
        }
        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());

        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {
        	
        	archivo.close();
        	H3120.setErrores(catalogoErrores);
        	
        	return H3120;
        }

        try {
        	
        	SolicitudIntegracionCIRRedBloNng solicitudRed = (SolicitudIntegracionCIRRedBloNng)cargaAutoEntity.getSolicitud();
        	List<IntegracionCIRSolicitadosRedBloNng> numeraciones = new ArrayList<IntegracionCIRSolicitadosRedBloNng>();
 
        	//ID_TRAMITE_CONTROL
        	solicitudRed.setIdTramiteControl(new BigDecimal(primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_A).getNumericCellValue()));
        	
        	//FET 
        	solicitudRed.setFET(primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_C).toString());

        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = nngService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitudRed.setClasificacionArchivistica(clasArch);

            //NUMERACIONES
            for (int i = 2; i <= ultimaFilaConDatos; i++) {

            	Row fila = terceraHoja.getRow(i);
            	IntegracionCIRSolicitadosRedBloNng numeracion = new IntegracionCIRSolicitadosRedBloNng();

            	//NUMERACION INICIO - COLUMNA (B)
	            Cell celdaB = fila.getCell(COLUMNA_B);
	            String valorNumeracionI = celdaB.getStringCellValue();
	            Map<String,String> numeracionDescompuestaI = this.descomponerNumeracion(valorNumeracionI);
	            BigDecimal claveI = new BigDecimal(numeracionDescompuestaI.get("CLAVE"));
	            BigDecimal idSerieI = new BigDecimal(numeracionDescompuestaI.get("SNA"));
	            String cadenaNumeracionI = numeracionDescompuestaI.get("NUMERACION");
	            int numeracionInicioI = Integer.valueOf(cadenaNumeracionI);
	            
	            //NUMERACION FIN - COLUMNA (C)
	            Cell celdaC = fila.getCell(COLUMNA_C);
	            String valorNumeracionF = celdaC.getStringCellValue();
	            Map<String,String> numeracionDescompuestaF = this.descomponerNumeracion(valorNumeracionF);
	            String cadenaNumeracionF = numeracionDescompuestaF.get("NUMERACION");
	            int numeracionFinal = Integer.valueOf(cadenaNumeracionF);

	            //NUMERACION - SERIE
	            RangoSerieNng rangoSerie = seriesNngService.getRangoSerieByFraccion(claveI, idSerieI, cadenaNumeracionI, cadenaNumeracionF, proveedorSolicitante);

	            //NUMERACION - SOLICITUD
	            numeracion.setSolicitudIntegracionRedBloNng(solicitudRed);

	            //NUMERACION - CLAVE
	            numeracion.setIdClaveServicio(claveI);

	            //NUMERACION - SERIE/SNA
	            numeracion.setSna(idSerieI);

	            //NUMERACION - INICIO
	            numeracion.setNumInicio(cadenaNumeracionI);

	            //NUMERACION - FIN
	            numeracion.setNumFinal(cadenaNumeracionF);

	            //NUMERACION - CONSECUTIVO ASIGNACION
	            numeracion.setConsecutivoAsignacion(rangoSerie.getConsecutivoAsignacion());

	            //NUMERACION - FECHA ASIGNACION
	            numeracion.setFechaAsignacion(rangoSerie.getFechaAsignacion());

	            //NUMERACION - CLIENTE
	            numeracion.setCliente(rangoSerie.getCliente());

	            //NUMERACION - FRACCIONAMIENTO_RANGO
				if (numeracionInicioI == rangoSerie.getNumInicioAsInt()
				&& numeracionFinal == rangoSerie.getNumFinalAsInt()) {
					numeracion.setFraccionamientoRango(NO_HAY_FRACCIONAMIENTO);
				} else if (
				   numeracionInicioI >= rangoSerie.getNumInicioAsInt()
				&& numeracionInicioI < rangoSerie.getNumFinalAsInt()
				&& numeracionFinal <= rangoSerie.getNumFinalAsInt()
				&& numeracionFinal > rangoSerie.getNumInicioAsInt()) {
					numeracion.setFraccionamientoRango(SI_HAY_FRACCIONAMIENTO);
				}
	            
	            //NUMERACION - OFICIO ASIGNACION
	            numeracion.setOficioAsignacion(rangoSerie.getOficioAsignacion());

	            //NUMERACION - SOLICITANTE
	            numeracion.setProveedorSolicitante(proveedorSolicitante);
	            
	            //NUMERACION - CODIGO PST SOLICITANTE
	            numeracion.setCodigoPst(codigoSolicitante);

	            //NUMERACION - CONCESIONARIO DE RED
	            numeracion.setProveedorConcesionario(codigoConcesionarioNuevo.getPst());

	            //NUMERACION - CODIGO PST CONCESIONARIO DE RED
	            numeracion.setCodigoConcesionario(codigoConcesionarioNuevo);

	            //NUMERACION - ESTATUS
	            EstadoRedistribucionSolicitada estatus = new EstadoRedistribucionSolicitada();
	            estatus.setCodigo(EstadoRedistribucionSolicitada.PENDIENTE);
	            estatus.setDescripcion(EstadoRedistribucionSolicitada.PENDIENTE_STR);
	            numeracion.setEstatus(estatus);

	            numeraciones.add(numeracion);
            }

            solicitudRed.setIntegracionCIRSolicitadosRedBloNng(numeraciones);
            //nngService.saveSolicitudConRedBloNng(solicitudRed);
            cargaAutoEntity.setSolicitud(solicitudRed);
        	
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CANCELACION DE NUMERACIONES POR BLOQUE) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);
        	
        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3120.setErrores(catalogoErrores);
            archivo.close();

        	return H3120;
        }

        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);
        
		return H3120;
	}

	/**
	 * Método para validar la información del formato en cuanto a la numeración que se piden redistribuir
	 * 
	 * @param numeracionCompleta: cadena que contiene la numeración completa a 10 dígitos
	 * @throws Exception: Excepcion no controlada
	 */
	private void validarNumeracionesSolicitadasParaRedistribuir(
			String numeracionCompletaInicio, String numeracionCompletaFin, Proveedor asignatario, 
			List<ErroresFormato> catalogoErrores, CatalogoCodigosPst codigoIdoConcesionarioActual, int fila) throws Exception {

//		if (!numeracionCompletaInicio.equalsIgnoreCase(numeracionCompletaFin)) {
//			
//			ErroresFormato error = new ErroresFormato();
//        	error.setError("Numeración inicio diferente de la fin");
//    		error.setDescripcion("La numeración específica solicitada en la fila "+(fila+1)+" celda B es diferente de la capturada en la celda C de la tercera hoja " +
//				"y deben de ser iguales (ya que son números específicos), validar información");
//        	catalogoErrores.add(error);
//            return;
//		}
		
		//1.- Descomponemos las numeraciones
		boolean erroresAlInicio = false;
		Map<String,String> numeracionDescompuestaInicio = this.descomponerNumeracion(numeracionCompletaInicio);
		BigDecimal claveI = new BigDecimal(numeracionDescompuestaInicio.get("CLAVE"));
        BigDecimal idSerieI = new BigDecimal(numeracionDescompuestaInicio.get("SNA"));
        int numeracionInicioI = Integer.valueOf(numeracionDescompuestaInicio.get("NUMERACION"));
        
        Map<String,String> numeracionDescompuestaFin = this.descomponerNumeracion(numeracionCompletaFin);
        BigDecimal claveF = new BigDecimal(numeracionDescompuestaFin.get("CLAVE"));
        BigDecimal idSerieF = new BigDecimal(numeracionDescompuestaFin.get("SNA"));
        int numeracionInicioF = Integer.valueOf(numeracionDescompuestaFin.get("NUMERACION"));
        
        if (claveI.compareTo(claveF) != 0) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Clave de servicio de la numeración inicio y fin diferentes");
        	error.setDescripcion("La clave de servicio de la numeración inicio y numeración final no concuerdan, fila de la 3er. hoja");
        	catalogoErrores.add(error);
            erroresAlInicio = true;
        }
        
        if (idSerieI.compareTo(idSerieF) != 0) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Serie de numeración inicio y fin diferentes");
        	error.setDescripcion("La serie de la numeración inicio y de la numeración final no concuerdan, fila de la 3er. hoja");
        	catalogoErrores.add(error);
            erroresAlInicio = true;
        }
        
        if (erroresAlInicio) {
        	return;
        }

        //2.- Buscamos el registro de la numeración
        List<RangoSerieNng> rangoSeries = seriesNngService.findAllRangosSerieByClaveSnaAsignatario(claveI, idSerieI, asignatario);
  
        if (rangoSeries == null || rangoSeries.isEmpty()) {

        	ErroresFormato error = new ErroresFormato();
        	error.setError("No se encuentran los Rangos de series");
        	error.setDescripcion("Inconsistencia en la información del PST con respecto a su NN/NNGB/NNGE de series a ceder");
        	catalogoErrores.add(error);
            return;
        }
        
        //3.- Validamos que al menos encuentre un registro si no terminamos el proceso
        boolean existe = false;
        RangoSerieNng rangoSerieExistente = null;
        for (RangoSerieNng rangoSerie : rangoSeries) {

			//2.1.1.- Validamos si es una numeracion COMPLETA
			if (numeracionInicioI == rangoSerie.getNumInicioAsInt()
			&& numeracionInicioF == rangoSerie.getNumFinalAsInt()) {
				
				existe = true;
				rangoSerieExistente = rangoSerie;
				break;
					
			//2.1.2.- Validamos si es una numeracion FRACCIONADA
			} else if (
			   numeracionInicioI >= rangoSerie.getNumInicioAsInt()
			&& numeracionInicioI < rangoSerie.getNumFinalAsInt()
			&& numeracionInicioF <= rangoSerie.getNumFinalAsInt()
			&& numeracionInicioF > rangoSerie.getNumInicioAsInt()) {

				existe = true;
				rangoSerieExistente = rangoSerie;
				break;
			}
		}

        if(!existe) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Numeración no encontrada");
        	error.setDescripcion("La numeración de la fila " + (fila+1) + " de la hoja 3" + 
                    " solicitada para cambio no se encuentra registrada en el sistema o no está asignada para el proveedor, validar información");
        	catalogoErrores.add(error);
            return;
        }


        //5.- Validamos el concesionario de red
        if (rangoSerieExistente.getConcesionario().getId().compareTo(codigoIdoConcesionarioActual.getPst().getId()) != 0) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Concesionario de red no relacionado a la numeración");
        	error.setDescripcion("La numeración NNGB solicitada en la fila "+(fila+1)+" de la hoja 3 para redistribuir no se encuentra registrada " +
        				"con concesionario capturado en el formato (Concesionario de red: " + codigoIdoConcesionarioActual.getPst().getNombre() + 
        				"), validar información");
        	catalogoErrores.add(error);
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

}
