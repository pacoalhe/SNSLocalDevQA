package mx.ift.sns.web.backend.mnc.liberacion;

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

import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.mnc.IDevolucionLiberacionFacade;
import mx.ift.sns.negocio.oficios.IOficiosFacade;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.ng.tabs.GeneracionOficiosTab;

/*
 * Bean de la solicitud de Devolución/Liberación de MNC
 * @author MAVO 
 * @version 1.0
 * @since 20 de septiembre de 2023
 */
@ManagedBean(name = "solicitudLiberacionMncBean")
@ViewScoped
public class SolicitudLiberacionMNCBean extends Wizard implements Serializable {

	/**
	 * Número serial de la clase
	 */
	private static final long serialVersionUID = -3623924912048174817L;

	private static final Logger log = LoggerFactory.getLogger(SolicitudLiberacionMNCBean.class);
	/** Id del campo de mensajes. */
	private static final String MSG_ID = "MSG_Wizard_SolicitudLiberacionMnc";

	/** Fachada de Numeración No Geográfica. */
	@EJB(mappedName = "DevolucionLiberacionFacade")
	private IDevolucionLiberacionFacade liberacionFacade;

	/** Fachada de oficios. */
	@EJB(mappedName = "OficiosFacade")
	private IOficiosFacade oficiosFacade;

	/** Pestaña Datos Generales. */
	private GeneralesLiberacionMncTab tabGenerales;

	/** Pestaña de Analisis. */
	private DevolucionLiberacionTab tabDevolucion;

	/** Tab/Pestaña de selección de liberación de registros provenientes de VE. */
	private DevolucionLiberacionVETab tabDevolucionVE;

	/** Pestaña de oficios. */
	private GeneracionOficiosTab tabOficios;

	/** Indica si es una solicitud que proviene de la ventanilla */
	/**
	 * NOTA: si viene de ventanilla se pinta el tabLiberacionVE sino el
	 * tabLiberacion
	 */
	private boolean ventanillaFuncionalidadActiva;

	/*
	 * Constructor que inicializa el Wizard
	 */
	public SolicitudLiberacionMNCBean() {
		// Pasamos el id del p:messages del Wizard para mostrar
		// los errores al pasar de un tab a otro.
		setWizardMessagesId(MSG_ID);

		// Iniciamos el tipo de solicitud .
		SolicitudLiberacionMnc soli = new SolicitudLiberacionMnc();
		this.setSolicitud(soli);

	}

	/**
	 * Inicializa el Bean y la lista de pasos del Wizard.
	 *//*
		 * @PostConstruct public void init() { try { // Importante: Cada tab del Wizard
		 * ha de ser agregado // en la lista 'pasosWizzard' en el mismo orden en el //
		 * que se agregan los tab en el xhtml List<TabWizard> nuevo = new
		 * ArrayList<TabWizard>(); this.setPasosWizard(nuevo);
		 * 
		 * // Pestaña 'Generales' tabGenerales = new GeneralesLiberacionMncTab(this,
		 * liberacionFacade);
		 * tabGenerales.setId("Devolucion /Liberacion de Solicitudes MNC - TabGenerales"
		 * ); getPasosWizard().add(tabGenerales);
		 * 
		 * // Pestaña 'Analisis' if (!this.ventanillaFuncionalidadActiva) { // Pestaña
		 * 'Liberación' tabDevolucion = new DevolucionLiberacionTab(this,
		 * liberacionFacade);
		 * tabDevolucion.setId("Liberación Solicitudes MNC - TabLiberacion");
		 * this.getPasosWizard().add(tabDevolucion); } else { // Pestaña 'Liberación'
		 * para solicitudes VE tabDevolucionVE = new DevolucionLiberacionVETab(this,
		 * liberacionFacade);
		 * tabDevolucionVE.setId("Liberación Solicitudes MNC VE - TabLiberacionVE");
		 * this.getPasosWizard().add(tabDevolucionVE); }
		 * 
		 * // Pestaña 'Oficios' tabOficios = new GeneracionOficiosTab(this,
		 * oficiosFacade);
		 * tabOficios.setId("Devolucion /Liberacion de Solicitudes MNC - TabOficios");
		 * getPasosWizard().add(tabOficios);
		 * 
		 * //Se cargan los datos
		 * tabDevolucion.setRegistroPorPagina(PaginatorUtil.getRegistrosPorPagina(
		 * liberacionFacade,Parametro.REGISTROS_POR_PAGINA_BACK_WIZ));
		 * tabDevolucion.setRegistroPorPagina(PaginatorUtil.getRegistrosPorPagina(
		 * liberacionFacade,Parametro.REGISTROS_POR_PAGINA_BACK_WIZ));
		 * 
		 * tabDevolucion.setTabHabilitado(true);
		 * log.debug("SE CONSTRUYERON LAS PESTAÑAS");
		 * 
		 * } catch (Exception e) { throw new ApplicationException(); } }
		 */

	/**
	 * Método invocado al pulsar sobre el botón de 'Nueva Liberación'.
	 * 
	 * @throws Exception
	 */
	public void nuevaSolicitud() throws Exception {

		// Configuramos los pasos a seguir del wizard
		this.inicializaPasosWizard();

		try {
			// Iniciamos el tipo de solicitud específico.
			// Clasificacion Archivistica
			ClasificacionArchivistica clasArch = new ClasificacionArchivistica();
			clasArch.setId(new BigDecimal(26));

			SolicitudLiberacionMnc solicitud = new SolicitudLiberacionMnc();
			solicitud.setClasificacionArchivistica(clasArch);

			this.setSolicitud(solicitud);

			// Actualizamos los campos de tabGenerales por ser el primer tab que aparece. El
			// resto
			// de tabs se actualizarán al pulsar 'siguiente', el Wizard se encarga de
			// invocar al
			// método 'actualizaCampos' de cada tab. Lo mismo ocurre con el método
			// 'cargaValoresIniciales'
			if (!tabGenerales.isIniciado()) {
				tabGenerales.cargaValoresIniciales();
				tabGenerales.setIniciado(true);
			}
			tabGenerales.setTabHabilitado(true);
			tabDevolucion.setTabHabilitado(true);
			tabOficios.setTabHabilitado(true);
			tabGenerales.actualizaCampos();
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Inicializa el Bean y la lista de pasos del Wizard.
	 * 
	 * @throws Exception En caso de error
	 */
	public void inicializaPasosWizard() throws Exception {
		// Importante: Cada tab del Wizard ha de ser agregado
		// en la lista 'pasosWizzard' en el mismo orden en el
		// que se agregan los tab en el xhtml.

		// Limpiamos el orden siempre que entre porque se actualiza dependiendo del tipo
		// (ve o normal)
		log.debug("Entra a inicializar los pasos del wiz");
		List<TabWizard> nuevo = new ArrayList<TabWizard>();
		this.setPasosWizard(nuevo);

		// Pestaña 'Generales'
		tabGenerales = new GeneralesLiberacionMncTab(this, liberacionFacade);
		tabGenerales.setId("Liberación Solicitudes NNG - TabGenerales");
		this.getPasosWizard().add(tabGenerales);
		log.debug("agregó generales");

		// Pestaña 'Liberación'
		log.debug("ventanillaFuncionalidadActiva:::::::::"+ventanillaFuncionalidadActiva);
		if (!this.ventanillaFuncionalidadActiva) {
			// Pestaña 'Liberación'
			tabDevolucion = new DevolucionLiberacionTab(this, liberacionFacade);
			tabDevolucion.setId("Liberación Solicitudes MNC - TabLiberacion");
			this.getPasosWizard().add(tabDevolucion);
			log.debug("agregó dev Vsns");
		} else {
			// Pestaña 'Liberación' para solicitudes VE
			tabDevolucionVE = new DevolucionLiberacionVETab(this, liberacionFacade);
			tabDevolucionVE.setId("Liberación Solicitudes MNC VE - TabLiberacionVE");
			this.getPasosWizard().add(tabDevolucionVE);
			log.debug("agregó dev VE");
		}

		// Tab de Generación de Oficios
		tabOficios = new GeneracionOficiosTab(this, oficiosFacade);
		tabOficios.setId("Liberación Solicitudes NNG - TabOficios");
		this.getPasosWizard().add(tabOficios);
		log.debug("agregó oficios");
	}

	@Override
	public void resetTabs() {
		// El siguiente código resetea el Wizard asociado al xhtml asociado a su vez al
		// Bean para
		// que se abra siempre la primera pestaña.

		// Restablecemos el Wizard en la primera pestaña
		org.primefaces.component.wizard.Wizard jsfWizard;
		jsfWizard = (org.primefaces.component.wizard.Wizard) FacesContext.getCurrentInstance().getViewRoot()
				.findComponent("FORM_SolicitudLiberacionMnc:WIZ_SolicitudLiberacionMnc");
		if (jsfWizard != null) {
			jsfWizard.setStep("tab_general_liberacion");
			this.resetNumPaso();
		}

		// Limpiamos la variables de cada tab
		super.resetTabs();

		// seteamos la clasificación archivistica para que se quede por default y el
		// usuario no tenga que seleccionarla
		SolicitudLiberacionMnc soli = new SolicitudLiberacionMnc();
		ClasificacionArchivistica clasif = new ClasificacionArchivistica();
		clasif.setId(new BigDecimal(26));
		soli.setClasificacionArchivistica(clasif);
		this.setSolicitud(soli);

		tabGenerales.actualizaCampos();
		tabGenerales.setTabHabilitado(true);
	}

	/**
	 * Método que carga los datos de la solicitud y habilita los tabs del wizard
	 */
	public void cargarSolicitud(SolicitudLiberacionMnc solicitud) {
		log.debug("ENTRA A CARGAR LA SOLICITUD DE LIBERACIÓN ");
		try {
			// Cargamos las dependencias Lazy (Asignaciones Solicitadas, Aplicadas y
			// Oficios)

			// Vemos si es una solicitud de ventanilla o una normal que se captura manual
			this.ventanillaFuncionalidadActiva = (solicitud.getIdTramiteControl() != null
					&& solicitud.getIdTramiteControl().compareTo(BigDecimal.ZERO) > 0);

			// Asociamos la solicitud cargada en al Wizard
			this.inicializaPasosWizard();
			
			// Asociamos la solicitud cargada en al Wizard
	        this.setSolicitud(solicitud);

	        // Actualizamos los campos de tabGenerales por ser el primer tab que aparece.
	        if (!tabGenerales.isIniciado()) {
	        	tabGenerales.cargaValoresIniciales();
	        	tabGenerales.setIniciado(true);
	        }
			tabGenerales.actualizaCampos();

			// Acciones en función del estado de la solicitud
			if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {

				tabGenerales.setTabHabilitado(true);
				if (!this.ventanillaFuncionalidadActiva) {
					log.debug("CARGA TAB SNS");
					tabDevolucion.setTabHabilitado(true);
				} else {
					log.debug("CARGA TAB VE");
					tabDevolucionVE.setTabHabilitado(true);
				}
				tabOficios.setTabHabilitado(true);

			} else if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {

				// La solicitud ya está terminada, solamente se permiten editar los oficios.
				tabGenerales.setTabHabilitado(false);
				if (!this.ventanillaFuncionalidadActiva) {
					log.debug("CARGA TAB SNS");
					tabDevolucion.setTabHabilitado(true);
				} else {
					log.debug("CARGA TAB VE");
					tabDevolucionVE.setTabHabilitado(true);
				}
				tabOficios.setTabHabilitado(true);

			} else {
				// La solicitud está cancelada, no se permite hacer nada con ella.
				tabGenerales.setTabHabilitado(false);
				if (!this.ventanillaFuncionalidadActiva) {
					tabDevolucion.setTabHabilitado(true);
				} else {
					tabDevolucionVE.setTabHabilitado(true);
				}
				tabOficios.setTabHabilitado(false);

			}
		} catch (Exception e) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
			log.error("Error al cargar ala solicitud " + e);
		}
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tabGenerales
	 */
	public GeneralesLiberacionMncTab getTabGenerales() {
		return tabGenerales;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tabGenerales the tabGenerales to set
	 */
	public void setTabGenerales(GeneralesLiberacionMncTab tabGenerales) {
		this.tabGenerales = tabGenerales;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tabDevolucion
	 */
	public DevolucionLiberacionTab getTabDevolucion() {
		return tabDevolucion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tabDevolucion the tabDevolucion to set
	 */
	public void setTabDevolucion(DevolucionLiberacionTab tabDevolucion) {
		this.tabDevolucion = tabDevolucion;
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

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return ventanillaFuncionalidadActiva
	 */
	public boolean isVentanillaFuncionalidadActiva() {
		return ventanillaFuncionalidadActiva;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param ventanillaFuncionalidadActiva the ventanillaFuncionalidadActiva to set
	 */
	public void setVentanillaFuncionalidadActiva(boolean ventanillaFuncionalidadActiva) {
		this.ventanillaFuncionalidadActiva = ventanillaFuncionalidadActiva;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tabDevolucionVE
	 */
	public DevolucionLiberacionVETab getTabDevolucionVE() {
		return tabDevolucionVE;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tabDevolucionVE the tabDevolucionVE to set
	 */
	public void setTabDevolucionVE(DevolucionLiberacionVETab tabDevolucionVE) {
		this.tabDevolucionVE = tabDevolucionVE;
	}

}
