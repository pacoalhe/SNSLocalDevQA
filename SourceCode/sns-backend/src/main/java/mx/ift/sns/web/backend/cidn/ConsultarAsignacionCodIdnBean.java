package mx.ift.sns.web.backend.cidn;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Base64;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cauto.EstadoCargaArchivo;
import mx.ift.sns.modelo.cidn.CodAsignacionAsignada;
import mx.ift.sns.modelo.cidn.EstatusAsignacionCidn;
import mx.ift.sns.modelo.cidn.SolicitudAsignacionCodIdn;
import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.filtros.FiltrosBusquedaSolicitudesCodigoIdaIdo;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.calendario.ICalendarioService;
import mx.ift.sns.negocio.cauto.ICargaAutoService;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.lazymodels.AsignacionCodigoIdnLazyModel;
import mx.ift.sns.web.backend.util.PaginatorUtil;

@ManagedBean(name = "consultarAsignacionCodIdnBean")
@ViewScoped
public class ConsultarAsignacionCodIdnBean implements Serializable {

	/** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarAsignacionCodIdnBean.class);

    /** Id del mensajes. */
    private static final String MSG_ID = "MSG_AsignacionIdn";

    /** filtro general para enviar al datalazy */
    private FiltrosBusquedaSolicitudesCodigoIdaIdo filtros;

    /** listado para filtrar en tabla datalazy */
    private DatosConsultarAsignacionCod datosFiltros;

    /** cantidad de registros de pagina */
    private Integer registrosPorPagina;

    /** Prefijo para la búsqueda de oficios. */
    private String prefijoOficio;

    /** Indica si el campo 'Fecha Hasta' de Solicitud está habilitado. */
    private boolean fechaSolHastaHabilitado = false;

    /** Indica si el campo 'Fecha Hasta' de Asginacion está habilitado. */
    private boolean fechaAsignHastaHabilitado = false;

    /** Solicitud seleccionada en la tabla de búsqueda de Asignaciones IDN. */
    private DetalleAsignacionCodigoIdn registroSeleccionado;

    /** Modelo Lazy para carga de solicitudes de Asignaciones IDN. */
    private AsignacionCodigoIdnLazyModel asignacionesIdnLazyModal;


    /** INECCIONES DE FACADE, EJB, SERVICES,. ETC **/
    /** Servicio de AsignacionCodigosPstService. */
    @EJB(mappedName = "AsignacionCodigosPstService")
    private IAsignacionCodIdnService asignacionService;

    /** Referencia al Bean de Solicitud de Redistribucion. */
    @ManagedProperty("#{solicitudAsignacionWzBean}")
    private SolicitudAsignacionWzBean solicitudAsignWzBean;

    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;

    @EJB(mappedName = "CargaAutomaticaService")
    private ICargaAutoService cargaAutomaticaService;
    
    @EJB(mappedName = "CalendarioService")
	private ICalendarioService calendarioService;
    
    public ConsultarAsignacionCodIdnBean() {
    }

    /** Inicializa el Bean. */
    @PostConstruct
    public void init() {
        try {

            FacesContext context = FacesContext.getCurrentInstance();
            Map<String, String> paramMap = context.getExternalContext().getRequestParameterMap();
            String folioVe = paramMap.get("foliove");
            datosFiltros = new DatosConsultarAsignacionCod();

            /* Iniciar los datos de las listas para filtros */
            datosFiltros.setListaProveedores(asignacionService.findAllProveedoresActivosAux());
            datosFiltros.setListaEstados(asignacionService.findAllEstadosSolicitud());
            datosFiltros.setListadoTiposRed(asignacionService.findAllTiposRed());
            datosFiltros.setListaTipoOficios(asignacionService.findAllTiposDestinatarioParaFiltros());

            filtros = new FiltrosBusquedaSolicitudesCodigoIdaIdo();

            if (Objects.nonNull(folioVe)){
                LOGGER.debug("FOLIO VE: "+folioVe);
                byte[] decodedBytes = Base64.getDecoder().decode(folioVe);
                String decodedString = new String(decodedBytes);
                filtros.setFolioVE(new BigDecimal(decodedString));
                datosFiltros.setFolioVE(decodedString);

            }
            
            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(asignacionService,
                    Parametro.REGISTROS_POR_PAGINA_BACK));
            registrosPorPagina = filtros.getResultadosPagina();

            asignacionesIdnLazyModal = new AsignacionCodigoIdnLazyModel();
            asignacionesIdnLazyModal.setFiltros(filtros);
            asignacionesIdnLazyModal.setService(asignacionService);
            asignacionesIdnLazyModal.setCalendarioService(calendarioService);
           
         

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, e.getMessage(), MSG_ID);
        }
    }

    /**
     * Método para realizar la busqueda mediante los filtros colocados en el tablero electronico
     */
    public void realizarBusqueda() {
        try {
            if (asignacionesIdnLazyModal == null) {
                filtros = new FiltrosBusquedaSolicitudesCodigoIdaIdo();
                asignacionesIdnLazyModal = new AsignacionCodigoIdnLazyModel();
                asignacionesIdnLazyModal.setFiltros(filtros);
                asignacionesIdnLazyModal.setService(asignacionService);
                asignacionesIdnLazyModal.setCalendarioService(calendarioService);

            }

            // Resetamos los filtros
            filtros.clear();
            asignacionesIdnLazyModal.clear();
            
            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(asignacionService,
                    Parametro.REGISTROS_POR_PAGINA_BACK));

            // Filtro de valor de consecutivo
            if (!StringUtils.isEmpty(datosFiltros.getConsecutivo()))
                filtros.setConsecutivo(datosFiltros.getConsecutivo());

            if (!StringUtils.isEmpty(datosFiltros.getFolioVE()))
                filtros.setFolioVE(new BigDecimal(datosFiltros.getFolioVE()));

            // Oficio del PST Solicitante
            if (!StringUtils.isEmpty(datosFiltros.getOficioPstSolicitante())
                    && !datosFiltros.getOficioPstSolicitante().equals(prefijoOficio))
                filtros.setOficioPstSolicitante(datosFiltros.getOficioPstSolicitante());

            // El resto de parámetros si no se han seleccionado son nulos
            filtros.setProveedor(datosFiltros.getProveedorSeleccionado());
            filtros.setFechaOficio(datosFiltros.getFechaOficio());
            filtros.setFechaAsignacionDesde(datosFiltros.getFechaAsignDesde());
            filtros.setFechaAsignacionHasta(datosFiltros.getFechaAsignHasta());
            filtros.setEstado(datosFiltros.getEstadoSeleccionado());
            filtros.setNumIniciofchSolicitud(datosFiltros.getFechaSolDesde());
            filtros.setNumFinalfchSolicitud(datosFiltros.getFechaSolHasta());
            filtros.setTipoOficio(datosFiltros.getTipoOficioSeleccionado());
            filtros.setTipoRed(datosFiltros.getTipoRedSeleccionado());

            filtros.setResultadosPagina(registrosPorPagina);

            PaginatorUtil.resetPaginacion("FRM_ConsultarAsignacionesIdn:TBL_SolicitudesAsignacionCodigo",
                    filtros.getResultadosPagina());

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error: " + e.getMessage());
        }
    }

    /** Habilita el campo 'Fecha Hasta' de Solicitud si procede. */
    public void habilitarFechaSolicitudHasta() {
        fechaSolHastaHabilitado = (datosFiltros.getFechaSolDesde() != null);
    }

    /** Habilita el campo 'Fecha Hasta' de Asignacion si procede. */
    public void habilitarFechaAsignacionHasta() {
        fechaAsignHastaHabilitado = (datosFiltros.getFechaAsignDesde() != null);
    }

    /**
     * Metodo para limpiar los filtros y la busqueda de solicitudes
     */
    public void limpiarBusqueda() {
        filtros.clear();
        this.asignacionesIdnLazyModal = null;
        datosFiltros.clear();

        
        this.fechaSolHastaHabilitado = false;
        this.fechaAsignHastaHabilitado = false;
    }

    /** se usa con el wizzard en metodo nuevaSolicitud() **/
    // public void nuevaAsignacionIdn() {
    // LOGGER.debug("entro en nuevaAsignacionIdn()");
    // }

    /** en este caso al editar pasa por el controler luego por el wizzard */
    public void editarAsignacionIdn() {
        try {
            if (registroSeleccionado != null && solicitudAsignWzBean != null) {
                SolicitudAsignacionCodIdn solicitud = asignacionService
                        .findSolicitudAsignacionCodIdnById(new BigDecimal(registroSeleccionado.getConsecutivo()));
                solicitudAsignWzBean.cargarSolicitud(solicitud);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Metodo para generar el oficio dentro del dialog en opciones para las solicitudes
     * @param solicitud
     */
    public void generaOficio(SolicitudAsignacionCodIdn solicitud) {
        try {
            generadorOficiosBean.limpiarOficio();
            generadorOficiosBean.setsolicitud(solicitud);
            generadorOficiosBean.cargaOficio();
        } catch (Exception e) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Metodo para cancelar la asignacion o solicitud en general de asignaciones desde operaciones
     */
    public void cancelarAsingacionIdn() {
        try {
            if (registroSeleccionado != null) {
                if (registroSeleccionado.isCancelarDisponible()) {

                    SolicitudAsignacionCodIdn solicitud = asignacionService.findSolicitudAsignacionCodIdnById(
                            new BigDecimal(registroSeleccionado.getConsecutivo()));
                    String consecutivo = registroSeleccionado.getConsecutivo();

                    if (!validarAsignacionesCodigosLibresAplicadas(solicitud.getId())) {
                        // si no tiene asignaciones aplicadas
                        solicitud = asignacionService.cancelSolicitudAsignacionCodIdn(solicitud);
                        if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {
                            // buscar e ir a cancelar solicitud de carga de archivos si es que tiene
                            boolean existeCAuto = cargaAutomaticaService
                                    .existCargaAutoByIdSolicitud(new BigDecimal(consecutivo));
                            if (existeCAuto) {
                                CargaAutoEntity cauto = cargaAutomaticaService
                                        .findByIdSolicitud(new BigDecimal(consecutivo));
                                // tiene carga de archivos ir a cambiar estatus a cancelado
                                EstadoCargaArchivo edoCAuto = new EstadoCargaArchivo();
                                edoCAuto.setId(EstadoCargaArchivo.SOLICITUD_CANCELADA);
                                edoCAuto.setEstatus(EstadoCargaArchivo.SOLICITUD_CANCELADA_STR);
                                cauto.setEstatusCarga(edoCAuto);
                                cargaAutomaticaService.saveOrUpdateArchivo(cauto);
                            }
                            MensajesBean.addInfoMsg(MSG_ID, "Solicitud " + consecutivo + " cancelada correctamente.",
                                    "");
                        }
                    } else {
                        MensajesBean.addWarningMsg(MSG_ID,
                                "No se pueden cancelar la solicitud de asignación de codigos de identificación con codigos libres en estado asignadas.",
                                "");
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
     * Método para validar si la solicitud tiene asignaciones de codigo asignadas, si estan pendientes puede eliminar en
     * caso contrario no es posible ya que ya fueron aplicadas por el usuario
     * @param idSolicitud
     * @return
     */
    private boolean validarAsignacionesCodigosLibresAplicadas(BigDecimal idSolicitud) {
        boolean tieneAplicadas = false;

        try {
            List<CodAsignacionAsignada> listAsignadas = asignacionService
                    .findAllAsignacionesAsignadas(idSolicitud);
            for (CodAsignacionAsignada cAsignada : listAsignadas) {
                if (cAsignada.getEstatus().getCodigo().equals(EstatusAsignacionCidn.ASIGNADO))
                    tieneAplicadas = true;
            }

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR validarAsignacionesCodigosLibresAplicadas: " + e.getMessage());
        }

        return tieneAplicadas;
    }

    // GETTERS Y SETTERS
	/**
	 * @return the filtros
	 */
	public FiltrosBusquedaSolicitudesCodigoIdaIdo getFiltros() {
		return filtros;
	}

	/**
	 * @param filtros the filtros to set
	 */
	public void setFiltros(FiltrosBusquedaSolicitudesCodigoIdaIdo filtros) {
		this.filtros = filtros;
	}

	/**
	 * @return the datosFiltros
	 */
	public DatosConsultarAsignacionCod getDatosFiltros() {
		return datosFiltros;
	}

	/**
	 * @param datosFiltros the datosFiltros to set
	 */
	public void setDatosFiltros(DatosConsultarAsignacionCod datosFiltros) {
		this.datosFiltros = datosFiltros;
	}

	/**
	 * @return the registrosPorPagina
	 */
	public Integer getRegistrosPorPagina() {
		return registrosPorPagina;
	}

	/**
	 * @param registrosPorPagina the registrosPorPagina to set
	 */
	public void setRegistrosPorPagina(Integer registrosPorPagina) {
		this.registrosPorPagina = registrosPorPagina;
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
	 * @return the fechaSolHastaHabilitado
	 */
	public boolean isFechaSolHastaHabilitado() {
		return fechaSolHastaHabilitado;
	}

	/**
	 * @param fechaSolHastaHabilitado the fechaSolHastaHabilitado to set
	 */
	public void setFechaSolHastaHabilitado(boolean fechaSolHastaHabilitado) {
		this.fechaSolHastaHabilitado = fechaSolHastaHabilitado;
	}

	/**
	 * @return the fechaAsignHastaHabilitado
	 */
	public boolean isFechaAsignHastaHabilitado() {
		return fechaAsignHastaHabilitado;
	}

	/**
	 * @param fechaAsignHastaHabilitado the fechaAsignHastaHabilitado to set
	 */
	public void setFechaAsignHastaHabilitado(boolean fechaAsignHastaHabilitado) {
		this.fechaAsignHastaHabilitado = fechaAsignHastaHabilitado;
	}

	/**
	 * @return the registroSeleccionado
	 */
	public DetalleAsignacionCodigoIdn getRegistroSeleccionado() {
		return registroSeleccionado;
	}

	/**
	 * @param registroSeleccionado the registroSeleccionado to set
	 */
	public void setRegistroSeleccionado(DetalleAsignacionCodigoIdn registroSeleccionado) {
		this.registroSeleccionado = registroSeleccionado;
	}

	/**
	 * @return the asignacionesIdnLazyModal
	 */
	public AsignacionCodigoIdnLazyModel getAsignacionesIdnLazyModal() {
		return asignacionesIdnLazyModal;
	}

	/**
	 * @param asignacionesIdnLazyModal the asignacionesIdnLazyModal to set
	 */
	public void setAsignacionesIdnLazyModal(AsignacionCodigoIdnLazyModel asignacionesIdnLazyModal) {
		this.asignacionesIdnLazyModal = asignacionesIdnLazyModal;
	}

	/**
	 * @return the asignacionService
	 */
	public IAsignacionCodIdnService getAsignacionService() {
		return asignacionService;
	}

	/**
	 * @param asignacionService the asignacionService to set
	 */
	public void setAsignacionService(IAsignacionCodIdnService asignacionService) {
		this.asignacionService = asignacionService;
	}

	/**
	 * @return the solicitudAsignWzBean
	 */
	public SolicitudAsignacionWzBean getSolicitudAsignWzBean() {
		return solicitudAsignWzBean;
	}

	/**
	 * @param solicitudAsignWzBean the solicitudAsignWzBean to set
	 */
	public void setSolicitudAsignWzBean(SolicitudAsignacionWzBean solicitudAsignWzBean) {
		this.solicitudAsignWzBean = solicitudAsignWzBean;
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
	 * @return the cargaAutomaticaService
	 */
	public ICargaAutoService getCargaAutomaticaService() {
		return cargaAutomaticaService;
	}

	/**
	 * @param cargaAutomaticaService the cargaAutomaticaService to set
	 */
	public void setCargaAutomaticaService(ICargaAutoService cargaAutomaticaService) {
		this.cargaAutomaticaService = cargaAutomaticaService;
	}

    /**
     * Método invocado al salir de la modal de Edición de Proveedores para actualizar el formulario con los cambios.
     */
    public void actualizarEdicionProveedor() {
        this.solicitudAsignWzBean.getTabGenerales().actualizarEdicionProveedor();
    }
}
