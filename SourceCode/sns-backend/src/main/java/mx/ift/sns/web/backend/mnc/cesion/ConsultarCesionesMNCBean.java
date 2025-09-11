package mx.ift.sns.web.backend.mnc.cesion;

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
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.SolicitudCesionMNC;
import mx.ift.sns.modelo.mnc.cesion.DetalleConsultaCesionMNC;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.mnc.ICodigoMNCFacade;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.lazymodels.SolicitudCesionMncConsultaLazyModel;
import mx.ift.sns.web.backend.util.PaginatorUtil;

/** Bean asociado a la búsqueda de Solicitudes de cesión de códigos de red móvil. */
@ManagedBean(name = "consultarCesionesMNCBean")
@ViewScoped
public class ConsultarCesionesMNCBean implements Serializable {
	
	/** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarCesionesMNCBean.class);

	/** Serialización. */
	private static final long serialVersionUID = -4407712194673364947L;

	/** Id de errores. */
    private static final String MSG_ID = "MSG_CesionMNC";

    /** Número de Consecutivo. */
    private String consecutivo;

    /** Folio de la ventanilla electronica **/
    private String folioVE;
    
    /** Proveedor seleccionado para la búsqueda. */
    private Proveedor pstCedenteSeleccionado;

    /** Proveedor cesionario seleccionado. */
    private Proveedor pstCesionarioSeleccionado;
    
    /** Catálogo de proveedores. */
    private List<Proveedor> listaProveedores;
    
    /** Búsqueda por oficio del proveedor solicitante. */
    private String oficioPstSolicitante;
    
    /** Prefijo para la búsqueda de oficios. */
    private String prefijoOficio;
    
    /** Rango inicial de búsqueda para fecha de Solicitud. */
    private Date fechaDesdeSolicitud;

    /** Rango final de búsqueda para fecha de Solicitud. */
    private Date fechaHastaSolicitud;

    /** Indica si el campo de búsqueda 'fecha hasta' está habilitado. */
    private boolean fechaHastaSolicitudHabilitada;

    /** Rango inicial de búsqueda para fecha de Implementación de Solicitud. */
    private Date fechaDesdeImplementacion;

    /** Rango final de búsqueda para fecha de Implementación de Solicitud. */
    private Date fechaHastaImplementacion;

    /** Indica si el campo de búsqueda 'fecha hasta' está habilitado. */
    private boolean fechaHastaImplHabilitada;

    /** Estatus de solicitud seleccionado para la búsqueda. */
    private EstadoSolicitud estatusSeleccionado;

    /** Catálogo de estatus de solicitud. */
    private List<EstadoSolicitud> listaEstatus;

    /** Tipo de oficio seleccionado (es un objeto tipo destinatario) */
    private TipoDestinatario tipoOficioSeleccionado;

    /** Listado de tipos de oficios. **/
    private List<TipoDestinatario> listaTipoOficios;

    /** Fecha oficio */
    private Date fechaOficio;

    /** MNC completo o una parte (la inicial) que corresponde a uno o varios de los codigos solicitados */
    private String mnc;
    
    /** Filtros de búsqueda de Solicitudes. */
    private FiltroBusquedaSolicitudesMNC filtros;

    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;

    /** Modelo Lazy para carga de solicitudes de cesión. */
    private SolicitudCesionMncConsultaLazyModel solicitudesCesionModel;

    /** Objeto auxiliar para el caso de la cancelacion, es uno de los registros que se quiere cancelar. */
    private DetalleConsultaCesionMNC registroSeleccionado;


    /** Servicio de CodigoMNC. */
    @EJB(mappedName = "CodigoMNCFacade")
    private ICodigoMNCFacade mncFacade;

    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;

    /** Referencia al Bean de Solicitud de Asignación CPSI. */
    @ManagedProperty("#{solicitudCesionMNCBean}")
    private SolicitudCesionMNCBean solicitudCesionBean;

    /**
     * Iniciamos variables y cargamos listas
     * @throws Exception error en inicio
     **/
    @PostConstruct
    public void init() throws Exception {

    	try {

	        // Listado de proveedores de servicio
	        listaProveedores = mncFacade.findAllProveedores();

	        // Listado de tipos de oficios
            listaTipoOficios = mncFacade.findAllTiposDestinatarioParaFiltros();

	        // Plantilla de oficio PST Solicitante
	        prefijoOficio = mncFacade.getParamByName(Parametro.PREFIJO);
	        oficioPstSolicitante = new String(prefijoOficio);

	        // Listado de estado de solicitudes
	        listaEstatus = mncFacade.findAllEstadosSolicitud();

	        //Inicializamos filtros
	        filtros = new FiltroBusquedaSolicitudesMNC();
	       
	        filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(mncFacade,
	                Parametro.REGISTROS_POR_PAGINA_BACK));
	        registroPorPagina = filtros.getResultadosPagina();
	        
	      //valida si viene un folio PGAJ
            FacesContext context = FacesContext.getCurrentInstance();
            Map<String, String> paramMap = context.getExternalContext().getRequestParameterMap();
            String folioVe = paramMap.get("foliove");
            
            if (Objects.nonNull(folioVe)){
                byte[] decodedBytes = Base64.getDecoder().decode(folioVe);
                String decodedString = new String(decodedBytes);
                filtros.setFolioVE(new Integer(decodedString));
                folioVE= decodedString;
            }else{
                EstadoSolicitud estadoSeleccionadoAux = new EstadoSolicitud();
                estadoSeleccionadoAux.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
                filtros.setEstado(estadoSeleccionadoAux);
            }
            
            
            
            // Carga Lazy y Filtros de búsqueda PGAJ
            filtros = new FiltroBusquedaSolicitudesMNC();
            if (Objects.nonNull(folioVe)){
                byte[] decodedBytes = Base64.getDecoder().decode(folioVe);
                String decodedString = new String(decodedBytes);
                filtros.setFolioVE(new Integer(decodedString));
                folioVE= decodedString;
                
            }else{
            	
                filtros.setIdEstadoSolicitud(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
            }
	        
	        //Iniciamos el objeto de la tabla lazy
	        solicitudesCesionModel = new SolicitudCesionMncConsultaLazyModel();
	        solicitudesCesionModel.setFiltros(filtros);
	        solicitudesCesionModel.setFacade(mncFacade);
	        
	        
    	} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /** Método invocado al pulsar el botón 'buscar' sobre el buscador de solicitudes. */
    public void realizarBusqueda() {
    	
    	try {
    		
    		if (solicitudesCesionModel == null) {
                filtros = new FiltroBusquedaSolicitudesMNC();
                solicitudesCesionModel = new SolicitudCesionMncConsultaLazyModel();
                solicitudesCesionModel.setFiltros(filtros);
                solicitudesCesionModel.setFacade(mncFacade);
            }
    	
	    	// Resetamos los filtros y objeto lazy
	        filtros.clear();
	        solicitudesCesionModel.clear();
	        
	        //Seteamos el numero de registros por pagina
	        filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(mncFacade,
	                Parametro.REGISTROS_POR_PAGINA_BACK));
	
	        // Filtro de valor de consecutivo
	        if (!StringUtils.isEmpty(consecutivo)) {
	            if (StringUtils.isNumeric(consecutivo)) {
	                if (StringUtils.length(consecutivo) <= 9) {
	                    filtros.setConsecutivo(Integer.valueOf(consecutivo));
	                } else {
	                    MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0007), "");
	                }
	            } else {
	                MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0007), "");
	            }
	        }

	        //Filtro de Folio VE
	        if (!StringUtils.isEmpty(folioVE)) { // el método valida que no sea nulo o vacio
	            filtros.setFolioVE(Integer.valueOf(folioVE));
	        }

	        //Filtro pst cedente
	        if (pstCedenteSeleccionado != null) {
	        	filtros.setIdPSTSolicitante(pstCedenteSeleccionado.getId().intValue());
	        }

	        //Filtro pst cesionario
	        if (pstCesionarioSeleccionado != null) {
	        	filtros.setIdPSTCesionario(pstCesionarioSeleccionado.getId().intValue());
	        }
	        
	        //Filtro de Número de Oficio
	        if (!StringUtils.isEmpty(oficioPstSolicitante)) {
	            if (oficioPstSolicitante.equals(prefijoOficio)) {
	                // no hacemos nada
	                LOGGER.debug("oficio = prefijo");
	            } else if (StringUtils.length(oficioPstSolicitante) <= Oficio.LONGITUD_NUM_OFICIO) {
	
	                filtros.setOficioPstSolicitante(oficioPstSolicitante);
	            } else {
	                MensajesBean.addErrorMsg(MSG_ID,
	                        "El campo 'Número de oficio' ha de tener un formato máximo de 30 dígitos", "");
	            }
	        }
	        
	        //Filtros de fechas (si no se han seleccionado son nulos)
	        filtros.setFechaSolicitudDesde(fechaDesdeSolicitud);
	        filtros.setFechaSolicitudHasta(fechaHastaSolicitud);
	        filtros.setFechaImplementacionDesde(fechaDesdeImplementacion);
	        filtros.setFechaImplementacionHasta(fechaHastaImplementacion);
	        filtros.setFechaOficio(fechaOficio);

	        //Filtro de codigo de red movil
	        if (!StringUtils.isEmpty(mnc)) { // el método valida que no sea nulo o vacio
	            filtros.setIdMnc(Integer.valueOf(mnc));
	        }

	        //Filtro del estado de la solicitud
	        if (estatusSeleccionado != null) {
	        	filtros.setIdEstadoSolicitud(estatusSeleccionado.getCodigo());
	        }

	        //Filtro del tipo de oficios de la solicitud
	        if (tipoOficioSeleccionado != null) {
	        	filtros.setIdTipoDestinatario(Integer.valueOf(tipoOficioSeleccionado.getCdg()));
	        }

	        PaginatorUtil.resetPaginacion("FRM_ConsultarCesionesMNC:TBL_SolicitudesCesion",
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
    	this.solicitudesCesionModel = null;
    	this.consecutivo = null;
    	this.folioVE = null;
    	this.pstCedenteSeleccionado = null;
    	this.pstCesionarioSeleccionado = null;
    	this.oficioPstSolicitante = new String(prefijoOficio);
    	this.fechaDesdeSolicitud = null;
        this.fechaHastaSolicitud  = null;
        this.fechaHastaSolicitudHabilitada = false;
        this.fechaDesdeImplementacion = null;
        this.fechaHastaImplementacion = null;
        this.fechaHastaImplHabilitada = false;
        this.fechaOficio = null;
        this.mnc = null;
        this.estatusSeleccionado = null;
        this.registroSeleccionado = null;
        this.tipoOficioSeleccionado = null;
    }

    /** Habilita el campo de fecha Solicitud hasta en función del campo fecha Solicitud inicio. */
    public void habilitarFechaHastaSolicitud() {
        fechaHastaSolicitudHabilitada = (fechaDesdeSolicitud != null);
    }

    /** Habilita el campo de fecha Implementación hasta en función del campo fecha Implementación inicio. */
    public void habilitarFechaHastaImplementacion() {
        fechaHastaImplHabilitada = (fechaDesdeImplementacion != null);
    }

    /**
     * Método para mandar llamar la ventana de oficios
     * 
     * @param idSolicitud: Identificador de la solicitud
     */
    public void generaOficio(BigDecimal idSolicitud) {
        try {
        	
        	SolicitudCesionMNC solicitudCesion = mncFacade.getSolicitudCesionById(idSolicitud);
        	
            generadorOficiosBean.limpiarOficio();
            generadorOficiosBean.setsolicitud((Solicitud)solicitudCesion);
            generadorOficiosBean.cargaOficio();
            
            // Mostramos la modal.
            RequestContext context = RequestContext.getCurrentInstance();
            context.execute("PF('modalOficioTramite').show()");
        } catch (Exception e) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /** Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de solicitudes. */
    public void eliminarSolicitud() {

        try {

            if (!registroSeleccionado.isCancelarDisponible()) {
            	MensajesBean.addErrorMsg(MSG_ID, "No se puede cancelar una solicitud en estado: "
                        + registroSeleccionado.getEstatus(), "");
            	return;
            }
                
            String mensaje = mncFacade.cancelarSolicitudCesion(new BigDecimal(registroSeleccionado.getConsecutivo()));
            
            if (mensaje.isEmpty()) {
            	MensajesBean.addInfoMsg(MSG_ID, "Solicitud " + registroSeleccionado.getConsecutivo() + " cancelada.", "");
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
            if (registroSeleccionado != null && solicitudCesionBean != null) {
            	SolicitudCesionMNC solicitud =
                		mncFacade.getSolicitudCesionAndCesionesSolicitadasById(new BigDecimal(registroSeleccionado.getConsecutivo()));
            	solicitudCesionBean.cargarSolicitud(solicitud);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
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
	 * @return the pstCedenteSeleccionado
	 */
	public Proveedor getPstCedenteSeleccionado() {
		return pstCedenteSeleccionado;
	}

	/**
	 * @param pstCedenteSeleccionado the pstCedenteSeleccionado to set
	 */
	public void setPstCedenteSeleccionado(Proveedor pstCedenteSeleccionado) {
		this.pstCedenteSeleccionado = pstCedenteSeleccionado;
	}

	/**
	 * @return the pstCesionarioSeleccionado
	 */
	public Proveedor getPstCesionarioSeleccionado() {
		return pstCesionarioSeleccionado;
	}

	/**
	 * @param pstCesionarioSeleccionado the pstCesionarioSeleccionado to set
	 */
	public void setPstCesionarioSeleccionado(Proveedor pstCesionarioSeleccionado) {
		this.pstCesionarioSeleccionado = pstCesionarioSeleccionado;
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
	 * @return the fechaHastaSolicitudHabilitada
	 */
	public boolean isFechaHastaSolicitudHabilitada() {
		return fechaHastaSolicitudHabilitada;
	}

	/**
	 * @param fechaHastaSolicitudHabilitada the fechaHastaSolicitudHabilitada to set
	 */
	public void setFechaHastaSolicitudHabilitada(boolean fechaHastaSolicitudHabilitada) {
		this.fechaHastaSolicitudHabilitada = fechaHastaSolicitudHabilitada;
	}

	/**
	 * @return the fechaDesdeImplementacion
	 */
	public Date getFechaDesdeImplementacion() {
		return fechaDesdeImplementacion;
	}

	/**
	 * @param fechaDesdeImplementacion the fechaDesdeImplementacion to set
	 */
	public void setFechaDesdeImplementacion(Date fechaDesdeImplementacion) {
		this.fechaDesdeImplementacion = fechaDesdeImplementacion;
	}

	/**
	 * @return the fechaHastaImplementacion
	 */
	public Date getFechaHastaImplementacion() {
		return fechaHastaImplementacion;
	}

	/**
	 * @param fechaHastaImplementacion the fechaHastaImplementacion to set
	 */
	public void setFechaHastaImplementacion(Date fechaHastaImplementacion) {
		this.fechaHastaImplementacion = fechaHastaImplementacion;
	}

	/**
	 * @return the fechaHastaImplHabilitada
	 */
	public boolean isFechaHastaImplHabilitada() {
		return fechaHastaImplHabilitada;
	}

	/**
	 * @param fechaHastaImplHabilitada the fechaHastaImplHabilitada to set
	 */
	public void setFechaHastaImplHabilitada(boolean fechaHastaImplHabilitada) {
		this.fechaHastaImplHabilitada = fechaHastaImplHabilitada;
	}

	/**
	 * @return the listaEstatus
	 */
	public List<EstadoSolicitud> getListaEstatus() {
		return listaEstatus;
	}

	/**
	 * @param listaEstatus the listaEstatus to set
	 */
	public void setListaEstatus(List<EstadoSolicitud> listaEstatus) {
		this.listaEstatus = listaEstatus;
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
	 * @return the mnc
	 */
	public String getMnc() {
		return mnc;
	}

	/**
	 * @param mnc the mnc to set
	 */
	public void setMnc(String mnc) {
		this.mnc = mnc;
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
	 * @return the solicitudesCesionModel
	 */
	public SolicitudCesionMncConsultaLazyModel getSolicitudesCesionModel() {
		return solicitudesCesionModel;
	}

	/**
	 * @param solicitudesCesionModel the solicitudesCesionModel to set
	 */
	public void setSolicitudesCesionModel(SolicitudCesionMncConsultaLazyModel solicitudesCesionModel) {
		this.solicitudesCesionModel = solicitudesCesionModel;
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
	 * @return the registroSeleccionado
	 */
	public DetalleConsultaCesionMNC getRegistroSeleccionado() {
		return registroSeleccionado;
	}

	/**
	 * @param registroSeleccionado the registroSeleccionado to set
	 */
	public void setRegistroSeleccionado(DetalleConsultaCesionMNC registroSeleccionado) {
		this.registroSeleccionado = registroSeleccionado;
	}

	/**
	 * @return the solicitudCesionBean
	 */
	public SolicitudCesionMNCBean getSolicitudCesionBean() {
		return solicitudCesionBean;
	}

	/**
	 * @param solicitudCesionBean the solicitudCesionBean to set
	 */
	public void setSolicitudCesionBean(SolicitudCesionMNCBean solicitudCesionBean) {
		this.solicitudCesionBean = solicitudCesionBean;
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
