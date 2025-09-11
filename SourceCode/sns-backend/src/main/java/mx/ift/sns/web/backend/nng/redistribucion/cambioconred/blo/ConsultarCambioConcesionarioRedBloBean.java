package mx.ift.sns.web.backend.nng.redistribucion.cambioconred.blo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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

import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesRedistNng;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedBloNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedEspNng;
import mx.ift.sns.modelo.nng.cambiored.DetalleConsultaCambioRedBloNng;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.lazymodels.SolicitudCambioRedBloNngLazyModel;
import mx.ift.sns.web.backend.util.PaginatorUtil;

@ManagedBean(name = "consultarCambioConcesionarioRedBloBean")
@ViewScoped
public class ConsultarCambioConcesionarioRedBloBean implements Serializable {


	/** Serialización. */
	private static final long serialVersionUID = 6591781152932859092L;

	/** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarCambioConcesionarioRedBloBean.class);

    /** Id del mensajes. */
    private static final String MSG_ID = "MSG_CambioAsignatarioConcesionarioRed";

    /** Número de Consecutivo. */
    private String consecutivo;

    /** Folio de la ventanilla electronica **/
    private String folioVE;

    /** Proveedor seleccionado. */
    private Proveedor proveedor;

    /** Catálogo de proveedores. */
    private List<Proveedor> listaProveedores;

    /** Cliente **/
    private String cliente;

    /** Número de oficio para la búsqueda. */
    private String numeroOficio;

    /** Prefijo del Numero de Oficio. */
    private String prefijo;

    /** Estado de solicitud seleccionado para la búsqueda. */
    private EstadoSolicitud estadoSeleccionado;

    /** Catálogo de estados de solicitud. */
    private List<EstadoSolicitud> listaEstados;

    /** Fecha solicitud desde. */
    private Date fechaDesdeSolicitud;

    /** Fecha solicitud hasta. */
    private Date fechaHastaSolicitud;

    /** Fecha redistribucion desde. */
    private Date fechaDesdeRedistribucion;

    /** Fecha redistribucion hasta. */
    private Date fechaHastaRedistribucion;

    /** Indica si el campo 'Fecha Hasta' de Redistribución está habilitado. */
    private boolean fechaRedistHastaHabilitada;

    /** Identificador clave de servicio. */
    private String claveServicio;

    /** Listado de claves de servicio. */
    private List<ClaveServicio> listaClavesServicio;

    /** Identificador de numeración de serie. */
    private String sna;

    /** Tipo de oficio seleccionado (es un objeto tipo destinatario) */
    private TipoDestinatario tipoOficioSeleccionado;

    /** Listado de tipos de oficios. **/
    private List<TipoDestinatario> listaTipoOficios;

    /** Fecha oficio */
    private Date fechaOficio;

    /** Filtros de búsqueda de Solicitudes. */
    private FiltroBusquedaSolicitudesRedistNng filtros;
  
    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;

    /** Modelo Lazy para carga de solicitudes de integración de ido. */
    private SolicitudCambioRedBloNngLazyModel solicitudesCambioRedNngModel;

    /** Se utiliza de auxiliar en el proceso de cancelación */
    private DetalleConsultaCambioRedBloNng solicitudSeleccionada;


    /** Servicio de Numeración Geográfica. */
    @EJB(mappedName = "NumeracionNoGeograficaFacade")
    private INumeracionNoGeograficaFacade nngService;

    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;

    /** Referencia al Bean de Solicitud de cambio de IDO NN. */
    @ManagedProperty("#{solicitudCambioConRedBloAsignatarioBean}")
    private SolicitudCambioConRedBloAsignatarioBean solicitudCambioConRedBloAsignatarioBean;
    

    /** Inicializa el Bean. */
    @PostConstruct
    public void init() {
    	try {

	        // Listado de proveedores de servicio
            listaProveedores = nngService.findAllProveedoresActivos();

            // Listado de tipos de oficios
            listaTipoOficios = nngService.findAllTiposDestinatarioParaFiltros();

	        // Plantilla de oficio PST Solicitante
            prefijo = nngService.getParamByName(Parametro.PREFIJO);
            numeroOficio = new String(prefijo);

            // Listado de estado de solicitudes
            listaEstados = nngService.findAllEstadosSolicitud();
            
            // Lista de claves de servicio activas.
            listaClavesServicio = nngService.findAllClaveServicioActivas();
            
            //Inicializamos filtros
            filtros = new FiltroBusquedaSolicitudesRedistNng();
            //filtros.setIdEstadoSolicitud(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
            
            //valida si viene un folio
            FacesContext context = FacesContext.getCurrentInstance();
            Map<String, String> paramMap = context.getExternalContext().getRequestParameterMap();
            String folioVe = paramMap.get("foliove");
            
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
            
            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(nngService,
	                Parametro.REGISTROS_POR_PAGINA_BACK));
            registroPorPagina = filtros.getResultadosPagina();
    		
            //Iniciamos el objeto de la tabla lazy
            solicitudesCambioRedNngModel = new SolicitudCambioRedBloNngLazyModel();
            solicitudesCambioRedNngModel.setFiltros(filtros);
            solicitudesCambioRedNngModel.setService(nngService);
            
            
    	} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Método invocado al pulsar el botón 'buscar' sobre el buscador de solicitudes.
     */
    public void realizarBusqueda() {

    	try {
    		if (solicitudesCambioRedNngModel == null) {
                filtros = new FiltroBusquedaSolicitudesRedistNng();
                solicitudesCambioRedNngModel = new SolicitudCambioRedBloNngLazyModel();
                solicitudesCambioRedNngModel.setFiltros(filtros);
                solicitudesCambioRedNngModel.setService(nngService);
            }

    		// Resetamos los filtros y objeto lazy
	        filtros.clear();
	        solicitudesCambioRedNngModel.clear();

	        //Seteamos el numero de registros por pagina
	        filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(nngService,
                    Parametro.REGISTROS_POR_PAGINA_BACK));

	        // Filtro de valor de consecutivo
	        if (!StringUtils.isEmpty(consecutivo)) {
	            if (StringUtils.isNumeric(consecutivo)) {
	                if (StringUtils.length(consecutivo) <= 9) {
	                    filtros.setConsecutivo(consecutivo);
	                } else {
	                    MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0007), "");
	                }
	            } else {
	                MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0007), "");
	            }
	        }

	        // Filtro de Número de Oficio
	        if (!StringUtils.isEmpty(numeroOficio)) {
	            if (numeroOficio.equals(prefijo)) {
	                // no hacemos nada
	                LOGGER.debug("oficio = prefijo");
	            } else if (StringUtils.length(numeroOficio) <= Oficio.LONGITUD_NUM_OFICIO) {
	
	                filtros.setOficioPstSolicitante(numeroOficio);
	            } else {
	                MensajesBean.addErrorMsg(MSG_ID,
	                        "El campo 'Número de oficio' ha de tener un formato máximo de 30 dígitos", "");
	            }
	        }
	        
	        if (estadoSeleccionado != null) {
	        	filtros.setIdEstadoSolicitud(estadoSeleccionado.getCodigo());
	        }
	        
	        if (proveedor != null) {
	        	filtros.setIdPSTSolicitante(proveedor.getId().intValue());
	        }

	        if (!StringUtils.isEmpty(folioVE)) { // el método valida que no sea nulo o vacio
	            filtros.setFolioVE(new BigDecimal(folioVE));
	        }

	        if ((fechaDesdeSolicitud != null && fechaHastaSolicitud != null)
	                && (fechaHastaSolicitud.before(fechaDesdeSolicitud))) {
	            MensajesBean.addErrorMsg(MSG_ID,
	                    "La fecha final de solicitud debe ser mayor o igual a la fecha de inicio", "");
	        }

	        if ((fechaDesdeRedistribucion != null && fechaHastaRedistribucion != null)
	                && (fechaHastaRedistribucion.before(fechaDesdeRedistribucion))) {
	            MensajesBean.addErrorMsg(MSG_ID,
	                    "La fecha final debe de asignación ser mayor o igual a la fecha de inicio", "");
	        }
	        
	        // El resto de parámetros si no se han seleccionado son nulos
	        filtros.setFechaSolicitudDesde(fechaDesdeSolicitud);
	        filtros.setFechaSolicitudHasta(fechaHastaSolicitud);
	        filtros.setFechaAsignacionDesde(fechaDesdeRedistribucion);
	        filtros.setFechaAsignacionHasta(fechaHastaRedistribucion);
	        filtros.setFechaOficio(fechaOficio);
	        
	        if (!StringUtils.isEmpty(sna)) {
	        	filtros.setSna(new BigDecimal(sna));
	        }

	        if (!StringUtils.isEmpty(claveServicio)) {
	        	filtros.setClaveServicio(new BigDecimal(claveServicio));
	        }

	        if (!StringUtils.isEmpty(cliente)) {
	        	filtros.setCliente(cliente);
	        }
	        
	        //Filtro del tipo de oficios de la solicitud
	        if (tipoOficioSeleccionado != null) {
	        	filtros.setIdTipoDestinatario(Integer.valueOf(tipoOficioSeleccionado.getCdg()));
	        }

	        PaginatorUtil.resetPaginacion("FRM_ConsultarIntegracionConcesionarioRed:TBL_SolicitudesCambioConRed",
	                filtros.getResultadosPagina());
	        
    	} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Método invocado al pulsar el botón 'limpiar' sobre el buscador de solicitudes.
     */
    public void limpiarBusqueda() {
    	this.solicitudesCambioRedNngModel = null;
        this.consecutivo = null;
        this.folioVE = null;
        this.proveedor = null;
        this.cliente = null;
        this.numeroOficio = new String(prefijo);
        this.estadoSeleccionado = null;
        this.fechaDesdeSolicitud = null;
        this.fechaHastaSolicitud = null;
        this.fechaDesdeRedistribucion = null;
        this.fechaHastaRedistribucion = null;
        this.fechaRedistHastaHabilitada = false;
        this.claveServicio = null;
        this.sna = null;
        this.fechaOficio = null;
        this.tipoOficioSeleccionado = null;
    }

    /**
     * Método para mandar llamar la ventana de oficios
     * 
     * @param idSolicitud: Identificador de la solicitud
     */
    public void generaOficio(BigDecimal idSolicitud) {
        try {

        	SolicitudIntegracionCIRRedEspNng solicitud = nngService.getSolicitudCambioConRedEspNngById(idSolicitud);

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
     * Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de solicitudes. 
     */
    public void eliminarSolicitud() {

    	try {

    		if (!solicitudSeleccionada.isCancelarDisponible()) {
    			MensajesBean.addErrorMsg(MSG_ID, "No se puede cancelar una solicitud en estado: "
                        + solicitudSeleccionada.getEstatus(), "");
            	return;
    		}

    		String mensaje = nngService.cancelarSolicitudCambioRedEspNng(new BigDecimal(solicitudSeleccionada.getConsecutivo()));

    		if (mensaje.isEmpty()) {
    			MensajesBean.addInfoMsg(MSG_ID, "Solicitud " + solicitudSeleccionada.getConsecutivo() + " cancelada.", "");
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

    /** Método invocado al pulsar sobre el botón 'Editar' en la tabla de solicitudes. */
    public void editarSolicitud() {
        try {
        	if (solicitudSeleccionada != null && solicitudCambioConRedBloAsignatarioBean != null) {
        		SolicitudIntegracionCIRRedBloNng solicitud =
        				nngService.getSolicitudCambioConRedBloNngById(new BigDecimal(solicitudSeleccionada.getConsecutivo()));
        		solicitudCambioConRedBloAsignatarioBean.cargarSolicitud(solicitud);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Habilita el campo 'Fecha Hasta' de Solicitud si procede. */
    public void habilitarFechaRedistHasta() {
        fechaRedistHastaHabilitada = (fechaDesdeRedistribucion != null);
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
	 * @return the proveedor
	 */
	public Proveedor getProveedor() {
		return proveedor;
	}

	/**
	 * @param proveedor the proveedor to set
	 */
	public void setProveedor(Proveedor proveedor) {
		this.proveedor = proveedor;
	}

	/**
	 * @return the listaProveedores
	 */
	public List<Proveedor> getListaProveedores() {
		return listaProveedores;
	}

	/**
	 * @param listaProveedores the listaProveedores to set
	 */
	public void setListaProveedores(List<Proveedor> listaProveedores) {
		this.listaProveedores = listaProveedores;
	}

	/**
	 * @return the cliente
	 */
	public String getCliente() {
		return cliente;
	}

	/**
	 * @param cliente the cliente to set
	 */
	public void setCliente(String cliente) {
		this.cliente = cliente;
	}

	/**
	 * @return the numeroOficio
	 */
	public String getNumeroOficio() {
		return numeroOficio;
	}

	/**
	 * @param numeroOficio the numeroOficio to set
	 */
	public void setNumeroOficio(String numeroOficio) {
		this.numeroOficio = numeroOficio;
	}

	/**
	 * @return the prefijo
	 */
	public String getPrefijo() {
		return prefijo;
	}

	/**
	 * @param prefijo the prefijo to set
	 */
	public void setPrefijo(String prefijo) {
		this.prefijo = prefijo;
	}

	/**
	 * @return the estadoSeleccionado
	 */
	public EstadoSolicitud getEstadoSeleccionado() {
		return estadoSeleccionado;
	}

	/**
	 * @param estadoSeleccionado the estadoSeleccionado to set
	 */
	public void setEstadoSeleccionado(EstadoSolicitud estadoSeleccionado) {
		this.estadoSeleccionado = estadoSeleccionado;
	}

	/**
	 * @return the listaEstados
	 */
	public List<EstadoSolicitud> getListaEstados() {
		return listaEstados;
	}

	/**
	 * @param listaEstados the listaEstados to set
	 */
	public void setListaEstados(List<EstadoSolicitud> listaEstados) {
		this.listaEstados = listaEstados;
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
	 * @return the fechaDesdeRedistribucion
	 */
	public Date getFechaDesdeRedistribucion() {
		return fechaDesdeRedistribucion;
	}

	/**
	 * @param fechaDesdeRedistribucion the fechaDesdeRedistribucion to set
	 */
	public void setFechaDesdeRedistribucion(Date fechaDesdeRedistribucion) {
		this.fechaDesdeRedistribucion = fechaDesdeRedistribucion;
	}

	/**
	 * @return the fechaHastaRedistribucion
	 */
	public Date getFechaHastaRedistribucion() {
		return fechaHastaRedistribucion;
	}

	/**
	 * @param fechaHastaRedistribucion the fechaHastaRedistribucion to set
	 */
	public void setFechaHastaRedistribucion(Date fechaHastaRedistribucion) {
		this.fechaHastaRedistribucion = fechaHastaRedistribucion;
	}

	/**
	 * @return the fechaRedistHastaHabilitada
	 */
	public boolean isFechaRedistHastaHabilitada() {
		return fechaRedistHastaHabilitada;
	}

	/**
	 * @param fechaRedistHastaHabilitada the fechaRedistHastaHabilitada to set
	 */
	public void setFechaRedistHastaHabilitada(boolean fechaRedistHastaHabilitada) {
		this.fechaRedistHastaHabilitada = fechaRedistHastaHabilitada;
	}

	/**
	 * @return the claveServicio
	 */
	public String getClaveServicio() {
		return claveServicio;
	}

	/**
	 * @param claveServicio the claveServicio to set
	 */
	public void setClaveServicio(String claveServicio) {
		this.claveServicio = claveServicio;
	}

	/**
	 * @return the listaClavesServicio
	 */
	public List<ClaveServicio> getListaClavesServicio() {
		return listaClavesServicio;
	}

	/**
	 * @param listaClavesServicio the listaClavesServicio to set
	 */
	public void setListaClavesServicio(List<ClaveServicio> listaClavesServicio) {
		this.listaClavesServicio = listaClavesServicio;
	}

	/**
	 * @return the sna
	 */
	public String getSna() {
		return sna;
	}

	/**
	 * @param sna the sna to set
	 */
	public void setSna(String sna) {
		this.sna = sna;
	}

	/**
	 * @return the filtros
	 */
	public FiltroBusquedaSolicitudesRedistNng getFiltros() {
		return filtros;
	}

	/**
	 * @param filtros the filtros to set
	 */
	public void setFiltros(FiltroBusquedaSolicitudesRedistNng filtros) {
		this.filtros = filtros;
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
	 * @return the solicitudesCambioRedNngModel
	 */
	public SolicitudCambioRedBloNngLazyModel getSolicitudesCambioRedNngModel() {
		return solicitudesCambioRedNngModel;
	}

	/**
	 * @param solicitudesCambioRedNngModel the solicitudesCambioRedNngModel to set
	 */
	public void setSolicitudesCambioRedNngModel(SolicitudCambioRedBloNngLazyModel solicitudesCambioRedNngModel) {
		this.solicitudesCambioRedNngModel = solicitudesCambioRedNngModel;
	}

	/**
	 * @return the solicitudSeleccionada
	 */
	public DetalleConsultaCambioRedBloNng getSolicitudSeleccionada() {
		return solicitudSeleccionada;
	}

	/**
	 * @param solicitudSeleccionada the solicitudSeleccionada to set
	 */
	public void setSolicitudSeleccionada(DetalleConsultaCambioRedBloNng solicitudSeleccionada) {
		this.solicitudSeleccionada = solicitudSeleccionada;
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
	 * @return the solicitudCambioConRedBloAsignatarioBean
	 */
	public SolicitudCambioConRedBloAsignatarioBean getSolicitudCambioConRedBloAsignatarioBean() {
		return solicitudCambioConRedBloAsignatarioBean;
	}

	/**
	 * @param solicitudCambioConRedBloAsignatarioBean the solicitudCambioConRedBloAsignatarioBean to set
	 */
	public void setSolicitudCambioConRedBloAsignatarioBean(
			SolicitudCambioConRedBloAsignatarioBean solicitudCambioConRedBloAsignatarioBean) {
		this.solicitudCambioConRedBloAsignatarioBean = solicitudCambioConRedBloAsignatarioBean;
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

}
