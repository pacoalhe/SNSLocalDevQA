/**
 * 
 */
package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import javax.ejb.EJB;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.MNCPK;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.cauto.IMNCLiberacionService;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.cauto.UserErrorManager;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.utils.ValidaGeneralHelper;

/**
 * Clase de implementación que contiene la lógica para el procesamiento del
 * formato H3125 que pertenece a la liberación/devolución de MNC
 * 
 * @author MAVO
 * @since 19 de septiembre de 2023
 * @version 1.0
 * 
 */
public class EFormatoH3125 implements Serializable {

	/**
	 * Número de serie de la clase
	 */
	private static final long serialVersionUID = 7463371160371838908L;

	/**
	 * Constante del log de la clase
	 */
	private static final Logger log = LoggerFactory.getLogger(EFormatoH3125.class);

	/**
	 * Servicio de datos del proveedor
	 */
	@EJB(name = "ProveedoresService")
	private IProveedoresService proveedoresService;

	/**
	 * Servicio de datos de Solicitudes de Liberacion de MNC
	 */
	@EJB(name = "MNCLiberacionService")
	private IMNCLiberacionService mncLiberacionService;
	
	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;

	@EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solArchService;

	// Variables para manejo de errores
	List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
	UserErrorManager msjsError = new UserErrorManager();

	/**
	 * Variable de la Clase en donde se encuentran las validaciones para el formato
	 */
	ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();

	// Código del formato de asignación de numeraciones
	private static final String CODIGO_FORMATO = "H3125";

	// Constante de posición de fila de la pestaña 1
	private static final int FILA_DATOS = 6;

	// Constantes de posiciones de columnas
	private static final int COLUMNA_A = 0;
	private static final int COLUMNA_B = 1;
	private static final int COLUMNA_C = 2;
	private static final int COLUMNA_D = 3;
	private static final int COLUMNA_E = 4;
	private static final int COLUMNA_F = 5;
	
	// Variable donde se almacenarán los datos del proveedor a consultar
	Proveedor proveedor = null;
	int cantMNCs = 0;
	List<Integer> mncList = null;
	BigDecimal folio = null;
	Date fechaSolicitudLib = null;
	String fet = "";
	Workbook archivo = new XSSFWorkbook();
	private static final int FILA_CON_DATOS_7 = 6;

	/**
	 * Método que procesa el eformato H3125 de Devolución/Liberación de MNC este
	 * método es llamado por medio de un job para su ejecución.
	 * 
	 * @param file:        el archivo excel del eFormato
	 * @param idSolicitud: identificador del registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados a partir del procesamiento
	 * @throws IOException 
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormato(FileInputStream file, Solicitud objSolicitud) throws IOException {

	    catalogoErrores = new ArrayList<ErroresFormato>();
	    msjsError = new UserErrorManager();
		FormatoDTO H3125 = new FormatoDTO();

			H3125.setFormato(CODIGO_FORMATO);
		    archivo = new XSSFWorkbook(file);

			// 1.- Se valida la primera pestaña del archivo
			Sheet primerHoja = archivo.getSheetAt(0);
			this.validarPrimerHoja(primerHoja, objSolicitud.getId());

			// 2.- Se valida la segunda pestaña del archivo
			Sheet segundaHoja = archivo.getSheetAt(1);
			this.validaSegundaPestania(segundaHoja);

			archivo.close();
			
			log.debug("la lista de errores tiene: " + catalogoErrores.size());
			SolicitudLiberacionMnc solicitud = (SolicitudLiberacionMnc) objSolicitud;
		
			if (catalogoErrores.isEmpty()) {
				
				// 3.- Se procesa la información para guardar en objeto que llegará a BD
				this.generaSolicitudLiberacionMnc(solicitud);
				this.generaListaMNC(solicitud);
				// 4.- Se almacena el objeto en BD
				return this.guardaSolicitudEnBd(H3125, archivo, solicitud);
			} else {
				H3125.setErrores(catalogoErrores);
				return H3125;			
			}

	}
	
	
	
	   public void validarPrimerHoja (Sheet primerHoja, BigDecimal solicitudId) {
		   
		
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
		        	BigDecimal valor = null;
					if (celdaA7.getCellType() == Cell.CELL_TYPE_STRING) {
						valor = new BigDecimal(celdaA7.getStringCellValue());

					} else if (celdaA7.getCellType() == Cell.CELL_TYPE_NUMERIC) {
						valor = new BigDecimal(celdaA7.getNumericCellValue());
					}
		
		        	folio = valor;
		        	
		        	  celdaA7.setCellType(Cell.CELL_TYPE_STRING);
		 	        	BigDecimal folioVeAux = new BigDecimal(celdaA7.toString());
		 				if (solArchService.existSolByFolioVEAndDiferentSolicitud(folioVeAux, solicitudId)) {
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
		        } else {
					Date valorFecha = null;
					if (celdaB7.getCellType() == Cell.CELL_TYPE_STRING) {
						SimpleDateFormat formatter = new SimpleDateFormat("ddMMyyyyHHmmss");
						String datos = celdaB7.getStringCellValue();
						valorFecha = formatter.parse(datos);
					} else {
						DataFormatter dataFormatter = new DataFormatter();
						dataFormatter.formatCellValue(celdaB7);
						valorFecha = celdaB7.getDateCellValue();
					}
					fechaSolicitudLib = valorFecha;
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
		            
		        	msjsError.agregaError(catalogoErrores, 108, 2, celdaE7.toString(),
							msjsError.posicionCelda(celdaE7));	
		        	
		        } else if (!validaciones.validarLongitudDigitos(celdaE7)) {
					 msjsError.agregaError(catalogoErrores, 108, 2, celdaE7.toString(),
					 msjsError.posicionCelda(celdaE7));	 		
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
				  log.info("Error en validar primer pestania H3125 " + e.getMessage());
			     try {
			       	msjsError.agregaError(catalogoErrores, 3, 4, "", ""); 
					archivo.close();
				} catch (IOException e1) {
					log.info("Error al cerrar archivo" + e.getMessage());
					e1.printStackTrace();
				}
			} 
	}


	/**
	 * Método que permite validar la segunda hoja del formato específico H3125.
	 * En el formato H3125, en la pestaña 2 solo se tienen 2 columnas y N filas, la
	 * columna A es un consecutivo que viene llenado aunque no haya información en
	 * la otra columna por lo que se obtienen los valores de la columna B para .
	 * @param hoja: pestaña del formato excel que se va a validar
	 * 
	 */
	private void validaSegundaPestania(Sheet hoja) {
		int indexArchivo = archivo.getSheetIndex(hoja);
		Cell celdaA = null;
		Cell celdaB = null;
		mncList = new ArrayList<Integer>();
		cantMNCs = 0;
	    int ultimaFilaConDatos = 1;
	    int indexCeldaA;
	
		try {

			// comienza el recorrido de cada fila validando cada celda
			for (int i = 2; i <= hoja.getLastRowNum(); i++) {
		
			   Row fila = hoja.getRow(i);
	        if (fila != null && validarFilaTieneDatosEnB(fila)) {
	        	   ultimaFilaConDatos = i; 
	        	   
			 celdaA = hoja.getRow(i).getCell(COLUMNA_A);
			 if (!celdaTieneDatosFisicos(celdaA)) {
				    ErroresFormato COLUMNA_A2 = new ErroresFormato();
  				    COLUMNA_A2.setError("N\u00famero sin valor num\u00e9rico");
  				    COLUMNA_A2.setDescripcion("La celda A"+(i+1)+ " de la hoja  "+(indexArchivo+1)+ " debe ser num\u00e9rico");
				    catalogoErrores.add(COLUMNA_A2);
			 } else if (!validaciones.validaCelNumOTextConNumero(celdaA)) {
				 msjsError.agregaError(catalogoErrores, 132, 2, "",
 						 msjsError.posicionCeldaMensajes(celdaA, indexArchivo));
  			 } else {
  				 
  			  indexCeldaA = celdaA.getCellType() == Cell.CELL_TYPE_NUMERIC ?   (int) celdaA.getNumericCellValue() : Integer.parseInt(celdaA.getStringCellValue());
 			
 			 if ((i -1)  != indexCeldaA ) {
 				 msjsError.agregaError(catalogoErrores, 128, 2, "",
 						 msjsError.posicionCeldaMensajes(celdaA, indexArchivo));
 			   }
  			 }

		   /* ========================================  COLUMNA B - Validamos la informacion de la segunda columna (B)  ============================*/
			     celdaB = hoja.getRow(i).getCell(COLUMNA_B);
				 if (!celdaTieneDatosFisicos(celdaB)) {
					   ErroresFormato COLUMNA_B2 = new ErroresFormato();
					   COLUMNA_B2.setError("N\u00famero sin valor num\u00e9rico");
					   COLUMNA_B2.setDescripcion("La celda B"+(i+1)+ " de la hoja  "+(indexArchivo+1) + " debe ser num\u00e9rico");
			           catalogoErrores.add(COLUMNA_B2);
					 
				  } else if(!validaciones.validaCelNumOTextConNumero(celdaB)) {
						 msjsError.agregaError(catalogoErrores, 132, 2, "",
		 						 msjsError.posicionCeldaMensajes(celdaB, indexArchivo));
					}  else {	
						if (!validaciones.validarLongitudDigitos(celdaB)) {
							 msjsError.agregaError(catalogoErrores, 127, 2, "",
							 msjsError.posicionCeldaMensajes(celdaB, indexArchivo));	
						} else  {
	
						// Generamos un objeto MNC para poder consultar en la BD
							celdaB.setCellType(Cell.CELL_TYPE_STRING);
						String valor = celdaB.getStringCellValue();

						MNC mnc = new MNC();
						MNCPK pk = new MNCPK();
						pk.setIdMNC(new BigDecimal(valor));
						mnc.setId(pk);

						// Valida si existe el MNC en la BD y valida que este asignado

						if(proveedor != null && proveedor.getId() != null) {
							if (!mncLiberacionService.existeRangoMncAsigado(mnc, proveedor.getId())) {
								msjsError.agregaError(catalogoErrores, 59, 3, "", msjsError.posicionFilaMensajes(celdaB,indexArchivo));
							}  
						}
					

						
						// Crea lista de MNC para no iterar el archivo nuevamente
						mncList.add(Integer.valueOf(valor));
						cantMNCs = cantMNCs + 1;
					
					  }
				    }
			  }
			}
			
			  if (ultimaFilaConDatos <= 1) {
	        	   msjsError.agregaError(catalogoErrores, 114, 2, "", "");
	           }
			  
		} catch (Exception e) {
			try {
				archivo.close();
			} catch (IOException e1) {
			log.error("Error al cerrar el archivo ", e);
			}
			msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), e.getCause().toString());
			log.error("Error al generar la solicitud ", e);
		}
	}
	

	/**
	 * Método que permite asignar los valores al objeto solicitud
	 * @param solicitud
	 */

	private void generaSolicitudLiberacionMnc(SolicitudLiberacionMnc solicitud) {
		EstadoSolicitud estadoSolicitud = null;
		TipoSolicitud objTipoSolicitud = null;
		Contacto representanteLegal = null;
		List<Contacto> representantes = null;

		try {
			log.debug("inicia llenado de la solicitud");
			// estado de la solicitud porque el dato está en la clase padre
			estadoSolicitud = new EstadoSolicitud();
			estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);

			// Tipo de solicitud porque el dato está en la clase padre
			objTipoSolicitud = new TipoSolicitud();
			objTipoSolicitud.setCdg(TipoSolicitud.DEVOLUCION_LIBERACION_CODIGOS_RED_MOVIL);

			// Llena IDO del proveedor

			// Obtiene los datos del representante legal
			if (proveedor != null) {
				representantes = proveedoresService.getRepresentantesLegales("RL", proveedor.getId());
			}

			if (representantes != null) {
				representanteLegal = proveedoresService.getRepresentantesLegales("RL", proveedor.getId()).get(0);
				solicitud.setRepresentanteLegal(representanteLegal);
			}

			if (representanteLegal == null) {
				msjsError.agregaError(catalogoErrores, 56, 3,
						"no se encontró el representante legal del proveedor en la base de datos", "");
			}

			// Genera Clasificación archivistica
			ClasificacionArchivistica clasif = new ClasificacionArchivistica();
			clasif.setId(ClasificacionArchivistica.LIBERACION_MNC);

			solicitud.setIdTramiteControl(folio);
			solicitud.setEstadoSolicitud(estadoSolicitud);
			solicitud.setFechaSolicitud(fechaSolicitudLib);
			solicitud.setProveedorSolicitante(proveedor);
			solicitud.setFET(fet);
			solicitud.setClasificacionArchivistica(clasif);
			solicitud.setTipoSolicitud(objTipoSolicitud);
			
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 1, 4, e.getMessage(), e.getCause().toString());
			log.error("Error al generar la solicitud ", e);
		}
	}

	/**
	 * Método que permite generar la lista de MNC a liberar
	 * Los siguientes datos no se llenarán, ya que en el momento de la carga no se
	 * cuenta con ellos: FECHA_LIBERACION FRACCIONAMIENTO_MSIN PERIODO_RESERVA
	 * FECHA_FIN_RESERVA PERIODO_IMPLEMENTACION TIPO_PERIODO_IMPLEMENTACION
	 * TIPO_PERIODO_RESERVA FECHA_IMPLEMENTACION FECHA_RESERVA
	 */

	private void generaListaMNC(SolicitudLiberacionMnc solicitud) {
		try {

			List<LiberacionSolicitadaMnc> liberacionesSolicitadas = new ArrayList<LiberacionSolicitadaMnc>();

			// comienza recorrido de filas
			for (int i = 0; i < cantMNCs; i++) {
				LiberacionSolicitadaMnc liberacion = new LiberacionSolicitadaMnc();

				/** Datos del MNC en lista de solicitud de liberación **/
				liberacion.setId(null);
				liberacion.setSolicitudLiberacionMnc(solicitud);
				liberacion.setProveedor(solicitud.getProveedorSolicitante());

				MNC mnc = mncLiberacionService.findMNCComplete(mncList.get(i));
				if (mnc != null) {

					liberacion.setMnc(mnc);

					RangoMNC datosRango = mncLiberacionService.obtieneDatosRangoMNC(mnc);

					/**
					 * Datos de la asignación a liberar necesarios para la solicitud de liberación
					 */
					liberacion.setFechaAsignacion(datosRango.getFechaAsignacion());
					liberacion.setConsecutivoAsignacion(datosRango.getConsecutivoAsignacion());
					liberacion.setMsinInicio(datosRango.getMsinInicio());
					liberacion.setMsinFinal(datosRango.getMsinFin());
					liberacion.setNumOficioAsigMnc(datosRango.getOficioAsignacion());
					EstadoLiberacionSolicitada estatus = new EstadoLiberacionSolicitada();
					estatus.setCodigo(EstadoLiberacionSolicitada.PENDIENTE);
					liberacion.setEstatus(estatus);
					liberacionesSolicitadas.add(liberacion);
				} else {
					msjsError.agregaError(catalogoErrores, 59, 3, "mnc:" + mncList.get(i), "");
				}
			}

			solicitud.setLiberacionesSolicitadas(liberacionesSolicitadas);

		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 1, 4, e.getMessage(), e.getCause().toString());
			log.error("Error al generar la solicitud ", e);
		}
	}

	/**
	 * Método que permite que los datos ya validados y asignados a los objetos sean
	 * insertados o actualizados en la BD
	 * 
	 * @param objeto que contiene los datos del excel transformados en un DTO
	 * @param datos  del archivo de excel
	 * @param datos  de la solicitud que se va a guardar
	 * 
	 * @return objeto DTO ya validado e insertados en la BD
	 * 
	 */

	private FormatoDTO guardaSolicitudEnBd(FormatoDTO H3125, Workbook archivo, SolicitudLiberacionMnc solicitud) {
		try {
			log.debug("inicia la guardado de objetos");
			mncLiberacionService.saveSolicitudLiberacion(solicitud);
			log.debug("finaliza guardado");
			H3125.setErrores(catalogoErrores);
			archivo.close();
			log.debug("Final del procesamiento del eFormato " + CODIGO_FORMATO);
		} catch (SQLException sqle) {
			msjsError.agregaError(catalogoErrores, 54, 3, sqle.getMessage(), "Error en la insercción de datos");
			log.error("54,3", sqle);
			H3125.setErrores(catalogoErrores);
			return H3125;

		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), "Error en la insercción de datos");
			log.error("3,4", e);
			H3125.setErrores(catalogoErrores);
			return H3125;
		}
		return H3125;

	}
	
	
	public boolean validarFilaTieneDatosEnB(Row fila) {
	    if (fila == null) {
	        return false;
	    }
	    return (celdaTieneDatosFisicos(fila.getCell(COLUMNA_B)));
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
