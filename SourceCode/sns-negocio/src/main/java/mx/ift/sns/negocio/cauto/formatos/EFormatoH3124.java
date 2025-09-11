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

import mx.ift.sns.dao.mnc.IRangoMNCDao;
import mx.ift.sns.dao.solicitud.ISolicitudDao;
import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.mnc.CesionSolicitadaMNC;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.SolicitudCesionMNC;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.mnc.ICodigoMNCFacade;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.utils.FuncionesGenerales;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3124 que pertenece a la cesión de códigos de red movil (MNC)
 * 
 * @author Silvia Miranda Bravo
 *
 */
@Named
public class EFormatoH3124 implements Serializable {


	/** Número serializable de la clase */
	private static final long serialVersionUID = -4448308518515308063L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3124.class);

	/** Código del formato de cesión de MNC */
	private static final String CODIGO_FORMATO = "H3124";
	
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
    private IRangoMNCDao rangoMNCDao;
	
	/** Servicio de CPSN. */
    @EJB(mappedName = "CodigoMNCFacade")
    private ICodigoMNCFacade mncFacade;
    
	/** Servicio de Solicitud. */
    @Inject
    private ISolicitudDao SolicitudDao;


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
        Proveedor cedente = null; //Celda C del Archivo
        Proveedor cesionario = null; //Celda D del Archivo
        BigDecimal vCelda = null;//Valor del celda para validar tipo de solicitud
        Sheet primerHoja = null;
        Sheet segundaHoja = null;
        FormatoDTO H3124 = new FormatoDTO();
        H3124.setFormato(CODIGO_FORMATO);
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
	        //vCelda = BigDecimal.valueOf(celdaA7.getNumericCellValue());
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
		        	errorProveedor.setError("Cedente inexistente");
		        	errorProveedor.setDescripcion("No se encontro el cedente (celda D7) con el FET proporcionado, verifique la información");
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
	            errorF7.setError("Código IDO o IDA del proveedor solicitante sin valor numérico");
	            errorF7.setDescripcion("La celda F7 de la primera hoja debe de ser tener un valor numérico");
	            catalogoErrores.add(errorF7);
				}else {
					CatalogoCodigosPst proveedorSolicitanteIdoIda = null;
					celdaF7.setCellType(Cell.CELL_TYPE_STRING);
	        		BigDecimal idoIdaSolicitante = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());
	        		//proveedorSolicitanteIdoIda = this.proveedoresService.findCodigoPstByCodigo(idoIdaSolicitante);
					proveedorSolicitanteIdoIda = this.asigacionesService.getCodigoByFETAndCodigo(celdaD7.toString(), idoIdaSolicitante);
					if(proveedorSolicitanteIdoIda !=null)
						cesionario = proveedorSolicitanteIdoIda.getPst();
						if ( Objects.isNull(proveedorSolicitanteIdoIda) || !Objects.equals(cesionario.getId(), proveedorSolicitanteIdoIda.getPst().getId())){
							ErroresFormato errorF7 = new ErroresFormato();
							errorF7.setError("El 'CÓDIGO IDO O IDA DEL PROVEEDOR QUE RECIBE' no corresponde con el FET o FER que recibe indicado");
							errorF7.setDescripcion("Validar que el Código IDO o IDA (celda F7) corresponda al FET o FER que recibe (celda D7)");
							catalogoErrores.add(errorF7);
						}
						//if (!Objects.equals(proveedorSolicitanteIdoIda.getCodigo(), idoIdaSolicitante)) {//M25 celda F7(ido) con celda D7(FET)
						if (validarCodigoCoincide(proveedorSolicitanteIdoIda,idoIdaSolicitante)) {
							ErroresFormato errorF7 = new ErroresFormato();
							errorF7.setError("El 'CÓDIGO IDO O IDA DEL PROVEEDOR QUE RECIBE EL (LOS) CÓDIGO(S) DE RED MÓVIL' no corresponde con el FET o FER que recibe indicado.");
							errorF7.setDescripcion("Validar que el Código IDO o IDA (celda F7) corresponda al FET o FER que recibe el (los) códigos de red móvil (celda D7)");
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
	            errorH7.setError("Código IDO o IDA del proveedor solicitante sin valor numérico");
	            errorH7.setDescripcion("La celda H7 de la primera hoja debe de ser tener un valor numérico");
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
						ErroresFormato errorH7 = new ErroresFormato();
						errorH7.setError("El 'CÓDIGO IDO O IDA DEL PROVEEDOR QUE CEDE' no corresponde con el FET o FER que cede indicado");
						errorH7.setDescripcion("Validar que el Código IDO o IDA (celda H7) corresponda al FET o FER que cede (celda C7)");
						catalogoErrores.add(errorH7);
					}
				//if (!Objects.equals(proveedorSolicitanteIdoIda.getCodigo(), idoIdaSolicitante)) {//M26 celda H7(ido) con celda C7(FET)
				if (validarCodigoCoincide(proveedorSolicitanteIdoIda,idoIdaSolicitante)) {
					ErroresFormato errorH7 = new ErroresFormato();
					errorH7.setError("El 'CÓDIGO IDO O IDA DEL PROVEEDOR QUE CEDE EL (LOS) CÓDIGO(S) DE RED MÓVIL' no corresponde con el FET o FER que recibe indicado no corresponde con el FET o FER que cede indicado.");
					errorH7.setDescripcion("Validar que el Código IDO o IDA (celda H7) corresponda al FET o FER que cede el (los) códigos de red móvil (celda C7)");
					catalogoErrores.add(errorH7);
				}
	        }

	        /** la celda I7 debe de tener un valor numerico **/
	        Cell celdaI7 = primerHoja.getRow(FILA_CON_DATOS_7).getCell(COLUMNA_I);
	        if (celdaI7 != null && celdaI7.getCellType() != Cell.CELL_TYPE_BLANK) {
	        	String folio = String.valueOf((celdaI7.getCellType() == Cell.CELL_TYPE_NUMERIC ? (long)celdaI7.getNumericCellValue() : celdaI7.getStringCellValue()));
	        	if (!validaciones.esAlfanumericoNumerosYletras(folio)) {
	            ErroresFormato errorI7 = new ErroresFormato();
	            errorI7.setError("Folio de inscripción al RPC sin valor alfanumérico");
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
	            H3124.setErrores(catalogoErrores);
	            archivo.close();

	        	return H3124;

	        } else if (!celdaJ7.getStringCellValue().trim().equalsIgnoreCase("ACEPTO")) {

	        	ErroresFormato errorJ7 = new ErroresFormato();
	        	errorJ7.setError("Celda sin valor 'ACEPTO'");
	        	errorJ7.setDescripcion("La celda J7 de la primera hoja debe tener el valor ACEPTO");
	            catalogoErrores.add(errorJ7);
	        }
	        
	      //************************************************* SEGUNDA HOJA *************************************************/
	        segundaHoja = archivo.getSheetAt(1);
	        
	        for (int indiceFila = 2; indiceFila <= segundaHoja.getLastRowNum(); indiceFila++) {
 
	        	Row fila = segundaHoja.getRow(indiceFila);
	        	Boolean celdaB = false;
	        	
	        	try {
	        		
	        		if(fila.getCell(COLUMNA_B) == null) { //Si viene vacío y sin formato
	        			celdaB = true;
	        		} else {
	        		
			        	int cellType = fila.getCell(COLUMNA_B).getCellType();
		                celdaB = cellType != Cell.CELL_TYPE_BLANK;
		                
		                if (cellType == Cell.CELL_TYPE_STRING) {
	
		                	String valorEnLaCelda = fila.getCell(COLUMNA_B).getStringCellValue();
							//String valorEnLaCelda = fila.getCell(1).getStringCellValue();
		                	if(valorEnLaCelda.trim().isEmpty()) {
		                		celdaB = false;
		                	}
		                }
	        		}
		        } catch (NullPointerException e) {
		        	LOGGER.debug("Ultima fila con datos (columna B): " + indiceFila);
		        }
	        
	        	if (!celdaB && indiceFila > 2) {
	        		
	        		ultimaFilaConDatos = indiceFila-1; //para saber cual fue la ultima fila con datos
	            	indiceFila = segundaHoja.getLastRowNum();
	
	        	} else {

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

	        		//COLUMNA (B) - Validamos la informacion de la segunda columna (B) donde se encuentra la numeracion INICIAL
		        	/** la celda B# debe de tener un valor de tipo NUMERICO o un string de número **/
		        	Cell celdaBx = fila.getCell(COLUMNA_B);
		        	if (validaciones.validarCeldaTipoNumericoOTipoStringNumerico(celdaBx)) {
		        		ErroresFormato errorB = new ErroresFormato();
		        		errorB.setError("Código de red móvil sin valor numérico");
		        		errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja 2 debe ser numérico");
		        		catalogoErrores.add(errorB);
		        	} else {
		        		
		        		/** la celda B# debe de tener un valor de longitug mínima de 1*/
		        		if (celdaBx.getNumericCellValue() <= Double.valueOf(0)) {
		        			ErroresFormato errorB = new ErroresFormato();
		        			errorB.setError("Código de red móvil sin longitud mínima de 1 digito");
		        			errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja 2 debe tener una longitud mínima de 1 dígito y no debe ser 0");
		        			catalogoErrores.add(errorB);
		        		}
		        		
		        		/** la celda B# debe de tener un valor de longitug máxima de 3*/
		        		if (celdaBx.getNumericCellValue() > Double.valueOf(999)) {
		        			ErroresFormato errorB = new ErroresFormato();
		        			errorB.setError("Código de red móvil sin longitud máxima de 3 digitos");
		        			errorB.setDescripcion("La celda B"+(indiceFila+1)+" de la hoja 2 debe tener una longitud máxima de 3");
		        			catalogoErrores.add(errorB);
		        		}
		        	}
		        	
		        	//Si ya hubo errores en el formato ya no continuamos con las validaciones de la BD porque todas van a salir mal
		           	if (!catalogoErrores.isEmpty()) {
		           		continue;
		           	}
	                
		           	//VALIDACIONES SOBRE LOS CODIGOS DE RED MOVIL CONTRA LA BD
		           	this.validarCodigosParaCesionar(new BigDecimal(celdaBx.getNumericCellValue()), cedente, catalogoErrores, indiceFila);
		           	
		           	
					//VALIDACIONES SOBRE EL TIPO DE SOLICITUD CONTRA LA BD
		           	//this.validarTipoSolicitud(new BigDecimal(celdaBx.getNumericCellValue()), SolSolicitud , catalogoErrores, indiceFila);
		         
		        }
	        }
	        
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CESION MNC) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3124.setErrores(catalogoErrores);
            archivo.close();

        	return H3124;
        }
        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());


        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {
        	
        	archivo.close();
        	H3124.setErrores(catalogoErrores);
        	
        	return H3124;
        }

        try {
        	
        	SolicitudCesionMNC solicitudCesion = (SolicitudCesionMNC)cargaAutoEntity.getSolicitud();
        	List<CesionSolicitadaMNC> cesionesSolicitadas = new ArrayList<CesionSolicitadaMNC>();
        	
        	//ID_TRAMITE CONTROL - la celda A7 se almacena en tabla sol_solcitud campo ID_TRAMITE_CONTROL
        	solicitudCesion.setIdTramiteControl(new BigDecimal((int) primerHoja.getRow(FILA_CON_DATOS_7).getCell(0).getNumericCellValue()));
        	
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
            ClasificacionArchivistica clasArch = mncFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitudCesion.setClasificacionArchivistica(clasArch);
            
            //CODIGOS DE RED MOVIL EN EL FORMATO
            for (int i = 2; i <= ultimaFilaConDatos; i++) {

            	Row fila = segundaHoja.getRow(i);
            	CesionSolicitadaMNC mncSolicitado = new CesionSolicitadaMNC();
            	
            	//SOLICITUD
            	mncSolicitado.setSolicitudCesion(solicitudCesion);
            	
            	//ESTATUS
            	EstadoCesionSolicitada estado = new EstadoCesionSolicitada();
            	estado.setCodigo(EstadoCesionSolicitada.PENDIENTE);
            	estado.setDescripcion(EstadoCesionSolicitada.TXT_PENDIENTE);
            	mncSolicitado.setEstatus(estado);
            	
            	//INFORMACION DEL CODIGO DE RED MOVIL DESDE LA BD
            	Cell celdaBx = fila.getCell(COLUMNA_B);
                this.obtenerInformacionCodigosRedMovil(mncSolicitado, new BigDecimal(celdaBx.getNumericCellValue()), cedente);

                cesionesSolicitadas.add(mncSolicitado);
            }
            
            solicitudCesion.setCesionesSolicitadas(cesionesSolicitadas);
            //mncFacade.saveSolicitudCesion(solicitudCesion);
            cargaAutoEntity.setSolicitud(solicitudCesion);
            
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CESION MNC) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3124.setErrores(catalogoErrores);
            archivo.close();

        	return H3124;
        }
        
        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);
        
        return H3124;
	}
	
// Inicio -Metodo para validar IDO/IDA
    private boolean validarCodigoCoincide(CatalogoCodigosPst proveedor, BigDecimal codigoCelda) {
        return proveedor != null && Objects.equals(proveedor.getCodigo(), codigoCelda);
    }
//Fin -Metodo para validar IDO/IDA

	/**
	 * Método que valida que un código de red móvil este asignado al proveedor
	 * 
	 * @param mnc: código de red movil que se supone esta asignado al proveedor
	 * @param cedente: Probeedor que debe tener asignado el código
	 * @param catalogoErrores: Lista donde se guardan los errores
	 * @param fila: Número de fila del formato que se esta validando
	 * @throws Exception
	 */
	
   
    private void validarCodigosParaCesionar(BigDecimal idMNC, Proveedor cedente, List<ErroresFormato> catalogoErrores, int fila) throws Exception {
		//Buscar el rango sin filtrar por proveedor
    	
		RangoMNC rangoEncontrado = rangoMNCDao.findCodigoRedMovilPorID(idMNC); 
		
		if (rangoEncontrado == null) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Código de red móvil no encontrado");
        	error.setDescripcion("El código de la fila " + (fila+1) +  " de la hoja 2 solicitado para cesión no se encuentra registrado en el sistema " +
        			"o no esta asignado para el proveedor que está capturado en el formato, favor de validar la información");
            catalogoErrores.add(error);
            return;
		}
 
		BigDecimal idSolicitud = new BigDecimal(rangoMNCDao.getSolicitudByIdMnc(idMNC));
		
		boolean rangoByMNC = rangoMNCDao.findRangoMNCbyIdAndsolicitud(idMNC, idSolicitud);
		//if(!Objects.equals(rangoEncontrado.getSolicitud().getId(),RangoByMNC.getSolicitud().getId() )) {
		if(!rangoByMNC){
			ErroresFormato error = new ErroresFormato();
		    error.setError("No se encuentran los códigos de red móvil.");
		    error.setDescripcion("Inconsistencia en la información del PST con respecto a los códigos de red móvil a ceder.");
		    catalogoErrores.add(error);
	    	return;
		}
		
		
		Integer getIdTipoSolicitud = rangoMNCDao.recuperaIdTipoSolicitudByIdmncAndIdSolicitud(idMNC, idSolicitud);
		if(!TipoSolicitud.ASIGNACION_CODIGO_RED_MOVIL.equals(getIdTipoSolicitud) && !TipoSolicitud.CESION_CODIGOS_RED_MOVIL.equals(getIdTipoSolicitud)) {
			ErroresFormato error = new ErroresFormato();
		    error.setError("No se encuentran los códigos de red móvil.");
		    error.setDescripcion("Inconsistencia en la información del PST con respecto a los cósigos de red móvil a ceder.");
		    catalogoErrores.add(error);
		    return;
		}

		
		if (!Objects.equals(cedente.getId(), rangoEncontrado.getAsignatario().getId())) {
			ErroresFormato error = new ErroresFormato();
		     	error.setError("Código no pertenece al proveedor");
		      	error.setDescripcion("El código de la fila " + (fila+1) + 
		              	" de la hoja 2 solicitado para cesión no se encuentra asignado al proveedor capturado en el formato, favor de validar");
		       	catalogoErrores.add(error);
		         return; 
			}
	}
	
	/**
	 * Método que valida que el tipo de solicitud para un código de red móvil tengael valor 28 o 29
	 * 
	 * @param tipoSolicitud: tipo de solicitud asignado al H3124
	 * @param catalogoErrores: Lista donde se guardan los errores
	 * @param fila: Número de fila del formato que se esta validando
	 * @throws Exception
	 */
	
//	private void validarTipoSolicitud(BigDecimal idMNC, BigDecimal SolSolicitud, List<ErroresFormato> catalogoErrores, int fila) throws Exception {
//
//		//RangoMNC rangoEncontrado = rangoMNCDao.findCodigoRedMovilPorID(idMNC);
//		RangoMNC rangoEncontrado = rangoMNCDao.findSolSolicitudPorID(idMNC, SolSolicitud);
//		
//		Solicitud tSolicitudEncontrada = SolicitudDao.getByIdSolicitud(SolSolicitud);// error
//	
//		
//		if (tSolicitudEncontrada.getId() == null || rangoEncontrado == null) {
//	        ErroresFormato error = new ErroresFormato();
//	        error.setError("Tipo de solicitud inválido");
//	        error.setDescripcion("El tipo de solicitud no está definido.");
//	        catalogoErrores.add(error);
//	        return;
//	    }
//		
//		 
//		if(!Objects.equals(rangoEncontrado.getSolicitud().getId(),tSolicitudEncontrada.getId()) ) {
//			ErroresFormato error = new ErroresFormato();
//		    error.setError("No se encuentran los códigos de red móvil.");
//		    error.setDescripcion("Inconsistencia en la información del PST con respecto a los códigos de red móvil a ceder.");
//		    catalogoErrores.add(error);
//		    return;
//	    }
//		
//	}
	
	/**
	 * Método para obtener la información del código de red móvil de la base de datos para pasarla a la solicitud
	 * 
	 * @param mncSolicitado: objeto al que se le tiene que setear la información
	 * @param idMNC: Identificador del código de red móvil
	 * @param cedente: Proveedor que tiene asignado el código
	 */
	private void obtenerInformacionCodigosRedMovil(CesionSolicitadaMNC mncSolicitado, BigDecimal idMNC, Proveedor cedente) {

		RangoMNC rangoEncontrado = rangoMNCDao.findCodigoRedMovilPorIDyPorProveedor(idMNC, cedente);
		
		mncSolicitado.setMnc(rangoEncontrado.getMnc());
		mncSolicitado.setMsinInicio(rangoEncontrado.getMsinInicio());
		mncSolicitado.setMsinFin(rangoEncontrado.getMsinFin());
	}
}
