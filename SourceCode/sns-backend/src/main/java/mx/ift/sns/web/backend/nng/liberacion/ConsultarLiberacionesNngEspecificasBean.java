package mx.ift.sns.web.backend.nng.liberacion;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.SolicitudLiberacionCancelacionNng;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.lazymodels.SolicitudLiberacionNngEConsultaLazyModel;
import mx.ift.sns.web.backend.util.PaginatorUtil;

/**
 * Gestiona el buscador de solicitudes de liberación.
 */
@ManagedBean(name = "consultarLiberacionesNngEspecificasBean")
@ViewScoped
public class ConsultarLiberacionesNngEspecificasBean implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = -3714458531148314694L;

	/** Logger de la clase . */
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarLiberacionesNngEspecificasBean.class);

    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_ConsultarLiberacionesNNG";

    /** Tipo numeración */
    private static final String TIPO_NUMERACION_ESPECIFICA = "E";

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

    /** Solicitud seleccionada en la tabla de búsqueda de solicitudes. */
    private DetalleConsultaLiberacionNng solicitudSeleccionada;

    /** Modelo Lazy para carga de solicitudes de liberación. */
    private SolicitudLiberacionNngEConsultaLazyModel solicitudesLiberacionModel;

    /** Filtros de búsqueda de Solicitudes. */
    private FiltroBusquedaSolicitudes filtros;

    /** Rango Inicial Fecha de Solicitud. */
    private Date fechaSolDesde;

    /** Rango Final Fecha de Solicitud. */
    private Date fechaSolHasta;

    /** Indica si el campo 'Fecha Hasta' de Solicitud esta habilitado. */
    private boolean fechaSolHastaHabilitado;

    /** Rango Inicial Fecha de Liberación. */
    private Date fechaLibDesde;

    /** Rango Final Fecha de Liberación. */
    private Date fechaLibHasta;

    /** Indica si el campo 'Fecha Hasta' de Liberación esta habilitado. */
    private boolean fechaLibHastaHabilitado;

    /** Identificador clave de servicio. */
    private BigDecimal claveServicio;

    /** Listado de claves de servicio. */
    private List<ClaveServicio> listaClavesServicio;

    /** Identificador de numeración de serie. */
    private String sna;

    /** Búsqueda por oficio del proveedor solicitante. */
    private String oficioPstSolicitante = "";

    /** Prefijo para la búsqueda de oficios. */
    private String prefijoOficio;

    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;
    
    /** Folio de la ventanilla electronica, viene siendo el id_tramite_control en la BD */
    private String folioVE;

    /** Cliente que pertenece a una o varias de las numeraciones de la solicitud */
    private String cliente;

    /** Número especifico que pertenece a una o varias de las numeraciones de la solicitud */
    private String numeroEspecificoNoGeografico;

    /** Tipo de oficio seleccionado (es un objeto tipo destinatario) */
    private TipoDestinatario tipoDestinatarioSeleccionado;

    /** Listado de tipos de oficios. **/
    private List<TipoDestinatario> listaTipoOficios;

	/** Fecha oficio. */
	private Date fechaOficio;

    
    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;

    /** Servicio de Numeración No Geográfica. */
    @EJB(mappedName = "NumeracionNoGeograficaFacade")
    private INumeracionNoGeograficaFacade nngFacade;

    /** Referencia al Bean de Solicitud de Liberacion. */
    @ManagedProperty("#{solicitudLiberacionNngEspecificasBean}")
    private SolicitudLiberacionNngEspecificasBean solicitudLiberacionBean;


    /** Constructor, por defecto vacío. */
    public ConsultarLiberacionesNngEspecificasBean() {
    }

    /** JSR260, Método invocado al cargar terminar de instanciar el bean. */
    @PostConstruct
    public void init() {
        try {

        	// Listado de tipos de oficios
            listaTipoOficios = nngFacade.findAllTiposDestinatarioParaFiltros();
 
            // Listado de proveedores de servicio
            listaProveedores = nngFacade.findAllProveedoresActivos();
            proveedorSeleccionado = new Proveedor();

            // Listado de estado de solicitudes
            listaEstados = nngFacade.findAllEstadosSolicitud();
            estadoSeleccionado = new EstadoSolicitud();
            estadoSeleccionado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);

            // Carga Lazy y Filtros de búsqueda.
            filtros = new FiltroBusquedaSolicitudes();
            filtros.setEstado(estadoSeleccionado);
            
            //Nuevo filtro para indicar que son numeraciones especificas
            filtros.setTipoNumeracion(TIPO_NUMERACION_ESPECIFICA);

            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(nngFacade,
                    Parametro.REGISTROS_POR_PAGINA_BACK));
            registroPorPagina = filtros.getResultadosPagina();
            
            solicitudesLiberacionModel = new SolicitudLiberacionNngEConsultaLazyModel();
            solicitudesLiberacionModel.setFiltros(filtros);
            solicitudesLiberacionModel.setNngFacade(nngFacade);

            // Reseteamos el Estado para que no esté preseleccionado.
            estadoSeleccionado = null;

            // Plantilla de oficio PST Solicitante
            prefijoOficio = nngFacade.getParamByName(Parametro.PREFIJO);
            oficioPstSolicitante = new String(prefijoOficio);

            // Lista de claves de servicio activas.
            listaClavesServicio = nngFacade.findAllClaveServicioActivas();

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al pulsar el botón 'buscar' sobre el buscador de solicitudes. */
    public void realizarBusqueda() {
        try {
            if (solicitudesLiberacionModel == null) {
                filtros = new FiltroBusquedaSolicitudes();
                solicitudesLiberacionModel = new SolicitudLiberacionNngEConsultaLazyModel();
                solicitudesLiberacionModel.setFiltros(filtros);
                solicitudesLiberacionModel.setNngFacade(nngFacade);
            }

            // Resetamos los filtros
            filtros.clear();
            solicitudesLiberacionModel.clear();

            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(nngFacade,
                    Parametro.REGISTROS_POR_PAGINA_BACK));

            // Filtro de valor de consecutivo
            if (!StringUtils.isEmpty(consecutivo)) {
                if (StringUtils.isNumeric(consecutivo) && (StringUtils.length(consecutivo) <= 9)) {
                    filtros.setConsecutivo(consecutivo);
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0007);
                }
            }

            // El resto de parámetros si no se han seleccionado son nulos
            filtros.setNumIniciofchSolicitud(fechaSolDesde);
            filtros.setNumFinalfchSolicitud(fechaSolHasta);
            filtros.setFechaLiberacionDesde(fechaLibDesde);
            filtros.setFechaLiberacionHasta(fechaLibHasta);
            filtros.setFechaOficio(fechaOficio);
            filtros.setProveedor(proveedorSeleccionado);
            filtros.setEstado(estadoSeleccionado);
            filtros.setIdClaveServicio(claveServicio);
            filtros.setTipoOficio(tipoDestinatarioSeleccionado);

            if (!StringUtils.isEmpty(sna)) {
                filtros.setSna(new BigDecimal(sna));
            }

            // Oficio del PST Solicitante
            if (!StringUtils.isEmpty(oficioPstSolicitante) && !oficioPstSolicitante.equals(prefijoOficio)) {
                filtros.setOficioPstSolicitante(oficioPstSolicitante);
            }
            
            //Nuevo filtro por folio de la ventanilla electronica
            if (!StringUtils.isEmpty(folioVE)) {
            	filtros.setFolioVE(new BigDecimal(folioVE));
            }
            
          	//Nuevo filtro para el cliente de las numeraciones de la solicitud
            if (!StringUtils.isEmpty(cliente)) {
            	filtros.setCliente(cliente);
            }
            
            //Nuevo filtro para el cliente de las numeraciones de la solicitud
            if (!StringUtils.isEmpty(numeroEspecificoNoGeografico)) {
            	filtros.setNumeroEspecificoNoGeografico(numeroEspecificoNoGeografico);
            }
            
            //Nuevo filtro para indicar que son numeraciones especificas
            filtros.setTipoNumeracion(TIPO_NUMERACION_ESPECIFICA);

            PaginatorUtil.resetPaginacion("FRM_ConsultarLiberacionesNNG:TBL_SolicitudesLiberacionNNG",
                    filtros.getResultadosPagina());

            // Si ha seleccionado fechas comprobamos que sean coherentes (VL1)
            if ((fechaSolDesde != null && fechaSolHasta != null)
                    && (fechaSolHasta.before(fechaSolDesde))) {
                MensajesBean.addErrorMsg(MSG_ID, "La fecha final debe ser mayor o igual a la fecha de inicio", "");
            }

            if ((fechaLibDesde != null && fechaLibHasta != null)
                    && (fechaLibHasta.before(fechaLibDesde))) {
                MensajesBean.addErrorMsg(MSG_ID, "La fecha final debe ser mayor o igual a la fecha de inicio", "");
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al pulsar el botón 'limpiar' sobre el buscador de solicitudes. */
    public void limpiarBusqueda() {
        this.consecutivo = null;
        this.proveedorSeleccionado = null;
        this.estadoSeleccionado = null;
        this.claveServicio = null;
        this.sna = null;
        this.fechaLibDesde = null;
        this.fechaLibHasta = null;
        this.fechaLibHastaHabilitado = false;
        this.fechaSolDesde = null;
        this.fechaSolHasta = null;
        this.fechaSolHastaHabilitado = false;
        this.oficioPstSolicitante = new String(prefijoOficio);
        this.solicitudesLiberacionModel = null;
        this.solicitudSeleccionada = null;
        this.folioVE = null;
        this.cliente = null;
        this.numeroEspecificoNoGeografico = null;
        this.tipoDestinatarioSeleccionado = null;
		this.fechaOficio = null;
    }

    /** Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de solicitudes. */
    public void eliminarSolicitud() {
        try {
            if (solicitudSeleccionada != null) {
                if (solicitudSeleccionada.isCancelarDisponible()) {
                    SolicitudLiberacionCancelacionNng solicitud = nngFacade.getSolicitudLiberacionCancelacionById(
                            new BigDecimal(solicitudSeleccionada.getConsecutivo()));

                    String consecutivo = solicitudSeleccionada.getConsecutivo();
                    PeticionCancelacion cancelacion = nngFacade.cancelSolicitudLiberacionCancelacion(solicitud);
                    if (cancelacion.isCancelacionPosible()) {
                        MensajesBean.addInfoMsg(MSG_ID, "Solicitud " + consecutivo + " cancelada.", "");
                    } else {
                        MensajesBean.addErrorMsg(MSG_ID, cancelacion.getMensajeError(), "");
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "No se puede cancelar una solicitud en estado: "
                            + solicitudSeleccionada.getEstatus(), "");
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
     * Método invocado al pulsar sobre el botón 'Cancelar' de la consulta general de solicitudes.
     * @param pSolicitud solicitud
     * @param pMensajes pMensajes
     */
    public void eliminarSolicitud(Solicitud pSolicitud, String pMensajes) {
        try {
            if (solicitudLiberacionBean != null) {
                PeticionCancelacion cancelacion =
                        nngFacade.cancelSolicitudLiberacionCancelacion((SolicitudLiberacionCancelacionNng) pSolicitud);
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
            MensajesBean.addErrorMsg(pMensajes, Errores.ERROR_0004);
        }
    }

    /** Método invocado al pulsar sobre el botón 'Editar' en la tabla de solicitudes. */
    public void editarSolicitud() {
        try {
            if (solicitudSeleccionada != null && solicitudLiberacionBean != null) {
                SolicitudLiberacionCancelacionNng solicitud =
                        nngFacade.getSolicitudLiberacionCancelacionById(new BigDecimal(solicitudSeleccionada.getConsecutivo()));
                solicitudLiberacionBean.cargarSolicitud(solicitud);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Método invocado al pulsar sobre el botón 'Editar' de la consulta general de solicitudes.
     * @param pSolicitud solicitud
     */
    public void editarSolicitud(Solicitud pSolicitud) {
        try {
            if (solicitudLiberacionBean != null) {
                solicitudLiberacionBean.cargarSolicitud((SolicitudLiberacionCancelacionNng) pSolicitud);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Habilita el campo 'Fecha Hasta' de Solicitud si procede. */
    public void habilitarFechaSolicitudHasta() {
        fechaSolHastaHabilitado = (fechaSolDesde != null);
    }

    /** Habilita el campo 'Fecha Hasta' de Solicitud si procede. */
    public void habilitarFechaLiberacionHasta() {
        fechaLibHastaHabilitado = (fechaLibDesde != null);
    }

    public void generaOficio(SolicitudLiberacionCancelacionNng solicitud) {
        try {
            generadorOficiosBean.limpiarOficio();
            generadorOficiosBean.setsolicitud(solicitud);
            generadorOficiosBean.cargaOficio();
            
            // Mostramos la modal.
            RequestContext context = RequestContext.getCurrentInstance();
            context.execute("PF('modalOficioTramite').show()");
        } catch (Exception e) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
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
     * Modelo Lazy para carga de solicitudes de liberación.
     * @return SolicitudLiberacionNgConsultaLazyModel
     */
    public SolicitudLiberacionNngEConsultaLazyModel getSolicitudesLiberacionModel() {
        return solicitudesLiberacionModel;
    }

    /**
     * Identificador de clave de servicio.
     * @return BigDecimal
     */
    public BigDecimal getClaveServicio() {
        return claveServicio;
    }

    /**
     * Identificador de clave de servicio.
     * @param claveServicio BigDecimal
     */
    public void setClaveServicio(BigDecimal claveServicio) {
        this.claveServicio = claveServicio;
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
     * Rango Inicial Fecha de Solicitud.
     * @return Date
     */
    public Date getFechaSolDesde() {
        return fechaSolDesde;
    }

    /**
     * Rango Inicial Fecha de Solicitud.
     * @param fechaSolDesde Date
     */
    public void setFechaSolDesde(Date fechaSolDesde) {
        this.fechaSolDesde = fechaSolDesde;
    }

    /**
     * Rango Final Fecha de Solicitud.
     * @return Date
     */
    public Date getFechaSolHasta() {
        return fechaSolHasta;
    }

    /**
     * Rango Final Fecha de Solicitud.
     * @param fechaSolHasta Date
     */
    public void setFechaSolHasta(Date fechaSolHasta) {
        this.fechaSolHasta = fechaSolHasta;
    }

    /**
     * Indica si el campo 'Fecha Hasta' de Solicitud esta habilitado.
     * @return boolean
     */
    public boolean isFechaSolHastaHabilitado() {
        return fechaSolHastaHabilitado;
    }

    /**
     * Indica si el campo 'Fecha Hasta' de Solicitud esta habilitado.
     * @param fechaSolHastaHabilitado boolean
     */
    public void setFechaSolHastaHabilitado(boolean fechaSolHastaHabilitado) {
        this.fechaSolHastaHabilitado = fechaSolHastaHabilitado;
    }

    /**
     * Rango Inicial Fecha de Liberación.
     * @return Date
     */
    public Date getFechaLibDesde() {
        return fechaLibDesde;
    }

    /**
     * Rango Inicial Fecha de Liberación.
     * @param fechaLibDesde Date
     */
    public void setFechaLibDesde(Date fechaLibDesde) {
        this.fechaLibDesde = fechaLibDesde;
    }

    /**
     * Rango Final Fecha de Liberación.
     * @return Date
     */
    public Date getFechaLibHasta() {
        return fechaLibHasta;
    }

    /**
     * Rango Final Fecha de Liberación.
     * @param fechaLibHasta Date
     */
    public void setFechaLibHasta(Date fechaLibHasta) {
        this.fechaLibHasta = fechaLibHasta;
    }

    /**
     * Indica si el campo 'Fecha Hasta' de Liberación esta habilitado.
     * @return boolean
     */
    public boolean isFechaLibHastaHabilitado() {
        return fechaLibHastaHabilitado;
    }

    /**
     * Indica si el campo 'Fecha Hasta' de Liberación esta habilitado.
     * @param fechaLibHastaHabilitado boolean
     */
    public void setFechaLibHastaHabilitado(boolean fechaLibHastaHabilitado) {
        this.fechaLibHastaHabilitado = fechaLibHastaHabilitado;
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
     * @return DetalleConsultaLiberacionNng
     */
    public DetalleConsultaLiberacionNng getSolicitudSeleccionada() {
        return solicitudSeleccionada;
    }

    /**
     * Registro seleccionado en la tabla de consultas.
     * @param solicitudSeleccionada DetalleConsultaLiberacionNng
     */
    public void setSolicitudSeleccionada(DetalleConsultaLiberacionNng solicitudSeleccionada) {
        this.solicitudSeleccionada = solicitudSeleccionada;
    }

    /**
     * Referencia al Bean de Solicitud de Liberacion.
     * @return SolicitudLiberacionNngEspecificasBean
     */
    public SolicitudLiberacionNngEspecificasBean getSolicitudLiberacionBean() {
        return solicitudLiberacionBean;
    }

    /**
     * Referencia al Bean de Solicitud de Liberacion.
     * @param solicitudLiberacionBean SolicitudLiberacionNngEspecificasBean
     */
    public void setSolicitudLiberacionBean(SolicitudLiberacionNngEspecificasBean solicitudLiberacionBean) {
        this.solicitudLiberacionBean = solicitudLiberacionBean;
    }

    /**
     * Listado de claves de servicio.
     * @return List<ClaveServicio>
     */
    public List<ClaveServicio> getListaClavesServicio() {
        return listaClavesServicio;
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
	 * @return the numeroEspecificoNoGeografico
	 */
	public String getNumeroEspecificoNoGeografico() {
		return numeroEspecificoNoGeografico;
	}

	/**
	 * @param numeroEspecificoNoGeografico the numeroEspecificoNoGeografico to set
	 */
	public void setNumeroEspecificoNoGeografico(String numeroEspecificoNoGeografico) {
		this.numeroEspecificoNoGeografico = numeroEspecificoNoGeografico;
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
