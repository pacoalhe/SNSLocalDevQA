package mx.ift.sns.web.backend.mnc.asignacion;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import org.apache.commons.lang3.StringUtils;
import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.SolicitudAsignacionMNC;
import mx.ift.sns.modelo.mnc.asignacion.DetalleConsultaAsignacionMNC;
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
import mx.ift.sns.web.backend.lazymodels.SolicitudAsignacionMncConsultaLazyModel;
import mx.ift.sns.web.backend.util.PaginatorUtil;


/** Bean asociado a la búsqueda de Solicitudes de asignación de códigos de red móvil. */
@ManagedBean(name = "consultarAsignacionesMNCBean")
@ViewScoped
public class ConsultarAsignacionesMNCBean implements Serializable {

	/** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarAsignacionesMNCBean.class);

    /** Serialización. */
	private static final long serialVersionUID = 4483699615379408875L;
	
	/** Id de errores. */
    private static final String MSG_ID = "MSG_AsignacionesMNC";
    
    /** Número de Consecutivo. */
    private String consecutivo;

    /** Folio de la ventanilla electronica **/
    private String folioVE;
    
    /** Proveedor seleccionado. */
    private Proveedor proveedor;
    
    /** Catálogo de proveedores. */
    private List<Proveedor> listaProveedores;
    
    /** Número de oficio para la búsqueda. */
    private String numeroOficio;
    
    /** Prefijo del Numero de Oficio. */
    private String prefijo;
    
    /** Estado de solicitud seleccionado para la búsqueda. */
    private EstadoSolicitud estadoSeleccionado;

    /** Catálogo de estados de solicitud. */
    private List<EstadoSolicitud> listaEstados;

    /** Tipo de oficio seleccionado (es un objeto tipo destinatario) */
    private TipoDestinatario tipoOficioSeleccionado;

    /** Listado de tipos de oficios. **/
    private List<TipoDestinatario> listaTipoOficios;

    /** Fecha oficio */
    private Date fechaOficio;

    /** Fecha solicitud desde. */
    private Date fechaDesdeSolicitud;

    /** Fecha solicitud hasta. */
    private Date fechaHastaSolicitud;
    
    /** Fecha asignación desde. */
    private Date fechaDesdeAsignacion;

    /** Fecha asignación hasta. */
    private Date fechaHastaAsignacion;

    /** Filtros de búsqueda de Solicitudes. */
    private FiltroBusquedaSolicitudesMNC filtros;

    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;
    
    /** Modelo Lazy para carga de solicitudes de asignación. */
    private SolicitudAsignacionMncConsultaLazyModel solicitudesAsignacionModel;

    /** Se utiliza de auxiliar en el proceso de cancelación */
    private DetalleConsultaAsignacionMNC solicitudSeleccionada;
    
    
    /** Servicio de CodigoMNC. */
    @EJB(mappedName = "CodigoMNCFacade")
    private ICodigoMNCFacade mncFacade;
    
    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;
    
    /** Referencia al Bean de Solicitud de Asignación CPSI. */
    @ManagedProperty("#{solicitudAsignacionMNCBean}")
    private SolicitudAsignacionMNCBean solicitudAsignacionBean;
    
    
    /**
     * Iniciamos la listaAsignacion y la lista proveedores y cargamos los combos.
     * @throws Exception error en inicio
     **/
    @PostConstruct
    public void init() throws Exception {

    	try {
	        
	     	// Cargamos el combo de proveedores
	        listaProveedores = mncFacade.findAllProveedores();

	        // Listado de tipos de oficios
            listaTipoOficios = mncFacade.findAllTiposDestinatarioParaFiltros();

	        // Cargamos el prefijo del numero de oficion
	        prefijo = mncFacade.getParamByName(Parametro.PREFIJO);
	        numeroOficio = new String(prefijo);
	        
	        // Cargamos el combo de estados de la solicitud
	        listaEstados = mncFacade.findAllEstadosSolicitud();
			//valida si viene un folio
			FacesContext context = FacesContext.getCurrentInstance();
			Map<String, String> paramMap = context.getExternalContext().getRequestParameterMap();
			String folioVe = paramMap.get("foliove");


			//Inicializamos filtros
	        filtros = new FiltroBusquedaSolicitudesMNC();
			if (Objects.nonNull(folioVe)){
				byte[] decodedBytes = Base64.getDecoder().decode(folioVe);
				String decodedString = new String(decodedBytes);
				filtros.setFolioVE(Integer.valueOf(decodedString));
				folioVE= decodedString;
			}else{
				filtros.setIdEstadoSolicitud(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
			}
	        filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(mncFacade,
	                Parametro.REGISTROS_POR_PAGINA_BACK));
	        registroPorPagina = filtros.getResultadosPagina();

	        //Iniciamos el objeto de la tabla lazy
	        solicitudesAsignacionModel = new SolicitudAsignacionMncConsultaLazyModel();
	        solicitudesAsignacionModel.setFiltros(filtros);
	        solicitudesAsignacionModel.setFacade(mncFacade);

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

    		if (solicitudesAsignacionModel == null) {
                filtros = new FiltroBusquedaSolicitudesMNC();
                solicitudesAsignacionModel = new SolicitudAsignacionMncConsultaLazyModel();
                solicitudesAsignacionModel.setFiltros(filtros);
                solicitudesAsignacionModel.setFacade(mncFacade);
            }
    	
	    	// Resetamos los filtros y objeto lazy
	        filtros.clear();
	        solicitudesAsignacionModel.clear();
	        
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
	            filtros.setFolioVE(Integer.valueOf(folioVE));
	        }
	        
	        if ((fechaDesdeSolicitud != null && fechaHastaSolicitud != null)
	                && (fechaHastaSolicitud.before(fechaDesdeSolicitud))) {
	            MensajesBean.addErrorMsg(MSG_ID,
	                    "La fecha final de solicitud debe ser mayor o igual a la fecha de inicio", "");
	        }
	
	        if ((fechaDesdeAsignacion != null && fechaHastaAsignacion != null)
	                && (fechaHastaAsignacion.before(fechaDesdeAsignacion))) {
	            MensajesBean.addErrorMsg(MSG_ID,
	                    "La fecha final debe de asignación ser mayor o igual a la fecha de inicio", "");
	        }
	        
	        //Filtro del tipo de oficios de la solicitud
	        if (tipoOficioSeleccionado != null) {
	        	filtros.setIdTipoDestinatario(Integer.valueOf(tipoOficioSeleccionado.getCdg()));
	        }
	        
	        // El resto de parámetros si no se han seleccionado son nulos
	        filtros.setFechaSolicitudDesde(fechaDesdeSolicitud);
	        filtros.setFechaSolicitudHasta(fechaHastaSolicitud);
	        filtros.setFechaAsignacionDesde(fechaDesdeAsignacion);
	        filtros.setFechaAsignacionHasta(fechaHastaAsignacion);
	        filtros.setFechaOficio(fechaOficio);
	        
	        PaginatorUtil.resetPaginacion("FRM_ConsultarAsignacionesMNC:TBL_SolicitudesAsignacion",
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
    	this.solicitudesAsignacionModel = null;
        this.consecutivo = null;
        this.folioVE = null;
        this.proveedor = null;
        this.fechaDesdeAsignacion = null;
        this.fechaHastaAsignacion = null;
        this.fechaDesdeSolicitud = null;
        this.fechaHastaSolicitud = null;
        this.fechaOficio = null;
        this.estadoSeleccionado = null;
        this.numeroOficio = new String(prefijo);
        this.tipoOficioSeleccionado = null;
    }

    /**
     * Método para mandar llamar la ventana de oficios
     * 
     * @param idSolicitud: Identificador de la solicitud
     */
    public void generaOficio(BigDecimal idSolicitud) {
        try {
        	
        	SolicitudAsignacionMNC solicitudAsignacion = mncFacade.getSolicitudAsignacionById(idSolicitud);
        	
            generadorOficiosBean.limpiarOficio();
            generadorOficiosBean.setsolicitud((Solicitud)solicitudAsignacion);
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
                
            String mensaje = mncFacade.cancelarSolicitudAsignacion(new BigDecimal(solicitudSeleccionada.getConsecutivo()));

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
            if (solicitudSeleccionada != null && solicitudAsignacionBean != null) {
            	SolicitudAsignacionMNC solicitud =
                		mncFacade.getSolicitudAsignacionAndAsignacionesSolicitadasById(new BigDecimal(solicitudSeleccionada.getConsecutivo()));
                solicitudAsignacionBean.cargarSolicitud(solicitud);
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
	 * @return the fechaDesdeAsignacion
	 */
	public Date getFechaDesdeAsignacion() {
		return fechaDesdeAsignacion;
	}

	/**
	 * @param fechaDesdeAsignacion the fechaDesdeAsignacion to set
	 */
	public void setFechaDesdeAsignacion(Date fechaDesdeAsignacion) {
		this.fechaDesdeAsignacion = fechaDesdeAsignacion;
	}

	/**
	 * @return the fechaHastaAsignacion
	 */
	public Date getFechaHastaAsignacion() {
		return fechaHastaAsignacion;
	}

	/**
	 * @param fechaHastaAsignacion the fechaHastaAsignacion to set
	 */
	public void setFechaHastaAsignacion(Date fechaHastaAsignacion) {
		this.fechaHastaAsignacion = fechaHastaAsignacion;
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
	 * @return the solicitudesAsignacionModel
	 */
	public SolicitudAsignacionMncConsultaLazyModel getSolicitudesAsignacionModel() {
		return solicitudesAsignacionModel;
	}

	/**
	 * @param solicitudesAsignacionModel the solicitudesAsignacionModel to set
	 */
	public void setSolicitudesAsignacionModel(SolicitudAsignacionMncConsultaLazyModel solicitudesAsignacionModel) {
		this.solicitudesAsignacionModel = solicitudesAsignacionModel;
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
	 * @return the solicitudSeleccionada
	 */
	public DetalleConsultaAsignacionMNC getSolicitudSeleccionada() {
		return solicitudSeleccionada;
	}

	/**
	 * @param solicitudSeleccionada the solicitudSeleccionada to set
	 */
	public void setSolicitudSeleccionada(DetalleConsultaAsignacionMNC solicitudSeleccionada) {
		this.solicitudSeleccionada = solicitudSeleccionada;
	}

	/**
	 * @return the solicitudAsignacionBean
	 */
	public SolicitudAsignacionMNCBean getSolicitudAsignacionBean() {
		return solicitudAsignacionBean;
	}

	/**
	 * @param solicitudAsignacionBean the solicitudAsignacionBean to set
	 */
	public void setSolicitudAsignacionBean(SolicitudAsignacionMNCBean solicitudAsignacionBean) {
		this.solicitudAsignacionBean = solicitudAsignacionBean;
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
