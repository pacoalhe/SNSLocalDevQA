package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import javax.ejb.EJB;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.cpsi.ICodigoCpsiDao;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cpsi.CodigoCPSI;
import mx.ift.sns.modelo.cpsi.LiberacionSolicitadaCpsi;
import mx.ift.sns.modelo.cpsi.SolicitudLiberacionCpsi;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.MNCPK;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.cauto.UserErrorManager;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.cpsi.ICodigoCPSIFacade;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.utils.ValidaGeneralHelper;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3131 que pertenece a la liberación de codigos de puntos de señalización NACIONALES (CPSI)
 * 
 * @author Roberto Shirásago Domínguez
 *
 */
@Named
public class EFormatoH3131 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 3871655270845631175L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3131.class);

	/** Código del formato de liberación de CPSI */
	private static final String CODIGO_FORMATO = "H3131";
	
	/** Posiciones de las columnas*/
	private static final int COLUMNA_A = 0;
	private static final int COLUMNA_B = 1;
	private static final int COLUMNA_C = 2;
	private static final int COLUMNA_D = 3;
	private static final int COLUMNA_E = 4;
	private static final int COLUMNA_F = 5;
	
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

	@EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solArchService;
	
	// Variables para manejo de errores
	List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
	UserErrorManager msjsError = new UserErrorManager();
	
	ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();

	 Workbook archivo = new XSSFWorkbook();
	
	Proveedor solicitante = null;
	
	String FET = "";

	Date fechaImplementacion; 
	
	/**
	 * Método para procesar el formato
	 * 
	 * @param file: el archivo como tal
	 * @param idSolicitud: identificador del registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormato(FileInputStream file, Solicitud solicitud) throws Exception {
		
		LOGGER.info("Inicio del procesamiento del eFormato "+CODIGO_FORMATO);

        archivo = new XSSFWorkbook(file);
        Sheet primerHoja = null;
        catalogoErrores = new ArrayList<ErroresFormato>();
        msjsError = new UserErrorManager();
        FormatoDTO H3131 = new FormatoDTO();
        H3131.setFormato(CODIGO_FORMATO);
 
  
	      	primerHoja = archivo.getSheetAt(0);
           	this.validarPrimeraPestania(primerHoja, solicitud.getId());
           	
        	Sheet segundaHoja = archivo.getSheetAt(1);
	    	Sheet terceraHoja = archivo.getSheetAt(2);
	    		    	
	    	int celdasConDatosB = validarDatosFisicosPestania(segundaHoja);
	    	int celdasConDatosC = validarDatosFisicosPestania(terceraHoja);
	
	    	if(celdasConDatosB <= 1 && celdasConDatosC <= 1) {
	    		msjsError.agregaError(catalogoErrores, 110, 2, "",	"");
	    	 } else if (celdasConDatosB > 1) {
	           this.validarPestaniaCodigos(segundaHoja, solicitud);
	    	 } else if (celdasConDatosC > 1){
	    	   this.validarPestaniaCodigos(terceraHoja, solicitud);
	    	 }
	    	
	     	archivo.close();
	     	
	      if (!catalogoErrores.isEmpty()) {		   
	    	  H3131.setErrores(catalogoErrores);
			  return H3131;			
			} else {
			  return H3131;		
			}
		

	}
	
	
	
	public void validarPrimeraPestania(Sheet primerHoja, BigDecimal solicitudId) {
		
	     try {

        //1.- Se valida la infomación que se encuentra en el archivo
        //************************************************* PRIMERA HOJA *************************************************/
        /** El nombre de la primera hoja debe de ser eFormato */
        if (validaciones.validarValorNombreHoja1(primerHoja) || !(primerHoja.getSheetName().equals("eFormato"))) {
        	msjsError.agregaError(catalogoErrores, 120, 2, "", "");
        }
    	
        /** la celda A7 debe de tener un valor numerico **/
        Cell celdaA7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_A);
        if (celdaTieneDatosFisicos(celdaA7)) {
	        if (validaciones.validarCeldaTipoNumerico(celdaA7)) {
	        	msjsError.agregaError(catalogoErrores, 119, 2, celdaA7.toString(),
						msjsError.posicionCelda(celdaA7));
	        } else {
	        	celdaA7.setCellType(Cell.CELL_TYPE_STRING);
	        	BigDecimal folioVeAux = new BigDecimal(celdaA7.toString());
				if (solArchService.existSolByFolioVEAndDiferentSolicitud(folioVeAux, solicitudId)) {
					ErroresFormato error = new ErroresFormato();
					error.setError("El Folio ventanilla ya existe");
					error.setDescripcion("El folio de ventanilla " + folioVeAux.intValue() + " de la hoja eFormato ya existe en tr\u00e1mite");   
					catalogoErrores.add(error);
				}
	        }
        }  else {
            msjsError.agregaError(catalogoErrores, 119, 2, " ", "");
        }

        /** la celda B7 debe de tener un valor de tipo fecha **/
        Cell celdaB7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_B);
        if (celdaTieneDatosFisicos(celdaB7)) {
        	
          if (validaciones.validarCeldaTipoFecha(celdaB7) ) {
        	msjsError.agregaError(catalogoErrores, 103, 2, celdaB7.toString(),
					msjsError.posicionCelda(celdaB7));    	
           } else {
        	    String dateString = null;
                DataFormatter formatter = new DataFormatter();   
                dateString = formatter.formatCellValue(celdaB7);
                   
        	   SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yy");
        	   fechaImplementacion = dateFormat.parse(dateString);
           }
	     } else {
	    	 msjsError.agregaError(catalogoErrores, 103, 2, " ", "");
	     }

        /** la celda C7 debe de tener un valor de tipo FORMATO **/
        Cell celdaC7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_C);
        String tipoProveedor = "";
        if (celdaTieneDatosFisicos(celdaC7)) {
        	tipoProveedor = celdaC7.getStringCellValue().substring(9,11);
        	celdaC7.setCellType(Cell.CELL_TYPE_STRING);
      	
	          if (!validaciones.validarSiEsFET(celdaC7)) {
	        	msjsError.agregaError(catalogoErrores, 124, 2, celdaC7.toString(),
						msjsError.posicionCelda(celdaC7));       	
	          } else if(!tipoProveedor.equalsIgnoreCase("CO")) {
	        	  msjsError.agregaError(catalogoErrores, 141, 2, "", "");
	          } else { 
	        	FET = celdaC7.getStringCellValue();
	        	solicitante = proveedoresService.getProveedorByFET(celdaC7.toString());
	        	
	        	if (solicitante == null) {
	        		msjsError.agregaError(catalogoErrores, 129, 2, celdaC7.toString(),
							msjsError.posicionCelda(celdaC7));
		        } 
	        }
        } else {
       	    msjsError.agregaError(catalogoErrores, 124, 2, " ","");
        }
        
      
        /** la celda D7 debe estan en la base de datos **/
        Cell celdaD7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_D);
        //solicitante = proveedoresService.getProveedorByNombre(celdaD7.toString().trim());
        if (celdaTieneDatosFisicos(celdaD7)) {        
	        if (!validaciones.validarLetrasNombre(celdaD7)) {
	        	msjsError.agregaError(catalogoErrores, 125, 2, "", "");
	        }
        }  else {
         	 msjsError.agregaError(catalogoErrores, 125, 2, "", "");
       }
        

        /** la celda E7 debe de tener un valor numerico **/
        Cell celdaE7 = primerHoja.getRow(6).getCell(COLUMNA_E);
        if (!validaciones.validaCelNumOTextConNumero(celdaE7) ) {
            
        	msjsError.agregaError(catalogoErrores, 108, 2, celdaE7.toString(),
					msjsError.posicionCelda(celdaE7));	
        	
        } else if (!validaciones.validarLongitudDigitos(celdaE7)) {
			 msjsError.agregaError(catalogoErrores, 108, 2, celdaE7.toString(),
			 msjsError.posicionCelda(celdaE7));	 		
		} else {
			
		if(solicitante != null && solicitante.getFet() != null) {
		if(tipoProveedor.equalsIgnoreCase("CO")) {
			
			BigDecimal codigoIDO = ValidaGeneralHelper.converTextNumericToBigdecimal(celdaE7);
			CatalogoCodigosPst CCcodigo = asigacionesService.getCodigoByFETAndCodigo(solicitante.getFet(), codigoIDO);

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
	    }

        /** La celda F7 manisfestacion debe tener un valor ACEPTO **/
        Cell celdaF7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_F);
  
        if (celdaTieneDatosFisicos(celdaF7)) {
            celdaF7.setCellType(Cell.CELL_TYPE_STRING);
	        if (!celdaF7.getStringCellValue().trim().equalsIgnoreCase("ACEPTO")) {
	
	    		msjsError.agregaError(catalogoErrores, 112, 2, "", "");
	        } 
        } else {
	    	 msjsError.agregaError(catalogoErrores, 112, 2, "", "");
	     }
	        
		    } catch (Exception e) {
				try {
					archivo.close();
				} catch (IOException e1) {
					LOGGER.error("Error al cerrar el archivo ", e);
				}
			   	msjsError.agregaError(catalogoErrores, 3, 4, "", "");
				LOGGER.error("Error al generar la solicitud ", e);
			}
		 
	}

	
	
	public void validarPestaniaCodigos(Sheet hoja, Solicitud solicitud) {
		Cell celdaA = null;
		Cell celdaB = null;
	 	SolicitudLiberacionCpsi solicitudLiberacion = (SolicitudLiberacionCpsi) solicitud;		
		EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
		int indexArchivo = archivo.getSheetIndex(hoja);
	    int indexCeldaA;
	   	List<LiberacionSolicitadaCpsi> codigos = new ArrayList<LiberacionSolicitadaCpsi>();
	    
	  try {	
		for (int i = 2; i <= hoja.getLastRowNum(); i++) {	

			 Row fila = hoja.getRow(i);
	        if (fila != null && validarFilaTieneDatosEnB(fila)) {
			 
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
				
			   /* ========================================  COLUMNA b - Validamos la informacion de la segunda columna (B)  ============================*/
			 
	    		celdaB = hoja.getRow(i).getCell(COLUMNA_B);

				 if (!celdaTieneDatosFisicos(celdaB)) {
					   ErroresFormato COLUMNA_B2 = new ErroresFormato();
					   COLUMNA_B2.setError("N\u00famero sin valor num\u00e9rico");
					   COLUMNA_B2.setDescripcion("La celda B"+(i+1)+" de la hoja 2 debe tener un formato de 1 y 0, y una longitud de 14 d\u00edgitos");
			           catalogoErrores.add(COLUMNA_B2);
					 
					 /** la celda B# debe de tener un valor de longitug 14*/
				 } else if (!validaciones.validarNumeroBinario(celdaB)) {
	                		msjsError.agregaError(catalogoErrores, 111, 2, "",
	    							msjsError.posicionCeldaMensajes(celdaB, indexArchivo));
	                	} else {

				           	//VALIDACIONES SOBRE LOS PUNTOS DE CEÑALIZACION SOBRE LA FILA
	                
				           	this.validarPuntosCParaLiberar(validaciones.quitarEspacios(celdaB), solicitante, catalogoErrores, i, celdaB, indexArchivo);
	                
				         	if (!catalogoErrores.isEmpty()) {
				           		continue;
				           	}
				         	
			 /* ======================================= Guardado de los datos en la DB ======================================== */
				            try {

				         
					        	//FET para la tabla Solicitud
					        	solicitudLiberacion.setFET(FET);
					        	
					        	//Llenado de la tabla CPSI_SOLICITUD_LIBERACION
					            //Clasificacion Archivistica 
					            ClasificacionArchivistica clasArch = cpsiFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
					            solicitudLiberacion.setClasificacionArchivistica(clasArch);
					            solicitudLiberacion.setLiberacionIft(false);
					      
					             //Llenado de la tabla CPSI_LIBERACION_SOLICITADA
					    		LiberacionSolicitadaCpsi codigoLiberacionSolicitada = new LiberacionSolicitadaCpsi();
					    		EstadoLiberacionSolicitada estadoLiberacionSolicitada = new EstadoLiberacionSolicitada();
					    		
					                 codigoLiberacionSolicitada.setSolicitudLiberacion(solicitudLiberacion);
					                 estadoLiberacionSolicitada.setCodigo(EstadoLiberacionSolicitada.LIBERADO);
					                 estadoLiberacionSolicitada.setDescripcion(EstadoLiberacionSolicitada.LIBERADO);
					                 codigoLiberacionSolicitada.setEstatus(estadoLiberacionSolicitada);
					             	 codigoLiberacionSolicitada.setFechaImplementacion(fechaImplementacion);
					             
					         		Integer idPunto = Integer.parseInt(celdaB.getStringCellValue(), 2);
					        		CodigoCPSI codigoEncontrado = codigoCPSIDao.getCodigoCpsi(BigDecimal.valueOf(idPunto), solicitante);
					        		
					        		//BINARIO
					        		codigoLiberacionSolicitada.setBinario(celdaB.getStringCellValue());

					        		//ID_CPSI
					        		codigoLiberacionSolicitada.setIdCpsi(codigoEncontrado.getId());

					        		//DECIMAL
					        		codigoLiberacionSolicitada.setDecimal(codigoEncontrado.getDecimalTotal());

					                codigos.add(codigoLiberacionSolicitada);

					        } catch (Exception e) {
					        	
					        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (LIBERACION CPSI) en la INSERCION de la información en la BD");
					        	LOGGER.error("",e);
					          	archivo.close();
					        	msjsError.agregaError(catalogoErrores, 1, 4, e.getMessage(), e.getCause().toString());
					      
					        }
			           
	                	}
					}
	          }
		  

		 if (catalogoErrores.isEmpty()) {
			   estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
		        solicitudLiberacion.setEstadoSolicitud(estadoSolicitud);
		        solicitudLiberacion.setLiberacionesSolicitadas(codigos);
		        cpsiFacade.saveSolicitudLiberacion(solicitudLiberacion);

		 }
		        
		} catch (Exception e) {
			
			try {
				archivo.close();
			} catch (IOException e1) {
				LOGGER.error("Error al cerrar el archivo ", e);
			}
		   	msjsError.agregaError(catalogoErrores, 3, 4, "", "");
			LOGGER.error("Error al generar la solicitud ", e);
		}
	}
	
	
	
	
	/**
	 * Método que valida que un punto de ceñalización este asignado al proveedor
	 * @param codigoBinario: Codigo binario con el que se hace la busqueda
	 * @param cedente: Proveedor que debe tener asignado el punto
	 * @param catalogoErrores: Lista donde se guardan los errores
	 * @param fila: Numero de fila del formato que se esta validando
	 * @throws Exception
	 */
	private void validarPuntosCParaLiberar(String codigoBinario, Proveedor cedente, List<ErroresFormato> catalogoErrores, 
			int fila, Cell celda, int indexPagina) throws Exception {

		Integer idPunto = Integer.parseInt(codigoBinario, 2);
		CodigoCPSI codigoEncontrado = codigoCPSIDao.getCodigoCpsi(BigDecimal.valueOf(idPunto), null);

		if (codigoEncontrado == null) {
        	msjsError.agregaError(catalogoErrores, 116, 2, "", msjsError.posicionFilaMensajes(celda,indexPagina));
            return;
		}
		
		if(cedente != null) {
			CodigoCPSI codigoEncontradoProveedor = codigoCPSIDao.getCodigoCpsi(BigDecimal.valueOf(idPunto), cedente);
			if (codigoEncontradoProveedor == null) {
				msjsError.agregaError(catalogoErrores, 117, 2, "", msjsError.posicionFilaMensajes(celda,indexPagina));
	            return;
			}
		}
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
	   
		public int validarDatosFisicosPestania(Sheet hoja) {
			int ultimaFilaConDatos = 1;
		
			for (int i = 2; i <= hoja.getLastRowNum(); i++) {
				Row fila = hoja.getRow(i);
				 if (fila != null && validarFilaTieneDatosEnB(fila)) {
		        	   ultimaFilaConDatos = i; 
				 }	 
			}

			return ultimaFilaConDatos;
		}
		
		
		   
	 public String fragmentarNumeroBinario(String numeroBinario) {
		 
	       int primerNumero = Integer.parseInt(numeroBinario.substring(0,2), 2);
	       int segundoNumero = Integer.parseInt(numeroBinario.substring(3,10), 2);
	       int tercerNumero = Integer.parseInt(numeroBinario.substring(11,13),  2);
			
		   return primerNumero + "-" +  segundoNumero + "-" + tercerNumero;
			
		}
		
}
