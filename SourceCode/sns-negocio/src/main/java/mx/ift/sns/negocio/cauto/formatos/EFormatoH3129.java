package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import javax.ejb.EJB;
import javax.inject.Named;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.utils.ValidaGeneralHelper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cpsi.EquipoSenalCPSIVETmp;
import mx.ift.sns.modelo.cpsi.SolicitudAsignacionCpsi;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cpsi.ICodigoCPSIFacade;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3129 que pertenece a la asignación de codigos de puntos de señalización INTERNACIONALES (CPSI)
 * 
 * @author Roberto Shirásago Domínguez
 *
 */
@Named
public class EFormatoH3129 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 5517854183673298949L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3129.class);

	/** Código del formato de asignación de CPSI */
	private static final String CODIGO_FORMATO = "H3129";
	
	/** Posiciones de las columnas*/
	private static final int COLUMNA_A = 0;
	private static final int COLUMNA_B = 1;
	private static final int COLUMNA_C = 2;
	private static final int COLUMNA_D = 3;
	private static final int COLUMNA_E = 4;
	private static final int COLUMNA_F = 5;
	private static final int COLUMNA_G = 6;
	private static final int COLUMNA_H = 7;

	private final int FILA_DATOS = 6;

	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;

	/** Servicio de CPSN. */
    @EJB(mappedName = "CodigoCPSIFacade")
    private ICodigoCPSIFacade cpsiFacade;

	@EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solicitudesService;

	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;


	private ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
	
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
        Workbook archivo = new XSSFWorkbook(file);
        Proveedor proveedor = null;
        Sheet primerHoja = null;
        Sheet segundaHoja = null;
        FormatoDTO H3129 = new FormatoDTO();
        H3129.setFormato(CODIGO_FORMATO);
        int ultimaFilaConDatos = 0;
		Solicitud solicitud = null;
		String fet = null;
		int totalCPSNSolicitados = 0;

        try {

	        //1.- Se valida la infomación que se encuentra en el archivo
	        
	        //************************************************* PRIMERA HOJA *************************************************/
	        /** El nombre de la primera hoja debe de ser eFormato */
	        primerHoja = archivo.getSheetAt(0);
			solicitud = cargaAutoEntity.getSolicitud();

			// Se valida el nombre de la pestaña de la hoja 1
			ValidaGeneralHelper.validaNombreHojaUno(primerHoja, catalogoErrores);

			//Celda A
			ValidaGeneralHelper.validaCeldaFolioVE(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_A), catalogoErrores, solicitud.getId(), solicitudesService);

			//Celda B
			ValidaGeneralHelper.validaCeldaFecha(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_B), catalogoErrores);

			//Celda C
			proveedor = ValidaGeneralHelper.validaCeldaFET(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_C), catalogoErrores, proveedoresService);
			if (Objects.nonNull(proveedor)){
				fet = proveedor.getFet();
			}

			//celda D
			ValidaGeneralHelper.validaCeldaNombreProveedor(primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_D), proveedor, catalogoErrores, proveedoresService);


			/** la celda E7 debe de tener un valor numerico **/
	        Cell celdaE7 = primerHoja.getRow(6).getCell(COLUMNA_E);
	        if (validaciones.validaSINull(celdaE7)) {
				agregarError("Campo E7 sin valor",
						"El campo E7 viene vacío, favor de indicar el valor en el archivo", catalogoErrores);
	        } else if (!validaciones.validaCelNumOTextConNumero(celdaE7)){
				agregarError("Código IDO o IDA del proveedor solicitante sin valor numérico",
						"La celda E7 de la primera hoja debe tener un valor numérico", catalogoErrores);
	        }else{
				BigDecimal codigo= ValidaGeneralHelper.converTextNumericToBigdecimal(celdaE7);
				CatalogoCodigosPst codigoBuscado = asigacionesService.getCodigoByFETAndCodigo(fet ,codigo);
				if (Objects.isNull(codigoBuscado)) {
					agregarError("IDO/IDD diferente al del proveedor registrado en el sistema",
							"El campo IDO de la celda E7 no corresponde al FET solicitante", catalogoErrores);
				} else {
					proveedor = codigoBuscado.getPst();
				}
			}

	        /** la celda F7 debe de tener un valor numerico **/
	        Cell celdaF7 = primerHoja.getRow(6).getCell(COLUMNA_F);
			if(validaciones.validaSINull(celdaF7)){
				agregarError("Campo F7 sin valor",
						"El campo F7 viene vacío, favor de indicar el valor en el archivo", catalogoErrores);
			}else  if (validaciones.validarCeldaTipoNumerico(celdaF7)) {
	        	ErroresFormato errorF7 = new ErroresFormato();
	        	errorF7.setError("TOTAL DE CPSI SOLICITADOS sin valor numérico");
	        	errorF7.setDescripcion("La celda F7 de la primera hoja debe tener un valor numérico");
	            catalogoErrores.add(errorF7);
	        }else{
				totalCPSNSolicitados = (int) celdaF7.getNumericCellValue();
			}

			/** la celda G7 debe de tener un valor numerico **/
			Cell celdaG7 = primerHoja.getRow(6).getCell(COLUMNA_G);
			if (!validaciones.validaCeldaNumeroOficio(celdaG7)) {
				ErroresFormato errorG7 = new ErroresFormato();
				errorG7.setError("G7 sin valor alfanumérico");
				errorG7.setDescripcion("La celda G7 de la primera hoja debe tener un valor alfanumérico");
				catalogoErrores.add(errorG7);
			}
	        
	        /** la celda H7 debe de tener un valor de tipo fecha **/
	        Cell celdaH7 = primerHoja.getRow(6).getCell(COLUMNA_H);
	        //if (validaciones.validarCeldaTipoFecha(celdaH7)) {
	        if(validarCeldaFechaMDY(celdaH7)) {
	        	ErroresFormato errorH7 = new ErroresFormato();
	        	errorH7.setError("Fecha solicitud sin valor tipo fecha");
	        	errorH7.setDescripcion("La celda H7 de la primera hoja debe tener un valor tipo fecha mm/dd/yyyy");
	            catalogoErrores.add(errorH7);
	        }

			// Se valida el nombre de la pestaña de la hoja 1
			if (!validaciones.validarNombreHoja1(primerHoja)) {
				ErroresFormato error = new ErroresFormato();
				error.setError("El nombre de la segunda hoja debe de ser CPSI_Solicitados");
				error.setDescripcion("Nombre del formato erróneo, la segunda hoja del archivo tiene un nombre diferente a \"CPSI_Solicitados\"");
				catalogoErrores.add(error);
			}
	        //************************************************* SEGUNDA HOJA *************************************************/
	        segundaHoja = archivo.getSheetAt(1);
			int totalRegistros = 0;
			for (int indiceFila = 3; indiceFila < segundaHoja.getLastRowNum(); indiceFila++) {
				Row fila = segundaHoja.getRow(indiceFila);
				boolean celdaAIsEmpty = validaciones.validaSINull(fila.getCell(COLUMNA_A));
				boolean celdaBIsEmpty = validaciones.validaSINull(fila.getCell(COLUMNA_B));
				boolean celdaCIsEmpty = validaciones.validaSINull(fila.getCell(COLUMNA_C));

				if (celdaBIsEmpty && celdaCIsEmpty) {
					if (indiceFila == 3)
						agregarMensagesFilaCero(catalogoErrores);
					ultimaFilaConDatos = indiceFila - 1; //para saber cual fue la ultima fila con datos
					indiceFila = segundaHoja.getLastRowNum();
					break;
				}

				/** la celda B# debe de tener un valor de tipo CADENA no mayor a 100**/
				celdaAIsEmpty = validaCeldaASegundaHoja(fila.getCell(COLUMNA_A), indiceFila, catalogoErrores);

				//COLUMNA (B) - Validamos la informacion de la segunda columna (B) donde se encuentra el NOMBRE DEL EQUIPO
				/** la celda B# debe de tener un valor de tipo CADENA no mayor a 100**/
				celdaBIsEmpty = validaCeldaBSegundaHoja(fila.getCell(COLUMNA_B), indiceFila, catalogoErrores);

				//COLUMNA (C) - Validamos la informacion de la segunda columna (C) donde se encuentra el TIPO DEL EQUIPO
				/** la celda C# debe de tener un valor de tipo NUMERICO **/
				celdaCIsEmpty = validaCeldaCSegundaHoja(fila.getCell(COLUMNA_C), indiceFila, catalogoErrores);

				if (!celdaAIsEmpty || !celdaBIsEmpty || !celdaCIsEmpty) {
					totalRegistros++;
				}
			}

			if (!Objects.equals(totalRegistros, totalCPSNSolicitados)){
				agregarError("Total de CPSI solicitados invalido.",
						"El Total de CPSI solicitados no coincide con los informados.", catalogoErrores);
			}

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CPSI) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3129.setErrores(catalogoErrores);
            archivo.close();

        	return H3129;
        }
        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());


        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {
        	
        	archivo.close();
        	H3129.setErrores(catalogoErrores);
        	
        	return H3129;
        }

        try {
        	
        	SolicitudAsignacionCpsi solicitudAsignacionCpsi = (SolicitudAsignacionCpsi) cargaAutoEntity.getSolicitud();

			//setear proveedor
			solicitudAsignacionCpsi.setProveedorSolicitante(proveedor);

        	//ID_TRAMITE CONTROL - la celda A7 se almacena en tabla sol_solcitud campo ID_TRAMITE_CONTROL
        	solicitudAsignacionCpsi.setIdTramiteControl(new BigDecimal((int) primerHoja.getRow(6).getCell(COLUMNA_A).getNumericCellValue()));
        	
        	//FET
        	solicitudAsignacionCpsi.setFET(primerHoja.getRow(6).getCell(COLUMNA_C).getStringCellValue());

        	//NUMERO DE CPSI SOLICITADOS
        	solicitudAsignacionCpsi.setNumCpsiSolicitados(Double.valueOf(primerHoja.getRow(6).getCell(COLUMNA_F).getNumericCellValue()).intValue());
        	
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = cpsiFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitudAsignacionCpsi.setClasificacionArchivistica(clasArch);

			cargaAutoEntity.setSolicitud(solicitudAsignacionCpsi);

        	for (int i = 3; i <= ultimaFilaConDatos; i++) {

            	Row fila = segundaHoja.getRow(i);

	        	 //INFORMACION DEL EQUIPO
	            EquipoSenalCPSIVETmp equipo = new EquipoSenalCPSIVETmp();
	            Cell celdaBx = fila.getCell(COLUMNA_B);
	            equipo.setNombre(celdaBx.getStringCellValue());
	            Cell celdaCx = fila.getCell(COLUMNA_C);
	            equipo.setTipo(String.valueOf((Double.valueOf(celdaCx.getNumericCellValue()).intValue())));
	            equipo.setIdSolicitud(solicitudAsignacionCpsi.getId());
	            
	            cpsiFacade.saveEquipoSenalCPSIVETmp(equipo);
            }
        	
        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CPSI) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);
        	
        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3129.setErrores(catalogoErrores);
            archivo.close();

        	return H3129;
        }
        
        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);
        
        return H3129;
	}

	 public boolean validarCeldaFechaMDY(Cell celdaB7) {

	    	SimpleDateFormat dateFormat = new SimpleDateFormat("M/d/yy");
	    	dateFormat.setLenient(false); // Esto hace que el formato sea estricto
	    	
	        try {


	        	if (celdaB7.getCellType() == Cell.CELL_TYPE_STRING || celdaB7.getCellType() == Cell.CELL_TYPE_NUMERIC) {
	        		
	        		LOGGER.info("Ingresamos a la seccion de tipo celda DATE");
	        		
	                DataFormatter formatter = new DataFormatter();
	                String dateString = null;
	                if (celdaB7.getCellType() == Cell.CELL_TYPE_NUMERIC){
	                    dateString = formatter.formatCellValue(celdaB7);
	                }else{
	                    dateString = celdaB7.getStringCellValue();
	                }
	                Pattern pattern1 = Pattern.compile("^(0?[1-9]|1[0-2])/(0?[1-9]|[12]\\d|3[01])/(19|20)\\d{2}$");
	                Pattern pattern2 = Pattern.compile("^(0?[1-9]|1[0-2])/(0?[1-9]|[12]\\d|3[01])/\\d{2}$");
	                Pattern pattern3 = Pattern.compile("^(0?[1-9]|[12]\\d|3[01])/(0?[1-9]|1[0-2])/(19|20)\\d{2}$");

	                if (!pattern1.matcher(dateString).matches() &&  !pattern2.matcher(dateString).matches() && !pattern3.matcher(dateString).matches())
	                	return true;

	                
	                Date fecha = parseDateMultipleFormats(dateString);
	                double valorNumerico = DateUtil.getExcelDate(fecha);
	                celdaB7.setCellValue(valorNumerico);
	        		celdaB7.setCellType(Cell.CELL_TYPE_NUMERIC);
	        		return false;
	        	}

	            if (celdaB7.getCellType() == Cell.CELL_TYPE_FORMULA
	            || celdaB7.getCellType() == Cell.CELL_TYPE_BLANK
	            || celdaB7.getCellType() == Cell.CELL_TYPE_BOOLEAN) {
	                return true;
	            }
	            
	            celdaB7.getDateCellValue();

	        } catch (IllegalStateException | NullPointerException | ParseException e) {
	            LOGGER.error(e.getMessage());
	            return true;
	        }

	        return false;
	    }

	 private Date parseDateMultipleFormats(String dateString) throws ParseException {
		    String[] formats = {"dd/MM/yyyy", "MM/dd/yyyy", "M/d/yy"};
		    for (String format : formats) {
		        try {
		            SimpleDateFormat sdf = new SimpleDateFormat(format);
		            sdf.setLenient(false);
		            return sdf.parse(dateString);
		        } catch (ParseException ignored) {
		            // probar siguiente
		        }
		    }
		    throw new ParseException("No se pudo parsear: " + dateString, 0);
		}

	public void agregarError(String error, String descripcion, List<ErroresFormato> catalogoErrores){
		ErroresFormato errorE = new ErroresFormato();
		errorE.setError(error);
		errorE.setDescripcion(descripcion);
		catalogoErrores.add(errorE);
	}


	private boolean validaCeldaCSegundaHoja(Cell cell, int indiceFila, List<ErroresFormato> catalogoErrores){
		boolean celdaBIsEmpty = validaciones.validaSINull(cell);
		if (celdaBIsEmpty){
			agregarError("Nombre del equipo sin valor", "El campo viene vacío, favor de indicar el valor en el archivo", catalogoErrores);
		}else {
			if (validaciones.validarCeldaTipoNumerico(cell)) {
				agregarError("Tipo de equipo sin valor numérico",
						"La celda C" + (indiceFila + 1) + " de la hoja 2 debe ser numérico", catalogoErrores);
			} else if (validaciones.validarValorEntre1y3(cell)) {
				/** la celda D# debe de tener un valor de 1,2 o 3*/
				agregarError("Tipo de equipo con valor diferente a 1,2 o 3",
						"La celda C" + (indiceFila + 1) + " de la hoja 2 debe tener un valor de 1,2 o 3", catalogoErrores);
			}
		}
		return celdaBIsEmpty;
	}

	private boolean validaCeldaASegundaHoja(Cell cell, int indiceFila, List<ErroresFormato> catalogoErrores) {
		boolean celdaAIsEmpty = validaciones.validaSINull(cell);
		if (celdaAIsEmpty){
			agregarError("Identificador sin valor", "El campo viene vacío, favor de indicar el valor en el archivo", catalogoErrores);
		}else {
			if (!validaciones.validaCelNumOTextConNumero(cell)) {
				agregarError("Identificador sin valor numérico", "La campo debe tener un valor numérico", catalogoErrores);
			}else if (cell.getNumericCellValue() != (indiceFila - 2)) {
				agregarError("Número consecutivo incorrecto","La celda A" + (indiceFila + 1) + " de la hoja 2 no es correcto", catalogoErrores);
			}
		}
		return celdaAIsEmpty;
	}

	private boolean validaCeldaBSegundaHoja(Cell cell, int indiceFila, List<ErroresFormato> catalogoErrores){
		boolean celdaCIsEmpty = validaciones.validaSINull(cell);
		if (celdaCIsEmpty){
			agregarError("Tipo de equipo sin valor", "El campo viene vacío, favor de indicar el valor en el archivo", catalogoErrores);
		}else if (cell.getStringCellValue().length() > 100) {
				agregarError("Nombre del equipo excede el número de caracteres permitido",
						"La celda B" + (indiceFila + 1) + " de la hoja 2 donde se encuentra el nombre del equipo no puede ser mayor a 100 caracteres", catalogoErrores);
		}
		return celdaCIsEmpty;
	}

	private void agregarMensagesFilaCero( List<ErroresFormato> catalogoErrores){
		agregarError("Nombre del equipo sin valor", "El campo viene vacío, favor de indicar el valor en el archivo", catalogoErrores);
		agregarError("Tipo de equipo sin valor", "El campo viene vacío, favor de indicar el valor en el archivo", catalogoErrores);
		agregarError("Identificador sin valor", "El campo viene vacío, favor de indicar el valor en el archivo", catalogoErrores);
	}

}
