package mx.ift.sns.web.backend.cpsi.cesion;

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

import mx.ift.sns.modelo.cpsi.SolicitudCesionCpsi;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.cpsi.ICodigoCPSIFacade;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.ng.tabs.GeneracionOficiosTab;

/**
 * Backing Bean para el trámite de Solicitud de Cesión CPSI.
 */
@ManagedBean(name = "solicitudCesionCpsiBean")
@ViewScoped
public class SolicitudCesionCpsiBean extends Wizard implements Serializable {

    /** Control Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudCesionCpsiBean.class);

    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_Wizard_SolicitudCesionCPSI";
    
    /** Código del formato de cesión de CPSI */
	private static final String CODIGO_FORMATO = "H3130";

    /** Servicio de Catalogos. */
    @EJB(mappedName = "CodigoCPSIFacade")
    private ICodigoCPSIFacade codigoCpsiFacade;

    /** Facade de Generación de Oficios. */
    @EJB(mappedName = "OficiosFacade")
    private IOficiosFacade oficiosFacade;

    /** Tab/Pestaña de selección de información genérica de cesiones. */
    private GeneralesCesionCpsiTab tabGeneralesCesion;

    /** Tab/Pestaña de selección de información del CPSI. */
    private CesionCpsiTab tabCesion;
    
    /** Tab/Pestaña de selección de información del CPSI. */
    private CesionCpsiVETab tabCesionVE;

    /** Tab/Pestaña de selección de generación de oficios. */
    private GeneracionOficiosTab tabGenerarOficio;
    
    /** Indica si es una solicitud que proviene de la ventanilla */
    /** NOTA: si viene de ventanilla se pinta el tabLiberacionVE  sino el  tabLiberacion */
    private boolean ventanillaFuncionalidadActiva;

    /** Constructor, inicializa el Wizard. */
    public SolicitudCesionCpsiBean() {
        setWizardMessagesId(MSG_ID);
    }

    /** Inicializa el Bean y la lista de pasos del Wizard. */
    public void inicializaPasosWizard() {
    	// Importante: Cada tab del Wizard ha de ser agregado
        // en la lista 'pasosWizzard' en el mismo orden en el
        // que se agregan los tab en el xhtml.
    	//Limpiamos el orden siempre que entre porque se actualiza dependiendo del tipo (ve o normal)
    	List<TabWizard> nuevo = new ArrayList<TabWizard>();
    	this.setPasosWizard(nuevo);

        // Pestaña 'Generales'
        tabGeneralesCesion = new GeneralesCesionCpsiTab(this, codigoCpsiFacade);
        tabGeneralesCesion.setId("Cesión Solicitudes CPSI - TabGenerales");
        getPasosWizard().add(tabGeneralesCesion);

        // Pestaña 'Cesión CPSI'
        if (!this.ventanillaFuncionalidadActiva) {
	        tabCesion = new CesionCpsiTab(this, codigoCpsiFacade);
	        tabCesion.setId("Cesión Solicitudes CPSI - TabCesion");
	        getPasosWizard().add(tabCesion);
        } else {
        	tabCesionVE = new CesionCpsiVETab(this, codigoCpsiFacade);
        	tabCesionVE.setId("Cesión Solicitudes CPSN VE - TabCesionCPSN");
        	getPasosWizard().add(tabCesionVE);
        }

        // Tab de Generación de Oficios
        tabGenerarOficio = new GeneracionOficiosTab(this, oficiosFacade);
        tabGenerarOficio.setId("Cesión Solicitudes CPSI - TabOficios");
        getPasosWizard().add(tabGenerarOficio);
    }

    /** Método invocado al pulsar sobre el botón de 'Nueva Cesión'. */
    public void nuevaSolicitud() {

    	//Configuramos los pasos a seguir del wizard

        try {
            // Iniciamos el tipo de solicitud específico.
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = codigoCpsiFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            
            SolicitudCesionCpsi solicitud = new SolicitudCesionCpsi();
            solicitud.setClasificacionArchivistica(clasArch);

            this.setSolicitud(solicitud);
            
        	this.inicializaPasosWizard();

            // Actualizamos los campos de tabGenerales por ser el primer tab que aparece. El resto
            // de tabs se actualizarán al pulsar 'siguiente', el Wizard se encarga de invocar al
            // método 'actualizaCampos' de cada tab. Lo mismo ocurre con el método 'cargaValoresIniciales'
            if (!tabGeneralesCesion.isIniciado()) {
                tabGeneralesCesion.cargaValoresIniciales();
                tabGeneralesCesion.setIniciado(true);
            }
            tabGeneralesCesion.setTabHabilitado(true);
            tabCesion.setTabHabilitado(true);
            tabGenerarOficio.setTabHabilitado(true);
            tabGeneralesCesion.actualizaCampos();
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Precarga una solicitud existente para su edición. Actualiza las referecnias del Wizard. para el resto de tabs.
     * @param pSolicitud SolicitudCesionCpsi
     */
    public void cargarSolicitud(SolicitudCesionCpsi pSolicitud) {
        try {
            // Cargamos las dependencias Lazy (Cesiones Solicitadas, Aplicadas y Oficios)
            SolicitudCesionCpsi solicitudLoaded = codigoCpsiFacade.getSolicitudCesionEagerLoad(pSolicitud);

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
                if (!this.ventanillaFuncionalidadActiva) {
                	tabCesion.setTabHabilitado(true);
                } else {
                	tabCesionVE.setTabHabilitado(true);
                }
                tabGenerarOficio.setTabHabilitado(true);
            } else if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
                // La solicitud ya está terminada, no se permite editar generales.
                tabGeneralesCesion.setTabHabilitado(false);
                if (!this.ventanillaFuncionalidadActiva) {
                	tabCesion.setTabHabilitado(true);
                } else {
                	tabCesionVE.setTabHabilitado(true);
                }
                tabGenerarOficio.setTabHabilitado(true);
            } else {
                // La solicitud está cancelada, no se permite hacer nada con ella.
                tabGeneralesCesion.setTabHabilitado(false);
                if (!this.ventanillaFuncionalidadActiva) {
                	tabCesion.setTabHabilitado(false);
                } else {
                	tabCesionVE.setTabHabilitado(false);
                }
                tabGenerarOficio.setTabHabilitado(false);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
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
                .findComponent("FORM_SolicitudCesionCPSI:WIZ_SolicitudCesion");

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
     * @return GeneralesCesionCpsiTab
     */
    public GeneralesCesionCpsiTab getTabGeneralesCesion() {
        return tabGeneralesCesion;
    }

    /**
     * Tab/Pestaña de selección de información genérica de cesiones.
     * @param tabGeneralesCesion GeneralesCesionCpsiTab
     */
    public void setTabGeneralesCesion(GeneralesCesionCpsiTab tabGeneralesCesion) {
        this.tabGeneralesCesion = tabGeneralesCesion;
    }

    /**
     * Tab/Pestaña de selección de información del CPSI.
     * @return CesionCpsiTab
     */
    public CesionCpsiTab getTabCesion() {
        return tabCesion;
    }

    /**
     * Tab/Pestaña de selección de información del CPSI.
     * @param tabCesion CesionCpsiTab
     */
    public void setTabCesion(CesionCpsiTab tabCesion) {
        this.tabCesion = tabCesion;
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
	 * @return the tabCesionVE
	 */
	public CesionCpsiVETab getTabCesionVE() {
		return tabCesionVE;
	}

	/**
	 * @param tabCesionVE the tabCesionVE to set
	 */
	public void setTabCesionVE(CesionCpsiVETab tabCesionVE) {
		this.tabCesionVE = tabCesionVE;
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
