package mx.ift.sns.web.backend.ng.reporteUtilizacion.numerosNacionales;

import java.io.Serializable;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.ArchivoTramiteH1;
import mx.ift.sns.modelo.ng.SolicitudReportesUtilNg;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.cauto.ICargaAutoService;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.IReporteUtilizacionGeograficaNnService;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.web.backend.ac.cpsi.ConsultarCodigosCPSIBean;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.ng.asignacion.AsignacionManualBean;

/** Bean asociado a los trámites de Asignación de CPSI. */
@ManagedBean(name = "solicitudReporteUtilizacionNnBean")
@ViewScoped
public class SolicitudReporteUtilizacionNnBean extends Wizard implements Serializable {

    /** Control Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudReporteUtilizacionNnBean.class);
    
    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_Wizard_SolicitudReporteUtilizacionNn";
    
    /** Facade de Servicios para Códigos de Puntos de Señalización Nacional. */
    @EJB(mappedName = "NumeracionGeograficaService")
    private INumeracionGeograficaService ngFacade;
    
    /** Facade de Servicios para Códigos de Puntos de Señalización Nacional. */
    @EJB(mappedName = "ReporteUtilizacionGeograficaNnService")
    private IReporteUtilizacionGeograficaNnService nnFacade;
    
    @EJB(mappedName = "CargaAutomaticaService")
    private ICargaAutoService cargaAutomaticaService;
    
    /** Facade de Generación de Oficios. */
    @EJB(mappedName = "OficiosFacade")
    private IOficiosFacade oficiosFacade;

    /** Referencia al Bean de Catálogo de CPSI. */
    @ManagedProperty("#{consultarCodigosCPSIBean}")
    private ConsultarCodigosCPSIBean catalogoCpsiBean;

    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;
    
    /** Tab/Pestaña de selección de información genérica de asignaciones. */
    private GeneralesReporteUtilizacionNnTab tabGeneralesAsignacion;
    
    /** Constructor, inicializa el Wizard. */
    public SolicitudReporteUtilizacionNnBean() {
        setWizardMessagesId(MSG_ID);
    }
    
    /** Referencia al Bean de Solicitud de Asignaciones manual. */
    @ManagedProperty("#{asignacionManualBean}")
    private AsignacionManualBean asignacionManualBean;
    
    /** Inicializa el Bean y la lista de pasos del Wizard. */
    @PostConstruct
    public void init() {
        // Pestaña 'Generales'
        tabGeneralesAsignacion = new GeneralesReporteUtilizacionNnTab(this, nnFacade, cargaAutomaticaService);
        tabGeneralesAsignacion.setId("Reportes Utilización");
        getPasosWizard().add(tabGeneralesAsignacion);
    }
    
    /**
     * Precarga una solicitud existente para su edición y actualiza las referecnias del Wizard para el resto de tabs.
     * @param pSolicitud SolicitudRuCpsi
     */
    public void cargarSolicitud(SolicitudReportesUtilNg pSolicitud) {
        try {
            // Cargamos las dependencias Lazy (Cesiones Solicitadas, Aplicadas y Oficios)
        	SolicitudReportesUtilNg solicitudLoaded = ngFacade.getSolicitudReporteUtilEagerLoad(pSolicitud);
        	
            // Asociamos la solicitud cargada en al Wizard
            this.setSolicitud(solicitudLoaded);
            // Actualizamos los campos de tabGenerales por ser el primer tab que aparece.
            if (!tabGeneralesAsignacion.isIniciado()) {
                tabGeneralesAsignacion.cargaValoresIniciales();
                tabGeneralesAsignacion.setIniciado(true);
            }
            tabGeneralesAsignacion.actualizaCampos();
            // Acciones en función del estado de la solicitud
            if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {
                tabGeneralesAsignacion.setTabHabilitado(true);
                        
            } else if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
                // La solicitud ya está terminada, no se permite editar generales.
                tabGeneralesAsignacion.setTabHabilitado(false);
           
            } else {
                // La solicitud está cancelada, no se permite hacer nada con ella.
                tabGeneralesAsignacion.setTabHabilitado(false);               
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    public void cargarSolicitudArch(ArchivoTramiteH1 pArchivo) {
        try {
            // Cargamos las dependencias Lazy (Cesiones Solicitadas, Aplicadas y Oficios)
        	ArchivoTramiteH1 solicitudLoaded = nnFacade.getReporteUtilidadEagerLoadNn(pArchivo);
        	LOGGER.info("solicitudLoaded", solicitudLoaded);
            // Asociamos la solicitud cargada en al Wizard
            this.setSolicitud(solicitudLoaded);
            // Actualizamos los campos de tabGenerales por ser el primer tab que aparece.
            if (!tabGeneralesAsignacion.isIniciado()) {
                tabGeneralesAsignacion.cargaValoresIniciales();
                tabGeneralesAsignacion.setIniciado(true);
           }
            tabGeneralesAsignacion.actualizaCampos();
            // Acciones en función del estado de la solicitud
//            if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {
                tabGeneralesAsignacion.setTabHabilitado(true);
//                        
//            } else if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
//                // La solicitud ya está terminada, no se permite editar generales.
                tabGeneralesAsignacion.setTabHabilitado(false);
//           
           // } else {
                // La solicitud está cancelada, no se permite hacer nada con ella.
                tabGeneralesAsignacion.setTabHabilitado(false);               
            //}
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
                .findComponent("FRM_ConsultarReportesUtilizacionNN:WIZ_SolicitudRu");

        if (jsfWizard != null) {
            jsfWizard.setStep("WIZ_SolicitudReporteUtil_TAB_Proveedor");
            this.resetNumPaso();
        }

        // Limpiamos la variables de cada tab
        super.resetTabs();
    }

	public IReporteUtilizacionGeograficaNnService getNnFacade() {
		return nnFacade;
	}

	public void setNnFacade(IReporteUtilizacionGeograficaNnService nnFacade) {
		this.nnFacade = nnFacade;
	}

	public ICargaAutoService getCargaAutomaticaService() {
		return cargaAutomaticaService;
	}

	public void setCargaAutomaticaService(ICargaAutoService cargaAutomaticaService) {
		this.cargaAutomaticaService = cargaAutomaticaService;
	}

	public IOficiosFacade getOficiosFacade() {
		return oficiosFacade;
	}

	public void setOficiosFacade(IOficiosFacade oficiosFacade) {
		this.oficiosFacade = oficiosFacade;
	}

	public ConsultarCodigosCPSIBean getCatalogoCpsiBean() {
		return catalogoCpsiBean;
	}

	public void setCatalogoCpsiBean(ConsultarCodigosCPSIBean catalogoCpsiBean) {
		this.catalogoCpsiBean = catalogoCpsiBean;
	}

	public GeneradorOficiosBean getGeneradorOficiosBean() {
		return generadorOficiosBean;
	}

	public void setGeneradorOficiosBean(GeneradorOficiosBean generadorOficiosBean) {
		this.generadorOficiosBean = generadorOficiosBean;
	}

	public GeneralesReporteUtilizacionNnTab getTabGeneralesAsignacion() {
		return tabGeneralesAsignacion;
	}

	public void setTabGeneralesAsignacion(GeneralesReporteUtilizacionNnTab tabGeneralesAsignacion) {
		this.tabGeneralesAsignacion = tabGeneralesAsignacion;
	}

	public AsignacionManualBean getAsignacionManualBean() {
		return asignacionManualBean;
	}

	public void setAsignacionManualBean(AsignacionManualBean asignacionManualBean) {
		this.asignacionManualBean = asignacionManualBean;
	}

    
    
}
