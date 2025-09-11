package mx.ift.sns.web.backend.cpsn.cesion;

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

import mx.ift.sns.modelo.cpsn.SolicitudCesionCPSN;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.cpsn.ICodigoCPSNFacade;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.ng.tabs.GeneracionOficiosTab;

/**
 * Backing Bean para el trámite de Solicitudes de Cesión de CPSN.
 */
@ManagedBean(name = "solicitudCesionCPSNBean")
@ViewScoped
public class SolicitudCesionCPSNBean extends Wizard implements Serializable {

    /** Control Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudCesionCPSNBean.class);

    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_Wizard_SolicitudCesionCPSN";
    
    /** Código del formato de cesión de CPSN */
	private static final String CODIGO_FORMATO = "H3127";

    /** Tab/Pestaña de selección de información genérica de cesiones cpsn. */
    private GeneralesCesionCPSNTab tabGeneralesCesion;

    /** Tab/Pestaña de selección de información del CPSN. */
    private CesionCPSNTab tabCesionCPSN;
    
    /** Tab/Pestaña de selección de información del CPSN VE. */
    private CesionCPSNVETab tabCesionCPSNVE;

    /** Tab/Pestaña de selección de generación de oficios. */
    private GeneracionOficiosTab tabGenerarOficio;
    
    /** Indica si es una solicitud que proviene de la ventanilla */
    /** NOTA: si viene de ventanilla se pinta el tabLiberacionVE  sino el  tabLiberacion */
    private boolean ventanillaFuncionalidadActiva;
    
    /** Servicio de Catalogos. */
    @EJB(mappedName = "CodigoCPSNFacade")
    private ICodigoCPSNFacade codigoCPSNFacade;

    /** Facade de Generación de Oficios. */
    @EJB(mappedName = "OficiosFacade")
    private IOficiosFacade oficiosFacade;

    /** Constructor, inicializa el Wizard. */
    public SolicitudCesionCPSNBean() {
        setWizardMessagesId(MSG_ID);
    }

    /** Método invocado al pulsar sobre el botón de 'Nueva Cesión'. */
    public void nuevaSolicitud() {

        try {
            // Iniciamos el tipo de solicitud específico.
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = codigoCPSNFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            
            SolicitudCesionCPSN solicitud = new SolicitudCesionCPSN();
            solicitud.setClasificacionArchivistica(clasArch);
            
            this.setSolicitud(solicitud);
            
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
            tabCesionCPSN.setTabHabilitado(true);
            tabGenerarOficio.setTabHabilitado(true);
            tabGeneralesCesion.actualizaCampos();
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /**
     * Precarga una solicitud existente para su edición. Actualiza las referecnias del Wizard. para el resto de tabs.
     * @param pSolicitud SolicitudCesionCPSN
     */
    public void cargarSolicitud(SolicitudCesionCPSN pSolicitud) {
        try {
            // Cargamos las dependencias Lazy (Cesiones Solicitadas, Aplicadas y Oficios)
            SolicitudCesionCPSN solicitudLoaded = codigoCPSNFacade.getSolicitudCesionEagerLoad(pSolicitud);

            //Vemos si es una solicitud de ventanilla o una normal que se captura manual
            this.ventanillaFuncionalidadActiva = (solicitudLoaded.getIdTramiteControl() != null && solicitudLoaded.getIdTramiteControl().compareTo(BigDecimal.ZERO) > 0);

            //Configuramos los pasos a seguir del wizard (ya que sabemos de que tipo es la solicitud (manual o de ventanilla)
            this.inicializaPasosWizard();

            // Asociamos la solicitud cargada en al Wizard
            this.setSolicitud(solicitudLoaded);

            // Actualizamos los campos de tabGenerales por ser el primer tab que aparece.
            if (!tabGeneralesCesion.isIniciado()) {
                tabGeneralesCesion.cargaValoresIniciales();
                tabGeneralesCesion.setIniciado(true);
            }
            tabGeneralesCesion.actualizaCampos();

            // Acciones en función del estado de la solicitud
            if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {
                tabGeneralesCesion.setTabHabilitado(true);
                if (!this.ventanillaFuncionalidadActiva) {
                	tabCesionCPSN.setTabHabilitado(true);
                } else {
                	tabCesionCPSNVE.setTabHabilitado(true);
                }
                tabGenerarOficio.setTabHabilitado(true);
            } else if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
                // La solicitud ya está terminada, no se permite editar generales.
                tabGeneralesCesion.setTabHabilitado(false);
                if (!this.ventanillaFuncionalidadActiva) {
                	tabCesionCPSN.setTabHabilitado(true);
                } else {
                	tabCesionCPSNVE.setTabHabilitado(true);
                }
                tabGenerarOficio.setTabHabilitado(true);
            } else {
                // La solicitud está cancelada, no se permite hacer nada con ella.
                tabGeneralesCesion.setTabHabilitado(false);
                if (!this.ventanillaFuncionalidadActiva) {
                	tabCesionCPSN.setTabHabilitado(false);
                } else {
                	tabCesionCPSNVE.setTabHabilitado(false);
                }
                tabGenerarOficio.setTabHabilitado(false);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Inicializa el Bean y la lista de pasos del Wizard. */
    public void inicializaPasosWizard() {
    	// Importante: Cada tab del Wizard ha de ser agregado
        // en la lista 'pasosWizzard' en el mismo orden en el
        // que se agregan los tab en el xhtml.
    	//Limpiamos el orden siempre que entre porque se actualiza dependiendo del tipo (ve o normal)
    	List<TabWizard> nuevo = new ArrayList<TabWizard>();
    	this.setPasosWizard(nuevo);
    	
        // Pestaña 'Generales/Cesion Drechos'
        tabGeneralesCesion = new GeneralesCesionCPSNTab(this, codigoCPSNFacade);
        tabGeneralesCesion.setId("Cesión Solicitudes - TabGenerales");
        getPasosWizard().add(tabGeneralesCesion);

        // Pestaña 'Cesión CPSN'
        if (!this.ventanillaFuncionalidadActiva) {
	        tabCesionCPSN = new CesionCPSNTab(this, codigoCPSNFacade);
	        tabCesionCPSN.setId("Cesión Solicitudes CPSN - TabCesionCPSN");
	        getPasosWizard().add(tabCesionCPSN);
        } else {
        	tabCesionCPSNVE = new CesionCPSNVETab(this, codigoCPSNFacade);
        	tabCesionCPSNVE.setId("Cesión Solicitudes CPSN VE - TabCesionCPSN");
        	getPasosWizard().add(tabCesionCPSNVE);
        }

        // Tab de Generación de Oficios
        tabGenerarOficio = new GeneracionOficiosTab(this, oficiosFacade);
        tabGenerarOficio.setId("Cesión Solicitudes CPSN - TabOficios");
        getPasosWizard().add(tabGenerarOficio);
    }

    @Override
    public void resetTabs() {

        // Deberíamos poder actualizar el Wizard directamente en JSF sin tener que traernos
        // directamente el componente, pero el Binding no funciona al ser diferentes vistas (dejan
        // de funcionar los callbacks).

        // El siguiente código resetea el Wizard asociado al xhtml asociado a su vez al Bean para
        // que se abra siempre la primera pestaña.

        // Restablecemos el Wizard en la primera pestaña
        org.primefaces.component.wizard.Wizard jsfWizard;
        jsfWizard = (org.primefaces.component.wizard.Wizard) FacesContext.getCurrentInstance().getViewRoot()
                .findComponent("FORM_SolicitudCesionCPSN:WIZ_SolicitudCesionCPSN");

        if (jsfWizard != null) {
            jsfWizard.setStep("WIZ_SolicitudCesionCPSN_TAB_Proveedor");
            this.resetNumPaso();
        }

        // Limpiamos la variables de cada tab
        super.resetTabs();
    }

    // GETTERS & SETTERS

    /**
     * Tab/Pestaña de selección de información genérica de cesiones cpsn.
     * @return GeneralesCesionCPSNTab
     */
    public GeneralesCesionCPSNTab getTabGeneralesCesion() {
        return tabGeneralesCesion;
    }

    /**
     * Tab/Pestaña de selección de información genérica de cesiones cpsn.
     * @param tabGeneralesCesion GeneralesCesionCPSNTab
     */
    public void setTabGeneralesCesion(GeneralesCesionCPSNTab tabGeneralesCesion) {
        this.tabGeneralesCesion = tabGeneralesCesion;
    }

    /**
     * Tab/Pestaña de selección de información del CPSN.
     * @return CesionCPSNTab
     */
    public CesionCPSNTab getTabCesionCPSN() {
        return tabCesionCPSN;
    }

    /**
     * Tab/Pestaña de selección de información del CPSN.
     * @param tabCesionCPSN CesionCPSNTab
     */
    public void setTabCesionCPSN(CesionCPSNTab tabCesionCPSN) {
        this.tabCesionCPSN = tabCesionCPSN;
    }

    /**
     * Tab/Pestaña de selección de generación de oficios.
     * @return GeneracionOficiosTab
     */
    public GeneracionOficiosTab getTabGenerarOficio() {
        return tabGenerarOficio;
    }

    /**
     * Tab/Pestaña de selección de generación de oficios.
     * @param tabGenerarOficio GeneracionOficiosTab
     */
    public void setTabGenerarOficio(GeneracionOficiosTab tabGenerarOficio) {
        this.tabGenerarOficio = tabGenerarOficio;
    }

	/**
	 * @return the tabCesionCPSNVE
	 */
	public CesionCPSNVETab getTabCesionCPSNVE() {
		return tabCesionCPSNVE;
	}

	/**
	 * @param tabCesionCPSNVE the tabCesionCPSNVE to set
	 */
	public void setTabCesionCPSNVE(CesionCPSNVETab tabCesionCPSNVE) {
		this.tabCesionCPSNVE = tabCesionCPSNVE;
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

}
