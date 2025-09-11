package mx.ift.sns.web.backend.nng.redistribucion.integracion;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.web.backend.ApplicationException;
import mx.ift.sns.web.backend.ac.claveservicio.EdicionClaveServicioBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.ng.tabs.GeneracionOficiosTab;
import mx.ift.sns.web.backend.util.PaginatorUtil;

/**
 * Bean de la solicitud e integración de bloque
 * 
 * @author MAVO
 * @since 23 de noviembre de 2023
 */
@ManagedBean(name = "solicitudIntegracionNngIdaEspecificaBean")
@ViewScoped
public class SolicitudIntegracionNngIdaEspecificaBean extends Wizard implements Serializable {

	/**
	 * Identificador único
	 */
	private static final long serialVersionUID = 5487274131337273570L;

	/** Logger de la clase. */
	private static final Logger logger = LoggerFactory.getLogger(SolicitudIntegracionNngIdaEspecificaBean.class);

	/** Id del campo de errores. */
	private static final String MSG_ID = "MSG_Wizard_SolicitudAsignacionNNG";

	/** Fachada de Numeración No Geográfica. */
	@EJB(mappedName = "NumeracionNoGeograficaFacade")
	private INumeracionNoGeograficaFacade nngFacade;

	/** Fachada de oficios. */
	@EJB(mappedName = "OficiosFacade")
	private IOficiosFacade oficiosFacade;

	/** Referencia al Bean de claves de servicio. */
	@ManagedProperty("#{edicionClaveServicioBean}")
	private EdicionClaveServicioBean claveServicioBean;

	/** Pestaña Datos Generales. */
	private GeneralesRedistNNGEspecificaTab tabGenerales;

	/** Pestaña de Asignacion. */
	private RedistNNGEspecificaTab tabRedistribucion;

	/** Pestaña de oficios. */
	private GeneracionOficiosTab tabOficios;

	/** Constructor para inicializar el wizard **/
	public SolicitudIntegracionNngIdaEspecificaBean() {
		// Pasamos el id del p:messages del Wizard para mostrar
		// los errores al pasar de un tab a otro.
		setWizardMessagesId(MSG_ID);

		// Iniciamos el tipo de solicitud bloque.
		SolicitudIntegracionCIR soli = new SolicitudIntegracionCIR();
		ClasificacionArchivistica clasif = new ClasificacionArchivistica();
		clasif.setId(ClasificacionArchivistica.INTEGRACION_CIR_IDO);
		soli.setClasificacionArchivistica(clasif);

		CatalogoTipoCodigo tipoCodigo = new CatalogoTipoCodigo();
		tipoCodigo.setId(new BigDecimal(CatalogoTipoCodigo.IDA_ID));
		tipoCodigo.setTipoCodigo(CatalogoTipoCodigo.IDA_STR);
		soli.setIdTipoCodigo(tipoCodigo);

		setSolicitud(soli);
	}

	/** Inicializa el Bean y la lista de pasos del Wizard. */
	@PostConstruct
	public void init() {
		try {
			// Importante: Cada tab del Wizard ha de ser agregado
			// en la lista 'pasosWizzard' en el mismo orden en el
			// que se agregan los tab en el xhtml.
			logger.debug("Entra al init de solicitud de asignación bloque");
			// Pestaña 'Generales'
			tabGenerales = new GeneralesRedistNNGEspecificaTab(this, nngFacade);
			tabGenerales.setId("Cambio de IDO Solicitudes NNG - TabGenerales");
			getPasosWizard().add(tabGenerales);

			// Pestaña 'Redistribucion'
			tabRedistribucion = new RedistNNGEspecificaTab(this, nngFacade);
			tabRedistribucion.setId("Cambio de IDO Solicitudes NNG - TabRedistribucion");
			getPasosWizard().add(tabRedistribucion);

			// Pestaña 'Oficios'
			tabOficios = new GeneracionOficiosTab(this, oficiosFacade);
			tabOficios.setId("Cambio de IDO Solicitudes NNG - TabOficios");
			getPasosWizard().add(tabOficios);

			tabRedistribucion.setRegistroPorPagina(
					PaginatorUtil.getRegistrosPorPagina(nngFacade, Parametro.REGISTROS_POR_PAGINA_BACK_WIZ));

		} catch (Exception e) {
			throw new ApplicationException();
		}
	}

	@Override
	public void resetTabs() {

		// Deberíamos poder actualizar el Wizard directamente en JSF sin tener que
		// traernos
		// directamente el componente, pero el Binding no funciona al ser diferentes
		// vistas (dejan
		// de funcionar los callbacks).

		// El siguiente código resetea el Wizard asociado al xhtml asociado a su vez al
		// Bean para
		// que se abra siempre la primera pestaña.

		// Restablecemos el Wizard en la primera pestaña
		org.primefaces.component.wizard.Wizard jsfWizard;
		jsfWizard = (org.primefaces.component.wizard.Wizard) FacesContext.getCurrentInstance().getViewRoot()
				.findComponent("FORM_SolicitudIntegracionEspecificaNNG:WIZ_SolicitudIntegracion");
		if (jsfWizard != null) {
			jsfWizard.setStep("tab_general_integracion");
			this.resetNumPaso();
		}

		// Limpiamos la variables de cada tab
		super.resetTabs();

		// Generamos una nueva solicitud por si se se quiere crear una nueva
		SolicitudIntegracionCIR soli = new SolicitudIntegracionCIR();
		ClasificacionArchivistica clasif = new ClasificacionArchivistica();
		clasif.setId(ClasificacionArchivistica.INTEGRACION_CIR_IDO);
		soli.setClasificacionArchivistica(clasif);

		CatalogoTipoCodigo tipoCodigo = new CatalogoTipoCodigo();
		tipoCodigo.setId(new BigDecimal(CatalogoTipoCodigo.IDA_ID));
		tipoCodigo.setTipoCodigo(CatalogoTipoCodigo.IDA_STR);
		soli.setIdTipoCodigo(tipoCodigo);

		setSolicitud(soli);

		tabGenerales.actualizaCampos();
		tabGenerales.setTabHabilitado(true);

	}

	/**
	 * Carga la solicitud de asignación.
	 * 
	 * @param pSolicitud solicitud
	 */
	public void cargarSolicitud(SolicitudIntegracionCIR pSolicitud) {
		try {
			logger.debug("paso 1");
			// Cargamos las dependencias Lazy (Asignaciones Solicitadas, Aplicadas y
			// Oficios)
			SolicitudIntegracionCIR solicitudLoaded = nngFacade.getSolicitudCambioIdoBloqueEagerLoad(pSolicitud);

			logger.debug("paso 2.- cargó las solicitudes");
			// Asociamos la solicitud cargada en al Wizard
			this.setSolicitud(solicitudLoaded);
			logger.debug("paso 3.- se asoció la solicitud al wizard");
			// Actualizamos los campos de tabGenerales por ser el primer tab que aparece. El
			// resto
			// de tabs se actualizarán al pulsar 'siguiente', el Wizard se encarga de
			// invocar al
			// método 'actualizaCampos' de cada tab.
			tabGenerales.actualizaCampos();

			logger.debug("Paso 4 se actualizaron los campos del tab generales");
			// Acciones en función del estado de la solicitud
			if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {

				tabGenerales.setTabHabilitado(true);
				tabRedistribucion.setTabHabilitado(true);
				tabOficios.setTabHabilitado(true);

			} else if (solicitudLoaded.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {

				// La solicitud ya está terminada, solamente se permiten editar los oficios.
				tabGenerales.setTabHabilitado(false);
				tabRedistribucion.setTabHabilitado(false);
				tabOficios.setTabHabilitado(true);

			} else {

				// La solicitud está cancelada, no se permite hacer nada con ella.
				tabGenerales.setTabHabilitado(false);
				tabRedistribucion.setTabHabilitado(false);
				tabOficios.setTabHabilitado(false);

			}

		} catch (Exception e) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
			e.printStackTrace();
		}

	}
	// GETTERS & SETTERS

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return nngFacade
	 */
	public INumeracionNoGeograficaFacade getNngFacade() {
		return nngFacade;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param nngFacade the nngFacade to set
	 */
	public void setNngFacade(INumeracionNoGeograficaFacade nngFacade) {
		this.nngFacade = nngFacade;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return oficiosFacade
	 */
	public IOficiosFacade getOficiosFacade() {
		return oficiosFacade;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param oficiosFacade the oficiosFacade to set
	 */
	public void setOficiosFacade(IOficiosFacade oficiosFacade) {
		this.oficiosFacade = oficiosFacade;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return claveServicioBean
	 */
	public EdicionClaveServicioBean getClaveServicioBean() {
		return claveServicioBean;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param claveServicioBean the claveServicioBean to set
	 */
	public void setClaveServicioBean(EdicionClaveServicioBean claveServicioBean) {
		this.claveServicioBean = claveServicioBean;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tabGenerales
	 */
	public GeneralesRedistNNGEspecificaTab getTabGenerales() {
		return tabGenerales;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tabGenerales the tabGenerales to set
	 */
	public void setTabGenerales(GeneralesRedistNNGEspecificaTab tabGenerales) {
		this.tabGenerales = tabGenerales;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tabRedistribucion
	 */
	public RedistNNGEspecificaTab getTabRedistribucion() {
		return tabRedistribucion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tabRedistribucion the tabRedistribucion to set
	 */
	public void setTabRedistribucion(RedistNNGEspecificaTab tabRedistribucion) {
		this.tabRedistribucion = tabRedistribucion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tabOficios
	 */
	public GeneracionOficiosTab getTabOficios() {
		return tabOficios;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tabOficios the tabOficios to set
	 */
	public void setTabOficios(GeneracionOficiosTab tabOficios) {
		this.tabOficios = tabOficios;
	}

}
