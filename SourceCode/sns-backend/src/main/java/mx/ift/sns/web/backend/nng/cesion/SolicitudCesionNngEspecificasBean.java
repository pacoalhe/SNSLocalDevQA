package mx.ift.sns.web.backend.nng.cesion;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.nng.SolicitudCesionEspecificosNng;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.ng.tabs.GeneracionOficiosTab;

/**
 * Bean asociado a la solicitud de Cesiones de Solicitudes de Numeración No Geográfica.
 */
@ManagedBean(name = "solicitudCesionNngEspecificasBean")
@ViewScoped
public class SolicitudCesionNngEspecificasBean extends Wizard implements Serializable {

	/** Control Serialización. */
	private static final long serialVersionUID = -2013723519464613966L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudCesionNngEspecificasBean.class);

    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_Wizard_SolicitudCesionNNG";
    
    /** Código del formato de cesión de numeraciones */
	private static final String CODIGO_FORMATO = "H3116";

    /** Facade de Numeración No Geográfica. */
    @EJB(mappedName = "NumeracionNoGeograficaFacade")
    private INumeracionNoGeograficaFacade nngFacade;

    /** Facade de Generación de Oficios. */
    @EJB(mappedName = "OficiosFacade")
    private IOficiosFacade oficiosFacade;

    /** Tab/Pestaña de selección de información genérica de cesiones. */
    private GeneralesCesionNngEspecificasTab tabGeneralesCesion;

    /** Tab/Pestaña de selección de información de cedente y cesionario. */
    private CesionNngDerechosEspecificasTab tabCesionDerechos;

    /** Tab/Pestaña de selección de información de numeración a ceder. */
    private CesionNngNumeracionEspecificasTab tabCesionNumeracion;
    
    /** Tab/Pestaña de selección de información de numeración a ceder VE. */
    private CesionNngNumeracionEspecificasVETab tabCesionNumeracionVE;

    /** Tab/Pestaña de selección de generación de oficios. */
    private GeneracionOficiosTab tabGenerarOficio;
    
    /** Indica si es una solicitud que proviene de la ventanilla */
    /** NOTA: si viene de ventanilla se pinta el tabCesionNumeracionVE  sino el  tabCesionNumera */
    private boolean ventanillaFuncionalidadActiva;

    /** Constructor, inicializa el Wizard. */
    public SolicitudCesionNngEspecificasBean() {
        // Pasamos el id del p:messages del Wizard para mostrar
        // los errores al pasar de un tab a otro.
        setWizardMessagesId(MSG_ID);
    }


    /** Método invocado al pulsar sobre el botón de 'Nueva Cesión'. 
     * @throws Exception */
    public void nuevaSolicitud() throws Exception {

        try {
            // Iniciamos el tipo de solicitud específico.
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = nngFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            
            SolicitudCesionEspecificosNng solicitud = new SolicitudCesionEspecificosNng();
            solicitud.setClasificacionArchivistica(clasArch);
            
            this.setSolicitud(solicitud);

            //Vemos si es una solicitud de ventanilla o una normal que se captura manual
            this.ventanillaFuncionalidadActiva = (this.getSolicitud().getIdTramiteControl() != null && this.getSolicitud().getIdTramiteControl().compareTo(BigDecimal.ZERO) > 0);

            //Configuramos los pasos a seguir del wizard
        	this.inicializaPasosWizard();

            // Actualizamos los campos de tabGenerales por ser el primer tab que aparece. El resto
            // de tabs se actualizarán al pulsar 'siguiente', el Wizard se encarga de invocar al
            // método 'actualizaCampos' de cada tab. Lo mismo ocurre con el método 'cargaValoresIniciales'
            if (!tabGeneralesCesion.isIniciado()) {
                tabGeneralesCesion.cargaValoresIniciales();
                tabGeneralesCesion.setIniciado(true);
            }
            tabGeneralesCesion.setTabHabilitado(true);
            tabCesionDerechos.setTabHabilitado(true);
            tabGenerarOficio.setTabHabilitado(true);
            tabGeneralesCesion.actualizaCampos();
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Precarga una solicitud existente para su edición. Actualiza las referecnias del Wizard para el resto de tabs.
     * @param pSolicitud SolicitudCesionNng
     */
    public void cargarSolicitud(SolicitudCesionEspecificosNng pSolicitud) {
        try {
            // Cargamos las dependencias Lazy (Cesiones Solicitadas y Oficios)
            SolicitudCesionEspecificosNng solicitudLoaded = nngFacade.getSolicitudCesionEspecificaEagerLoad(pSolicitud);

            //Vemos si es una solicitud de ventanilla o una normal que se captura manual
            this.ventanillaFuncionalidadActiva = (solicitudLoaded.getIdTramiteControl() != null && solicitudLoaded.getIdTramiteControl().compareTo(BigDecimal.ZERO) > 0);
            
            // Asociamos la solicitud cargada en al Wizard
            this.setSolicitud(solicitudLoaded);

            //Configuramos los pasos a seguir del wizard (ya que sabemos de que tipo es la solicitud (manual o de ventanilla)
            this.inicializaPasosWizard();

            // Actualizamos los campos de tabGenerales por ser el primer tab que aparece.
            if (!tabGeneralesCesion.isIniciado()) {
                tabGeneralesCesion.cargaValoresIniciales();
                tabGeneralesCesion.setIniciado(true);
            }
            tabGeneralesCesion.actualizaCampos();

            // Acciones en función del estado de la solicitud
            if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {
                tabGeneralesCesion.setTabHabilitado(true);
                tabCesionDerechos.setTabHabilitado(true);
                if (!this.ventanillaFuncionalidadActiva) {
                	tabCesionNumeracion.setTabHabilitado(true);
                } else {
                	tabCesionNumeracionVE.setTabHabilitado(true);
                }
                tabGenerarOficio.setTabHabilitado(true);
            } else if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
                // La solicitud ya está terminada, no se permite editar generales.
                tabGeneralesCesion.setTabHabilitado(false);
                tabCesionDerechos.setTabHabilitado(false);
                if (!this.ventanillaFuncionalidadActiva) {
                	tabCesionNumeracion.setTabHabilitado(true);
                } else {
                	tabCesionNumeracionVE.setTabHabilitado(true);
                }
                tabGenerarOficio.setTabHabilitado(true);
            } else {
                // La solicitud está cancelada, no se permite hacer nada con ella.
                tabGeneralesCesion.setTabHabilitado(false);
                tabCesionDerechos.setTabHabilitado(false);
                if (!this.ventanillaFuncionalidadActiva) {
                	tabCesionNumeracion.setTabHabilitado(false);
                } else {
                	tabCesionNumeracionVE.setTabHabilitado(false);
                }
                tabGenerarOficio.setTabHabilitado(false);
            }
        } catch (Exception e) {
            LOGGER.debug("Error inesperado: " + e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /** Inicializa el Bean y la lista de pasos del Wizard. */
    public void inicializaPasosWizard() throws Exception {
        // Importante: Cada tab del Wizard ha de ser agregado
        // en la lista 'pasosWizzard' en el mismo orden en el
        // que se agregan los tab en el xhtml.
    	
    	//Limpiamos el orden siempre que entre porque se actualiza dependiendo del tipo (ve o normal)
    	List<TabWizard> nuevo = new ArrayList<TabWizard>();
    	this.setPasosWizard(nuevo);

        // Pestaña 'Generales'
        tabGeneralesCesion = new GeneralesCesionNngEspecificasTab(this, nngFacade);
        tabGeneralesCesion.setId("Cesión Solicitudes NNG - TabGenerales");
        getPasosWizard().add(tabGeneralesCesion);

        // Pestaña 'Cesión Derechos'
        tabCesionDerechos = new CesionNngDerechosEspecificasTab(this, nngFacade);
        tabCesionDerechos.setId("Cesión Solicitudes NNG - TabCesionDerechos");
        getPasosWizard().add(tabCesionDerechos);

        // Pestaña 'Cesión Numeración'
        if (!this.ventanillaFuncionalidadActiva) {
        	tabCesionNumeracion = new CesionNngNumeracionEspecificasTab(this, nngFacade);
            tabCesionNumeracion.setId("Cesión Solicitudes NNG - TabCesionNumeracion");
            getPasosWizard().add(tabCesionNumeracion);
        } else {
        	tabCesionNumeracionVE = new CesionNngNumeracionEspecificasVETab(this, nngFacade);
            tabCesionNumeracionVE.setId("Cesión Solicitudes NNG VE - TabCesionNumeracion");
            getPasosWizard().add(tabCesionNumeracionVE);
        }

        // Tab de Generación de Oficios
        tabGenerarOficio = new GeneracionOficiosTab(this, oficiosFacade);
        tabGenerarOficio.setId("Cesión Solicitudes NNG - TabOficios");
        getPasosWizard().add(tabGenerarOficio);
    }

    @Override
    public void resetTabs() {
        // El siguiente código resetea el Wizard asociado al xhtml asociado a su vez al Bean para
        // que se abra siempre la primera pestaña.

        // Restablecemos el Wizard en la primera pestaña
        org.primefaces.component.wizard.Wizard jsfWizard;
        jsfWizard = (org.primefaces.component.wizard.Wizard) FacesContext.getCurrentInstance().getViewRoot()
                .findComponent("FORM_SolicitudCesionNNG:WIZ_SolicitudCesion");

        if (jsfWizard != null) {
            jsfWizard.setStep("WIZ_SolicitudCesion_TAB_Proveedor");
            this.resetNumPaso();
        }

        // Limpiamos la variables de cada tab
        super.resetTabs();
    }

    // GETTERS & SETTERS

    /**
     * Tab/Pestaña de selección de información genérica de cesiones.
     * @return GeneralesCesionNngTab
     */
    public GeneralesCesionNngEspecificasTab getTabGeneralesCesion() {
        return tabGeneralesCesion;
    }

    /**
     * Tab/Pestaña de selección de información de cedente y cesionario.
     * @return CesionNngDerechosTab
     */
    public CesionNngDerechosEspecificasTab getTabCesionDerechos() {
        return tabCesionDerechos;
    }

    /**
     * Tab/Pestaña de selección de información de numeración a ceder.
     * @return CesionNngNumeracionTab
     */
    public CesionNngNumeracionEspecificasTab getTabCesionNumeracion() {
        return tabCesionNumeracion;
    }

    /**
     * Tab/Pestaña de selección de generación de oficios.
     * @return GeneracionOficiosTab
     */
    public GeneracionOficiosTab getTabGenerarOficio() {
        return tabGenerarOficio;
    }

	/**
	 * @return the ventanillaFuncionalidadActiva
	 */
	public boolean isVentanillaFuncionalidadActiva() {
		return ventanillaFuncionalidadActiva;
	}

	/**
	 * @param ventanillaFuncionalidadActiva the ventanillaFuncionalidadActiva to set
	 */
	public void setVentanillaFuncionalidadActiva(boolean ventanillaFuncionalidadActiva) {
		this.ventanillaFuncionalidadActiva = ventanillaFuncionalidadActiva;
	}


	/**
	 * @return the tabCesionNumeracionVE
	 */
	public CesionNngNumeracionEspecificasVETab getTabCesionNumeracionVE() {
		return tabCesionNumeracionVE;
	}


	/**
	 * @param tabCesionNumeracionVE the tabCesionNumeracionVE to set
	 */
	public void setTabCesionNumeracionVE(CesionNngNumeracionEspecificasVETab tabCesionNumeracionVE) {
		this.tabCesionNumeracionVE = tabCesionNumeracionVE;
	}


	/**
	 * @param tabCesionNumeracion the tabCesionNumeracion to set
	 */
	public void setTabCesionNumeracion(CesionNngNumeracionEspecificasTab tabCesionNumeracion) {
		this.tabCesionNumeracion = tabCesionNumeracion;
	}

}
