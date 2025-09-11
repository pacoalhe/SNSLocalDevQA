package mx.ift.sns.web.backend.claveser;

import java.io.Serializable;

import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.inject.Inject;

import mx.ift.sns.web.common.session.LoginBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.web.backend.ApplicationException;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.ng.tabs.GeneracionOficiosTab;

/**
 * Bean de la solicitud de asignación de numeración no geografica.
 * @author X36155QU
 */
@ManagedBean(name = "solicitudClaveServicioNngBean")
@ViewScoped
public class SolicitudClaveServicioNngBean extends Wizard implements Serializable {

    /**
     * Serial UID.
     */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudClaveServicioNngBean.class);

    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_Wizard_SolicitudClaveServicioNNG";

    /** Código del formato de cesión de numeraciones */
	private static final String CODIGO_FORMATO = "H3111";

    /** Fachada de oficios. */
    @EJB(mappedName = "OficiosFacade")
    private IOficiosFacade oficiosFacade;

    /** Fachada de Numeración No Geográfica. */
    @EJB(mappedName = "NumeracionNoGeograficaFacade")
    private INumeracionNoGeograficaFacade nngFacade;

    /** Pestaña Datos Generales. */
    private GeneralesClaveServicioNngTab tabGenerales;

    /** Pestaña Datos Generales. */
    private ClaveServicioNngTab tabAsignacion;

    /** Pestaña de oficios. */
    private GeneracionOficiosTab tabOficios;

    /** Constructor, inicializa el Wizard. */
    public SolicitudClaveServicioNngBean() {
        // Pasamos el id del p:messages del Wizard para mostrar
        // los errores al pasar de un tab a otro.
        setWizardMessagesId(MSG_ID);
    }
    
    /** Método invocado al pulsar sobre el botón de 'Nueva Cesión'. */
    public void nuevaSolicitud() {

    	//Configuramos los pasos a seguir del wizard
    	this.inicializaPasosWizard();
    	
    	try {
            // Iniciamos el tipo de solicitud específico.
        	//Clasificacion Archivistica
            ClasificacionArchivistica clasArch = nngFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            
            SolicitudClaveServicioNng solicitud = new SolicitudClaveServicioNng();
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
            tabAsignacion.setTabHabilitado(true);
            tabOficios.setTabHabilitado(true);
            tabGenerales.actualizaCampos();
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Inicializa el Bean y la lista de pasos del Wizard. */
    public void inicializaPasosWizard() {
        try {
        	this.getPasosWizard().clear();
            // Pestaña 'Generales'
            tabGenerales = new GeneralesClaveServicioNngTab(this, nngFacade);
            tabGenerales.setId("Generales Claves Servicio NNG - TabGenerales");
            this.getPasosWizard().add(tabGenerales);

           LoginBean loginBean= FacesContext.getCurrentInstance()
                    .getApplication()
                    .evaluateExpressionGet(FacesContext.getCurrentInstance(), "#{loginBean}", LoginBean.class);

            // Pestaña 'Asignacion'
            tabAsignacion = new ClaveServicioNngTab(this, nngFacade,loginBean);
            tabAsignacion.setId("Asingacion Claves Servicio NNG - TabAsignacion");
            this.getPasosWizard().add(tabAsignacion);

            // Pestaña 'Oficios'
            tabOficios = new GeneracionOficiosTab(this, oficiosFacade);
            tabOficios.setId("Clave Servicio NNG - TabOficios");
            this.getPasosWizard().add(tabOficios);

        } catch (Exception e) {
            throw new ApplicationException();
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
                .findComponent("FORM_SolicitudClaveServicioNNG:WIZ_SolicitudAsignacion");

        if (jsfWizard != null) {
            jsfWizard.setStep("tab_general_claveservicio");
            this.resetNumPaso();
        }

        // Limpiamos la variables de cada tab
        super.resetTabs();

    }

    /**
     * Carga la solicitud de asignación.
     * @param pSolicitud solicitud
     */
    public void cargarSolicitud(SolicitudClaveServicioNng pSolicitud) {

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("solicitud {}", pSolicitud);
        }

        try {
        	resetTabs();
            // Cargamos las dependencias Lazy (Asignaciones Solicitadas, Aplicadas y Oficios)
            SolicitudClaveServicioNng solicitudLoaded = nngFacade.getSolicitudClaveServicioEagerLoad(pSolicitud);
            // Asociamos la solicitud cargada en al Wizard
            this.setSolicitud(solicitudLoaded);

            //Configuramos los pasos a seguir del wizard (ya que sabemos de que tipo es la solicitud (manual o de ventanilla)
            this.inicializaPasosWizard();
            

            // Actualizamos los campos de tabGenerales por ser el primer tab que aparece. El resto
            // de tabs se actualizarán al pulsar 'siguiente', el Wizard se encarga de invocar al
            // método 'actualizaCampos' de cada tab.

            tabGenerales.cargaValoresIniciales();
            tabGenerales.setIniciado(true);

            tabGenerales.actualizaCampos();
            // Acciones en función del estado de la solicitud
            if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {

                tabGenerales.setTabHabilitado(true);
                tabAsignacion.setTabHabilitado(true);
                tabOficios.setTabHabilitado(true);

            } else if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {

                // La solicitud ya está terminada, solamente se permiten editar los oficios.
                tabGenerales.setTabHabilitado(false);
                tabAsignacion.setTabHabilitado(false);
                tabOficios.setTabHabilitado(true);

            } else {

                // La solicitud está cancelada, no se permite hacer nada con ella.
                tabGenerales.setTabHabilitado(false);
                tabAsignacion.setTabHabilitado(false);
                tabOficios.setTabHabilitado(false);

            }
        } catch (Exception e) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }

    }

    public INumeracionNoGeograficaFacade getNngFacade() {
        return nngFacade;
    }

    public void setNngFacade(INumeracionNoGeograficaFacade nngFacade) {
        this.nngFacade = nngFacade;
    }

    public GeneralesClaveServicioNngTab getTabGenerales() {
        return tabGenerales;
    }

    public void setTabGenerales(GeneralesClaveServicioNngTab tabGenerales) {
        this.tabGenerales = tabGenerales;
    }

    public IOficiosFacade getOficiosFacade() {
        return oficiosFacade;
    }

    public void setOficiosFacade(IOficiosFacade oficiosFacade) {
        this.oficiosFacade = oficiosFacade;
    }

    public ClaveServicioNngTab getTabAsignacion() {
        return tabAsignacion;
    }

    public void setTabAsignacion(ClaveServicioNngTab tabAsignacion) {
        this.tabAsignacion = tabAsignacion;
    }

    public GeneracionOficiosTab getTabOficios() {
        return tabOficios;
    }

    public void setTabOficios(GeneracionOficiosTab tabOficios) {
        this.tabOficios = tabOficios;
    }

}
