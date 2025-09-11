package mx.ift.sns.web.backend.ng.redistribucion;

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
import mx.ift.sns.modelo.ng.SolicitudRedistribucionNg;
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

/** Bean asociado a la solicitud de redistribucion. */
@ManagedBean(name = "solicitudRedistribucionNgBean")
@ViewScoped
public class SolicitudRedistribucionNgBean extends Wizard implements Serializable {

    /** Serializar. **/
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudRedistribucionNgBean.class);

    /** Código del formato de liberación de numeraciones */
	private static final String CODIGO_FORMATO = "H3109";
    
    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_Wizard_SolicitudRedistribucion";

    /** Tab/Pestaña de selección de información genérica de solicitud. */
    private GeneralesRedistribucionNgTab tabGenerales;

    /** Tab/Pestaña de selección de redistribucion de numeraciones. */
    private RedistribucionNgTab tabRedistribucion;

    /** Tab/Pestaña de selección de redistribucion de numeraciones del flujo de ventanilla electronica. */
    private RedistribucionNgVETab tabRedistribucionVE;

    /** Tab/Pestaña de selección de generación de oficios. */
    private GeneracionOficiosTab tabGenerarOficio;

    /** Indica si es una solicitud que proviene de la ventanilla */
    /** NOTA: si viene de ventanilla se pinta el tabAnalisisVE  sino el  tabAnalisis */
    private boolean ventanillaFuncionalidadActiva;

    /** Facade de Numeración Geográfica. */
    @EJB(mappedName = "NumeracionGeograficaService")
    private INumeracionGeograficaService ngService;

    /** Facade de Generación de Oficios. */
    @EJB(mappedName = "OficiosFacade")
    private IOficiosFacade oficiosFacade;


    /** Constructor, inicializa el Wizard. */
    public SolicitudRedistribucionNgBean() {
        // Pasamos el id del p:messages del Wizard para mostrar
        // los errores al pasar de un tab a otro.
        setWizardMessagesId(MSG_ID);
    }

    /**
     * Inicializa el Bean y la lista de pasos del Wizard.
     * @throws Exception en caso de que no se puedan inicializar los tabs.
     */
    public void inicializaPasosWizard() throws Exception {

    	// Importante: Cada tab del Wizard ha de ser agregado
        // en la lista 'pasosWizzard' en el mismo orden en el
        // que se agregan los tab en el xhtml.

    	//Limpiamos el orden siempre que entre porque se actualiza dependiendo del tipo (ve o normal)
    	List<TabWizard> nuevo = new ArrayList<TabWizard>();
    	this.setPasosWizard(nuevo);
    	
        // Pestaña 'Generales'
        tabGenerales = new GeneralesRedistribucionNgTab(this, ngService);
        tabGenerales.setId("Redistribucion - TabGenerales");
        getPasosWizard().add(tabGenerales);

        // Pestaña 'Redistribucion'
        if (!this.ventanillaFuncionalidadActiva) {
	        tabRedistribucion = new RedistribucionNgTab(this, ngService);
	        tabRedistribucion.setId("Redistribucion - TabRedistribucion");
	        getPasosWizard().add(tabRedistribucion);
	        
	        tabRedistribucion.setRegistroPorPagina(PaginatorUtil.getRegistrosPorPagina(ngService,
	                Parametro.REGISTROS_POR_PAGINA_BACK_WIZ));
        } else {
        	tabRedistribucionVE = new RedistribucionNgVETab(this, ngService);
	        tabRedistribucionVE.setId("Redistribucion VE - TabRedistribucion");
	        getPasosWizard().add(tabRedistribucionVE);
        }

        // Tab de Generación de Oficios
        tabGenerarOficio = new GeneracionOficiosTab(this, oficiosFacade);
        tabGenerarOficio.setId("Redistribucion - TabOficios");
        getPasosWizard().add(tabGenerarOficio);
    }

    /** Método invocado al pulsar sobre el botón de 'Nueva Redistribución'. */
    public void nuevaSolicitud() throws Exception {

        try {
            // Iniciamos el tipo de solicitud específico.
            ClasificacionArchivistica clasArch = ngService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);

            SolicitudRedistribucionNg solicitud = new SolicitudRedistribucionNg();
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
     * Precarga una solicitud existente para su edición. Actualiza las referecnias del Wizard. para el resto de tabs.
     * @param pSolicitud SolicitudRedistribucionNg
     */
    public void cargarSolicitud(SolicitudRedistribucionNg pSolicitud) {
        try {
            // Cargamos las dependencias Lazy (Redistribuciones Solicitadas, Aplicadas y Oficios)
            SolicitudRedistribucionNg solicitudLoaded = ngService.getSolicitudRedistribucionEagerLoad(pSolicitud);
            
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
                tabGenerales.setClasificacionArchivisticaActive(false);
                if (!this.ventanillaFuncionalidadActiva) {
                	tabRedistribucion.setTabHabilitado(true);
                } else {
                	tabRedistribucionVE.setTabHabilitado(true);
                }
                tabGenerarOficio.setTabHabilitado(true);
            } else if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
                // La solicitud ya está terminada, no se permite editar generales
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
                tabGenerales.setClasificacionArchivisticaActive(false);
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
        // Restablecemos el Wizard en la primera pestaña
        org.primefaces.component.wizard.Wizard jsfWizard;
        jsfWizard = (org.primefaces.component.wizard.Wizard) FacesContext.getCurrentInstance().getViewRoot()
                .findComponent("FORM_SolicitudRedistribucion:WIZ_SolicitudRedistribucion");

        if (jsfWizard != null) {
            jsfWizard.setStep("WIZ_SolicitudRedist_TAB_Proveedor");
            this.resetNumPaso();
        }

        // Limpiamos la variables de cada tab
        super.resetTabs();
    }

    // GETTERS & SETTERS

    /**
     * Tab/Pestaña de selección de información genérica de redistribuciones.
     * @return GeneralesRedistribucionNgTab
     */
    public GeneralesRedistribucionNgTab getTabGenerales() {
        return tabGenerales;
    }

    /**
     * Tab/Pestaña de selección de información genérica de redistribuciones.
     * @param tabGenerales GeneralesRedistribucionNgTab
     */
    public void setTabGenerales(GeneralesRedistribucionNgTab tabGenerales) {
        this.tabGenerales = tabGenerales;
    }

    /**
     * Tab/Pestaña con la información de la numeración a redistribuir.
     * @return RedistribucionNgTab
     */
    public RedistribucionNgTab getTabRedistribucion() {
        return tabRedistribucion;
    }

    /**
     * Tab/Pestaña con la información de la numeración a redistribuir.
     * @param tabRedistribucion RedistribucionNgTab
     */
    public void setTabRedistribucion(RedistribucionNgTab tabRedistribucion) {
        this.tabRedistribucion = tabRedistribucion;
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
	 * @return the tabRedistribucionVE
	 */
	public RedistribucionNgVETab getTabRedistribucionVE() {
		return tabRedistribucionVE;
	}

	/**
	 * @param tabRedistribucionVE the tabRedistribucionVE to set
	 */
	public void setTabRedistribucionVE(RedistribucionNgVETab tabRedistribucionVE) {
		this.tabRedistribucionVE = tabRedistribucionVE;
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
