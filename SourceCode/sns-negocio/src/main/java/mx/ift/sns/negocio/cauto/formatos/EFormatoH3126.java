package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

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
import mx.ift.sns.modelo.cpsn.EquipoSenalCPSNVETmp;
import mx.ift.sns.modelo.cpsn.NumeracionSolicitadaCpsn;
import mx.ift.sns.modelo.cpsn.SolicitudAsignacionCpsn;
import mx.ift.sns.modelo.cpsn.TipoBloqueCPSN;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cpsn.ICodigoCPSNFacade;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3126 que pertenece a la asignación de codigos de puntos de señalización NACIONALES (CPSN)
 * 
 * @author Roberto Shirásago Domínguez
 *
 */
@Named
public class EFormatoH3126 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = -6564253564873297174L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3126.class);

	/** Código del formato de asignación de CPSN */
	private static final String CODIGO_FORMATO = "H3126";
	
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
	
	/** Servicio de CPSN. */
    @EJB(mappedName = "CodigoCPSNFacade")
    private ICodigoCPSNFacade cpsnFacade;

	@EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solicitudesService;

	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;

	// Constantes de posición de fila
	private static final int FILA_DATOS = 6;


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

		Workbook archivo = new XSSFWorkbook(file);
        Proveedor proveedor = null;
        Sheet primerHoja = null;
        Sheet segundaHoja = null;
        FormatoDTO H3126 = new FormatoDTO();
        H3126.setFormato(CODIGO_FORMATO);
        int ultimaFilaConDatos = 0;
		primerHoja = archivo.getSheetAt(0);
		Solicitud solicitud = cargaAutoEntity.getSolicitud();
		String fet = null;
		int totalCPSNSolicitados = 0;
		List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();

        try {

	        //1.- Se valida la infomación que se encuentra en el archivo
	        
	        //************************************************* PRIMERA HOJA *************************************************/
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
			if (validaciones.validaSINull(celdaE7)){
				agregarError("No se ingresó 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT'.",
						"Verifique que de las celdas E7 solo una tenga valor.", catalogoErrores);
			}else if (!validaciones.validaFormatoNumericoConCeros(celdaE7,3)) {
				agregarError("IDO sin valor numérico", "La celda E7 de la primera hoja debe tener un valor numérico", catalogoErrores);
			}else{
				BigDecimal codigo= ValidaGeneralHelper.converTextNumericToBigdecimal(celdaE7);
				CatalogoCodigosPst codigoBuscado = asigacionesService.getCodigoByFETAndCodigo(fet ,codigo);
				if (Objects.isNull(codigoBuscado)) {
					agregarError("El 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT' no está relacionado con el FET o FER de la solicitud.",
							"El campo IDO de la celda E7 no corresponde al FET solicitante", catalogoErrores);
				} else {
					proveedor = codigoBuscado.getPst();
				}
			}


	        /** la celda F7 debe de tener un valor numerico **/
	        Cell celdaF7 = primerHoja.getRow(6).getCell(COLUMNA_F);
	        if (validaciones.validarCeldaTipoNumerico(celdaF7)) {
	        	ErroresFormato errorF7 = new ErroresFormato();
	        	errorF7.setError("Total de CPSN solicitados sin valor numérico");
	        	errorF7.setDescripcion("La celda F7 de la primera hoja debe tener un valor numérico.");
	            catalogoErrores.add(errorF7);
	        }else{
				totalCPSNSolicitados = (int) celdaF7.getNumericCellValue();
			}
	        
	        /** la celda G7 debe de tener un valor numerico **/
	        Cell celdaG7 = primerHoja.getRow(6).getCell(COLUMNA_G);
	        if (validaciones.validarCeldaTipoNumerico(celdaG7)) {
	            ErroresFormato errorG7 = new ErroresFormato();
	            errorG7.setError("Estructura de los CPSN que se solicitan sin valor numérico");
	            errorG7.setDescripcion("La celda G7 de la primera hoja debe de ser tener un valor numérico");
	            catalogoErrores.add(errorG7);
	        } else {
	        	/** la celda G7 debe de tener un valor de 1 8 o 128 */
                if (validaciones.validarValorTipoCPSN(celdaG7)) {
                    ErroresFormato errorG7 = new ErroresFormato();
                    errorG7.setError("ESTRUCTURA DE LOS CPSN QUE SE SOLICITAN");
                    errorG7.setDescripcion("La celda G7 de la hoja 1 debe tener un valor de 1,8 o 128");
                    catalogoErrores.add(errorG7);
                }
	        }
	        
	        //************************************************* SEGUNDA HOJA *************************************************/
	        segundaHoja = archivo.getSheetAt(1);
			int totalRegistros = 0;
			for (int indiceFila = 2; indiceFila < segundaHoja.getLastRowNum(); indiceFila++) {
				Row fila = segundaHoja.getRow(indiceFila);

				boolean celdaAIsEmpty = validaciones.validaSINull(fila.getCell(COLUMNA_A));
				boolean celdaBIsEmpty = validaciones.validaSINull(fila.getCell(COLUMNA_B));
				boolean celdaCIsEmpty = validaciones.validaSINull(fila.getCell(COLUMNA_C));

				if (celdaBIsEmpty && celdaCIsEmpty) {
					if (indiceFila == 2)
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
				agregarError("Total de CPSN solicitados invalido.",
						"El Total de CPSN solicitados no coincide con los informados.", catalogoErrores);
			}

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CPSN) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3126.setErrores(catalogoErrores);
            archivo.close();

        	return H3126;
        }
        
        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());


        //Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {
        	
        	archivo.close();
        	H3126.setErrores(catalogoErrores);
        	
        	return H3126;
        }

        try {
        	
        	SolicitudAsignacionCpsn solicitudAsignacionCpsn = (SolicitudAsignacionCpsn) cargaAutoEntity.getSolicitud();
        	List<NumeracionSolicitadaCpsn> codigosSolicitados = new ArrayList<NumeracionSolicitadaCpsn>();
        	
        	//ID_TRAMITE CONTROL - la celda A7 se almacena en tabla sol_solcitud campo ID_TRAMITE_CONTROL
        	solicitudAsignacionCpsn.setIdTramiteControl(new BigDecimal((int) primerHoja.getRow(6).getCell(COLUMNA_A).getNumericCellValue()));

			solicitudAsignacionCpsn.setProveedorSolicitante(proveedor);
        	//FET
        	solicitudAsignacionCpsn.setFET(primerHoja.getRow(6).getCell(COLUMNA_C).getStringCellValue());
        	
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = cpsnFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitudAsignacionCpsn.setClasificacionArchivistica(clasArch);
        	
        	//CODIGO - ESTRUCTURA SOLICITADA
        	NumeracionSolicitadaCpsn codigo = new NumeracionSolicitadaCpsn();
        	Integer tipoBloqueInt = Double.valueOf(primerHoja.getRow(6).getCell(COLUMNA_G).getNumericCellValue()).intValue(); 
        	TipoBloqueCPSN tipoBloque = new TipoBloqueCPSN();
        	tipoBloque.setId(
        			tipoBloqueInt.toString().equals(TipoBloqueCPSN.BLOQUE_8) ? TipoBloqueCPSN.INDIVIDUAL :
        			tipoBloqueInt.toString().equals(TipoBloqueCPSN.TIPO_BLOQUE_8) ? TipoBloqueCPSN.BLOQUE_8 :
        			tipoBloqueInt.toString().equals(TipoBloqueCPSN.TIPO_BLOQUE_128) ? TipoBloqueCPSN.BLOQUE_128 : null
        	);
        	tipoBloque.setDescripcion(
        			tipoBloqueInt.toString().equals(TipoBloqueCPSN.INDIVIDUAL) ? TipoBloqueCPSN.TXT_BLOQUE_INDIVIDUAL : 
        			tipoBloqueInt.toString().equals(TipoBloqueCPSN.BLOQUE_8) ? TipoBloqueCPSN.TXT_BLOQUE_8 :
        			tipoBloqueInt.toString().equals(TipoBloqueCPSN.BLOQUE_128) ? TipoBloqueCPSN.TXT_BLOQUE_128 : "");
        	codigo.setTipoBloque(tipoBloque);
        	codigo.setSolicitudAsignacion(solicitudAsignacionCpsn);
        	codigo.setCantSolicitada(new BigDecimal(primerHoja.getRow(6).getCell(COLUMNA_F).getNumericCellValue()));
        	codigosSolicitados.add(codigo);
        	solicitudAsignacionCpsn.setNumeracionSolicitadas(codigosSolicitados);
        	
        	cargaAutoEntity.setSolicitud(solicitudAsignacionCpsn);

            for (int i = 2; i <= ultimaFilaConDatos; i++) {

            	Row fila = segundaHoja.getRow(i);

	        	 //INFORMACION DEL EQUIPO
	            EquipoSenalCPSNVETmp equipo = new EquipoSenalCPSNVETmp();
	            Cell celdaBx = fila.getCell(COLUMNA_B);
	            equipo.setNombre(celdaBx.getStringCellValue());
	            Cell celdaCx = fila.getCell(COLUMNA_C);
	            equipo.setTipo(String.valueOf((Double.valueOf(celdaCx.getNumericCellValue()).intValue())));
	            equipo.setIdSolicitud(solicitudAsignacionCpsn.getId());
	            
	            cpsnFacade.saveEquipoSenalCPSNVETmp(equipo);
            }

        } catch (Exception e) {
        	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (CPSN) en la INSERCION de la información en la BD");
        	LOGGER.error("",e);
        	
        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3126.setErrores(catalogoErrores);
            archivo.close();

        	return H3126;
        }
        
        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);
        
        return H3126;
	}



	private void agregarError(String error, String descripcion, List<ErroresFormato> catalogoErrores) {
		ErroresFormato errorFormato = new ErroresFormato();
		errorFormato.setError(error);
		errorFormato.setDescripcion(descripcion);
		catalogoErrores.add(errorFormato);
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
			}else if (cell.getNumericCellValue() != (indiceFila - 1)) {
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
