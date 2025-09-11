package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import javax.ejb.EJB;
import javax.inject.Named;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.negocio.cauto.*;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.utils.FuncionesGenerales;
import mx.ift.sns.negocio.utils.ValidaGeneralHelper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.NumeracionSolicitadaNngBloque;
import mx.ift.sns.modelo.nng.SolicitudAsignacionBloqueNng;
import mx.ift.sns.modelo.nng.TipoAsignacion;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.nng.IClaveServicioService;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.negocio.nng.ISolicitudesNngService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase de implementación que contiene la lógica para el procesamiento del
 * formato H3112 que pertenece a la asignación de numeraciones
 * 
 * @author Mayra Victoria
 * @version 2.0
 * @since 10 de Julio de 2023
 */
@Named
public class EFormatoH3112 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 6014175857427122079L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3112.class);

	@EJB(name = "ProveedoresService")
	private IProveedoresService proveedoresService;

	@EJB(mappedName = "OrganizacionTerritorialService")
	private IOrganizacionTerritorialService otService;

	@EJB(name = "SolicitudesNngService")
	private ISolicitudesNngService solSolicitudesNng;

	@EJB(name = "SeriesNngService")
	private ISeriesNngService seriesNngService;

	@EJB(name = "ClaveServicioService")
	private IClaveServicioService claveServicioService;

	@EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solicitudesService;

	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;

	// Variables para manejo de errores
	List<ErroresFormato> catalogoErrores;
	UserErrorManager msjsError = new UserErrorManager();

	// Variable para validaciones de IDO e IDA
	ValidacionesIdoIda manejaIdoIda = new ValidacionesIdoIda();

	/** Se definen las constantes dentro de la clase */

	// Código del formato de asignación de numeraciones
	private static final String CODIGO_FORMATO = "H3112";
	// Constantes de posición de fila
	private static final int FILA_DATOS = 6;

	// Constantes de posiciones de columnas
	private static final int CELDA_A = 0;
	private static final int CELDA_B = 1;
	private static final int CELDA_C = 2;
	private static final int CELDA_D = 3;
	private static final int CELDA_E = 4;
	private static final int CELDA_F = 5;
	private static final int CELDA_G = 6;
	private static final int CELDA_H = 7;
	private static final int CELDA_I = 8;
	private static final int CELDA_J = 9;

	Sheet primerHoja = null;
	ValidacionesAutomaticas validaciones = null;
	Proveedor concesionario = null;
	Proveedor proveedor = null;
	ClaveServicio clvSrv = null;
	private String fet = null;
	private final int NUMERO_CEROS_IDD = 3;
	private CatalogoCodigosPst codigoPST;

	/**
	 * Método para procesar el formato
	 * 
	 * @param file:        el archivo como tal
	 * @param cargaAutoEntity: identificador del registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */

	public FormatoDTO procesarFormato(FileInputStream file, CargaAutoEntity cargaAutoEntity) throws Exception {
		catalogoErrores = null;
		catalogoErrores = new ArrayList<ErroresFormato>();
		/*
		 * variable de la Clase en donde se encuentran las validaciones para el formato
		 */

		validaciones = new ValidacionesAutomaticas();
		FormatoDTO H3112 = new FormatoDTO();
		try {
			H3112.setFormato(CODIGO_FORMATO);
			Workbook archivo = new XSSFWorkbook(file);

			// 1.- Se valida la infomación que se encuentra en el archivo*/

			primerHoja = archivo.getSheetAt(0);
			this.validaPrimeraPestania(cargaAutoEntity.getSolicitud());

			// 3.- Se procesa la información para guardar en objeto*/
			SolicitudAsignacionBloqueNng solicitud = (SolicitudAsignacionBloqueNng) cargaAutoEntity.getSolicitud();
			if (catalogoErrores.isEmpty()) {

				this.generaSolicitudAsignacion(solicitud);
				// 3.- Se almacenan los objetos en la BD*/
				return this.guardaSolicitudEnBd(H3112, archivo, solicitud, cargaAutoEntity);
			} else {
				H3112.setErrores(catalogoErrores);
				archivo.close();
				return H3112;
			}
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 1, 4, e.getMessage(), "");
			LOGGER.error("Error al generar la solicitud ", e);
			H3112.setErrores(catalogoErrores);
			return H3112;
		}
	}

	/**
	 * validaciones para la hoja eFormato
	 * @param solicitud
	 */
	private void validaPrimeraPestania(Solicitud solicitud) {

		/** El nombre de la primera hoja debe de ser eFormato */
		try {

			// Se valida el nombre de la pestaña de la hoja 1
			ValidaGeneralHelper.validaNombreHojaUno(primerHoja, catalogoErrores);

			//Celda A
			ValidaGeneralHelper.validaCeldaFolioVE(primerHoja.getRow(FILA_DATOS).getCell(CELDA_A), catalogoErrores, solicitud.getId(), solicitudesService);

			//Celda B
			ValidaGeneralHelper.validaCeldaFecha(primerHoja.getRow(FILA_DATOS).getCell(CELDA_B), catalogoErrores);

			//Celda C
			proveedor = ValidaGeneralHelper.validaCeldaFET(primerHoja.getRow(FILA_DATOS).getCell(CELDA_C), catalogoErrores, proveedoresService);
			if (Objects.nonNull(proveedor)){
				fet = proveedor.getFet();
			}

			//celda D
			ValidaGeneralHelper.validaCeldaNombreProveedor(primerHoja.getRow(FILA_DATOS).getCell(CELDA_D), proveedor, catalogoErrores, proveedoresService);

			validaCeldasConcesionarios();

			//celda I
			Cell celdaI = primerHoja.getRow(FILA_DATOS).getCell(CELDA_I);
			if (validaciones.validaSINull(celdaI)){
					agregarError("Clave del servicio no geográfico sin valor","El campo I7 viene vacío, favor de indicar el valor en el archivo");
			}else if(validarCeldaNumerica(celdaI, NUMERO_CEROS_IDD, "Clave del servicio no geográfico sin valor numérico","La celda I7 de la primera hoja debe tener un valor numérico")){
				BigDecimal claveServicio = new BigDecimal(celdaI.getNumericCellValue());
				clvSrv = claveServicioService.findClaveServicioCodigo(claveServicio);
				if (clvSrv == null) {
					msjsError.agregaError(catalogoErrores, 53, 3, String.valueOf(claveServicio),
							"en la base de datos");
				}
			}

			//celda J
			Cell celdaJ = primerHoja.getRow(FILA_DATOS).getCell(CELDA_J);
			if (validaciones.validaSINull(celdaJ)){
				agregarError("Total de numeración no geográfica solicitada sin valor","El campo J7 viene vacío, favor de indicar el valor en el archivo");
			}else if (!validaciones.validaCelNumOTextConNumero(celdaJ)){
				agregarError("Total de numeración no geográfica solicitada sin valor numérico","La celda J7 de la primera hoja debe tener un valor numérico");
			}
			
			if(!esMultiploDe1000(celdaJ)) {
				agregarError("Total de numeración no geográfica solicitada debe tener valor de múltiplo de 1000","La celda J7 de la primera hoja debe tener un valor múltiplo de 1000 ");
			}
			if(!esMultiploDe1000EnRango(celdaJ)) {
				agregarError("Total de numeración no geográfica solicitada debe tener valor entre 1000 y 10000","La celda J7 de la primera hoja debe tener un valor entre 1000 y 10000");
			}

			


		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), "");
			LOGGER.error("Error al validaPrimeraPestania", e);
		}

	}

	private void setStringTypeCell(Cell celda){
		if (Objects.nonNull(celda)){
			celda.setCellType(Cell.CELL_TYPE_STRING);
		}
	}

	private void validaCeldasConcesionarios() throws Exception {
		setStringTypeCell(primerHoja.getRow(FILA_DATOS).getCell(CELDA_E));
		setStringTypeCell(primerHoja.getRow(FILA_DATOS).getCell(CELDA_F));
		setStringTypeCell(primerHoja.getRow(FILA_DATOS).getCell(CELDA_G));
		setStringTypeCell(primerHoja.getRow(FILA_DATOS).getCell(CELDA_H));


		Cell celdaE7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_E);
		Cell celdaF7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_F);
		Cell celdaG7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_G);
		Cell celdaH7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_H);

		boolean idoIddConcecionarioRedValido = true;
		boolean idoValido = false;
		boolean idaValido = false;
		CatalogoCodigosPst catalogoCodigosPstConcesionario = null;
		CatalogoCodigosPst catalogoCodigosPst = null;

		if (validaciones.validaSINull(celdaE7) && validaciones.validaSINull(celdaG7)) {
			agregarError("No se ingresó 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT', ni 'IDA' de 'TIPO DE PST COMERCIALIZADORA O CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL'.",
					"Verifique que de las celdas E7 y G7 solo una tenga valor.");
		}

		if (validaciones.validaSINull(celdaG7) && !validaciones.validaSINull(celdaH7)) {
			agregarError("Se ingreso '(IDO/IDD)-CONCESIONARIO DE RED' y no se tiene valor para 'IDA'.",
					"Favor de ingresar ambos valores de las celdas G7 y H7 o ninguno según corresponda al tipo de concesionario.");
		}

		if (!validaciones.validaSINull(celdaE7)) {
			idoValido = validarCeldaNumerica(celdaE7, NUMERO_CEROS_IDD, "IDO sin valor numérico", "La celda E7 de la primera hoja debe tener un valor numérico");
			if (validaciones.validaSINull(celdaF7)) {
				agregarError("Falta el 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT' para el 'CONCESIONARIO DE RED (IDO/IDD)'.",
						"El valor de la celda F7 viene en blanco. Favor de ingresar el Concesionario de uso comercial.");
				idoIddConcecionarioRedValido = false;
			} else {
				idoIddConcecionarioRedValido = validarCeldaNumerica(celdaF7, NUMERO_CEROS_IDD, "Concesionario de red (IDO) sin valor numérico",
						"La celda F7 de la primera hoja debe tener un valor numérico");
			}

			if (idoIddConcecionarioRedValido) {
				BigDecimal idoConcecionario = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());
				catalogoCodigosPstConcesionario = proveedoresService.findCodigoPstByCodigo(idoConcecionario);
				if (Objects.isNull(catalogoCodigosPstConcesionario)) {
					agregarError("El PST del campo F7 es invalido.", "Indicar un PST valido para el campo F7.");
					idoIddConcecionarioRedValido = false;
				}else{
					concesionario = catalogoCodigosPstConcesionario.getPst();
				}
			}

			if (!validaciones.validaSINull(celdaG7) || !validaciones.validaSINull(celdaH7)) {
				agregarError("Se ingreso 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT', por lo que no se debe ingresar 'IDA' de 'TIPO DE PST COMERCIALIZADORA O CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL'",
						"Verifique que de las celdas E7 y G7 solo una tenga valor.");
			}
		} else if (!validaciones.validaSINull(celdaG7)) {
			idaValido = validarCeldaNumerica(celdaG7, NUMERO_CEROS_IDD, "IDA sin valor numérico", "La celda G7 de la primera hoja debe tener un valor numérico");

			if (validaciones.validaSINull(celdaH7)) {
				agregarError("Se ingreso valor para 'IDA' y no se tiene valor para '(IDO/IDD)-CONCESIONARIO DE RED'",
						"Favor de ingresar ambos valores de las celdas G7 y H7 o ninguno según corresponda al tipo de concesionario.");
				idoIddConcecionarioRedValido = false;
			} else {
				idoIddConcecionarioRedValido = validarCeldaNumerica(celdaH7, NUMERO_CEROS_IDD,
						"'(IDO/IDD)-CONCESIONARIO DE RED' sin valor numérico",
						"La celda H7 de la primera hoja debe tener un valor numérico");
			}

			if (idoIddConcecionarioRedValido) {
				BigDecimal idoConcecionario = FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
				catalogoCodigosPstConcesionario = proveedoresService.findCodigoPstByCodigo(idoConcecionario);
				if (Objects.isNull(catalogoCodigosPstConcesionario)) {
					agregarError("El PST del campo G7 es invalido.", "Indicar un PST valido para el campo G7.");
					idoIddConcecionarioRedValido = false;
				}else{
					concesionario = catalogoCodigosPstConcesionario.getPst();
				}
			}

			if (!validaciones.validaSINull(celdaE7) || !validaciones.validaSINull(celdaF7)) {
				agregarError("Si la celda G7 contine dato las celdas E7 y F7 debe estar vacía", "Las celdas E7 y F7 de la primera hoja no deben tener valores debido a que las celdas G7 y H7 ya los tienen");
			}
		}

		if (Objects.nonNull(proveedor) && (idoValido || idaValido)) {
			BigDecimal codigo = (idoValido ? FuncionesGenerales.convertStringToDouble(celdaE7.getStringCellValue()) : FuncionesGenerales.convertStringToDouble(celdaG7.getStringCellValue()));
			Integer tipoCodigo = (idoValido ? CatalogoTipoCodigo.IDO_ID : CatalogoTipoCodigo.IDA_ID);
			catalogoCodigosPst = proveedoresService.findCatalogoCodPstByFetAndCodigo(fet, codigo.intValue(), tipoCodigo);

			if (idoValido && Objects.isNull(catalogoCodigosPst)) {
				agregarError("El 'IDO' de 'TIPO DE PST CONCESIONARIO DE USO COMERCIAL O DE RPT' no está relacionado con el FET o FER de la solicitud.",
						"El campo IDO de la celda E7 no corresponde al FET solicitante.");
				idoValido = false;
			}else if (idaValido && Objects.isNull(catalogoCodigosPst) ) {
				agregarError("El “IDA” de “COMERCIALIZADORA O CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL” no está relacionado con el FET o FER de la solicitud.",
						"El campo IDA de la celda G7 no corresponde al FET solicitante.");
				idaValido = false;
			}else{
				proveedor = catalogoCodigosPst.getPst();
				codigoPST = catalogoCodigosPst;
			}

			// Validar convenios
			validaConvenios(idoValido,idaValido,fet, idoIddConcecionarioRedValido, celdaF7, celdaG7, celdaH7, catalogoCodigosPst);
		}

	}


	private void validaConvenios(boolean idoValido, boolean idaValido,String fet,  boolean idoIddConcecionarioRedValido, Cell celdaF7, Cell celdaG7, Cell celdaH7, CatalogoCodigosPst catalogoCodigosPst) {
		if (idoValido && idoIddConcecionarioRedValido) {
			BigDecimal idoConcecionarioValue = FuncionesGenerales.convertStringToDouble(celdaF7.getStringCellValue());
			CatalogoCodigosPst pstConcesionario = asigacionesService.getCodigoByFETAndCodigo(fet, idoConcecionarioValue);

			if (Objects.isNull(catalogoCodigosPst.getUso()) || Objects.isNull(catalogoCodigosPst.getTipo())
					|| Objects.isNull(pstConcesionario)) {
				boolean existeConvenio = proveedoresService.validaConvenioPstAndConcesionario(idoConcecionarioValue, proveedor);
				if (!existeConvenio) {
					agregarError("Valor de las celdas E7 y F7 diferentes, favor revisar los convenios existentes.",
							"No existe convenio entre los valores de la celda E7 y F7, registrar el convenio o indicar los PSTs que tengan convenio.");
				}
			}
		} else if (idaValido && idoIddConcecionarioRedValido) {
			BigDecimal idaValue = FuncionesGenerales.convertStringToDouble(celdaG7.getStringCellValue());
			BigDecimal idaConcecionarioValue = FuncionesGenerales.convertStringToDouble(celdaH7.getStringCellValue());
			if (Objects.equals(idaValue, idaConcecionarioValue)) {
				agregarError("El 'IDA' de 'CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL' es el mismo que el '(IDO/IDD)-CONCESIONARIO DE RED'.",
						"El valor de las celdas G7 y H7 debe ser diferente.");
			} else {
				if (Objects.isNull(catalogoCodigosPst.getUso()) || Objects.isNull(catalogoCodigosPst.getTipo())) {
					CatalogoCodigosPst pstConcesionario = asigacionesService.getCodigoByFETAndCodigo(fet, idaConcecionarioValue);
					if (Objects.isNull(pstConcesionario)){
						boolean existeCOnvenio = proveedoresService.validaConvenioPstAndConcesionario(idaConcecionarioValue, proveedor);
						if (!existeCOnvenio) {
							agregarError("El 'IDA' de 'TIPO DE PST COMERCIALIZADORA O CONCESIONARIO DE USO PÚBLICO O DE USO SOCIAL' no tiene convenio con el '(IDO/IDD)-CONCESIONARIO DE RED'.",
									"No existe convenio entre los valores de las celdas G7 y H7. Favor de validar existencia del convenio.");
						}
					}
				}
			}
		}
	}


	private void agregarError(String error, String descripcion) {
		ErroresFormato errorFormato = new ErroresFormato();
		errorFormato.setError(error);
		errorFormato.setDescripcion(descripcion);
		catalogoErrores.add(errorFormato);
	}

	private boolean validarCeldaNumerica(Cell celda, int numeroCeros, String error, String descripcion) {
		if (!validaciones.validaFormatoNumericoConCeros(celda, numeroCeros)) {
			agregarError(error, descripcion);
			return false;
		}
		return true;
	}
	
	
	 public static boolean esMultiploDe1000(Cell celda) {
		 double valor ;
		 
		 if ((celda.getCellType() == Cell.CELL_TYPE_NUMERIC)) {
	            valor = celda.getNumericCellValue();
	            
	        } else {
	            try {
	                valor = celda.getNumericCellValue();
	               
	            } catch (Exception e) {
	                return false;
	            }
	        }
		 
		 
	        return  valor % 1000 == 0;
	    }
	 public static boolean esMultiploDe1000EnRango(Cell celda) {
		 double valor ;
		 
		 if ((celda.getCellType() == Cell.CELL_TYPE_NUMERIC)) {
	            valor = celda.getNumericCellValue();
	            
	        } else {
	            try {
	                valor = celda.getNumericCellValue();
	               
	            } catch (Exception e) {
	                return false;
	            }
	        }
		 
		 
		 
		 	return  valor  >= 1000 && valor <= 10000;
	    }
	 

	 public static boolean esMultiploDe1000(int numero) {
	        return  numero % 1000 == 0;
	    }
	 public static boolean esMultiploDe1000EnRango(int numero) {
	        return  numero >= 1000 && numero <= 10000;
	    }

	/**
	 * Método que permite asignar los valores al objeto solicitud Los siguientes
	 * datos no se almacenan en el m+étodo ya que no se tienen en el momento de la
	 * generación de solicitud. abc.- ya no se usará en la nueva versión
	 * cantidadAsignada .- vacío porque aun no ha ocurrido el proceso de asignación
	 * arrendatario .-vacío rangos.- vacío porque se llena en la asignación
	 * numeracionesAsignadas.- vacío numSolicitado .-no se encuentra el dato en el
	 * formato numInicial .- este dato se tiene hasta la asignación numFinal .-este
	 * dato se tiene hasta la asignación sna .- este dato se tiene hasta la
	 * asignación
	 * 
	 * @param solicitud
	 * 
	 */
	private void generaSolicitudAsignacion(SolicitudAsignacionBloqueNng solicitud) {

		EstadoSolicitud estadoSolicitud = null;
		TipoSolicitud objTipoSolicitud = null;
		TipoAsignacion tipoAsignacion = null;
		Contacto representanteLegal = null;
		List<Contacto> representantes = null;

		try {
			// Se calculan los datos para la solicitud y para algunos casos se buscan en la
			// BD*/

			// estado de la solicitud porque el dato está en la clase padre*/
			estadoSolicitud = new EstadoSolicitud();
			estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
			estadoSolicitud.setDescripcion(EstadoSolicitud.SOLICITUD_EN_TRAMITE_STR);

			// Tipo de solicitud porque el dato está en la clase padre*/
			objTipoSolicitud = new TipoSolicitud();
			objTipoSolicitud.setCdg(TipoSolicitud.ASIGNACION_NUMERACION_BLOQUE);

			// Tipo de asignación porque el dato está en la clase padre*/
			tipoAsignacion = new TipoAsignacion();
			tipoAsignacion.setCdg(TipoAsignacion.SERIES);

			// Obtiene los datos del representante legal*/
			if (proveedor != null)
				representantes = proveedoresService.getRepresentantesLegales("RL", proveedor.getId());

			if (representantes != null)
				representanteLegal = representantes.get(0);
			if (representanteLegal == null) {
				msjsError.agregaError(catalogoErrores, 56, 3,
						"no se encontró el representante legal del proveedor en la base de datos", "");
			}

			// Genera Clasificación archivistica*/
			ClasificacionArchivistica clasif = new ClasificacionArchivistica();
			clasif.setId(ClasificacionArchivistica.ASIGNACION_NNG_BLOQUE);
			solicitud.setClasificacionArchivistica(clasif);

			/** Se pasan datos al objeto solicitud */
			double folio = primerHoja.getRow(FILA_DATOS).getCell(CELDA_A).getNumericCellValue();
			solicitud.setIdTramiteControl(new BigDecimal(folio));
			solicitud.setEstadoSolicitud(estadoSolicitud);
			solicitud.setFechaSolicitud(primerHoja.getRow(FILA_DATOS).getCell(CELDA_B).getDateCellValue());
			solicitud.setProveedorSolicitante(proveedor);
			solicitud.setFET(primerHoja.getRow(FILA_DATOS).getCell(CELDA_C).toString());
			// tipoAsignacion.-Viene de catálogo, puede ser Series o Específica*/
			solicitud.setTipoSolicitud(objTipoSolicitud);
			solicitud.setTipoAsignacion(tipoAsignacion);
			solicitud.setRepresentanteLegal(representanteLegal);

			// se agrega registro a numeración para indicar la cantidad de números
			// solicitados por el PST*/
			List<NumeracionSolicitadaNngBloque> numeracionSolicitadaNng = new ArrayList<NumeracionSolicitadaNngBloque>();
			NumeracionSolicitadaNngBloque nngNumSol = new NumeracionSolicitadaNngBloque();

			nngNumSol.setSolicitudAsignacion(solicitud);

			// bdc .- es el IDO
			nngNumSol.setBcd(codigoPST.getCodigo());

			// cantidadSolicitada.- cantidad de numeraciones que en el formato indica el PST
			// que necesita */
			nngNumSol.setCantidadSolicitada(
					new BigDecimal(primerHoja.getRow(FILA_DATOS).getCell(CELDA_J).getNumericCellValue()));

			// Cliente.- no se encuentra el dato en el formato*/

			/*
			 * La clave del servicio se toma de la columna I del formato, se validó contra
			 * base de datos y el objeto generado se guarda en la solicitud
			 */
			nngNumSol.setClaveServicio(clvSrv);

			// concesionario.- se toma del formato*/
			nngNumSol.setConcesionario(concesionario);

			// proveedorSolicitante.- viene en el formato el nombre*/
			nngNumSol.setProveedorSolicitante(proveedor);

			// se agrega la numeración a la lista*/
			numeracionSolicitadaNng.add(nngNumSol);
			solicitud.setNumeracionesSolicitadas(numeracionSolicitadaNng);

			LOGGER.debug("termina llenado de la solicitud");

		} catch (Exception e) {
			LOGGER.error("Error al generaSolicitudAsignacion", e);
			msjsError.agregaError(catalogoErrores, 1, 4, e.getMessage(), "");
		}

	}

	/**
	 * Método que permite que los datos ya validados y asignados a los objetos sean
	 * insertados o actualizados en la BD
	 * 
	 * @param H3112 que contiene los datos del excel transformados en un DTO
	 * @param archivo  del archivo de excel
	 * @param solicitud  de la solicitud que se va a guardar
	 * 
	 * @return objeto DTO ya validados e insertados en la BD
	 * 
	 */
	private FormatoDTO guardaSolicitudEnBd(FormatoDTO H3112, Workbook archivo, SolicitudAsignacionBloqueNng solicitud, CargaAutoEntity cargaAutoEntity) {
		/*****************************
		 * INSERCCIÓN DE DATOS
		 ************************************/
		try {
			LOGGER.debug("inicia la guardado de objetos DE 3112");
			cargaAutoEntity.setSolicitud( solSolicitudesNng.saveSolicitudAsignacionBloque(solicitud));
			LOGGER.debug("finaliza guardado DE 3112");
			H3112.setErrores(catalogoErrores);
			archivo.close();
			return H3112;
		} catch (SQLException sqle) {
			msjsError.agregaError(catalogoErrores, 54, 3, sqle.getMessage(), "Error en la insercción de datos");
			LOGGER.error("54,3", sqle);
			H3112.setErrores(catalogoErrores);
			return H3112;
		} catch (Exception e) {
			msjsError.agregaError(catalogoErrores, 3, 4, e.getMessage(), "Error en la insercción de datos");
			LOGGER.error("3,4", e);
			H3112.setErrores(catalogoErrores);
			return H3112;
		}
	}

}