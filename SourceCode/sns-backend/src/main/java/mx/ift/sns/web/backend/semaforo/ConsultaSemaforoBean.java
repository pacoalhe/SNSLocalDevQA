package mx.ift.sns.web.backend.semaforo;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.bitacora.CatalogoModulo;
import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;
import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.constants.SemaforoConstant;
import mx.ift.sns.modelo.semaforo.CalculoDiasSemaforo;
import mx.ift.sns.modelo.semaforo.ConfiguraSemaforo;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.modelo.usu.Usuario;
import mx.ift.sns.negocio.IBitacoraService;
import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.semaforo.ISemaforoService;
import mx.ift.sns.negocio.usu.IUsuariosService;
import mx.ift.sns.web.backend.common.MensajesBean;

@ManagedBean(name = "consultaSemaforoBean")
@ViewScoped
public class ConsultaSemaforoBean implements Serializable {

    /**
     * Serial Version.
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(ConsultaSemaforoBean.class);

    /** Id del mensajes. */
    private static final String MSG_ID = "MSG_ConsultaSemaforo";

    private Integer countPages;

    private List<Integer> itemsPage;

    /** Servicio de parametros. */
    @EJB(mappedName = "ParametrosService")
    private IParametrosService parametrosService;

    /** Servicio de Semaforo. */
    @EJB(mappedName = "SemaforoService")
    private ISemaforoService semaforoService;
    
    /** Servicio de BitacoraService. */
    @EJB(mappedName = "BitacoraService")
    private IBitacoraService bitacoraService;

    /** Servicio de UsuarioService. */
    @EJB(mappedName = "UsuariosService")
    private IUsuariosService usuariosService;

    private List<ConfiguraSemaforo> semaforoLista;

    private ConfiguraSemaforo semaforo;

    private CalculoDiasSemaforo calculoDiasSemaforo;

    private TipoSolicitud tipoSolicitudSeleccionada;

    private List<TipoSolicitud> tipoSolicitudes;

    private Solicitud solicitud;

    private boolean habilitarEntradaRespuesta;

    private boolean habilitarEntradaEntrega;

    private boolean agregarNuevoSemaforo = false;

    private Integer porcentajeGreenColor;
    private Integer porcentajeYellColor;
    private Integer porcentajeRedColor;
    
    /** Uid del usuario en sesión. */
    private String uid;
    
    /** Usuario en sesión **/
    private Usuario user;

    /** Default Constructor. */
    public ConsultaSemaforoBean() {
    }

    /** Pre start ConsultaSemaforoBean. */
    @PostConstruct
    public void init() {
        log.debug("Iniciando ConsultaSemaforoBean..........!");
        countPages = Integer.valueOf(parametrosService.getParamByName(Parametro.REGISTROS_POR_PAGINA_BACK));
        itemsPage = new ArrayList<>(Arrays.asList(10, 20, 50, 100));
        listaSemaforos();
        habilitarEntradaRespuesta = false;
        habilitarEntradaEntrega = false;
        calculoDiasSemaforo = new CalculoDiasSemaforo();
        
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        HttpSession session = (HttpSession) ec.getSession(false);
        uid = (String) session.getAttribute("uid");
        user = usuariosService.findUsuario(uid);
    }

    public void listaSemaforos() {
        log.debug("Ejecucion de listaSemaforos..........!");
        try {
            semaforoLista = semaforoService.getSemaforos();
            if (semaforoLista == null) {
                semaforoLista = new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("Error al obtener lista semaforos: " + e.getMessage());
        }
    }

    public void buscarSemaforo() {
        log.debug("Ingresa en buscarSemaforo..........!");

        try {
            if (tipoSolicitudSeleccionada != null) {
                List<ConfiguraSemaforo> semaforos = semaforoService.getSemaforosBySolicitud(tipoSolicitudSeleccionada);
                if (semaforos != null) {
                    semaforoLista.clear();
                    semaforoLista = semaforos;
                }
            } else {
                MensajesBean.addWarningMsg(MSG_ID, "Seleccione un Tramite para filtrar !", "");
            }
        } catch (Exception e) {
            log.debug("No se pudo obtener resultados de la busqueda" + e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, "Error en la busqueda ", "");
        }
    }

    public void nuevoSemaforo() {
        semaforo = new ConfiguraSemaforo();
        solicitud = new Solicitud();

        if (semaforo != null) {
            log.debug("Inicia alta de Configuracion Semaforo..........!");
        }
    }

    public void edicionSemaforo(ConfiguraSemaforo config) {
        log.debug("Inicia config de semaforo..........!");

        habilitarInput();

        // Registro seleccionado.
        semaforo = config;

        if (semaforo != null) {
            log.debug("Semaforo encontrado para editar: " + semaforo.getSemaforoId());
        }
    }

    public void habilitarSemaforo(ConfiguraSemaforo configHabilitar) {
        log.debug("Inicia habilitarSemaforo.............!");

        // Registro seleccionado.
        semaforo = configHabilitar;
        if (semaforo != null) {
            log.debug("Semaforo encontrado modificar: " + semaforo.getSemaforoId());
        }
    }

    public void porcentajeSemaforo(ConfiguraSemaforo config) {
        log.debug("Inicia config de pprcentaje del semaforo..........!");

        // Registro seleccionado.
        semaforo = config;

        if (semaforo != null) {
            log.debug("Semaforo encontrado para configurar: " + semaforo.getSemaforoId());
        }

        CalculoDiasSemaforo calculoConfig = semaforoService.getCalculoDiasSemaforo(semaforo.getSemaforoId());
        calculoDiasSemaforo = calculoConfig;
    }

    public void guardarSemaforo() {
        log.debug("Inicia guardarSemaforo............!");

        if (calculoDiasSemaforo != null) {

            // calculoDiasSemaforo.setSolicitud(solicitud);

            // BigDecimal id = BigDecimal.valueOf(57276);
            // BigDecimal id = BigDecimal.valueOf(57226);
            // solicitud.setId(id);
            // calculoDiasSemaforo.addSolicitud(solicitud);
            // Ningun color por defecto

            semaforo.setHabilitado(SemaforoConstant.SEMAFORO_HABILITADO);
            calculoDiasSemaforo.setConfiguraSemaforo(semaforo);

            Integer codigoTramite = semaforo.getTipoSolicitud().getCdg();
            boolean semaforoPrevio = semaforoService.existeSemaforoPrevio(codigoTramite);

            if (!semaforoPrevio) {

                CalculoDiasSemaforo calculoDiasConfig = semaforoService.save(calculoDiasSemaforo);

                if (calculoDiasConfig != null) {
                    setAgregarNuevoSemaforo(true);
                }

                MensajesBean.addInfoMsg(MSG_ID, "Se ha creado exitosamente el semáforo para el trámite: "
                        + calculoDiasSemaforo.getConfiguraSemaforo().getTipoSolicitud().getDescripcion(), "");

                CalculoDiasSemaforo calculoConfig = semaforoService.getCalculoDias(calculoDiasConfig.getCalculoId());

                semaforoService.procesaConfigDafault(calculoConfig);
                
                String mensaje = "Se guardo el semáforo para el trámite " + semaforo.getTipoSolicitud().getDescripcion(); 
            	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.SEMAFOROS);

            } else {
                MensajesBean.addErrorMsg(MSG_ID,
                        "No es posible guardar el semáforo debido a que ya se encuentra previamente configurado para el trámite "
                                + calculoDiasSemaforo.getConfiguraSemaforo().getTipoSolicitud().getDescripcion(),
                        "");
            }
        }
    }

    public void editarSemaforo() {
        log.debug("Inicia editarSemaforo..........!");

        if (semaforo != null) {
            semaforoService.actualizarConfigSemaforo(semaforo);

            MensajesBean.addInfoMsg(MSG_ID, "Se ha actualizado exitosamente el semáforo para el trámite: "
                    + semaforo.getTipoSolicitud().getDescripcion(), "");

            CalculoDiasSemaforo calculoConfig = semaforoService.getCalculoDiasSemaforo(semaforo.getSemaforoId());

            semaforoService.procesaConfigEdicionDafault(calculoConfig);
            
            String mensaje = "Se editó el semáforo para el trámite " + semaforo.getTipoSolicitud().getDescripcion(); 
        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.SEMAFOROS);
        }
    }

    public void cambiarHabilitadoSemaforo() {
        log.debug("Inicia cambiarHabilitadoSemaforo............!");

        if (semaforo != null) {
            log.debug("Valor Actual Habilitar: " + semaforo.getHabilitado());
            semaforoService.actualizarConfigSemaforo(semaforo);

            String mensaje = "Se " + (semaforo.getHabilitado().equals("Y") ? "habilitó":"deshabilito") + " el semáforo para el trámite " + semaforo.getTipoSolicitud().getDescripcion(); 
        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.SEMAFOROS);
            
            MensajesBean.addInfoMsg(MSG_ID, "Se modifico el habilitado con exito del semáforo para el trámite: "
                    + semaforo.getTipoSolicitud().getDescripcion(), "");
        }
    }

    public void cambiarPorcentajeSemaforo() {
        log.debug("Inicia cambiarPorcentajeSemaforo............!");

        if (semaforo != null) {
            log.debug("Semaforo a configurar: " + semaforo.getSemaforoId());

            CalculoDiasSemaforo calculoConfig = semaforoService.getCalculoDiasSemaforo(semaforo.getSemaforoId());

            semaforoService.actualizarConfigPorcentSemaforo(calculoConfig, calculoDiasSemaforo.getPorcentajeColorVerde(),
                    calculoDiasSemaforo.getPorcentajeColorAmarillo(), calculoDiasSemaforo.getPorcentajeColorRojo());

            String mensaje = "Se modificaron los valores de porcentaje del semáforo para el trámite " + semaforo.getTipoSolicitud().getDescripcion(); 
        	bitacoraService.add(user, mensaje, CatalogoModulo.CATALOGOS, null, CatalogoSubmodulo.SEMAFOROS);
            
            MensajesBean.addInfoMsg(MSG_ID, "Se modificaron los porcentajes para su trámite: "
                    + semaforo.getTipoSolicitud().getDescripcion(), "");

            // semaforoService.procesaConfigEdicionPorcentManual(calculoConfig);
        }
    }

    public void habilitarInput() {
        // Si no hay codigo actual de un tipo de tramite
        if (semaforo.getTipoSolicitud().getCdg() == null) {
            habilitarEntradaRespuesta = true;
            habilitarEntradaEntrega = false;
        }

        // Tipo de tramites para reportes de utilizacion.
        if (semaforo.getTipoSolicitud().getCdg().equals(SemaforoConstant.REPORTE_UTILIZACION_NUM_NG)) {
            habilitarEntradaEntrega = true;
            habilitarEntradaRespuesta = false;
        } else if (semaforo.getTipoSolicitud().getCdg().equals(SemaforoConstant.REPORTE_UTILIZACION_NUM_NG_PRO)) {
            habilitarEntradaEntrega = true;
            habilitarEntradaRespuesta = false;
        } else if (semaforo.getTipoSolicitud().getCdg().equals(SemaforoConstant.REPORTE_UTILIZACION_NUM_NNG)) {
            habilitarEntradaEntrega = true;
            habilitarEntradaRespuesta = false;
        } else if (semaforo.getTipoSolicitud().getCdg().equals(SemaforoConstant.REPORTE_UTILIZACION_NUM_NNG_PRO)) {
            habilitarEntradaEntrega = true;
            habilitarEntradaRespuesta = false;
        } else if (semaforo.getTipoSolicitud().getCdg().equals(SemaforoConstant.REPORTE_UTILIZACION_NUM_NNG_ESP)) {
            habilitarEntradaEntrega = true;
            habilitarEntradaRespuesta = false;
        } else if (semaforo.getTipoSolicitud().getCdg().equals(SemaforoConstant.REPORTE_UTILIZACION_CPSI)) {
            habilitarEntradaEntrega = true;
            habilitarEntradaRespuesta = false;
        } else if (semaforo.getTipoSolicitud().getCdg().equals(SemaforoConstant.REPORTE_UTILIZACION_CPSN)) {
            habilitarEntradaEntrega = true;
            habilitarEntradaRespuesta = false;

            // Resto de tipos de tramites
        } else {
            habilitarEntradaRespuesta = true;
            habilitarEntradaEntrega = false;
        }
    }

    public void reload() throws IOException {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        ec.redirect(((HttpServletRequest) ec.getRequest()).getRequestURI());
    }

    public void limpiarBusqueda() {
        tipoSolicitudSeleccionada = null;
        calculoDiasSemaforo = null;
    }

    public Integer getCountPages() {
        return countPages;
    }

    public void setCountPages(Integer countPages) {
        this.countPages = countPages;
    }

    public List<Integer> getItemsPage() {
        return itemsPage;
    }

    public void setItemsPage(List<Integer> itemsPage) {
        this.itemsPage = itemsPage;
    }

    public TipoSolicitud getTipoSolicitudSeleccionada() {
        return tipoSolicitudSeleccionada;
    }

    public void setTipoSolicitudSeleccionada(TipoSolicitud tipoSolicitudSeleccionada) {
        this.tipoSolicitudSeleccionada = tipoSolicitudSeleccionada;
    }

    public List<ConfiguraSemaforo> getSemaforoLista() {
        return semaforoLista;
    }

    public void setSemaforoLista(List<ConfiguraSemaforo> semaforoLista) {
        this.semaforoLista = semaforoLista;
    }

    public ConfiguraSemaforo getSemaforo() {
        return semaforo;
    }

    public void setSemaforo(ConfiguraSemaforo semaforo) {
        this.semaforo = semaforo;
    }

    public CalculoDiasSemaforo getCalculoDiasSemaforo() {
        return calculoDiasSemaforo;
    }

    public void setCalculoDiasSemaforo(CalculoDiasSemaforo calculoDiasSemaforo) {
        this.calculoDiasSemaforo = calculoDiasSemaforo;
    }

    public Solicitud getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(Solicitud solicitud) {
        this.solicitud = solicitud;
    }

    public List<TipoSolicitud> getTipoSolicitudes() {
        try {
            tipoSolicitudes = semaforoService.getTipoSolicitudes();
            if (tipoSolicitudes == null) {
                tipoSolicitudes.clear();
            }
        } catch (Exception e) {
            log.error("Error al obtener tipoSolicitudes: " + e.getMessage());
        }
        return tipoSolicitudes;
    }

    public void setTipoSolicitudes(List<TipoSolicitud> tipoSolicitudes) {
        this.tipoSolicitudes = tipoSolicitudes;
    }

    public boolean isHabilitarEntradaRespuesta() {
        return habilitarEntradaRespuesta;
    }

    public void setHabilitarEntradaRespuesta(boolean habilitarEntradaRespuesta) {
        this.habilitarEntradaRespuesta = habilitarEntradaRespuesta;
    }

    public boolean isHabilitarEntradaEntrega() {
        return habilitarEntradaEntrega;
    }

    public void setHabilitarEntradaEntrega(boolean habilitarEntradaEntrega) {
        this.habilitarEntradaEntrega = habilitarEntradaEntrega;
    }

    public boolean isAgregarNuevoSemaforo() {
        return agregarNuevoSemaforo;
    }

    public void setAgregarNuevoSemaforo(boolean agregarNuevoSemaforo) {
        this.agregarNuevoSemaforo = agregarNuevoSemaforo;
    }

    public Integer getPorcentajeGreenColor() {
        return porcentajeGreenColor;
    }

    public void setPorcentajeGreenColor(Integer porcentajeGreenColor) {
        this.porcentajeGreenColor = porcentajeGreenColor;
    }

    public Integer getPorcentajeYellColor() {
        return porcentajeYellColor;
    }

    public void setPorcentajeYellColor(Integer porcentajeYellColor) {
        this.porcentajeYellColor = porcentajeYellColor;
    }

    public Integer getPorcentajeRedColor() {
        return porcentajeRedColor;
    }

    public void setPorcentajeRedColor(Integer porcentajeRedColor) {
        this.porcentajeRedColor = porcentajeRedColor;
    }

}
