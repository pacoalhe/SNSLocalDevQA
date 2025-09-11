package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.IOException;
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

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.nng.LiberacionSolicitadaCancelacionNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionCancelacionNng;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.cauto.UserErrorManager;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.utils.ValidaGeneralHelper;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3114 que pertenece a la liberación de numeraciones no geograficas ESPECIFICAS
 * 
 * @author Roberto Shirásago Domínguez
 *
 */
@Named
public class EFormatoH3114 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 9139083753639848117L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3114.class);

	/** Código del formato de liberación de numeraciones no geograficas */
	private static final String CODIGO_FORMATO = "H3114";
	
	/** Valor que indica que no existe fraccionamiento para la serie que se esta liberando */
	private static final String NO_HAY_FRACCIONAMIENTO = "N";

	/** Posiciones de las columnas*/
	private static final int COLUMNA_A = 0;
	private static final int COLUMNA_B = 1;
	private static final int COLUMNA_C = 2;
	private static final int COLUMNA_D = 3;
	private static final int COLUMNA_E = 4;
	private static final int COLUMNA_F = 5;

	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;
	
	@EJB(name = "NumeracionNoGeograficaFacade")
    private INumeracionNoGeograficaFacade numeracionNoGeograficaService;

	@EJB
	private ISeriesNngService seriesNngService;
	
	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;
	
	@EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solArchService;
	
	ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
	
	Workbook  archivo;
	// Variables para manejo de errores
	List<ErroresFormato> catalogoErrores = null;
	UserErrorManager msjsError = new UserErrorManager();
	
	Proveedor proveedor = new Proveedor();

	/**
	 * Método para procesar el formato
	 * @param file: el archivo como tal
	 * @param idSolicitud: identificador del registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormato(FileInputStream file, Solicitud solicitud) throws Exception {
		
		LOGGER.info("Inicio del procesamiento del eFormato "+CODIGO_FORMATO);
		catalogoErrores = new ArrayList<ErroresFormato>();
		archivo = new XSSFWorkbook(file);
        Sheet primerHoja = null;
        FormatoDTO H3114 = new FormatoDTO();
        H3114.setFormato(CODIGO_FORMATO);
	    Sheet segundaHoja = null;
	    proveedor = new Proveedor();
	  
   
	        primerHoja = archivo.getSheetAt(0);
	        this.validarPrimerHoja(primerHoja, solicitud.getId());

	        segundaHoja = archivo.getSheetAt(1);
        	this.validarSegundaHoja(primerHoja, segundaHoja, solicitud, proveedor);

            LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());
        	H3114.setErrores(catalogoErrores);
    		
        	
        	 if (!catalogoErrores.isEmpty()) {		   
        		 H3114.setErrores(catalogoErrores);
   			  return H3114;			
   			} else {
   			  return H3114;		
   			}
	}
	
	
	
	   public void validarPrimerHoja (Sheet primerHoja, BigDecimal idSolicitud) {
		   
		
		 try {

		    //1.- Se valida la infomación que se encuentra en el archivo   
		    //************************************************* PRIMERA HOJA *************************************************/
		       
			 /** El nombre de la primera hoja debe de ser eFormato */
		        if (validaciones.validarValorNombreHoja1(primerHoja) || !(primerHoja.getSheetName().equals("eFormato"))) {
		        	msjsError.agregaError(catalogoErrores, 120, 2, "", "");
		        }
	        	
		        /** la celda A7 debe de tener un valor numerico **/
		        Cell celdaA7 = primerHoja.getRow(6).getCell(COLUMNA_A);
		        if (!validaciones.validaCelNumOTextConNumero(celdaA7)) {
		        	msjsError.agregaError(catalogoErrores, 119, 2, "", "");
		        } else {
		        	celdaA7.setCellType(Cell.CELL_TYPE_STRING);
		        	BigDecimal folioVeAux = new BigDecimal(celdaA7.toString());
	 				if (solArchService.existSolByFolioVEAndDiferentSolicitud(folioVeAux, idSolicitud)) {
	 					ErroresFormato error = new ErroresFormato();
	 					error.setError("El Folio ventanilla ya existe");
	 					error.setDescripcion("El folio de ventanilla " + folioVeAux.intValue() + " de la hoja eFormato ya existe en tr\u00e1mite");  
	 					catalogoErrores.add(error);
	              }
		        }

		        /** la celda B7 debe de tener un valor de tipo fecha **/
		        Cell celdaB7 = primerHoja.getRow(6).getCell(COLUMNA_B);
		        if (validaciones.validarCeldaTipoFecha(celdaB7)) {
		        	msjsError.agregaError(catalogoErrores, 103, 2, celdaB7.toString(),
							msjsError.posicionCelda(celdaB7));
		        }

		        /** la celda C7 debe de tener un valor de tipo FORMATO (FET) **/
		        Cell celdaC7 = primerHoja.getRow(6).getCell(COLUMNA_C);
		        if (!validaciones.validarSiEsFET(celdaC7)) {
		        	  msjsError.agregaError(catalogoErrores, 115, 2, celdaC7.toString(),
					  msjsError.posicionCelda(celdaC7));
		        }else {
		        	proveedor = proveedoresService.getProveedorByFET(celdaC7.toString());	
		        	if (proveedor == null) {
		        		msjsError.agregaError(catalogoErrores, 129, 2, "", "");
			        } 
		        }

		        /** la celda D7 debe estan en la base de datos **/
		        Cell celdaD7 = primerHoja.getRow(6).getCell(COLUMNA_D);	        
		        if (!validaciones.validarLetrasNombre(celdaD7)) {
		        	msjsError.agregaError(catalogoErrores, 125, 2, "", "");
		        }


		        /** la celda E7 debe de tener un valor numerico **/
		        Cell celdaE7 = primerHoja.getRow(6).getCell(COLUMNA_E);
		        if (!validaciones.validaCelNumOTextConNumero(celdaE7)) {
		            
		        	msjsError.agregaError(catalogoErrores, 108, 2,"", "");	
		        	
		        } else if (!validaciones.validarLongitudDigitos(celdaE7)) {
					 msjsError.agregaError(catalogoErrores, 108, 2, "", "");	 		
				} else {
					
				if(proveedor != null && proveedor.getFet() != null) {
					BigDecimal codigoIDO = ValidaGeneralHelper.converTextNumericToBigdecimal(celdaE7);
					CatalogoCodigosPst CCcodigo = asigacionesService.getCodigoByFETAndCodigo(proveedor.getFet(), codigoIDO);

		        	/** Validamos que el ido del proveedor sea el mismo que está en el formato **/
			           if (Objects.isNull(CCcodigo)) {
			            	 	msjsError.agregaError(catalogoErrores, 60, 3, "", "");
			              } else {
						if(codigoIDO != null) {	  
						celdaC7.setCellType(Cell.CELL_TYPE_STRING);
						if (!validaciones.tipoProveedorCorrecto(celdaC7.getStringCellValue(), CCcodigo)) {
					       msjsError.agregaError(catalogoErrores, 137, 2, "", "");
						 }
                        }   
			          }
		     }
	       }

		        /** La celda F7 debe tener un valor ACEPTO **/
		        Cell celdaF7 = primerHoja.getRow(6).getCell(COLUMNA_F);
		        if (celdaTieneDatosFisicos(celdaF7)) {
		            celdaF7.setCellType(Cell.CELL_TYPE_STRING);
			        if (!celdaF7.getStringCellValue().trim().equalsIgnoreCase("ACEPTO")) {
			
			    		msjsError.agregaError(catalogoErrores, 112, 2, "", "");
			        } 
		        } else {
			    	 msjsError.agregaError(catalogoErrores, 112, 2, "", "");
			     }
		        
			} catch (Exception e) {
				  LOGGER.info("Error en validar primer pestania H3114 " + e.getMessage());
			     try {
			       	msjsError.agregaError(catalogoErrores, 3, 4, "", ""); 
					archivo.close();
				} catch (IOException e1) {
					LOGGER.info("Error al cerrar archivo" + e.getMessage());
					e1.printStackTrace();
				}
			} 
	}
	
	
	/**
	 * 
	 * @param segundaHoja
	 * @param proveedor
	 */
	public void validarSegundaHoja(Sheet primeraHoja, Sheet segundaHoja, Solicitud solicitud, Proveedor proveedor) {
		LOGGER.info("ENTRA A VALIDAR LA PESTANIA 2");
		Cell celdaA = null;
		Cell celdaB = null;
		Cell celdaC = null;
		int ultimaFilaConDatos = 1;
		SolicitudLiberacionCancelacionNng solicitudLiberacion = (SolicitudLiberacionCancelacionNng) solicitud;
	    List<LiberacionSolicitadaCancelacionNng> numeraciones = new ArrayList<LiberacionSolicitadaCancelacionNng>();
	    int indexCeldaA;
		int indexArchivo = archivo.getSheetIndex(segundaHoja);
		
	  try {
			    
    	for (int indiceFila = 2; indiceFila <= segundaHoja.getLastRowNum(); indiceFila++) {
    		
    		Row fila = segundaHoja.getRow(indiceFila);
			
	           if (fila != null && validarFilaTieneDatosEnBC(fila)) {
	        	   ultimaFilaConDatos = indiceFila;

	  			 celdaA = segundaHoja.getRow(indiceFila).getCell(COLUMNA_A);	
	  			 if (!celdaTieneDatosFisicos(celdaA)) {
	  			    ErroresFormato COLUMNA_A2 = new ErroresFormato();
  				    COLUMNA_A2.setError("Sin n\u00famero consecutivo");
  				    COLUMNA_A2.setDescripcion("La celda A"+(indiceFila+1)+ " de la hoja  "+(indexArchivo+1)+ " debe tener un valor");
				    catalogoErrores.add(COLUMNA_A2);
				    
	  			 } else if (!validaciones.validaCelNumOTextConNumero(celdaA)) {
	 				 msjsError.agregaError(catalogoErrores, 132, 2, "",
	 						 msjsError.posicionCeldaMensajes(celdaA, indexArchivo));
	  			 } else {
	  				 
	  			  indexCeldaA = celdaA.getCellType() == Cell.CELL_TYPE_NUMERIC ?   (int) celdaA.getNumericCellValue() : Integer.parseInt(celdaA.getStringCellValue());
	 			
	 			 if ((indiceFila -1)  != indexCeldaA ) {
	 				 msjsError.agregaError(catalogoErrores, 128, 2, "",
	 						 msjsError.posicionCeldaMensajes(celdaA, indexArchivo));
	 			   }
	  			 }
	 			 
	   /* ========================================  COLUMNA b - Validamos la informacion de la segunda columna (B)  ============================*/
	  			 celdaB = segundaHoja.getRow(indiceFila).getCell(COLUMNA_B);
				 if (!celdaTieneDatosFisicos(celdaB)) {
					  msjsError.agregaError(catalogoErrores, 133, 2, "", "");
				  } else if (validaciones.validarCeldaTipoFecha(celdaB)) {
					  msjsError.agregaError(catalogoErrores, 134, 2, "", "");
				 }  
					
	      /* ==========================================  COLUMNA (C) - Validamos la informacion de la segunda columna (B)  ==============================*/

               celdaC = segundaHoja.getRow(indiceFila).getCell(COLUMNA_C);
	           if (!celdaTieneDatosFisicos(celdaC)) {
	        	   ErroresFormato COLUMNA_C2 = new ErroresFormato();
	        	   COLUMNA_C2.setError("N\u00famero sin valor num\u00e9rico");
	        	   COLUMNA_C2.setDescripcion("La celda C"+ indiceFila + " de la hoja "+ (indexArchivo+1) + " debe ser num\u00e9rico");
		           catalogoErrores.add(COLUMNA_C2);   
	           } else {
			    	  if (!validaciones.validaCelNumOTextConNumero(celdaC))  {	
							msjsError.agregaError(catalogoErrores, 135, 2, celdaC.toString(),
									msjsError.posicionCeldaMensajes(celdaC, indexArchivo));
			    	   } else if (validaciones.validarLongitud10Digitos(celdaC)) {
			                msjsError.agregaError(catalogoErrores, 113, 2, celdaC.toString(), msjsError.posicionCeldaMensajes(celdaC, indexArchivo));
			            
                            } else {
			               //VALIDACIONES SOBRE LA NUMERACION COMPLETA DE LA FILA
			                celdaC.setCellType(Cell.CELL_TYPE_STRING);
			               this.validarNumeracionesSolicitadasParaLiberar(celdaC, proveedor, indexArchivo);
			               

			             if (catalogoErrores.isEmpty()) {
		  /* ======================================= Guardado de los datos en la DB ======================================== */

			   			try {
			               //FET 
			               solicitudLiberacion.setFET(primeraHoja.getRow(6).getCell(COLUMNA_C).toString());

			               //TIPO DE NUMERACION - Indica que es una solicitud de liberación de numeración especifica
			               solicitudLiberacion.setTipoNumeracion(SolicitudLiberacionCancelacionNng.TIPO_NUMERACION_ESPECIFICA);
			               
			               //Clasificacion Archivistica
			               ClasificacionArchivistica clasArch = numeracionNoGeograficaService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
			               solicitudLiberacion.setClasificacionArchivistica(clasArch);
			               solicitudLiberacion.setLiberacionIft(false);

			               	LiberacionSolicitadaCancelacionNng numeracion = new LiberacionSolicitadaCancelacionNng();

			     	            //NUMERACION - COLUMNA (C)
			     	            String valorNumeracion = celdaC.getStringCellValue();
			     	            
			     	            Map<String,String> numeracionDescompuesta = this.descomponerNumeracion(valorNumeracion);
			     	            BigDecimal clave = new BigDecimal(numeracionDescompuesta.get("CLAVE"));
			     	            BigDecimal idSerie = new BigDecimal(numeracionDescompuesta.get("SNA"));
			     	            String cadenaNumeracion = numeracionDescompuesta.get("NUMERACION");
			     	
			     	            //NUMERACION - SERIE
			     	            RangoSerieNng rangoSerie = seriesNngService.getRangoSerieByFraccion(clave, idSerie, cadenaNumeracion, cadenaNumeracion, proveedor);
			     	
			     	            //NUMERACION - SOLICITUD
			     	            numeracion.setSolicitudLiberacionCancelacion(solicitudLiberacion);
			     	
			     	            //NUMERACION - CLAVE
			     	            numeracion.setIdClaveServicio(clave);
			     	
			     	            //NUMERACION - SERIE/SNA
			     	            numeracion.setSna(idSerie);
			     	
			     	            //NUMERACION - INICIO
			     	            numeracion.setNumInicio(cadenaNumeracion);
			     	
			     	            //NUMERACION - FIN
			     	            numeracion.setNumFinal(cadenaNumeracion);
			     	
			     	            //NUMERACION - ABC		           
			     	             numeracion.setAbc(rangoSerie.getAbc());

			     	           
			     	            //NUMERACION - BCD
			     	            numeracion.setBcd(rangoSerie.getBcd());
			     	
			     	            //NUMERACION - CONSECUTIVO ASIGNACION
			     	            numeracion.setConsecutivoAsignacion(rangoSerie.getConsecutivoAsignacion());
			     	
			     	            //NUMERACION - FECHA ASIGNACION
			     	            numeracion.setFechaAsignacion(rangoSerie.getFechaAsignacion());
			     	            
			     	            //NUMERACION - CESIONARIO
			     	            numeracion.setProveedorCesionario(proveedor);
			     	
			     	            //NUMERACION - PST ARRENDATARIO
			     	            numeracion.setProveedorArrendatario(rangoSerie.getArrendatario());
			     	
			     	            //NUMERACION - PST CONCESIONARIO
			     	            numeracion.setProveedorConcesionario(rangoSerie.getConcesionario());
			     	
			     	            //NUMERACION - CLIENTE
			     	            numeracion.setCliente(rangoSerie.getCliente());
			     	
			     	            //NUMERACION - ESTATUS LIBERACION
			     	            EstadoLiberacionSolicitada estadoLiberacionSolicitada = new EstadoLiberacionSolicitada();
			     	            estadoLiberacionSolicitada.setCodigo(EstadoLiberacionSolicitada.PENDIENTE);
			     	            estadoLiberacionSolicitada.setDescripcion(EstadoLiberacionSolicitada.TXT_PENDIENTE);
			     	            numeracion.setEstatus(estadoLiberacionSolicitada);
			     	
			     	            //NUMERACION - OFICIO ASIGNACION
			     	            numeracion.setNumOficioAsigRango(rangoSerie.getOficioAsignacion());
			     	
			     	            //NUMERACION - IDA - si es que tiene
			     	            numeracion.setIda(proveedor.getIda());
			     	
			     	            //NUMERACION - FRACCIONAMIENTO_RANGO
			     	            numeracion.setFraccionamientoRango(NO_HAY_FRACCIONAMIENTO);
			     	            
			     	            numeraciones.add(numeracion);
			         	  
			   			  	} catch (Exception e) {
				     			
				     			try {
				     				LOGGER.error("ERROR al procesar el formato "+ CODIGO_FORMATO  + e.getMessage());
				     				msjsError.agregaError(catalogoErrores, 1, 4, "", ""); 
									archivo.close();
									LOGGER.error("Error al generar la solicitud ", e);
				     			} catch (IOException e1) {
				     			  	LOGGER.error("ERROR al cerrar el archivo "+ CODIGO_FORMATO);
				     			}			        
				           }
			             }
					   }
	               }	
	           }
    	      }
				     	 if (ultimaFilaConDatos <= 1) {
					    	   msjsError.agregaError(catalogoErrores, 130, 2, "", "");
					     }

			   	 
    	           if (catalogoErrores.isEmpty()) {
  			         
   			          LOGGER.info("NUMERACIONES A GUARDAR " + numeraciones);
			          solicitudLiberacion.setLiberacionesSolicitadasCancelacion(numeraciones);
			          LOGGER.info("NUMERACIONES A GUARDAR " + numeraciones);
			          LOGGER.info("Cantidad de numeraciones: " + solicitudLiberacion.getLiberacionesSolicitadasCancelacion().size());
			       }
    		       
			  } catch (Exception e) {
				    msjsError.agregaError(catalogoErrores, 3, 4, "", ""); 
				    LOGGER.error("Error al generar la solicitud ", e);
		
				    try {
				        archivo.close();
				    } catch (IOException e1) {
				        LOGGER.error("Error al cerrar el archivo ", e1); 
				    }
		
				    throw e;  // Relanzamos la excepción original
				}
	   	}
        
		   
	

	/**
	 * Método para descomponer una numeracion que contiene nir/sna/numeracin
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
	 * Método para validar la información del formato en cuanto a la numeración que se piden liberar
	 * 
	 * @param numeracionCompleta: cadena que contiene la numeración completa a 10 dígitos
	 * @throws Exception: Excepcion no controlada
	 */
	private void validarNumeracionesSolicitadasParaLiberar(Cell numeracionCompleta, Proveedor asignatario, int indexArchivo) {

		//1.- Descomponemos la numeracion
		Map<String,String> numeracionDescompuesta = this.descomponerNumeracion(numeracionCompleta.getStringCellValue());
        BigDecimal clave = new BigDecimal(numeracionDescompuesta.get("CLAVE"));
        BigDecimal idSerie = new BigDecimal(numeracionDescompuesta.get("SNA"));
        String cadenaNumeracion = numeracionDescompuesta.get("NUMERACION");
        
        RangoSerieNng rangoSerie = new RangoSerieNng();
        //2.- Buscamos el registro de la numeración
        if(asignatario != null ) {
            if(asignatario.getId()  != null) {
	         rangoSerie = seriesNngService.getRangoSerieByFraccion(clave, idSerie, cadenaNumeracion, cadenaNumeracion, asignatario);
	        //3.- Validamos que al menos encuentre un registro si no terminamos el proceso
	        if (rangoSerie == null ) {
	        	 msjsError.agregaError(catalogoErrores, 138, 2, "", msjsError.posicionFilaMensajes(numeracionCompleta, indexArchivo));	 
	          } else if (!EstadoRango.ASIGNADO.equalsIgnoreCase(rangoSerie.getEstatus().getCodigo())) {
	        	  msjsError.agregaError(catalogoErrores, 136, 2, "", msjsError.posicionFilaRangoCodigo(numeracionCompleta, indexArchivo, rangoSerie.getEstatus().getDescripcion()));	
	        	  
	         }   
            } 
        } 

	}
	
	public boolean validarFilaTieneDatosEnBC(Row fila) {
	    if (fila == null) {
	        return false;
	    }
	    return (celdaTieneDatosFisicos(fila.getCell(COLUMNA_B)) 
	    		|| celdaTieneDatosFisicos(fila.getCell(COLUMNA_C)) );
	}
	
	   public boolean celdaTieneDatosFisicos(Cell celda) {
	       if (celda == null) {
	           return false;
	       }

	       switch (celda.getCellType()) {
	           case Cell.CELL_TYPE_BLANK:
	               return false;

	           case Cell.CELL_TYPE_STRING:
	               return !celda.getStringCellValue().trim().isEmpty();

	           case Cell.CELL_TYPE_NUMERIC:
	           case Cell.CELL_TYPE_BOOLEAN:
	               return true;

	           default:
	               return false;
	       }
	   }
}
