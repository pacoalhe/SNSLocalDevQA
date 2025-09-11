package mx.ift.sns.web.backend.nng.redistribucion;

import java.io.Serializable;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.negocio.IConfiguracionFacade;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.filtros.DatosConsultarFiltrosGenerales;
import mx.ift.sns.web.backend.util.PaginatorUtil;

@ManagedBean(name = "consultarCambioIdoAsignatarioNngBean")
@ViewScoped
public class ConsultarCambioIdoAsignatarioNngBean implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarCambioIdoAsignatarioNngBean.class);

    /** Id del mensajes. */
    private static final String MSG_ID = "MSG_CambioAsignatarioIdo";

    /** filtro general para enviar al datalazy */
    private FiltroBusquedaSolicitudes filtros;

    /** listado para filtrar en tabla datalazy */
    private DatosConsultarFiltrosGenerales datosFiltros;

    /** cantidad de registros de pagina */
    private Integer registrosPorPagina;

    /** Prefijo para la búsqueda de oficios. */
    private String prefijoOficio;

    /** Indica si el campo 'Fecha Hasta' de Solicitud está habilitado. */
    private boolean fechaSolHastaHabilitado = false;

    /** Indica si el campo 'Fecha Hasta' de Redistribución está habilitado. */
    private boolean fechaRedistHastaHabilitada = false;

    // /** Solicitud seleccionada en la tabla de búsqueda de Asignaciones IDN. */
    // private DetalleAsignacionCodigoIdn registroSeleccionado;
    //
    // /** Modelo Lazy para carga de solicitudes de Asignaciones IDN. */
    // private AsignacionCodigoIdnLazyModel asignacionesIdnLazyModal;
    //
    // /** INECCIONES DE FACADE, EJB, SERVICES,. ETC **/
    /** Servicio de Numeración No Geográfica. */
    @EJB(mappedName = "NumeracionNoGeograficaFacade")
    private INumeracionNoGeograficaFacade nngService;

    /** Servicio de ConfiguracionFacade. */
    @EJB(mappedName = "ConfiguracionFacade")
    private IConfiguracionFacade configuracionFacade;

    public ConsultarCambioIdoAsignatarioNngBean() {
        // TODO Auto-generated constructor stub
    }

    /** Inicializa el Bean. */
    @PostConstruct
    public void init() {
        try {
            LOGGER.debug("iniciando bean consultarCambioIdoAsignatarioNngBean...");
            filtros = new FiltroBusquedaSolicitudes();
            datosFiltros = new DatosConsultarFiltrosGenerales();

            /* Iniciar los datos de las listas para filtros */
            datosFiltros.setListaProveedores(nngService.findAllProveedoresActivos());
            datosFiltros.setListaEstados(nngService.findAllEstadosSolicitud());
            datosFiltros.setListaOficiosDisponibles(nngService.findAllTiposDestinatario());

            // Plantilla de oficio PST Solicitante
            prefijoOficio = configuracionFacade.getParamByName(Parametro.PREFIJO);
            LOGGER.info("PREFIJO=> " + prefijoOficio);
            datosFiltros.setOficioPstSolicitante(new String(prefijoOficio));

            registrosPorPagina = Integer
                    .parseInt(configuracionFacade.getParamByName(Parametro.REGISTROS_POR_PAGINA_BACK));
            filtros.setResultadosPagina(registrosPorPagina);

            // asignacionesIdnLazyModal = new AsignacionCodigoIdnLazyModel();
            // asignacionesIdnLazyModal.setFiltros(filtros);
            // asignacionesIdnLazyModal.setService(ngService);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, e.getMessage(), MSG_ID);
        }
    }

    /**
     * Metodo para realizar la busqueda de solicitudes mediante los filtros
     */
    public void realizarBusqueda() {
        LOGGER.debug("iniciando bean realizarBusqueda()");
        try {
            // if (asignacionesIdnLazyModal == null) {
            // filtros = new FiltroBusquedaSolicitudes();
            // asignacionesIdnLazyModal = new AsignacionCodigoIdnLazyModel();
            // asignacionesIdnLazyModal.setFiltros(filtros);
            // // TODO AQUI PODRÍA ENVIAR SOLO LA LISTA DE LA QUERY PARA SETEAR
            //// asignacionesIdnLazyModal.setService(ngService);
            // }
            //
            // asignacionesIdnLazyModal.clear();
            LOGGER.debug("getConsecutivo()=> " + datosFiltros.getConsecutivo());
            LOGGER.debug("getFolioVE()=> " + datosFiltros.getFolioVE());

            filtros.setResultadosPagina(registrosPorPagina);
            LOGGER.debug("filtros=> " + filtros.toString());

            PaginatorUtil.resetPaginacion("FRM_ConsultarCambiosIdoAsignatarioNng:TBL_Solicitudes",
                    filtros.getResultadosPagina());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Metodo para limpiar los filtros de busqueda
     */
    public void limpiarBusqueda() {
        LOGGER.debug("iniciando bean limpiarBusqueda()");
        filtros.clear();
        // this.asignacionesIdnLazyModal = null;
        datosFiltros = new DatosConsultarFiltrosGenerales();

        if (prefijoOficio != null)
            datosFiltros.setOficioPstSolicitante(new String(prefijoOficio));
    }

    // public void nuevoCambioIdoRed() {
    // LOGGER.debug("iniciando bean nuevoCambioIdoRed()");
    // }

    public void editarCambioIdoRed() {
        LOGGER.debug("iniciando bean editarCambioIdoRed()");
    }

    /** Habilita el campo 'Fecha Hasta' de Solicitud si procede. */
    public void habilitarFechaSolicitudHasta() {
        fechaSolHastaHabilitado = (datosFiltros.getFechaSolDesde() != null);
    }

    /** Habilita el campo 'Fecha Hasta' de Solicitud si procede. */
    public void habilitarFechaRedistHasta() {
        fechaRedistHastaHabilitada = (datosFiltros.getFechaRedistDesde() != null);
    }

    // GETTERS Y SETTERS
    public FiltroBusquedaSolicitudes getFiltros() {
        return filtros;
    }

    public void setFiltros(FiltroBusquedaSolicitudes filtros) {
        this.filtros = filtros;
    }

    public DatosConsultarFiltrosGenerales getDatosFiltros() {
        return datosFiltros;
    }

    public void setDatosFiltros(DatosConsultarFiltrosGenerales datosFiltros) {
        this.datosFiltros = datosFiltros;
    }

    public Integer getRegistrosPorPagina() {
        return registrosPorPagina;
    }

    public void setRegistrosPorPagina(Integer registrosPorPagina) {
        this.registrosPorPagina = registrosPorPagina;
    }

    public boolean isFechaSolHastaHabilitado() {
        return fechaSolHastaHabilitado;
    }

    public void setFechaSolHastaHabilitado(boolean fechaSolHastaHabilitado) {
        this.fechaSolHastaHabilitado = fechaSolHastaHabilitado;
    }

    public boolean isFechaRedistHastaHabilitada() {
        return fechaRedistHastaHabilitada;
    }

    public void setFechaRedistHastaHabilitada(boolean fechaRedistHastaHabilitada) {
        this.fechaRedistHastaHabilitada = fechaRedistHastaHabilitada;
    }

    // public DetalleAsignacionCodigoIdn getRegistroSeleccionado() {
    // return registroSeleccionado;
    // }
    //
    // public void setRegistroSeleccionado(DetalleAsignacionCodigoIdn registroSeleccionado) {
    // this.registroSeleccionado = registroSeleccionado;
    // }
    //
    // public AsignacionCodigoIdnLazyModel getAsignacionesIdnLazyModal() {
    // return asignacionesIdnLazyModal;
    // }
    //
    // public void setAsignacionesIdnLazyModal(AsignacionCodigoIdnLazyModel asignacionesIdnLazyModal) {
    // this.asignacionesIdnLazyModal = asignacionesIdnLazyModal;
    // }
}
