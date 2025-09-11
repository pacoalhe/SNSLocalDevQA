package mx.ift.sns.web.backend.nng.asignacion;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedProperty;
import javax.inject.Inject;

import mx.ift.sns.negocio.psts.IProveedoresService;
import org.apache.commons.lang3.StringUtils;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.ToggleSelectEvent;
import org.primefaces.event.UnselectEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.filtros.FiltroBusquedaRangos;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSeries;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.NumeracionAsignadaNngBloque;
import mx.ift.sns.modelo.nng.NumeracionSolicitadaNngBloque;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.RangoSerieNngPK;
import mx.ift.sns.modelo.nng.SerieNng;
import mx.ift.sns.modelo.nng.SolicitudAsignacionBloqueNng;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.utils.number.NumerosUtils;
import mx.ift.sns.web.backend.ac.claveservicio.EdicionClaveServicioBean;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.lazymodels.multiseleccion.MultiSelectionOnLazyModelManager;
import mx.ift.sns.web.backend.ng.asignacion.manual.analisis.SugerenciaNumeracion;
import mx.ift.sns.web.backend.selectablemodels.NumeracionSeleccionadaNngBloqueModel;

/**
 * Clase que implenta la pestaña de Analisis de una Asignacion NNG.
 * 
 * @author X36155QU
 */
public class AnalisisAsignacionNngBloqueTab extends TabWizard {

	
	private static final long serialVersionUID = 164024970930661336L;

	/** Cantidad maxima que se puede asignar en una serie. */
	private static final int CANTIDAD_MAX = 10000;

	/** un millar o mil unidades */
	private static final int MILLAR = 1000;

	/** Logger de la clase. */
	private static final Logger LOGGER = LoggerFactory.getLogger(AnalisisAsignacionNngBloqueTab.class);

	/** Id del campo de errores. */
	private static final String MSG_ID = "MSG_Analisis";

	/** Fachada de Numeración No Geográfica. */
	private INumeracionNoGeograficaFacade nngFacade;

	/** Referencia al Bean de Generador Oficios. */
	@ManagedProperty("#{generadorOficiosBean}")
	private GeneradorOficiosBean generadorOficiosBean;

	/** Referencia al Bean de claves de servicio. */
	private EdicionClaveServicioBean claveServicioBean;

	/** Solicitud de asignación. */
	private SolicitudAsignacionBloqueNng solicitud;

	/** Numeracion Solicitada. */
	private NumeracionSolicitadaNngBloque numeracionSolicitada;

	/** Lista de claves de servicio. */
	private List < ClaveServicio > listaClavesServicio;

	/** Lista de concesionarios. */
	private List < Proveedor > listaConcesionarios;

	/** Lista de arrendatarios. */
	private List < Proveedor > listaArrendatarios;

	/** Model de la tabla de numeraciones solicitadas. */
	private NumeracionSeleccionadaNngBloqueModel numeracionesSolicitadasModel;

	/** Seleccion de la tabla de numeraciones solicitadas. */
	private NumeracionSolicitadaNngBloque selectedNumeracionSolicitada;

	/** Model tabla series ocupadas. */
	private DetalleSerieAnalisisNngLazyModel serieOcupadaModel;

	/**
	 * Model tabla Series con asignación de numeración disponible PST (Solicitante)
	 */
	private DetalleSerieAnalisisNngLazyModel seriePstModel;

	/**
	 * Model tabla Series con asignaciones de numeración disponibles de otros PST´s
	 */
	private DetalleSerieAnalisisNngLazyModel serieOtroPstModel;

	/** Model tabla series libres. */
	private DetalleSerieAnalisisNngLazyModel serieLibreModel;

	/** Serie ocupada seleccionada. */
	private DetalleSerieAnalisisNng selectedSerieOcupada;

	/** Series mismo pst seleccionadas. */
	private DetalleSerieAnalisisNng selectedSeriePst;

	/** Series otro pst seleccionadas. */
	private DetalleSerieAnalisisNng selectedSerieOtroPst;

	/** Series libres seleccionadas. */
	private MultiSelectionOnLazyModelManager < DetalleSerieAnalisisNng > selectedSerieLibre;

	/** Rangos seleccionados para asignación. */
	private List < NumeracionAsignadaNngBloque > listaRangos;

	/** Rangos de una serie seleccionada. */
	private List < RangoSerieNng > listaRangosSeries;

	/** Rango ya asignados para una numeración solicitada. */
	private List < RangoSerieNng > listaRangosAsignados;

	/** Numeración a asignar. */
	private String cantidadAsignar;

	/** Numeracion inicial del nuevo rango. */
	private String numeracionInicial;

	/** Solicitud es de tipo Especifica. */
	private boolean especifica = false;

	/** Proveedor Solicitante es Concesionario. */
	private boolean pstConcesionario;

	/** Proveedor Solicitante es Comercializador. */
	private boolean pstComercializador;

	/** Proveedor Solicitante es de ampos tipos. */
	private boolean pstAmbos;

	/** Habilita la edicion de la numeracion. */
	private boolean editarNumeracion = false;

	/** Lista detalle uso clave servicio. */
	private List < DetalleClaveServicioAnalisisNng > listaDetalleUsoClaves;

	/** Lista sugerencia de rangos seleccionados. */
	private List < SugerenciaNumeracion > sugerenciaNumeracionList;

	/** Sugerencia numeracion seleccionada. */
	private SugerenciaNumeracion sugerenciaNumeracionSelect;

	/**
	 * Cabecera de los rango que se van a asiganar. Depende del tipo de asignacion.
	 */
	private String headerTablaRangos;

	/** SNA de la numeracion solicitada. Se mapea aparte para validarlo. */
	private String sna;

	/** Cantidad solicitada de la numeracion. */
	private String cantidadSolicitada;

	/** Habilita seleccion serie libre manual. */
	private boolean habilitaSeleccionManualLibre = false;

	/** Habilita seleccion serie libre manual. */
	private boolean habilitaSeleccionManualMismoPST = false;

	/** Estado Pendiente. */
	private EstadoRango pendiente;

	/**
	 * Se encarga de guardar el número de registros por página al cargar la misma.
	 */
	private int registroPorPagina;

	/**
	 * Numeración final calculada
	 */
	private String numeracionFinal;

	private String propuesta;

	private boolean habilitaBotonOficios = false;

	/** Variables para habilitar campos de acuerdo al tipo de proveedor */
	private boolean habilitaIda;
	private boolean habilitaIdoPst;
	private boolean habilitaConcesionario;

	// Variable provisional que contiene el código que se va a agregar a los rangos
	private CatalogoCodigosPst codigoRangos;

	/**Variables para hablilitar y deshabilitar botones*/
	private boolean botonBuscarRangos;
	private boolean botonAleatoriaSeriesLibres;
	private boolean botonAleatoriaSeriesConAsignacion;
	private boolean botonManualSeriesLibres;
	private boolean botonGuardar;
	private boolean botonSugerir;
	private boolean botonSeleccionar;

	private List<CatalogoCodigosPst> catalogoCodigosPstConcesionario;

	private CatalogoCodigosPst codigoIdoSeleccionado;

	private IProveedoresService proveedoresService;
	/*
	 * Constructor.
	 * 
	 * @param pWizard Wizard.
	 * 
	 * @param facade fachada
	 * 
	 * @param claveServicioBean bean
	 */
	public AnalisisAsignacionNngBloqueTab(Wizard pWizard, INumeracionNoGeograficaFacade facade,
			EdicionClaveServicioBean claveServicioBean, IProveedoresService proveedoresService) {

		// Asociamos el Wizard padre a la pestaña que reprsenta este Tab
		setWizard(pWizard);
		setIdMensajes(MSG_ID);

		// Asociamos el Servicio y Bean
		nngFacade = facade;
		this.claveServicioBean = claveServicioBean;

		listaConcesionarios = new ArrayList < Proveedor > ();
		listaArrendatarios = new ArrayList < Proveedor > ();

		serieLibreModel = new DetalleSerieAnalisisNngLazyModel();
		serieLibreModel.setFacadeServicios(nngFacade);

		serieOcupadaModel = new DetalleSerieAnalisisNngLazyModel();
		serieOcupadaModel.setFacadeServicios(nngFacade);

		seriePstModel = new DetalleSerieAnalisisNngLazyModel();
		seriePstModel.setFacadeServicios(nngFacade);

		serieOtroPstModel = new DetalleSerieAnalisisNngLazyModel();
		serieOtroPstModel.setFacadeServicios(nngFacade);

		pendiente = nngFacade.getEstadoRangoByCodigo(EstadoRango.PENDIENTE);

		numeracionesSolicitadasModel = new NumeracionSeleccionadaNngBloqueModel(
				new ArrayList < NumeracionSolicitadaNngBloque > (0));
		listaRangosAsignados = new ArrayList < RangoSerieNng > ();
		listaRangos = new ArrayList < NumeracionAsignadaNngBloque > ();

		selectedSerieLibre = new MultiSelectionOnLazyModelManager < DetalleSerieAnalisisNng > ();

		serieLibreModel.setMultiSelectionManager(selectedSerieLibre);

		// Cargamos combo de claves de servicio
		listaClavesServicio = nngFacade.findAllClaveServicioActivas();

		// Limpiamos los campos de la numeracion
		numeracionSolicitada = new NumeracionSolicitadaNngBloque();
		//selectedNumeracionSolicitada = new NumeracionSolicitadaNngBloque();
		catalogoCodigosPstConcesionario = new ArrayList<>();
		codigoIdoSeleccionado = null;

		// campo para setear que es de tipo bloque
		especifica = false;
		sna = null;
		cantidadSolicitada = null;
		editarNumeracion = false;
		codigoRangos = new CatalogoCodigosPst();
		this.proveedoresService = proveedoresService;
		
	}

	@PostConstruct
	public void init() {
		habilitaColumnasPST();
		generaCodigoPst();
		
	}


	public void selectConcesionario(){
		if(Objects.nonNull(this.numeracionSolicitada.getConcesionario())){
			try {
				this.catalogoCodigosPstConcesionario =this.proveedoresService.findCodigosPstByIdProveedorAndTipo(this.numeracionSolicitada.getConcesionario().getId(), new BigDecimal(CatalogoTipoCodigo.IDO_ID));
				if (catalogoCodigosPstConcesionario.size() == 1){
					this.codigoIdoSeleccionado = catalogoCodigosPstConcesionario.get(0);
					this.numeracionSolicitada.getConcesionario().setBcd(catalogoCodigosPstConcesionario.get(0).getCodigo());
				}
			}catch (Exception e){
				LOGGER.error(e.getMessage());
			}
		}
	}


	public void selectCodigoConcesionario(){
		if (Objects.nonNull(this.codigoIdoSeleccionado) && Objects.nonNull(this.numeracionSolicitada.getConcesionario())){
			this.numeracionSolicitada.getConcesionario().setBcd(codigoIdoSeleccionado.getCodigo());
		}
	}
	/**
	 * Método que permite habilitar y deshabilitar los botones de la vista
	 *	1. Acción para deshabilitar los botones necesario para el inicio
	 *	2. Acción para habilitar y deshabilitar buscar rangos
	 *	3. Acción para habilitar los botones alatorios y deshabilitar el botón manual,acción usualmente llamada al presionar el botón buscar rangos
	 *	4. Acción para habilitar boton manual y deshabilita aleatorias, acción aplicada al sseleccionar un elemento de la tabla series libres
	 *	5. Acción para habilitar boton de series ocupadas y deshabilita series libres, cuando selecciona un elemento de las tablas mismo PST y otro PST
	 *	6. Acción para habilitar sugerir y deshabilita seleccionar, acción cuando selecciona un elemento de las tablas mismo PST y otro PST
	 *	7. Acción para habilitar seleccionar y deshabilitar sugerir, acción cuando se escribe el rango de inicio
	 *	8. Acción para deshabilitar y habilitar el botón guardar
	 *	9. Acción para deshabilitar manual, deshabilita aleatoria ocupada y habilita aleatoria libre
	 * @param idAccion
	 */

	public void habilitaDeshabilitaBotones(int idAccion) {
		
		switch (idAccion) {
		case 1: //Deshabilita todos
			botonAleatoriaSeriesLibres = false;
			botonAleatoriaSeriesConAsignacion = false;
			botonManualSeriesLibres = false;
			//Revisa buscar rangos
			if (selectedNumeracionSolicitada == null) {
				botonBuscarRangos = false;
			} else {
				botonBuscarRangos = true;
			}
			if (listaRangos.isEmpty()) {
				botonGuardar = false;
			} else {
				botonGuardar = true;
			}
			botonSugerir = true;
			botonSeleccionar = true;
			break;
		case 2:
			if (selectedNumeracionSolicitada == null) {
				botonBuscarRangos = false;
			} else {
				botonBuscarRangos = true;
			}
			break;
		case 3:
			botonAleatoriaSeriesConAsignacion = true;
			botonAleatoriaSeriesLibres = true;
			botonManualSeriesLibres = false;
			break;
		case 4:
			botonManualSeriesLibres = true;
			botonAleatoriaSeriesConAsignacion = false;
			botonAleatoriaSeriesLibres = false;
			break;
		case 5:
			if ((seriePstModel.getDataSource().size() == 0) && (serieOtroPstModel.getDataSource().size() == 0)) {
				botonAleatoriaSeriesConAsignacion = false;
			} else {
				botonAleatoriaSeriesConAsignacion = true;
			}
			botonManualSeriesLibres = false;
			botonAleatoriaSeriesLibres = false;
			break;
		case 6:
			botonSugerir = true;
			if (numeracionInicial.isEmpty()) {
				botonSeleccionar = false;
				numeracionFinal = "";
			} else {
				botonSeleccionar = true;
			}
			break;
		case 7:
			botonSugerir = false;
			if (numeracionInicial.isEmpty()) {
				botonSeleccionar = false;
				numeracionFinal = "";
			} else {
				botonSeleccionar = true;
			}
			break;
		case 8:
			if (listaRangos.isEmpty()) {
				botonGuardar = false;
			} else {
				botonGuardar = true;
			}
			break;
		case 9:
			botonManualSeriesLibres = false;
			botonAleatoriaSeriesConAsignacion = false;
			if (serieLibreModel.getDataSource().size() == 0) {
				botonAleatoriaSeriesLibres = false;
			} else {
				botonAleatoriaSeriesLibres = true;
			}
			break;
		default:
			break;
		}

	}

	private void habilitaColumnasPST() {
		try {
			habilitaIda = false;
			habilitaIdoPst = false;
			habilitaConcesionario = false;
			if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equalsIgnoreCase("Z")) {
				habilitaIda = true;
				habilitaIdoPst = false;
				habilitaConcesionario = true;
			} else if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equalsIgnoreCase("C")) {
				habilitaIda = false;
				// va a tener ido
				habilitaIdoPst = true;
				// no va a tener concesionario
				habilitaConcesionario = false;
			} else if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equalsIgnoreCase("A")) {
				// va a tener ido
				habilitaIdoPst = true;
				// sí va a tener concesionario
				habilitaConcesionario = true;
			}

		} catch (Exception e) {
			LOGGER.error("Error al habilitar las columnas de PST" + e.getCause());
		}
	}

	/**
	 * Agrega numeraciones solicitadas.
	 */
	public void agregarNumeracionSolicitada() {

		//Se valida si hay  elementos solicitados de la misma clave
		List<NumeracionSolicitadaNngBloque> numSolicitada = solicitud.getNumeracionesSolicitadas();
		int cuentaClv=0;
		
		for (NumeracionSolicitadaNngBloque numBloque: numSolicitada) {
			//claves.add(numBloque.getClaveServicio().getCodigo().intValue());
			if(numBloque.getClaveServicio().getCodigo().intValue()== numeracionSolicitada.getClaveServicio().getCodigo().intValue()) {
				cuentaClv++;
			}
		}
		if (cuentaClv>0) {
			MensajesBean.addErrorMsg(MSG_ID, "La clave seleccionada está repetida, seleccione el registro de la tabla y editelo o seleccione otros datos", "");
		}else {
			if((this.solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.COMERCIALIZADORA)
			 || (this.solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.AMBOS) &&
					Objects.nonNull(this.numeracionSolicitada.getConcesionario()))) && Objects.isNull(this.codigoIdoSeleccionado)) {
				MensajesBean.addErrorMsg(MSG_ID, "El codigo IDO es obligatorio.","");
				return;
			}

			numeracionSolicitada.setCantidadAsignada(new BigDecimal(0));
	
			// numeracionSolicitada.setBcd(solicitud.getProveedorSolicitante().getBcd());
	
			// Agregado por VMHG - Se integran cambios de última versión liberada a
			// producción
			// Se añade validación que verifica si el tipo de PST es concesionario o ambos a
			// fin de asignar el BCD que corresponda
			if ((pstComercializador || pstAmbos) && numeracionSolicitada.getConcesionario() != null) {
				numeracionSolicitada.setBcd(this.codigoIdoSeleccionado.getCodigo());
			} else {
				numeracionSolicitada.setBcd(solicitud.getProveedorSolicitante().getIdo());
			}
	
			numeracionSolicitada.setProveedorSolicitante(solicitud.getProveedorSolicitante());
			numeracionSolicitada.setCodigo(codigoRangos);

			if (validarNumeracionSolicitada()) {
				// Limpiado el id
				numeracionSolicitada.setId(null);
				try {
					solicitud.addNumeracionSolicitada(numeracionSolicitada);
				} catch (Exception e) {
					LOGGER.error("Error al agregar numeración solicitada",e);
				}
	
				solicitud.getEstadoSolicitud().setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
				// Cargamos la tablas de numeracion solicitada y asignada
				cargarTablasNumeracion();
	
				// Limpiamos los campos de la numeracion
				limpiarNumeracionSolicitada();
	
				setTabHabilitado(true);
			}
		}
		// Si en la totalidad de los registros contenidos en la solicitud no cumple
		// con el porcentaje mínimo se debe habilitar botón
		habilitaBotonOficios = true;
		habilitaDeshabilitaBotones(2);
		
	}

	public void unSelectOtroPst(final SelectEvent event) {

		//DetalleSerieAnalisisNng obj = (DetalleSerieAnalisisNng) event.getObject();
		//int pagina = ((DataTable) event.getSource()).getPage();
		//Se debe buscar el objeto en la tabla para quitar la selección
		selectedSerieOtroPst = null;
		//Habilita botones
		habilitaDeshabilitaBotones(4);
	}

	public void unSelectMismoPst(final SelectEvent event) {
		//DetalleSerieAnalisisNng obj = (DetalleSerieAnalisisNng) event.getObject();
		//Se debe buscar el objeto en la tabla para quitar la selección
		selectedSeriePst = null;
		habilitaDeshabilitaBotones(4);
	}

	/**
	 * Limpia los datos de la numeracion.
	 */
	private void limpiarNumeracionSolicitada() {

		numeracionSolicitada = new NumeracionSolicitadaNngBloque();
		//	selectedNumeracionSolicitada = numeracionSolicitada;
		sna = null;
		cantidadSolicitada = null;
		editarNumeracion = false;
		catalogoCodigosPstConcesionario = new ArrayList<>();
		codigoIdoSeleccionado = null;

		// Para provedor solicitante de tipo ambos por defecto el ABC es el propio
		if (pstAmbos) {
			numeracionSolicitada.setAbc(solicitud.getProveedorSolicitante().getAbc());
		}
	}
/**
	private boolean revisaNumeracionesSolicitadasDuplicadas(NumeracionSolicitadaNngBloque numeracionToFind) {
		boolean duplicada = false;
		for (NumeracionSolicitadaNngBloque numSolicitada: numeracionesSolicitadasModel.getDataList()) {
			if (numSolicitada.getClaveServicio().getCodigo()
					.compareTo(numeracionToFind.getClaveServicio().getCodigo()) == 0 &&
					numSolicitada.getSna().compareTo(numeracionToFind.getSna()) == 0 &&
					numSolicitada.getNumeroInicial().equalsIgnoreCase(numeracionToFind.getNumeroInicial()) &&
					numSolicitada.getNumeroFinal().equalsIgnoreCase(numeracionToFind.getNumeroFinal())) {
				duplicada = true;
				break;
			} else {
				duplicada = false;
			}
		}
		return duplicada;
	}

	private boolean revisaRangosSeriesDuplicados(RangoSerieNng RangoToFind) {
		boolean duplicada = false;
		for (RangoSerieNng rango: listaRangosSeries) {
			if (rango.getClaveServicio().getCodigo().compareTo(RangoToFind.getClaveServicio().getCodigo()) == 0 &&
					rango.getSna().compareTo(RangoToFind.getSna()) == 0 &&
					rango.getNumInicio().equalsIgnoreCase(RangoToFind.getNumInicio()) &&
					rango.getNumFinal().equalsIgnoreCase(RangoToFind.getNumFinal())) {
				duplicada = true;
				break;
			} else {
				duplicada = false;
			}
		}
		return duplicada;
	}
**/
	private boolean revisaNumeracionAsignadaDuplicados(NumeracionAsignadaNngBloque RangoToFind) {
		boolean duplicada = false;
		for (NumeracionAsignadaNngBloque rango: listaRangos) {
			if (rango.getClaveServicio().getCodigo().compareTo(RangoToFind.getClaveServicio().getCodigo()) == 0 &&
					rango.getSna().compareTo(RangoToFind.getSna()) == 0 &&
					rango.getInicioRango().equalsIgnoreCase(RangoToFind.getInicioRango()) &&
					rango.getFinRango().equalsIgnoreCase(RangoToFind.getFinRango())) {
				duplicada = true;
				break;
			}
			duplicada = false;
		}
		return duplicada;
	}

	private boolean revisaRangosAsignadosDuplicados(RangoSerieNng RangoToFind) {
		boolean duplicada = false;
		for (RangoSerieNng rango: listaRangosAsignados) {
			if (rango.getClaveServicio().getCodigo().compareTo(RangoToFind.getClaveServicio().getCodigo()) == 0 &&
					rango.getSna().compareTo(RangoToFind.getSna()) == 0 &&
					rango.getNumInicio().equalsIgnoreCase(RangoToFind.getNumInicio()) &&
					rango.getNumFinal().equalsIgnoreCase(RangoToFind.getNumFinal())) {
				duplicada = true;
				break;
			}
			duplicada = false;
		}
		return duplicada;
	}

	/**
	 * Edita una numeracion.
	 */

	public void editarNumeracion() {

		if (selectedNumeracionSolicitada.getNumeracionesAsignadas().isEmpty()) {
			if (validarNumeracionSolicitada()) {
				int index = solicitud.getNumeracionesSolicitadas().indexOf(selectedNumeracionSolicitada);
				solicitud.getNumeracionesSolicitadas().set(index, numeracionSolicitada);
				solicitud.getEstadoSolicitud().setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
				cargarTablasNumeracion();
				cargaDatosConsulta();
				// Limpiamos los campos de la numeracion
				limpiarNumeracionSolicitada();

				setTabHabilitado(true);
			}

		} else {
			MensajesBean.addErrorMsg(MSG_ID,
					"La numeración solicitada tiene rangos asociados. Por favor cancelelos antes de editarla");
		}

		// Si en la totalidad de los registros contenidos en la solicitud no cumple
		// con el porcentaje mínimo se debe habilitar botón
		habilitaBotonOficios = true;
	}

	private void cargaDatosConsulta() {
		if (!solicitud.getNumeracionesSolicitadas().isEmpty()) {
			cantidadSolicitada = numeracionSolicitada.getCantidadSolicitada().toString();
		}
	}

	/**
	 * Cancela una numeración solicitada.
	 * 
	 * @param numSol NumeracionSolicitada
	 */
	public void cancelarNumeracionSolicitada(NumeracionSolicitadaNngBloque numSol) {
		
		LOGGER.info(" CANCELAR NUMERACION SOLICITADA");
		try {
			if (numSol.getNumeracionesAsignadas().isEmpty()) {

				EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
				estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
				// Guardamos y actualizamos las tablas
				solicitud.setEstadoSolicitud(estadoSolicitud);
				// Eliminamos la numeracion solicita
				solicitud.removeNumeracionSolicitada(numSol);

				nngFacade.saveSolicitudAsignacionBloque(solicitud);

				// Limpiamos los campos de la numeracion
				limpiarNumeracionSolicitada();
				limpiaTablassSeries();
				setTabHabilitado(true);

			} else {
				MensajesBean.addErrorMsg(MSG_ID,
						"La numeración solicitada tiene rangos asociados. Por favor cancelelos antes de eliminarla",
						"");
			}

		} catch (@SuppressWarnings("unused") RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0015), "");

		} catch (Exception e) {
			LOGGER.error("Error inesperado: ",e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		} finally {
			// Se carga la solicitud para obtener los datos y comenzar a llenarla
			// solicitud = nngFacade.getSolicitudAsignacionBloqueEagerLoad(solicitud);

			habilitaDeshabilitaBotones(1);
			if (numeracionesSolicitadasModel.getRowCount() == 0) {
				
				limpiarNumeracionSolicitada();
				selectedNumeracionSolicitada = null;
				limpiaTablassSeries();
				//cargaTablasSeries();
				cargarTablasNumeracion();
			}

		}

	}

	private int findNumeracionInList(NumeracionSolicitadaNngBloque numeracionSolicitada) {

		int index = 0;
		for (NumeracionSolicitadaNngBloque numeracionSolicitadaNng: solicitud.getNumeracionesSolicitadas()) {

			if (numeracionSolicitadaNng.getId().compareTo(numeracionSolicitada.getId()) == 0) {
				return index;
			}
			index++;
		}

		return -1;
	}

	/**
	 * Carga las tablas de series .
	 */
	public void buscarRangos() {

		if (validaCantidadAsignar()) {
			cargaTablasSeries();
		}

	}

	public void cargaCombinacionesPosibles() {

		if (selectedNumeracionSolicitada.getCantidadAsignada() == null)
			selectedNumeracionSolicitada.setCantidadAsignada(BigDecimal.ZERO);

		propuesta = "";
		BigDecimal cantAsignar = new BigDecimal(cantidadAsignar);
		if (cantAsignar.compareTo(new BigDecimal(CANTIDAD_MAX)) < 0) {
			propuesta = "Busca una serie ocupada o usa una serie libre";
		} else {
			BigDecimal division[];
			division = cantAsignar.divideAndRemainder(new BigDecimal(CANTIDAD_MAX));
			if (division[1].compareTo(BigDecimal.ZERO) == 0) {
				if (division[0].compareTo(BigDecimal.ONE) == 0) {
					propuesta = "Usa " + division[0] + "serie disponible";
				} else {
					propuesta = "Usa " + division[0] + "series disponibles";
				}
			} else {

				if (division[0].compareTo(BigDecimal.ONE) == 0) {
					propuesta = "Usa " + division[0] + " serie disponible y " + division[1] +
							" numeraciones de series con asignación o todas de la tabla series disponibles";
				} else {
					propuesta = "Usa " + division[0] + " serie disponibles y " + division[1] +
							" numeraciones de series con asignación o todas de la tabla series disponibles";
				}
			}

		}
	}

	public void calculaNumeracionFinal() {
		
		if (numeracionInicial != null && !numeracionInicial.isEmpty()) {
			numeracionFinal = "";
			BigDecimal resultadoResiduo[];
			BigDecimal cantAsignar = new BigDecimal(cantidadAsignar);

			int numFinal = 0;
			if (cantAsignar.compareTo(new BigDecimal(CANTIDAD_MAX)) < 0) {
				numFinal = Integer.valueOf(numeracionInicial) + cantAsignar.intValue() - 1;
				if (numFinal > CANTIDAD_MAX) {
					MensajesBean.addErrorMsg(MSG_ID,
							"Se requiere de un número inicial menor, pulse en sugerencia pafra mayor facilidad", "");
					numeracionFinal = "";
				} else {
					numeracionFinal = numFinal + "";
				}
			} else {

				resultadoResiduo = cantAsignar.divideAndRemainder(new BigDecimal(CANTIDAD_MAX));
				numFinal = Integer.valueOf(numeracionInicial) + resultadoResiduo[1].intValue() - 1;
				if (numFinal > CANTIDAD_MAX) {
					MensajesBean.addErrorMsg(MSG_ID,
							"Se requiere de un número inicial menor, pulse en sugerencia pafra mayor facilidad", "");
					numeracionFinal = "";
				} else {
					numeracionFinal = numFinal + "";
				}
			}
			//Deshabilita sugerir y habilita seleccionar
			habilitaDeshabilitaBotones(7);
		} else {
			habilitaDeshabilitaBotones(6);
			numeracionFinal = "";
		}
	}

	/**
	 * Reinicia las tablas de series al reseleccionar una numeracion solicitada.
	 */
	@SuppressWarnings("unlikely-arg-type")
	public void selectNumeracionSolicitada() {

		LOGGER.info("Ya seleccionó el rango");
		listaRangosAsignados = new ArrayList < RangoSerieNng > ();
		cantidadAsignar = "";
		try {
			if (selectedNumeracionSolicitada == null || (serieLibreModel.getFiltros() != null && !serieLibreModel
					.getFiltros().getClave().equals(selectedNumeracionSolicitada.getClaveServicio().getCodigo()))) {
				serieLibreModel = new DetalleSerieAnalisisNngLazyModel();
				serieLibreModel.setFacadeServicios(nngFacade);
				serieLibreModel.setMultiSelectionManager(selectedSerieLibre);

				serieOcupadaModel = new DetalleSerieAnalisisNngLazyModel();
				serieOcupadaModel.setFacadeServicios(nngFacade);

				seriePstModel = new DetalleSerieAnalisisNngLazyModel();
				seriePstModel.setFacadeServicios(nngFacade);

				serieOtroPstModel = new DetalleSerieAnalisisNngLazyModel();
				serieOtroPstModel.setFacadeServicios(nngFacade);

				selectedSerieLibre = new MultiSelectionOnLazyModelManager < DetalleSerieAnalisisNng > ();
				serieLibreModel.setMultiSelectionManager(selectedSerieLibre);

				////// selectedSerieOcupada = null;
				selectedSeriePst = null;
				selectedSerieOtroPst = null;

				// Deshabilitamos la seleccion manual libre
				habilitaSeleccionManualLibre = false;
				habilitaSeleccionManualMismoPST = false;

			}

			editarNumeracion = true;

			numeracionSolicitada = selectedNumeracionSolicitada.clone();
			this.selectConcesionario();
			this.selectCodigoConcesionario();

			// numeracionSolicitada.getNumeracionesAsignadas().clear();

			numeracionSolicitada.setId(null);
			numeracionSolicitada.setValida(null);
			if (numeracionSolicitada.getSna() != null) {
				sna = numeracionSolicitada.getSnaAsString();
			}
			cantidadSolicitada = numeracionSolicitada.getCantidadSolicitada().toString();

			if (selectedNumeracionSolicitada.getValida() != null && !selectedNumeracionSolicitada.isValida()) {
				// Aunque la numeracion este validada mostramos las asignaciones conflictivas
				List < RangoSerieNng > listaRangosAux = new ArrayList < RangoSerieNng > ();
				listaRangosAux = nngFacade.validateRango(selectedNumeracionSolicitada.getClaveServicio().getCodigo(),
						selectedNumeracionSolicitada.getSna(), selectedNumeracionSolicitada.getNumeroInicial(),
						selectedNumeracionSolicitada.getNumeroFinal());

				for (RangoSerieNng rangoAux: listaRangosAux) {
					if (!listaRangos.contains(rangoAux)) {
						rangoAux = ordenaIdaIdoConcesionario(rangoAux);
					
						boolean duplicado = revisaRangosAsignadosDuplicados(rangoAux);
						if (!duplicado) {
							listaRangosAsignados.add(rangoAux);
						}
					}
				}
			}

			habilitaDeshabilitaBotones(2);
		} catch (CloneNotSupportedException e) {
			LOGGER.error("Error al seleccionar la numeracion solicitada: ", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		} finally {
	
			cargarTablasNumeracion();
		}
	}

	private RangoSerieNng ordenaIdaIdoConcesionario(RangoSerieNng rango) {
		try {

			if (rango.getSolicitud().getProveedorSolicitante().getTipoProveedor().getCdg().equalsIgnoreCase("Z")) {
				rango.getSolicitud().getProveedorSolicitante().setIdo(null);
			} else if (rango.getSolicitud().getProveedorSolicitante().getTipoProveedor().getCdg()
					.equalsIgnoreCase("C")) {
				rango.getSolicitud().getProveedorSolicitante().setIda(null);
				rango.getNumeracionSolicitadaB().setConcesionario(null);
			} else if (rango.getSolicitud().getProveedorSolicitante().getTipoProveedor().getCdg()
					.equalsIgnoreCase("A")) {
				rango.getSolicitud().getProveedorSolicitante().setIda(null);
			}
		} catch (Exception e) {
			LOGGER.error("Error al ordenaIdaIdoConcesionario",e);
		}
		return rango;
	}

	/**
	 * Accion al selecionar una serie libre.
	 */
	public void selectSerieLibre() {
		// selectedSerieOcupada = null;
		selectedSerieOtroPst = null;
		selectedSeriePst = null;
		habilitaDeshabilitaBotones(4);
	}

	/**
	 * Método invocado al seleccionar todas las filas de la tabla Series Libres
	 * mediante el checkbox de cabecera.
	 * 
	 * @param event ToggleSelectEvent
	 */
	public void seleccionPaginaSerieLibre(ToggleSelectEvent event) {

		try {
			// Actualizamos la selección múltiple en paginación
			int pagina = ((DataTable) event.getSource()).getPage();
			selectedSerieLibre.toggleSelecction(pagina, event.isSelected());

			// selectedSerieOcupada = null;
			selectedSerieOtroPst = null;
			selectedSeriePst = null;

			// Habilitamos la seleccion manual libre si hay series seleccionadas
			habilitaSeleccionManualLibre = !selectedSerieLibre.getSeleccionTabla().isEmpty();
			habilitaDeshabilitaBotones(4);
		} catch (Exception e) {
			LOGGER.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		}
	}

	/**
	 * Método invocado al seleccionar una fila de la tabla de Series Libres.
	 * 
	 * @param event SelectEvent
	 */
	public void seleccionSerieLibre(SelectEvent event) {
		try {
			// Actualizamos la selección múltiple en paginación
			DetalleSerieAnalisisNng serieLibre = (DetalleSerieAnalisisNng) event.getObject();
			int pagina = ((DataTable) event.getSource()).getPage();
			selectedSerieLibre.updateSelection(serieLibre, pagina, true);

			// selectedSerieOcupada = null;
			selectedSerieOtroPst = null;
			selectedSeriePst = null;

			// Habilitamos la seleccion manual libre si hay series seleccionadas y deshabilitamos selección aleatoria
			habilitaSeleccionManualLibre = !selectedSerieLibre.getSeleccionTabla().isEmpty();
			habilitaDeshabilitaBotones(4);

		} catch (Exception e) {
			LOGGER.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		}
	}

	/**
	 * Método invocado al deseleccionar una fila de la tabla de Series Libres.
	 * 
	 * @param event SelectEvent
	 */
	public void deSeleccionSerieLibre(UnselectEvent event) {
		try {
			// Actualizamos la selección múltiple en paginación
			DetalleSerieAnalisisNng serieLibre = (DetalleSerieAnalisisNng) event.getObject();
			int pagina = ((DataTable) event.getSource()).getPage();
			selectedSerieLibre.updateSelection(serieLibre, pagina, false);

			// selectedSerieOcupada = null;
			selectedSerieOtroPst = null;
			selectedSeriePst = null;

			// Habilitamos la seleccion manual libre si hay series seleccionadas
			habilitaSeleccionManualLibre = !selectedSerieLibre.getSeleccionTabla().isEmpty();
			//si no hay ninguna selección, habilita la aleatoria, si hay selección, solo habilita la manual
			if (selectedSerieLibre.getSeleccionTabla().isEmpty()) {
				habilitaDeshabilitaBotones(3);
			} else {
				habilitaDeshabilitaBotones(4);
			}

		} catch (Exception e) {
			LOGGER.error("Error al quitar la selección de series disponibles", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		}
	}

	/**
	 * Resetea la informacion del modal de claves de servicio.
	 */
	public void reset() {

		// Limpiamos los campos de la numeracion
		limpiarNumeracionSolicitada();
		claveServicioBean.resetValues();
		listaClavesServicio = nngFacade.findAllClaveServicioActivas();

	}

	/**
	 * Seleccion manual de series libres para asignar rangos.
	 */
	public void seleccionManualLibre() {
		try {

			if (Integer.parseInt(cantidadAsignar) > (selectedNumeracionSolicitada.getCantidadSolicitada().intValue() -
					selectedNumeracionSolicitada.getCantidadAsignada().intValue())) {
				MensajesBean.addErrorMsg(MSG_ID, "No se puede realizar otra selección aleatoria hasta que elimine alguno de los rangos de la tabla 'Series seleccionadas para asignacion'", "");
			} else {

				if (listaRangosSeries != null) {
					listaRangosSeries.clear();
				}

				if (validaCantidadAsignar()) {
					/*Se verifica que no haya seleccionado  series libres de mas*/
					Integer cantAsig = new Integer(cantidadAsignar);
					Integer disponibles = new Integer(0);
					//obtiene suma de disponibles
					int i = 0;
					for (DetalleSerieAnalisisNng detalle: selectedSerieLibre.getSeleccionTabla()) {
						disponibles = disponibles + detalle.getDisponible();
						i++;
					}
					//obtenemos el modulo y el resultado
					int restante = disponibles % cantAsig;
					int resultado = disponibles / cantAsig;
					if ((restante == 0 && resultado == 1) || (resultado == 1 && restante < cantAsig) || (i == 1)) {
						List < SerieNng > listaSeries = new ArrayList < SerieNng > ();
						for (DetalleSerieAnalisisNng detalle: selectedSerieLibre.getRegistrosSeleccionados()) {
							listaSeries.add(detalle.getSerie());
						}
						creaRangos(listaSeries);
						setTabHabilitado(true);
						//Deshabilitar botones aleatorios si hay rangos para asignacion
						habilitaDeshabilitaBotones(4);
						habilitaDeshabilitaBotones(8);
					} else {
						MensajesBean.addErrorMsg(MSG_ID, "Se seleccionaron manualmente más series de las necesarias", "");
					}
				}
			}
		} catch (Exception e) {
			LOGGER.error("Error al seleccionar la tabla de series disponibles de forma manual: ", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		}
	}

	/**
	 * Selecciona alearotariamente series libres consecutivas a las que asignar
	 * rango.
	 */
	public void seleccionAleatoriaLibre() {

		try {

			if (Integer.parseInt(cantidadAsignar) > (selectedNumeracionSolicitada.getCantidadSolicitada().intValue() -
					selectedNumeracionSolicitada.getCantidadAsignada().intValue())) {
				MensajesBean.addErrorMsg(MSG_ID, "No se puede realizar otra selección aleatoria hasta que elimine alguno de los rangos de la tabla 'Series seleccionadas para asignacion'", "");
			} else {
				// Limpia la tabla de detalle
				listaRangos.clear();
				if (validaCantidadAsignar()) {
					// Calculamos el numero de series a obtener aleatoriamente
					int n = (Integer.parseInt(cantidadAsignar) / CANTIDAD_MAX);
					if ((Integer.parseInt(cantidadAsignar) % CANTIDAD_MAX) > 0) {
						n++;
					}

					List < SerieNng > listaSeries = new ArrayList < SerieNng > ();
					listaSeries = nngFacade
							.findRandomSeriesLibreByClaveServicio(selectedNumeracionSolicitada.getClaveServicio(), n);

					creaRangos(listaSeries);

					setTabHabilitado(true);
					habilitaDeshabilitaBotones(3);
					habilitaDeshabilitaBotones(8);
				}
			}
		} catch (Exception e) {
			LOGGER.error("Error inesperado: ",e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		}

	}

	/**
	 * Carga el detalle de una serie ocupada al seleccionarla.
	 */
	public void selectSerieOtroPst() {
		listaRangosSeries = null;
		FiltroBusquedaRangos filtro = new FiltroBusquedaRangos();
		filtro.setClaveServicio(selectedSerieOtroPst.getSerie().getClaveServicio().getCodigo());
		filtro.setIdSna(selectedSerieOtroPst.getSerie().getId().getSna());
		filtro.setOrdernarPor("numInicio", FiltroBusquedaRangos.ORDEN_ASC);
		listaRangosSeries = nngFacade.findAllRangos(filtro);

		selectedSerieLibre = new MultiSelectionOnLazyModelManager < DetalleSerieAnalisisNng > ();
		serieLibreModel.setMultiSelectionManager(selectedSerieLibre);

		// Deshabilitamos la seleccion manual libre
		habilitaSeleccionManualLibre = false;

		// Se deselecciona la tabla mismo PST

		selectedSeriePst = null;

		//deshabilita botones de serie libres
		habilitaDeshabilitaBotones(5);
		habilitaDeshabilitaBotones(8);
		botonSugerir = true;
	}

	/**
	 * Carga el detalle de una serie ocupada al seleccionarla.
	 */
	public void selectSerieMismoPst() {
		listaRangosSeries = null;
		FiltroBusquedaRangos filtro = new FiltroBusquedaRangos();
		filtro.setClaveServicio(selectedSeriePst.getSerie().getClaveServicio().getCodigo());
		filtro.setIdSna(selectedSeriePst.getSerie().getId().getSna());
		filtro.setOrdernarPor("numInicio", FiltroBusquedaRangos.ORDEN_ASC);
		listaRangosSeries = nngFacade.findAllRangos(filtro);

		selectedSerieLibre = new MultiSelectionOnLazyModelManager < DetalleSerieAnalisisNng > ();
		serieLibreModel.setMultiSelectionManager(selectedSerieLibre);

		// Deshabilitamos la seleccion manual libre
		habilitaSeleccionManualLibre = false;
		// Se deselecciona la tabla otro PST

		selectedSerieOtroPst = null;
		//habilita sugerir
		botonSugerir = true;
		habilitaDeshabilitaBotones(5);
		habilitaDeshabilitaBotones(8);
	}

	/**
	 * Método provisional que permite agregar el código del PST al rango que se va a
	 * guardar
	 */
	private void generaCodigoPst() {
		List < CatalogoCodigosPst > listaCodigos;
		if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equalsIgnoreCase(TipoProveedor.COMERCIALIZADORA)) {
			 listaCodigos = nngFacade.getListaIdasAgrupada(solicitud.getProveedorSolicitante());
		}else {
			 listaCodigos = nngFacade.getListaIdosAgrupada(solicitud.getProveedorSolicitante());
		}
		
		if (listaCodigos.size()==0) {
			LOGGER.error("ALGO ANDA MUY MAL!!!!!!! la lista de códigos para el proveedor está vacía");
		}else {
			for (CatalogoCodigosPst codigo: listaCodigos) {
					if ((solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equalsIgnoreCase(TipoProveedor.COMERCIALIZADORA)) && (codigo.getTipoCodigo().getId().intValue() == CatalogoTipoCodigo.IDA_ID)) {
						codigoRangos = codigo;
						break;
					}else if ((!solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equalsIgnoreCase(TipoProveedor.COMERCIALIZADORA)) && (codigo.getTipoCodigo().getId().intValue() == CatalogoTipoCodigo.IDO_ID)) {
						codigoRangos = codigo;
						break;
					}
				
			}
			LOGGER.info("El código del proveedor que se va a utilizar es id:"+codigoRangos.getId()+" valor:"+codigoRangos.getCodigo());
		}
	}

	private void updateReferenceSolicitud(){
		if (!solicitud.getNumeracionesSolicitadas().isEmpty()){
			for (NumeracionSolicitadaNngBloque numeracion: solicitud.getNumeracionesSolicitadas()){
				numeracion.setSolicitudAsignacion(solicitud);
			}
		}
	}

	/**
	 * Selecciona una serie aleatoriamente con capacidad suficiente para asignar un
	 * rango por una cantidad de numeraciones.
	 */
	public void seleccionAleatoriaOcupado() {

		try {
			if (Integer.parseInt(cantidadAsignar) > (selectedNumeracionSolicitada.getCantidadSolicitada().intValue() -
					selectedNumeracionSolicitada.getCantidadAsignada().intValue())) {
				MensajesBean.addErrorMsg(MSG_ID, "No se puede realizar otra selección aleatoria hasta que elimine alguno de los rangos de la tabla 'Series seleccionadas para asignacion'", "");
			} else {
				listaRangos.clear();
				if (validaCantidadAsignar()) {
					RangoSerieNng rango = nngFacade.getRandomRangoByClaveServicio(
							selectedNumeracionSolicitada.getClaveServicio(), Integer.parseInt(cantidadAsignar));

					if (rango != null && Integer.parseInt(cantidadAsignar) <= CANTIDAD_MAX) {

						updateReferenceSolicitud();
						// Es necesario guardar la numeracion solicitada para generar su id
						solicitud = nngFacade.saveSolicitudAsignacionBloque(solicitud);
						numeracionesSolicitadasModel = new NumeracionSeleccionadaNngBloqueModel(
								solicitud.getNumeracionesSolicitadas());
						NumeracionSolicitadaNngBloque numeracionSolicitada = numeracionesSolicitadasModel
								.getRowData((String) numeracionesSolicitadasModel.getRowKey(selectedNumeracionSolicitada));
						BigDecimal cantidadAsignada = selectedNumeracionSolicitada.getCantidadAsignada();
						int numSolIndex = 0;
						numSolIndex = solicitud.getNumeracionesSolicitadas().indexOf(numeracionSolicitada);
						if (numSolIndex < 0) {
							numSolIndex = 0;
						}
						selectedNumeracionSolicitada
						.setCantidadAsignada(cantidadAsignada.add(new BigDecimal(cantidadAsignar)));
						solicitud.getNumeracionesSolicitadas().get(numSolIndex)
						.setCantidadAsignada(cantidadAsignada.add(new BigDecimal(cantidadAsignar)));

						// Creamos el rango en estado Pendiente
						RangoSerieNng rangoConsecutivo = new RangoSerieNng();
						// Seteamos el id del rango y estado
						rangoConsecutivo.setId(new RangoSerieNngPK());
						rangoConsecutivo.getId().setIdClaveServicio(rango.getId().getIdClaveServicio());
						rangoConsecutivo.getId().setSna(rango.getId().getSna());
						rangoConsecutivo.setEstatus(pendiente);

						rangoConsecutivo.setSerie(rango.getSerie());
						// Seteamos los datos de la numeracion solicitada seleccionada
						rangoConsecutivo.setNumeracionSolicitadaB(solicitud.getNumeracionesSolicitadas().get(numSolIndex));
						rangoConsecutivo.setAbc(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getAbc());
						rangoConsecutivo
						.setArrendatario(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getArrendatario());
						rangoConsecutivo.setConcesionario(
								solicitud.getNumeracionesSolicitadas().get(numSolIndex).getConcesionario());
						rangoConsecutivo.setAsignatario(solicitud.getNumeracionesSolicitadas().get(numSolIndex)
								.getSolicitudAsignacion().getProveedorSolicitante());
						rangoConsecutivo.setBcd(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getBcd());
						rangoConsecutivo.setClaveServicio(
								solicitud.getNumeracionesSolicitadas().get(numSolIndex).getClaveServicio());
						// Se valida que no se encuenyre ocupado el rango obtenido de modo aleatorio

						rangoConsecutivo.setNumInicio(String.format("%04d", rango.getNumFinalAsInt() + 1));

						rangoConsecutivo.setNumFinal(
								String.format("%04d", rango.getNumFinalAsInt() + Integer.parseInt(cantidadAsignar)));
						rangoConsecutivo.setIdCodigo(codigoRangos);

						// Creamos la numeracion asignada y la asociamos a la solicitada
						NumeracionAsignadaNngBloque numeracionAsignada = new NumeracionAsignadaNngBloque(rangoConsecutivo);
						solicitud.getNumeracionesSolicitadas().get(numSolIndex).addNumeracionAsignada(numeracionAsignada);
						listaRangos.add(numeracionAsignada);

						solicitud.addRangoNng(rangoConsecutivo);
						solicitud.getEstadoSolicitud().setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
						// Salvamos la solicitud
						solicitud = nngFacade.saveSolicitudAsignacionBloque(solicitud);

						setTabHabilitado(true);
						habilitaDeshabilitaBotones(8);
					} else {
						MensajesBean.addErrorMsg(MSG_ID, "No hay rangos disponibles para la cantidad solicitada.", "");
					}
				}
			}
		} catch (NumberFormatException ne) {
			LOGGER.error("error en la seleccion aleatoria ocupada", ne);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		} catch (RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0015), "");
			LOGGER.error("error en la seleccion aleatoria ocupada", rme);
		} catch (Exception e) {
			LOGGER.error("error en la seleccion aleatoria ocupada", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		} finally {
		
			cargarTablasNumeracion();
			cargaTablasSeries();
	
		}
	}

	/**
	 * Guarda los cambios realizados hasta el momento en el trámite.
	 * 
	 * @return 'True' si se ha podido guardar correctamente.
	 */
	private boolean guardarCambios() {
		try {
			solicitud = nngFacade.saveSolicitudAsignacionBloque(solicitud);

			// Actualizamos la nueva instancia en el Wizard padre.
			getWizard().setSolicitud(solicitud);

			return true;

		} catch (RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0015), "");
			return false;
		} catch (Exception e) {
			LOGGER.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
			return false;
		} finally {
			// solicitud = nngFacade.getSolicitudAsignacionBloqueEagerLoad(solicitud);
			cargarTablasNumeracion();
		}
	}

	/**
	 * Método invocado al pulsar sobre el botón 'Guardar'.
	 */
	public void guardarCambiosManual() {
		//Revisa que los rangos seleccionados no estén ocupados por otro PST o asignados ya al mismo
		if (validaAsignacion())
			// Guardamos los cambios realizados en la solicitud.
			if (this.guardarCambios()) {
				// Mensaje de información al usuario.
				StringBuffer sBuf = new StringBuffer();
				sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.guardar")).append(" ");
				sBuf.append(solicitud.getId());
				MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
			}
	}

	private boolean validaAsignacion() {

		boolean validado = false;
		try {
			int rangoOcupado = 0;
			for (NumeracionAsignadaNngBloque rango: listaRangos) {
				List < RangoSerieNng > rangosAsignados = nngFacade.validateRango(rango.getClaveServicio().getCodigo(), rango.getSna(), rango.getInicioRango(), rango.getFinRango());
				if (rangosAsignados.size() != 0) {
					rangoOcupado++;
				}
			}
			if (rangoOcupado > 0) {
				validado = false;
				MensajesBean.addInfoMsg(MSG_ID, "Alguno de los rangos de serie que intenta agregar, ya fueron asignados, favor de intentar con otros rangos", "");
			} else {
				validado = true;
			}
		} catch (Exception ex) {
			LOGGER.error("Error al validar si ya existían las rango para evita duplicidad", ex);
			MensajesBean.addInfoMsg(MSG_ID, "Hubo un problema aal verificar la duplicidad, favor de salir y entrar nuevamente del módulo", "");
		}
		return validado;
	}

	/**
	 * Selecciona el rango con la numeracion inicial y final introducidas.
	 */
	public void seleccionarRango() {

		if (numeracionInicial == null) {
			MensajesBean.addErrorMsg(MSG_ID, "Ingrese un valor en Numeración a asignar", "");

		} else if (!StringUtils.isNumeric(numeracionInicial)) {
			MensajesBean.addErrorMsg(MSG_ID, "Numeración a asignar invalida", "");
		} else if (Integer.parseInt(numeracionInicial) < 1) {
			MensajesBean.addErrorMsg(MSG_ID, "Numeración a asignar invalida", "");
		} else if (validarNumeracionInicial()) {
			try {
				// Es necesario guardar la numeracion solicitada para generar su id
				updateReferenceSolicitud();

				solicitud = nngFacade.saveSolicitudAsignacionBloque(solicitud);
				numeracionesSolicitadasModel = new NumeracionSeleccionadaNngBloqueModel(
						solicitud.getNumeracionesSolicitadas());
				NumeracionSolicitadaNngBloque numeracionSolicitada = numeracionesSolicitadasModel
						.getRowData((String) numeracionesSolicitadasModel.getRowKey(selectedNumeracionSolicitada));
				BigDecimal cantidadAsignada = selectedNumeracionSolicitada.getCantidadAsignada();
				int numSolIndex = solicitud.getNumeracionesSolicitadas().indexOf(numeracionSolicitada);

				if (numSolIndex < 0)
					numSolIndex = 0;

				selectedNumeracionSolicitada.setCantidadAsignada(cantidadAsignada.add(new BigDecimal(cantidadAsignar)));
				solicitud.getNumeracionesSolicitadas().get(numSolIndex)
				.setCantidadAsignada(cantidadAsignada.add(new BigDecimal(cantidadAsignar)));

				RangoSerieNng rango = new RangoSerieNng();
				// Seteamos el id del rango y estado
				rango.setId(new RangoSerieNngPK());

				// Identificamos si seleccionó Mismo PST u Otro PST
				// Obtenemos los datos de la serie seleccionada

				if (selectedSerieOtroPst != null) {
					rango.getId().setIdClaveServicio(selectedSerieOtroPst.getSerie().getId().getIdClaveServicio());
					rango.getId().setSna(selectedSerieOtroPst.getSerie().getId().getSna());
					rango.setEstatus(pendiente);
					rango.setSerie(selectedSerieOtroPst.getSerie());
				} else if (selectedSeriePst != null) {
					rango.getId().setIdClaveServicio(selectedSeriePst.getSerie().getId().getIdClaveServicio());
					rango.getId().setSna(selectedSeriePst.getSerie().getId().getSna());
					rango.setEstatus(pendiente);
					rango.setSerie(selectedSeriePst.getSerie());
				}
				/*
				 * rango.getId().setIdClaveServicio(selectedSerieOcupada.getSerie().getId().
				 * getIdClaveServicio());
				 * rango.getId().setSna(selectedSerieOcupada.getSerie().getId().getSna());
				 * rango.setEstatus(pendiente); rango.setSerie(selectedSerieOcupada.getSerie());
				 */

				// Seteamos los datos de la numeracion solicitada seleccionada
				rango.setNumeracionSolicitadaB(solicitud.getNumeracionesSolicitadas().get(numSolIndex));
				rango.setAbc(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getAbc());
				rango.setArrendatario(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getArrendatario());
				rango.setConcesionario(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getConcesionario());
				rango.setAsignatario(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getSolicitudAsignacion()
						.getProveedorSolicitante());

				rango.setBcd(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getBcd());
				rango.setClaveServicio(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getClaveServicio());
				rango.setNumInicio(String.format("%04d", Integer.parseInt(numeracionInicial)));

				rango.setNumFinal(String.format("%04d",
						Integer.parseInt(numeracionInicial) + Integer.parseInt(cantidadAsignar) - 1));
				rango.setIdCodigo(codigoRangos);

				// Creamos la numeracion asignada y la asociamos a la solicitada
				NumeracionAsignadaNngBloque numeracionAsignada = new NumeracionAsignadaNngBloque(rango);
				solicitud.getNumeracionesSolicitadas().get(numSolIndex).addNumeracionAsignada(numeracionAsignada);
				listaRangos.add(numeracionAsignada);

				solicitud.addRangoNng(rango);
				solicitud.getEstadoSolicitud().setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
				// Salvamos la solicitud
				solicitud = nngFacade.saveSolicitudAsignacionBloque(solicitud);

				setTabHabilitado(true);
				habilitaDeshabilitaBotones(8);

			} catch (RegistroModificadoException rme) {
				LOGGER.error("Error al seleccionar rango",rme);
				MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0015), "");

			} catch (Exception e) {
				LOGGER.error("Error al seleccionar rango",e);
				MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
			} finally {
				// Se carga nuevamente la solicitud
				// solicitud = nngFacade.getSolicitudAsignacionBloqueEagerLoad(solicitud);
				// Recargamos las tablas.
				cargarTablasNumeracion();
				cargaTablasSeries();
			}
		}
	}

	private List < SugerenciaNumeracion > obtieneTodosRangos() {

		List < SugerenciaNumeracion > rangosMiles = new ArrayList < SugerenciaNumeracion > ();
		int totalNumeracion = 10000;
		int cantidadSolicitada = numeracionSolicitada.getCantidadSolicitada().intValue();
		int numeroSeries = totalNumeracion / cantidadSolicitada;

		for (int i = 0; i < numeroSeries; i++) {
			SugerenciaNumeracion rango = new SugerenciaNumeracion();
			rango.setNumInicialStr(String.format("%04d", new BigDecimal(i * cantidadSolicitada).intValue()));
			rango.setNumInicial(new BigDecimal(i * cantidadSolicitada));
			rango.setNumFinal(new BigDecimal(((i+1) * cantidadSolicitada) - 1));
			rango.setIdCodigo(codigoRangos);
			rango.setEstado("D");
			rangosMiles.add(rango);
		}
		return rangosMiles;
	}

	/**
	 * Crear una lista de sugerencias de rangos.
	 */
	public void sugerirRango() {

		List < SugerenciaNumeracion > rangosMiles = new ArrayList < SugerenciaNumeracion > ();
		sugerenciaNumeracionList = new ArrayList < SugerenciaNumeracion > ();
		
		try {
			// Lista de todos los rangos de miles posibles
			rangosMiles = obtieneTodosRangos();
			// Clasifica rangos de miles ocupados y rangos disponibles
			for (int y = 0; y < listaRangosSeries.size(); y++) {
				for (int j = 0; j < rangosMiles.size(); j++) {

					if ((listaRangosSeries.get(y).getNumInicioAsInt() >= rangosMiles.get(j).getNumInicial().intValue()) &&
							(listaRangosSeries.get(y).getNumInicioAsInt() <= rangosMiles.get(j).getNumFinal()
							.intValue())) {

						rangosMiles.get(j).setEstado("N");
					}

					if ((listaRangosSeries.get(y).getNumFinalAsInt() >= rangosMiles.get(j).getNumInicial().intValue()) &&
							(listaRangosSeries.get(y).getNumFinalAsInt() <= rangosMiles.get(j).getNumFinal()
							.intValue())) {

						rangosMiles.get(j).setEstado("N");
					}
				}
			}
			for (int j = 0; j < rangosMiles.size(); j++) {

				if (rangosMiles.get(j).getEstado().equalsIgnoreCase("D")) {
					SugerenciaNumeracion sugerencia = new SugerenciaNumeracion();
					sugerencia.setNumInicial(rangosMiles.get(j).getNumInicial());
					sugerencia.setNumFinal(rangosMiles.get(j).getNumFinal());
					sugerencia.setIdCodigo(codigoRangos);
					sugerencia.setNumInicialStr(acompletaCeros(sugerencia.getNumInicial()));
					sugerencia.setNumFinalStr(acompletaCeros(sugerencia.getNumFinal()));
					sugerenciaNumeracionList.add(sugerencia);
				}
			}

		} catch (Exception e) {
			LOGGER.error("Error al sugerir el rango", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		}

	}

	private String acompletaCeros(BigDecimal numero) {

		String numConCeros = numero.toString();
		if (numConCeros.length() < 4) {
			switch (numConCeros.length()) {
			case 1:
				numConCeros = "000" + numConCeros;
				break;
			case 2:
				numConCeros = "00" + numConCeros;
				break;
			case 3:
				numConCeros = "0" + numConCeros;
				break;
			default:
				break;
			}
		}
		return numConCeros;
	}

	/**
	 * Cancela un rango.
	 * 
	 * @param rango RangoSerieNng
	 */
	public void cancelarRango(NumeracionAsignadaNngBloque numeracionAsignada) {
		LOGGER.info("Entra a cancelar la numeración asignada");

		try {
			
			//private List<NumeracionAsignadaNngBloque> listaRangos;
			//numeracionAsignada.getId();
			// Recalculamos la cantidad asignada de la numeracion solicitada.
			int numSolIndex = findNumeracionInList(numeracionAsignada.getNumeracionSolicitada());
			// solicitud.getNumeracionesSolicitadas().indexOf(numeracionAsignada.getNumeracionSolicitada());

			// Comprobamos que la numeracion tiene un rango correspondiente o si la
			// numeracion esta libre
			StringBuffer sbAviso = new StringBuffer();
			RangoSerieNng rango = nngFacade.getRangoSerie(numeracionAsignada.getClaveServicio().getCodigo(),
					numeracionAsignada.getSna(), numeracionAsignada.getInicioRango(),
					solicitud.getProveedorSolicitante());
			boolean rangoOk = false;
			if (rango != null && solicitud.getId().compareTo(rango.getSolicitud().getId()) == 0) {
				listaRangos.remove(numeracionAsignada);
				NumeracionSolicitadaNngBloque numSol = solicitud.getNumeracionesSolicitadas().get(numSolIndex);
				numSol.removeNumeracionAsignada(numeracionAsignada);

				rangoOk = true;
			} else if (rango == null && nngFacade.validateRango(numeracionAsignada.getClaveServicio().getCodigo(),
					numeracionAsignada.getSna(), numeracionAsignada.getInicioRango(), numeracionAsignada.getFinRango())
					.isEmpty()) {
				// Si la numeracion esta libre tambien es correcta
				listaRangos.remove(numeracionAsignada);
				NumeracionSolicitadaNngBloque numSol = solicitud.getNumeracionesSolicitadas().get(numSolIndex);
				numSol.removeNumeracionAsignada(numeracionAsignada);
				rangoOk = true;
			} else {
				// Si la numeracion no es correcta avisamos
				sbAviso.append("numeración no correcta");
				sbAviso.append(" Clave de Servicio: ").append(numeracionAsignada.getClaveServicio().getCodigo());
				sbAviso.append(", SNA: ").append(numeracionAsignada.getSna());
				sbAviso.append(", Inicio: ").append(numeracionAsignada.getInicioRango());
				sbAviso.append(", Final: ").append(numeracionAsignada.getFinRango());
				rangoOk = false;

			}

			// Si el rango se puede eliminar modificamos la numeracion solicitada asociada a
			// el.
			if (rangoOk) {
				BigDecimal cantidadAsignada = solicitud.getNumeracionesSolicitadas().get(numSolIndex)
						.getCantidadAsignada();
				solicitud.getNumeracionesSolicitadas().get(numSolIndex).setCantidadAsignada(
						new BigDecimal(cantidadAsignada.intValue() - (numeracionAsignada.getFinRangoAsInt() -
								numeracionAsignada.getInicioRangoAsInt() + 1)));
				solicitud.getNumeracionesSolicitadas().get(numSolIndex).setValida(null);
				solicitud.getNumeracionesSolicitadas().get(numSolIndex).removeNumeracionAsignada(numeracionAsignada);
				EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
				estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);

				if (rango != null) {
					// Eliminamos el rango de la BD.
					solicitud.removeRango(rango);
					nngFacade.removeRango(rango);
				}
				// Guardamos la solicitud
				solicitud.setEstadoSolicitud(estadoSolicitud);
				solicitud = nngFacade.saveSolicitudAsignacionBloque(solicitud);
				setTabHabilitado(true);
				habilitaDeshabilitaBotones(8);
				habilitaDeshabilitaBotones(2);
				selectedSerieOtroPst = null;
				selectedSeriePst = null;
				selectedSerieLibre = null;
				habilitaDeshabilitaBotones(3);

			} else {
				MensajesBean.addErrorMsg(MSG_ID,
						"Las siguiente numeración ha sido cedida o redistribuida y no se puede cancelar:" +
								sbAviso.toString());
			}
			// revisa si hay datos en las tablas de series para habilitar los botones

			
		} catch (RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0015), "");

		} catch (Exception e) {
			LOGGER.error("Error al cancelar el rango", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		} finally {
			// solicitud = nngFacade.getSolicitudAsignacionBloqueEagerLoad(solicitud);
			// Recargamos las tablas.
			cargarTablasNumeracion();
			cargaTablasSeries();
		}

	}

	/**
	 * Accion al seleccionar un rango sugerido.
	 * 
	 * @param event seleccion
	 */
	public void sugerenciaOnRowSelect(SelectEvent event) {

		// Añadimos la sugerencia a la tabla de rangos seleccionados
		sugerenciaNumeracionSelect = (SugerenciaNumeracion) event.getObject();

		try {
			// Es necesario guardar la numeracion solicitada para generar su id
			updateReferenceSolicitud();

			solicitud = nngFacade.saveSolicitudAsignacionBloque(solicitud);

			numeracionesSolicitadasModel = new NumeracionSeleccionadaNngBloqueModel(
					solicitud.getNumeracionesSolicitadas());
			BigDecimal cantidadAsignada = selectedNumeracionSolicitada.getCantidadAsignada();

			for (NumeracionSolicitadaNngBloque numeracion: solicitud.getNumeracionesSolicitadas()){
				if (numeracion.getClaveServicio().getCodigo().equals(selectedNumeracionSolicitada.getClaveServicio().getCodigo())
				&& numeracion.getCantidadSolicitada().equals(selectedNumeracionSolicitada.getCantidadSolicitada())){
					numeracion.setCantidadAsignada(cantidadAsignada.add(new BigDecimal(cantidadAsignar)));
					break;
				}
			}

			RangoSerieNng rango = new RangoSerieNng();

			// Seteamos el id del rango y estado

			if (selectedSerieOtroPst != null) {
				rango.setId(new RangoSerieNngPK());
				rango.getId().setIdClaveServicio(selectedSerieOtroPst.getSerie().getId().getIdClaveServicio());
				rango.getId().setSna(selectedSerieOtroPst.getSerie().getId().getSna());
				rango.setEstatus(pendiente);
				rango.setSerie(selectedSerieOtroPst.getSerie());

			} else if (selectedSeriePst != null) {
				rango.setId(new RangoSerieNngPK());
				rango.getId().setIdClaveServicio(selectedSeriePst.getSerie().getId().getIdClaveServicio());
				rango.getId().setSna(selectedSeriePst.getSerie().getId().getSna());
				rango.setEstatus(pendiente);
				rango.setSerie(selectedSeriePst.getSerie());
			}

			// Seteamos los datos de la numeracion solicitada seleccionada
			rango.setNumeracionSolicitadaB(selectedNumeracionSolicitada);
			rango.setAbc(selectedNumeracionSolicitada.getAbc());
			rango.setArrendatario(selectedNumeracionSolicitada.getArrendatario());
			rango.setConcesionario(selectedNumeracionSolicitada.getConcesionario());
			rango.setAsignatario(selectedNumeracionSolicitada.getSolicitudAsignacion()
					.getProveedorSolicitante());
			rango.setBcd(selectedNumeracionSolicitada.getBcd());
			rango.setClaveServicio(selectedNumeracionSolicitada.getClaveServicio());
			rango.setNumInicio(String.format("%04d", sugerenciaNumeracionSelect.getNumInicial().intValue()));
			rango.setNumFinal(String.format("%04d", sugerenciaNumeracionSelect.getNumFinal().intValue()));
			rango.setIdCodigo(codigoRangos);
			// Creamos la numeracion asignada y la asociamos a la solicitada
			NumeracionAsignadaNngBloque numeracionAsignada = new NumeracionAsignadaNngBloque(rango);
			for (NumeracionSolicitadaNngBloque numeracion: solicitud.getNumeracionesSolicitadas()){
				if (numeracion.getClaveServicio().getCodigo().equals(selectedNumeracionSolicitada.getClaveServicio().getCodigo())
						&& numeracion.getCantidadSolicitada().equals(selectedNumeracionSolicitada.getCantidadSolicitada())){
					numeracion.addNumeracionAsignada(numeracionAsignada);
					break;
				}
			}

			listaRangos.add(numeracionAsignada);

			solicitud.addRangoNng(rango);
			solicitud.getEstadoSolicitud().setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
			// Salvamos y recargamos las tablas.
			solicitud = nngFacade.saveSolicitudAsignacionBloque(solicitud);

			setTabHabilitado(true);
			habilitaDeshabilitaBotones(8);

		} catch (RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0015), "");
		} catch (Exception e) {
			LOGGER.error("Error al seleccionar una sugerencia", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		} finally {
			// solicitud = nngFacade.getSolicitudAsignacionBloqueEagerLoad(solicitud);
			// Recargamos las tablas.
			cargarTablasNumeracion();
			cargaTablasSeries();
		}

	}

	/**
	 * Valida si la numeracion seleccionada se puede elegir.
	 * 
	 * @return boolean
	 * @throws Exception error
	 */
	private boolean validarNumeracionInicial() {
		boolean valida = false;

		try {

			if (Integer.parseInt(numeracionInicial) + Integer.parseInt(cantidadAsignar) - 1 > 9999) {
				valida = false;
			} else if (listaRangosSeries.isEmpty()) {
				valida = true;
			} else if (Integer.parseInt(numeracionInicial) + Integer.parseInt(cantidadAsignar) - 1 < listaRangosSeries
					.get(0).getNumInicioAsInt()) {
				valida = true;
			} else if (Integer.parseInt(numeracionInicial) > listaRangosSeries.get(listaRangosSeries.size() - 1)
					.getNumFinalAsInt()) {
				valida = true;
			} else {

				for (int i = 0; i < listaRangosSeries.size() - 1; i++) {
					if (Integer.parseInt(numeracionInicial) > listaRangosSeries.get(i).getNumFinalAsInt() &&
							Integer.parseInt(numeracionInicial) + Integer.parseInt(cantidadAsignar) -
							1 < listaRangosSeries.get(i + 1).getNumInicioAsInt()) {
						valida = true;
						break;
					}

				}
			}
			if (!valida) {
				MensajesBean.addErrorMsg(MSG_ID, "No es posible seleccionar el rango, no es un rango válido o puede que ya esté ocupado", "");
			}
		} catch (Exception e) {
			LOGGER.error("Error inesperado: ",e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
		return valida;
	}

	/**
	 * Valida la cantidad a asignar.
	 * 
	 * @return boolean
	 */
	private boolean validaCantidadAsignar() {
		try {
			if (selectedNumeracionSolicitada == null) {
				MensajesBean.addErrorMsg(MSG_ID, "Seleccione una registro de la tabla numeraciones solicitadas", "");
				return false;
			}

			if (selectedNumeracionSolicitada.getCantidadAsignada() == null) {
				selectedNumeracionSolicitada.setCantidadAsignada(new BigDecimal(0));
			}

			if (cantidadAsignar == null) {
				MensajesBean.addErrorMsg(MSG_ID, "Ingrese un valor en Numeración a asignar", "");
				return false;
			} else if (cantidadAsignar.isEmpty()) {
				MensajesBean.addErrorMsg(MSG_ID, "Ingrese un valor en Numeración a asignar", "");
				return false;
			} else if (!StringUtils.isNumeric(cantidadAsignar.toString()) || Integer.parseInt(cantidadAsignar) < 1) {
				MensajesBean.addErrorMsg(MSG_ID, "Numeración a asignar invalida", "");
				return false;
			} else {

				if (Integer.parseInt(cantidadAsignar) > (selectedNumeracionSolicitada.getCantidadSolicitada().intValue() -
						selectedNumeracionSolicitada.getCantidadAsignada().intValue())) {
					MensajesBean.addErrorMsg(MSG_ID,
							"La numeración a asignar no se puede ser mayor a la numeración solicitada pendiente de asignar",
							"");
					return false;
				} else {
					return true;
				}
			}
		} catch (Exception e) {
			LOGGER.error("Error al validar la cantidad a asignar", e);
			MensajesBean.addErrorMsg(MSG_ID, "Hubo un problema al validar la cantidad a asignar", "");
			return false;

		}
	}

	/**
	 * Crea los rango para asignar.
	 * 
	 * @param listaSeries series
	 */
	private void creaRangos(List < SerieNng > listaSeries) {
		try {
			generaCodigoPst();

			int n = (Integer.parseInt(cantidadAsignar) / CANTIDAD_MAX);
			if ((Integer.parseInt(cantidadAsignar) % CANTIDAD_MAX) > 0) {
				n++;
			}

			updateReferenceSolicitud();

			solicitud = nngFacade.saveSolicitudAsignacionBloque(solicitud);

			numeracionesSolicitadasModel = new NumeracionSeleccionadaNngBloqueModel(
					solicitud.getNumeracionesSolicitadas());
			NumeracionSolicitadaNngBloque numeracionSolicitada = numeracionesSolicitadasModel
					.getRowData((String) numeracionesSolicitadasModel.getRowKey(selectedNumeracionSolicitada));

			BigDecimal cantidadAsignada = selectedNumeracionSolicitada.getCantidadAsignada();

			int numSolIndex = findNumeracionInList(numeracionSolicitada); // solicitud.getNumeracionesSolicitadas().indexOf(numeracionSolicitada);
			solicitud.getNumeracionesSolicitadas().get(numSolIndex)
			.setCantidadAsignada(cantidadAsignada.add(new BigDecimal(cantidadAsignar)));
			selectedNumeracionSolicitada.setCantidadAsignada(cantidadAsignada.add(new BigDecimal(cantidadAsignar)));

			int cont = 1;
			for (SerieNng serie: listaSeries) {
				if (cont <= n) {

					RangoSerieNng rango = new RangoSerieNng();
					// Seteamos el id del rango y estado
					rango.setId(new RangoSerieNngPK());
					rango.getId().setIdClaveServicio(serie.getId().getIdClaveServicio());
					rango.getId().setSna(serie.getId().getSna());
					rango.setEstatus(pendiente);
					rango.setSerie(serie);
					// Seteamos los datos de la numeracion solicitada seleccionada
					rango.setNumeracionSolicitadaB(solicitud.getNumeracionesSolicitadas().get(numSolIndex));
					rango.setAbc(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getAbc());
					rango.setArrendatario(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getArrendatario());
					rango.setConcesionario(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getConcesionario());
					rango.setAsignatario(solicitud.getNumeracionesSolicitadas().get(numSolIndex)
							.getSolicitudAsignacion().getProveedorSolicitante());
					rango.setBcd(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getBcd());
					rango.setClaveServicio(solicitud.getNumeracionesSolicitadas().get(numSolIndex).getClaveServicio());
					rango.setNumInicio(RangoSerieNng.NUM_MIN);
					rango.setIdCodigo(codigoRangos);
					if (cont < n) {
						rango.setNumFinal(RangoSerieNng.NUM_MAX);
					} else {
						if ((Integer.parseInt(cantidadAsignar) % CANTIDAD_MAX) > 0) {
							rango.setNumFinal(
									String.format("%04d", (Integer.parseInt(cantidadAsignar) % CANTIDAD_MAX) - 1));
						} else {
							rango.setNumFinal(RangoSerieNng.NUM_MAX);
						}
					}
					if (codigoRangos != null) {

						rango.setIdCodigo(codigoRangos);
					}

					// Creamos la numeracion asignada y la asociamos a la solicitada
					NumeracionAsignadaNngBloque numeracionAsignada = new NumeracionAsignadaNngBloque(rango);
					solicitud.getNumeracionesSolicitadas().get(numSolIndex).addNumeracionAsignada(numeracionAsignada);
					solicitud.getNumeracionesSolicitadas().get(numSolIndex).setSna(rango.getSna());
					solicitud.getNumeracionesSolicitadas().get(numSolIndex).setNumeroInicial(rango.getNumInicio());
					solicitud.getNumeracionesSolicitadas().get(numSolIndex).setNumeroFinal(rango.getNumFinal());
					
					if (!revisaNumeracionAsignadaDuplicados(numeracionAsignada)) {
						listaRangos.add(numeracionAsignada);
					}
					cont++;
					solicitud.addRangoNng(rango);

				}
			}
			// Salvamos la solicitud
			if (!listaSeries.isEmpty()) {
				solicitud.getEstadoSolicitud().setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
			}
			solicitud = nngFacade.saveSolicitudAsignacionBloque(solicitud);
		} catch (NumberFormatException e) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		} catch (RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0015), "");
		} catch (Exception e) {
			LOGGER.error("Error inesperado: ", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		} finally {

			cargarTablasNumeracion();
			cargaTablasSeries();
		}
	}

	private void limpiaTablassSeries() {
		serieLibreModel.clear();
		seriePstModel.clear();
		serieOtroPstModel.clear();
		serieOcupadaModel.clear();
		serieLibreModel.setFiltros(null);
		seriePstModel.setFiltros(null);
		serieOtroPstModel.setFiltros(null);
		serieOcupadaModel.setFiltros(null);
		habilitaDeshabilitaBotones(2);
		cantidadAsignar = null;
	}
	/**
	 * Carga las tablas de series .
	 */
	private void cargaTablasSeries() {
		if (selectedNumeracionSolicitada != null) {
			
			// Cargamos datos para series libres
			serieLibreModel.clear();
			FiltroBusquedaSeries filtroLibre = new FiltroBusquedaSeries();
			filtroLibre.setSerieLibre(true);
			filtroLibre.setRangosDisponibles(true);
			filtroLibre.setOtroAsignatario(false);
			filtroLibre.setMismoAsignatario(false);
			filtroLibre.setClave(selectedNumeracionSolicitada.getClaveServicio().getCodigo());
			filtroLibre.setAsignatario(null);
			serieLibreModel.setFiltros(filtroLibre);
			serieLibreModel.setFacadeServicios(nngFacade);

			// Cargamos las series disponibles mismo PST
			seriePstModel.clear();
			FiltroBusquedaSeries filtroMismoPsT = new FiltroBusquedaSeries();
			filtroMismoPsT.setSerieLibre(false);
			filtroMismoPsT.setRangosDisponibles(true);
			filtroMismoPsT.setOtroAsignatario(false);
			filtroMismoPsT.setMismoAsignatario(true);
			filtroMismoPsT.setAsignatario(selectedNumeracionSolicitada.getProveedorSolicitante());
			filtroMismoPsT.setClave(selectedNumeracionSolicitada.getClaveServicio().getCodigo());
			seriePstModel.setFiltros(filtroMismoPsT);
			seriePstModel.setFacadeServicios(nngFacade);

			// Cargamos las series disponibles otro PST
			serieOtroPstModel.clear();
			FiltroBusquedaSeries filtroOtroPst = new FiltroBusquedaSeries();
			filtroOtroPst.setSerieLibre(false);
			filtroOtroPst.setRangosDisponibles(true);
			filtroOtroPst.setOtroAsignatario(true);
			filtroOtroPst.setMismoAsignatario(false);
			filtroOtroPst.setAsignatario(selectedNumeracionSolicitada.getProveedorSolicitante());
			filtroOtroPst.setClave(selectedNumeracionSolicitada.getClaveServicio().getCodigo());
			serieOtroPstModel.setFiltros(filtroOtroPst);
			serieOtroPstModel.setFacadeServicios(nngFacade);

			// Cargamos datos para series ocupadas
			serieOcupadaModel.clear();
			FiltroBusquedaSeries filtroOcupada = new FiltroBusquedaSeries();
			filtroOcupada.setSerieLibre(false);
			filtroOcupada.setRangosDisponibles(true);
			filtroOcupada.setOtroAsignatario(false);
			filtroOcupada.setAsignatario(null);
			filtroOcupada.setMismoAsignatario(false);
			filtroOcupada.setClave(selectedNumeracionSolicitada.getClaveServicio().getCodigo());
			serieOcupadaModel.setFiltros(filtroOcupada);
			serieOcupadaModel.setFacadeServicios(nngFacade);

			// Si esta seleccionada una serie ocupada cargamos el detalle de sus rangos
			/*
			 * if (selectedSerieOcupada != null) {
			 * 
			 * FiltroBusquedaRangos filtro = new FiltroBusquedaRangos();
			 * filtro.setClaveServicio(selectedSerieOcupada.getSerie().getClaveServicio().
			 * getCodigo());
			 * filtro.setIdSna(selectedSerieOcupada.getSerie().getId().getSna());
			 * filtro.setOrdernarPor("numInicio", FiltroBusquedaRangos.ORDEN_ASC);
			 * listaRangosSeries = nngFacade.findAllRangos(filtro);
			 * 
			 * }
			 */

			if (selectedSeriePst != null) {

				FiltroBusquedaRangos filtro = new FiltroBusquedaRangos();
				filtro.setClaveServicio(selectedSeriePst.getSerie().getClaveServicio().getCodigo());
				filtro.setIdSna(selectedSeriePst.getSerie().getId().getSna());
				filtro.setOrdernarPor("numInicio", FiltroBusquedaRangos.ORDEN_ASC);
				listaRangosSeries = nngFacade.findAllRangos(filtro);

			}

			if (selectedSerieOtroPst != null) {

				FiltroBusquedaRangos filtro = new FiltroBusquedaRangos();
				filtro.setClaveServicio(selectedSerieOtroPst.getSerie().getClaveServicio().getCodigo());
				filtro.setIdSna(selectedSerieOtroPst.getSerie().getId().getSna());
				filtro.setOrdernarPor("numInicio", FiltroBusquedaRangos.ORDEN_ASC);
				listaRangosSeries = nngFacade.findAllRangos(filtro);

			}
			habilitaDeshabilitaBotones(3);
		} 

	}

	public boolean validaCantidadNumeraciones() {

		boolean valido = true;
		if (!StringUtils.isEmpty(cantidadSolicitada)) {
			if (StringUtils.isNumeric(cantidadSolicitada)) {
				if (Integer.parseInt(cantidadSolicitada) >= MILLAR && Integer.parseInt(cantidadSolicitada) < 1000000) {
					BigDecimal cantSol = new BigDecimal(cantidadSolicitada);
					BigDecimal division[];
					division = cantSol.divideAndRemainder(new BigDecimal(MILLAR));
					if (division[1].compareTo(BigDecimal.ZERO) == 0) {
						numeracionSolicitada.setCantidadSolicitada(new BigDecimal(cantidadSolicitada));
					} else {
						valido = false;
						MensajesBean.addErrorMsg(MSG_ID, "El campo 'Cantidad numeraciones' " +
								"es invalido,debe tener un valor " + "multipo de 1000", "");
					}
				} else {
					valido = false;
					MensajesBean.addErrorMsg(MSG_ID, "El campo 'Cantidad numeraciones' " + "es invalido, debe un valor " +
							"numerico comprendido entre 1000 y 999999", "");
				}

			} else {
				valido = false;
				MensajesBean.addErrorMsg(MSG_ID, "El campo 'Cantidad numeraciones' es invalido, " +
						"debe un valor numerico comprendido entre 1000 y 999999", "");

			}
		}
		return valido;
	}

	/**
	 * Valida los datos de una numeracion solicitada.
	 * 
	 * @return boolean
	 */
	public boolean validarNumeracionSolicitada() {
		boolean valido = true;
		try {

			if (numeracionSolicitada.getClaveServicio() == null) {
				valido = false;
				MensajesBean.addErrorMsg(MSG_ID, "El campo 'Clave de Servicio' es obligatorio", "");
			}

			if (pstComercializador && numeracionSolicitada.getConcesionario() == null) {
				valido = false;
				MensajesBean.addErrorMsg(MSG_ID, "El campo 'Concesionario de Red' es obligatorio", "");
			}

			if (!StringUtils.isEmpty(cantidadSolicitada)) {
				if (StringUtils.isNumeric(cantidadSolicitada)) {
					if (Integer.parseInt(cantidadSolicitada) >= MILLAR &&
							Integer.parseInt(cantidadSolicitada) < 1000000) {
						BigDecimal cantSol = new BigDecimal(cantidadSolicitada);
						BigDecimal division[];
						division = cantSol.divideAndRemainder(new BigDecimal(MILLAR));
						if (division[1].compareTo(BigDecimal.ZERO) == 0) {
							numeracionSolicitada.setCantidadSolicitada(new BigDecimal(cantidadSolicitada));
						} else {
							valido = false;
							MensajesBean.addErrorMsg(MSG_ID, "El campo 'Cantidad numeraciones' " +
									"es invalido,debe tener un valor " + "multipo de 1000", "");
						}
					} else {
						valido = false;
						MensajesBean.addErrorMsg(MSG_ID, "El campo 'Cantidad numeraciones' " +
								"es invalido, debe un valor " + "numerico comprendido entre 1000 y 999999", "");
					}

				} else {
					valido = false;
					MensajesBean.addErrorMsg(MSG_ID, "El campo 'Cantidad numeraciones' es invalido, " +
							"debe un valor numerico comprendido entre 1000 y 999999", "");

				}
			} else {
				valido = false;
				MensajesBean.addErrorMsg(MSG_ID, "El campo 'Cantidad numeraciones' es obligatorio", "");
			}

			return valido && !numeracionRepetida();
		} catch (Exception e) {
			MensajesBean.addErrorMsg(MSG_ID, "Error al validar la numeracion solicitada", "");
			return valido;
		}
	}

	/**
	 * Comprueba si una numeracion solicitada esta repetida.
	 * 
	 * @return true/false
	 */
	private boolean numeracionRepetida() {
		String rowKey = (String) numeracionesSolicitadasModel.getRowKey(numeracionSolicitada);
		if (numeracionesSolicitadasModel.getRowData(rowKey) != null) {
			MensajesBean.addErrorMsg("MSG_Numeracion",
					"La numeración solicitada esta repetida. Por favor, seleccione otros datos", "");
			return true;
		}

		return false;
	}

	/**
	 * Carga la tablas de numeracion solicitada y asignada.
	 */
	private void cargarTablasNumeracion() {

		habilitaColumnasPST();

		// Obtenemos las numeraciones asignadas
		generaCodigoPst();
		listaRangos = nngFacade.findAllNumeracionAsignadaBySolicitudBloque(solicitud);

		numeracionesSolicitadasModel = new NumeracionSeleccionadaNngBloqueModel(solicitud.getNumeracionesSolicitadas());

		ClaveServicio claveAux = new ClaveServicio();
		List < ClaveServicio > listaClaveServicioAux = new ArrayList < ClaveServicio > ();
		listaDetalleUsoClaves = new ArrayList < DetalleClaveServicioAnalisisNng > ();

		if (numeracionesSolicitadasModel != null) {
			//if (solicitud.getNumeracionesSolicitadas() != null)

			for (NumeracionSolicitadaNngBloque numeracionSolicitada: numeracionesSolicitadasModel) {
				//for (NumeracionSolicitadaNngBloque numeracionSolicitada : solicitud.getNumeracionesSolicitadas()) {
				claveAux = numeracionSolicitada.getClaveServicio();
				if (!listaClaveServicioAux.contains(claveAux)) {

					listaClaveServicioAux.add(claveAux);

					DetalleClaveServicioAnalisisNng detalle = new DetalleClaveServicioAnalisisNng();
					detalle.setClaveServicio(claveAux);
					detalle.setTotalNumeracionAsignada(
							nngFacade.getTotalNumeracionAsignadaByClaveServicio(claveAux));

					FiltroBusquedaSeries filtroOcupada = new FiltroBusquedaSeries();
					filtroOcupada.setSerieLibre(false);
					filtroOcupada.setRangosDisponibles(false);
					filtroOcupada.setOtroAsignatario(false);
					filtroOcupada.setAsignatario(null);
					filtroOcupada.setMismoAsignatario(false);
					filtroOcupada.setClave(claveAux.getCodigo());
					Integer totalSeriesOcupadas = nngFacade.findAllSeriesCount(filtroOcupada);

					FiltroBusquedaSeries filtroMismoPsT = new FiltroBusquedaSeries();
					filtroMismoPsT.setSerieLibre(false);
					filtroMismoPsT.setRangosDisponibles(false);
					filtroMismoPsT.setOtroAsignatario(false);
					filtroMismoPsT.setMismoAsignatario(true);
					filtroMismoPsT.setAsignatario(solicitud.getProveedorSolicitante());
					filtroMismoPsT.setClave(claveAux.getCodigo());
					Integer totalSeriesPst = nngFacade.findAllSeriesCount(filtroMismoPsT);

					FiltroBusquedaSeries filtroOtroPst = new FiltroBusquedaSeries();
					filtroOtroPst.setSerieLibre(false);
					filtroOtroPst.setRangosDisponibles(false);
					filtroOtroPst.setOtroAsignatario(true);
					filtroOtroPst.setMismoAsignatario(false);
					filtroOtroPst.setAsignatario(solicitud.getProveedorSolicitante());
					filtroOtroPst.setClave(claveAux.getCodigo());
					Integer totalSeriesOtroPst = nngFacade.findAllSeriesCount(filtroOtroPst);

					FiltroBusquedaSeries filtroLibre = new FiltroBusquedaSeries();
					filtroLibre.setSerieLibre(true);
					filtroLibre.setRangosDisponibles(false);
					filtroLibre.setOtroAsignatario(false);
					filtroLibre.setAsignatario(null);
					filtroLibre.setMismoAsignatario(false);
					filtroLibre.setClave(claveAux.getCodigo());
					Integer totalSeriesLibres = nngFacade.findAllSeriesCount(filtroLibre);

					// Obtenemos el número de series de la clave
					FiltroBusquedaSeries filtroClv = new FiltroBusquedaSeries();
					filtroClv.setClave(claveAux.getCodigo());
					filtroLibre.setSerieLibre(false);
					filtroLibre.setRangosDisponibles(false);
					filtroLibre.setOtroAsignatario(false);
					filtroLibre.setAsignatario(null);
					filtroLibre.setMismoAsignatario(false);

					Integer todasSeries = nngFacade.findAllSeriesCount(filtroClv);
					Integer todosMillares = todasSeries * MILLAR;

					detalle.setTotalNumeracionDisponible((totalSeriesOcupadas + totalSeriesLibres) * CANTIDAD_MAX);

					detalle.setPorcentajeUsoNumeracion(NumerosUtils.calcularPorcentajeAsString(
							detalle.getTotalNumeracionAsignada(), detalle.getTotalNumeracionDisponible()));

					detalle.setTotalSeriesOcupadas(totalSeriesOcupadas);
					detalle.setTotalSeriesPst(totalSeriesPst);
					detalle.setTotalSeriesOtroPst(totalSeriesOtroPst);

					detalle.setTotalSeriesDisponibles(totalSeriesLibres + totalSeriesOcupadas);

					detalle.setPorcentajeUsoSerie(NumerosUtils.calcularPorcentajeAsString(
							detalle.getTotalSeriesOcupadas(), detalle.getTotalSeriesDisponibles()));

					detalle.setTotalNumeracionesClave(todasSeries * CANTIDAD_MAX);

					detalle.setTotalMillaresAsignacion(totalSeriesOcupadas * CANTIDAD_MAX / MILLAR);
					detalle.setTotalMillaresDisponibles(
							detalle.getTotalSeriesDisponibles() * CANTIDAD_MAX / MILLAR);

					detalle.setPorcentajeSeriesOcupadas(
							NumerosUtils.calcularPorcentajeAsString(todasSeries, totalSeriesOcupadas));
					detalle.setPorcentajeSeriesDisponibles(NumerosUtils.calcularPorcentajeAsString(todasSeries,
							detalle.getTotalSeriesDisponibles()));

					detalle.setPorcentajeMillaresOcupados(NumerosUtils.calcularPorcentajeAsString(todosMillares,
							detalle.getTotalMillaresAsignacion()));
					detalle.setPorcentajeMillaresDisponibles(NumerosUtils.calcularPorcentajeAsString(todosMillares,
							detalle.getTotalMillaresDisponibles()));

					detalle.setPorcentajeMinimo(NumerosUtils.calcularPorcentajeAsString(
							detalle.getTotalNumeracionesClave(), detalle.getTotalSeriesDisponibles()));

					listaDetalleUsoClaves.add(detalle);
				}
			}
		}
	}

	@Override
	public boolean isAvanzar() {
		boolean continuar = !listaRangos.isEmpty();

		if (!continuar) {
			setSummaryError("No se ha solicitado ninguna numeración valida para asignar. " +
					"Solicite alguna numeración para continuar.");
		}

		return continuar;
	}

	@Override
	public void actualizaCampos() {
		// Asociamos la solicitud que usaremos en todo el Wizard
		solicitud = (SolicitudAsignacionBloqueNng) getWizard().getSolicitud();

		TipoSolicitud tipoSol = new TipoSolicitud();
		tipoSol.setCdg(TipoSolicitud.ASIGNACION_NUMERACION_BLOQUE);

		solicitud.setTipoSolicitud(tipoSol);

		// Cargamos combo de Arrendatarios
		listaArrendatarios = nngFacade.findAllArrendatarios();
		listaArrendatarios.remove(solicitud.getProveedorSolicitante());

		// Cargamos el combo de concesionarios de red
		listaConcesionarios = nngFacade.findAllConcesionarioConvenio(solicitud.getProveedorSolicitante());

		// Iniciamos renderizaciones
		especifica = false;
		pstAmbos = solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.AMBOS);
		pstComercializador = solicitud.getProveedorSolicitante().getTipoProveedor().getCdg()
				.equals(TipoProveedor.COMERCIALIZADORA);
		pstConcesionario = solicitud.getProveedorSolicitante().getTipoProveedor().getCdg()
				.equals(TipoProveedor.CONCESIONARIO);

		// Cargamos el ABC propio del asignatario por defecto en la numeracion
		numeracionSolicitada.setAbc(solicitud.getProveedorSolicitante().getAbc());

		// Cargamos la tablas de numeracion solicitada y asignada
		cargarTablasNumeracion();

		// Limpiamos los campos de la numeracion
		limpiarNumeracionSolicitada();

		generaCodigoPst();

		if (especifica) {
			headerTablaRangos = MensajesBean.getTextoResource("asignacion.nng.numeracion.solicitada");
		} else {
			headerTablaRangos = MensajesBean.getTextoResource("asignacion.nng.series.seleccionadas");
		}
	}

	@Override
	public void resetTab() {
		numeracionSolicitada = new NumeracionSolicitadaNngBloque();
		cantidadAsignar = null;
		selectedNumeracionSolicitada = null;

		// selectedSerieOcupada = null;
		selectedSeriePst = null;
		selectedSerieOtroPst = null;

		serieLibreModel = new DetalleSerieAnalisisNngLazyModel();
		serieOcupadaModel = new DetalleSerieAnalisisNngLazyModel();
		seriePstModel = new DetalleSerieAnalisisNngLazyModel();
		serieOtroPstModel = new DetalleSerieAnalisisNngLazyModel();

		solicitud = new SolicitudAsignacionBloqueNng();

		listaRangosAsignados = new ArrayList < RangoSerieNng > ();
		listaRangos = new ArrayList < NumeracionAsignadaNngBloque > ();

		catalogoCodigosPstConcesionario = new ArrayList<>();
		codigoIdoSeleccionado = null;

		selectedSerieLibre = new MultiSelectionOnLazyModelManager < DetalleSerieAnalisisNng > ();
		generaCodigoPst();

	}

	/**
	 * Getter del para el fileDownload.
	 * 
	 * @return analisisNumeracion
	 * @throws Exception error
	 */
	public StreamedContent getAnalisisNumeracion() throws Exception {

		// 1.- Obtenemos el reporte
		InputStream stream = nngFacade.generarAnalisisNumeracionBloque(solicitud.getProveedorSolicitante(),
				solicitud.getNumeracionesSolicitadas());

		// 2.- Generamos el nombre del reporte
		String docName = "ANALISIS_ASIG_NNG_BLOQUE_";

		docName = docName.concat(solicitud.getProveedorSolicitante().getNombreCorto().replace(" ", "_"));

		Calendar fechaActual = Calendar.getInstance();
		docName = docName.concat("_").concat(Integer.toString(fechaActual.get(Calendar.DAY_OF_MONTH)))
				.concat(Integer.toString(fechaActual.get(Calendar.MONTH) + 1))
				.concat(Integer.toString(fechaActual.get(Calendar.YEAR)));

		docName = docName.concat(".xlsx");
		
		// 3.- Cerramos el stram
		stream.close();

		return new DefaultStreamedContent(stream, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
				docName);

	}

	/***
	 * Método que sirve para mandar a generar un oficio desde la tabla de consulta
	 * de asignaciones NNg
	 * 
	 */
	
	public void generaOficio(RangoSerieNng rango) {
		try {
			//busca solicitud del rango
			SolicitudAsignacionBloqueNng solRango =nngFacade.getSolicitudAsignacionByConsecutivo(rango.getConsecutivoAsignacion());
			
			generadorOficiosBean.limpiarOficio();
			generadorOficiosBean.setsolicitud(solRango);
			generadorOficiosBean.cargaOficio();
		} catch (Exception e) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Fachada de Numeración No Geográfica.
	 * 
	 * @return nngFacade
	 */
	public INumeracionNoGeograficaFacade getNngFacade() {
		return nngFacade;
	}

	/**
	 * Fachada de Numeración No Geográfica.
	 * 
	 * @param nngFacade nngFacade to set
	 */
	public void setNngFacade(INumeracionNoGeograficaFacade nngFacade) {
		this.nngFacade = nngFacade;
	}

	/**
	 * Solicitud de asignación.
	 * 
	 * @return solicitud
	 */
	public SolicitudAsignacionBloqueNng getSolicitud() {
		return solicitud;
	}

	/**
	 * Solicitud de asignación.
	 * 
	 * @param solicitud solicitud to set
	 */
	public void setSolicitud(SolicitudAsignacionBloqueNng solicitud) {
		this.solicitud = solicitud;
	}

	/**
	 * Numeracion Solicitada.
	 * 
	 * @return numeracionSolicitada
	 */
	public NumeracionSolicitadaNngBloque getNumeracionSolicitada() {
		return numeracionSolicitada;
	}

	/**
	 * Numeracion Solicitada.
	 * 
	 * @param numeracionSolicitada numeracionSolicitada to set
	 */
	public void setNumeracionSolicitada(NumeracionSolicitadaNngBloque numeracionSolicitada) {
		this.numeracionSolicitada = numeracionSolicitada;
	}

	/**
	 * Referencia al Bean de claves de servicio.
	 * 
	 * @return claveServicioBean
	 */
	public EdicionClaveServicioBean getClaveServicioBean() {
		return claveServicioBean;
	}

	/**
	 * Referencia al Bean de claves de servicio.
	 * 
	 * @param claveServicioBean claveServicioBean to set
	 */
	public void setClaveServicioBean(EdicionClaveServicioBean claveServicioBean) {
		this.claveServicioBean = claveServicioBean;
	}

	/**
	 * Lista de claves de servicio.
	 * 
	 * @return listaClavesServicio
	 */
	public List < ClaveServicio > getListaClavesServicio() {
		return listaClavesServicio;
	}

	/**
	 * Lista de claves de servicio.
	 * 
	 * @param listaClavesServicio listaClavesServicio to set
	 */
	public void setListaClavesServicio(List < ClaveServicio > listaClavesServicio) {
		this.listaClavesServicio = listaClavesServicio;
	}

	/**
	 * Solicitud es de tipo Especifica.
	 * 
	 * @return especifica
	 */
	public boolean isEspecifica() {
		return false;
	}

	/**
	 * Solicitud es de tipo Especifica.
	 * 
	 * @param especifica especifica to set
	 */
	public void setEspecifica(boolean especifica) {
		this.especifica = especifica;
	}

	/**
	 * Proveedor Solicitante es Concesionario.
	 * 
	 * @return pstConcesionario
	 */
	public boolean isPstConcesionario() {
		return pstConcesionario;
	}

	/**
	 * Proveedor Solicitante es Concesionario.
	 * 
	 * @param pstConcesionario pstConcesionario to set
	 */
	public void setPstConcesionario(boolean pstConcesionario) {
		this.pstConcesionario = pstConcesionario;
	}

	/**
	 * Proveedor Solicitante es Comercializador.
	 * 
	 * @return pstComercializador
	 */
	public boolean isPstComercializador() {
		return pstComercializador;
	}

	/**
	 * Proveedor Solicitante es Comercializador.
	 * 
	 * @param pstComercializador pstComercializador to set
	 */
	public void setPstComercializador(boolean pstComercializador) {
		this.pstComercializador = pstComercializador;
	}

	/**
	 * Proveedor Solicitante es de ampos tipos.
	 * 
	 * @return pstAmbos
	 */
	public boolean isPstAmbos() {
		return pstAmbos;
	}

	/**
	 * Proveedor Solicitante es de ampos tipos.
	 * 
	 * @param pstAmbos pstAmbos to set
	 */
	public void setPstAmbos(boolean pstAmbos) {
		this.pstAmbos = pstAmbos;
	}

	/**
	 * Lista de concesionarios.
	 * 
	 * @return listaConcesionarios
	 */
	public List < Proveedor > getListaConcesionarios() {
		return listaConcesionarios;
	}

	/**
	 * Lista de concesionarios.
	 * 
	 * @param listaConcesionarios listaConcesionarios to set
	 */
	public void setListaConcesionarios(List < Proveedor > listaConcesionarios) {
		this.listaConcesionarios = listaConcesionarios;
	}

	/**
	 * Lista de arrendatarios.
	 * 
	 * @return listaArrendatarios
	 */
	public List < Proveedor > getListaArrendatarios() {
		return listaArrendatarios;
	}

	/**
	 * Lista de arrendatarios.
	 * 
	 * @param listaArrendatarios listaArrendatarios to set
	 */
	public void setListaArrendatarios(List < Proveedor > listaArrendatarios) {
		this.listaArrendatarios = listaArrendatarios;
	}

	/**
	 * Model de la tabla de numeraciones solicitadas.
	 * 
	 * @return numeracionesSolicitadasModel
	 */
	public NumeracionSeleccionadaNngBloqueModel getNumeracionesSolicitadasModel() {
		return numeracionesSolicitadasModel;
	}

	/**
	 * Model de la tabla de numeraciones solicitadas.
	 * 
	 * @param numeracionesSolicitadasModel numeracionesSolicitadasModel to set
	 */
	public void setNumeracionesSolicitadasModel(NumeracionSeleccionadaNngBloqueModel numeracionesSolicitadasModel) {
		this.numeracionesSolicitadasModel = numeracionesSolicitadasModel;
	}

	/**
	 * Seleccion de la tabla de numeraciones solicitadas.
	 * 
	 * @return selectedNumeracionSolicitada
	 */
	public NumeracionSolicitadaNngBloque getSelectedNumeracionSolicitada() {
		return selectedNumeracionSolicitada;
	}

	/**
	 * Seleccion de la tabla de numeraciones solicitadas.
	 * 
	 * @param selectedNumeracionSolicitada selectedNumeracionSolicitada to set
	 */
	public void setSelectedNumeracionSolicitada(NumeracionSolicitadaNngBloque selectedNumeracionSolicitada) {
		this.selectedNumeracionSolicitada = selectedNumeracionSolicitada;
	}

	/**
	 * Devuelve la cantidad a asignar como entero.
	 * 
	 * @return cantidadAsignar as int
	 */
	public int getCantidadAsignarAsInt() {
		if (StringUtils.isNumeric(cantidadAsignar)) {
			return Integer.parseInt(cantidadAsignar);
		} else {
			return 0;
		}
	}

	/**
	 * Numeración a asignar.
	 * 
	 * @return cantidadAsignar
	 */
	public String getCantidadAsignar() {
		return cantidadAsignar;
	}

	/**
	 * Numeración a asignar.
	 * 
	 * @param cantidadAsignar cantidadAsignar to set
	 */
	public void setCantidadAsignar(String cantidadAsignar) {
		this.cantidadAsignar = cantidadAsignar;
	}

	/**
	 * Series libres seleccionadas.
	 * 
	 * @return selectedSerieLibre
	 */
	public MultiSelectionOnLazyModelManager < DetalleSerieAnalisisNng > getSelectedSerieLibre() {
		return selectedSerieLibre;
	}

	/**
	 * Series libres seleccionadas.
	 * 
	 * @param selectedSerieLibre selectedSerieLibre to set
	 */
	public void setSelectedSerieLibre(MultiSelectionOnLazyModelManager < DetalleSerieAnalisisNng > selectedSerieLibre) {
		this.selectedSerieLibre = selectedSerieLibre;
	}

	/**
	 * Model tabla series ocupadas.
	 * 
	 * @return serieOcupadaModel
	 */
	public DetalleSerieAnalisisNngLazyModel getSerieOcupadaModel() {
		return serieOcupadaModel;
	}

	/**
	 * Model tabla series ocupadas.
	 * 
	 * @param serieOcupadaModel serieOcupadaModel to set
	 */
	public void setSerieOcupadaModel(DetalleSerieAnalisisNngLazyModel serieOcupadaModel) {
		this.serieOcupadaModel = serieOcupadaModel;
	}

	/**
	 * Model tabla series libres.
	 * 
	 * @return serieLibreModel
	 */
	public DetalleSerieAnalisisNngLazyModel getSerieLibreModel() {
		return serieLibreModel;
	}

	/**
	 * Model tabla series libres.
	 * 
	 * @param serieLibreModel serieLibreModel to set
	 */
	public void setSerieLibreModel(DetalleSerieAnalisisNngLazyModel serieLibreModel) {
		this.serieLibreModel = serieLibreModel;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return seriePstModel
	 */
	public DetalleSerieAnalisisNngLazyModel getSeriePstModel() {
		return seriePstModel;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param seriePstModel the seriePstModel to set
	 */
	public void setSeriePstModel(DetalleSerieAnalisisNngLazyModel seriePstModel) {
		this.seriePstModel = seriePstModel;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return serieOtroPstModel
	 */
	public DetalleSerieAnalisisNngLazyModel getSerieOtroPstModel() {
		return serieOtroPstModel;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param serieOtroPstModel the serieOtroPstModel to set
	 */
	public void setSerieOtroPstModel(DetalleSerieAnalisisNngLazyModel serieOtroPstModel) {
		this.serieOtroPstModel = serieOtroPstModel;
	}
	//
	// /**
	// * Serie ocupada seleccionada.
	// * @return selectedSerieOcupada
	// */
	// public DetalleSerieAnalisisNng getSelectedSerieOcupada() {
	// return selectedSerieOcupada;
	// }
	//
	// /**
	// * Serie ocupada seleccionada.
	// * @param selectedSerieOcupada selectedSerieOcupada to set
	// */
	// public void setSelectedSerieOcupada(DetalleSerieAnalisisNng
	// selectedSerieOcupada) {
	// this.selectedSerieOcupada = selectedSerieOcupada;
	// }

	/**
	 * Rangos seleccionados para asignación.
	 * 
	 * @return listaRangos
	 */
	public List < NumeracionAsignadaNngBloque > getListaRangos() {
		return listaRangos;
	}

	/**
	 * Rangos seleccionados para asignación.
	 * 
	 * @param listaRangos listaRangos to set
	 */
	public void setListaRangos(List < NumeracionAsignadaNngBloque > listaRangos) {
		this.listaRangos = listaRangos;
	}

	/**
	 * Rangos de una serie seleccionada.
	 * 
	 * @return listaRangosSeries
	 */
	public List < RangoSerieNng > getListaRangosSeries() {
		return listaRangosSeries;
	}

	/**
	 * Rangos de una serie seleccionada.
	 * 
	 * @param listaRangosSeries listaRangosSeries to set
	 */
	public void setListaRangosSeries(List < RangoSerieNng > listaRangosSeries) {
		this.listaRangosSeries = listaRangosSeries;
	}

	/**
	 * Numeracion inicial del nuevo rango.
	 * 
	 * @return numeracionInicial
	 */
	public String getNumeracionInicial() {
		return numeracionInicial;
	}

	/**
	 * Devuelve la numeracion inicial como un entero.
	 * 
	 * @return numeracionInicial as int
	 */
	public int getNumeracionInicialAsInt() {
		if (StringUtils.isNumeric(numeracionInicial)) {
			return Integer.parseInt(numeracionInicial);
		} else {
			return 0;
		}
	}

	/**
	 * Numeracion inicial del nuevo rango.
	 * 
	 * @param numeracionInicial numeracionInicial to set
	 */
	public void setNumeracionInicial(String numeracionInicial) {
		this.numeracionInicial = numeracionInicial;
	}

	/**
	 * Lista sugerencia de rangos seleccionados.
	 * 
	 * @return sugerenciaNumeracionList
	 */
	public List < SugerenciaNumeracion > getSugerenciaNumeracionList() {
		return sugerenciaNumeracionList;
	}

	/**
	 * Lista sugerencia de rangos seleccionados.
	 * 
	 * @param sugerenciaNumeracionList sugerenciaNumeracionList to set
	 */
	public void setSugerenciaNumeracionList(List < SugerenciaNumeracion > sugerenciaNumeracionList) {
		this.sugerenciaNumeracionList = sugerenciaNumeracionList;
	}

	/**
	 * Sugerencia numeracion seleccionada.
	 * 
	 * @return sugerenciaNumeracionSelect
	 */
	public SugerenciaNumeracion getSugerenciaNumeracionSelect() {
		return sugerenciaNumeracionSelect;
	}

	/**
	 * Sugerencia numeracion seleccionada.
	 * 
	 * @param sugerenciaNumeracionSelect sugerenciaNumeracionSelect to set
	 */
	public void setSugerenciaNumeracionSelect(SugerenciaNumeracion sugerenciaNumeracionSelect) {
		this.sugerenciaNumeracionSelect = sugerenciaNumeracionSelect;
	}

	/**
	 * Lista detalle uso clave servicio.
	 * 
	 * @return listaDetalleUsoClaves
	 */
	public List < DetalleClaveServicioAnalisisNng > getListaDetalleUsoClaves() {
		return listaDetalleUsoClaves;
	}

	/**
	 * Lista detalle uso clave servicio.
	 * 
	 * @param listaDetalleUsoClaves listaDetalleUsoClaves to set
	 */
	public void setListaDetalleUsoClaves(List < DetalleClaveServicioAnalisisNng > listaDetalleUsoClaves) {
		this.listaDetalleUsoClaves = listaDetalleUsoClaves;
	}

	/**
	 * Rango ya asignados para una numeración solicitada.
	 * 
	 * @return listaRangosAsignados
	 */
	public List < RangoSerieNng > getListaRangosAsignados() {
		return listaRangosAsignados;
	}

	/**
	 * Rango ya asignados para una numeración solicitada.
	 * 
	 * @param listaRangosAsignados listaRangosAsignados to set
	 */
	public void setListaRangosAsignados(List < RangoSerieNng > listaRangosAsignados) {
		this.listaRangosAsignados = listaRangosAsignados;
	}

	/**
	 * @return headerTablaRangos
	 */
	public String getHeaderTablaRangos() {
		return headerTablaRangos;
	}

	/**
	 * @param headerTablaRangos headerTablaRangos to set
	 */
	public void setHeaderTablaRangos(String headerTablaRangos) {
		this.headerTablaRangos = headerTablaRangos;
	}

	/**
	 * @return editarNumeracion
	 */
	public boolean isEditarNumeracion() {
		return editarNumeracion;
	}

	/**
	 * @param editarNumeracion editarNumeracion to set
	 */
	public void setEditarNumeracion(boolean editarNumeracion) {
		this.editarNumeracion = editarNumeracion;
	}

	/**
	 * Cabecera de los rango que se van a asiganar. Depende del tipo de asignacion.
	 * 
	 * @return headerTablaRangos
	 */
	public String geaderTablaRangos() {
		return headerTablaRangos;
	}

	/**
	 * Cabecera de los rango que se van a asiganar. Depende del tipo de asignacion.
	 * 
	 * @param headerTablaRangos headerTablaRangos to set
	 */
	public void seaderTablaRangos(String headerTablaRangos) {
		this.headerTablaRangos = headerTablaRangos;
	}

	/**
	 * SNA de la numeracion solicitada. Se mapea aparte para validarlo.
	 * 
	 * @return sna
	 */
	public String getSna() {
		return sna;
	}

	/**
	 * SNA de la numeracion solicitada. Se mapea aparte para validarlo.
	 * 
	 * @param sna sna to set
	 */
	public void setSna(String sna) {
		this.sna = sna;
	}

	/**
	 * Cantidad solicitada de la numeracion.
	 * 
	 * @return cantidadSolicitada
	 */
	public String getCantidadSolicitada() {
		return cantidadSolicitada;
	}

	/**
	 * Cantidad solicitada de la numeracion.
	 * 
	 * @param cantidadSolicitada cantidadSolicitada to set
	 */
	public void setCantidadSolicitada(String cantidadSolicitada) {
		this.cantidadSolicitada = cantidadSolicitada;
	}

	/**
	 * @return the habilitaSeleccionManualLibre
	 */
	public boolean isHabilitaSeleccionManualLibre() {
		return habilitaSeleccionManualLibre;
	}

	/**
	 * @param habilitaSeleccionManualLibre the habilitaSeleccionManualLibre to set
	 */
	public void setHabilitaSeleccionManualLibre(boolean habilitaSeleccionManualLibre) {
		this.habilitaSeleccionManualLibre = habilitaSeleccionManualLibre;
	}

	/**
	 * @return the registroPorPagina
	 */
	public int getRegistroPorPagina() {
		return registroPorPagina;
	}

	/**
	 * @param registroPorPagina the registroPorPagina to set
	 */
	public void setRegistroPorPagina(int registroPorPagina) {
		this.registroPorPagina = registroPorPagina;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return habilitaSeleccionManualMismoPST
	 */
	public boolean isHabilitaSeleccionManualMismoPST() {
		return habilitaSeleccionManualMismoPST;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param habilitaSeleccionManualMismoPST the habilitaSeleccionManualMismoPST to
	 *                                        set
	 */
	public void setHabilitaSeleccionManualMismoPST(boolean habilitaSeleccionManualMismoPST) {
		this.habilitaSeleccionManualMismoPST = habilitaSeleccionManualMismoPST;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return selectedSeriePst
	 */
	public DetalleSerieAnalisisNng getSelectedSeriePst() {
		return selectedSeriePst;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param selectedSeriePst the selectedSeriePst to set
	 */
	public void setSelectedSeriePst(DetalleSerieAnalisisNng selectedSeriePst) {
		this.selectedSeriePst = selectedSeriePst;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return selectedSerieOtroPst
	 */
	public DetalleSerieAnalisisNng getSelectedSerieOtroPst() {
		return selectedSerieOtroPst;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param selectedSerieOtroPst the selectedSerieOtroPst to set
	 */
	public void setSelectedSerieOtroPst(DetalleSerieAnalisisNng selectedSerieOtroPst) {
		this.selectedSerieOtroPst = selectedSerieOtroPst;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return selectedSerieOcupada
	 */
	public DetalleSerieAnalisisNng getSelectedSerieOcupada() {
		return selectedSerieOcupada;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param selectedSerieOcupada the selectedSerieOcupada to set
	 */
	public void setSelectedSerieOcupada(DetalleSerieAnalisisNng selectedSerieOcupada) {
		this.selectedSerieOcupada = selectedSerieOcupada;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return numeracionFinal
	 */
	public String getNumeracionFinal() {
		return numeracionFinal;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numeracionFinal the numeracionFinal to set
	 */
	public void setNumeracionFinal(String numeracionFinal) {
		this.numeracionFinal = numeracionFinal;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return propuesta
	 */
	public String getPropuesta() {
		return propuesta;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param propuesta the propuesta to set
	 */
	public void setPropuesta(String propuesta) {
		this.propuesta = propuesta;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return habilitaBotonOficios
	 */
	public boolean isHabilitaBotonOficios() {
		return habilitaBotonOficios;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param habilitaBotonOficios the habilitaBotonOficios to set
	 */
	public void setHabilitaBotonOficios(boolean habilitaBotonOficios) {
		this.habilitaBotonOficios = habilitaBotonOficios;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return habilitaIda
	 */
	public boolean isHabilitaIda() {
		return habilitaIda;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param habilitaIda the habilitaIda to set
	 */
	public void setHabilitaIda(boolean habilitaIda) {
		this.habilitaIda = habilitaIda;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return habilitaIdoPst
	 */
	public boolean isHabilitaIdoPst() {
		return habilitaIdoPst;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param habilitaIdoPst the habilitaIdoPst to set
	 */
	public void setHabilitaIdoPst(boolean habilitaIdoPst) {
		this.habilitaIdoPst = habilitaIdoPst;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return habilitaConcesionario
	 */
	public boolean isHabilitaConcesionario() {
		return habilitaConcesionario;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param habilitaConcesionario the habilitaConcesionario to set
	 */
	public void setHabilitaConcesionario(boolean habilitaConcesionario) {
		this.habilitaConcesionario = habilitaConcesionario;
	}

	public boolean isBotonBuscarRangos() {
		return botonBuscarRangos;
	}

	public void setBotonBuscarRangos(boolean botonBuscarRangos) {
		this.botonBuscarRangos = botonBuscarRangos;
	}

	public boolean isBotonAleatoriaSeriesLibres() {
		return botonAleatoriaSeriesLibres;
	}

	public void setBotonAleatoriaSeriesLibres(boolean botonAleatoriaSeriesLibres) {
		this.botonAleatoriaSeriesLibres = botonAleatoriaSeriesLibres;
	}

	public boolean isBotonAleatoriaSeriesConAsignacion() {
		return botonAleatoriaSeriesConAsignacion;
	}

	public void setBotonAleatoriaSeriesConAsignacion(boolean botonAleatoriaSeriesConAsignacion) {
		this.botonAleatoriaSeriesConAsignacion = botonAleatoriaSeriesConAsignacion;
	}

	public boolean isBotonManualSeriesLibres() {
		return botonManualSeriesLibres;
	}

	public void setBotonManualSeriesLibres(boolean botonManualSeriesLibres) {
		this.botonManualSeriesLibres = botonManualSeriesLibres;
	}

	public boolean isBotonGuardar() {
		return botonGuardar;
	}

	public void setBotonGuardar(boolean botonGuardar) {
		this.botonGuardar = botonGuardar;
	}

	public boolean isBotonSugerir() {
		return botonSugerir;
	}

	public void setBotonSugerir(boolean botonSugerir) {
		this.botonSugerir = botonSugerir;
	}

	public boolean isBotonSeleccionar() {
		return botonSeleccionar;
	}

	public void setBotonSeleccionar(boolean botonSeleccionar) {
		this.botonSeleccionar = botonSeleccionar;
	}

	public CatalogoCodigosPst getCodigoRangos() {
		return codigoRangos;
	}

	public void setCodigoRangos(CatalogoCodigosPst codigoRangos) {
		this.codigoRangos = codigoRangos;
	}

	public CatalogoCodigosPst getCodigoIdoSeleccionado() {
		return codigoIdoSeleccionado;
	}

	public void setCodigoIdoSeleccionado(CatalogoCodigosPst codigoIdoSeleccionado) {
		this.codigoIdoSeleccionado = codigoIdoSeleccionado;
	}

	public List<CatalogoCodigosPst> getCatalogoCodigosPstConcesionario() {
		return catalogoCodigosPstConcesionario;
	}

	public void setCatalogoCodigosPstConcesionario(List<CatalogoCodigosPst> catalogoCodigosPstConcesionario) {
		this.catalogoCodigosPstConcesionario = catalogoCodigosPstConcesionario;
	}
}