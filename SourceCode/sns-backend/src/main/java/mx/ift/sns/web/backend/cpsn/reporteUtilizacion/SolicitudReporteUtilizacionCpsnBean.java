package mx.ift.sns.web.backend.cpsn.reporteUtilizacion;

import java.io.Serializable;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cpsn.ArchivoTramiteH6H1;
import mx.ift.sns.modelo.cpsn.SolicitudRuCpsn;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.cauto.ICargaAutoService;
import mx.ift.sns.negocio.cpsn.ICodigoCPSNFacade;
import mx.ift.sns.negocio.cpsn.IReporteUtilizacionCPSNService;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.web.backend.ac.cpsn.ConsultarCodigosCPSNBean;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.Wizard;

/** Bean asociado a los trámites de Asignación de CPSI. */
@ManagedBean(name = "solicitudReporteUtilizacionCpsnBean")
@ViewScoped
public class SolicitudReporteUtilizacionCpsnBean extends Wizard implements Serializable {

    /** Control Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudReporteUtilizacionCpsnBean.class);
    
    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_Wizard_SolicitudReporteUtilizacionCPSN";
    
    /** Servicio de CodigoCPSN. */
    @EJB(mappedName = "ReporteUtilizacionCPSNService")
    private IReporteUtilizacionCPSNService codigoCpsnFacade;
    
    @EJB(mappedName = "CargaAutomaticaService")
    private ICargaAutoService cargaAutomaticaService;
    
    /** Facade de Generación de Oficios. */
    @EJB(mappedName = "OficiosFacade")
    private IOficiosFacade oficiosFacade;

    /** Referencia al Bean de Catálogo de CPSI. */
    @ManagedProperty("#{consultarCodigosCPSNBean}")
    private ConsultarCodigosCPSNBean catalogoCpsnBean;

    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;
    
    /** Tab/Pestaña de selección de información genérica de asignaciones. */
    private GeneralesReporteUtilizacionCpsnTab tabGeneralesAsignacion;
    
    /** Constructor, inicializa el Wizard. */
    public SolicitudReporteUtilizacionCpsnBean() {
        setWizardMessagesId(MSG_ID);
    }
    
    
    /** Inicializa el Bean y la lista de pasos del Wizard. */
    @PostConstruct
    public void init() {    	
        // Pestaña 'Generales'
        tabGeneralesAsignacion = new GeneralesReporteUtilizacionCpsnTab(this, codigoCpsnFacade, cargaAutomaticaService);
        tabGeneralesAsignacion.setId("Reportes Utilización");
        getPasosWizard().add(tabGeneralesAsignacion);
    }
    
    
    /**
     * Precarga una solicitud existente para su edición y actualiza las referecnias del Wizard para el resto de tabs.
     * @param pSolicitud SolicitudRuCpsi
     */
    public void cargarSolicitud(ArchivoTramiteH6H1 pSolicitud) {
        try {
            // Cargamos las dependencias Lazy (Cesiones Solicitadas, Aplicadas y Oficios)
        	ArchivoTramiteH6H1 solicitudLoaded = codigoCpsnFacade.getSolicitudReporteUtilEagerLoad(pSolicitud);
        	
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


	public IReporteUtilizacionCPSNService getCodigoCpsnFacade() {
		return codigoCpsnFacade;
	}


	public void setCodigoCpsnFacade(IReporteUtilizacionCPSNService codigoCpsnFacade) {
		this.codigoCpsnFacade = codigoCpsnFacade;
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


	public ConsultarCodigosCPSNBean getCatalogoCpsnBean() {
		return catalogoCpsnBean;
	}


	public void setCatalogoCpsnBean(ConsultarCodigosCPSNBean catalogoCpsnBean) {
		this.catalogoCpsnBean = catalogoCpsnBean;
	}


	public GeneradorOficiosBean getGeneradorOficiosBean() {
		return generadorOficiosBean;
	}


	public void setGeneradorOficiosBean(GeneradorOficiosBean generadorOficiosBean) {
		this.generadorOficiosBean = generadorOficiosBean;
	}


	public GeneralesReporteUtilizacionCpsnTab getTabGeneralesAsignacion() {
		return tabGeneralesAsignacion;
	}


	public void setTabGeneralesAsignacion(GeneralesReporteUtilizacionCpsnTab tabGeneralesAsignacion) {
		this.tabGeneralesAsignacion = tabGeneralesAsignacion;
	}

    
}
