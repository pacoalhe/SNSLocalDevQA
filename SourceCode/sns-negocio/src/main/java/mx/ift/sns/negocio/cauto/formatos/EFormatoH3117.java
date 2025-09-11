package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.inject.Named;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.utils.ValidaGeneralHelper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.nng.LiberacionSolicitadaNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionNng;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3117 que pertenece a la liberación de numeraciones no geograficas POR BLOQUE
 * 
 * @author Roberto Shirásago Domínguez
 *
 */
@Named
public class EFormatoH3117 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 6999554405512930155L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3117.class);

	/** Código del formato de liberación de numeraciones no geograficas */
	private static final String CODIGO_FORMATO = "H3117";
	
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

	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;
	
	@EJB
	private ISeriesNngService seriesNngService;

	@EJB(name = "NumeracionNoGeograficaFacade")
    private INumeracionNoGeograficaFacade numeracionNoGeograficaService;

	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;

	@EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solArchService;

	private static  final String MSG_IDOA_ERROR="IDO/IDA diferente al del proveedor registrado en el sistema";
	private static  final String MSG_IDOA_DESC="El código de la celda E7 del archivo no corresponde con el que está registrado este proveedor ";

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

		List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
		ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
        Workbook archivo = new XSSFWorkbook(file);
        Proveedor proveedor = null;
        Sheet primerHoja = null;
        FormatoDTO H3117 = new FormatoDTO();
        H3117.setFormato(CODIGO_FORMATO);
        List<Integer> paginasProcesar = new ArrayList<Integer>();
        List<Integer> ultimasFilasPaginas = new ArrayList<Integer>();
        

        try {

	        //1.- Se valida la infomación que se encuentra en el archivo
	        
	        //************************************************* PRIMERA HOJA *************************************************/
	        /** El nombre de la primera hoja debe de ser eFormato */
	        primerHoja = archivo.getSheetAt(0);
	        if (validaciones.validarValorNombreHoja1(primerHoja) || !(primerHoja.getSheetName().equals("eFormato"))) {
	        	ErroresFormato errorNombreHoja = new ErroresFormato();
	        	errorNombreHoja.setError("Nombre del formato erróneo");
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
			else {
				BigDecimal folioVeAux = new BigDecimal(celdaA7.toString());
				if (solArchService.existSolByFolioVEAndDiferentSolicitud(folioVeAux, cargaAutoEntity.getSolicitud().getId())) {
					ErroresFormato error = new ErroresFormato();
					error.setError("El folio ventanilla ya existe");
					error.setDescripcion(String.format("El folio de ventanilla %s de la hoja %s ya existe en trámite", folioVeAux.intValue(), "eFormato"));
					catalogoErrores.add(error);
				}
			}

	        /** la celda B7 debe de tener un valor de tipo fecha **/
	        Cell celdaB7 = primerHoja.getRow(6).getCell(COLUMNA_B);
	        if (validaciones.validarCeldaTipoFecha(celdaB7)) {
	        	ErroresFormato errorB7 = new ErroresFormato();
	        	errorB7.setError("Fecha solicitud sin valor tipo fecha");
	        	errorB7.setDescripcion("La celda B7 de la primera hoja debe tener un valor tipo fecha dd/mm/aaaa");
	            catalogoErrores.add(errorB7);
	        }

	        /** la celda C7 debe de tener un valor de tipo FORMATO **/
	        Cell celdaC7 = primerHoja.getRow(6).getCell(COLUMNA_C);
	        if (validaciones.validarCeldaFET(celdaC7)) {
	        	ErroresFormato errorC7 = new ErroresFormato();
	        	errorC7.setError("Folio expediente sin valor tipo XXX######XX-######");
	        	errorC7.setDescripcion("La celda C7 de la primera hoja no cumple con el formato de dato específico");
	            catalogoErrores.add(errorC7);
	        }else {
	        	proveedor = proveedoresService.getProveedorByFET(celdaC7.toString());
	        	
	        	if (proveedor == null) {
		        	ErroresFormato errorProveedor = new ErroresFormato();
		        	errorProveedor.setError("Proveedor inexistente");
		        	errorProveedor.setDescripcion("No se encontró el proveedor (celda C7) con el FET proporcionado, verifique la información");
		            catalogoErrores.add(errorProveedor);
		        }
	        }

	        /** la celda D7 debe estan en la base de datos **/
	        Cell celdaD7 = primerHoja.getRow(6).getCell(COLUMNA_D);
	        if (!validaciones.validaCeldaNombreProveedor(celdaD7)) {
	        	ErroresFormato errorD7 = new ErroresFormato();
	        	errorD7.setError("Nombre del proveedor inexistente");
	        	errorD7.setDescripcion("No se encontró el nombre del proveedor o no cumple con el formato requerido (celda D7)");
	            catalogoErrores.add(errorD7);
	        }

	        /** la celda E7 debe de tener un valor numerico **/
			Cell celdaE7 = primerHoja.getRow(6).getCell(COLUMNA_E);
			if(proveedor!=null) {
				Proveedor proveedorR = ValidaGeneralHelper.validaIdoIdaByFetAndCodigo(celdaE7, proveedor, celdaC7.getStringCellValue(), asigacionesService, catalogoErrores,
						MSG_IDOA_ERROR, MSG_IDOA_DESC);
				if (proveedorR != null) {
					cargaAutoEntity.getSolicitud().setProveedorSolicitante(proveedorR);
					proveedor = proveedorR;
					BigDecimal codigo = ValidaGeneralHelper.converTextNumericToBigdecimal(celdaE7);
					CatalogoCodigosPst CCcodigo = asigacionesService.getCodigoByFETAndCodigo(proveedorR.getFet() ,codigo);
					if (!validaciones.tipoProveedorCorrecto(celdaC7.getStringCellValue(), CCcodigo)) {
						ErroresFormato errorD7 = new ErroresFormato();
						errorD7.setError("Tipo de Proveedor no corresponde");
						errorD7.setDescripcion("La celda C7 de la primera hoja no corresponde al Tipo de Proveedor registrado en el sistema, favor de verificar");
						catalogoErrores.add(errorD7);
					}
				}
			}


	        /** la celda F7 debe de tener un valor numerico **/
	        Cell celdaF7 = primerHoja.getRow(6).getCell(COLUMNA_F);
	        if (validaciones.validarCeldaTipoNumerico(celdaF7)) {
	            ErroresFormato errorF7 = new ErroresFormato();
	            errorF7.setError("Clave de servicios sin valor numérico");
	            errorF7.setDescripcion("La celda F7 de la primera hoja debe de tener un valor numérico");
	            catalogoErrores.add(errorF7);
	        } else {
	        	/** la celda F7 debe de tener un valor de 3 digitos */
                if (validaciones.validarLongitud3Digitos(celdaF7)) {
                    ErroresFormato errorG7 = new ErroresFormato();
                    errorG7.setError("Clave de servicios sin longitud de 3 digitos");
                    errorG7.setDescripcion("La celda F7 de la hoja 1 debe tener una longitud de 3 dígitos");
                    catalogoErrores.add(errorG7);
                }
	        }
	        
	        /** La celda G7 debe tener un valor ACEPTO **/
	        Cell celdaG7 = primerHoja.getRow(6).getCell(COLUMNA_G);
			celdaG7.setCellType(Cell.CELL_TYPE_STRING);
			if (!celdaG7.getStringCellValue().trim().equalsIgnoreCase("ACEPTO") || !celdaG7.getStringCellValue().trim().chars().allMatch(Character::isUpperCase)) {
	        	ErroresFormato errorG7 = new ErroresFormato();
	        	errorG7.setError("Celda sin valor 'ACEPTO'");
	        	errorG7.setDescripcion("La celda G7 de la primera hoja debe tener el valor ACEPTO");
	            catalogoErrores.add(errorG7);
	        }
	        
	        //************************************************* SEGUNDA HOJA Y TERCER HOJA *************************************************/
	        
	        for (int indicePagina = 1; indicePagina <= 2; indicePagina++) {

	        	Sheet pagina = archivo.getSheetAt(indicePagina);
		        int ultimaFilaConDatos = 0;

		        for (int indiceFila = 2; indiceFila < pagina.getLastRowNum(); indiceFila++) {

		        	Row fila = pagina.getRow(indiceFila);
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


		            if (!celdaB && !celdaC) {
		            	if (indiceFila-1 >= 2) { //se valida para saber si la pagina trae datos (puede que la hoja 2 o 3 no traigan), si no hay fila 3 es que no hubo datos
		            		ultimaFilaConDatos = indiceFila-1; //para saber cual fue la ultima fila con datos
		            		ultimasFilasPaginas.add(ultimaFilaConDatos);
		            		paginasProcesar.add(indicePagina); //Indica que pagina (CUALES) se tiene que procesar, puede ser la 1, 2 o ambas
		            	}
		            	
		            	indiceFila = pagina.getLastRowNum();
		
		            } else {
		            	//valida secuencial
						ValidaGeneralHelper.validaConsecutivo(validaciones,catalogoErrores,fila.getCell(COLUMNA_A),indiceFila,indicePagina+1, indiceFila-1);


						//COLUMNA (B) - Validamos la informacion de la segunda columna (B) donde se encuentra la numeracion INICIAL
		                /** la celda B# debe de tener un valor de tipo NUMERICO **/
		                
		            	
		            	Cell celdaBx = fila.getCell(COLUMNA_B);
	                	if (validaciones.validarCeldaTipoNumerico(celdaBx)) {
	                		ErroresFormato errorB = new ErroresFormato();
	                		errorB.setError("Número inicial sin valor numérico");
	                		errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja "+(indicePagina+1)+" debe ser numérico");
	                        catalogoErrores.add(errorB);
	                    } else {
	                    	/** la celda B# debe de tener un valor de longitug 3*/
		                    if (validaciones.validarLongitud10Digitos(celdaBx)) {
		                        ErroresFormato errorB = new ErroresFormato();
		                        errorB.setError("Número inicial sin longitud de 10 dígitos");
		                        errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja "+(indicePagina+1)+" debe tener una longitud de 10");
		                        catalogoErrores.add(errorB);
		
		                    }
	                    }
	
	                	//COLUMNA (C) - Validamos la informacion de la segunda columna (C) donde se encuentra la numeracion FINAL
		                /** la celda C# debe de tener un valor de tipo NUMERICO **/
		                Cell celdaCx = fila.getCell(COLUMNA_C);
	                	if (validaciones.validarCeldaTipoNumerico(celdaCx)) {
	                		ErroresFormato errorC = new ErroresFormato();
	                		errorC.setError("Número final sin valor numérico");
	                		errorC.setDescripcion("La celda C"+(indiceFila+1)+" de la hoja "+(indicePagina+1)+" debe ser numérico");
	                        catalogoErrores.add(errorC);
	                    } else {
	                    	/** la celda C# debe de tener un valor de longitug 3*/
		                    if (validaciones.validarLongitud10Digitos(celdaCx)) {
		                        ErroresFormato errorC = new ErroresFormato();
		                        errorC.setError("Número final sin longitud de 10 dígitos");
		                        errorC.setDescripcion("La celda C"+(indiceFila+1)+" de la hoja "+(indicePagina+1)+" debe tener una longitud de 10");
		                        catalogoErrores.add(errorC);
		
		                    }
	                    }
	                	
	                	//Si ya hubo errores en el formato ya no continuamos con las validaciones de la BD porque todas van a salir mal
		            	if (!catalogoErrores.isEmpty()) {
		            		continue;
		            	}
		            	
		            	//VALIDACIONES SOBRE LA NUMERACION COMPLETA DE LA FILA
		            	celdaBx.setCellType(Cell.CELL_TYPE_STRING);
		            	celdaCx.setCellType(Cell.CELL_TYPE_STRING);
		            	this.validarNumeracionesSolicitadasParaLiberar(
		            			celdaBx.getStringCellValue(), celdaCx.getStringCellValue(), 
		            			proveedor, catalogoErrores, indicePagina, indiceFila);
		            }
		        }
	        }
	        
	        //Para el caso en que no haya hojas con datos de numeraciones
	        if (paginasProcesar.size() == 0) {
	        	ErroresFormato errorE = new ErroresFormato();
				errorE.setError("Sin registros de numeraciones");
				errorE.setDescripcion("El formato no contiene numeraciones para devolución/liberación, verifique la información de las hojas 2 y 3");
	            catalogoErrores.add(errorE);
	        }

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (DEVOLUCION/LIBERACION DE NUMERACIONES POR BLOQUE) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3117.setErrores(catalogoErrores);
            archivo.close();

        	return H3117;
        }
        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());


        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {
        	
        	archivo.close();
        	H3117.setErrores(catalogoErrores);
        	
        	return H3117;
        }


        try {

        	SolicitudLiberacionNng solicitudLiberacion = (SolicitudLiberacionNng) cargaAutoEntity.getSolicitud();
        	List<LiberacionSolicitadaNng> numeraciones = new ArrayList<LiberacionSolicitadaNng>();
        	
        	//FET 
        	solicitudLiberacion.setFET(primerHoja.getRow(6).getCell(COLUMNA_C).toString());
        	
        	//TIPO DE NUMERACION - Indica que es una solicitud de liberación de numeración por bloque
            solicitudLiberacion.setTipoNumeracion(SolicitudLiberacionNng.TIPO_NUMERACION_BLOQUE);
            
            //Clasificacion Archivistica
            ClasificacionArchivistica clasArch = numeracionNoGeograficaService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitudLiberacion.setClasificacionArchivistica(clasArch);
            
            //NUMERACIONES
            for (int indicePagina = 0; indicePagina < paginasProcesar.size(); indicePagina++) {
            	
            	Sheet pagina = archivo.getSheetAt(paginasProcesar.get(indicePagina));
            	
            	int columnaB = 1;
                int columnaC = 2;
                
                for (int indiceFila = 2; indiceFila <= ultimasFilasPaginas.get(indicePagina); indiceFila++) {

                	Row fila = pagina.getRow(indiceFila);
                	LiberacionSolicitadaNng ng = new LiberacionSolicitadaNng();

                	//SOLICITUD
                	ng.setSolicitudLiberacion(solicitudLiberacion);
                	
                	//NUMERACION INICIAL - COLUMNA (B)
                	Cell celdaBx = fila.getCell(columnaB);
                    String valorNumeracionI = celdaBx.getStringCellValue();
                    Map<String,String> numeracionDescompuestaI = this.descomponerNumeracion(valorNumeracionI);
                    BigDecimal claveI = new BigDecimal(numeracionDescompuestaI.get("CLAVE"));
                    BigDecimal idSerieI = new BigDecimal(numeracionDescompuestaI.get("SNA"));
                    String cadenaNumeracionI = numeracionDescompuestaI.get("NUMERACION");
                    
                    //NUMERACION FINAL - COLUMNA (C)
                	Cell celdaCx = fila.getCell(columnaC);
                    String valorNumeracionF = celdaCx.getStringCellValue();
                    Map<String,String> numeracionDescompuestaF = this.descomponerNumeracion(valorNumeracionF);
                    String cadenaNumeracionF = numeracionDescompuestaF.get("NUMERACION");
                    
                    //CLAVE
                    ng.setIdClaveServicio(claveI);

                    //SERIE
                    ng.setSna(idSerieI);
                    
                    //NUMERACION INICIAL
                    ng.setNumInicio(cadenaNumeracionI);
                    
                    //NUMERACION FINAL
                    ng.setNumFinal(cadenaNumeracionF);
                    
                    //NUMERACION - ESTATUS LIBERACION
                    EstadoLiberacionSolicitada estadoLiberacionSolicitada = new EstadoLiberacionSolicitada();
                    estadoLiberacionSolicitada.setCodigo(EstadoLiberacionSolicitada.PENDIENTE);
                    estadoLiberacionSolicitada.setDescripcion(EstadoLiberacionSolicitada.TXT_PENDIENTE);
                    ng.setEstatus(estadoLiberacionSolicitada);

                    //PST SOLICITANTE
                    ng.setProveedorCesionario(proveedor);
                    
                    //INFORMACION DEL RANGO SERIE
                    this.obtenerInformacionRangoSerieParaLaNumeracion(ng);
                    
                    numeraciones.add(ng);
                }
            }
        	
            solicitudLiberacion.setLiberacionesSolicitadas(numeraciones);
            cargaAutoEntity.setSolicitud(solicitudLiberacion);

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (DEVOLUCION/LIBERACION DE NUMERACIONES POR BLOQUE) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);
        	
        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3117.setErrores(catalogoErrores);
            archivo.close();

        	return H3117;
        }
        
        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);
        
        return H3117;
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
	 * Método para validar la información del formato en cuanto a la numeración que se piden liberar
	 * 
	 * @param numeracionCompleta: cadena que contiene la numeración completa a 10 dígitos
	 * @throws Exception: Excepcion no controlada
	 */
	private void validarNumeracionesSolicitadasParaLiberar(String numeracionIncial, 
			String numeracionFinal, Proveedor asignatario, List<ErroresFormato> catalogoErrores, int pagina, int fila) throws Exception {

		//Sirve para saber si las validaciones mas sencillas no se completan y no tener que hacer la búsqueda en la base de datos
		boolean erroresAlInicio = false;
		
		//1.- Descomponemos la numeracion Inicial
		Map<String,String> numeracionDescompuestaI = this.descomponerNumeracion(numeracionIncial);
        BigDecimal claveI = new BigDecimal(numeracionDescompuestaI.get("CLAVE"));
        BigDecimal idSerieI = new BigDecimal(numeracionDescompuestaI.get("SNA"));
        int numeracionInicioI = Integer.valueOf(numeracionDescompuestaI.get("NUMERACION"));
        
        //2.- Descomponemos la numeracion Final
      	Map<String,String> numeracionDescompuestaF = this.descomponerNumeracion(numeracionFinal);
        BigDecimal claveF = new BigDecimal(numeracionDescompuestaF.get("CLAVE"));
        BigDecimal idSerieF = new BigDecimal(numeracionDescompuestaF.get("SNA"));
        int numeracionInicioF = Integer.valueOf(numeracionDescompuestaF.get("NUMERACION"));
        
        //3.- Validamos que las CLAVES sean iguales para ambas numeraciones
        if (claveI.compareTo(claveF) != 0) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Clave Servicio de numeración inicio y fin diferentes");
        	error.setDescripcion("La clave de servicio de la numeración inicio y de la numeración final no concuerdan para la fila " + (fila+1) + " de la hoja " + (pagina+1));
        	catalogoErrores.add(error);
            erroresAlInicio = true;
        }
        
        //4.- Validamos que las SERIES sean iguales para ambas numeraciones
        if (idSerieI.compareTo(idSerieF) != 0) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Serie de numeración inicio y fin diferentes");
        	error.setDescripcion("La serie de la numeración inicio y de la numeración final no concuerdan para la fila " + (fila+1) + " de la hoja " + (pagina+1));
        	catalogoErrores.add(error);
            erroresAlInicio = true;
        }
		if(numeracionInicioI-numeracionInicioF>0){
			ErroresFormato error = new ErroresFormato();
			error.setError("Rango erróneo");
			error.setDescripcion("Número inicial no debe ser mayor al número final");
			catalogoErrores.add(error);
			erroresAlInicio=true;
		}

		int rango= numeracionInicioF+1-numeracionInicioI;
		if(!(rango%1000==0)){
			ErroresFormato error = new ErroresFormato();
			error.setError("Rango sin bloques de millar");
			error.setDescripcion("La diferencia del rango final contra el rango inicial no es un múltiplo de mil en la fila " + (fila+1) + " de la hoja " + (pagina+1) +
					", favor de validar la información");
			catalogoErrores.add(error);
			erroresAlInicio=true;
		}
        
        //5.- Si no pasa las primeras 2 validaciones regresamos ya que no tendrían caso las subsecuentes
        if (erroresAlInicio) {
        	return;
        }
        
        //6.- Buscamos las series que tengan esa clave y serie, asi como el asignatario
        List<RangoSerieNng> rangoSeries = seriesNngService.findAllRangosSerieByClaveSnaAsignatario(claveI, idSerieI, asignatario);
        
        //7.- Validamos que al menos encuentre un registro si no terminamos el proceso
        if (rangoSeries == null || rangoSeries.isEmpty()) {

        	ErroresFormato error = new ErroresFormato();
        	error.setError("Numeración no encontrada");
        	error.setDescripcion("La numeración de la fila " + (fila+1) + " de la hoja " + (pagina+1) + 
                    " solicitada para devolución/liberación no se encuentra registrada en el sistema o no esta asignada para el proveedor, favor de validar la información");
        	catalogoErrores.add(error);
            return;
        }
        
        //8.- Buscamos que entre las series registradas se encuentre la que esta en el formato para liberar
        boolean existe = false;
        for (RangoSerieNng rangoSerie : rangoSeries) {

			//2.1.1.- Validamos si es una numeracion COMPLETA
			if (numeracionInicioI == rangoSerie.getNumInicioAsInt()
			&& numeracionInicioF == rangoSerie.getNumFinalAsInt()) {
				
				existe = true;
				// Validamos que el rango no este en un estatus diferente de ASIGNADO
				if (!rangoSerie.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)) {
					ErroresFormato error = new ErroresFormato();
					error.setError("Estatus numeración diferente de asignada");
					error.setDescripcion("La numeración de la fila " + (fila + 1) + " de la hoja " + (pagina+1)
							+ " se encuentra en un estatus "+rangoSerie.getEstatus().getDescripcion()+", favor de validar la información");
					catalogoErrores.add(error);
					break;
				}
					
			//2.1.2.- Validamos si es una numeracion FRACCIONADA
			} else if (
			   numeracionInicioI >= rangoSerie.getNumInicioAsInt()
			&& numeracionInicioI < rangoSerie.getNumFinalAsInt()
			&& numeracionInicioF <= rangoSerie.getNumFinalAsInt()
			&& numeracionInicioF > rangoSerie.getNumInicioAsInt()) {
				existe = true;
				// Validamos que el rango no este en un estatus diferente de ASIGNADO
				if (!rangoSerie.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)) {
					ErroresFormato error = new ErroresFormato();
					error.setError("Estatus numeración diferente de asignada");
					error.setDescripcion("La numeración de la fila " + (fila + 1) + " de la hoja " + (pagina+1)
							+ " se encuentra en un estatus "+rangoSerie.getEstatus().getDescripcion()+", favor de validar la información");
					catalogoErrores.add(error);
					break;
				}

			}
		}
        
        //9.- Validamos que si no existe regrese error
        if(!existe) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Numeración no encontrada");
        	error.setDescripcion("La numeración de la fila " + (fila+1) + " de la hoja " + (pagina+1) + 
                    " solicitada para devolución/liberación no se encuentra registrada en el sistema, favor de validar la información");
        	catalogoErrores.add(error);
            return;
        }
	}

	/**
	 * Método que obtiene la información del rango_serienng en base a la información generada 
	 * para el registro de la númeración y que complementara este último
	 * 
	 * @param numeracionSolicitada objeto con la información al momento de la númeración a liberar
	 * @throws Exception 
	 */
	private void obtenerInformacionRangoSerieParaLaNumeracion(LiberacionSolicitadaNng numeracionSolicitada) throws Exception {

		//1.- Buscamos las series registradas para ese nir y sna
		List<RangoSerieNng> series = seriesNngService.findAllRangosSerieByClaveSnaAsignatario(
				numeracionSolicitada.getIdClaveServicio(), numeracionSolicitada.getSna(), numeracionSolicitada.getProveedorCesionario());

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
				numeracionSolicitada.setProveedorConcesionario(rangoSerie.getConcesionario());
				numeracionSolicitada.setCliente(rangoSerie.getCliente());
				numeracionSolicitada.setNumOficioAsigRango(rangoSerie.getOficioAsignacion());
				numeracionSolicitada.setIda(numeracionSolicitada.getProveedorCesionario().getIda());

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
				numeracionSolicitada.setProveedorConcesionario(rangoSerie.getConcesionario());
				numeracionSolicitada.setCliente(rangoSerie.getCliente());
				numeracionSolicitada.setNumOficioAsigRango(rangoSerie.getOficioAsignacion());
				numeracionSolicitada.setIda(numeracionSolicitada.getProveedorCesionario().getIda());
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
