package mx.ift.sns.web.backend.cidn;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import mx.ift.sns.negocio.IBitacoraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.SolicitudAsignacionCodIdn;
import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.IConfiguracionFacade;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.negocio.rpc.IRegistroPublicoService;
import mx.ift.sns.negocio.usu.IUsuariosService;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.ng.tabs.GeneracionOficiosTab;

@ManagedBean(name = "solicitudAsignacionWzBean")
@ViewScoped
public class SolicitudAsignacionWzBean extends Wizard implements Serializable {
    /** Serializar. **/
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudAsignacionWzBean.class);

    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_Wizard_SolicitudAsignacion";

    /** Servicio de Asignacion de códigos PST. */
    @EJB(mappedName = "AsignacionCodigosPstService")
    private IAsignacionCodIdnService asignacionService;

    /** Facade de Generación de Oficios. */
    @EJB(mappedName = "OficiosFacade")
    private IOficiosFacade oficiosFacade;

    /** Servicio de ConfiguracionFacade. */
    @EJB(mappedName = "ConfiguracionFacade")
    private IConfiguracionFacade configuracionFacade;

    /** Servicio de RegistroPublicoService. */
    @EJB(mappedName = "RegistroPublicoService")
    private IRegistroPublicoService rpcService;

    /** Tab/Pestaña de selección de información genérica de solicitud. */
    private GeneralesAsignacionCIdnTab tabGenerales;

    /** Tab/Pestaña de selección de asignaciones de codigos idn. */
    private AsignacionCodIdnTab tabAsignaciones;

    /** Tab/Pestaña de selección de generación de oficios. */
    private GeneracionOficiosTab tabGenerarOficio;

    /** Servicio de BitacoraService. */
    @EJB(mappedName = "BitacoraService")
    private IBitacoraService bitacoraService;

    /** Servicio de UsuarioService. */
    @EJB(mappedName = "UsuariosService")
    private IUsuariosService usuariosService;
    
	/** Servicio de Solicitudes. */
	@EJB(mappedName = "SolicitudesService")
	private ISolicitudesService solicitudService;
	
	/** Servicio de parametros. */
	@EJB(mappedName = "ParametrosService")
	private IParametrosService parametrosService;


    /** Constructor, inicializa el Wizard. */
    public SolicitudAsignacionWzBean() {
        setWizardMessagesId(MSG_ID);
    }

    /**
     * Inicializa el Bean y la lista de pasos del Wizard.
     * @throws Exception en caso de que no se puedan inicializar los tabs.
     */
    @PostConstruct
    public void init() throws Exception {
        // Pestaña 'Generales'
        tabGenerales = new GeneralesAsignacionCIdnTab(this, asignacionService, rpcService, bitacoraService);
        tabGenerales.setId("Asignacion Codigo Idn - TabGenerales");
        getPasosWizard().add(tabGenerales);

        // Pestaña 'Asignacion de Códigos Idn'
        tabAsignaciones = new AsignacionCodIdnTab(this, asignacionService, parametrosService, bitacoraService, usuariosService);
        tabAsignaciones.setId("Asignacion Codigo Idn - TabAsignacion");
        getPasosWizard().add(tabAsignaciones);

        // Tab de Generación de Oficios
        tabGenerarOficio = new GeneracionOficiosTab(this,oficiosFacade, usuariosService, solicitudService, bitacoraService) ;


        
        
        tabGenerarOficio.setId("Asignacion Codigo Idn - TabOficios");
        getPasosWizard().add(tabGenerarOficio);

        tabAsignaciones.setRegistroPorPagina(
                Integer.parseInt(configuracionFacade.getParamByName(Parametro.REGISTROS_POR_PAGINA_BACK_WIZ)));

    }

    /** Método invocado al pulsar sobre el botón de 'Nueva Asignacion Codigo IDN'. */
    public void nuevaSolicitud() {
        try {
            // Iniciamos el tipo de solicitud específico.
            ClasificacionArchivistica clasArch = new ClasificacionArchivistica();
            clasArch.setId(new BigDecimal(19));

            SolicitudAsignacionCodIdn solicitud = new SolicitudAsignacionCodIdn();
            solicitud.setClasificacionArchivistica(clasArch);

            this.setSolicitud(solicitud);

            // Actualizamos los campos de tabGenerales por ser el primer tab que aparece. El resto
            // de tabs se actualizarán al pulsar 'siguiente', el Wizard se encarga de invocar al
            // método 'actualizaCampos' de cada tab. Lo mismo ocurre con el método 'cargaValoresIniciales'
            if (!tabGenerales.isIniciado()) {
                tabGenerales.cargaValoresIniciales();
                tabGenerales.setIniciado(true);
            }
            tabGenerales.setTabHabilitado(true);
            tabAsignaciones.setTabHabilitado(true);
            tabGenerarOficio.setTabHabilitado(true);
            tabGenerales.actualizaCampos();
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Precarga una solicitud existente para su edición. Actualiza las referecnias del Wizard. para el resto de tabs.
     * @param pSolicitud SolicitudAsignacionCodIdn
     */
    public void cargarSolicitud(SolicitudAsignacionCodIdn pSolicitud) {
        try {
            SolicitudAsignacionCodIdn solicitudLoaded = asignacionService
                    .getSolicitudAsignacionCdgEagerLoad(pSolicitud);
            // Asociamos la solicitud cargada en al Wizard
            this.setSolicitud(solicitudLoaded);

            // Actualizamos los campos de tabGenerales por ser el primer tab que aparece.
            if (!tabGenerales.isIniciado()) {
                tabGenerales.cargaValoresIniciales();
                tabGenerales.setIniciado(true);
            }
            tabGenerales.actualizaCampos();

            // Acciones en función del estado de la solicitud
            if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {
                tabGenerales.setTabHabilitado(true);
                tabAsignaciones.setTabHabilitado(true);
                tabGenerarOficio.setTabHabilitado(true);
            } else if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
                // La solicitud ya está terminada, no se permite editar generales
                tabGenerales.setTabHabilitado(false);
                tabAsignaciones.setTabHabilitado(true);
                tabGenerarOficio.setTabHabilitado(true);
            } else {
                // La solicitud está cancelada, no se permite hacer nada con ella.
                tabGenerales.setTabHabilitado(false);
                tabAsignaciones.setTabHabilitado(false);
                tabGenerarOficio.setTabHabilitado(false);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    @Override
    public void resetTabs() {
        // Restablecemos el Wizard en la primera pestaña
        org.primefaces.component.wizard.Wizard jsfWizard;
        jsfWizard = (org.primefaces.component.wizard.Wizard) FacesContext.getCurrentInstance().getViewRoot()
                .findComponent("FORM_SolicitudAsignacion:WIZ_SolicitudAsignacion");

        if (jsfWizard != null) {
            jsfWizard.setStep("WIZ_SolicitudAsign_TAB_Datos_Generales");
            this.resetNumPaso();
        }

        // Limpiamos la variables de cada tab
        super.resetTabs();
    }

    // GETTERS Y SETTERS

    public GeneralesAsignacionCIdnTab getTabGenerales() {
        return tabGenerales;
    }

    public void setTabGenerales(GeneralesAsignacionCIdnTab tabGenerales) {
        this.tabGenerales = tabGenerales;
    }

    public AsignacionCodIdnTab getTabAsignaciones() {
        return tabAsignaciones;
    }

    public void setTabAsignaciones(AsignacionCodIdnTab tabAsignaciones) {
        this.tabAsignaciones = tabAsignaciones;
    }

    public GeneracionOficiosTab getTabGenerarOficio() {
        return tabGenerarOficio;
    }

    public void setTabGenerarOficio(GeneracionOficiosTab tabGenerarOficio) {
        this.tabGenerarOficio = tabGenerarOficio;
    }

}
