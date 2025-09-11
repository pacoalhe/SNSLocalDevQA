package mx.ift.sns.web.backend.cauto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.inject.Inject;

import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cauto.EstadoCargaArchivo;
import mx.ift.sns.modelo.cauto.ProveedorEntity;
import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;
import mx.ift.sns.modelo.solicitud.TipoNumeracionSol;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.IConfiguracionFacade;
import mx.ift.sns.negocio.cauto.ICIRIntegracionService;
import mx.ift.sns.negocio.cauto.ICPSIAsignacionService;
import mx.ift.sns.negocio.cauto.ICPSICesionSolicitadaService;
import mx.ift.sns.negocio.cauto.ICPSILiberacionSolicitadaService;
import mx.ift.sns.negocio.cauto.ICPSNAsignacionService;
import mx.ift.sns.negocio.cauto.ICPSNLiberacionService;
import mx.ift.sns.negocio.cauto.ICPSNLiberacionSolicitadaService;
import mx.ift.sns.negocio.cauto.ICargaAutoService;
import mx.ift.sns.negocio.cauto.ICatClaveService;
import mx.ift.sns.negocio.cauto.IMNCLiberacionService;
import mx.ift.sns.negocio.cauto.INgCesionService;
import mx.ift.sns.negocio.cauto.INgLiberacionSolicitadaService;
import mx.ift.sns.negocio.cauto.INgRedistribucionService;
import mx.ift.sns.negocio.cauto.INumNngSolicitadaService;
import mx.ift.sns.negocio.cauto.INumSolicitadaService;
import mx.ift.sns.negocio.cauto.IProveedorAutoService;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.cidn.devolucion.ISolicitudAutoDevolucionService;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.cauto.formatos.EFormato107;
import mx.ift.sns.web.backend.cauto.formatos.EFormato108;
import mx.ift.sns.web.backend.cauto.formatos.EFormato109;
import mx.ift.sns.web.backend.cauto.formatos.EFormato110;
import mx.ift.sns.web.backend.cauto.formatos.EFormato111;
import mx.ift.sns.web.backend.cauto.formatos.EFormato112;
import mx.ift.sns.web.backend.cauto.formatos.EFormato113;
import mx.ift.sns.web.backend.cauto.formatos.EFormato114;
import mx.ift.sns.web.backend.cauto.formatos.EFormato115;
import mx.ift.sns.web.backend.cauto.formatos.EFormato116;
import mx.ift.sns.web.backend.cauto.formatos.EFormato117;
import mx.ift.sns.web.backend.cauto.formatos.EFormato119;
import mx.ift.sns.web.backend.cauto.formatos.EFormato121;
import mx.ift.sns.web.backend.cauto.formatos.EFormato122;
import mx.ift.sns.web.backend.cauto.formatos.EFormato125;
import mx.ift.sns.web.backend.cauto.formatos.EFormato126;
import mx.ift.sns.web.backend.cauto.formatos.EFormato128;
import mx.ift.sns.web.backend.cauto.formatos.EFormato129;
import mx.ift.sns.web.backend.cauto.formatos.EFormato130;
import mx.ift.sns.web.backend.cauto.formatos.EFormato131;
import mx.ift.sns.web.backend.common.MensajesBean;

@ManagedBean(name = "consultaTramitesBean")
@ViewScoped
public class ConsultaTramitesBean implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultaTramitesBean.class);

    /** Id del mensajes. */
    private static final String MSG_ID = "MSG_Consultatramite";

    private static final String MSG_ID_VER = "MSG_VerConsultatramite";

    private List<CargaAutoEntity> listArchivos;

    private CargaAutoEntity cargaAutoSeleccionada;

    private DatosFiltrosConsultaTramites dataFiltros;

    private DatosVerConsultaTramites dataVerTramite;

    private Integer cantidadPaginas;

    private List<Integer> itemsPage;

    /** Catálogo de estados de solicitud. */
    private List<EstadoSolicitud> listaEstados;


    /** Servicio de CargaAutomaticaService. */
    @EJB(mappedName = "CargaAutomaticaService")
    private ICargaAutoService cargaAutoService;

    /** Servicio de NumSolicitadaArchivosService. */
    @EJB(mappedName = "NumSolicitadaArchivosService")
    private INumSolicitadaService numSolicitadaAutoService;

    /** Servicio de NumSolicitadaArchivosService. */
    @EJB(mappedName = "NngNumeracionSolicitadaService")
    private INumNngSolicitadaService numNngSolicitadaService;

    @EJB(mappedName = "NgCesionSolicitadaService")
    private INgCesionService ngCesionService;

    @EJB(mappedName = "NgLiberacionSolicitadaService")
    private INgLiberacionSolicitadaService ngLiberacionService;

    @EJB(mappedName = "NgRedistribucionSolicitadaService")
    private INgRedistribucionService ngRedistribucionService;

    @EJB(mappedName = "AsignacionCodigosPstService")
    private IAsignacionCodIdnService asignacionCodigoService;
    
    @EJB(mappedName = "CPSNAsignacionService")
    private ICPSNAsignacionService asignacionCPSNService;

    @EJB(mappedName = "CPSIAsignacionService")
    private ICPSIAsignacionService asignacionCPSIService;

    /** Servicio de ProveedorAutoService. */
    @EJB(mappedName = "ProveedorAutoService")
    private IProveedorAutoService provAutoService;

    /** Servicio de ConfiguracionFacade. */
    @EJB(mappedName = "ConfiguracionFacade")
    private IConfiguracionFacade configuracionFacade;

    /** Servicio de ProveedoresService. */
    @EJB(mappedName = "ProveedoresService")
    private IProveedoresService proveedoresService;

    /** Servicio de Solicitudes. */
    @EJB(mappedName = "SolicitudesService")
    private ISolicitudesService solicitudService;

    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;

    /** Servicio de SolicitudAutoDevolucionService. */
    @EJB(mappedName = "SolicitudAutoDevolucionService")
    private ISolicitudAutoDevolucionService devolucionAutoService;
    
    /** Servicio de IntegracionNng. */
    @EJB(mappedName = "CIRIntegracionService")
    private ICIRIntegracionService iCIRIntegracionService;

    /** Servicio de SolicitudAutoDevolucionService. */
    @EJB(mappedName = "MNCLiberacionService")
    private IMNCLiberacionService iMNCLiberacionService;
     
    @EJB(mappedName = "CPSILiberacionSolicitadaService")
    private ICPSILiberacionSolicitadaService IliberacionCPSIService;

    @EJB(mappedName = "CPSNLiberacionService")
    private ICPSNLiberacionService icpsnLiberacionService;

    @EJB(mappedName = "CPSNLiberacionSolicitada")
    private ICPSNLiberacionSolicitadaService icpnsLiberacionSolicitadaService;

    
    @EJB (mappedName = "CatClaveService")
    private ICatClaveService icatClaveServicio;
    
    /** Servicio de NumSolicitadaArchivosService. */
    @EJB(mappedName = "CpsiCesionSolicitadaService")
    private ICPSICesionSolicitadaService iCPSICesionSolicitadaService;
    
    
    
    private Solicitud solicitudCargaAuto;

    private boolean tramiteDisable = false;

    private boolean prorrogaDisable = false;

    private boolean desistidoDisable = false;


    /*** E-FORMATOS **/
    @Inject
    private EFormato107 formato107;

    @Inject
    private EFormato108 formato108;

    @Inject
    private EFormato109 formato109;

    @Inject
    private EFormato110 formato110;

    @Inject
    private EFormato113 formato113;

    @Inject
    private EFormato114 formato114;
    
    @Inject
    private EFormato115 formato115;
    
    @Inject
    private EFormato116 formato116;

    @Inject
    private EFormato117 formato117;

    @Inject
    private EFormato112 formato112;

    @Inject
    private EFormato119 formato119;

    @Inject
    private EFormato122 formato122;
    
    @Inject
    private EFormato121 formato121;
    
    @Inject
    private EFormato125 formato125;

    @Inject
    private EFormato126 formato126;

    @Inject
    private EFormato129 formato129;
    
    @Inject
    private EFormato131 formato131;
    
    @Inject
    private EFormato128 formato128;

    
    @Inject
    private EFormato111 formato111;
    
    @Inject
    private EFormato130 formato130;

    private String estatusApply = null;

    private CargaAutoEntity registroSeleccionado=null;

    /** Constructor. */
    public ConsultaTramitesBean() {
    }

    /** Inicializa el Bean. */
    @PostConstruct
    public void init() throws Exception {
        dataFiltros = new DatosFiltrosConsultaTramites();
        dataVerTramite = new DatosVerConsultaTramites();
        limpiarBusqueda();
        cantidadPaginas = Integer.parseInt(configuracionFacade.getParamByName(Parametro.REGISTROS_POR_PAGINA_BACK));
        itemsPage = new ArrayList<>(Arrays.asList(5, 10, 15, 25, 50, 100));
        iniciarValoresTramites();
        dataFiltros.setListProveedores(responseProveedoresActivos());
        dataFiltros.setListTipoSolicitudes(responseTipoSolicitudes());
        // Listado de estado de solicitudes
        listaEstados = solicitudService.findAllEstadosTramiteSolicitudAndErrores();
        ejecutarFindAll();
    }

    public void ejecutarFindAll() {
        listArchivos = new ArrayList<>();
        try {
           listArchivos = cargaAutoService.findAll();
        } catch (Exception e) {
            LOGGER.error("Error: ", e);
        }
    }

    @SuppressWarnings("deprecation")
    public void realizarConsultaTramite() {
        LOGGER.debug("PST=> " + dataFiltros.getProvSeleccionado());
        LOGGER.debug("tipoSolicitud=> " + dataFiltros.getTipoSolicitud());
        LOGGER.debug("fechaSolicitudIni=> " + dataFiltros.getNumIniciofchSolicitud());
        LOGGER.debug("fechaSolicitudEnd=> " + dataFiltros.getNumFinalfchSolicitud());
        LOGGER.debug("folioVE=> " + dataFiltros.getIdfolioVE());
        LOGGER.debug("ESTATUS=> "+ dataFiltros.getEstadoSeleccionado());

        java.sql.Date dateSolEndAux = null;
        java.sql.Date dateSolInitAux = null;
        if (Objects.nonNull(dataFiltros.getNumIniciofchSolicitud())){
            dataFiltros.getNumIniciofchSolicitud().setHours(0);
            dataFiltros.getNumIniciofchSolicitud().setMinutes(0);
            dataFiltros.getNumIniciofchSolicitud().setSeconds(0);
            dateSolInitAux = new java.sql.Date(dataFiltros.getNumIniciofchSolicitud().getTime());

            if (Objects.isNull(dataFiltros.getNumFinalfchSolicitud())){
                dataFiltros.getNumIniciofchSolicitud().setHours(23);
                dataFiltros.getNumIniciofchSolicitud().setMinutes(59);
                dataFiltros.getNumIniciofchSolicitud().setSeconds(59);
                dateSolEndAux = new java.sql.Date(dataFiltros.getNumIniciofchSolicitud().getTime());
            }else {
                dataFiltros.getNumFinalfchSolicitud().setHours(23);
                dataFiltros.getNumFinalfchSolicitud().setMinutes(59);
                dataFiltros.getNumFinalfchSolicitud().setSeconds(59);
                dateSolEndAux = new java.sql.Date(dataFiltros.getNumFinalfchSolicitud().getTime());
            }

            LOGGER.debug("fechaSolicitud FINAL=> " + dateSolEndAux);
        }
        // Comprobamos fechas de inicio y final
        if (Objects.nonNull(dataFiltros.getNumFinalfchSolicitud()) && Objects.isNull(dataFiltros.getNumIniciofchSolicitud()) ) {
            MensajesBean.addErrorMsg(MSG_ID, "La fecha de solicitud desde es requerida.", "");
            return;
        }

        // Comprobamos fechas de inicio y final
        if ((dataFiltros.getNumIniciofchSolicitud() != null && dataFiltros.getNumFinalfchSolicitud() != null)
                && (dataFiltros.getNumFinalfchSolicitud().before(dataFiltros.getNumIniciofchSolicitud()))) {
            MensajesBean.addErrorMsg(MSG_ID, "La fecha final debe ser mayor o igual a la fecha de inicio", "");
            return;
        }


        try {
            Proveedor prov = null;
            if (dataFiltros.getProvSeleccionado() != null)
                prov = proveedoresService.getProveedorById(dataFiltros.getProvSeleccionado().getId());
            responseDataQueryConstruida(prov, dataFiltros.getTipoSolicitud(), dateSolInitAux, dateSolEndAux,
                    dataFiltros.getIdfolioVE(), dataFiltros.getEstadoSeleccionado());
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error: " + e.getMessage());
        }

    }

    private void iniciarValoresTramites() {
        cargaAutoSeleccionada = null;
        dataVerTramite.setListArchivosErrores(null);
        dataVerTramite.setListNumSolicitada(null);
        dataVerTramite.setListCesionDerechos(null);
        dataVerTramite.setListLiberacion(null);
        dataVerTramite.setListRedistribucion(null);
        dataVerTramite.setListAsigCodigosIdn(null);
        dataVerTramite.setListNngSolicitada(null);
        dataVerTramite.setListaDevLiberaciones(null);
        dataVerTramite.setListMncLiberar(null);
        dataVerTramite.setListH3114(null);
        dataVerTramite.setListH3116(null);
        dataVerTramite.setListH3117(null);
        dataVerTramite.setListH3126(null);
        dataVerTramite.setListH3129(null);
        dataVerTramite.setListH3131(null);
        dataVerTramite.setListIntegracionSolicitadaNng(null);
    }

    public void verTramite(BigDecimal idArchivo) {

        iniciarValoresTramites();
        cargaAutoSeleccionada = responseByIdArchivo(idArchivo);

        if (cargaAutoSeleccionada == null) {
        	LOGGER.error("Error: Problemas al intentar seleccionar un archivo de la tabla.");
            MensajesBean.addWarningMsg(MSG_ID, "Problemas al intentar seleccionar un archivo de la tabla.", MSG_ID);
            return;
        }

        LOGGER.debug("cargaAutoSeleccionada=> " + cargaAutoSeleccionada.toString());

        try {
            if (cargaAutoSeleccionada.getEstatusCarga().getEstatus().trim().equalsIgnoreCase("con errores")) {
                LOGGER.debug("Tiene errores se va procesar la visualización de la tabla con FormatoDTO.");

                if (cargaAutoSeleccionada.getErrorJson() != null
                        && !cargaAutoSeleccionada.getErrorJson().isEmpty()) {
                    Gson gson = new Gson();
                    FormatoDTO formato = gson.fromJson(cargaAutoSeleccionada.getErrorJson(), FormatoDTO.class);
                    if (formato != null) {
                        LOGGER.debug("Formato: " + formato.getFormato());
                        if (formato.getErrores() != null && formato.getErrores().size() > 0)
                            dataVerTramite.setListArchivosErrores(formato.getErrores());
                    }
                } else {
                    MensajesBean.addInfoMsg(MSG_ID_VER,
                            "Cambio la forma de visualizar los errores, por lo que el trámite es de la versión anterior. "
                                    + "Es necesario adaptar funcionalidad FormatoDTO.",
                            MSG_ID_VER);
                }
            } else {
                LOGGER.debug("No contiene errores se va procesar la visualización de la solicitud.");

                if (cargaAutoSeleccionada.getSolicitud() != null) {
                    LOGGER.debug("Solicitud=> " + cargaAutoSeleccionada.getSolicitud().toString());
                    BigDecimal idSol = cargaAutoSeleccionada.getSolicitud().getId();
                    Integer tipoSol = cargaAutoSeleccionada.getSolicitud().getTipoSolicitud().getCdg();
                    tablaVerTramites(idSol, tipoSol);
                } else
                    LOGGER.debug("No contine una solicitud asignada...");
            }
        } catch (Exception e) {
            LOGGER.error("Error: ", e);
        }

    }

    private void tablaVerTramites(BigDecimal idSol, Integer tipoSolicitud) {
        LOGGER.debug("entro en tablaVerTramites()..." + tipoSolicitud);

        switch (tipoSolicitud) {
        case 1: // caso asignacion numeracion 107
            formato107 = new EFormato107();
            formato107.setNumSolicitadaAutoService(numSolicitadaAutoService);
            dataVerTramite.setListNumSolicitada(formato107.verSolicitudAsignacionNumeracion(idSol));
            LOGGER.debug("Trae: " + dataVerTramite.getListNumSolicitada().size() + " numeraciones");
            break;
        case 2: // caso cesion derecho 108
            formato108 = new EFormato108();
            formato108.setNgCesionService(ngCesionService);
            dataVerTramite.setListCesionDerechos(formato108.verSolicitudCesionDerechos(idSol));
            LOGGER.debug("Trae: " + dataVerTramite.getListCesionDerechos().size() + " numeraciones");
            break;
        case 3: // caso liberacion 110
            formato110 = new EFormato110();
            formato110.setNgLiberacionService(ngLiberacionService);
            dataVerTramite.setListLiberacion(formato110.verSolicitudLiberacion(idSol));
            LOGGER.debug("Trae: " + dataVerTramite.getListLiberacion().size() + " numeraciones");
            break;
        case 4: // caso redistribucion h3109
            formato109 = new EFormato109();
            formato109.setNgRedistribucionService(ngRedistribucionService);
            dataVerTramite.setListRedistribucion(formato109.verSolicitudRedistribucion(idSol));
            LOGGER.debug("Trae: " + dataVerTramite.getListRedistribucion().size() + " numeraciones");
            break;
        case 7: // caso asignación nng específica h3113
            formato113 = new EFormato113();
            formato113.setNumNngService(numNngSolicitadaService);
            dataVerTramite.setListNngSolicitada(formato113.verSolicitudAsignacionNngEspecífica(idSol));
            if (Objects.nonNull(dataVerTramite.getListArchivosErrores()) && dataVerTramite.getListArchivosErrores().isEmpty() && !dataVerTramite.getListNngSolicitada().isEmpty()
                    && cargaAutoSeleccionada.getSolicitud().getTipoSolicitud().getCdg() == 7)
                dataVerTramite.setActivaTabla(true);
            LOGGER.debug("Trae: " + dataVerTramite.getListNngSolicitada().size() + " numeraciones");
            break;
            
        case 8: // caso cesión nng bloque h3115
        	formato115 = new EFormato115();
        	formato115.setNumNngService(numNngSolicitadaService);
        	dataVerTramite.setListH3115(formato115.verSolicitudCesionNngBloque(idSol));
        	if ((dataVerTramite.getListArchivosErrores() == null || dataVerTramite.getListArchivosErrores().isEmpty()) 
        	&& !dataVerTramite.getListH3115().isEmpty())
                dataVerTramite.setActivaTabla(true);
            LOGGER.debug("Trae: " + dataVerTramite.getListH3116().size() + " numeraciones");
        	break;
        	
        case 9: // caso liberación nng específica h3117
        	formato117 = new EFormato117();
        	formato117.setNumNngService(numNngSolicitadaService);
        	dataVerTramite.setListH3117(formato117.verSolicitudCesionNngEspecífica(idSol));
        	if ((dataVerTramite.getListArchivosErrores() == null || dataVerTramite.getListArchivosErrores().isEmpty()) 
            && !dataVerTramite.getListH3117().isEmpty())
                dataVerTramite.setActivaTabla(true);
            LOGGER.debug("Trae: " + dataVerTramite.getListH3117().size() + " numeraciones");
            break;
        case 11: // caso asignación cpsn h3126
        	formato126 = new EFormato126();
        	formato126.setCpsnService(asignacionCPSNService);
        	dataVerTramite.setListH3126(formato126.verSolicitudAsignacionCPSN(idSol));
        	if ((dataVerTramite.getListArchivosErrores() == null || dataVerTramite.getListArchivosErrores().isEmpty()) 
            && !dataVerTramite.getListH3126().isEmpty())
        		dataVerTramite.setActivaTabla(true);
                LOGGER.debug("Trae: " + dataVerTramite.getListH3126().size() + " codigos");
            break;
        case 13:
        	formato128 = new EFormato128();
        	formato128.setIcpnsLiberacionSolicitadaService(icpnsLiberacionSolicitadaService);
        	dataVerTramite.setListH3128(formato128.consultaDevolucion(idSol));
        	
        	if ((dataVerTramite.getListArchivosErrores() == null || dataVerTramite.getListArchivosErrores().isEmpty()) 
                    && !dataVerTramite.getListH3128().isEmpty())
                		dataVerTramite.setActivaTabla(true);
                        LOGGER.debug("Trae: " + dataVerTramite.getListH3128().size() + " codigos");
        	
        	
        	break;
        case 14: // caso asignación cpsn h3129
        	formato129 = new EFormato129();
        	formato129.setCpsiService(asignacionCPSIService);
        	dataVerTramite.setListH3129(formato129.verSolicitudAsignacionCPSI(idSol));
        	if ((dataVerTramite.getListArchivosErrores() == null || dataVerTramite.getListArchivosErrores().isEmpty()) 
            && !dataVerTramite.getListH3129().isEmpty())
        		dataVerTramite.setActivaTabla(true);
                LOGGER.debug("Trae: " + dataVerTramite.getListH3129().size() + " codigos");
        	break;
        	
        case 15: // caso cesión nng bloque h3115
        	formato130 = new EFormato130();
        	formato130.setNumCpsiService(iCPSICesionSolicitadaService);
        	dataVerTramite.setListH3130(formato130.verSolicitudCesionCpsi(idSol));
        	if ((dataVerTramite.getListArchivosErrores() == null || dataVerTramite.getListArchivosErrores().isEmpty()) 
        	&& !dataVerTramite.getListH3115().isEmpty())
                dataVerTramite.setActivaTabla(true);
            LOGGER.debug("Trae: " + dataVerTramite.getListH3115().size() + " numeraciones");

        case 16: // caso liberación MNC h3125
            formato131 = new EFormato131();
            formato131.setCpsiLiberacionSolicitadaService(IliberacionCPSIService);; 
            dataVerTramite.setListH3131(formato131.verLiberacionSolicitadaCPSI(idSol));
            if (!dataVerTramite.getListH3131().isEmpty()) 
                dataVerTramite.setActivaTabla(true);
            LOGGER.debug("Trae: " + dataVerTramite.getListH3131().size() + " códigos");
            break;   		   
        case 19:
        	formato111 = new EFormato111();
        	formato111.setCatClaveService(icatClaveServicio);
        	dataVerTramite.setListH3111(formato111.consultaClavesNoGeografico(idSol));
        	 if (!dataVerTramite.getListH3111().isEmpty()) 
                 dataVerTramite.setActivaTabla(true);
             LOGGER.debug("Trae: " + dataVerTramite.getListH3111().size() + " códigos");
        	break;
        case 20: // caso asignación Nnng bloque h3112
            formato112 = new EFormato112();
            formato112.setNumNngService(numNngSolicitadaService);
            dataVerTramite.setListNngSolicitada(formato112.verSolicitudAsignacionNngBloque(idSol));
            if ((Objects.nonNull(dataVerTramite.getListArchivosErrores()) && dataVerTramite.getListArchivosErrores().isEmpty()) &&
                    (Objects.nonNull(dataVerTramite.getListNngSolicitada()) && !dataVerTramite.getListNngSolicitada().isEmpty())
                    && cargaAutoSeleccionada.getSolicitud().getTipoSolicitud().getCdg() == 20)
                dataVerTramite.setActivaTabla(true);
            LOGGER.debug("Trae: " + dataVerTramite.getListNngSolicitada().size() + " numeraciones");
            break;
        case 21: //
        	formato114 = new EFormato114();
        	formato114.setNumNngService(numNngSolicitadaService);
        	dataVerTramite.setListH3114(formato114.verSolicitudAsignacionNngEspecífica(idSol));
        	if ((dataVerTramite.getListArchivosErrores() == null || dataVerTramite.getListArchivosErrores().isEmpty()) 
            && !dataVerTramite.getListH3114().isEmpty())
                dataVerTramite.setActivaTabla(true);
            LOGGER.debug("Trae: " + dataVerTramite.getListH3114().size() + " numeraciones");
            break;
        case 22:
        	formato116 = new EFormato116();
        	formato116.setNumNngService(numNngSolicitadaService);
        	dataVerTramite.setListH3116(formato116.verSolicitudCesionNngEspecífica(idSol));
        	if ((dataVerTramite.getListArchivosErrores() == null || dataVerTramite.getListArchivosErrores().isEmpty()) 
        	&& !dataVerTramite.getListH3116().isEmpty())
                dataVerTramite.setActivaTabla(true);
            LOGGER.debug("Trae: " + dataVerTramite.getListH3116().size() + " numeraciones");
        	break;
        case 24: // caso codigos de identificacion h3119
            formato119 = new EFormato119();
            formato119.setAsignacionCodigoService(asignacionCodigoService);
            dataVerTramite.setListAsigCodigosIdn(formato119.verSolicitudAsignacionCodigosIdn(idSol));
            LOGGER.debug("Trae: " + dataVerTramite.getListAsigCodigosIdn().size() + " numeraciones");
            break;
        case 26: // caso integración de CIR NNG H3121
            formato121 = new EFormato121();
            formato121.setiCIRIntegracionService(iCIRIntegracionService);
            dataVerTramite.setListIntegracionSolicitadaNng(formato121.verSolicitudIntegracionCIRNng(idSol));
            if (Objects.nonNull(dataVerTramite.getListArchivosErrores()) && dataVerTramite.getListArchivosErrores().isEmpty()
                    && !dataVerTramite.getListIntegracionSolicitadaNng().isEmpty()
                    && cargaAutoSeleccionada.getSolicitud().getTipoSolicitud().getCdg() == 26)
                dataVerTramite.setActivaTabla(true);
            LOGGER.debug("Trae: " + dataVerTramite.getListIntegracionSolicitadaNng().size() + " integraciones");
            break;
        case 27: // caso dev. liberacion de codigos de Id. h3122
            formato122 = new EFormato122();
            formato122.setDevolucionAutoService(devolucionAutoService);
            dataVerTramite.setListaDevLiberaciones(formato122.verSolicitudDevolucionCodigosIdn(idSol));
            LOGGER.debug("Trae: " + dataVerTramite.getListaDevLiberaciones().size() + " devoluciones");
            break;
        case 30: // caso liberación MNC h3125
            formato125 = new EFormato125();
            formato125.setLiberacionService(iMNCLiberacionService);
            dataVerTramite.setListMncLiberar(formato125.verSolicitudLiberacionMnc(idSol));
            if (!dataVerTramite.getListMncLiberar().isEmpty())
                dataVerTramite.setActivaTabla(true);
            LOGGER.debug("Trae: " + dataVerTramite.getListMncLiberar().size() + " códigos");
            break;
        default:
            LOGGER.debug("No hay visualización del tipo de solicitud");
            MensajesBean.addErrorMsg(MSG_ID_VER, "Visualización de tipo de solicitud sin implementar", MSG_ID_VER);
            break;
        }
    }

    public void generarOficioTramite() {
        generadorOficiosBean.limpiarOficio();
        generadorOficiosBean.setsolicitud(cargaAutoSeleccionada.getSolicitud());
        generadorOficiosBean.setConsultaCargaTramitesVE(true);
        generadorOficiosBean.setEstatusCargaTramitesVE(cargaAutoSeleccionada.getEstatusCarga().getEstatus());
        generadorOficiosBean.cargaOficio();

    }

	public void continuarTramite() {
		String foliove = String.valueOf(cargaAutoSeleccionada.getSolicitud().getIdTramiteControl());
		String encodedFoliove = Base64.getEncoder().encodeToString(foliove.getBytes());
		LOGGER.debug("Folio encoded: " + encodedFoliove);
		String host = configuracionFacade.getParamByName(Parametro.URl_HOST);
		StringBuilder url = new StringBuilder();
		url.append("window.open(href ='");
		url.append(host);
		int codTipoSolicitud = cargaAutoSeleccionada.getSolicitud().getTipoSolicitud().getCdg();
		switch (codTipoSolicitud) {
		case 2:
			url.append("/numeracion-geografica/cesion/consultar-cesiones.xhtml?foliove=");
			break;
		case 4 :
			url.append("/numeracion-geografica/redistribucion/cambio-modalidad/consultar-redistribuciones.xhtml?foliove=");
			break;
		case 24:
			url.append("/codidn/asignacion/consultar-asignaciones-idoida.xhtml?foliove=");
			break;
		case 7:
			url.append("numeracion-no-geografica/asignacion/consultar-asignaciones-nng-especifica.xhtml?foliove=");
			break;
		case 20:
			url.append("numeracion-no-geografica/asignacion/consultar-asignaciones-nng-bloque.xhtml?foliove=");
			break;
		case 1:
			url.append("numeracion-geografica/asignacion/consultar-asignaciones.xhtml?foliove=");
			break;
		case 3:
			url.append("numeracion-geografica/liberacion/consultar-liberaciones.xhtml?foliove=");
			break;
		case 8:
			url.append("numeracion-no-geografica/cesion/consultar-cesiones-nng-bloque.xhtml?foliove=");
			break;
		case 9:
			url.append("numeracion-no-geografica/liberacion/consultar-liberaciones-nng-bloque.xhtml?foliove=");
			break;
		case 22:
			url.append("numeracion-no-geografica/cesion/consultar-cesiones-nng-especificas.xhtml?foliove=");
			break;
		case 28:
			url.append("mnc/asignacion/consultar-asignaciones-mnc.xhtml?foliove=");
			break;
		case 12:
			url.append("cpsn/cesion/consultar-cesiones-cpsn.xhtml?foliove=");
			break;
		case 14:
			url.append("cpsi/asignacion/consultar-asignaciones-cpsi.xhtml?foliove=");
			break;
		case 27:
			url.append("codidn/devolucion/consultar-devolucion-idoida.xhtml?foliove=");
			break;
		case 13:
			url.append("cpsn/liberacion/consultar-liberaciones-cpsn.xhtml?foliove=");
			break;
        case 19:
             url.append("clave-servicio/consultar-clave-servicio-nng.xhtml?foliove=");
             break;
		case 21:
			url.append("numeracion-no-geografica/liberacion/consultar-liberaciones-nng-especificas.xhtml?foliove=");
			break;
        case 38:
            url.append("numeracion-geografica/redistribucion/cambio-ido/consultar-integracion-ido.xhtml?foliove=");
            break;
        case 40:
            url.append("numeracion-geografica/redistribucion/cambio-ida/consultar-integracion-ida.xhtml?foliove=");
            break;
        case 11:
            url.append("cpsn/asignacion/consultar-asignaciones-cpsn.xhtml?foliove=");
            break;
        case 15:
            url.append("cpsi/cesion/consultar-cesiones-cpsi.xhtml?foliove=");
            break;
        case 26:
            SolicitudIntegracionCIR solicitudIntegracionCIR = (SolicitudIntegracionCIR)  cargaAutoSeleccionada.getSolicitud();
            if (solicitudIntegracionCIR.getIdTipoNumeracion().getIdTipoNumeracion().equals(TipoNumeracionSol.NNGESPECIFICA)){
                url.append("numeracion-no-geografica/integracion/ido-especifica/consultar-integracion-ido-nng-especifica.xhtml?foliove=");
            }else{
                url.append("numeracion-no-geografica/integracion/ido-bloque/consultar-integracion-ido-nng-bloque.xhtml?foliove=");
            }
            break;
        case 29://Para el tramite H3124, tambien falta el H3120
            url.append("mnc/cesion/consultar-cesiones-mnc.xhtml?foliove=");
            break;
        case 30://Para el tramite el H3125, liberaciones de codigos moviles
            url.append("mnc/liberacion/consultar-liberaciones-mnc.xhtml?foliove=");
            break;
        case 25://Para el tramite el H3120, numneracion nacional
            url.append("numeracion-geografica/redistribucion/cambio-concesionariored/consultar-integracion-red.xhtml?foliove=");
            			
            break;
        case 39://Para el tramite el H3120, numeracion NNG especifica
        	url.append("numeracion-no-geografica/redistribuciones/cambio-concesionario-red/esp/consultar-integracion-concesionario-red-esp.xhtml?foliove=");
        	
        	break;
        case 41://Para el tramite el H3120, numeracion NNG por bloque
        	url.append("numeracion-no-geografica/redistribuciones/cambio-concesionario-red/blo/consultar-integracion-concesionario-red-blo.xhtml?foliove=");
        	break;
		default:

		}
		RequestContext.getCurrentInstance().execute(url.append(encodedFoliove).append("')").toString());
	}

    public void cancelTramite(BigDecimal idArchivo) {
        cargaAutoSeleccionada = responseByIdArchivo(idArchivo);
    }

    public void cancelarTramite() {
        if (cargaAutoSeleccionada != null) {
            EstadoCargaArchivo edoCan = new EstadoCargaArchivo();
            edoCan.setId(EstadoCargaArchivo.SOLICITUD_CANCELADA);
            edoCan.setEstatus(EstadoCargaArchivo.SOLICITUD_CANCELADA_STR);
            cargaAutoSeleccionada.setEstatusCarga(edoCan);
            cargaAutoSeleccionada.setFechaEdicion(new Date());
            try {
                CargaAutoEntity cAutoDel = cargaAutoService.saveOrUpdateArchivo(cargaAutoSeleccionada);
                LOGGER.debug("cAutoDel=> " + cAutoDel.getSolicitud().toString());
                EstadoSolicitud edoSol = new EstadoSolicitud();
                edoSol.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
                edoSol.setDescripcion("Cancelada");
                cAutoDel.getSolicitud().setEstadoSolicitud(edoSol);
                solicitudService.saveOrUpdateSolicitud(cAutoDel.getSolicitud());
                cargaAutoSeleccionada.getSolicitud().setEstadoSolicitud(edoSol);

                for (int i = 0; i < listArchivos.size(); i++) {
                    if (listArchivos.get(i).getIdArchivo().equals(cargaAutoSeleccionada.getIdArchivo())) {
                        listArchivos.get(i).setEstatusCarga(cargaAutoSeleccionada.getEstatusCarga());
                        listArchivos.get(i).getSolicitud()
                                .setEstadoSolicitud(cargaAutoSeleccionada.getSolicitud().getEstadoSolicitud());
                    }
                }

                MensajesBean.addInfoMsg(MSG_ID,
                        "El trámite con identificador " + cargaAutoSeleccionada.getIdArchivo()
                                + " se ha cancelado correctamente.",
                        MSG_ID);
            } catch (Exception e) {
                e.printStackTrace();
                LOGGER.error("Error: " + e.getMessage());
                MensajesBean.addErrorMsg(MSG_ID, "Error: " + e.getMessage(), MSG_ID);
            }
        } else {
            MensajesBean.addWarningMsg(MSG_ID, "No se puede cancelar el trámite no ha sido seleccionado.", MSG_ID);
        }
    }

    public void limpiarBusqueda() {
        dataFiltros.setProvSeleccionado(null);
        dataFiltros.setIdfolioVE(null);
        //dataFiltros.setFechaSolicitud(null);
        dataFiltros.setTipoSolicitud(null);
        dataFiltros.setEstadoSeleccionado(null);
        dataFiltros.setNumIniciofchSolicitud(null);
        dataFiltros.setNumFinalfchSolicitud(null);
    }

    private CargaAutoEntity responseByIdArchivo(BigDecimal idArchivo) {
        CargaAutoEntity obj = null;
        try {
            obj = cargaAutoService.findByIdArchivo(idArchivo);
        } catch (Exception e) {
            e.printStackTrace();
            MensajesBean.addErrorMsg(MSG_ID, "Error: " + e.getMessage(), MSG_ID);
            LOGGER.error("ERROR: " + e.getMessage());
        }

        return obj;
    }

    private void responseDataQueryConstruida(Proveedor prov, TipoSolicitud tipoSol, java.sql.Date fechaSolIni,
                                             java.sql.Date fechaSolFin, BigDecimal folioVE, EstadoSolicitud estadoSolicitud) {
        try {
            List<CargaAutoEntity> lista = cargaAutoService.findWithQuery(prov, tipoSol, fechaSolIni, fechaSolFin,
                    folioVE, estadoSolicitud);
            if (lista != null) {
                listArchivos.clear();
                listArchivos = lista;
            }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR: " + e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, "Error: " + e.getMessage(), MSG_ID);
        }
    }

    private List<ProveedorEntity> responseProveedoresActivos() {
        List<ProveedorEntity> listado = null;
        try {
            listado = provAutoService.findAllActivos();
        } catch (Exception e) {
            e.printStackTrace();
            MensajesBean.addErrorMsg(MSG_ID, "Error: " + e.getMessage(), MSG_ID);
            LOGGER.error("ERROR: " + e.getMessage());
        }

        
        
        return listado;
    }

    private List<TipoSolicitud> responseTipoSolicitudes() {
        List<TipoSolicitud> listado = null;

        try {
            listado = cargaAutoService.findAllTipoSolicitudes();
        } catch (Exception e) {
            e.printStackTrace();
            MensajesBean.addErrorMsg(MSG_ID, "Error: " + e.getMessage(), MSG_ID);
            LOGGER.error("ERROR: " + e.getMessage());
        }

        return listado;
    }

    /**
     * Metodo para validar si se puede habilitar el cambio de estado manual
     * @param cargaAutoSeleccionada
     * @return
     */
    public boolean cambioEstatusDisable(CargaAutoEntity cargaAutoSeleccionada){
    	 if (LOGGER.isDebugEnabled()) {
    	        LOGGER.debug("Validando cargaAutoSeleccionada: {}", cargaAutoSeleccionada);
    	        if (cargaAutoSeleccionada != null) {
    	            LOGGER.debug("Solicitud: {}", cargaAutoSeleccionada.getSolicitud());
    	            if (cargaAutoSeleccionada.getSolicitud() != null) {
    	                LOGGER.debug("EstadoSolicitud: {}", cargaAutoSeleccionada.getSolicitud().getEstadoSolicitud());
    	                if (cargaAutoSeleccionada.getSolicitud().getEstadoSolicitud() != null) {
    	                    LOGGER.debug("Código Estado: {}", cargaAutoSeleccionada.getSolicitud().getEstadoSolicitud().getCodigo());
    	                }
    	            }
    	        }
    	    }
    	if (cargaAutoSeleccionada == null || cargaAutoSeleccionada.getSolicitud() == null || 
    		cargaAutoSeleccionada.getSolicitud().getEstadoSolicitud() == null || 
    		cargaAutoSeleccionada.getSolicitud().getEstadoSolicitud().getCodigo() == null) {
    		
    	        return false;
    	    }
    	
        EstadoSolicitud estadoSolicitud = cargaAutoSeleccionada.getSolicitud().getEstadoSolicitud();
        String codigo = estadoSolicitud.getCodigo();
        
        return codigo.equals(EstadoSolicitud.SOLICITUD_TERMINADA)
            || codigo.equals(EstadoSolicitud.SOLICITUD_NEGATIVA)
            || codigo.equals(EstadoSolicitud.SOLICITUD_DESISTIDA)
            || codigo.equals(EstadoSolicitud.SOLICITUD_DESECHADO)
            || codigo.equals(EstadoSolicitud.SOLICITUD_CANCELADA);
    }

    /**
     * Metodo para cargar los estados disponibles de acuerdo al estado actual de la solicitud
     * @param cargaAutoSeleccionada
     */
    public void cargarEstatus(CargaAutoEntity cargaAutoSeleccionada){
        switch (cargaAutoSeleccionada.getSolicitud().getEstadoSolicitud().getCodigo()){
            case EstadoSolicitud.SOLICITUD_PREVENIDA:
                this.tramiteDisable = false;
                this.prorrogaDisable = false;
                this.desistidoDisable = false;
                break;
            case EstadoSolicitud.SOLICITUD_PRORROGA:
                this.tramiteDisable = false;
                this.prorrogaDisable = true;
                this.desistidoDisable = false;
                break;
            case EstadoSolicitud.SOLICITUD_EN_TRAMITE:
            case EstadoSolicitud.SOLICITUD_CON_ERRORES:
            case EstadoSolicitud.SOLICITUD_PRORROGA_VENCIDA:
            case EstadoSolicitud.SOLICITUD_PREVENCION_NO_ATENDIDA:
                this.tramiteDisable = true;
                this.prorrogaDisable = true;
                this.desistidoDisable = false;
                break;
            default:
        }
    }

    /**
     * Metodo para cambiar el estado de una solicitud de manera manual
     */
    public void cambiarEstatus(){
            Solicitud solicitud = registroSeleccionado.getSolicitud();
            EstadoSolicitud newEstatus = solicitudService.findEstatusSolicitudById(this.estatusApply);

            switch (estatusApply){
                case EstadoSolicitud.SOLICITUD_PRORROGA:
                    if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PREVENIDA)){
                        solicitud.setEstadoSolicitud(newEstatus);
                        solicitud.setFechaSolicitudProrroga(new Date());
                    }
                    break;
                case EstadoSolicitud.SOLICITUD_EN_TRAMITE:
                    if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PREVENIDA)){
                        if (!Objects.equals(registroSeleccionado.getEstatusCarga().getId(), EstadoCargaArchivo.SOLICITUD_EN_TRAMITE)){

                            return;
                        }
                        //actualizar fecha respuesta
                        solicitud.setFechaRespuestaPrevencion(new Date());
                        solicitud.setEstadoSolicitud(newEstatus);
                    }else if(solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PRORROGA)){
                        if (!Objects.equals(registroSeleccionado.getEstatusCarga().getId(), EstadoCargaArchivo.SOLICITUD_EN_TRAMITE)){
                            return;
                        }
                        //actualiza fecha solicitud prorroga
                        solicitud.setEstadoSolicitud(newEstatus);
                        solicitud.setFechaRespuestaProrroga(new Date());
                    }
                    break;
                case EstadoSolicitud.SOLICITUD_DESISTIDA:
                    if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PREVENIDA) ||
                            solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PRORROGA) ||
                            solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)||
                            solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CON_ERRORES) ||
                            solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PRORROGA_VENCIDA) ||
                            solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PREVENCION_NO_ATENDIDA)){
                        solicitud.setEstadoSolicitud(newEstatus);
                        solicitud.setFechaDesistimiento(new Date());
                    }
                    break;
                default:
                    break;
            }
            try{
                this.solicitudService.saveOrUpdateSolicitud(solicitud);
                this.estatusApply = null;
                this.realizarConsultaTramite();
            }catch (Exception e){
                LOGGER.error("ERROR: " + e.getMessage());
                MensajesBean.addErrorMsg("messages", "Error: Error al cambiar el estado de la solicitud", "messages");
            }

    }


    /** SETTERS Y GETTERS **/
    public List<CargaAutoEntity> getListArchivos() {
        return listArchivos;
    }

    public void setListArchivos(List<CargaAutoEntity> listArchivos) {
        this.listArchivos = listArchivos;
    }

    public CargaAutoEntity getCargaAutoSeleccionada() {
        return cargaAutoSeleccionada;
    }

    public void setCargaAutoSeleccionada(CargaAutoEntity cargaAutoSeleccionada) {
        this.cargaAutoSeleccionada = cargaAutoSeleccionada;
    }

    public DatosFiltrosConsultaTramites getDataFiltros() {
        return dataFiltros;
    }

    public void setDataFiltros(DatosFiltrosConsultaTramites dataFiltros) {
        this.dataFiltros = dataFiltros;
    }

    public DatosVerConsultaTramites getDataVerTramite() {
        return dataVerTramite;
    }

    public void setDataVerTramite(DatosVerConsultaTramites dataVerTramite) {
        this.dataVerTramite = dataVerTramite;
    }

    public Integer getCantidadPaginas() {
        return cantidadPaginas;
    }

    public void setCantidadPaginas(Integer cantidadPaginas) {
        this.cantidadPaginas = cantidadPaginas;
    }

    public List<Integer> getItemsPage() {
        return itemsPage;
    }

    public void setItemsPage(List<Integer> itemsPage) {
        this.itemsPage = itemsPage;
    }

    public Solicitud getSolicitudCargaAuto() {
        return solicitudCargaAuto;
    }

    public void setSolicitudCargaAuto(Solicitud solicitudCargaAuto) {
        this.solicitudCargaAuto = solicitudCargaAuto;
    }

    public GeneradorOficiosBean getGeneradorOficiosBean() {
        return generadorOficiosBean;
    }

    public void setGeneradorOficiosBean(GeneradorOficiosBean generadorOficiosBean) {
        this.generadorOficiosBean = generadorOficiosBean;
    }

    public List<EstadoSolicitud> getListaEstados() {
        return listaEstados;
    }

    public void setListaEstados(List<EstadoSolicitud> listaEstados) {
        this.listaEstados = listaEstados;
    }

    public String getEstatusApply() {
        return estatusApply;
    }

    public void setEstatusApply(String estatusApply) {
        this.estatusApply = estatusApply;
    }

    public CargaAutoEntity getRegistroSeleccionado() {
        return registroSeleccionado;
    }

    public void setRegistroSeleccionado(CargaAutoEntity registroSeleccionado) {
        this.registroSeleccionado = registroSeleccionado;
    }

    public boolean isProrrogaDisable() {
        return prorrogaDisable;
    }

    public boolean isTramiteDisable() {
        return tramiteDisable;
    }

    public boolean isDesistidoDisable() {
        return desistidoDisable;
    }


}
