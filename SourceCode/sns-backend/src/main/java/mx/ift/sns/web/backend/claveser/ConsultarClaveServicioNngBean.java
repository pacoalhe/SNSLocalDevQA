package mx.ift.sns.web.backend.claveser;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesClavesServicio;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.lazymodels.SolicitudClaveServicioNngLazyModel;
import mx.ift.sns.web.backend.util.PaginatorUtil;

@ManagedBean(name = "consultarClaveServicioNngBean")
@ViewScoped
public class ConsultarClaveServicioNngBean implements Serializable {

	/** Numero serializable*/
	private static final long serialVersionUID = -895194767400623344L;

	/** Logger. */
	private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarClaveServicioNngBean.class);

	/** Id del mensajes. */
	private static final String MSG_ID = "MSG_ConsultarClaveServicioNNG";
	
    /** Número de Consecutivo. */
    private String consecutivo;
    
    /** Folio de la ventanilla electronica **/
    private String folioVE;
 
    /** Lista de proveedores. */
    private List<Proveedor> listProveedores;

    /** PST Seleccionado. */
    private Proveedor provSeleccionado;

    /** Lista con estados de la solicitud */
    private List<EstadoSolicitud> listEstadoSolicitud;

    /** Estatus seleccionado de la solicitud */
    private EstadoSolicitud estatusSeleccionado;

    /** Lista con las claves de servicio generadas */
    private List<ClaveServicio> listClaveServicio;

    /** Claves de servicio seleccionada */
    private ClaveServicio claveServicioSeleccionada;

	/** Tipo de oficio seleccionado (es un objeto tipo destinatario) */
    private TipoDestinatario tipoOficioSeleccionado;

    /** Listado de tipos de oficios. */
    private List<TipoDestinatario> listaTipoOficios;

    /** Estatus de la clave seleccionado */
    private String idEstatusClave;
	
	/** Model de la tabla de solicitudes. */
	private SolicitudClaveServicioNngLazyModel solicitudesClaveServicioModel;
	
	/** Filtros de busqueda. */
	private FiltroBusquedaSolicitudesClavesServicio filtros;

	/** Se encarga de guardar el número de registros por página al cargar la misma. */
	private int registroPorPagina;

	/** Fecha asignación desde. */
	private Date fechaDesdeCreacion;

	/** Fecha asignación hasta. */
	private Date fechaHastaCreacion;

	/** Fecha asignación desde. */
	private Date fechaDesdeModificacion;

	/** Fecha asignación hasta. */
	private Date fechaHastaModificacion;

	/** Fecha solicitud desde. */
	private Date fechaDesdeBaja;

	/** Fecha solicitud hasta. */
	private Date fechaHastaBaja;

	/** Fecha solicitud desde. */
	private Date fechaDesdeSolicitud;

	/** Fecha solicitud hasta. */
	private Date fechaHastaSolicitud;

	/** Fecha oficio */
    private Date fechaOficio;

	/** Registro seleccionado. */
	private DetalleConsultaClaveServicioNng registroSeleccionado;
	
	/** Búsqueda por oficio del proveedor solicitante. */
    private String oficioPstSolicitante = "";

    /** Prefijo para la búsqueda de oficios. */
    private String prefijoOficio;


	/** Servicio de Numeración No Geográfica. */
	@EJB(mappedName = "NumeracionNoGeograficaFacade")
	private INumeracionNoGeograficaFacade nngFacade;

	/** Referencia al Bean de Solicitud de Asignaciones . */
	@ManagedProperty("#{solicitudClaveServicioNngBean}")
	private SolicitudClaveServicioNngBean solicitudClaveServicioNngBean;

	/** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;


	/** Constructor. */
	public ConsultarClaveServicioNngBean() {
	}

	/** Inicializa el Bean. */
	@PostConstruct
	public void init() {
		try {
			FacesContext context = FacesContext.getCurrentInstance();
			Map<String, String> paramMap = context.getExternalContext().getRequestParameterMap();
			String folioVe = paramMap.get("foliove");

			// Listado de proveedores de servicio
			listProveedores = nngFacade.findAllProveedoresActivos();
			// Listado de estado de solicitudes
			listEstadoSolicitud = nngFacade.findAllEstadosSolicitud();
			// Listado de claves de servicio
			listClaveServicio = nngFacade.findAllClaveServicio();
			// Listado de tipos de oficios
            listaTipoOficios = nngFacade.findAllTiposDestinatarioParaFiltros();
			
			EstadoSolicitud estatusInicial = new EstadoSolicitud();
			estatusInicial.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
	
			// Carga Lazy y Filtros de búsqueda.
			filtros = new FiltroBusquedaSolicitudesClavesServicio();
			filtros.setEstadoSolicitiud(estatusInicial);	
			filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(nngFacade,
	                Parametro.REGISTROS_POR_PAGINA_BACK));
			registroPorPagina = filtros.getResultadosPagina();
			if (Objects.nonNull(folioVe)){
				LOGGER.debug("FOLIO VE: "+folioVe);
				byte[] decodedBytes = Base64.getDecoder().decode(folioVe);
				String decodedString = new String(decodedBytes);
				filtros.setFolioVE(new BigDecimal(decodedString));
				folioVE= decodedString;

			}
			solicitudesClaveServicioModel = new SolicitudClaveServicioNngLazyModel();
			solicitudesClaveServicioModel.setFiltros(filtros);
			solicitudesClaveServicioModel.setService(nngFacade);
			
            
            // Plantilla de oficio PST Solicitante
            prefijoOficio = nngFacade.getParamByName(Parametro.PREFIJO);
            oficioPstSolicitante = new String(prefijoOficio);
			
		} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
	}

	public void realizarBusqueda() {

        try {
            if (solicitudesClaveServicioModel == null) {
            	filtros = new FiltroBusquedaSolicitudesClavesServicio();
            	solicitudesClaveServicioModel = new SolicitudClaveServicioNngLazyModel();
                solicitudesClaveServicioModel.setFiltros(filtros);
                solicitudesClaveServicioModel.setService(nngFacade);
            }

            // Resetamos los filtros
            filtros.clear();
            solicitudesClaveServicioModel.clear();

            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(nngFacade,
                    Parametro.REGISTROS_POR_PAGINA_BACK));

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

            if (!StringUtils.isEmpty(folioVE)) { // el método valida que no sea nulo o vacio
                filtros.setFolioVE(new BigDecimal(folioVE));
            }
            
            // Oficio del PST Solicitante
            if (!StringUtils.isEmpty(oficioPstSolicitante) && !oficioPstSolicitante.equals(prefijoOficio)) {
                filtros.setOficioPstSolicitante(oficioPstSolicitante);
            }
            
            if (!StringUtils.isEmpty(idEstatusClave)) {
            	Estatus estatusClave = new Estatus();
            	estatusClave.setCdg(idEstatusClave);
            	filtros.setEstatusClave(estatusClave);
            }

            filtros.setProveedor(provSeleccionado);
            filtros.setEstadoSolicitiud(estatusSeleccionado);
            filtros.setClaveServicio(claveServicioSeleccionada);
            filtros.setTipoOficio(tipoOficioSeleccionado);
            
            filtros.setFechaOficio(fechaOficio);
            filtros.setFechaSolicitudDesde(fechaDesdeSolicitud);
            filtros.setFechaSolicitudHasta(fechaHastaSolicitud);
            filtros.setFechaCreacionDesde(fechaDesdeCreacion);
            filtros.setFechaCreacionHasta(fechaHastaCreacion);
            filtros.setFechaModificacionDesde(fechaDesdeModificacion);
            filtros.setFechaModificacionHasta(fechaHastaModificacion);
            filtros.setFechaBajaDesde(fechaDesdeBaja);
            filtros.setFechaBajaHasta(fechaHastaBaja);
            
            PaginatorUtil.resetPaginacion("FRM_ConsultaClaveServicio:TBLGN_consultaclaveservicio",
                    filtros.getResultadosPagina());

        } catch (Exception e) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Error inesperado: " + e.getMessage());
                LOGGER.error("Error inesperado: " + e);
                e.printStackTrace();
            }
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

	/** Método invocado al pulsar el botón 'limpiar' sobre el buscador de solicitudes. */
	public void limpiarBusqueda() {
		this.solicitudesClaveServicioModel = null;
		this.idEstatusClave = null;
		this.fechaDesdeCreacion = null;
		this.fechaHastaCreacion = null;
		this.fechaDesdeModificacion = null;
		this.fechaHastaModificacion = null;
		this.fechaDesdeBaja = null;
		this.fechaHastaBaja = null;
		this.fechaDesdeSolicitud = null;
		this.fechaHastaSolicitud = null;
		this.consecutivo = null;
		this.oficioPstSolicitante = new String(prefijoOficio);
		this.folioVE = null;
		this.registroSeleccionado = null;
		this.provSeleccionado = null;
		this.estatusSeleccionado = null;
		this.claveServicioSeleccionada = null;
		this.fechaOficio = null;
        this.tipoOficioSeleccionado = null;
	}

	/**
	 * Edita el registro seleccionado.
	 */
	public void editarSolicitud() {

		try {

			solicitudClaveServicioNngBean.cargarSolicitud(registroSeleccionado.getSolicitud());

		} catch (Exception e) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}
	
	/** 
     * Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de solicitudes. 
     */
    public void eliminarSolicitud() {

    	try {
    		
    		if (!registroSeleccionado.isCancelarDisponible()) {
            	MensajesBean.addErrorMsg(MSG_ID, "No se puede cancelar una solicitud en estado: "
                        + registroSeleccionado.getEstatus(), "");
            	return;
            }
                
            String mensaje = nngFacade.cancelarSolicitudClaveServicio(registroSeleccionado.getSolicitud().getId());

            if (mensaje.isEmpty()) {
            	MensajesBean.addInfoMsg(MSG_ID, "Solicitud " + registroSeleccionado.getSolicitud().getId() + " cancelada.", "");
            } else {
            	MensajesBean.addErrorMsg(MSG_ID, mensaje, "");
            }

    	} catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Método para mandar llamar la ventana de oficios
     * 
     * @param solicitud: Identificador de la solicitud
     */
    public void generaOficio(SolicitudClaveServicioNng solicitud) {
        try {

        	generadorOficiosBean.limpiarOficio();
            generadorOficiosBean.setsolicitud((Solicitud)solicitud);
            generadorOficiosBean.cargaOficio();

            // Mostramos la modal.
            RequestContext context = RequestContext.getCurrentInstance();
            context.execute("PF('modalOficioTramite').show()");
        } catch (Exception e) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

	/**
	 * @return the consecutivo
	 */
	public String getConsecutivo() {
		return consecutivo;
	}

	/**
	 * @param consecutivo the consecutivo to set
	 */
	public void setConsecutivo(String consecutivo) {
		this.consecutivo = consecutivo;
	}

	/**
	 * @return the folioVE
	 */
	public String getFolioVE() {
		return folioVE;
	}

	/**
	 * @param folioVE the folioVE to set
	 */
	public void setFolioVE(String folioVE) {
		this.folioVE = folioVE;
	}

	/**
	 * @return the solicitudesClaveServicioModel
	 */
	public SolicitudClaveServicioNngLazyModel getSolicitudesClaveServicioModel() {
		return solicitudesClaveServicioModel;
	}

	/**
	 * @param solicitudesClaveServicioModel the solicitudesClaveServicioModel to set
	 */
	public void setSolicitudesClaveServicioModel(SolicitudClaveServicioNngLazyModel solicitudesClaveServicioModel) {
		this.solicitudesClaveServicioModel = solicitudesClaveServicioModel;
	}

	/**
	 * @return the filtros
	 */
	public FiltroBusquedaSolicitudesClavesServicio getFiltros() {
		return filtros;
	}

	/**
	 * @param filtros the filtros to set
	 */
	public void setFiltros(FiltroBusquedaSolicitudesClavesServicio filtros) {
		this.filtros = filtros;
	}

	/**
	 * @return the nngFacade
	 */
	public INumeracionNoGeograficaFacade getNngFacade() {
		return nngFacade;
	}

	/**
	 * @param nngFacade the nngFacade to set
	 */
	public void setNngFacade(INumeracionNoGeograficaFacade nngFacade) {
		this.nngFacade = nngFacade;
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
	 * @return the fechaDesdeCreacion
	 */
	public Date getFechaDesdeCreacion() {
		return fechaDesdeCreacion;
	}

	/**
	 * @param fechaDesdeCreacion the fechaDesdeCreacion to set
	 */
	public void setFechaDesdeCreacion(Date fechaDesdeCreacion) {
		this.fechaDesdeCreacion = fechaDesdeCreacion;
	}

	/**
	 * @return the fechaHastaCreacion
	 */
	public Date getFechaHastaCreacion() {
		return fechaHastaCreacion;
	}

	/**
	 * @param fechaHastaCreacion the fechaHastaCreacion to set
	 */
	public void setFechaHastaCreacion(Date fechaHastaCreacion) {
		this.fechaHastaCreacion = fechaHastaCreacion;
	}

	/**
	 * @return the fechaDesdeModificacion
	 */
	public Date getFechaDesdeModificacion() {
		return fechaDesdeModificacion;
	}

	/**
	 * @param fechaDesdeModificacion the fechaDesdeModificacion to set
	 */
	public void setFechaDesdeModificacion(Date fechaDesdeModificacion) {
		this.fechaDesdeModificacion = fechaDesdeModificacion;
	}

	/**
	 * @return the fechaHastaModificacion
	 */
	public Date getFechaHastaModificacion() {
		return fechaHastaModificacion;
	}

	/**
	 * @param fechaHastaModificacion the fechaHastaModificacion to set
	 */
	public void setFechaHastaModificacion(Date fechaHastaModificacion) {
		this.fechaHastaModificacion = fechaHastaModificacion;
	}

	/**
	 * @return the fechaDesdeBaja
	 */
	public Date getFechaDesdeBaja() {
		return fechaDesdeBaja;
	}

	/**
	 * @param fechaDesdeBaja the fechaDesdeBaja to set
	 */
	public void setFechaDesdeBaja(Date fechaDesdeBaja) {
		this.fechaDesdeBaja = fechaDesdeBaja;
	}

	/**
	 * @return the fechaHastaBaja
	 */
	public Date getFechaHastaBaja() {
		return fechaHastaBaja;
	}

	/**
	 * @param fechaHastaBaja the fechaHastaBaja to set
	 */
	public void setFechaHastaBaja(Date fechaHastaBaja) {
		this.fechaHastaBaja = fechaHastaBaja;
	}

	/**
	 * @return the fechaDesdeSolicitud
	 */
	public Date getFechaDesdeSolicitud() {
		return fechaDesdeSolicitud;
	}

	/**
	 * @param fechaDesdeSolicitud the fechaDesdeSolicitud to set
	 */
	public void setFechaDesdeSolicitud(Date fechaDesdeSolicitud) {
		this.fechaDesdeSolicitud = fechaDesdeSolicitud;
	}

	/**
	 * @return the fechaHastaSolicitud
	 */
	public Date getFechaHastaSolicitud() {
		return fechaHastaSolicitud;
	}

	/**
	 * @param fechaHastaSolicitud the fechaHastaSolicitud to set
	 */
	public void setFechaHastaSolicitud(Date fechaHastaSolicitud) {
		this.fechaHastaSolicitud = fechaHastaSolicitud;
	}

	/**
	 * @return the solicitudClaveServicioNngBean
	 */
	public SolicitudClaveServicioNngBean getSolicitudClaveServicioNngBean() {
		return solicitudClaveServicioNngBean;
	}

	/**
	 * @param solicitudClaveServicioNngBean the solicitudClaveServicioNngBean to set
	 */
	public void setSolicitudClaveServicioNngBean(SolicitudClaveServicioNngBean solicitudClaveServicioNngBean) {
		this.solicitudClaveServicioNngBean = solicitudClaveServicioNngBean;
	}

	/**
	 * @return the registroSeleccionado
	 */
	public DetalleConsultaClaveServicioNng getRegistroSeleccionado() {
		return registroSeleccionado;
	}

	/**
	 * @param registroSeleccionado the registroSeleccionado to set
	 */
	public void setRegistroSeleccionado(DetalleConsultaClaveServicioNng registroSeleccionado) {
		this.registroSeleccionado = registroSeleccionado;
	}

	/**
	 * @return the generadorOficiosBean
	 */
	public GeneradorOficiosBean getGeneradorOficiosBean() {
		return generadorOficiosBean;
	}

	/**
	 * @param generadorOficiosBean the generadorOficiosBean to set
	 */
	public void setGeneradorOficiosBean(GeneradorOficiosBean generadorOficiosBean) {
		this.generadorOficiosBean = generadorOficiosBean;
	}

	/**
	 * @return the tipoOficioSeleccionado
	 */
	public TipoDestinatario getTipoOficioSeleccionado() {
		return tipoOficioSeleccionado;
	}

	/**
	 * @param tipoOficioSeleccionado the tipoOficioSeleccionado to set
	 */
	public void setTipoOficioSeleccionado(TipoDestinatario tipoOficioSeleccionado) {
		this.tipoOficioSeleccionado = tipoOficioSeleccionado;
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

	/**
	 * @return the fechaOficio
	 */
	public Date getFechaOficio() {
		return fechaOficio;
	}

	/**
	 * @param fechaOficio the fechaOficio to set
	 */
	public void setFechaOficio(Date fechaOficio) {
		this.fechaOficio = fechaOficio;
	}

	/**
	 * @return the oficioPstSolicitante
	 */
	public String getOficioPstSolicitante() {
		return oficioPstSolicitante;
	}

	/**
	 * @param oficioPstSolicitante the oficioPstSolicitante to set
	 */
	public void setOficioPstSolicitante(String oficioPstSolicitante) {
		this.oficioPstSolicitante = oficioPstSolicitante;
	}

	/**
	 * @return the prefijoOficio
	 */
	public String getPrefijoOficio() {
		return prefijoOficio;
	}

	/**
	 * @param prefijoOficio the prefijoOficio to set
	 */
	public void setPrefijoOficio(String prefijoOficio) {
		this.prefijoOficio = prefijoOficio;
	}

	/**
	 * @return the listProveedores
	 */
	public List<Proveedor> getListProveedores() {
		return listProveedores;
	}

	/**
	 * @param listProveedores the listProveedores to set
	 */
	public void setListProveedores(List<Proveedor> listProveedores) {
		this.listProveedores = listProveedores;
	}

	/**
	 * @return the provSeleccionado
	 */
	public Proveedor getProvSeleccionado() {
		return provSeleccionado;
	}

	/**
	 * @param provSeleccionado the provSeleccionado to set
	 */
	public void setProvSeleccionado(Proveedor provSeleccionado) {
		this.provSeleccionado = provSeleccionado;
	}

	/**
	 * @return the listEstadoSolicitud
	 */
	public List<EstadoSolicitud> getListEstadoSolicitud() {
		return listEstadoSolicitud;
	}

	/**
	 * @param listEstadoSolicitud the listEstadoSolicitud to set
	 */
	public void setListEstadoSolicitud(List<EstadoSolicitud> listEstadoSolicitud) {
		this.listEstadoSolicitud = listEstadoSolicitud;
	}

	/**
	 * @return the estatusSeleccionado
	 */
	public EstadoSolicitud getEstatusSeleccionado() {
		return estatusSeleccionado;
	}

	/**
	 * @param estatusSeleccionado the estatusSeleccionado to set
	 */
	public void setEstatusSeleccionado(EstadoSolicitud estatusSeleccionado) {
		this.estatusSeleccionado = estatusSeleccionado;
	}

	/**
	 * @return the listClaveServicio
	 */
	public List<ClaveServicio> getListClaveServicio() {
		return listClaveServicio;
	}

	/**
	 * @param listClaveServicio the listClaveServicio to set
	 */
	public void setListClaveServicio(List<ClaveServicio> listClaveServicio) {
		this.listClaveServicio = listClaveServicio;
	}

	/**
	 * @return the claveServicioSeleccionada
	 */
	public ClaveServicio getClaveServicioSeleccionada() {
		return claveServicioSeleccionada;
	}

	/**
	 * @param claveServicioSeleccionada the claveServicioSeleccionada to set
	 */
	public void setClaveServicioSeleccionada(ClaveServicio claveServicioSeleccionada) {
		this.claveServicioSeleccionada = claveServicioSeleccionada;
	}

	/**
	 * @return the idEstatusClave
	 */
	public String getIdEstatusClave() {
		return idEstatusClave;
	}

	/**
	 * @param idEstatusClave the idEstatusClave to set
	 */
	public void setIdEstatusClave(String idEstatusClave) {
		this.idEstatusClave = idEstatusClave;
	}

}
