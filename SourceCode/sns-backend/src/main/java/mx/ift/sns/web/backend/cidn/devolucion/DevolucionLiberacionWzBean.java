package mx.ift.sns.web.backend.cidn.devolucion;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.IConfiguracionFacade;
import mx.ift.sns.negocio.cidn.devolucion.ISolicitudDevolucionService;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.ng.tabs.GeneracionOficiosTab;

@ManagedBean(name = "devolucionLiberacionWzBean")
@ViewScoped
public class DevolucionLiberacionWzBean extends Wizard implements Serializable {

    /**
     * Serial version.
     */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger log = LoggerFactory.getLogger(DevolucionLiberacionWzBean.class);

    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_Wizard_Devolucion";

    /** Servicio de Devolucion de códigos PST. */
    @EJB(mappedName = "SolicitudDevolucionService")
    private ISolicitudDevolucionService devolucionService;

    /** Facade de Generación de Oficios. */
    @EJB(mappedName = "OficiosFacade")
    private IOficiosFacade oficiosFacade;

    /** Servicio de ConfiguracionFacade. */
    @EJB(mappedName = "ConfiguracionFacade")
    private IConfiguracionFacade configuracionFacade;

    /** Tab/Pestaña de selección de generación de oficios. */
    private GeneracionOficiosTab tabGenerarOficio;

    /** Tab/Pestaña de selección de información genérica de solicitud. */
    private GeneralesDevolucionCiDpTab tabGenerales;

    /** Tab/Pestaña de seleccion de solicitud devolucion/liberacion. */
    private DevolucionLibCiDpTab tabDevoluciones;

    /** Constructor inicializa el Wizard. */
    public DevolucionLiberacionWzBean() {
        setWizardMessagesId(MSG_ID);
    }

    @PostConstruct
    public void init() throws Exception {
        log.debug("Inicia Solicitud DevolucionLiberacionWzBean");

        // Tab Proveedor
        tabGenerales = new GeneralesDevolucionCiDpTab(this, devolucionService);
        tabGenerales.setId("Devolucion Codigo Id Pst - TabGenerales");
        getPasosWizard().add(tabGenerales);

        // Tab de Devolucion-Liberacion
        tabDevoluciones = new DevolucionLibCiDpTab(this, devolucionService);
        tabDevoluciones.setId("Devolucion Codigo Id Pst - TabDevolucion");
        getPasosWizard().add(tabDevoluciones);

        // Tab de Generación de Oficios
        tabGenerarOficio = new GeneracionOficiosTab(this, oficiosFacade);
        tabGenerarOficio.setId("Devolucion Codigo Id Pst - TabOficio");
        getPasosWizard().add(tabGenerarOficio);

        tabDevoluciones.setRegistroPorPagina(
                Integer.parseInt(configuracionFacade.getParamByName(Parametro.REGISTROS_POR_PAGINA_BACK_WIZ)));
    }

    /** Método invocado al pulsar sobre el botón de 'Nueva Devolucion Codigos ID Pst'. */
    public void nuevaSolicitud() {
        try {
            // Iniciamos el tipo de solicitud específico.
            ClasificacionArchivistica clasArch = new ClasificacionArchivistica();
            clasArch.setId(new BigDecimal(23)); //TODO hay que cambiar este valor en duro
            SolicitudDevolucionCodId solicitud = new SolicitudDevolucionCodId();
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
            tabDevoluciones.setTabHabilitado(true);
            tabGenerarOficio.setTabHabilitado(true);
            tabGenerales.actualizaCampos();
        } catch (Exception e) {
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Precarga una solicitud existente para su edición. Actualiza las referecnias del Wizard. para el resto de tabs.
     * @param solicitud SolicitudDevolucionCIP
     */
    public void cargarSolicitud(SolicitudDevolucionCodId solicitud) {
        try {
            log.info("ENTRO EN cargarSolicitud()...");
            SolicitudDevolucionCodId solicitudLoaded = devolucionService.getSolicitudDevolucionEagerLoad(solicitud);
            if (solicitudLoaded != null)
                log.debug("solicitudLoaded=> " + solicitudLoaded.toString());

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
                tabDevoluciones.setTabHabilitado(true);
                tabGenerarOficio.setTabHabilitado(true);
            } else if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
                // La solicitud ya está terminada, no se permite editar generales
                tabGenerales.setTabHabilitado(false);
                tabDevoluciones.setTabHabilitado(true);
                tabGenerarOficio.setTabHabilitado(true);
            } else {
                // La solicitud está cancelada, no se permite hacer nada con ella.
                tabGenerales.setTabHabilitado(false);
                tabDevoluciones.setTabHabilitado(false);
                tabGenerarOficio.setTabHabilitado(false);
            }
        } catch (Exception e) {
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    @Override
    public void resetTabs() {
        log.debug("Entro en resetTabs General!");

        // Restablecemos el Wizard en la primera pestaña
        org.primefaces.component.wizard.Wizard jsfWizard;
        jsfWizard = (org.primefaces.component.wizard.Wizard) FacesContext.getCurrentInstance().getViewRoot()
                .findComponent("FRM_Tabs_Devolucion:WIZ_SolicitudDevolucion");

        if (jsfWizard != null) {
            jsfWizard.setStep("WIZ_Solicitud_Dev_TAB_Datos_Generales");
            this.resetNumPaso();
        }

        // Limpiamos la variables de cada tab
        super.resetTabs();
    }

    public GeneracionOficiosTab getTabGenerarOficio() {
        return tabGenerarOficio;
    }

    public void setTabGenerarOficio(GeneracionOficiosTab tabGenerarOficio) {
        this.tabGenerarOficio = tabGenerarOficio;
    }

    public GeneralesDevolucionCiDpTab getTabGenerales() {
        return tabGenerales;
    }

    public void setTabGenerales(GeneralesDevolucionCiDpTab tabGenerales) {
        this.tabGenerales = tabGenerales;
    }

    public DevolucionLibCiDpTab getTabDevoluciones() {
        return tabDevoluciones;
    }

    public void setTabDevoluciones(DevolucionLibCiDpTab tabDevoluciones) {
        this.tabDevoluciones = tabDevoluciones;
    }

}
