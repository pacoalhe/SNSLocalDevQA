package mx.ift.sns.web.backend.mnc.asignacion;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.mnc.SolicitudAsignacionMNC;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.mnc.ICodigoMNCFacade;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.mnc.asignacion.tabs.AnalisisAsignacionMNCTab;
import mx.ift.sns.web.backend.mnc.asignacion.tabs.AnalisisAsignacionMNCVETab;
import mx.ift.sns.web.backend.mnc.asignacion.tabs.GeneralesAsignacionMNCTab;
import mx.ift.sns.web.backend.ng.tabs.GeneracionOficiosTab;

/** Bean asociado a los trámites de Asignación de MNC. */
@ManagedBean(name = "solicitudAsignacionMNCBean")
@ViewScoped
public class SolicitudAsignacionMNCBean extends Wizard implements Serializable {

	/** Control Serialización. */
	private static final long serialVersionUID = -3541101390141325707L;

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudAsignacionMNCBean.class);
    
    /** Código del formato de asignación de MNC */
	private static final String CODIGO_FORMATO = "H3123";

	/** Id del campo de errores. */
    private static final String MSG_ID = "MSG_Wizard_SolicitudAsignacionMNC";

    /** Tab Pestaña de selección de información genérica de solicitud. */
    private GeneralesAsignacionMNCTab tabGenerales;

    /** Tab Pestaña de selección de análisis de la solicitud. */
    private AnalisisAsignacionMNCTab tabAnalisis;

    /** Tab Pestaña de selección de análisis de la solicitud que proviene de V.E. */
    private AnalisisAsignacionMNCVETab tabAnalisisVE;

    /** Tab/Pestaña de selección de generación de oficios. */
    private GeneracionOficiosTab tabGenerarOficio;

    /** Indica si es una solicitud que proviene de la ventanilla */
    /** NOTA: si viene de ventanilla se pinta el tabAnalisisVE  sino el  tabAnalisis */
    private boolean ventanillaFuncionalidadActiva;


    /** Servicio de CodigoMNC. */
    @EJB(mappedName = "CodigoMNCFacade")
    private ICodigoMNCFacade mncFacade;

    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;

    /** Facade de Generación de Oficios. */
    @EJB(mappedName = "OficiosFacade")
    private IOficiosFacade oficiosFacade;

    /** Constructor, inicializa el Wizard. */
    public SolicitudAsignacionMNCBean() {
        // Pasamos el id del p:messages del Wizard para mostrar
        // los errores al pasar de un tab a otro.
        setWizardMessagesId(MSG_ID);
    }
    
    /**
     * Inicializa el Bean y la lista de pasos del Wizard.
     * @throws Exception En caso de error
     */
    public void inicializaPasosWizard() throws Exception {

        // Importante: Cada tab del Wizard ha de ser agregado
        // en la lista 'pasosWizzard' en el mismo orden en el
        // que se agregan los tab en el xhtml.

    	//Limpiamos el orden siempre que entre porque se actualiza dependiendo del tipo (ve o normal)
    	List<TabWizard> nuevo = new ArrayList<TabWizard>();
    	this.setPasosWizard(nuevo);
    	
    	// Pestaña 'Generales'
    	tabGenerales = new GeneralesAsignacionMNCTab(this, mncFacade);
    	tabGenerales.setId("Asignación Solicitudes MNC - TabGenerales");
    	this.getPasosWizard().add(tabGenerales);

    	if (!this.ventanillaFuncionalidadActiva) {
    		// Pestaña 'Análisis'
        	tabAnalisis = new AnalisisAsignacionMNCTab(this, mncFacade, generadorOficiosBean);
        	tabAnalisis.setId("Análisis Solicitudes MNC - TabAnalisis");
        	this.getPasosWizard().add(tabAnalisis);
    	} else {
    		// Pestaña 'Análisis' para solicitud VE
        	tabAnalisisVE = new AnalisisAsignacionMNCVETab(this, mncFacade, generadorOficiosBean);
        	tabAnalisisVE.setId("Análisis Solicitudes MNC VE - TabAnalisis");
        	this.getPasosWizard().add(tabAnalisisVE);
    	}

    	// Tab de Generación de Oficios
        tabGenerarOficio = new GeneracionOficiosTab(this, oficiosFacade);
        tabGenerarOficio.setId("Solicitud Asignación MNC - TabOficios");
        this.getPasosWizard().add(tabGenerarOficio);
    }	

    /** Método invocado al pulsar sobre el botón de 'Nueva Asignación'. */
    public void nuevaSolicitud() throws Exception {
    	
    	try {
            // Iniciamos el tipo de solicitud específico.
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = mncFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            
            SolicitudAsignacionMNC solicitud = new SolicitudAsignacionMNC();
            solicitud.setClasificacionArchivistica(clasArch);
            
            this.setSolicitud(solicitud);

            //Vemos si es una solicitud de ventanilla o una normal que se captura manual
            this.ventanillaFuncionalidadActiva = (this.getSolicitud().getIdTramiteControl() != null && this.getSolicitud().getIdTramiteControl().compareTo(BigDecimal.ZERO) > 0);
            
            //Configuramos los pasos a seguir del wizard
        	this.inicializaPasosWizard();
            
            // Actualizamos los campos de tabGenerales por ser el primer tab que aparece. El resto
            // de tabs se actualizarán al pulsar 'siguiente', el Wizard se encarga de invocar al
            // método 'actualizaCampos' de cada tab. Lo mismo ocurre con el método 'cargaValoresIniciales'
            if (!tabGenerales.isIniciado()) {
                tabGenerales.cargaValoresIniciales();
                tabGenerales.setIniciado(true);
            }
            tabGenerales.setTabHabilitado(true);
            tabAnalisis.setTabHabilitado(true);
            tabGenerarOficio.setTabHabilitado(true);

    	} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Precarga una solicitud existente para su edición y actualiza las referecnias del Wizard para el resto de tabs.
     * @param pSolicitud SolicitudAsignacionCpsi
     */
    public void cargarSolicitud(SolicitudAsignacionMNC pSolicitud) {

    	try {
    		
    		 //Vemos si es una solicitud de ventanilla o una normal que se captura manual
            this.ventanillaFuncionalidadActiva = (pSolicitud.getIdTramiteControl() != null && pSolicitud.getIdTramiteControl().compareTo(BigDecimal.ZERO) > 0);
    		
    		//Configuramos los pasos a seguir del wizard (ya que sabemos de que tipo es la solicitud (manual o de ventanilla)
            this.inicializaPasosWizard();
    		
	    	// Asociamos la solicitud cargada en al Wizard
	        this.setSolicitud(pSolicitud);
	        
	        // Actualizamos los campos de tabGenerales por ser el primer tab que aparece.
	        if (!tabGenerales.isIniciado()) {
	        	tabGenerales.cargaValoresIniciales();
	        	tabGenerales.setIniciado(true);
	        }
	        tabGenerales.actualizaCampos();
	        
	        // Acciones en función del estado de la solicitud
            if (pSolicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {
            	tabGenerales.setTabHabilitado(true);
            	if (!this.ventanillaFuncionalidadActiva) {
            		tabAnalisis.setTabHabilitado(true);
            	} else {
            		tabAnalisisVE.setTabHabilitado(true);
            	}
            	tabGenerarOficio.setTabHabilitado(true);
            } else if (pSolicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
            	// La solicitud ya está terminada, no se permite editar generales.
            	tabGenerales.setTabHabilitado(false);
            	if (!this.ventanillaFuncionalidadActiva) {
            		tabAnalisis.setTabHabilitado(true);
            	} else {
            		tabAnalisisVE.setTabHabilitado(true);
            	}
            	tabGenerarOficio.setTabHabilitado(true);
            } else {
            	// La solicitud está cancelada, no se permite hacer nada con ella.
            	tabGenerales.setTabHabilitado(false);
            	if (!this.ventanillaFuncionalidadActiva) {
            		tabAnalisis.setTabHabilitado(false);
            	} else {
            		tabAnalisisVE.setTabHabilitado(false);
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
                .findComponent("FORM_SolicitudAsignacionMNC:WIZ_SolicitudAsignacion");

        if (jsfWizard != null) {
            jsfWizard.setStep("WIZ_SolicitudAsignacion_TAB_Proveedor");
            this.resetNumPaso();
        }

        // Limpiamos la variables de cada tab
        super.resetTabs();
    }

	/**
	 * @return the tabGenerales
	 */
	public GeneralesAsignacionMNCTab getTabGenerales() {
		return tabGenerales;
	}

	/**
	 * @param tabGenerales the tabGenerales to set
	 */
	public void setTabGenerales(GeneralesAsignacionMNCTab tabGenerales) {
		this.tabGenerales = tabGenerales;
	}

	/**
	 * @return the tabAnalisis
	 */
	public AnalisisAsignacionMNCTab getTabAnalisis() {
		return tabAnalisis;
	}

	/**
	 * @param tabAnalisis the tabAnalisis to set
	 */
	public void setTabAnalisis(AnalisisAsignacionMNCTab tabAnalisis) {
		this.tabAnalisis = tabAnalisis;
	}

	/**
	 * @return the tabAnalisisVE
	 */
	public AnalisisAsignacionMNCVETab getTabAnalisisVE() {
		return tabAnalisisVE;
	}

	/**
	 * @param tabAnalisisVE the tabAnalisisVE to set
	 */
	public void setTabAnalisisVE(AnalisisAsignacionMNCVETab tabAnalisisVE) {
		this.tabAnalisisVE = tabAnalisisVE;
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
	 * @return the tabGenerarOficio
	 */
	public GeneracionOficiosTab getTabGenerarOficio() {
		return tabGenerarOficio;
	}

	/**
	 * @param tabGenerarOficio the tabGenerarOficio to set
	 */
	public void setTabGenerarOficio(GeneracionOficiosTab tabGenerarOficio) {
		this.tabGenerarOficio = tabGenerarOficio;
	}

}
