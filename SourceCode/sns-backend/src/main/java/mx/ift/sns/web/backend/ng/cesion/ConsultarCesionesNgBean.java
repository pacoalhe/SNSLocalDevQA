package mx.ift.sns.web.backend.ng.cesion;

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
import mx.ift.sns.modelo.ng.SolicitudCesionNg;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.series.Nir;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.calendario.ICalendarioService;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.lazymodels.SolicitudCesionNgConsultaLazyModel;
import mx.ift.sns.web.backend.util.PaginatorUtil;

/**
 * Backing Bean para el buscador de Solicitudes de Cesión de Numeración Geográfica.
 */
@ManagedBean(name = "consultarCesionesNgBean")
@ViewScoped
public class ConsultarCesionesNgBean implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase . */
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarCesionesNgBean.class);

    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_ConsultarCesiones";

    /** Identificador de solicitud. */
    private String consecutivo;

    /** Proveedor seleccionado para la búsqueda. */
    private Proveedor proveedorSeleccionado;

    /** Catálogo de proveedores. */
    private List<Proveedor> listaProveedores;

    /** Estado de solicitud seleccionado para la búsqueda. */
    private EstadoSolicitud estadoSeleccionado;

    /** Catálogo de estados de solicitud. */
    private List<EstadoSolicitud> listaEstados;

    /** Tipo de oficio seleccionado (es un objeto tipo destinatario) */
    private TipoDestinatario tipoDestinatarioSeleccionado;

    /** Listado de tipos de oficios. **/
    private List<TipoDestinatario> listaTipoOficios;

    /** Solicitud seleccionada en la tabla de búsqueda de solicitudes. */
    private DetalleConsultaCesionNg registroSeleccionado;

    /** Modelo Lazy para carga de solicitudes de cesion. */
    private SolicitudCesionNgConsultaLazyModel solicitudesCesionModel;

    /** Filtros de búsqueda de Solicitudes. */
    private FiltroBusquedaSolicitudes filtros;

    /** Proveedor cesionario seleccionado. */
    private Proveedor pstCesionario;

    /** Identificador de código de región. */
    private String cdgNir;

    /** Identificador de numeración de serie. */
    private String sna;

    /** Rango inicial de búsqueda para fecha de Asignación de Solicitud. */
    private Date fechaDesdeAsignacion;

    /** Rango final de búsqueda para fecha de Asignación de Solicitud. */
    private Date fechaHastaAsignacion;

    /** Indica si el campo de búsqueda 'fecha hasta' está habilitado. */
    private boolean fechaHastaAsignacionHabilitada = false;

    /** Rango inicial de búsqueda para fecha de Implementación de Solicitud. */
    private Date fechaDesdeImpl;

    /** Rango final de búsqueda para fecha de Implementación de Solicitud. */
    private Date fechaHastaImpl;

    /** Indica si el campo de búsqueda 'fecha hasta' está habilitado. */
    private boolean fechaHastaImplHabilitada = false;

    /** Búsqueda por oficio del proveedor solicitante. */
    private String oficioPstSolicitante = "";

    /** Prefijo para la búsqueda de oficios. */
    private String prefijoOficio;

    /** Fecha oficio */
    private Date fechaOficio;

    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;
    
    /** Folio ventanilla electronica, viene siendo el id_tramite_control en la BD */
    private String folioVE;

    /** Es el id_region que viene del catalogo de CAT_REGION o es el primer digito del codigo del NIR*/
    private String zona;

    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;

    /** Servicio de Numeración Geográfica. */
    @EJB(mappedName = "NumeracionGeograficaService")
    private INumeracionGeograficaService ngService;

    /** Referencia al Bean de Solicitud de Cesión. */
    @ManagedProperty("#{solicitudCesionNgBean}")
    private SolicitudCesionNgBean solicitudCesionNgBean;
    
    @EJB(mappedName = "CalendarioService")
	private ICalendarioService calendarioService;


    /** Constructor, por defecto vacío. */
    public ConsultarCesionesNgBean() {

    }

    /** JSR260, Método invocado al cargar terminar de instanciar el bean. */
    @PostConstruct
    public void init() {
        try {
        	
			FacesContext context = FacesContext.getCurrentInstance();
			Map<String, String> paramMap = context.getExternalContext().getRequestParameterMap();
			String folioVe = paramMap.get("foliove");

			// Listado de proveedores de servicio
			listaProveedores = ngService.findAllProveedoresActivos();
			proveedorSeleccionado = new Proveedor();

            // Listado de tipos de oficios
            listaTipoOficios = ngService.findAllTiposDestinatarioParaFiltros();

            // Listado de estado de solicitudes
            listaEstados = ngService.findAllEstadosSolicitud();
           
            // Carga Lazy y Filtros de búsqueda.
            filtros = new FiltroBusquedaSolicitudes();
            
            
            if (Objects.nonNull(folioVe)){
                byte[] decodedBytes = Base64.getDecoder().decode(folioVe);
                String decodedString = new String(decodedBytes);
                filtros.setFolioVE(new BigDecimal(decodedString));
                folioVE= decodedString;

            }

            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(ngService,
                    Parametro.REGISTROS_POR_PAGINA_BACK));
            registroPorPagina = filtros.getResultadosPagina();

            solicitudesCesionModel = new SolicitudCesionNgConsultaLazyModel();
            solicitudesCesionModel.setFiltros(filtros);
            solicitudesCesionModel.setService(ngService);
            solicitudesCesionModel.setCalendarioService(calendarioService);

            // Reseteamos el Estado para que no esté preseleccionado.
            estadoSeleccionado = null;

           

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al pulsar el botón 'buscar' sobre el buscador de solicitudes. */
    public void realizarBusqueda() {

        try {
            if (solicitudesCesionModel == null) {
                filtros = new FiltroBusquedaSolicitudes();
                solicitudesCesionModel = new SolicitudCesionNgConsultaLazyModel();
                solicitudesCesionModel.setFiltros(filtros);
                solicitudesCesionModel.setService(ngService);
                solicitudesCesionModel.setCalendarioService(calendarioService);
            }

            // Resetamos los filtros
            filtros.clear();
            solicitudesCesionModel.clear();

            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(ngService,
                    Parametro.REGISTROS_POR_PAGINA_BACK));

            // Filtro de valor de consecutivo
            if (!StringUtils.isEmpty(consecutivo)) {
                if (StringUtils.isNumeric(consecutivo) && (StringUtils.length(consecutivo) <= 9)) {
                    filtros.setConsecutivo(consecutivo);
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0007), "");
                }
            }

            // El resto de parámetros si no se han seleccionado son nulos
            filtros.setNumIniciofchSolicitud(fechaDesdeAsignacion);
            filtros.setNumFinalfchSolicitud(fechaHastaAsignacion);
            filtros.setFechaImplementacionDesde(fechaDesdeImpl);
            filtros.setFechaImplementacionHasta(fechaHastaImpl);
            filtros.setFechaOficio(fechaOficio);
            
            filtros.setProveedor(proveedorSeleccionado);
            filtros.setEstado(estadoSeleccionado);
            filtros.setPstCesionario(pstCesionario);
            filtros.setTipoOficio(tipoDestinatarioSeleccionado);

            if (!StringUtils.isEmpty(sna)) {
                filtros.setSna(new BigDecimal(sna));
            }
            
            // Filtro Ventanilla Electronia 
            if (!StringUtils.isEmpty(folioVE)) {
            	filtros.setFolioVE(new BigDecimal(folioVE));
            }
            
            //Filtro Zona
            if (!StringUtils.isEmpty(zona)) {
            	filtros.setZona(new BigDecimal(zona));
            }

            // Oficio del PST Solicitante
            if (!StringUtils.isEmpty(oficioPstSolicitante) ) {
                filtros.setOficioPstSolicitante(oficioPstSolicitante);
            }

            // Las búsquedas se hacen por el ID, no por el código.
            if (!StringUtils.isEmpty(cdgNir)) {
                Nir n = ngService.getNirByCodigo(Integer.parseInt(cdgNir));
                if (n != null) {
                    filtros.setIdNir(n.getId());
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "Nir inexistente en el sistema", "");
                    // Ponemos un valor de NIR inexistente para que no muestre resultados en la búsqueda.
                    filtros.setIdNir(new BigDecimal(-1));
                }
            }

            PaginatorUtil.resetPaginacion("FRM_ConsultarCesiones:TBL_SolicitudesCesion",
                    filtros.getResultadosPagina());

            // Si ha seleccionado fechas comprobamos que sean coherentes (VL1)
            if ((fechaDesdeAsignacion != null && fechaHastaAsignacion != null)
                    && (fechaHastaAsignacion.before(fechaDesdeAsignacion))) {
                MensajesBean.addErrorMsg(MSG_ID,
                        "La fecha final debe ser mayor o igual a la fecha de inicio", "");
            }

            if ((fechaDesdeImpl != null && fechaHastaImpl != null)
                    && (fechaHastaImpl.before(fechaDesdeImpl))) {
                MensajesBean.addErrorMsg(MSG_ID,
                        "La fecha final debe ser mayor o igual a la fecha de inicio", "");
            }
            //validamos si solo selecciona la fecha inicial
            if(filtros.getNumIniciofchSolicitud()!=null && filtros.getNumFinalfchSolicitud()==null) {
            	filtros.setNumFinalfchSolicitud(filtros.getNumIniciofchSolicitud());
            }
            if(filtros.getFechaImplementacionDesde()!=null && filtros.getFechaImplementacionHasta()==null) {
            	filtros.setFechaImplementacionHasta(filtros.getFechaImplementacionDesde());
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al pulsar el botón 'limpiar' sobre el buscador de solicitudes. */
    public void limpiarBusqueda() {
    	this.solicitudesCesionModel = null;
        this.consecutivo = null;
        this.proveedorSeleccionado = null;
        this.estadoSeleccionado = null;
        this.pstCesionario = null;
        this.cdgNir = null;
        this.sna = null;
        this.fechaDesdeAsignacion = null;
        this.fechaDesdeImpl = null;
        this.fechaHastaAsignacion = null;
        this.fechaHastaAsignacionHabilitada = false;
        this.fechaHastaImpl = null;
        this.fechaHastaImplHabilitada = false;
        this.oficioPstSolicitante = null;
        this.registroSeleccionado = null;
        this.zona = null;
        this.folioVE = null;
        this.fechaOficio = null;
        this.tipoDestinatarioSeleccionado = null;
    }

    /** 
     * Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de solicitudes. 
     */
    public void eliminarSolicitud() {
        try {
            if (registroSeleccionado != null) {
                if (registroSeleccionado.isCancelarDisponible()) {
                    SolicitudCesionNg solicitud =
                            ngService.getSolicitudCesionById(new BigDecimal(registroSeleccionado.getConsecutivo()));

                    String consecutivo = registroSeleccionado.getConsecutivo();
                    PeticionCancelacion cancelacion = ngService.cancelSolicitudCesion(solicitud);
                    if (cancelacion.isCancelacionPosible()) {
                        MensajesBean.addInfoMsg(MSG_ID, "Solicitud " + consecutivo + " cancelada.", "");
                    } else {
                        MensajesBean.addErrorMsg(MSG_ID, cancelacion.getMensajeError(), "");
                    }

                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "No se puede cancelar una solicitud en estado: "
                            + registroSeleccionado.getEstatus(), "");
                }
            }
        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Método invocado al pulsar sobre el botón 'Cancelar' en la consulta general de solicitudes.
     * @param pSolicitud solicitud
     * @param pMensajes pMensajes
     */
    public void eliminarSolicitud(Solicitud pSolicitud, String pMensajes) {
        try {
            if (solicitudCesionNgBean != null) {
                String consecutivo = pSolicitud.getId().toString();
                PeticionCancelacion cancelacion = ngService.cancelSolicitudCesion((SolicitudCesionNg) pSolicitud);
                if (cancelacion.isCancelacionPosible()) {
                    MensajesBean.addInfoMsg(pMensajes, "Solicitud " + consecutivo + " cancelada.", "");
                } else {
                    StringBuffer sbMensaje = new StringBuffer();
                    sbMensaje.append("No se ha podido cancelar la solicitud ").append(consecutivo).append(". ");
                    sbMensaje.append(cancelacion.getMensajeError());
                    MensajesBean.addErrorMsg(pMensajes, sbMensaje.toString(), "");
                }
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
            if (registroSeleccionado != null && solicitudCesionNgBean != null) {
                SolicitudCesionNg solicitud =
                        ngService.getSolicitudCesionById(new BigDecimal(registroSeleccionado.getConsecutivo()));
                solicitudCesionNgBean.cargarSolicitud(solicitud);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Método invocado al pulsar sobre el botón 'Editar' en la tabla de solicitudes.
     * @param pSolicitud solicitud
     */
    public void editarSolicitud(Solicitud pSolicitud) {
        try {
            if (solicitudCesionNgBean != null) {
                solicitudCesionNgBean.cargarSolicitud((SolicitudCesionNg) pSolicitud);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Método para mandar llamar la ventana de oficios
     * 
     * @param idSolicitud: Identificador de la solicitud
     */
    public void generaOficio(SolicitudCesionNg solicitud) {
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

    /** Habilita el campo de fecha Asignación hasta en función del campo fecha Asignación inicio. */
    public void habilitarFechaHastaAsignacion() {
        fechaHastaAsignacionHabilitada = (fechaDesdeAsignacion != null);
    }

    /** Habilita el campo de fecha Implementación hasta en función del campo fecha Implementación inicio. */
    public void habilitarFechaHastaImplementacion() {
        fechaHastaImplHabilitada = (fechaDesdeImpl != null);
    }

    // GETTERS & SETTERS

    /**
     * Identificador de solicitud.
     * @return String
     */
    public String getConsecutivo() {
        return consecutivo;
    }

    /**
     * Identificador de solicitud.
     * @param consecutivo String
     */
    public void setConsecutivo(String consecutivo) {
        this.consecutivo = consecutivo;
    }

    /**
     * Proveedor seleccionado para la búsqueda.
     * @return Proveedor
     */
    public Proveedor getProveedorSeleccionado() {
        return proveedorSeleccionado;
    }

    /**
     * Proveedor seleccionado para la búsqueda.
     * @param proveedorSeleccionado Proveedor
     */
    public void setProveedorSeleccionado(Proveedor proveedorSeleccionado) {
        this.proveedorSeleccionado = proveedorSeleccionado;
    }

    /**
     * Catálogo de proveedores.
     * @return List
     */
    public List<Proveedor> getListaProveedores() {
        return listaProveedores;
    }

    /**
     * Catálogo de proveedores.
     * @param listaProveedores List
     */
    public void setListaProveedores(List<Proveedor> listaProveedores) {
        this.listaProveedores = listaProveedores;
    }

    /**
     * Estado de solicitud seleccionado para la búsqueda.
     * @return EstadoSolicitud
     */
    public EstadoSolicitud getEstadoSeleccionado() {
        return estadoSeleccionado;
    }

    /**
     * Estado de solicitud seleccionado para la búsqueda.
     * @param estadoSeleccionado EstadoSolicitud
     */
    public void setEstadoSeleccionado(EstadoSolicitud estadoSeleccionado) {
        this.estadoSeleccionado = estadoSeleccionado;
    }

    /**
     * Catálogo de estados de solicitud.
     * @return List
     */
    public List<EstadoSolicitud> getListaEstados() {
        return listaEstados;
    }

    /**
     * Catálogo de estados de solicitud.
     * @param listaEstados List
     */
    public void setListaEstados(List<EstadoSolicitud> listaEstados) {
        this.listaEstados = listaEstados;
    }

    /**
     * Modelo Lazy para carga de solicitudes de cesion.
     * @return SolicitudCesionNgConsultaLazyModel
     */
    public SolicitudCesionNgConsultaLazyModel getSolicitudesCesionModel() {
        return solicitudesCesionModel;
    }

    /**
     * Modelo Lazy para carga de solicitudes de cesion.
     * @param solicitudesCesionModel SolicitudCesionNgConsultaLazyModel
     */
    public void setSolicitudesCesionModel(SolicitudCesionNgConsultaLazyModel solicitudesCesionModel) {
        this.solicitudesCesionModel = solicitudesCesionModel;
    }

    /**
     * Referencia al Bean de Solicitud de Cesión.
     * @return SolicitudCesionNgBean
     */
    public SolicitudCesionNgBean getSolicitudCesionNgBean() {
        return solicitudCesionNgBean;
    }

    /**
     * Referencia al Bean de Solicitud de Cesión.
     * @param solicitudCesionNgBean SolicitudCesionNgBean
     */
    public void setSolicitudCesionNgBean(SolicitudCesionNgBean solicitudCesionNgBean) {
        this.solicitudCesionNgBean = solicitudCesionNgBean;
    }

    /**
     * Proveedor cesionario seleccionado.
     * @return Proveedor
     */
    public Proveedor getPstCesionario() {
        return pstCesionario;
    }

    /**
     * Proveedor cesionario seleccionado.
     * @param pstCesionario Proveedor
     */
    public void setPstCesionario(Proveedor pstCesionario) {
        this.pstCesionario = pstCesionario;
    }

    /**
     * Identificador de código de región.
     * @return BigDecimal
     */
    public String getCdgNir() {
        return cdgNir;
    }

    /**
     * Identificador de código de región.
     * @param cdgNir BigDecimal
     */
    public void setCdgNir(String cdgNir) {
        this.cdgNir = cdgNir;
    }

    /**
     * Identificador de numeración de serie.
     * @return String
     */
    public String getSna() {
        return sna;
    }

    /**
     * Identificador de numeración de serie.
     * @param sna String
     */
    public void setSna(String sna) {
        this.sna = sna;
    }

    /**
     * Rango inicial de búsqueda para fecha de Asignación de Solicitud.
     * @return Date
     */
    public Date getFechaDesdeAsignacion() {
        return fechaDesdeAsignacion;
    }

    /**
     * Rango inicial de búsqueda para fecha de Asignación de Solicitud.
     * @param fechaDesdeAsignacion Date
     */
    public void setFechaDesdeAsignacion(Date fechaDesdeAsignacion) {
        this.fechaDesdeAsignacion = fechaDesdeAsignacion;
    }

    /**
     * Rango final de búsqueda para fecha de Asignación de Solicitud.
     * @return Date
     */
    public Date getFechaHastaAsignacion() {
        return fechaHastaAsignacion;
    }

    /**
     * Rango final de búsqueda para fecha de Asignación de Solicitud.
     * @param fechaHastaAsignacion Date
     */
    public void setFechaHastaAsignacion(Date fechaHastaAsignacion) {
        this.fechaHastaAsignacion = fechaHastaAsignacion;
    }

    /**
     * Indica si el campo de búsqueda 'fecha hasta' está habilitado.
     * @return boolean
     */
    public boolean isFechaHastaAsignacionHabilitada() {
        return fechaHastaAsignacionHabilitada;
    }

    /**
     * Indica si el campo de búsqueda 'fecha hasta' está habilitado.
     * @param fechaHastaAsignacionHabilitada boolean
     */
    public void setFechaHastaAsignacionHabilitada(boolean fechaHastaAsignacionHabilitada) {
        this.fechaHastaAsignacionHabilitada = fechaHastaAsignacionHabilitada;
    }

    /**
     * Rango inicial de búsqueda para fecha de Implementación de Solicitud.
     * @return Date
     */
    public Date getFechaDesdeImpl() {
        return fechaDesdeImpl;
    }

    /**
     * Rango inicial de búsqueda para fecha de Implementación de Solicitud.
     * @param fechaDesdeImpl Date
     */
    public void setFechaDesdeImpl(Date fechaDesdeImpl) {
        this.fechaDesdeImpl = fechaDesdeImpl;
    }

    /**
     * Rango final de búsqueda para fecha de Implementación de Solicitud.
     * @return Date
     */
    public Date getFechaHastaImpl() {
        return fechaHastaImpl;
    }

    /**
     * Rango final de búsqueda para fecha de Implementación de Solicitud.
     * @param fechaHastaImpl Date
     */
    public void setFechaHastaImpl(Date fechaHastaImpl) {
        this.fechaHastaImpl = fechaHastaImpl;
    }

    /**
     * Indica si el campo de búsqueda 'fecha hasta' está habilitado.
     * @return boolean
     */
    public boolean isFechaHastaImplHabilitada() {
        return fechaHastaImplHabilitada;
    }

    /**
     * Indica si el campo de búsqueda 'fecha hasta' está habilitado.
     * @param fechaHastaImplHabilitada boolean
     */
    public void setFechaHastaImplHabilitada(boolean fechaHastaImplHabilitada) {
        this.fechaHastaImplHabilitada = fechaHastaImplHabilitada;
    }

    /**
     * Número de oficio del PST Solicitante para las búsquedas.
     * @return String
     */
    public String getOficioPstSolicitante() {
        return oficioPstSolicitante;
    }

    /**
     * Número de oficio del PST Solicitante para las búsquedas.
     * @param oficioPstSolicitante String
     */
    public void setOficioPstSolicitante(String oficioPstSolicitante) {
        this.oficioPstSolicitante = oficioPstSolicitante;
    }

    /**
     * Registro seleccionado en la tabla de consultas.
     * @return DetalleConsultaCesionNg
     */
    public DetalleConsultaCesionNg getRegistroSeleccionado() {
        return registroSeleccionado;
    }

    /**
     * Registro seleccionado en la tabla de consultas.
     * @param registroSeleccionado DetalleConsultaCesionNg
     */
    public void setRegistroSeleccionado(DetalleConsultaCesionNg registroSeleccionado) {
        this.registroSeleccionado = registroSeleccionado;
    }

    /**
     * Obtiene el valor del número de elementos por página de la tabla de resultados.
     * @return the registroPorPagina
     */
    public int getRegistroPorPagina() {
        return registroPorPagina;
    }

    /**
     * Establece el valor del número de elementos por página de la tabla de resultados.
     * @param registroPorPagina the registroPorPagina to set
     */
    public void setRegistroPorPagina(int registroPorPagina) {
        this.registroPorPagina = registroPorPagina;
    }
    
    /**
     * Folio que proviene del eFormato de ventanilla electrónica
	 * @return String
	 */
	public String getFolioVE() {
		return folioVE;
	}

	/**
         * Folio que proviene del eFormato de ventanilla electrónica
	 * @param folioVE String
	 */
	public void setFolioVE(String folioVE) {
		this.folioVE = folioVE;
	}

	/**
         * Zona, representada por el Id_Region o 1er digito del NIR
	 * @return String
	 */
	public String getZona() {
		return zona;
	}

	/**
         * Zona, representada por el Id_Region o 1er digito del NIR
	 * @param zona String
	 */
	public void setZona(String zona) {
		this.zona = zona;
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
