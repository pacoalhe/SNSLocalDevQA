package mx.ift.sns.web.backend.nng.redistribucion.integracion;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;
import mx.ift.sns.modelo.solicitud.TipoNumeracionSol;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.lazymodels.SolicitudIntegraLazyModel;
import mx.ift.sns.web.backend.util.PaginatorUtil;

@ManagedBean(name = "consultarIntegracionIdoBloqueNngBean")
@ViewScoped
public class ConsultarIntegracionIdoBloqueNngBean implements Serializable {

	/**
	 * Identificador único de objeto de clase
	 */
	private static final long serialVersionUID = -3828535934860030275L;

	/** Logger de la clase . */
	private static final Logger logger = LoggerFactory.getLogger(ConsultarIntegracionIdoBloqueNngBean.class);

	/** Identificador del componente de mensajes JSF. */
	private static final String MSG_ID = "MSG_ConsultarIntegIdoBloqueNNG";

	/** Objetos de la vista **/
	private ConsultaIntegracionForm dataForm;

	/** Model de la tabla de solicitudes. */
	private SolicitudIntegraLazyModel solicitudIntegracionModel;
	
	/** Referencia al Bean de Solicitud de Asignaciones . */
	@ManagedProperty("#{solicitudIntegracionNngBloqueBean}")
	private SolicitudIntegracionNngBloqueBean solicitudIntegracionNngBean;

	/** Referencia al Bean de Generador Oficios. */
	@ManagedProperty("#{generadorOficiosBean}")
	private GeneradorOficiosBean generadorOficiosBean;

	/** Fachada de Servicio de Numeración No Geográfica. */
	@EJB(mappedName = "NumeracionNoGeograficaFacade")
	private INumeracionNoGeograficaFacade nngFacade;

	/**
	 * Constructur de clase por defrecto
	 */
	public ConsultarIntegracionIdoBloqueNngBean() {

	}

	@PostConstruct
	public void init() {

		try {
			// Inicializamos lo valores
			dataForm = new ConsultaIntegracionForm();

			// Cargamos el prefijo del numero de oficion
			dataForm.setPrefijoOficio(nngFacade.getParamByName(Parametro.PREFIJO));
			dataForm.setNumeroOficio(dataForm.getPrefijoOficio());

			// Se cargan las listas de combos
			dataForm.setListaTiposOficio(nngFacade.findAllTiposDestinatarioParaFiltros());
			dataForm.setListaClaves(nngFacade.findAllClaveServicioActivas());
			dataForm.setListaProveedores(nngFacade.findAllProveedores());
			dataForm.setListaEstados(nngFacade.findAllEstadosSolicitud());

			//valida si viene un folio
			FacesContext context = FacesContext.getCurrentInstance();
			Map<String, String> paramMap = context.getExternalContext().getRequestParameterMap();
			String folioVe = paramMap.get("foliove");

			// Inicializamos filtros
			dataForm.setFiltros(new FiltroBusquedaSolicitudes());
			if (Objects.nonNull(folioVe)){
				byte[] decodedBytes = Base64.getDecoder().decode(folioVe);
				String decodedString = new String(decodedBytes);
				dataForm.setFolioVE(decodedString);
				dataForm.getFiltros().setFolioVE(new BigDecimal(decodedString));
			}else{
				dataForm.getFiltros().setEstado(new EstadoSolicitud());
				dataForm.getFiltros().getEstado().setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
			}

			dataForm.getFiltros().setResultadosPagina(
					PaginatorUtil.getRegistrosPorPagina(nngFacade, Parametro.REGISTROS_POR_PAGINA_BACK));
			dataForm.setRegistroPorPagina(dataForm.getFiltros().getResultadosPagina());

			TipoNumeracionSol tipoNum = new TipoNumeracionSol();
			tipoNum.setIdTipoNumeracion(TipoNumeracionSol.NNGBLOQUE);
			dataForm.getFiltros().setIdTipoNumeracion(tipoNum);

			CatalogoTipoCodigo tipoCodigo = new CatalogoTipoCodigo();
			tipoCodigo.setId(new BigDecimal(CatalogoTipoCodigo.IDO_ID));
			dataForm.getFiltros().setIdTipoCodigo(tipoCodigo);
			
			solicitudIntegracionModel = new SolicitudIntegraLazyModel();
			solicitudIntegracionModel.setFiltros(dataForm.getFiltros());
			solicitudIntegracionModel.setService(nngFacade);

		} catch (Exception e) {
			logger.error("Error en el init de consulta de integración ", e);
		}
	}

	/**
	 * Limpia los datos de busqueda.
	 */
	public void limpiarBusqueda() {
		dataForm.reset();
		solicitudIntegracionModel = null;
	}

	/**
	 * Método que realiza la busqueda de solicitudes de de integración.
	 */
	public void realizarBusqueda() {

		try {
			
			// Comprobamos las fechas de inicio y final
			if ((dataForm.getFechaDesdeSolicitud() != null && dataForm.getFechaHastaSolicitud() != null)
					&& (dataForm.getFechaHastaSolicitud().before(dataForm.getFechaDesdeSolicitud()))) {
				MensajesBean.addErrorMsg(MSG_ID, "La fecha final debe ser mayor o igual a la fecha de inicio", "");
				return;
			} else if ((dataForm.getFechaDesdeRedistribucion() != null
					&& dataForm.getFechaHastaRedistribucion() != null)
					&& (dataForm.getFechaHastaRedistribucion().before(dataForm.getFechaDesdeRedistribucion()))) {
				MensajesBean.addErrorMsg(MSG_ID, "La fecha final debe ser mayor o igual a la fecha de inicio", "");
				return;
			}
			
			if (solicitudIntegracionModel == null) {
				dataForm.setFiltros(new FiltroBusquedaSolicitudes());
				solicitudIntegracionModel = new SolicitudIntegraLazyModel();
				solicitudIntegracionModel.setFiltros(dataForm.getFiltros());
				solicitudIntegracionModel.setService(nngFacade);
			}

			// Resetamos los filtros para evitar que se queden con datos de a busueda
			// anterior
			dataForm.getFiltros().clear();
			solicitudIntegracionModel.clear();

			dataForm.setEsIda(false);
			dataForm.getFiltros().setResultadosPagina(
					PaginatorUtil.getRegistrosPorPagina(nngFacade, Parametro.REGISTROS_POR_PAGINA_BACK));

			// Filtro de valor de consecutivo
			if (!StringUtils.isEmpty(dataForm.getConsecutivo())) {
				if (StringUtils.isNumeric(dataForm.getConsecutivo())) {
					if (StringUtils.length(dataForm.getConsecutivo()) <= 9) {
						dataForm.getFiltros().setConsecutivo(dataForm.getConsecutivo());
					} else {

						MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0007);
					}
				} else {
					MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0012);
				}
			}

			// Filtro de valor de folioVE
			if (dataForm.getFolioVE() != null && !dataForm.getFolioVE().equalsIgnoreCase("")) {
				dataForm.getFiltros().setFolioVE(new BigDecimal(dataForm.getFolioVE()));
			}
			if (dataForm.getTipoOficioSeleccionado() != null) {
				dataForm.getFiltros().setTipoOficio(dataForm.getTipoOficioSeleccionado());
			}
			if (dataForm.getFechaOficio() != null) {
				dataForm.getFiltros().setFechaOficio(dataForm.getFechaOficio());
			}
			// Oficio del PST Solicitante
			if (!StringUtils.isEmpty(dataForm.getNumeroOficio())
					&& !dataForm.getNumeroOficio().equals(dataForm.getPrefijoOficio())) {
				dataForm.getFiltros().setOficioPstSolicitante(dataForm.getNumeroOficio());
			}

			// El resto de parámetros si no se han seleccionado son nulos
			dataForm.getFiltros().setNumIniciofchSolicitud(dataForm.getFechaDesdeSolicitud());
			if (dataForm.getFechaDesdeSolicitud() != null && dataForm.getFechaHastaSolicitud() == null) {
				dataForm.getFiltros().setNumFinalfchSolicitud(dataForm.getFechaDesdeSolicitud());
			} else {
				dataForm.getFiltros().setNumFinalfchSolicitud(dataForm.getFechaHastaSolicitud());
			}

			if (dataForm.getProveedor() != null) {
				dataForm.getFiltros().setProveedor(dataForm.getProveedor());
			}
			if (dataForm.getEstadoSeleccionado() != null) {
				dataForm.getFiltros().setEstado(dataForm.getEstadoSeleccionado());
			}
			if (dataForm.getClaveServicio() != null) {
				dataForm.getFiltros().setClaveServicio(dataForm.getClaveServicio());
			}
			if (!StringUtils.isEmpty(dataForm.getSna())) {
				if (StringUtils.isNumeric(dataForm.getSna())) {
					dataForm.getFiltros().setSna(new BigDecimal(dataForm.getSna()));
				} else {
					MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0013);
				}
			}
			TipoNumeracionSol tipoNum = new TipoNumeracionSol();
			tipoNum.setIdTipoNumeracion(TipoNumeracionSol.NNGBLOQUE);
			dataForm.getFiltros().setIdTipoNumeracion(tipoNum);

			CatalogoTipoCodigo tipoCodigo = new CatalogoTipoCodigo();
			tipoCodigo.setId(new BigDecimal(CatalogoTipoCodigo.IDO_ID));
			dataForm.getFiltros().setIdTipoCodigo(tipoCodigo);

			PaginatorUtil.resetPaginacion("FRM_ConsultarIntegracionesNNG:TBL_SolicitudesIntegracion",
					dataForm.getFiltros().getResultadosPagina());

			
			solicitudIntegracionModel.setFiltros(dataForm.getFiltros());

		} catch (Exception e) {
			logger.error("Error al realizar la búsqueda", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Edita el registro seleccionado.
	 */
	public void detalleSolicitud() {
		if (logger.isDebugEnabled()) {
			logger.debug("{}", dataForm.getRegistroSeleccionado());
		}
		try {
			if (dataForm.getRegistroSeleccionado() != null && solicitudIntegracionNngBean != null) {
				solicitudIntegracionNngBean.cargarSolicitud(dataForm.getRegistroSeleccionado());
			}
		} catch (Exception e) {
			logger.debug("Error inesperado: ", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Método invocado al pulsar sobre el botón 'Editar' en la tabla de solicitudes.
	 * 
	 * @param pSolicitud solicitud
	 */
	public void editarSolicitud(Solicitud pSolicitud) {
		try {
			if (solicitudIntegracionNngBean != null) {

				solicitudIntegracionNngBean.cargarSolicitud((SolicitudIntegracionCIR) pSolicitud);
			}
		} catch (Exception e) {
			logger.debug("Error inesperado: ", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de
	 * solicitudes.
	 * 
	 * @param solicitud solicitud
	 */
	public void eliminarSolicitud(SolicitudIntegracionCIR solicitud) {

		if (logger.isDebugEnabled()) {
			logger.debug("{}", solicitud);
		}

		try {

			if (!nngFacade.isSolicitudWithRangos(solicitud)) {

				EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
				estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);

				solicitud.setEstadoSolicitud(estadoSolicitud);

				solicitud = nngFacade.saveSolicitudCambioIdoBloque(solicitud);

				if (dataForm.getEstadoSeleccionado() == null) {
					EstadoSolicitud estado = new EstadoSolicitud();
					estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
					dataForm.setEstadoSeleccionado(estado);
				}

			} else {
				MensajesBean.addErrorMsg(MSG_ID, "No se pueden cancelar solicitudes de asignación"
						+ " con numeraciones en estado asignada o pendiente.", "");
			}
		} catch (@SuppressWarnings("unused") RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);

		} catch (Exception e) {
			logger.debug("Error inesperado: ", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de
	 * solicitudes en consulta general.
	 * 
	 * @param solicitud solicitud
	 * @param message   id mensaje
	 */
	public void eliminarSolicitud(SolicitudIntegracionCIR solicitud, String message) {

		if (logger.isDebugEnabled()) {
			logger.debug("{}", solicitud);
		}

		try {

			if (!nngFacade.isSolicitudWithRangos(solicitud)) {

				EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
				estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);

				solicitud.setEstadoSolicitud(estadoSolicitud);

				solicitud = nngFacade.saveSolicitudCambioIdoBloque(solicitud);

				if (dataForm.getEstadoSeleccionado() == null) {
					EstadoSolicitud estado = new EstadoSolicitud();
					estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
					dataForm.setEstadoSeleccionado(estado);
				}

			} else {
				MensajesBean.addErrorMsg(message, "No se pueden cancelar solicitudes de asignación"
						+ " con numeraciones en estado asignada o pendiente.", "");
			}
		} catch (@SuppressWarnings("unused") RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(message, Errores.ERROR_0015);

		} catch (Exception e) {
			logger.debug("Error inesperado: ", e);
			MensajesBean.addErrorMsg(message, Errores.ERROR_0004);
		}
	}

	/***
	 * Método que sirve para mandar a generar un oficio desde la tabla de consulta
	 * 
	 * @author Mayra Victoria
	 * @param solicitud
	 */
	public void generaOficio(SolicitudIntegracionCIR solicitud) {
		try {
			generadorOficiosBean.limpiarOficio();
			generadorOficiosBean.setsolicitud(solicitud);
			generadorOficiosBean.cargaOficio();
		} catch (Exception e) {
			logger.debug("Error inesperado: ", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return solicitudIntegracionNngBean
	 */
	public SolicitudIntegracionNngBloqueBean getSolicitudIntegracionNngBean() {
		return solicitudIntegracionNngBean;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return generadorOficiosBean
	 */
	public GeneradorOficiosBean getGeneradorOficiosBean() {
		return generadorOficiosBean;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return nngFacade
	 */
	public INumeracionNoGeograficaFacade getNngFacade() {
		return nngFacade;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return dataForm
	 */
	public ConsultaIntegracionForm getDataForm() {
		return dataForm;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return solicitudIntegracionModel
	 */
	public SolicitudIntegraLazyModel getSolicitudIntegracionModel() {
		return solicitudIntegracionModel;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param solicitudIntegracionNngBean the solicitudIntegracionNngBean to set
	 */
	public void setSolicitudIntegracionNngBean(SolicitudIntegracionNngBloqueBean solicitudIntegracionNngBean) {
		this.solicitudIntegracionNngBean = solicitudIntegracionNngBean;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param generadorOficiosBean the generadorOficiosBean to set
	 */
	public void setGeneradorOficiosBean(GeneradorOficiosBean generadorOficiosBean) {
		this.generadorOficiosBean = generadorOficiosBean;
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
	 * Método que permite agregar el valor
	 * 
	 * @param dataForm the dataForm to set
	 */
	public void setDataForm(ConsultaIntegracionForm dataForm) {
		this.dataForm = dataForm;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param solicitudIntegracionModel the solicitudIntegracionModel to set
	 */
	public void setSolicitudIntegracionModel(SolicitudIntegraLazyModel solicitudIntegracionModel) {
		this.solicitudIntegracionModel = solicitudIntegracionModel;
	}

}
