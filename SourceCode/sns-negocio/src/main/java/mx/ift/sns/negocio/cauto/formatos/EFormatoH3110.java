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
import mx.ift.sns.modelo.ng.LiberacionSolicitadaNg;
import mx.ift.sns.modelo.ng.RangoSerie;
import mx.ift.sns.modelo.ng.SolicitudLiberacionNg;
import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoModalidad;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.series.Nir;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.ISeriesService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3110 que pertenece a la liberación de numeraciones nacionales
 * 
 * @author Roberto Shirásago Domínguez
 *
 */
@Named
public class EFormatoH3110 implements Serializable {
	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;

	@EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solArchService;

	/** Número serializable de la clase */
	private static final long serialVersionUID = 1160877721859664982L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3110.class);

	/** Código del formato de liberación de numeraciones */
	private static final String CODIGO_FORMATO = "H3110";

	/** Valor que indica que no existe fraccionamiento para la serie que se esta liberando */
	private static final String NO_HAY_FRACCIONAMIENTO = "N";

	/** Valor que indica que existe fraccionamiento para la serie que se esta liberando */
	private static final String SI_HAY_FRACCIONAMIENTO = "S";

	private static  final String MSG_IDOA_ERROR="IDO/IDA diferente al del proveedor registrado en el sistema";
	private static  final String MSG_IDOA_DESC="El código de la celda E7 del archivo no corresponde con el que está registrado este proveedor ";

	
	/** Posiciones de las columnas*/
	private static final int COLUMNA_A = 0;
	private static final int COLUMNA_B = 1;
	private static final int COLUMNA_C = 2;
	private static final int COLUMNA_D = 3;
	private static final int COLUMNA_E = 4;
	private static final int COLUMNA_F = 5;
	
	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;
	
	@EJB(mappedName = "OrganizacionTerritorialService")
    private IOrganizacionTerritorialService otService;
	
	@EJB(name = "SeriesService")
    private ISeriesService seriesService;
	
	@EJB(name = "NumeracionGeograficaService")
    private INumeracionGeograficaService numeracionNacionalService;
	
	
	/**
	 * Método para procesar el formato
	 * 
	 * @param file: el archivo como tal
	 * @param carga: Objeto con el registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormato(FileInputStream file, CargaAutoEntity carga) throws Exception {
		
		LOGGER.info("Inicio del procesamiento del eFormato " + CODIGO_FORMATO);
		List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
        Workbook archivo = new XSSFWorkbook(file);
        ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
        FormatoDTO H3110 = new FormatoDTO();
        H3110.setFormato(CODIGO_FORMATO);
        Proveedor proveedor = null;
        Sheet primerHoja = null;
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
				if (solArchService.existSolByFolioVEAndDiferentSolicitud(folioVeAux, carga.getSolicitud().getId())) {
					ErroresFormato error = new ErroresFormato();
					error.setError("El Folio ventanilla ya existe");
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
		        	errorProveedor.setError("Proovedor inexistente");
		        	errorProveedor.setDescripcion("No se encontró el proveedor (celda C7) con el FET proporcionado, verifique la información");
		            catalogoErrores.add(errorProveedor);
		        }
	        }
	        
	        /** la celda D7 debe estan en la base de datos **/
	        Cell celdaD7 = primerHoja.getRow(6).getCell(COLUMNA_D);
	        if (!validaciones.validaCeldaNombreProveedor(celdaD7)) {
	        	ErroresFormato errorD7 = new ErroresFormato();
	        	errorD7.setError("Nombre del proveedor incorrecto");
	        	errorD7.setDescripcion("No se encontró el nombre del proveedor o no cumple con el formato requerido (celda D7)");
	            catalogoErrores.add(errorD7);
	        }
	
	        /** la celda E7 debe de tener un valor numerico **/
	        Cell celdaE7 = primerHoja.getRow(6).getCell(COLUMNA_E);
			if(proveedor!=null) {
				Proveedor proveedorR = ValidaGeneralHelper.validaIdoIdaByFetAndCodigo(celdaE7, proveedor, celdaC7.getStringCellValue(), asigacionesService, catalogoErrores,
						MSG_IDOA_ERROR, MSG_IDOA_DESC);
				if (proveedorR != null) {
					carga.getSolicitud().setProveedorSolicitante(proveedorR);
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


	        /** La celda F7 debe tener un valor ACEPTO **/
	        Cell celdaF7 = primerHoja.getRow(6).getCell(COLUMNA_F);
			celdaF7.setCellType(Cell.CELL_TYPE_STRING);
	        if (!celdaF7.getStringCellValue().trim().equalsIgnoreCase("ACEPTO") || !celdaF7.getStringCellValue().trim().chars().allMatch(Character::isUpperCase)) {
	        	ErroresFormato errorF7 = new ErroresFormato();
	            errorF7.setError("Celda sin valor 'ACEPTO'");
	            errorF7.setDescripcion("La celda F7 de la primera hoja debe tener el valor ACEPTO");
	            catalogoErrores.add(errorF7);
	        }
	        
	        //************************************************* SEGUNDA HOJA Y TERCER HOJA *************************************************/
	        
	        for (int indicePagina = 1; indicePagina <= 2; indicePagina++) {
	        
		        Sheet pagina = archivo.getSheetAt(indicePagina);
		        int ultimaFilaConDatos = 0;
		
		        for (int indiceFila = 2; indiceFila < pagina.getLastRowNum(); indiceFila++) {
		        	
		        	Row fila = pagina.getRow(indiceFila);
		            Boolean celdaB = false;
		            Boolean celdaC = false;
		            Boolean celdaD = false;
		            Boolean celdaE = false;
		            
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
		            
		            try {
		            	int cellType = fila.getCell(COLUMNA_D).getCellType();
		                celdaD = cellType != Cell.CELL_TYPE_BLANK;
		                
		                if (cellType == Cell.CELL_TYPE_STRING) {

		                	String valorEnLaCelda = fila.getCell(COLUMNA_D).getStringCellValue();
		                	if(valorEnLaCelda.trim().isEmpty()) {
		                		celdaD = false;
		                	}
		                }
		            } catch (NullPointerException e) {
		            	LOGGER.debug("Ultima fila con datos (columna D): " + indiceFila);
		            }
		            
		            try {
		            	int cellType = fila.getCell(COLUMNA_E).getCellType();
		                celdaE = cellType != Cell.CELL_TYPE_BLANK;
		                
		                if (cellType == Cell.CELL_TYPE_STRING) {

		                	String valorEnLaCelda = fila.getCell(COLUMNA_E).getStringCellValue();
		                	if(valorEnLaCelda.trim().isEmpty()) {
		                		celdaE = false;
		                	}
		                }
		            } catch (NullPointerException e) {
		            	LOGGER.debug("Ultima fila con datos (columna E): " + indiceFila);
		            }
		            
		            if (!celdaB && !celdaC && !celdaD && !celdaE) {
		
		            	if (indiceFila-1 >= 2) { //se valida para saber si la pagina trae datos (puede que la hoja 2 o 3 no traigan), si no hay fila 3 es que no hubo datos
		            		ultimaFilaConDatos = indiceFila-1; //para saber cual fue la ultima fila con datos
		            		ultimasFilasPaginas.add(ultimaFilaConDatos);
		            		paginasProcesar.add(indicePagina); //Indica que pagina (CUALES) se tiene que procesar, puede ser la 1, 2 o ambas
		            	}
		            	
		            	indiceFila = pagina.getLastRowNum();
		
		            } else {
		            	ValidaGeneralHelper.validaConsecutivo(validaciones,catalogoErrores,fila.getCell(COLUMNA_A),indiceFila,indicePagina+1, indiceFila-1);

		            	//COLUMNA (B) - Validamos la informacion de la segunda columna (B) donde se encuentra la ZONA
		                /** la celda B# debe de tener un valor de tipo NUMERICO **/
		                Cell celdaBx = fila.getCell(COLUMNA_B);
		                	
	                	if (validaciones.validarCeldaTipoNumerico(celdaBx)) {
	                		ErroresFormato errorB = new ErroresFormato();
	                    	errorB.setError("Zona sin valor numérico");
	                    	errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja "+(indicePagina+1)+" debe de ser numérico");
	                        catalogoErrores.add(errorB);
	                    } else {
	                    	/** la celda B# debe de tener un valor de entre el 2 y el 9 */
		                    if (validaciones.validarValorEntre2y9(celdaBx)) {
		                    	ErroresFormato errorB = new ErroresFormato();
		                    	errorB.setError("Zona sin valor entre 2 y 9");
		                    	errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja "+(indicePagina+1)+" debe tener un valor del 2 al 9");
		                        catalogoErrores.add(errorB);
		                    }
	                    }
	
		                
		                //COLUMNA (C) - Validamos la informacion de la segunda columna (C) donde se encuentra la NUMERACION INICIAL
		                Cell celdaCx = fila.getCell(COLUMNA_C);
		                	
	                	if (validaciones.validarCeldaTipoNumerico(celdaCx)) {
	                        ErroresFormato errorC = new ErroresFormato();
	                        errorC.setError("Número inicial sin valor numérico");
	                        errorC.setDescripcion("La celda C"+(indiceFila+1)+" de la hoja "+(indicePagina+1)+" debe ser numérico");
	                        catalogoErrores.add(errorC);
	                    } else {
	                    	/** la celda C# debe de tener un valor de entre el 1 y el 3 */
		                    if (validaciones.validarLongitud10Digitos(celdaCx)) {
		                        ErroresFormato errorC = new ErroresFormato();
		                        errorC.setError("Número inicial sin longitud de 10 dígitos");
		                        errorC.setDescripcion("La celda C"+(indiceFila+1)+" de la hoja "+(indicePagina+1)+" debe tener una longitud de 10");
		                        catalogoErrores.add(errorC);
		
		                    }
	                    }
		                
		                //COLUMNA (D) - Validamos la informacion de la segunda columna (D) donde se encuentra la NUMERACION FINAL
		                /** la celda D# debe de tener un valor de tipo NUMERICO **/
		                Cell celdaDx = fila.getCell(COLUMNA_D);
		                
	                	if (validaciones.validarCeldaTipoNumerico(celdaDx)) {
	                		ErroresFormato errorD = new ErroresFormato();
	                        errorD.setError("Número final sin valor numérico");
	                        errorD.setDescripcion("La celda D"+(indiceFila+1)+" de la hoja "+(indicePagina+1)+" debe ser numérico");
	                        catalogoErrores.add(errorD);
	                    } else {
	                        if (validaciones.validarLongitud10Digitos(celdaDx)) {
	                        	ErroresFormato errorD = new ErroresFormato();
	                        	errorD.setError("Número final sin longitud de 10 dígitos");
	                        	errorD.setDescripcion("La celda D"+(indiceFila+1)+" de la hoja "+(indicePagina+1)+" debe tener una longitud de 10");
		                        catalogoErrores.add(errorD);
	                        }
	                    }
		                
		                //COLUMNA (E) - Validamos la informacion de la segunda columna (E) donde se encuentra la MODALIDAD
		            	/** la celda E# debe de tener un valor de MODALIDAD **/
		            	Cell celdaEx = fila.getCell(COLUMNA_E);
		            	
	            		if (validaciones.validarCeldaTipoNumerico(celdaEx)) {
	            			ErroresFormato errorE = new ErroresFormato();
	            			errorE.setError("Modalidad sin valor numérico");
	            			errorE.setDescripcion("La celda E"+(indiceFila+1)+" de la hoja "+(indicePagina+1)+" debe de ser numérico");
	                        catalogoErrores.add(errorE);
	                    } else {
	                        if (validaciones.validarValorEntre1y3(celdaEx)) {
	                        	ErroresFormato errorE = new ErroresFormato();
	                        	errorE.setError("Modalidad sin valor entre 1 y 3");
	                        	errorE.setDescripcion("El campo E"+(indiceFila+1)+" de la hoja "+(indicePagina+1)+" debe tener un valor del 1 al 3");
	                            catalogoErrores.add(errorE);
	                        }
	                    }
		            	
		            	//Si ya hubo errores en el formato ya no continuamos con las validaciones de la BD porque todas van a salir mal
		            	if (!catalogoErrores.isEmpty()) {
		            		continue;
		            	}
		            	
		            	//VALIDACIONES SOBRE LA NUMERACION COMPLETA DE LA FILA
		            	celdaCx.setCellType(Cell.CELL_TYPE_STRING);
		            	celdaDx.setCellType(Cell.CELL_TYPE_STRING);
		            	celdaEx.setCellType(Cell.CELL_TYPE_STRING);
		            	this.validarNumeracionesSolicitadasParaLiberar(
		            			celdaCx.getStringCellValue(), celdaDx.getStringCellValue(), celdaEx.getStringCellValue(), 
		            			proveedor, catalogoErrores, indicePagina, indiceFila);
		            }
		        }
	        }
	        
	        //Para el caso en que no haya hojas con datos de numeraciones
	        if (paginasProcesar.size() == 0) {
	        	ErroresFormato errorE = new ErroresFormato();
				errorE.setError("Sin registros de numeraciones");
				errorE.setDescripcion("El formato no contiene numeraciones para liberar, verifique la información de las hojas 2 y 3");
	            catalogoErrores.add(errorE);
	        }

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (LIBERACION DE NUMERACIONES) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3110.setErrores(catalogoErrores);
            archivo.close();

        	return H3110;
        }
        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());


        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {
        	
        	archivo.close();
        	H3110.setErrores(catalogoErrores);
        	
        	return H3110;
        }
        
        SolicitudLiberacionNg solicitud = (SolicitudLiberacionNg) carga.getSolicitud();
        List<LiberacionSolicitadaNg> liberacionesSolicitadas = new ArrayList<LiberacionSolicitadaNg>();
        try {

            //ID_PST_SOLICITANTE la celda D7 se busca el ID y se almacena en tabla sol_solcitud campo ID_PST_SOLICITANTE
            solicitud.setProveedorSolicitante(proveedor);

            //REPRESENTANTE LEGAL
            List<Contacto> representanteLegal = proveedoresService.getRepresentantesLegales("RL",
                    proveedor.getId());
            Contacto representante = representanteLegal.get(0);
            solicitud.setRepresentanteLegal(representante);
            
            //FET 
            solicitud.setFET(primerHoja.getRow(6).getCell(COLUMNA_C).toString());
            
            //FOLIO VE - ID_TRAMITE_CONTROL
            solicitud.setIdTramiteControl(new BigDecimal(primerHoja.getRow(6).getCell(COLUMNA_A).toString()));
            
            //LIBERACION_IFT
            solicitud.setLiberacionIft(false);
            
            //Clasificacion Archivistica
            ClasificacionArchivistica clasArch = numeracionNacionalService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitud.setClasificacionArchivistica(clasArch);
            

            //NUMERACIONES
            for (int indicePagina = 0; indicePagina < paginasProcesar.size(); indicePagina++) {
				
            	Sheet pagina = archivo.getSheetAt(paginasProcesar.get(indicePagina));
            	
                for (int indiceFila = 2; indiceFila <= ultimasFilasPaginas.get(indicePagina); indiceFila++) {

                	Row fila = pagina.getRow(indiceFila);
                	LiberacionSolicitadaNg ng = new LiberacionSolicitadaNg();
                	
                	//SOLICITUD
                	ng.setSolicitudLiberacion(solicitud);
                	
                	//ZONA - columna (B)
                    Cell celdaBx = fila.getCell(COLUMNA_B);
                	Region regionNum = new Region();
                    regionNum = otService.getRegionById(new BigDecimal((int) celdaBx.getNumericCellValue()));
                    ng.setRegion(regionNum);
                    
                    //COLUMNA (C)
                    Cell celdaCx = fila.getCell(COLUMNA_C);
                    String valorNumeracion = celdaCx.getStringCellValue();
                    Map<String,String> numeracionDescompuestaInicio = this.descomponerNumeracion(valorNumeracion);
                    int codigoNir = Integer.valueOf(numeracionDescompuestaInicio.get("NIR"));
                    int idSerie = Integer.valueOf(numeracionDescompuestaInicio.get("SNA"));
                    String numeracionInicio = numeracionDescompuestaInicio.get("NUMERACION");
                    
                    //NUMERACION INICIAL - columna (C)
                    ng.setNumInicio(numeracionInicio); 

                    //NIR - columna (C)
                    Nir nir = seriesService.getNirByCodigo(codigoNir);
                    ng.setCdgNir(codigoNir);
                    ng.setIdNir(nir.getId());
                    
                    //SERIE - columna (C)
                    ng.setSna(new BigDecimal(idSerie));
                    ng.setIdSerieInicial(new BigDecimal(idSerie));
                    
                    //ABN - columna (C)
                    ng.setIdAbn(nir.getAbn().getCodigoAbn());
                    
                    //COLUMNA (D)
                    Cell celdaDx = fila.getCell(COLUMNA_D);
                    valorNumeracion = celdaDx.getStringCellValue();
                    Map<String,String> numeracionDescompuestaFinal = this.descomponerNumeracion(valorNumeracion);
                    String numeracionFin = numeracionDescompuestaFinal.get("NUMERACION");
                    
                    //NUMERACION FINAL - columna (D)
                    ng.setNumFinal(numeracionFin);
                    
                    //TIPO MODALIDAD - columna (E)
                    Cell celdaEx = fila.getCell(COLUMNA_E);
                    if (celdaEx.getStringCellValue().equals("1")) {
                        ng.setTipoModalidad(null);
                        TipoRed tipoRed = new TipoRed();
                        tipoRed.setCdg(TipoRed.FIJA);
                        tipoRed.setDescripcion(TipoRed.FIJA_DESC);
                        ng.setTipoRed(tipoRed);
                    } else if (celdaEx.getStringCellValue().equals("2")) {
                        TipoModalidad tipoModalidad = proveedoresService.getTipoModalidadById("CPP");
                        ng.setTipoModalidad(tipoModalidad);
                        TipoRed tipoRed = new TipoRed();
                        tipoRed.setCdg(TipoRed.MOVIL);
                        tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
                        ng.setTipoRed(tipoRed);
                    } else if (celdaEx.getStringCellValue().equals("3")) {
                        TipoModalidad tipoModalidad = proveedoresService.getTipoModalidadById("MPP");
                        ng.setTipoModalidad(tipoModalidad);
                        TipoRed tipoRed = new TipoRed();
                        tipoRed.setCdg(TipoRed.MOVIL);
                        tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
                        ng.setTipoRed(tipoRed);
                    }
                    
                    //ID_PST_CONCESIONARIO
                    ng.setProveedorCesionario(proveedor);
                    
                    //ID_ESTATUS_LIBERACION
                    EstadoLiberacionSolicitada estadoLiberacionSolicitada = new EstadoLiberacionSolicitada();
                    estadoLiberacionSolicitada.setCodigo(EstadoLiberacionSolicitada.PENDIENTE);
                    estadoLiberacionSolicitada.setDescripcion(EstadoLiberacionSolicitada.TXT_PENDIENTE);
                    ng.setEstado(estadoLiberacionSolicitada);
                    
                    //INFORMACION DEL RANGO SERIE
                    this.obtenerInformacionRangoSerieParaLaNumeracion(ng);

                    liberacionesSolicitadas.add(ng);
                }
			}
            
            solicitud.setLiberacionesSolicitadas(liberacionesSolicitadas);
            
            SolicitudLiberacionNg slng =numeracionNacionalService.saveSolicitudLiberacion(solicitud);
            carga.setSolicitud(slng);
            
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (LIBERACION DE NUMERACIONES) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);
        	
        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3110.setErrores(catalogoErrores);
            archivo.close();

        	return H3110;
        }
        
        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);
        
        return H3110;
	}

	/**
	 * Método para validar la información del formato en cuanto a las series que se piden liberar (hoja 2 y hoja 3)
	 * 
	 * @param numeracionCompletaInicial: cadena que contiene la numeración inicial completa a 10 dígitos
	 * @param numeracionCompletaFinal: cadena que contiene la numeración final completa a 10 dígitos
	 * @param modalidad: cadena que contiene la modalidad de la serie a liberar
	 * @param catalogoErrores: lista donde se agregan los errores en caso de haberlos
	 * @param pagina: Número de pagina a la que pertenece el registro
	 * @param fila: Número de fila a la que pertenece el registro
	 * @throws Exception: Excepcion no controlada
	 */
	private void validarNumeracionesSolicitadasParaLiberar(
			String numeracionCompletaInicial, String numeracionCompletaFinal, String modalidad, Proveedor concesionario, 
			List<ErroresFormato> catalogoErrores, int pagina, int fila) throws Exception {

		//Sirve para saber si las validaciones mas sencillas no se completan y no tener que hacer la búsqueda en la base de datos
		boolean erroresAlInicio = false;
		
		//1.- Descomponemos la numeracion inicial
		Map<String,String> numeracionDescompuestaInicio = this.descomponerNumeracion(numeracionCompletaInicial);
		int codigoNirI = Integer.valueOf(numeracionDescompuestaInicio.get("NIR"));
        int idSerieI = Integer.valueOf(numeracionDescompuestaInicio.get("SNA"));
        int numeracionInicioI = Integer.valueOf(numeracionDescompuestaInicio.get("NUMERACION"));

        //2.- Descomponemos la numeracion final
        Map<String,String> numeracionDescompuestaFinal = this.descomponerNumeracion(numeracionCompletaFinal);
        int codigoNirF = Integer.valueOf(numeracionDescompuestaFinal.get("NIR"));
        int idSerieF = Integer.valueOf(numeracionDescompuestaFinal.get("SNA"));
        int numeracionInicioF = Integer.valueOf(numeracionDescompuestaFinal.get("NUMERACION"));

        //3.- Validamos que los NIR sean iguales para ambas numeraciones
        if (codigoNirI != codigoNirF) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("NIR numeración inicio y fin diferentes");
        	error.setDescripcion("El código NIR de la numeración inicio y de la numeración final no concuerdan para la fila " + (fila+1) + " de la hoja " + (pagina+1));
        	catalogoErrores.add(error);
            erroresAlInicio = true;
        }

        //4.- Validamos que las SERIES sean iguales para ambas numeraciones
        if (idSerieI != idSerieF) {
            ErroresFormato error = new ErroresFormato();
            error.setError("SERIE numeración inicio y fin diferentes");
            error.setDescripcion("La serie de la numeración inicio y de la numeración final no concuerdan para la fila " + (fila+1) + " de la hoja " + (pagina+1));
            catalogoErrores.add(error);
            erroresAlInicio = true;
        }
        
        //5.- Si no pasa las primeras 2 validaciones regresamos ya que no tendrían caso las subsecuentes
        if (erroresAlInicio) {
        	return;
        }
		//validar si el num_inicial - num_final  debe ser un multiplo de 1000
		int rango= numeracionInicioF+1-numeracionInicioI;
		if(!(rango%1000==0)){
			ErroresFormato error = new ErroresFormato();
			error.setError("Rango sin bloques de millar");
			error.setDescripcion("La diferencia del rango final contra el rango inicial no es un múltiplo de mil en la fila " + (fila+1) + " de la hoja " + (pagina+1) +
					", favor de validar la información");
			catalogoErrores.add(error);
			return;
		}


        //6.- Generamos la modalidad
        TipoRed tipoRed = null;
        TipoModalidad tipoModalidad = null;
        if (modalidad.equals("1")) {
            tipoRed = new TipoRed();
            tipoRed.setCdg(TipoRed.FIJA);
            tipoRed.setDescripcion(TipoRed.FIJA_DESC);
        } else if (modalidad.equals("2")) {
        	tipoModalidad = proveedoresService.getTipoModalidadById("CPP");
            tipoRed = new TipoRed();
            tipoRed.setCdg(TipoRed.MOVIL);
            tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
        } else if (modalidad.equals("3")) {
        	tipoModalidad = proveedoresService.getTipoModalidadById("MPP");
            tipoRed = new TipoRed();
            tipoRed.setCdg(TipoRed.MOVIL);
            tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
        }
        
        //7.- Buscamos el NIR
        Nir nir = seriesService.getNirByCodigo(codigoNirI);
        if(nir==null) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Numeración no encontrada");
        	error.setDescripcion("La numeración de la fila " + (fila+1) + " de la hoja " + (pagina+1) + 
                    " solicitada para liberar no se encuentra registrada en el sistema o no esta asignada para el proveedor, favor de validar la información");
        	catalogoErrores.add(error);
            return;
        }

        //8.- Realizamos la busqueda para encontrar la serie que se quiere liberar en base a las series encontradas
        List<RangoSerie> series = seriesService.findNumeracionesAsignadasSerieByNirSnaProveedorTipoRedTipoModalidad(
						nir.getId(), new BigDecimal(idSerieI), concesionario, tipoRed, tipoModalidad);

        //9.- Validamos que al menos encuentre un registro si no terminamos el proceso
        if (series == null || series.isEmpty()) {

        	ErroresFormato error = new ErroresFormato();
        	error.setError("Numeración no encontrada");
        	error.setDescripcion("La numeración de la fila " + (fila+1) + " de la hoja " + (pagina+1) + 
                    " solicitada para liberar no se encuentra registrada en el sistema o no esta asignada para el proveedor, favor de validar la información");
        	catalogoErrores.add(error);
            return;
        }

        //10.- Buscamos que entre las series registradas se encuentre la que esta en el formato para liberar
        boolean existe = false;
        for (RangoSerie rangoSerie : series) {

			//2.1.1.- Validamos si es una numeracion COMPLETA
			if (numeracionInicioI == rangoSerie.getNumInicioAsInt()
			&& numeracionInicioF == rangoSerie.getNumFinalAsInt()) {
				
				existe = true;
				
				// Validamos que el rango no este en un estatus diferente de ASIGNADO
				if (!rangoSerie.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
					ErroresFormato error = new ErroresFormato();
					error.setError("Estatus númeración diferente de asignada");
					error.setDescripcion("La numeración de la fila " + (fila + 1) + " de la hoja " + (pagina+1)
							+ " se encuentra en un estatus "+rangoSerie.getEstadoRango().getDescripcion()+", favor de validar la información");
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
				if (!rangoSerie.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
					ErroresFormato error = new ErroresFormato();
					error.setError("Estatus númeración diferente de asignada");
					error.setDescripcion("La numeración de la fila " + (fila + 1) + " de la hoja " + (pagina+1) 
							+ " se encuentra en un estatus "+rangoSerie.getEstadoRango().getDescripcion()+", favor de validar la información");
					catalogoErrores.add(error);
					break;
				}
			}
		}

        //11.- Validamos que si no existe regrese error
        if(!existe) {
        	ErroresFormato error = new ErroresFormato();
        	error.setError("Numeración no encontrada");
        	error.setDescripcion("La numeración de la fila " + (fila+1) + " de la hoja " + (pagina+1) + 
                    " solicitada para liberar no se encuentra registrada en el sistema, favor de validar la información");
        	catalogoErrores.add(error);
            return;
        }
	}

	/**
	 * Método que obtiene la información del rango_serie en base a la información generada 
	 * para el registro de la númeración y que complementara este último
	 * 
	 * @param numeracionSolicitada objeto con la información al momento de la númeración a liberar
	 */
	private void obtenerInformacionRangoSerieParaLaNumeracion(LiberacionSolicitadaNg numeracionSolicitada) throws Exception {
		
		//1.- Buscamos las series registradas para ese nir y sna
		List<RangoSerie> series =
				seriesService.findNumeracionesAsignadasSerieByNirSnaProveedorTipoRedTipoModalidad(
						numeracionSolicitada.getIdNir(), numeracionSolicitada.getSna(), 
						numeracionSolicitada.getProveedorCesionario(), 
						numeracionSolicitada.getTipoRed(), numeracionSolicitada.getTipoModalidad());
		 
		//2.- Recorremos las series encontradas para encontrar la correcta y obtener la información
		for (RangoSerie rangoSerie : series) {

			//2.1.1.- Validamos si es una numeracion COMPLETA
			if (numeracionSolicitada.getNumInicioAsInt() == rangoSerie.getNumInicioAsInt()
			&& numeracionSolicitada.getNumFinalAsInt() == rangoSerie.getNumFinalAsInt()) {

				numeracionSolicitada.setFraccionamientoRango(NO_HAY_FRACCIONAMIENTO);
				numeracionSolicitada.setFechaAsignacion(rangoSerie.getFechaAsignacion());
				numeracionSolicitada.setIdaPnn(rangoSerie.getIdaPnn());
				numeracionSolicitada.setIdoPnn(rangoSerie.getIdoPnn());
				numeracionSolicitada.setConsecutivoAsignacion(rangoSerie.getConsecutivoAsignacion());
				numeracionSolicitada.setNumOficioRango(rangoSerie.getOficioAsignacion());

			//2.1.2.- Validamos si es una numeracion FRACCIONADA
			} else if (
			   numeracionSolicitada.getNumInicioAsInt() >= rangoSerie.getNumInicioAsInt()
			&& numeracionSolicitada.getNumInicioAsInt() < rangoSerie.getNumFinalAsInt()
			&& numeracionSolicitada.getNumFinalAsInt() <= rangoSerie.getNumFinalAsInt()
			&& numeracionSolicitada.getNumFinalAsInt() > rangoSerie.getNumInicioAsInt()) {

				numeracionSolicitada.setFraccionamientoRango(SI_HAY_FRACCIONAMIENTO);
				numeracionSolicitada.setFechaAsignacion(rangoSerie.getFechaAsignacion());
				numeracionSolicitada.setIdaPnn(rangoSerie.getIdaPnn());
				numeracionSolicitada.setIdoPnn(rangoSerie.getIdoPnn());
				numeracionSolicitada.setConsecutivoAsignacion(rangoSerie.getConsecutivoAsignacion());
				numeracionSolicitada.setNumOficioRango(rangoSerie.getOficioAsignacion());
			}
		}

		//Validamos que se haya encontrado la información si no tiramos una excepcion (en base al valor de fraccionamiento_rango)
		if (numeracionSolicitada.getFraccionamientoRango() == null || numeracionSolicitada.getFraccionamientoRango().isEmpty()) {

			throw new Exception(
					"NO SE ENCONTRO LA INFORMACIÓN de la numeración que se quiere liberar, " +
					"aun que ya paso la validación, datos: CODIGO NIR " + numeracionSolicitada.getCdgNir() + " SERIE " + numeracionSolicitada.getSna());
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
		String codigoNir = "";
		String idSerie = "";
		String numeracion = "";
		
		String primerosDosDigitos = numeracionCompleta.substring(0, 2);
		
		if (primerosDosDigitos.equals("55") || primerosDosDigitos.equals("56")
		|| primerosDosDigitos.equals("33") || primerosDosDigitos.equals("81")) {
			codigoNir = numeracionCompleta.substring(0, 2);
			idSerie = numeracionCompleta.substring(2, 6);
			numeracion = numeracionCompleta.substring(6, 10);
		} else {
			codigoNir = numeracionCompleta.substring(0, 3);
			idSerie = numeracionCompleta.substring(3, 6);
			numeracion = numeracionCompleta.substring(6, 10);
		}
		
		numeracionPartes.put("NIR", codigoNir);
		numeracionPartes.put("SNA", idSerie);
		numeracionPartes.put("NUMERACION", numeracion);
		
		return numeracionPartes;
	}
}
