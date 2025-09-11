package mx.ift.sns.web.backend.cidn.devolucion;

import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.filtros.FiltrosBusquedaSolicitudesCodigoIdaIdo;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.cidn.devolucion.ISolicitudDevolucionService;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.lazymodels.DevolucionLibLazyModel;
import mx.ift.sns.web.backend.util.PaginatorUtil;

@ManagedBean(name = "consultarDevolucionLibercionCIPBean")
@ViewScoped
public class ConsultarDevolucionLibercionCIPBean implements Serializable {

    /** Serial version */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(ConsultarDevolucionLibercionCIPBean.class);

    /** Id de mensajes. */
    private static final String MSG_ID = "MSG_DevolucionLibCIP";

    /** cantidad de registros de pagina */
    private Integer registrosPorPagina;

    /** Prefijo para la búsqueda de oficios. */
    private String prefijoOficio;

    /** Filtro general para enviar al datalazy */
    private FiltrosBusquedaSolicitudesCodigoIdaIdo filtros;

    /** Guarda la información de la pantalla. */
    private DatosDevolucionLiberacion devolucionFilter;

    /** Data de parametros DTO. */
    private SolicitudDevLibData devLibSolicitudesData;

    /** Modelo Lazy para carga de solicitudes de Dev CIP. */
    private DevolucionLibLazyModel devolucionLiberacionCipLazyModal;

    /** Solicitud de Devolucion de Codigos de Identificacion de Proveedores. */
    private SolicitudDevolucionCodId solicitudDevolucion;

    /** Indica si el campo 'Fecha Hasta' de Solicitud está habilitado. */
    private boolean fechaSolHastaHabilitado = false;



    /** Solicitud Devolucion CIP Service. */
    @EJB(mappedName = "SolicitudDevolucionService")
    private ISolicitudDevolucionService devolucionService;

    /** Referencia al Bean de Solicitud de Devolucion/Liberacion. */
    @ManagedProperty("#{devolucionLiberacionWzBean}")
    private DevolucionLiberacionWzBean devolucionLiberacionWzBean;

    /** Referencia al Bean de Generador Oficios Comunes. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;


    

    public ConsultarDevolucionLibercionCIPBean() {
    }

    @PostConstruct
    public void init() {

        try {
        	FacesContext context = FacesContext.getCurrentInstance();
            Map<String, String> paramMap = context.getExternalContext().getRequestParameterMap();
        	String folioVe = paramMap.get("foliove");
        	devolucionFilter = new DatosDevolucionLiberacion();
        	
            devolucionFilter.setProveedores(devolucionService.findAllProveedores());
            devolucionFilter.setTipoProveedores(devolucionService.findAllTipoProveedores());
            devolucionFilter.setRedes(devolucionService.findAllRedesDesponibles());
            devolucionFilter.setEstatus(devolucionService.findAllEstatusSolictud());
            devolucionFilter.setListaTipoOficios(devolucionService.findAllTiposDestinatarioParaFiltros());

            filtros = new FiltrosBusquedaSolicitudesCodigoIdaIdo();
            EstadoSolicitud estado = new EstadoSolicitud();
            estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
            filtros.setEstado(estado);
            
            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(devolucionService,
                    Parametro.REGISTROS_POR_PAGINA_BACK));
            registrosPorPagina = filtros.getResultadosPagina();
            
            if (Objects.nonNull(folioVe)){
               
                byte[] decodedBytes = Base64.getDecoder().decode(folioVe);
                String decodedString = new String(decodedBytes);
                filtros.setFolioVE(new BigDecimal(decodedString));
                devolucionFilter.setFolioVE(new BigDecimal(decodedString));
                filtros.setEstado(null);

            }
            devolucionLiberacionCipLazyModal = new DevolucionLibLazyModel();
            devolucionLiberacionCipLazyModal.setFilter(filtros);
            devolucionLiberacionCipLazyModal.setDevolucionService(devolucionService);
            
            // Plantilla de oficio PST Solicitante
            prefijoOficio = devolucionService.getParamByName(Parametro.PREFIJO);
            devolucionFilter.setOficioPstSolicitante(new String(prefijoOficio));

        } catch (Exception e) {
            log.error("Error inesperado", e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, e.getMessage(), MSG_ID);
        }
    }

    public void findDevolucionesLib() {
        log.debug("Inicia findDevoluciones..................");

        try {

            if (devolucionLiberacionCipLazyModal == null) {
                filtros = new FiltrosBusquedaSolicitudesCodigoIdaIdo();

                devolucionLiberacionCipLazyModal = new DevolucionLibLazyModel();
                devolucionLiberacionCipLazyModal.setFilter(filtros);
                devolucionLiberacionCipLazyModal.setDevolucionService(devolucionService);
            }

            // Resetamos los filtros
            filtros.clear();
            devolucionLiberacionCipLazyModal.clear();

            filtros.setResultadosPagina(registrosPorPagina);

            // Filtro de valor de consecutivo
            if (!StringUtils.isEmpty(devolucionFilter.getConsecutivo())) {
                filtros.setConsecutivo(devolucionFilter.getConsecutivo());
            }

            if (!(devolucionFilter.getFolioVE() == null)) {
                filtros.setFolioVE(devolucionFilter.getFolioVE());
            }

            if (!(devolucionFilter.getOficioPstSolicitante() == null)
                    && !devolucionFilter.getOficioPstSolicitante().equals(prefijoOficio)) {
                filtros.setOficioPstSolicitante(devolucionFilter.getOficioPstSolicitante());
            }

            filtros.setFechaOficio(devolucionFilter.getFechaOficio());
            filtros.setEstado(devolucionFilter.getEstado());
            filtros.setNumIniciofchSolicitud(devolucionFilter.getFechaSolicitudDesde());
            filtros.setNumFinalfchSolicitud(devolucionFilter.getFechaSolicitudHasta());
            filtros.setFechaLiberacionDesde(devolucionFilter.getFechaLiberacionDesde());
            filtros.setFechaLiberacionHasta(devolucionFilter.getFechaLiberacionHasta());

            log.debug("filtroDefinido ==> " + filtros.toString());

            PaginatorUtil.resetPaginacion("FRM_Codigo_ID_Proveedores:TBL_DevLibCodigo",
                    filtros.getResultadosPagina());

        } catch (Exception e) {
            log.error("Error durante la busqueda: " + e.getMessage());
        }
    }

    public void editarDevolucionLiberacion() {
        log.debug("Inicia editarDevolucionLiberacion()");

        log.debug("registroSeleccionado ==> " + devLibSolicitudesData.toString());
        try {
            if (devLibSolicitudesData != null && devolucionLiberacionWzBean != null) {
                SolicitudDevolucionCodId solicitud = devolucionService
                        .getSolicitudDevolucionById(new BigDecimal(devLibSolicitudesData.getConsecutivo()));
                // aqui se envía la solicitud de forma que la reciba el wizard
                devolucionLiberacionWzBean.cargarSolicitud(solicitud);
            }
        } catch (Exception e) {
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Habilita el campo 'Fecha Hasta' de Solicitud si es el caso. */
    public void habilitarFechaSolicitudHasta() {
        fechaSolHastaHabilitado = (devolucionFilter.getFechaSolicitudHasta() != null);
    }

    /**
     * Metodo para limpiar los filtros.
     */
    public void limpiarBusqueda() {
        log.debug("entro en limpiarBusqueda()");
        filtros.clear();
        this.devolucionLiberacionCipLazyModal = null;
        devolucionFilter = new DatosDevolucionLiberacion();

        if (prefijoOficio != null)
            filtros.setOficioPstSolicitante(new String(prefijoOficio));
        this.fechaSolHastaHabilitado = false;
    }

    /**
     * Metodo para cancelar la devolucion de codigos de la solicitud.
     */
    public void cancelarDevolucion() {
        log.debug("entro en cancelarDevolucion()");
        log.debug("registroSeleccionado=> " + devLibSolicitudesData.toString());
        boolean estatusValido = false;

        try {
            if (devLibSolicitudesData != null) {
                devLibSolicitudesData.setCancelarDisponible(estatusValido);
                log.debug("isDisponible value: " + devLibSolicitudesData.isCancelarDisponible());

                SolicitudDevolucionCodId solicitud = devolucionService.getSolicitudDevolucionById(
                        new BigDecimal(devLibSolicitudesData.getConsecutivo()));

                estatusValido = (solicitud.getEstadoSolicitud().getCodigo()
                        .equals(EstadoSolicitud.SOLICITUD_PREVENIDA)
                        || solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PRORROGA)
                        || solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE));

                if (estatusValido) {
                    log.debug("Estatus valido para Cancelar? " + estatusValido);
                    String consecutivo = devLibSolicitudesData.getConsecutivo();
                    solicitud = devolucionService.cancelarSolicitudDevolucion(solicitud);
                    if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {
                        MensajesBean.addInfoMsg(MSG_ID, "Solicitud " + consecutivo + " cancelada correctamente.", "");
                    } else {
                        StringBuffer sbMensaje = new StringBuffer();
                        sbMensaje.append("No se ha podido cancelar la solicitud ").append(consecutivo).append(".");
                        MensajesBean.addErrorMsg(MSG_ID, sbMensaje.toString(), "");
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "No se puede cancelar una solicitud en estado: "
                            + devLibSolicitudesData.getEstatusSolicitud(), "");
                }
            }
        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Metodo para Activar o Desactivar la devolucion de codigos desde el tablero.
     */ // devolucionLiberacionCipLazyModal
    public void activarDescativarLiberacion() {
        log.debug("entro en activarDescativarLiberacion()");
        log.debug("registroSeleccionado --> "
                + devLibSolicitudesData);
        // habilitaTx

        try {
            if (devLibSolicitudesData != null) {

                log.debug("Valor de liberacion: "
                        + devLibSolicitudesData.getSolicitudDevolucion().getDevolucionesSolicitadas().get(0)
                                .getLiberacionHabilitada());
                DevolucionSolicitud devolucionSolicitada = devLibSolicitudesData.getSolicitudDevolucion()
                        .getDevolucionesSolicitadas().get(0);
                if (devolucionSolicitada != null) {
                    devolucionService.habilitarLiberacion(
                            devolucionSolicitada,
                            devLibSolicitudesData.getSolicitudDevolucion().getDevolucionesSolicitadas().get(0)
                                    .getLiberacionHabilitada());
                    if (devLibSolicitudesData.getSolicitudDevolucion().getDevolucionesSolicitadas().get(0)
                            .getLiberacionHabilitada().equals(DevolucionSolicitud.LIBERACION_HABILITADA)) {
                        MensajesBean.addInfoMsg(MSG_ID, "Se a realizado la Activacion de la Liberacion!", "");
                    } else {
                        MensajesBean.addInfoMsg(MSG_ID, "Se a realizado la Desactivacion de la Liberacion!", "");
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "No se puede Desactivar el Tramite de liberacion: ", "");
                }
            }
        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    public void reload() throws IOException {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        ec.redirect(((HttpServletRequest) ec.getRequest()).getRequestURI());
    }

    /**
     * Metodo para generar el oficio de manera directa desde el tablero.
     * @param solicitud
     */
    public void generaOficio(SolicitudDevolucionCodId solicitud) {
        log.debug("Solicitud Dev Seleccionada: " + solicitud.getId());
        try {
            generadorOficiosBean.limpiarOficio();
            generadorOficiosBean.setsolicitud(solicitud);
            generadorOficiosBean.cargaOficio();
        } catch (Exception e) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    public Integer getRegistrosPorPagina() {
        return registrosPorPagina;
    }

    public void setRegistrosPorPagina(Integer registrosPorPagina) {
        this.registrosPorPagina = registrosPorPagina;
    }

    public String getPrefijoOficio() {
        return prefijoOficio;
    }

    public void setPrefijoOficio(String prefijoOficio) {
        this.prefijoOficio = prefijoOficio;
    }

    public DatosDevolucionLiberacion getDevolucionFilter() {
        return devolucionFilter;
    }

    public void setDevolucionFilter(DatosDevolucionLiberacion devolucionFilter) {
        this.devolucionFilter = devolucionFilter;
    }

    public SolicitudDevLibData getDevLibSolicitudesData() {
        return devLibSolicitudesData;
    }

    public void setDevLibSolicitudesData(SolicitudDevLibData devLibSolicitudesData) {
        this.devLibSolicitudesData = devLibSolicitudesData;
    }

    public DevolucionLibLazyModel getDevolucionLiberacionCipLazyModal() {
        return devolucionLiberacionCipLazyModal;
    }

    public void setDevolucionLiberacionCipLazyModal(DevolucionLibLazyModel devolucionLiberacionCipLazyModal) {
        this.devolucionLiberacionCipLazyModal = devolucionLiberacionCipLazyModal;
    }

    public SolicitudDevolucionCodId getSolicitudDevolucion() {
        return solicitudDevolucion;
    }

    public void setSolicitudDevolucion(SolicitudDevolucionCodId solicitudDevolucion) {
        this.solicitudDevolucion = solicitudDevolucion;
    }

    public boolean isFechaSolHastaHabilitado() {
        return fechaSolHastaHabilitado;
    }

    public void setFechaSolHastaHabilitado(boolean fechaSolHastaHabilitado) {
        this.fechaSolHastaHabilitado = fechaSolHastaHabilitado;
    }

    public DevolucionLiberacionWzBean getDevolucionLiberacionWzBean() {
        return devolucionLiberacionWzBean;
    }

    public void setDevolucionLiberacionWzBean(DevolucionLiberacionWzBean devolucionLiberacionWzBean) {
        this.devolucionLiberacionWzBean = devolucionLiberacionWzBean;
    }

    public GeneradorOficiosBean getGeneradorOficiosBean() {
        return generadorOficiosBean;
    }

    public void setGeneradorOficiosBean(GeneradorOficiosBean generadorOficiosBean) {
        this.generadorOficiosBean = generadorOficiosBean;
    }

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

}
