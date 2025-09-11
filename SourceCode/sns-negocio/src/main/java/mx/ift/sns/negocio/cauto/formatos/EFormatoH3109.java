package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

import javax.ejb.EJB;
import javax.inject.Named;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.RangoSerie;
import mx.ift.sns.modelo.ng.RedistribucionSolicitadaNg;
import mx.ift.sns.modelo.ng.SolicitudRedistribucionNg;
import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoModalidad;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.series.Nir;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoRedistribucionSolicitada;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.ISeriesService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.utils.FuncionesGenerales;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3109 que pertenece al CAMBIO DE MODALIDAD para NN
 * 
 * @author Roberto Shirásago Domínguez
 */
@Named
public class EFormatoH3109 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 6342294182673815528L;

    /** Constante del log de la clase */
    private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3109.class);

    /** Valor que indica que no existe fraccionamiento para la serie */
    private static final String NO_HAY_FRACCIONAMIENTO = "N";

    /** Valor que indica que existe fraccionamiento para la serie */
    private static final String SI_HAY_FRACCIONAMIENTO = "S";

    /** Código del formato de redisttibucion cambio modalidad */
    private static final String CODIGO_FORMATO = "H3109";

    @EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;

    @EJB(mappedName = "OrganizacionTerritorialService")
    private IOrganizacionTerritorialService otService;

    @EJB(name = "NumeracionGeograficaService")
    private INumeracionGeograficaService numeracionNacionalService;
    
    @EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solArchService;

    @EJB(name = "SeriesService")
    private ISeriesService seriesService;

    /** Constantes de columnas en hoja 1 eformato */
    private static final int HOJA_1 = 0;
    private static final int COLUMNA_A = 0;
	private static final int COLUMNA_B = 1;
	private static final int COLUMNA_C = 2;
	private static final int COLUMNA_D = 3;
	private static final int COLUMNA_E = 4;
	private static final int COLUMNA_F = 5;
	private static final int COLUMNA_G = 6;

    /** Datos de la fila en hoja 1 eformato */
    private static final int FILA_DATOS = 6;

    /** Constantes de hojas del formato */
    private static final int HOJA_2 = 1;

	/**Valor para indicar el numero de ceros para los tipos IDO IDA IDD**/
	private static final int NUMERO_CEROS_IDD = 3;
    /**
     * Método para procesar el formato
     * @param file: el archivo como tal
     * @param idSolicitud: identificador del registro de la solicitud
     * @return List<CatalogoErroresEntity>: Lista con errores generados
     * @throws Exception: Excepcion en caso de haber algun error inesperado
     */
    public FormatoDTO procesarFormato(FileInputStream file, Solicitud pSolicitud, String pStatusCauto,String fileName) throws Exception {

        LOGGER.info("Inicio del procesamiento del eFormato " + CODIGO_FORMATO);

        List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
		Workbook archivo = FuncionesGenerales.getWorkBook(file,fileName);
        ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
        FormatoDTO H3109 = new FormatoDTO();
        Proveedor proveedor = null;
        Sheet primerHoja = null;
        Sheet segundaHoja = null;
        int ultimaFilaConDatos = 0;

        try {
	        // 1.- Se valida la infomación que se encuentra en el archivo (unicamente tipos de datos, formatos, etc.)
	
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
			Cell celdaA7 = primerHoja.getRow(6).getCell(COLUMNA_A);
			if (validaciones.validaSINull(celdaA7)) {
				ErroresFormato errorA7 = new ErroresFormato();
				errorA7.setError("Folio ventanilla sin valor");
				errorA7.setDescripcion("La celda A7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorA7);
			} else if (validaciones.validarCeldaTipoNumerico(celdaA7)) {
				ErroresFormato errorA7 = new ErroresFormato();
				errorA7.setError("Folio ventanilla sin valor numérico");
				errorA7.setDescripcion("La celda A7 de la primera hoja debe tener un valor numérico");
				catalogoErrores.add(errorA7);
			} else {
				BigDecimal folioVeAux = new BigDecimal(celdaA7.toString());
				if (solArchService.existSolByFolioVEAndDiferentSolicitud(folioVeAux, pSolicitud.getId())) {
					ErroresFormato error = new ErroresFormato();
					error.setError("El Folio ventanilla ya existe");
					error.setDescripcion(String.format("El folio de ventanilla %s de la hoja %s ya existe en trámite",
							folioVeAux.intValue(), "eFormato"));
					catalogoErrores.add(error);
				}
			}
	        
	        
	        /** la celda B7 debe de tener un valor de tipo fecha **/
	        Cell celdaB7 = primerHoja.getRow(6).getCell(COLUMNA_B);
			if (validaciones.validaSINull(celdaB7)){
				ErroresFormato errorB7 = new ErroresFormato();
				errorB7.setError("Fecha de solicitud sin valor");
				errorB7.setDescripcion("La celda B7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorB7);
			}else if (validaciones.validarCeldaTipoFecha(celdaB7)) {
	        	ErroresFormato errorB7 = new ErroresFormato();
	        	errorB7.setError("Fecha solicitud sin valor tipo fecha");
	        	errorB7.setDescripcion("La celda B7 de la primera hoja debe tener un valor tipo fecha dd/mm/yyyy");
	            catalogoErrores.add(errorB7);
	        }
	
	        /** la celda C7 debe de tener un formato **/
	        Cell celdaC7 = primerHoja.getRow(6).getCell(COLUMNA_C);
			if (validaciones.validaSINull(celdaC7)) {
				ErroresFormato errorC7 = new ErroresFormato();
				errorC7.setError("Campo C7 sin valor");
				errorC7.setDescripcion("El campo C7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorC7);
			}else if (validaciones.validarCeldaFET(celdaC7)) {
	        	ErroresFormato errorC7 = new ErroresFormato();
	        	errorC7.setError("Folio expediente sin valor tipo XXX######XX-######");
	        	errorC7.setDescripcion("La celda C7 de la primera hoja no cumple con el tipo de dato especifico [A-Z]{3}[0-9]{6}[A-Z]{2}-[0-9]{6}");
	            catalogoErrores.add(errorC7);
	        }else {
	        	proveedor = proveedoresService.getProveedorByFET(celdaC7.toString());
	        	
	        	if (proveedor == null) {
		        	ErroresFormato errorProveedor = new ErroresFormato();
		        	errorProveedor.setError("Proveedor inexistente");
		        	errorProveedor.setDescripcion("No se encontro el proveedor (celda C7) con el FET proporcionado, verifique la información");
		            catalogoErrores.add(errorProveedor);
		            archivo.close();
	
		        	//return H3109;
		        }
	        }
	
	        /** la celda D7 debe estan en la base de datos **/
	        Cell celdaD7 = primerHoja.getRow(6).getCell(COLUMNA_D);
	        if (validaciones.validaSINull(celdaD7)) {
				ErroresFormato errorD7 = new ErroresFormato();
				errorD7.setError("Campo D7 sin valor");
				errorD7.setDescripcion("El campo D7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorD7);
	        }else { 

				if (validaciones.tieneMinusculas(celdaD7.getStringCellValue()) ||
						validaciones.tieneAcentos(celdaD7.getStringCellValue())){
					ErroresFormato errorE7 = new ErroresFormato();
					errorE7.setError("El 'NOMBRE, DENOMINACIÓN O RAZÓN SOCIAL DEL PROVEEDOR SOLICITANTE' no tiene el formato de solo mayúsculas y sin acentos");
					errorE7.setDescripcion("El proveedor que recibe la numeración nacional (celda D7) debe estar en mayúsculas y no debe tener acentos");
					catalogoErrores.add(errorE7);
				}
				
				String namePstDb = null;
				String namePstFile = null;
				if(proveedor!=null) {
				namePstDb = StringUtils.stripAccents(proveedor.getNombre());
				namePstFile = StringUtils.stripAccents(celdaD7.getStringCellValue());
				if (!namePstDb.equals(namePstFile)){
					ErroresFormato errorD7 = new ErroresFormato();
					errorD7.setError("Nombre del proveedor inexistente");
					errorD7.setDescripcion("No se encontro el nombre del proveedor (celda D7)");
					catalogoErrores.add(errorD7);
				}
				}
				
	        }
	
	        /** la celda E7 debe de tener un valor de tipo NUMERICO **/
	        Cell celdaE7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_E);
	        if (validaciones.validaSINull(celdaE7)){
				ErroresFormato errorF7 = new ErroresFormato();
				errorF7.setError("Campo F7 sin valor");
				errorF7.setDescripcion("El campo F7 viene vacío, favor de indicar el valor en el archivo");
				catalogoErrores.add(errorF7);
			}else {
	        if (!validaciones.validaFormatoNumericoConCeros(celdaE7,NUMERO_CEROS_IDD)) {
	            ErroresFormato error = new ErroresFormato();
	            error.setError("IDO/IDA sin valor numérico");
	            error.setDescripcion("La celda E7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(error);
	
	        } else {
	        	
	        	/** Validamos que el ido del proveedor sea el mismo que está en el formato **/
				BigDecimal idoIdaSolicitante = FuncionesGenerales.convertStringToDouble(celdaE7.getStringCellValue());
				if(proveedor!=null) {
	            if (proveedor.getIdo() != null && proveedor.getIdo().compareTo(new BigDecimal(0)) > 0
	            && proveedor.getIdo().compareTo(idoIdaSolicitante) != 0) {
	            	
	            	ErroresFormato error = new ErroresFormato();
	                error.setError("IDO diferente al del proveedor registrado en el sistema");
	                error.setDescripcion("La celda E7 de la primera hoja con el IDO del proveedor tiene un valor diferente al registrado en el sistema "+
	                					" (en el sistema es: " + proveedor.getIdo() + ", en eformato: "+ idoIdaSolicitante+ ")");
	                catalogoErrores.add(error);
	            }
	            /** Validamos que el ida del proveedor sea el mismo que está en el formato **/
	            else if (proveedor.getIda() != null && proveedor.getIda().compareTo(new BigDecimal(0)) > 0
	            && proveedor.getIda().compareTo(idoIdaSolicitante) != 0) {
	
	            	ErroresFormato error = new ErroresFormato();
	                error.setError("IDA diferente al del proveedor registrado en el sistema");
	                error.setDescripcion("La celda E7 de la primera hoja con el IDA del proveedor tiene un valor diferente al registrado en el sistema "+
	                					" (en el sistema es: " + proveedor.getIda() + ", en eformato: "+ idoIdaSolicitante + ")");
	                catalogoErrores.add(error);
	            }
	        }
		}
			}
	        /** la celda F7 debe de tener un valor de tipo NUMERICO **/
	        Cell celdaF7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_F);
        	String numeracionNancioceldaF7 = String.valueOf((celdaF7.getCellType() == Cell.CELL_TYPE_NUMERIC ? (long)celdaF7.getNumericCellValue() : celdaF7.getStringCellValue()));
	        if (!numeracionNancioceldaF7.isEmpty()) {
		        if(!validaciones.validarLetras(numeracionNancioceldaF7)){
		        	 ErroresFormato eForm = new ErroresFormato();
		             eForm.setError("El valor no contiene un SI o NO");
		             eForm.setDescripcion("La celda F7 debe tener un valor SI o NO.");
		             catalogoErrores.add(eForm);
		        }else {
	            if (validaciones.validarValorSioNo(celdaF7)) {
	                ErroresFormato eForm = new ErroresFormato();
	                eForm.setError("El valor no contiene un SI o NO");
	                eForm.setDescripcion("La celda F7 debe tener un valor SI o NO.");
	                catalogoErrores.add(eForm);
	            }
	            }
	        } else {
	            ErroresFormato eForm = new ErroresFormato();
	            eForm.setError("El valor no debe ser vacío");
	            eForm.setDescripcion("La celda F7 debe tener un valor SI o NO.");
	            catalogoErrores.add(eForm);
	        }
	
	        /** La celda G7 debe tener un valor ACEPTO **/
	        Cell celdaG7 = primerHoja.getRow(6).getCell(COLUMNA_G);
			String numeracionNancioceldaG7 = String.valueOf((celdaG7.getCellType() == Cell.CELL_TYPE_NUMERIC ? (long)celdaG7.getNumericCellValue() : celdaG7.getStringCellValue().trim()));

	        if(!validaciones.validaSINull(celdaG7)) {
	        if (numeracionNancioceldaG7.equalsIgnoreCase("NO ACEPTO")) {
	        	ErroresFormato errorG7 = new ErroresFormato();
	            errorG7.setError("Manifestación con valor diferente a ACEPTO");
	            errorG7.setDescripcion("La celda G7 de la primera hoja debe tener el valor ACEPTO");
	            catalogoErrores.add(errorG7);
	            archivo.close();
	        	//return H3109;
	        } else if (!numeracionNancioceldaG7.equalsIgnoreCase("ACEPTO")) {
	        	ErroresFormato errorG7 = new ErroresFormato();
	            errorG7.setError("Celda sin valor 'ACEPTO'");
	            errorG7.setDescripcion("La celda G7 de la primera hoja debe tener el valor ACEPTO");
	            catalogoErrores.add(errorG7);
	        }
	        }else {
	        	ErroresFormato errorG7 = new ErroresFormato();
	            errorG7.setError("Celda sin valor 'ACEPTO'");
	            errorG7.setDescripcion("La celda G7 de la primera hoja debe tener el valor ACEPTO");
	            catalogoErrores.add(errorG7);
	        }

	
	        //************************************************* SEGUNDA HOJA *************************************************/
	        segundaHoja = archivo.getSheetAt(HOJA_2);
			boolean filaVaciaEncontrada = false;

	        for (int i = 2; i < segundaHoja.getLastRowNum(); i++) {
	
	        	int filaAux = i + 1;
	            Row fila = segundaHoja.getRow(i);
	            
				boolean celdaANotNUll = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_A)));
				boolean celdaBNotNUll = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_B)));
				boolean celdaCNotNUll = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_C)));
				boolean celdaDNotNUll = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_D)));
				boolean celdaENotNUll = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_E)));
				boolean celdaFNotNUll = (!Objects.isNull(fila) && !validaciones.validaSINull(fila.getCell(COLUMNA_F)));

	            Boolean celdaB = false;
	            Boolean celdaC = false;
	            Boolean celdaD = false;
	            Boolean celdaE = false;
	            Boolean celdaF = false;
	            
	            Long inicalCeldaC = (Long) null;
	            Long finalCeldaD = (Long) null;
	
				if (!celdaBNotNUll && !celdaCNotNUll && !celdaDNotNUll && !celdaENotNUll && !celdaFNotNUll) {
					filaVaciaEncontrada = true;
				}

				if (!celdaANotNUll && !filaVaciaEncontrada) {
					ErroresFormato errorA = new ErroresFormato();
					errorA.setError("Campo A" + (i + 1) + " sin valor");
					errorA.setDescripcion("El campo A" + (i + 1) + " viene vacío, favor de indicar el valor en el archivo");
					catalogoErrores.add(errorA);
				}
				if (!celdaBNotNUll && !filaVaciaEncontrada) {
					ErroresFormato errorB = new ErroresFormato();
					errorB.setError("Falta ingresar la zona en la solicitud.");
					errorB.setDescripcion("La celda B" + (i + 1) + " no puede venir vacío si los otros campos tienen valor.");
					catalogoErrores.add(errorB);
					celdaB = false;
				}
				if (!celdaCNotNUll && !filaVaciaEncontrada) {
					ErroresFormato errorC = new ErroresFormato();
					errorC.setError("Campo C" + (i + 1) + " sin valor");
					errorC.setDescripcion("El campo C" + (i + 1) + " viene vacío, favor de indicar el valor en el archivo");
					catalogoErrores.add(errorC);
					celdaC = false;
				}
				if (!celdaDNotNUll && !filaVaciaEncontrada) {
					ErroresFormato errorD = new ErroresFormato();
					errorD.setError("Campo D" + (i + 1) + " sin valor");
					errorD.setDescripcion("El campo D" + (i + 1) + " viene vacío, favor de indicar el valor en el archivo");
					catalogoErrores.add(errorD);
					celdaD = false;
				}
				if (!celdaENotNUll && !filaVaciaEncontrada) {
					ErroresFormato errorE = new ErroresFormato();
					errorE.setError("Campo E" + (i + 1) + " sin valor");
					errorE.setDescripcion("El campo E" + (i + 1) + " viene vacío, favor de indicar el valor en el archivo");
					catalogoErrores.add(errorE);
					celdaE = false;
				}
				
				if (!celdaFNotNUll && !filaVaciaEncontrada) {
					ErroresFormato errorF = new ErroresFormato();
					errorF.setError("Campo F" + (i + 1) + " sin valor");
					errorF.setDescripcion("El campo F" + (i + 1) + " viene vacío, favor de indicar el valor en el archivo");
					catalogoErrores.add(errorF);
					celdaF = false;
				}

				// Si ya hubo errores en el formato ya no continuamos con las validaciones
				// porque todas van a salir mal
				
				if (!catalogoErrores.isEmpty()) {
					continue;
				}
				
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
	                LOGGER.debug("Ultima fila con datos (columna B): " + i);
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
	            	LOGGER.debug("Ultima fila con datos (columna C): " + i);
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
	            	LOGGER.debug("Ultima fila con datos (columna D): " + i);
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
	            	LOGGER.debug("Ultima fila con datos (columna E): " + i);
	            }
	
	            try {
	            	int cellType = fila.getCell(COLUMNA_F).getCellType();
	                celdaF = cellType != Cell.CELL_TYPE_BLANK;
	                
	                if (cellType == Cell.CELL_TYPE_STRING) {
	
	                	String valorEnLaCelda = fila.getCell(COLUMNA_F).getStringCellValue();
	                	if(valorEnLaCelda.trim().isEmpty()) {
	                		celdaF = false;
	                	}
	                }
	            } catch (NullPointerException e) {
	            	LOGGER.debug("Ultima fila con datos (columna D): " + i);
	            }
	
	            if (!celdaB || !celdaC || !celdaD || !celdaE || !celdaF) {
	
	                ultimaFilaConDatos = i - 1; // para saber cual fue la ultima fila con datos
	                i = segundaHoja.getLastRowNum();
	
	            } else {
	
	            	//COLUMNA (A) - Validacion de nullo y consecutivo
					if (celdaANotNUll) {
						Cell celdaAx = fila.getCell(COLUMNA_A);
						/** debe ser consecutivo */
						if (celdaAx.getNumericCellValue() != (i - 1)) {
							ErroresFormato errorA = new ErroresFormato();
							errorA.setError(String.format("La celda A%d de la hoja 2 no contiene el consecutivo correspondiente.", (i + 1)));
							errorA.setDescripcion("Ingrese el valor consecutivo que corresponde a la línea.");
							catalogoErrores.add(errorA);
						}
					}
					
					//COLUMNA (B) - Validamos la informacion de la segunda columna (B) donde se encuentra la ZONA
					/** la celda B# debe de tener un valor de tipo NUMERICO **/
					if (celdaBNotNUll) {
						Cell celdaBx = fila.getCell(COLUMNA_B);
						if (validaciones.validarCeldaTipoNumerico(celdaBx)) {
							ErroresFormato errorB = new ErroresFormato();
							errorB.setError("Zona sin valor numérico");
							errorB.setDescripcion("La celda B" + (i + 1) + " de la segunda hoja debe de ser numérico");
							catalogoErrores.add(errorB);
							celdaB = false;
						}
						/** la celda B# debe de tener un valor de entre el 2 y el 9 */
						if (validaciones.validarValorEntre2y9(celdaBx)) {
							ErroresFormato errorB = new ErroresFormato();
							errorB.setError("Zona sin valor entre 2 y 9");
							errorB.setDescripcion("La celda B" + (i + 1) + " de la segunda hoja debe tener un valor del 2 al 9");
							catalogoErrores.add(errorB);
							celdaB = false;
						}
					}
					else
					{
						ErroresFormato errorB = new ErroresFormato();
						errorB.setError("Zona sin valor numérico");
						errorB.setDescripcion("La celda B" + (i + 1) + " de la segunda hoja debe de ser numérico");
						catalogoErrores.add(errorB);
						celdaB = false;
					}
					//COLUMNA (C) - Validamos la informacion de la segunda columna (C) donde se encuentra la NUMERACION INICIAL
					if (celdaCNotNUll) {
						Cell celdaCx = fila.getCell(COLUMNA_C);
						if (validaciones.validarCeldaTipoNumerico(celdaCx)) {
							ErroresFormato errorC = new ErroresFormato();
							errorC.setError("Número inicial sin valor numérico");
							errorC.setDescripcion("La celda C" + (i + 1) + " de la segunda hoja debe ser numérico");
							catalogoErrores.add(errorC);
							celdaC = false;
						}
						/** la celda C# debe de tener un valor de 10 dígitos */
						if (validaciones.validarLongitud10Digitos(celdaCx)) {
							ErroresFormato errorC = new ErroresFormato();
							errorC.setError("Número inicial sin longitud de 10 dígitos");
							errorC.setDescripcion("La celda C" + (i + 1) + " de la segunda hoja debe tener una longitud de 10");
							catalogoErrores.add(errorC);
							celdaC = false;
						}
						if (celdaB && celdaC) {
							String numeroStr = Long.toString((long) celdaCx.getNumericCellValue());
							
							inicalCeldaC = (long) celdaCx.getNumericCellValue();
							
							int primerDigito = Character.getNumericValue(numeroStr.charAt(0));

							if (primerDigito != ((int) fila.getCell(COLUMNA_B).getNumericCellValue())) {
								ErroresFormato errorD = new ErroresFormato();
								errorD.setError("El dígito inicial no corresponde a la zona.");
								errorD.setDescripcion("El dígito inicial de la celda C"+(i+1)+" de la segunda hoja debe ser el mismo que el de la zona de la misma línea.");
								catalogoErrores.add(errorD);
							}
						}
					}
					
					//COLUMNA (D) - Validamos la informacion de la segunda columna (D) donde se encuentra la NUMERACION FINAL
					if (celdaDNotNUll) {
						/** la celda D# debe de tener un valor de tipo NUMERICO **/
						Cell celdaDx = fila.getCell(COLUMNA_D);

						if (validaciones.validarCeldaTipoNumerico(celdaDx)) {
							ErroresFormato errorD = new ErroresFormato();
							errorD.setError("Número final sin valor numérico");
							errorD.setDescripcion("La celda D" + (i + 1) + " de la segunda hoja debe ser numérico");
							catalogoErrores.add(errorD);
							celdaD = false;
						}

						if (validaciones.validarLongitud10Digitos(celdaDx)) {
							ErroresFormato errorD = new ErroresFormato();
							errorD.setError("Número final sin longitud de 10 dígitos");
							errorD.setDescripcion("La celda D" + (i + 1) + " de la segunda hoja debe tener una longitud de 10");
							catalogoErrores.add(errorD);
							celdaD = false;
						}
						if (celdaB && celdaD) {
							String numeroStr = Long.toString((long) celdaDx.getNumericCellValue());
							
							
							
							finalCeldaD = (long) celdaDx.getNumericCellValue();
							
							int primerDigito = Character.getNumericValue(numeroStr.charAt(0));

							if (primerDigito != ((int) fila.getCell(COLUMNA_B).getNumericCellValue())) {
								ErroresFormato errorD = new ErroresFormato();
								errorD.setError("El dígito inicial del número final no corresponde a la zona.");
								errorD.setDescripcion("El dígito inicial de la celda D" + (i + 1) + " de la segunda hoja debe ser el mismo que el de la zona de la misma línea.");
								catalogoErrores.add(errorD);
							}
						}
						if (celdaC && celdaD) {
							if (fila.getCell(COLUMNA_C).getNumericCellValue() > celdaDx.getNumericCellValue()) {
								ErroresFormato errorC = new ErroresFormato();
								errorC.setError("El número inicial es mayor que el número final.");
								errorC.setDescripcion("El número inicial de la celda C"+(i+1)+" de la segunda hoja  es mayor que el número final. Verifique el rango.");
								catalogoErrores.add(errorC);
								celdaC = false;
								celdaD = false;
							}
						}
					}	
					
					if(celdaCNotNUll && celdaDNotNUll)
					{
										    
						    Long inicio = inicalCeldaC;
						    Long fin = finalCeldaD;

						    if (inicio != null && fin != null) {

						        boolean inicioValido = inicio % 1000 == 0;
						        boolean finValido = fin % 1000 == 999;

						        if (!inicioValido || !finValido) {
						        	ErroresFormato errorC = new ErroresFormato();
									errorC.setError("Rango no tiene bloques de millar");
									errorC.setDescripcion("La diferencia del rango final contra el rango inicial no es un múltiplo de mil en la fila " + (i+1) + " de la hoja 2" +       ", favor de validar la información");
									catalogoErrores.add(errorC);
						        } else {
						            long diferencia = fin - inicio + 1; // +1 para incluir el número final
						            if (diferencia % 1000 != 0) {
						                ErroresFormato errorC = new ErroresFormato();
						                errorC.setError("Rango no tiene múltiplos de mil");
						                errorC.setDescripcion(
						                    "La diferencia entre el rango final e inicial no es un múltiplo de mil en la fila " +
						                    (i + 1) + " de la hoja 2."
						                );
						                catalogoErrores.add(errorC);
						            }
						        }
						    }
						    
					}
					
					Double valorE=null;
					//COLUMNA (E) - Validamos la informacion de la segunda columna (E) donde se encuentra la MODALIDAD
					if (celdaENotNUll) {
						/** la celda E# debe de tener un valor de MODALIDAD **/
						Cell celdaEx = fila.getCell(COLUMNA_E);
						if (validaciones.validarCeldaTipoNumerico(celdaEx)) {
							ErroresFormato errorE = new ErroresFormato();
							errorE.setError("Modalidad sin valor numérico");
							errorE.setDescripcion("La celda E" + (i + 1) + " de la segunda hoja debe de ser numérico");
							catalogoErrores.add(errorE);
							celdaE = false;
						}
						if (validaciones.validarValorEntre1y3(celdaEx)) {
							ErroresFormato errorE = new ErroresFormato();
							errorE.setError("Modalidad sin valor entre 1 y 3");
							errorE.setDescripcion("El campo E" + (i + 1) + " de la hoja 2 debe tener un valor del 1 al 3");
							catalogoErrores.add(errorE);
							celdaE = false;
						}
						if (!validaciones.validarCeldaTipoNumerico(celdaEx)) {
						valorE = celdaEx.getNumericCellValue();
						}
					}
					else
					{
						ErroresFormato errorE = new ErroresFormato();
						errorE.setError("Modalidad sin valor entre 1 y 3");
						errorE.setDescripcion("El campo E" + (i + 1) + " de la hoja 2 debe tener un valor del 1 al 3");
						catalogoErrores.add(errorE);
					}
					
					//COLUMNA (F) - Validamos la informacion de la segunda columna (F) donde se encuentra la MODALIDAD
					if (celdaFNotNUll) {
						/** la celda E# debe de tener un valor de MODALIDAD **/
						Cell celdaFx = fila.getCell(COLUMNA_F);
						if (validaciones.validarCeldaTipoNumerico(celdaFx)) {
							ErroresFormato errorE = new ErroresFormato();
							errorE.setError("Modalidad sin valor numérico");
							errorE.setDescripcion("La celda F" + (i + 1) + " de la segunda hoja debe de ser numérico");
							catalogoErrores.add(errorE);
							celdaF = false;
						}
						if (validaciones.validarValorEntre1y3(celdaFx)) {
							ErroresFormato errorE = new ErroresFormato();
							errorE.setError("Modalidad sin valor entre 1 y 3");
							errorE.setDescripcion("El campo F" + (i + 1) + " de la hoja 2 debe tener un valor del 1 al 3");
							catalogoErrores.add(errorE);
							celdaF = false;
						}
						Double valorceldaF = null;
						if (!validaciones.validarCeldaTipoNumerico(celdaFx)) {
							 valorceldaF = celdaFx.getNumericCellValue();
						}
						if(valorceldaF!=null && valorE !=null) { 
						if (valorceldaF.equals(valorE)) {
							ErroresFormato errorE = new ErroresFormato();
							errorE.setError("La Modalidad solicitada no debe ser igual a la asignada");
							errorE.setDescripcion("El campo E" + (i + 1) + " y F " + (i + 1) + " de la hoja: Tabla_numeración debe ser diferente");
							catalogoErrores.add(errorE);
							celdaF = false;
						}
					}
					//}

	
	                //Si ya hubo errores en el formato ya no continuamos con las validaciones de la BD porque todas van a salir mal
	            	if (!catalogoErrores.isEmpty()) {
	            		continue;
	            	}
	            	
					//VALIDACIONES SOBRE LA NUMERACION COMPLETA DE LA FILA
					fila.getCell(COLUMNA_C).setCellType(Cell.CELL_TYPE_STRING);
					fila.getCell(COLUMNA_D).setCellType(Cell.CELL_TYPE_STRING);
					fila.getCell(COLUMNA_E).setCellType(Cell.CELL_TYPE_STRING);
					fila.getCell(COLUMNA_F).setCellType(Cell.CELL_TYPE_STRING);

					this.validarNumeracionesSolicitadasParaRedistribuir(
							fila.getCell(COLUMNA_C).getStringCellValue(), fila.getCell(COLUMNA_D).getStringCellValue(),
							fila.getCell(COLUMNA_E).getStringCellValue(), proveedor, catalogoErrores, filaAux);
	
	                // VALIDACIONES SOBRE LA NUMERACION COMPLETA DE LA FILA
	               /* celdaCx.setCellType(Cell.CELL_TYPE_STRING); // num inicio
	                celdaDx.setCellType(Cell.CELL_TYPE_STRING); // num final
	                celdaEx.setCellType(Cell.CELL_TYPE_STRING); // modalidad asignada
	                celdaFx.setCellType(Cell.CELL_TYPE_STRING); // modalidad nueva
	                this.validarNumeracionesSolicitadasParaRedistribuir(
	                        celdaCx.getStringCellValue(), celdaDx.getStringCellValue(),
	                        celdaEx.getStringCellValue(),  proveedor, catalogoErrores, filaAux);*/
	
	            }else
	            {
	            	ErroresFormato errorE = new ErroresFormato();
					errorE.setError("Modalidad sin valor entre 1 y 3");
					errorE.setDescripcion("El campo F" + (i + 1) + " de la hoja 2 debe tener un valor del 1 al 3");
					catalogoErrores.add(errorE);
	            }
	        }
	        } // aqui termina el for de la hoja 2
	        
	        
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (REDISTRIBUCIÓN CAMBIO DE TIPO DE MODALIDAD) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3109.setErrores(catalogoErrores);
            archivo.close();

        	return H3109;
        }
        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());

        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty() && catalogoErrores.size() > 0) {
            H3109.setErrores(catalogoErrores);

            archivo.close();
            return H3109;
        }

        SolicitudRedistribucionNg solicitud = (SolicitudRedistribucionNg) pSolicitud;
        try {
            // ID_TRAMITE CONTROL - la celda A7 se almacena en tabla sol_solcitud campo ID_TRAMITE_CONTROL
            solicitud.setIdTramiteControl(
                    new BigDecimal((int) primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_A).getNumericCellValue()));

            // ID_PST_SOLICITANTE la celda D7 se busca el ID y se almacena en tabla sol_solcitud campo
            solicitud.setProveedorSolicitante(proveedor);

            // REPRESENTANTE LEGAL
            List<Contacto> representanteLegal = proveedoresService.getRepresentantesLegales("RL", proveedor.getId());
            Contacto representante = representanteLegal.get(0);
            solicitud.setRepresentanteLegal(representante);

            // FET la celda C7 se almacena en tabla sol_solcitud campo FET
            solicitud.setFET(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_C).toString());
            
            //Clasificacion Archivistica
            ClasificacionArchivistica clasArch = numeracionNacionalService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitud.setClasificacionArchivistica(clasArch);

            //NUMERACIONES
            this.procesarRegistroNumeracionesRedistribucion(solicitud, segundaHoja, proveedor, ultimaFilaConDatos);
            
// TODO validar lo que hizo Jesús aqui
// 			  ANALISIS PARA MAQUINA DE ESTADOS
//            Date fechaFormato = primerHoja.getRow(FILA_DATOS).getCell(1).getDateCellValue();
//            boolean conErrores = (pStatusCauto.equals(EstadoCargaArchivo.SOLICITUD_CON_ERRORES_STR));
//            MaquinaDeEstados maquinaEdos = new MaquinaDeEstados(solicitud, fechaFormato, conErrores);
//            solicitud = (SolicitudRedistribucionNg) maquinaEdos.procesarMaquinaDeEstados();

            // SALVAMOS LA INFORMACION
            //numeracionNacionalService.saveSolicitudRedistribucion(solicitud);

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (LIBERACION DE NUMERACIONES) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);
        	
        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3109.setErrores(catalogoErrores);
            archivo.close();

        	return H3109;
        }

        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato " + CODIGO_FORMATO);

        return H3109;
    }

    /**
     * Método para procesar el registro de solicitudes para numeraciones de Redistribucion
     * @param solicitud
     * @param redistribucionesSolicitadas
     * @param numeracionesRedistribuidas
     * @param segundaHoja
     * @param proveedor
     * @param ultimaFilaConDatos
     * @throws Exception
     */
    private void procesarRegistroNumeracionesRedistribucion(SolicitudRedistribucionNg solicitud,
            Sheet segundaHoja, Proveedor proveedor, int ultimaFilaConDatos) throws Exception {

    	List<RedistribucionSolicitadaNg> redistribucionesSolicitadas = new ArrayList<RedistribucionSolicitadaNg>();
    	
        for (int i = 2; i <= ultimaFilaConDatos; i++) {

            Row fila = segundaHoja.getRow(i);
            RedistribucionSolicitadaNg redSol = new RedistribucionSolicitadaNg(); // cambiada

            // pst redistribucion
            redSol.setProveedorSolicitante(proveedor);

            // estado redistribucion
            EstadoRedistribucionSolicitada edoRed = new EstadoRedistribucionSolicitada();
            edoRed.setCodigo(EstadoRedistribucionSolicitada.PENDIENTE);
            redSol.setEstado(edoRed);

            // ZONA - columna (B)
            Cell celdaBx = fila.getCell(COLUMNA_B);
            Region regionNum = new Region();
            regionNum = otService.getRegionById(new BigDecimal((int) celdaBx.getNumericCellValue()));
            redSol.setIdRegion(regionNum);

            //COLUMNA (C)
            Cell celdaCx = fila.getCell(COLUMNA_C);
            String valorNumeracion = celdaCx.getStringCellValue();
            Map<String, String> numeracionDescompuestaInicio = this.descomponerNumeracion(valorNumeracion);
            int codigoNir = Integer.valueOf(numeracionDescompuestaInicio.get("NIR"));
            int idSerie = Integer.valueOf(numeracionDescompuestaInicio.get("SNA"));
            String numeracionInicio = numeracionDescompuestaInicio.get("NUMERACION");

            // NUMERACION INICIAL - columna (C)
            redSol.setNumInicio(numeracionInicio);

            // NIR - columna (C)
            Nir nir = seriesService.getNirByCodigo(codigoNir);
            redSol.setCdgNir(codigoNir);
            redSol.setIdNir(nir.getId());

            // SERIE - columna (C)
            redSol.setSna(new BigDecimal(idSerie));
            redSol.setIdSerieInicial(new BigDecimal(idSerie));

            // ABN - columna (C)
            redSol.setIdAbn(nir.getAbn().getCodigoAbn());

            // COLUMNA (D)
            Cell celdaDx = fila.getCell(COLUMNA_D);
            valorNumeracion = celdaDx.getStringCellValue();
            Map<String, String> numeracionDescompuestaFinal = this.descomponerNumeracion(valorNumeracion);
            String numeracionFin = numeracionDescompuestaFinal.get("NUMERACION");

            // NUMERACION FINAL - columna (D)
            redSol.setNumFinal(numeracionFin);

            // TIPO MODALIDAD ASIGNADA- columna (E)
            TipoRed tipoRedActual = null;
            TipoModalidad tipoModalidadActual = null;
            Cell celdaEx = fila.getCell(COLUMNA_E);
            if (celdaEx.getStringCellValue().equals("1")) {
            	redSol.setTipoModalidadAsignada(null);

            	tipoRedActual = new TipoRed();
            	tipoRedActual.setCdg(TipoRed.FIJA);
            	tipoRedActual.setDescripcion(TipoRed.FIJA_DESC);
            	redSol.setTipoRedAsignada(tipoRedActual);
            } else if (celdaEx.getStringCellValue().equals("2")) {
            	tipoModalidadActual = proveedoresService.getTipoModalidadById("CPP");
            	redSol.setTipoModalidadAsignada(tipoModalidadActual);

                tipoRedActual = new TipoRed();
                tipoRedActual.setCdg(TipoRed.MOVIL);
                tipoRedActual.setDescripcion(TipoRed.MOVIL_DESC);
                redSol.setTipoRedAsignada(tipoRedActual);
            } else if (celdaEx.getStringCellValue().equals("3")) {
            	tipoModalidadActual = proveedoresService.getTipoModalidadById("MPP");
            	redSol.setTipoModalidadAsignada(tipoModalidadActual);

                tipoRedActual = new TipoRed();
                tipoRedActual.setCdg(TipoRed.MOVIL);
                tipoRedActual.setDescripcion(TipoRed.MOVIL_DESC);
                redSol.setTipoRedAsignada(tipoRedActual);
            }

            // TIPO MODALIDAD SOLICITADA- columna (F)
            Cell celdaFx = fila.getCell(COLUMNA_F);
            if (celdaFx.getStringCellValue().equals("1")) {
                redSol.setTipoModalidad(null);

                TipoRed tipoRed = new TipoRed();
                tipoRed.setCdg(TipoRed.FIJA);
                tipoRed.setDescripcion(TipoRed.FIJA_DESC);
                redSol.setTipoRed(tipoRed);
            } else if (celdaFx.getStringCellValue().equals("2")) {
                TipoModalidad tipoModalidad = proveedoresService.getTipoModalidadById("CPP");
                redSol.setTipoModalidad(tipoModalidad);

                TipoRed tipoRed = new TipoRed();
                tipoRed.setCdg(TipoRed.MOVIL);
                tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
                redSol.setTipoRed(tipoRed);
            } else if (celdaFx.getStringCellValue().equals("3")) {
                TipoModalidad tipoModalidad = proveedoresService.getTipoModalidadById("MPP");
                redSol.setTipoModalidad(tipoModalidad);

                TipoRed tipoRed = new TipoRed();
                tipoRed.setCdg(TipoRed.MOVIL);
                tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
                redSol.setTipoRed(tipoRed);
            }

            // INFORMACION DEL RANGO SERIE
            this.obtenerInformacionRangoSerieParaLaNumeracion(redSol, tipoRedActual, tipoModalidadActual);

            // SOLICITUD
            redSol.setSolicitudRedistribucion(solicitud);

            /* AÑADIR NUMERACIONES DEL EFORMATO */
            redistribucionesSolicitadas.add(redSol);
        }
        try {
            for(RedistribucionSolicitadaNg redistribucionSolicitada : redistribucionesSolicitadas) {
            	LOGGER.info("entro al for "  + redistribucionSolicitada );
            numeracionNacionalService.saveOrUpdateRedistribucionesSolicitada(redistribucionSolicitada);
            }
		} catch (Exception e) {
        	LOGGER.info("Ocurrio un error al insertar la redistribucion Solicitada" + e );
		}

        //solicitud.setRedistribucionesSolicitadas(redistribucionesSolicitadas);
    }


    /**
     * Método para validar la información del formato en cuanto a las series que se piden reditribuir
     */
    private void validarNumeracionesSolicitadasParaRedistribuir(
            String numeracionCompletaInicial, String numeracionCompletaFinal, String modalidadAsignada,
            Proveedor proveedor, List<ErroresFormato> listErrores, int fila) throws Exception {

        // Sirve para saber si las validaciones mas sencillas no se completan y no tener que hacer la búsqueda en la
        // base de datos
        boolean erroresAlInicio = false;

        // 1.- Descomponemos la numeracion inicial
        Map<String, String> numeracionDescompuestaInicio = this.descomponerNumeracion(numeracionCompletaInicial);
        int codigoNirI = Integer.valueOf(numeracionDescompuestaInicio.get("NIR"));
        int idSerieI = Integer.valueOf(numeracionDescompuestaInicio.get("SNA"));
        int numeracionInicioI = Integer.valueOf(numeracionDescompuestaInicio.get("NUMERACION"));

        // 2.- Descomponemos la numeracion final
        Map<String, String> numeracionDescompuestaFinal = this.descomponerNumeracion(numeracionCompletaFinal);
        int codigoNirF = Integer.valueOf(numeracionDescompuestaFinal.get("NIR"));
        int idSerieF = Integer.valueOf(numeracionDescompuestaFinal.get("SNA"));
        int numeracionInicioF = Integer.valueOf(numeracionDescompuestaFinal.get("NUMERACION"));

        // 3.- Validamos que los NIR sean iguales para ambas numeraciones
        if (codigoNirI != codigoNirF) {
            ErroresFormato error = new ErroresFormato();
            error.setError("NIR numeración inicio y fin diferentes");
            error.setDescripcion(
                    "El código NIR de la numeración inicio y de la numeración final no concuerdan, fila "
                            + (fila) + " de la segunda hoja");
            listErrores.add(error);
            erroresAlInicio = true;
        }

        // 4.- Validamos que las SERIES sean iguales para ambas numeraciones
        if (idSerieI != idSerieF) {
            ErroresFormato error = new ErroresFormato();
            error.setError("SERIE numeración inicio y fin diferentes");
            error.setDescripcion("La serie de la numeración inicio y de la numeración final no concuerdan, fila "
                    + (fila) + " de la segunda hoja");
            listErrores.add(error);
            erroresAlInicio = true;
        }

        // 5.- Si no pasa las primeras 2 validaciones regresamos ya que no tendrían caso las subsecuentes
        if (erroresAlInicio) {
            return;
        }

        // 6.- Generamos la modalidad
        TipoRed tipoRed = null;
        TipoModalidad tipoModalidad = null;
        if (modalidadAsignada.equals("1")) {
            tipoRed = new TipoRed();
            tipoRed.setCdg(TipoRed.FIJA);
            tipoRed.setDescripcion(TipoRed.FIJA_DESC);
        } else if (modalidadAsignada.equals("2")) {
            tipoModalidad = proveedoresService.getTipoModalidadById("CPP");
            tipoRed = new TipoRed();
            tipoRed.setCdg(TipoRed.MOVIL);
            tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
        } else if (modalidadAsignada.equals("3")) {
            tipoModalidad = proveedoresService.getTipoModalidadById("MPP");
            tipoRed = new TipoRed();
            tipoRed.setCdg(TipoRed.MOVIL);
            tipoRed.setDescripcion(TipoRed.MOVIL_DESC);
        }

        // 7.- Buscamos el NIR
        Nir nir = seriesService.getNirByCodigo(codigoNirI);

        // 8.- Realizamos la busqueda para encontrar la serie en base a las series encontradas
        List<RangoSerie> series = seriesService.findNumeracionesAsignadasSerieByNirSnaProveedorTipoRedTipoModalidad(
                nir.getId(), new BigDecimal(idSerieI), proveedor, tipoRed, tipoModalidad);

        // 9.- Validamos que al menos encuentre un registro si no terminamos el proceso
        if (series == null || series.isEmpty()) {
            ErroresFormato error = new ErroresFormato();
            error.setError("Numeración no encontrada");
            error.setDescripcion("La numeración " + numeracionCompletaInicial + " de la segunda hoja " +
                    " no se encuentra asignada al proveedor");
            listErrores.add(error);
            return;
        }

        // 10.- Buscamos que entre las series registradas se encuentre la que esta en el formato para liberar
        boolean existe = false;
        for (RangoSerie rangoSerie : series) {

            // 10.1.- Validamos si es una numeracion COMPLETA
            if (numeracionInicioI == rangoSerie.getNumInicioAsInt()
            && numeracionInicioF == rangoSerie.getNumFinalAsInt()) {
                existe = true;
                
                // Validamos que el rango no este en un estatus diferente de ASIGNADO
				if (!rangoSerie.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
					ErroresFormato error = new ErroresFormato();
					error.setError("Estatus númeración diferente de asignada");
					error.setDescripcion("La numeración de la fila " + (fila + 1) + " de la hoja 2 "
							+ "se encuentra en un estatus "+rangoSerie.getEstadoRango().getDescripcion()+", favor de validar la información");
					listErrores.add(error);
					break;
				}
                
            // 10.2.- Validamos si es una numeracion FRACCIONADA
            } else if (numeracionInicioI >= rangoSerie.getNumInicioAsInt()
                    && numeracionInicioI < rangoSerie.getNumFinalAsInt()
                    && numeracionInicioF <= rangoSerie.getNumFinalAsInt()
                    && numeracionInicioF > rangoSerie.getNumInicioAsInt()) {
                existe = true;
                
                // Validamos que el rango no este en un estatus diferente de ASIGNADO
				if (!rangoSerie.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
					ErroresFormato error = new ErroresFormato();
					error.setError("Estatus númeración diferente de asignada");
					error.setDescripcion("La numeración de la fila " + (fila + 1) + " de la hoja 2 "
							+ "se encuentra en un estatus "+rangoSerie.getEstadoRango().getDescripcion()+", favor de validar la información");
					listErrores.add(error);
					break;
				}
            }
        }

        // 11.- Validamos que si no existe regrese error
		if (!existe) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Numeración no encontrada");
			error.setDescripcion("La numeración de la fila " + (fila + 1)
					+ " de la hoja 2 solicitada para liberar no se encuentra registrada en el sistema o no está asignada para el proveedor, favor de validar la información ");
			listErrores.add(error);
			return;
		}
    }

    /**
     * Método que permite validar el rango serie para corroborar que este esten registrados en BD y de la misma manera
     * saber si son N y/o S
     * @param redisSolicitada
     * @param nir
     * @param idSerie
     * @throws Exception
     */
    private void obtenerInformacionRangoSerieParaLaNumeracion(
            RedistribucionSolicitadaNg redisSolicitada, TipoRed tipoRedActual, TipoModalidad tipoModalidadActual) throws Exception {

    	//1.- Buscamos las series registradas para ese nir y sna
		List<RangoSerie> series = seriesService.findNumeracionesAsignadasSerieByNirSnaProveedorTipoRedTipoModalidad(
						redisSolicitada.getIdNir(), redisSolicitada.getSna(), 
						redisSolicitada.getProveedorSolicitante(), 
						tipoRedActual, tipoModalidadActual);

        for (RangoSerie rangoSerie : series) {

            // 2.1.1.- Validamos si es una numeracion COMPLETA
            if (redisSolicitada.getNumInicioAsInt() == rangoSerie.getNumInicioAsInt()
                    && redisSolicitada.getNumFinalAsInt() == rangoSerie.getNumFinalAsInt()) {

                redisSolicitada.setFraccionamientoRango(NO_HAY_FRACCIONAMIENTO);
                redisSolicitada.setFechaAsignacion(rangoSerie.getFechaAsignacion());
                redisSolicitada.setProveedorConcesionario(rangoSerie.getConcesionario());
                redisSolicitada.setOficioAsignacion(rangoSerie.getOficioAsignacion());
                redisSolicitada.setIdaPnn(rangoSerie.getIdaPnn());
                redisSolicitada.setIdoPnn(rangoSerie.getIdoPnn());
                redisSolicitada.setConsecutivoAsignacion(rangoSerie.getConsecutivoAsignacion());
                redisSolicitada.setProveedorConcesionario(rangoSerie.getConcesionario());
      
                // 2.1.2.- Validamos si es una numeracion FRACCIONADA
            } else if (redisSolicitada.getNumInicioAsInt() >= rangoSerie.getNumInicioAsInt()
                    && redisSolicitada.getNumInicioAsInt() < rangoSerie.getNumFinalAsInt()
                    && redisSolicitada.getNumFinalAsInt() <= rangoSerie.getNumFinalAsInt()
                    && redisSolicitada.getNumFinalAsInt() > rangoSerie.getNumInicioAsInt()) {
    
                redisSolicitada.setFraccionamientoRango(SI_HAY_FRACCIONAMIENTO);
                redisSolicitada.setFechaAsignacion(rangoSerie.getFechaAsignacion());
                redisSolicitada.setProveedorConcesionario(rangoSerie.getConcesionario());
                redisSolicitada.setOficioAsignacion(rangoSerie.getOficioAsignacion());
                redisSolicitada.setIdaPnn(rangoSerie.getIdaPnn());
                redisSolicitada.setIdoPnn(rangoSerie.getIdoPnn());
                redisSolicitada.setConsecutivoAsignacion(rangoSerie.getConsecutivoAsignacion());
                redisSolicitada.setProveedorConcesionario(rangoSerie.getConcesionario());
            }

        }

        // Validamos que se haya encontrado la información (en base al valor de fraccionamiento_rango)
        if (redisSolicitada.getFraccionamientoRango() == null || redisSolicitada.getFraccionamientoRango().isEmpty()) {
            throw new Exception(
                    "NO SE ENCONTRO LA INFORMACIÓN de la numeración con datos: CODIGO NIR " + redisSolicitada.getCdgNir()
                            + " SERIE " + redisSolicitada.getSna());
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
	 /**
     * Valida si un IDO, IDA o IDD, tiene formato de 3 digitros con ceros a la izquierda
     * @param celda
     * @param numeroCeros
     * @return
     */
    public boolean validaFormatoNumericoConCeros(Cell celda, int numeroCeros) {
        boolean valorValido = true;
        try {
            Pattern pattern = Pattern.compile(String.format("^\\d{%d}$", numeroCeros));
            String idoIdaIdd = celda.getStringCellValue();
            if (idoIdaIdd != null && !idoIdaIdd.trim().isEmpty() && !pattern.matcher(celda.getStringCellValue()).matches()) {
                valorValido = false;
            }
        } catch (IllegalStateException e) {
            valorValido = false;
        }

        return valorValido;
    }
}
