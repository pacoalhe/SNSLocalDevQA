package mx.ift.sns.web.backend.ng.redistribucion.cambioido;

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

import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.ng.SolicitudIntegracionCIRIdoNn;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.ng.redistribucion.cambioido.tabs.GeneralesCambioIDOTab;
import mx.ift.sns.web.backend.ng.redistribucion.cambioido.tabs.RedistribucionCambioIDOTab;
import mx.ift.sns.web.backend.ng.redistribucion.cambioido.tabs.RedistribucionCambioIDOVETab;
import mx.ift.sns.web.backend.ng.tabs.GeneracionOficiosTab;
import mx.ift.sns.web.backend.util.PaginatorUtil;


/** Bean asociado a los trámites de Cambio de IDO para NN. */
@ManagedBean(name = "solicitudCambioIdoAsignatarioBean")
@ViewScoped
public class SolicitudCambioIdoAsignatarioBean extends Wizard implements Serializable {

	/** Control Serialización. */
	private static final long serialVersionUID = -1059398999010079555L;

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudCambioIdoAsignatarioBean.class);

    /** Código del formato de cambio de IDO */
	private static final String CODIGO_FORMATO = "H3121";

	/** Id del campo de errores. */
    private static final String MSG_ID = "MSG_Wizard_SolicitudCambioIDO";

    /** Tab Pestaña de selección de información genérica de solicitud. */
    private GeneralesCambioIDOTab tabGenerales;

    /** Tab/Pestaña de selección de redistribucion de numeraciones. */
    private RedistribucionCambioIDOTab tabRedistribucion;

    /** Tab/Pestaña de selección de redistribucion de numeraciones del flujo de ventanilla electronica. */
    private RedistribucionCambioIDOVETab tabRedistribucionVE;

    /** Tab/Pestaña de selección de generación de oficios. */
    private GeneracionOficiosTab tabGenerarOficio;

    /** Indica si es una solicitud que proviene de la ventanilla */
    /** NOTA: si viene de ventanilla se pinta el tabAnalisisVE  sino el  tabAnalisis */
    private boolean ventanillaFuncionalidadActiva;


    /** Servicio de Numeración Geográfica. */
    @EJB(mappedName = "NumeracionGeograficaService")
    private INumeracionGeograficaService ngService;
    
    
    /**
     * Injection del servicio de datos del proveedor.
     */
	@EJB(mappedName = "ProveedoresService")
    private IProveedoresService proveedoresService;

    /** Facade de Generación de Oficios. */
    @EJB(mappedName = "OficiosFacade")
    private IOficiosFacade oficiosFacade;

    /** Constructor, inicializa el Wizard. */
    public SolicitudCambioIdoAsignatarioBean() {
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
    	tabGenerales = new GeneralesCambioIDOTab(this, ngService);
    	tabGenerales.setId("Solicitudes Cambio de IDO NN - TabGenerales");
    	this.getPasosWizard().add(tabGenerales);

    	// Pestaña 'Redistribucion'
        if (!this.ventanillaFuncionalidadActiva) {
	        tabRedistribucion = new RedistribucionCambioIDOTab(this, ngService, proveedoresService);
	        tabRedistribucion.setId("Solicitudes Cambio de IDO NN - TabRedistribucion");
	        getPasosWizard().add(tabRedistribucion);
	        
	        tabRedistribucion.setRegistroPorPagina(PaginatorUtil.getRegistrosPorPagina(ngService,
	                Parametro.REGISTROS_POR_PAGINA_BACK_WIZ));
        } else {
        	tabRedistribucionVE = new RedistribucionCambioIDOVETab(this, ngService);
	        tabRedistribucionVE.setId("Solicitudes Cambio de IDO NN VE - TabRedistribucion");
	        getPasosWizard().add(tabRedistribucionVE);
        }

        // Tab de Generación de Oficios
        tabGenerarOficio = new GeneracionOficiosTab(this, oficiosFacade);
        tabGenerarOficio.setId("Redistribucion - TabOficios");
        getPasosWizard().add(tabGenerarOficio);
    }

    /** Método invocado al pulsar sobre el botón de 'Nueva Asignación'. */
    public void nuevaSolicitud() throws Exception {
    	
    	try {
            // Iniciamos el tipo de solicitud específico.
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = ngService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            
            SolicitudIntegracionCIRIdoNn solicitud = new SolicitudIntegracionCIRIdoNn();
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
            tabRedistribucion.setTabHabilitado(true);
            tabGenerarOficio.setTabHabilitado(true);
            tabGenerales.actualizaCampos();

    	} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Precarga una solicitud existente para su edición y actualiza las referecnias del Wizard para el resto de tabs.
     * @param pSolicitud SolicitudAsignacionCpsi
     */
    public void cargarSolicitud(SolicitudIntegracionCIRIdoNn pSolicitud) {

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
                	tabRedistribucion.setTabHabilitado(true);
                } else {
                	tabRedistribucionVE.setTabHabilitado(true);
                }
            	tabGenerarOficio.setTabHabilitado(true);
            } else if (pSolicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
            	// La solicitud ya está terminada, no se permite editar generales.
            	tabGenerales.setTabHabilitado(false);
            	if (!this.ventanillaFuncionalidadActiva) {
                	tabRedistribucion.setTabHabilitado(true);
                } else {
                	tabRedistribucionVE.setTabHabilitado(true);
                }
            	tabGenerarOficio.setTabHabilitado(true);
            } else {
            	// La solicitud está cancelada, no se permite hacer nada con ella.
            	tabGenerales.setTabHabilitado(false);
            	if (!this.ventanillaFuncionalidadActiva) {
                	tabRedistribucion.setTabHabilitado(false);
                } else {
                	tabRedistribucionVE.setTabHabilitado(false);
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
                .findComponent("FORM_SolicitudCambioIDO:WIZ_SolicitudCambioIDO");

        if (jsfWizard != null) {
            jsfWizard.setStep("WIZ_SolicitudCambioIDO_TAB_Proveedor");
            this.resetNumPaso();
        }

        // Limpiamos la variables de cada tab
        super.resetTabs();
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
	 * @return the tabGenerales
	 */
	public GeneralesCambioIDOTab getTabGenerales() {
		return tabGenerales;
	}

	/**
	 * @param tabGenerales the tabGenerales to set
	 */
	public void setTabGenerales(GeneralesCambioIDOTab tabGenerales) {
		this.tabGenerales = tabGenerales;
	}

	/**
	 * @return the tabRedistribucion
	 */
	public RedistribucionCambioIDOTab getTabRedistribucion() {
		return tabRedistribucion;
	}

	/**
	 * @param tabRedistribucion the tabRedistribucion to set
	 */
	public void setTabRedistribucion(RedistribucionCambioIDOTab tabRedistribucion) {
		this.tabRedistribucion = tabRedistribucion;
	}

	/**
	 * @return the tabRedistribucionVE
	 */
	public RedistribucionCambioIDOVETab getTabRedistribucionVE() {
		return tabRedistribucionVE;
	}

	/**
	 * @param tabRedistribucionVE the tabRedistribucionVE to set
	 */
	public void setTabRedistribucionVE(RedistribucionCambioIDOVETab tabRedistribucionVE) {
		this.tabRedistribucionVE = tabRedistribucionVE;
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
