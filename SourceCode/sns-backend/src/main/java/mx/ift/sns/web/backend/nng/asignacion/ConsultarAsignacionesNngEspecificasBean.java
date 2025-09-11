package mx.ift.sns.web.backend.nng.asignacion;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import mx.ift.sns.negocio.calendario.ICalendarioService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.SolicitudAsignacionNng;
import mx.ift.sns.modelo.nng.TipoAsignacion;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.lazymodels.SolicitudAsignacionNngEspLazyModel;
import mx.ift.sns.web.backend.util.PaginatorUtil;

/**
 * Gestiona el buscador de solicitudes de Asignación de Numeración No
 * Geográfica.
 */
@ManagedBean(name = "consultarAsignacionesNngEspecificasBean")
@ViewScoped
public class ConsultarAsignacionesNngEspecificasBean implements Serializable {

	/**
	 * Serial UID.
	 */
	private static final long serialVersionUID = 1L;

	/** Logger de la clase . */
	private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarAsignacionesNngEspecificasBean.class);

	/** Identificador del componente de mensajes JSF. */
	private static final String MSG_ID = "MSG_ConsultarAsignacionesNNG";

	/** Consecutivo seleccionado. */
	private String consecutivo;

	/** Proveedor seleccionado. */
	private Proveedor proveedor;

	/** Numero de Oficio. */
	private String numeroOficio;

	/** Clave de servicio. */
	private ClaveServicio claveServicio;

	/** Prefijo del Numero de Oficio. */
	private String prefijo;

	/** Lista de proveedores. */
	private List<Proveedor> listaProveedores;

	/** Lista de Claves de Servicio. */
	private List<ClaveServicio> listaClaves;

	/** Lista estados de la solicitud. */
	private List<EstadoSolicitud> listaEstados;

	/** Lista de tipo de asignción. */
	private List<TipoAsignacion> listaTipoAsignacion;

	/** Model de la tabla de solicitudes. */
	private SolicitudAsignacionNngEspLazyModel solicitudesAsignacionModel;

	/** Fecha asignación desde. */
	private Date fechaDesdeAsignacion;

	/** Fecha asignación hasta. */
	private Date fechaHastaAsignacion;

	/** Fecha solicitud desde. */
	private Date fechaDesdeSolicitud;

	/** Fecha solicitud hasta. */
	private Date fechaHastaSolicitud;

	/** SNA de la serie. */
	private String sna;

	/** Estado de la solicitud. */
	private EstadoSolicitud estadoSeleccionado;

	/** Tipo de asignación. */
	private TipoAsignacion tipoAsignacion;

	/** Cliente. */
	private String cliente;

	/** Activa el campo cliente. */
	private boolean disableCliente = true;

	/** Filtros de busqueda. */
	private FiltroBusquedaSolicitudes filtros;

	/** Registro seleccionado. */
	private SolicitudAsignacionNng registroSeleccionado;

	/** Se encarga de guardar el número de registros por página al cargar la misma.*/
	private int registroPorPagina;

	/**  Folio de la ventanilla electronica, viene siendo el id_tramite_control en la BD */
	private String folioVE;

	/** Tipo de oficio seleccionado (es un objeto tipo destinatario) */
    private TipoDestinatario tipoDestinatarioSeleccionado;

    /** Listado de tipos de oficios. **/
    private List<TipoDestinatario> listaTipoOficios;

	/** Fecha oficio. */
	private Date fechaOficio;


	/** Servicio de Numeración No Geográfica. */
	@EJB(mappedName = "NumeracionNoGeograficaFacade")
	private INumeracionNoGeograficaFacade nngFacade;

	/** Referencia al Bean de Solicitud de Asignaciones . */
	@ManagedProperty("#{solicitudAsignacionNngEspBean}")
	private SolicitudAsignacionNngEspBean solicitudAsignacionNngBean;

	/** Referencia al Bean de Generador Oficios. */
	@ManagedProperty("#{generadorOficiosBean}")
	private GeneradorOficiosBean generadorOficiosBean;

	@EJB(mappedName = "CalendarioService")
	private ICalendarioService calendarioService;



	/** Constructor, por defecto vacío. */
	public ConsultarAsignacionesNngEspecificasBean() {

	}

	/** JSR260, Método invocado al cargar terminar de instanciar el bean. */
	@PostConstruct
	public void init() {

		try {
			// Listado de tipos de oficios
            listaTipoOficios = nngFacade.findAllTiposDestinatarioParaFiltros();

			// Cargamos el combo de proveedores
			listaProveedores = nngFacade.findAllProveedores();
			proveedor = null;

			// Cargamos el prefijo del numero de oficion
			//prefijo = nngFacade.getParamByName(Parametro.PREFIJO);
			//numeroOficio = new String(prefijo);

			// Cargamos el combo de claves de servicio
			listaClaves = nngFacade.findAllClaveServicioActivas();
			claveServicio = null;

			// Cargamos el combo de estados de la solicitud
			listaEstados = nngFacade.findAllEstadosSolicitud();
			estadoSeleccionado = null;
			//valida si viene un folio
			FacesContext context = FacesContext.getCurrentInstance();
			Map<String, String> paramMap = context.getExternalContext().getRequestParameterMap();
			String folioVe = paramMap.get("foliove");
			// Carga Lazy y Filtros de búsqueda
			filtros = new FiltroBusquedaSolicitudes();
			if (Objects.nonNull(folioVe)){
				byte[] decodedBytes = Base64.getDecoder().decode(folioVe);
				String decodedString = new String(decodedBytes);
				filtros.setFolioVE(new BigDecimal(decodedString));
				folioVE= decodedString;
			}else{
				EstadoSolicitud estadoSeleccionadoAux = new EstadoSolicitud();
				estadoSeleccionadoAux.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
				filtros.setEstado(estadoSeleccionadoAux);
			}

			filtros.setResultadosPagina(
					PaginatorUtil.getRegistrosPorPagina(nngFacade, Parametro.REGISTROS_POR_PAGINA_BACK));
			registroPorPagina = filtros.getResultadosPagina();

			solicitudesAsignacionModel = new SolicitudAsignacionNngEspLazyModel(calendarioService);
			solicitudesAsignacionModel.setFiltros(filtros);
			solicitudesAsignacionModel.setService(nngFacade);

			// Cargamos el combo de tipos de asignacion
			listaTipoAsignacion = nngFacade.findAllTipoAsignacion();
			tipoAsignacion = null;

		} catch (Exception e) {
			LOGGER.error("Error inesperado: " + e.getMessage());
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/** Carga la busqueda de solicitudes de asignacion. */
	public void realizarBusqueda() {

		try {
			if (solicitudesAsignacionModel == null) {
				filtros = new FiltroBusquedaSolicitudes();
				solicitudesAsignacionModel = new SolicitudAsignacionNngEspLazyModel(calendarioService);
				solicitudesAsignacionModel.setFiltros(filtros);
				solicitudesAsignacionModel.setService(nngFacade);
			}

			// Resetamos los filtros para evitar que se queden con datos de a busueda
			// anterior
			filtros.clear();
			solicitudesAsignacionModel.clear();

			filtros.setResultadosPagina(
					PaginatorUtil.getRegistrosPorPagina(nngFacade, Parametro.REGISTROS_POR_PAGINA_BACK));

			// Filtro de valor de consecutivo
			if (!StringUtils.isEmpty(consecutivo)) {
				if (StringUtils.isNumeric(consecutivo)) {
					if (StringUtils.length(consecutivo) <= 9) {
						filtros.setConsecutivo(consecutivo);
					} else {

						MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0007);
					}
				} else {
					MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0012);
				}
			}

			// Filtro de valor de folioVE
			if (!StringUtils.isEmpty(folioVE)) {
				filtros.setFolioVE(new BigDecimal(folioVE));
			}

			filtros.setTipoOficio(tipoDestinatarioSeleccionado);
			filtros.setFechaOficio(fechaOficio);

			// Oficio del PST Solicitante
			if (!StringUtils.isEmpty(numeroOficio) && !numeroOficio.equals(prefijo)) {
				filtros.setOficioPstSolicitante(numeroOficio);
			}

			// El resto de parámetros si no se han seleccionado son nulos
			filtros.setNumIniciofchSolicitud(fechaDesdeSolicitud);
			if (fechaDesdeSolicitud != null && fechaHastaSolicitud == null) {
				filtros.setNumFinalfchSolicitud(fechaDesdeSolicitud);
			} else {
				filtros.setNumFinalfchSolicitud(fechaHastaSolicitud);
			}

			filtros.setNumInicioFechaAsignacion(fechaDesdeAsignacion);
			if (fechaDesdeAsignacion != null && fechaHastaAsignacion == null) {
				filtros.setNumFinalFechaAsignacion(fechaDesdeAsignacion);
			} else {
				filtros.setNumFinalFechaAsignacion(fechaHastaAsignacion);
			}

			if (proveedor != null) {
				filtros.setProveedor(proveedor);
			}
			if (estadoSeleccionado != null) {
				filtros.setEstado(estadoSeleccionado);
			}

			filtros.setClaveServicio(claveServicio);

			if (!StringUtils.isEmpty(cliente)) {
				filtros.setCliente(cliente);
			}

			if (!StringUtils.isEmpty(sna)) {
				if (StringUtils.isNumeric(sna)) {
					filtros.setSna(new BigDecimal(sna));
				} else {
					MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0013);
				}
			}

			tipoAsignacion = new TipoAsignacion();
			tipoAsignacion.setCdg(TipoAsignacion.ESPECIFICA);
			filtros.setTipoAsignacion(tipoAsignacion);

			PaginatorUtil.resetPaginacion("FRM_ConsultarAsignacionesNNG:TBL_SolicitudesAsignacion",
					filtros.getResultadosPagina());

			// Comprobamos las fechas de inicio y final
			if ((fechaDesdeSolicitud != null && fechaHastaSolicitud != null)
					&& (fechaHastaSolicitud.before(fechaDesdeSolicitud))) {
				MensajesBean.addErrorMsg(MSG_ID, "La fecha final debe ser mayor o igual a la fecha de inicio", "");
			} else if ((fechaDesdeAsignacion != null && fechaHastaAsignacion != null)
					&& (fechaHastaAsignacion.before(fechaDesdeAsignacion))) {
				MensajesBean.addErrorMsg(MSG_ID, "La fecha final debe ser mayor o igual a la fecha de inicio", "");
			}

		} catch (Exception e) {
			LOGGER.error("Error inesperado: ", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}

	}

	/**
	 * Limpia los datos de busqueda.
	 */
	public void limpiarBusqueda() {

		consecutivo = null;
		fechaDesdeAsignacion = null;
		fechaHastaAsignacion = null;
		fechaDesdeSolicitud = null;
		fechaHastaSolicitud = null;
		sna = null;
		proveedor = null;
		numeroOficio = null;
		claveServicio = null;
		estadoSeleccionado = null;
		tipoAsignacion = null;
		disableCliente = true;
		cliente = null;
		folioVE = null;
		tipoDestinatarioSeleccionado = null;
		fechaOficio = null;
	}

	/**
	 * Habilita el cliente para tipo de asignacion especifica.
	 */
	public void tipoAsignacionChange() {
		if (tipoAsignacion != null && tipoAsignacion.getCdg().equals(TipoAsignacion.ESPECIFICA)) {
			disableCliente = false;
		} else {
			disableCliente = true;
		}
		// Cada vez que se cambia el tipo de asignacion se limpia el cliente
		cliente = null;
	}

	/**
	 * Edita el registro seleccionado.
	 */
	public void editarSolicitud() {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("{}", registroSeleccionado);
		}

		try {
			if (registroSeleccionado != null && solicitudAsignacionNngBean != null) {
				solicitudAsignacionNngBean.cargarSolicitud(registroSeleccionado);

			}
		} catch (Exception e) {
			LOGGER.error("Error inesperado: ", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Método invocado al pulsar sobre el botón 'Editar' en la tabla de solicitudes.
	 * 
	 * @param pSolicitud solicitud
	 */
	public void editarSolicitud(Solicitud pSolicitud) {
		try {
			if (solicitudAsignacionNngBean != null) {
				solicitudAsignacionNngBean.cargarSolicitud((SolicitudAsignacionNng) pSolicitud);
			}
		} catch (Exception e) {
			LOGGER.error("Error inesperado: ", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/***
	 * Método que sirve para mandar a generar un oficio desde la tabla de consulta
	 * de asignaciones NNg
	 * 
	 * @since 07/08/2023
	 * @author Mayra Victoria
	 * @param solicitud
	 */
	public void generaOficio(SolicitudAsignacionNng solicitud) {
		try {
			generadorOficiosBean.limpiarOficio();
			generadorOficiosBean.setsolicitud(solicitud);
			generadorOficiosBean.cargaOficio();
		} catch (Exception e) {
			LOGGER.error("Error inesperado: ", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de
	 * solicitudes.
	 */
	public void eliminarSolicitud() {
		eliminarSolicitud(registroSeleccionado);
	}

	/**
	 * Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de
	 * solicitudes.
	 * 
	 * @param solicitud solicitud
	 */
	public void eliminarSolicitud(SolicitudAsignacionNng solicitud) {

		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("{}", solicitud);
		}

		try {

			if (!nngFacade.isSolicitudWithRangos(solicitud)) {

				EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
				estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);

				solicitud.setEstadoSolicitud(estadoSolicitud);

				solicitud = nngFacade.saveSolicitudAsignacion(solicitud);

				if (estadoSeleccionado == null) {
					EstadoSolicitud estado = new EstadoSolicitud();
					estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
					estadoSeleccionado = estado;
				}

			} else {
				MensajesBean.addErrorMsg(MSG_ID, "No se pueden cancelar solicitudes de asignación"
						+ " con numeraciones en estado asignada o pendiente.", "");
			}
		} catch (@SuppressWarnings("unused") RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);

		} catch (Exception e) {
			LOGGER.error("Error inesperado: ", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de
	 * solicitudes en consulta general.
	 * 
	 * @param solicitud solicitud
	 * @param message   id mensaje
	 */
	public void eliminarSolicitud(SolicitudAsignacionNng solicitud, String message) {

		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("{}", solicitud);
		}

		try {

			if (!nngFacade.isSolicitudWithRangos(solicitud)) {

				EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
				estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);

				solicitud.setEstadoSolicitud(estadoSolicitud);

				solicitud = nngFacade.saveSolicitudAsignacion(solicitud);

				if (estadoSeleccionado == null) {
					EstadoSolicitud estado = new EstadoSolicitud();
					estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
					estadoSeleccionado = estado;
				}

			} else {
				MensajesBean.addErrorMsg(message, "No se pueden cancelar solicitudes de asignación"
						+ " con numeraciones en estado asignada o pendiente.", "");
			}
		} catch (@SuppressWarnings("unused") RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(message, Errores.ERROR_0015);

		} catch (Exception e) {
			LOGGER.error("Error inesperado: ", e);
			MensajesBean.addErrorMsg(message, Errores.ERROR_0004);
		}
	}

	/**
	 * Consecutivo seleccionado.
	 * 
	 * @return consecutivo
	 */
	public String getConsecutivo() {
		return consecutivo;
	}

	/**
	 * Consecutivo seleccionado.
	 * 
	 * @param consecutivo consecutivo to set
	 */
	public void setConsecutivo(String consecutivo) {
		this.consecutivo = consecutivo;
	}

	/**
	 * FolioVE seleccionado.
	 * 
	 * @return folioVE
	 */
	public String getFolioVE() {
		return folioVE;
	}

	/**
	 * FolioVE seleccionado.
	 * 
	 * @param  folioVE to set
	 */
	public void setFolioVE(String folioVE) {
		this.folioVE = folioVE;
	}

	/**
	 * Proveedor seleccionado.
	 * 
	 * @return proveedor
	 */
	public Proveedor getProveedor() {
		return proveedor;
	}

	/**
	 * Proveedor seleccionado.
	 * 
	 * @param proveedor proveedor to set
	 */
	public void setProveedor(Proveedor proveedor) {
		this.proveedor = proveedor;
	}

	/**
	 * Fecha Oficio.
	 * 
	 * @return FechaOficio
	 */
	public Date getFechaOficio() {
		return fechaOficio;
	}

	/**
	 * Fecha Oficio.
	 * 
	 * @param fechaOficio fechaOficio to set
	 */
	public void setFechaOficio(Date fechaOficio) {
		this.fechaOficio = fechaOficio;
	}

	/**
	 * Lista de proveedores.
	 * 
	 * @return listaProveedores
	 */
	public List<Proveedor> getListaProveedores() {
		return listaProveedores;
	}

	/**
	 * Lista de proveedores.
	 * 
	 * @param listaProveedores listaProveedores to set
	 */
	public void setListaProveedores(List<Proveedor> listaProveedores) {
		this.listaProveedores = listaProveedores;
	}

	/**
	 * Numero de Oficio.
	 * 
	 * @return numeroOficio
	 */
	public String getNumeroOficio() {
		return numeroOficio;
	}

	/**
	 * Numero de Oficio.
	 * 
	 * @param numeroOficio numeroOficio to set
	 */
	public void setNumeroOficio(String numeroOficio) {
		this.numeroOficio = numeroOficio;
	}

	/**
	 * Prefijo del Numero de Oficio.
	 * 
	 * @return prefijo
	 */
	public String getPrefijo() {
		return prefijo;
	}

	/**
	 * Prefijo del Numero de Oficio.
	 * 
	 * @param prefijo prefijo to set
	 */
	public void setPrefijo(String prefijo) {
		this.prefijo = prefijo;
	}

	/**
	 * Fecha asignación desde.
	 * 
	 * @return fechaDesdeAsignacion
	 */
	public Date getFechaDesdeAsignacion() {
		return fechaDesdeAsignacion;
	}

	/**
	 * Fecha asignación desde.
	 * 
	 * @param fechaDesdeAsignacion fechaDesdeAsignacion to set
	 */
	public void setFechaDesdeAsignacion(Date fechaDesdeAsignacion) {
		this.fechaDesdeAsignacion = fechaDesdeAsignacion;
	}

	/**
	 * Fecha asignación hasta.
	 * 
	 * @return fechaHastaAsignacion
	 */
	public Date getFechaHastaAsignacion() {
		return fechaHastaAsignacion;
	}

	/**
	 * Fecha asignación hasta.
	 * 
	 * @param fechaHastaAsignacion fechaHastaAsignacion to set
	 */
	public void setFechaHastaAsignacion(Date fechaHastaAsignacion) {
		this.fechaHastaAsignacion = fechaHastaAsignacion;
	}

	/**
	 * Clave de servicio.
	 * 
	 * @return claveServicio
	 */
	public ClaveServicio getClaveServicio() {
		return claveServicio;
	}

	/**
	 * Clave de servicio.
	 * 
	 * @param claveServicio claveServicio to set
	 */
	public void setClaveServicio(ClaveServicio claveServicio) {
		this.claveServicio = claveServicio;
	}

	/**
	 * Fecha solicitud desde.
	 * 
	 * @return fechaDesdeSolicitud
	 */
	public Date getFechaDesdeSolicitud() {
		return fechaDesdeSolicitud;
	}

	/**
	 * Fecha solicitud desde.
	 * 
	 * @param fechaDesdeSolicitud fechaDesdeSolicitud to set
	 */
	public void setFechaDesdeSolicitud(Date fechaDesdeSolicitud) {
		this.fechaDesdeSolicitud = fechaDesdeSolicitud;
	}

	/**
	 * Fecha solicitud hasta.
	 * 
	 * @return fechaHastaSolicitud
	 */
	public Date getFechaHastaSolicitud() {
		return fechaHastaSolicitud;
	}

	/**
	 * Fecha solicitud hasta.
	 * 
	 * @param fechaHastaSolicitud fechaHastaSolicitud to set
	 */
	public void setFechaHastaSolicitud(Date fechaHastaSolicitud) {
		this.fechaHastaSolicitud = fechaHastaSolicitud;
	}

	/**
	 * SNA de la serie.
	 * 
	 * @return sna
	 */
	public String getSna() {
		return sna;
	}

	/**
	 * SNA de la serie.
	 * 
	 * @param sna sna to set
	 */
	public void setSna(String sna) {
		this.sna = sna;
	}

	/**
	 * Tipo de asignación.
	 * 
	 * @return tipoAsignacion
	 */
	public TipoAsignacion getTipoAsignacion() {
		return tipoAsignacion;
	}

	/**
	 * Tipo de asignación.
	 * 
	 * @param tipoAsignacion tipoAsignacion to set
	 */
	public void setTipoAsignacion(TipoAsignacion tipoAsignacion) {
		this.tipoAsignacion = tipoAsignacion;
	}

	/**
	 * Lista de tipo de asignción.
	 * 
	 * @return listaTipoAsignacion
	 */
	public List<TipoAsignacion> getListaTipoAsignacion() {
		return listaTipoAsignacion;
	}

	/**
	 * Lista de tipo de asignción.
	 * 
	 * @param listaTipoAsignacion listaTipoAsignacion to set
	 */
	public void setListaTipoAsignacion(List<TipoAsignacion> listaTipoAsignacion) {
		this.listaTipoAsignacion = listaTipoAsignacion;
	}

	/**
	 * Cliente.
	 * 
	 * @return cliente
	 */
	public String getCliente() {
		return cliente;
	}

	/**
	 * Cliente.
	 * 
	 * @param cliente cliente to set
	 */
	public void setCliente(String cliente) {
		this.cliente = cliente;
	}

	/**
	 * Model de la tabla de solicitudes.
	 * 
	 * @return solicitudesAsignacionModel
	 */
	public SolicitudAsignacionNngEspLazyModel getSolicitudesAsignacionModel() {
		return solicitudesAsignacionModel;
	}

	/**
	 * Model de la tabla de solicitudes.
	 * 
	 * @param solicitudesAsignacionModel solicitudesAsignacionModel to set
	 */
	public void setSolicitudesAsignacionModel(SolicitudAsignacionNngEspLazyModel solicitudesAsignacionModel) {
		this.solicitudesAsignacionModel = solicitudesAsignacionModel;
	}

	/**
	 * Filtros de busqueda.
	 * 
	 * @return filtros
	 */
	public FiltroBusquedaSolicitudes getFiltros() {
		return filtros;
	}

	/**
	 * Filtros de busqueda.
	 * 
	 * @param filtros filtros to set
	 */
	public void setFiltros(FiltroBusquedaSolicitudes filtros) {
		this.filtros = filtros;
	}

	/**
	 * Activa el campo cliente.
	 * 
	 * @return disableCliente
	 */
	public boolean isDisableCliente() {
		return disableCliente;
	}

	/**
	 * Activa el campo cliente.
	 * 
	 * @param disableCliente disableCliente to set
	 */
	public void setDisableCliente(boolean disableCliente) {
		this.disableCliente = disableCliente;
	}

	/**
	 * Lista estados de la solicitud.
	 * 
	 * @return listaEstados
	 */
	public List<EstadoSolicitud> getListaEstados() {
		return listaEstados;
	}

	/**
	 * Lista estados de la solicitud.
	 * 
	 * @param listaEstados listaEstados to set
	 */
	public void setListaEstados(List<EstadoSolicitud> listaEstados) {
		this.listaEstados = listaEstados;
	}

	/**
	 * Estado de la solicitud.
	 * 
	 * @return estadoSeleccionado
	 */
	public EstadoSolicitud getEstadoSeleccionado() {
		return estadoSeleccionado;
	}

	/**
	 * Estado de la solicitud.
	 * 
	 * @param estadoSeleccionado estadoSeleccionado to set
	 */
	public void setEstadoSeleccionado(EstadoSolicitud estadoSeleccionado) {
		this.estadoSeleccionado = estadoSeleccionado;
	}

	/**
	 * Lista de Claves de Servicio.
	 * 
	 * @return listaClaves
	 */
	public List<ClaveServicio> getListaClaves() {
		return listaClaves;
	}

	/**
	 * Lista de Claves de Servicio.
	 * 
	 * @param listaClaves listaClaves to set
	 */
	public void setListaClaves(List<ClaveServicio> listaClaves) {
		this.listaClaves = listaClaves;
	}

	/**
	 * Registro seleccionado.
	 * 
	 * @return registroSeleccionado
	 */
	public SolicitudAsignacionNng getRegistroSeleccionado() {
		return registroSeleccionado;
	}

	/**
	 * Registro seleccionado.
	 * 
	 * @param registroSeleccionado registroSeleccionado to set
	 */
	public void setRegistroSeleccionado(SolicitudAsignacionNng registroSeleccionado) {
		this.registroSeleccionado = registroSeleccionado;
	}

	/**
	 * Referencia al Bean de Solicitud de Asignaciones.
	 * 
	 * @return solicitudAsignacionNngBean
	 */
	public SolicitudAsignacionNngEspBean getSolicitudAsignacionNngBean() {
		return solicitudAsignacionNngBean;
	}

	/**
	 * Referencia al Bean de Solicitud de Asignaciones.
	 * 
	 * @param solicitudAsignacionNngBean solicitudAsignacionNngBean to set
	 */
	public void setSolicitudAsignacionNngBean(SolicitudAsignacionNngEspBean solicitudAsignacionNngBean) {
		this.solicitudAsignacionNngBean = solicitudAsignacionNngBean;
	}

	/**
	 * Obtiene el valor del número de elementos por página de la tabla de
	 * resultados.
	 * 
	 * @return the registroPorPagina
	 */
	public int getRegistroPorPagina() {
		return registroPorPagina;
	}

	/**
	 * Establece el valor del número de elementos por página de la tabla de
	 * resultados.
	 * 
	 * @param registroPorPagina the registroPorPagina to set
	 */
	public void setRegistroPorPagina(int registroPorPagina) {
		this.registroPorPagina = registroPorPagina;
	}

	/**
	 * Generador de oficios comun.
	 * 
	 * @return generadorOficiosBean
	 */
	public GeneradorOficiosBean getGeneradorOficiosBean() {
		return generadorOficiosBean;
	}

	/**
	 * Generador de oficios comun.
	 * 
	 * @param generadorOficiosBean
	 */
	public void setGeneradorOficiosBean(GeneradorOficiosBean generadorOficiosBean) {
		this.generadorOficiosBean = generadorOficiosBean;
	}

	/**
	 * @return the tipoDestinatarioSeleccionado
	 */
	public TipoDestinatario getTipoDestinatarioSeleccionado() {
		return tipoDestinatarioSeleccionado;
	}

	/**
	 * @param tipoDestinatarioSeleccionado the tipoDestinatarioSeleccionado to set
	 */
	public void setTipoDestinatarioSeleccionado(TipoDestinatario tipoDestinatarioSeleccionado) {
		this.tipoDestinatarioSeleccionado = tipoDestinatarioSeleccionado;
	}

	/**
	 * @return the listaTipoOficios
	 */
	public List<TipoDestinatario> getListaTipoOficios() {
		return listaTipoOficios;
	}

	/**
	 * @param listaTipoOficios the listaTipoOficios to set
	 */
	public void setListaTipoOficios(List<TipoDestinatario> listaTipoOficios) {
		this.listaTipoOficios = listaTipoOficios;
	}

	
}
