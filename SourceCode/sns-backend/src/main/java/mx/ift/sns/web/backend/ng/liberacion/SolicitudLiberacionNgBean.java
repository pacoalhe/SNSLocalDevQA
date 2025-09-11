package mx.ift.sns.web.backend.ng.liberacion;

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
import mx.ift.sns.modelo.ng.SolicitudLiberacionNg;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.ng.tabs.GeneracionOficiosTab;
import mx.ift.sns.web.backend.util.PaginatorUtil;

/**
 * Bean asociado a la solicitud de liberaciones de numeración geográfica.
 */
@ManagedBean(name = "solicitudLiberacionNgBean")
@ViewScoped
public class SolicitudLiberacionNgBean extends Wizard implements Serializable {

    /** Control Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase . */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudLiberacionNgBean.class);
    
    /** Código del formato de liberación de numeraciones */
	private static final String CODIGO_FORMATO = "H3110";

    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_Wizard_SolicitudLiberacion";

    /** Facade de Numeración Geográfica. */
    @EJB(mappedName = "NumeracionGeograficaService")
    private INumeracionGeograficaService ngService;

    /** Facade de Generación de Oficios. */
    @EJB(mappedName = "OficiosFacade")
    private IOficiosFacade oficiosFacade;

    /** Tab/Pestaña de selección de información genérica de solicitud. */
    private GeneralesLiberacionNgTab tabGenerales;

    /** Tab/Pestaña de selección de liberación de numeraciones. */
    private LiberacionesNgTab tabLiberacion;

    /** Tab/Pestaña de selección de liberación de numeraciones CUANDO provienen de la ventanilla electronica. */
    private LiberacionesNgVETab tabLiberacionVE;

    /** Tab/Pestaña de selección de generación de oficios. */
    private GeneracionOficiosTab tabGenerarOficio;

    /** Indica si es una solicitud que proviene de la ventanilla */
    /** NOTA: si viene de ventanilla se pinta el tabLiberacionVE  sino el  tabLiberacion */
    private boolean ventanillaFuncionalidadActiva;
    

    /** Constructor, inicializa el Wizard. */
    public SolicitudLiberacionNgBean() {
        // Pasamos el id del p:messages del Wizard para mostrar
        // los errores al pasar de un tab a otro.
        setWizardMessagesId(MSG_ID);
    }
    
    /** Método invocado al pulsar sobre el botón de 'Nueva Liberación'. 
     * @throws Exception */
    public void nuevaSolicitud() throws Exception {
    	
        try {
            // Iniciamos el tipo de solicitud específico.
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = ngService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            
            SolicitudLiberacionNg solicitud = new SolicitudLiberacionNg();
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
           	tabLiberacion.setTabHabilitado(true);
            tabGenerarOficio.setTabHabilitado(true);
            tabGenerales.actualizaCampos();
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Precarga una solicitud existente para su edición. Actualiza las referecnias del Wizard. para el resto de tabs.
     * @param pSolicitud SolicitudLiberacionNg
     */
    public void cargarSolicitud(SolicitudLiberacionNg pSolicitud) {
        try {
            // Cargamos las dependencias Lazy (Liberaciones Solicitadas, Aplicadas y Oficios)
            SolicitudLiberacionNg solicitudLoaded = ngService.getSolicitudLiberacionEagerLoad(pSolicitud);
            
            //Vemos si es una solicitud de ventanilla o una normal que se captura manual
            this.ventanillaFuncionalidadActiva = (solicitudLoaded.getIdTramiteControl() != null && solicitudLoaded.getIdTramiteControl().compareTo(BigDecimal.ZERO) > 0);
            
            //Configuramos los pasos a seguir del wizard (ya que sabemos de que tipo es la solicitud (manual o de ventanilla)
        	this.inicializaPasosWizard();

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
                if (!this.ventanillaFuncionalidadActiva) {
                	tabLiberacion.setTabHabilitado(true);
                } else {
                	tabLiberacionVE.setTabHabilitado(true);
                }
                tabGenerarOficio.setTabHabilitado(true);
            } else if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
                // La solicitud ya está terminada, no se permite modificar el tab de generales
                tabGenerales.setTabHabilitado(false);
                if (!this.ventanillaFuncionalidadActiva) {
                	tabLiberacion.setTabHabilitado(true);
                } else {
                	tabLiberacionVE.setTabHabilitado(true);
                }
                tabGenerarOficio.setTabHabilitado(true);
            } else {
                // La solicitud está cancelada, no se permite hacer nada con ella.
                tabGenerales.setTabHabilitado(false);
                if (!this.ventanillaFuncionalidadActiva) {
                	tabLiberacion.setTabHabilitado(false);
                } else {
                	tabLiberacionVE.setTabHabilitado(false);
                }
                tabGenerarOficio.setTabHabilitado(false);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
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
        tabGenerales = new GeneralesLiberacionNgTab(this, ngService);
        tabGenerales.setId("Liberación Solicitudes - TabGenerales");
        this.getPasosWizard().add(tabGenerales);

        if (!this.ventanillaFuncionalidadActiva) {
	        // Pestaña 'Liberación'
	        tabLiberacion = new LiberacionesNgTab(this, ngService);
	        tabLiberacion.setId("Liberación Solicitudes - TabLiberacion");
	        this.getPasosWizard().add(tabLiberacion);
	        
	        tabLiberacion.setRegistroPorPagina(PaginatorUtil.getRegistrosPorPagina(ngService,
	                Parametro.REGISTROS_POR_PAGINA_BACK_WIZ));
        } else {
        	// Pestaña 'Liberación' para solicitudes VE
            tabLiberacionVE = new LiberacionesNgVETab(this, ngService);
            tabLiberacionVE.setId("Liberación Solicitudes VE - TabLiberacionVE");
            this.getPasosWizard().add(tabLiberacionVE);
        }

        // Tab de Generación de Oficios
        tabGenerarOficio = new GeneracionOficiosTab(this, oficiosFacade);
        tabGenerarOficio.setId("Liberación Solicitudes - TabOficios");
        this.getPasosWizard().add(tabGenerarOficio);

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
                .findComponent("FORM_SolicitudLiberacion:WIZ_SolicitudLiberacion");

        if (jsfWizard != null) {
            jsfWizard.setStep("WIZ_SolicitudLiberacion_TAB_Proveedor");
            this.resetNumPaso();
        }

        // Limpiamos la variables de cada tab
        super.resetTabs();
    }

    // GETTERS & SETTERS

    /**
     * Tab/Pestaña de selección de información genérica de solicitud.
     * @return GeneralesLiberacionNgTab
     */
    public GeneralesLiberacionNgTab getTabGenerales() {
        return tabGenerales;
    }

    /**
     * Tab/Pestaña de selección de información genérica de solicitud.
     * @param tabGenerales GeneralesLiberacionNgTab
     */
    public void setTabGenerales(GeneralesLiberacionNgTab tabGenerales) {
        this.tabGenerales = tabGenerales;
    }

    /**
     * Tab/Pestaña de selección de generación de oficios.
     * @return TabOficios
     */
    public GeneracionOficiosTab getTabGenerarOficio() {
        return tabGenerarOficio;
    }

    /**
     * Tab/Pestaña de selección de generación de oficios.
     * @param tabGenerarOficio TabOficios
     */
    public void setTabGenerarOficio(GeneracionOficiosTab tabGenerarOficio) {
        this.tabGenerarOficio = tabGenerarOficio;
    }

    /**
     * Tab/Pestaña de selección de liberación de numeraciones.
     * @return TabLiberacion
     */
    public LiberacionesNgTab getTabLiberacion() {
        return tabLiberacion;
    }

    /**
     * Tab/Pestaña de selección de liberación de numeraciones.
     * @param tabLiberacion TabLiberacion
     */
    public void setTabLiberacion(LiberacionesNgTab tabLiberacion) {
        this.tabLiberacion = tabLiberacion;
    }

	/**
	 * @return the tabLiberacionVE
	 */
	public LiberacionesNgVETab getTabLiberacionVE() {
		return tabLiberacionVE;
	}

	/**
	 * @param tabLiberacionVE the tabLiberacionVE to set
	 */
	public void setTabLiberacionVE(LiberacionesNgVETab tabLiberacionVE) {
		this.tabLiberacionVE = tabLiberacionVE;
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
