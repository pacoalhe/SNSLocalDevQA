package mx.ift.sns.web.backend.nng.redistribucion.integracion;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.primefaces.component.datatable.DataTable;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.ToggleSelectEvent;
import org.primefaces.event.UnselectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.filtros.FiltroBusquedaRangos;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSeries;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.EstatusIntegracionNngCIR;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.TipoIntegracionCIR;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.lazymodels.IntegracionSolicitadasNngLazyModel;
import mx.ift.sns.web.backend.lazymodels.RangoNngIntegracionLazyModel;
import mx.ift.sns.web.backend.lazymodels.multiseleccion.MultiSelectionOnLazyModelManager;
import mx.ift.sns.web.backend.nng.asignacion.DetalleSerieAnalisisNng;
import mx.ift.sns.web.backend.util.FraccionesDeRangos;

/**
 * Clase que implementa la funcionalidad y el manejo de la pestaña de Cambio de
 * Ido para el wizard de las solicitudes de integración CIR
 * 
 * @author MAVO
 * @since 20 de Diciembre de 2023
 * @version 1.0
 *
 */
public class RedistNNGBloqueTab extends TabWizard {

	/**
	 * Identificador único de objeto de clase
	 */
	private static final long serialVersionUID = 3732655637071849239L;

	/** Logger de la clase. */
	private static final Logger logger = LoggerFactory.getLogger(RedistNNGBloqueTab.class);

	/** Identificador del componente de mensajes JSF. */
	private static final String MSG_ID = "MSG_integracion_ido";

	/** Objetos de la vista de cambio de IDO **/
	private CambioCodigoForm dataForm;

	/** Lista de claves de servicio. */
	private List<ClaveServicio> listaClavesServicio;

	/** Lista de IDOs **/
	private List<CatalogoCodigosPst> listaIDOs;

	/** Lista de actual de rangos **/
	private RangoNngIntegracionLazyModel listaRangosActuales;

	/** Lista de integraciones solicitadas **/
	private IntegracionSolicitadasNngLazyModel listaIntegracionesSolicitadas;

	/** Lista de rangos por fraccionar **/
	private List<RangoSerieNng> listaFraccionamiento;

	/** Lista de rangos ya fraccionados sin el multiselect **/
	private List<RangoSerieNng> listaRangoFraccionados;

	/** Model tabla de la lista de rangos ya fraccionados con el multiselect */
	private DetalleRangosFraccionadosNngLazyModel rangosFraccionados;

	/** rango fraccionado seleccionado del multiselect. */
	private MultiSelectionOnLazyModelManager<RangoSerieNng> selectedRangoFraccionado;

	/** Model tabla series ocupadas. */
	private RangoNngIntegracionLazyModel rangosPorCambiarModel;

	/** Solicitud que viene del tab anterior **/
	private SolicitudIntegracionCIR solicitud;

	/** Filtros para buscar **/
	private FiltroBusquedaRangos filtros;

	/**
	 * Se encarga de guardar el número de registros por página al cargar la misma.
	 **/
	private int registroPorPagina;

	/** Facade de servicios. */
	private INumeracionNoGeograficaFacade nngFacade;

	/** Facade de servicios. */
	private FraccionesDeRangos fracciones;

	public RedistNNGBloqueTab(Wizard pWizard, INumeracionNoGeograficaFacade facade) {

		// Asociamos el Wizard padre a la pestaña que reprsenta este Tab
		setWizard(pWizard);
		setIdMensajes(MSG_ID);

		// Asociamos la solicitud que usaremos en todo el Wizard
		solicitud = (SolicitudIntegracionCIR) getWizard().getSolicitud();
		logger.debug("CONSTRUYE EL TAB DE CAMBIO DE BLOQUE " + solicitud.getIdTipoCodigo());
		// Asociamos el Servicio
		nngFacade = facade;

	}

	/**
	 * Método que permite inicializar valores de la vista como listas y formulario
	 * Para aquellas solicitudes que vienen de ventanilla se cargan las
	 * integraciones solicitadas generadas al cargar el archivo al sistema se cargan
	 * los rangos que se van a afectar y se simula como quedarían
	 */
	public void init() {
		// Inicializar formulario
		dataForm = new CambioCodigoForm();
		dataForm.setFraccionamiento(false);
		dataForm.setEstaEditando(false);

		// Inicializamos listas
		listaClavesServicio = nngFacade.findAllClaveServicioActivas();
		isSolicitudDevantanilla();
		eligeTipoModulo();
		dataForm.setImplementacionInmediata(true);
		habilitaDeshabilitaBotones(2);
		habilitaDeshabilitaBotones(4);
		limpiarBusqueda();
	}

	/**
	 * Método que permite habilitar o deshabilitar botones de la pantalla
	 * dependiendo del momento 1.- deshabilita todos 2.- habilita buscar y
	 * deshabilita el resto 3.- habilita agregar 4.- habilita guaradar 5.-
	 * deshabilita guardar 6.- habilita y deshabilita guardar edición
	 * 
	 * @param momento
	 */
	private void habilitaDeshabilitaBotones(int momento) {
		switch (momento) {
		case 1:
			dataForm.setBotonBscar(false);
			dataForm.setBotonLimpiar(false);
			dataForm.setBotonAgregar(false);
			dataForm.setBotonGuardar(false);
			dataForm.setBotonEditar(false);
			dataForm.setBotonAplicar(false);
			break;
		case 2:
			dataForm.setBotonBscar(true);
			dataForm.setBotonLimpiar(true);
			dataForm.setBotonAgregar(false);
			dataForm.setBotonGuardar(false);
			dataForm.setBotonEditar(false);
			dataForm.setBotonAplicar(false);
			break;
		case 3:
			if (dataForm.getSelectedRangosPorCambiar() != null) {
				dataForm.setBotonAgregar(true);
			} else {
				dataForm.setBotonAgregar(false);
			}
			break;
		case 4:
			if (listaIntegracionesSolicitadas.getRowCount() != 0) {
				dataForm.setBotonGuardar(true);
				dataForm.setBotonAplicar(true);
			} else {
				dataForm.setBotonGuardar(false);
				dataForm.setBotonAplicar(false);
			}
		case 5:
			dataForm.setBotonGuardar(false);
			break;
		case 6:
			if (dataForm.isEstaEditando())
				dataForm.setBotonEditar(true);
			else
				dataForm.setBotonEditar(false);
			break;
		case 7:
			if (solicitud.getIntegracionesSolicitadas().size() != 0) {
				dataForm.setBotonGuardar(true);
				dataForm.setBotonAplicar(true);
			} else {
				dataForm.setBotonGuardar(false);
				dataForm.setBotonAplicar(false);
			}
			break;

		default:
			break;
		}
	}

	/**
	 * Método que permite conocer si la solicitud a cargar viene de ventanilla o es
	 * manual
	 */
	private void isSolicitudDevantanilla() {
		if (solicitud.getIdTramiteControl() == null || solicitud.getIdTramiteControl().intValue() == 0) {
			dataForm.setEsVentanilla(false);
		} else {
			dataForm.setEsVentanilla(true);
		}
	}

	/**
	 * Método que permite conocer las integraciones solicitadas que estén
	 * relacionadas a la solicitud seleccionada
	 */
	private void cargaIntegracionesSolicitadas() {
		listaIntegracionesSolicitadas = new IntegracionSolicitadasNngLazyModel();
		filtros.setIdSolicitud(solicitud.getId());
		listaIntegracionesSolicitadas.setFiltros(filtros);
		listaIntegracionesSolicitadas.setNngFacade(nngFacade);
		habilitaDeshabilitaBotones(7);
	}

	/**
	 * Método que permite conocer los rangos registrados que se afectarán y permite
	 * saber como quedarían
	 */
	private void cargaRangosActuales(boolean integracionesDeSolicitud) {
		try {
			listaRangosActuales = new RangoNngIntegracionLazyModel();
			listaRangosActuales.clear();
			listaRangosActuales.setTipoConsulta(4);
			if (integracionesDeSolicitud && !solicitud.getIntegracionesSolicitadas().isEmpty()) {
				listaRangosActuales.setIntegracionesSolicitadas(solicitud.getIntegracionesSolicitadas());
			} else if (integracionesDeSolicitud) {
				listaRangosActuales.setIntegracionesSolicitadas(listaIntegracionesSolicitadas.getDataSource());
			} else {
				listaRangosActuales.setIntegracionesSolicitadas(solicitud.getIntegracionesSolicitadas());
			}

			listaRangosActuales.setFiltros(filtros);
			listaRangosActuales.setNngFacade(nngFacade);

		} catch (Exception e) {
			logger.error("Error al traer los rangos afectados", e);
			MensajesBean.addErrorMsg(MSG_ID,
					"Error al cargar la lista de datos de rangos con base en una integración solicitada");
		}
	}

	/**
	 * Método invocado al presionar cambiar la selección del combo de IDO
	 */
	public void cambiaIdoResumenes() {

		dataForm.setYaGuardado(false);
		try {
			logger.debug("....CAMBIO EL IDO DEL COMBO:" + dataForm.getIdoSelected().getCodigo());
			if (!dataForm.isEstaEditando() || dataForm.isEsVentanilla()) {
				logger.debug("Va a cambiar los datos de la tabla de integraciones");
				// Obtiene la lista de integraciones
				// for (IntegracionCIRSolicitadosNng integracion :
				// listaIntegracionesSolicitadas.getDataSource()) {
				// integracion.setIdCodigoNuevo(dataForm.getIdoSelected());
				// nngFacade.saveIntegracionSolicitada(integracion);
				// }
			} else {
				logger.debug("Va a cambiar los datos unicamente de un campo");
			}
			cargaIntegracionesSolicitadas();
			habilitaDeshabilitaBotones(4);
		} catch (Exception e) {
			logger.error("Error al cambio de IDO", e);
			MensajesBean.addErrorMsg(MSG_ID, "Error al cambiar la selección del combo de IDO");
		}
	}

	/**
	 * Método que permite inicializar los valores de la tabla rangos series
	 * 
	 */
	private void inicializaTablaRangosSeries() {
		rangosPorCambiarModel = new RangoNngIntegracionLazyModel();
		rangosPorCambiarModel.setTipoConsulta(1);
		rangosPorCambiarModel.setFiltros(filtros);
		rangosPorCambiarModel.setNngFacade(nngFacade);
	}

	/**
	 * Método que permite inicializar los valores al entrar a la pestaña Asociamos
	 * la solicitud que usaremos en todo el Wizard Inicializar formulario
	 * Inicializamos listas Validamos si es una solicitud de ventanilla si es de
	 * ventanilla carga filtros e integraciones actualmente ligadas a la solicitud
	 * si tiene integraciones se carga la lista de idos carga los datos de consulta
	 */
	@Override
	public void actualizaCampos() {
		try {

			solicitud = (SolicitudIntegracionCIR) getWizard().getSolicitud();

			dataForm = new CambioCodigoForm();

			listaClavesServicio = nngFacade.findAllClaveServicioActivas();
			dataForm.setFraccionamiento(false);
			dataForm.setEstaEditando(false);
			dataForm.setImplementacionInmediata(true);
			isSolicitudDevantanilla();
			eligeTipoModulo();
			if (dataForm.isEsVentanilla() || (solicitud.getIntegracionesSolicitadas().size() != 0)) {
				generafiltros();
				cargaIntegracionesSolicitadas();
				if (listaIntegracionesSolicitadas.getDataSource().size() != 0) {
					// Obtiene el ido de la primer integración
					CatalogoCodigosPst codigoActual = nngFacade.getCodigoById(
							listaIntegracionesSolicitadas.getDataSource().get(0).getIdCodigoNuevo().getId());
					if (codigoActual == null) {
						MensajesBean.addErrorMsg(MSG_ID, "Error al obtener el IDO de la 1er integración");
					} else {
						if (!dataForm.isEsIda()) {
							cargaIdos(codigoActual);
						} else {
							cargaIdas(codigoActual);
						}
						cargaRangosActuales(true);
						cargaDatosConsulta();
					}
				} else if (solicitud.getIntegracionesSolicitadas().size() != 0) {
					CatalogoCodigosPst codigoActual = nngFacade
							.getCodigoById(solicitud.getIntegracionesSolicitadas().get(0).getIdCodigoNuevo().getId());
					if (codigoActual == null) {
						MensajesBean.addErrorMsg(MSG_ID, "Error al obtener el IDO de la 1er integración");
					} else {
						if (!dataForm.isEsIda()) {
							cargaIdos(codigoActual);
						} else {
							cargaIdas(codigoActual);
						}
						cargaRangosActuales(false);
						cargaDatosConsulta();
					}
				}
			}
			habilitaDeshabilitaBotones(7);
		} catch (Exception e) {
			logger.error("error al actualizar campos", e);
			MensajesBean.addErrorMsg(MSG_ID, "Error actualizar los campos de la pantalla de redistribución");
		}
	}

	/**
	 * Método que permite conocer si el módulo a trabajar es IDO o IDA
	 */
	private void eligeTipoModulo() {
		String tipoProveedor = solicitud.getProveedorSolicitante().getTipoProveedor().getCdg();
		if (tipoProveedor.equalsIgnoreCase(TipoProveedor.COMERCIALIZADORA)) {
			dataForm.setEsIda(true);
			listaIDOs = nngFacade.getListaIdasAgrupada(solicitud.getProveedorSolicitante());
		} else {
			dataForm.setEsIda(false);
			listaIDOs = nngFacade.getListaIdosAgrupada(solicitud.getProveedorSolicitante());
		}
	}

	/**
	 * Método que permite obtener los datos de la búsqueda
	 * 
	 * Llena los datos de búsqueda de la primer integración encontrada Llena los
	 * datos de la tabla series o rangos
	 */
	private void cargaDatosConsulta() {
		try {
			if (!solicitud.getIntegracionesSolicitadas().isEmpty()) {
				for (ClaveServicio clve : listaClavesServicio) {
					if (clve.getCodigo()
							.compareTo(solicitud.getIntegracionesSolicitadas().get(0).getClaveServicio()) == 0) {
						dataForm.setClaveSeleccionada(clve);
						break;
					}
				}
				dataForm.setSna(solicitud.getIntegracionesSolicitadas().get(0).getSna().toString());
				dataForm.setNumFinalF(solicitud.getIntegracionesSolicitadas().get(0).getFinRango());
				dataForm.setNumeroInicial(solicitud.getIntegracionesSolicitadas().get(0).getInicioRango());
				realizarBusqueda();
				dataForm.setYaGuardado(true);
			}
		} catch (Exception e) {
			logger.error("Error en el método cargaDatosConsulta", e);
			MensajesBean.addErrorMsg(MSG_ID, "Error al cargar los datos de consulta");
		}
	}

	/**
	 * Método que se ejecuta al presionar el botón buscar de la pestaña de cambio de
	 * IDO que realiza la búsqueda de rango con base en los parámetros ingresados en
	 * la pantalla
	 */
	public void realizarBusqueda() {
		generafiltros();
		if (rangosPorCambiarModel == null) {
			inicializaTablaRangosSeries();
		} else {
			rangosPorCambiarModel.setTipoConsulta(1);
			rangosPorCambiarModel.setFiltros(filtros);
			rangosPorCambiarModel.setNngFacade(nngFacade);
		}

	}

	/**
	 * Método que llena el objeto de filtros para poder realizar la consulta de
	 * rangos
	 * 
	 * Para agregar el campo de búsqueda al filtro, valida cada uno vs nulo y lo
	 * agrega Posteriormente Agrega filtros de PST solicitante
	 */
	private void generafiltros() {
		filtros = new FiltroBusquedaRangos();
		if (dataForm.getClaveSeleccionada() != null) {
			filtros.setClaveServicio(dataForm.getClaveSeleccionada().getCodigo());
		}
		if (dataForm.getSna() != null && !dataForm.getSna().isEmpty()) {
			filtros.setIdSna(new BigDecimal(dataForm.getSna()));
		}
		if (dataForm.getNumeroInicial() != null && !dataForm.getNumeroInicial().isEmpty()) {
			filtros.setNumInicio(dataForm.getNumeroInicial());
		}
		if (dataForm.getNumeroFinal() != null && !dataForm.getNumeroFinal().isEmpty()) {
			filtros.setNumFinal(dataForm.getNumeroFinal());
		}

		EstadoRango estatusRango = new EstadoRango();
		estatusRango.setCodigo(EstadoRango.ASIGNADO);
		filtros.setEstatusRango(estatusRango);
		filtros.setBloque(true);
		filtros.setAsignatario(solicitud.getProveedorSolicitante());

	}

	/**
	 * Método que se ejecuta al presionar el botón "Limpiar"
	 */
	public void limpiarBusqueda() {
		dataForm.resetSearch();
		rangosPorCambiarModel = new RangoNngIntegracionLazyModel();
		rangosPorCambiarModel.setFiltros(null);
		listaRangoFraccionados = new ArrayList<RangoSerieNng>();
		listaIntegracionesSolicitadas = new IntegracionSolicitadasNngLazyModel();
		listaFraccionamiento = new ArrayList<RangoSerieNng>();
		listaIDOs = new ArrayList<CatalogoCodigosPst>();
		dataForm.resetValues();
		isSolicitudDevantanilla();
		eligeTipoModulo();
		dataForm.setEstaEditando(false);
	}

	/**
	 * Método que se ejecuta al seleccionar una fila de la tabla "Rangos y Series"
	 */
	public void selectRangoPorCambiar() {
		try {
			if (dataForm.getSelectedRangosPorCambiar() != null) {
				if (!dataForm.isEsIda()) {
					this.cargaIdos(dataForm.getSelectedRangosPorCambiar().getRango().getIdCodigo());
				} else {
					this.cargaIdas(dataForm.getSelectedRangosPorCambiar().getRango().getIdCodigo());
				}
				habilitaDeshabilitaBotones(3);
			} else {
				MensajesBean.addErrorMsg(MSG_ID, "Debe seleccionar un rango");
			}
		} catch (Exception e) {
			logger.error(
					"Error al cargar la lista de códigos del PST al que pertenece el rango seleccionado, método selectRangoPorCambiar del tab",
					e);
			MensajesBean.addErrorMsg(MSG_ID, "Error al seleccionar el rango.");
		}
		dataForm.setYaGuardado(false);
	}

	/**
	 * Método que carga la lista de IDOs que se va a mostrar en el combo de IDOs que
	 * el usuario esea utilizar para el cambio
	 */
	private void cargaIdos(CatalogoCodigosPst codigoRango) {
		try {
			logger.info("Obtiene la lista de Idos al que pertenece el ido del archivo");
			if (codigoRango == null) {
				MensajesBean.addErrorMsg(MSG_ID, "El rango seleccionado no tiene IDO");
			} else {
				if (dataForm.getIdoSelected() != null) {
					if (!listaIDOs.isEmpty()) {
						for (CatalogoCodigosPst codigo : listaIDOs) {
							if (codigo.getId().compareTo(codigoRango.getId()) == 0) {
								dataForm.setIdoSelected(codigo);
								break;
							}
						}
					}
				}
			}
		} catch (Exception e) {
			logger.error("Error en el método cargaIdos", e);
			MensajesBean.addErrorMsg(MSG_ID, "Error al cargar la lista de IDOs");
		}
		dataForm.setYaGuardado(false);
	}

	/**
	 * Método que carga la lista de IDAs que se va a mostrar en el combo de IDAs que
	 * el usuario esea utilizar para el cambio
	 */
	private void cargaIdas(CatalogoCodigosPst codigoRango) {
		logger.info("Obtiene la lista de Idas al que pertenece el ido del archivo");
		if (codigoRango == null) {
			MensajesBean.addErrorMsg(MSG_ID, "El rango seleccionado no tiene IDA");
		} else {
			// Obtiene la lista de Idas al que pertenece el ido del archivo
			for (CatalogoCodigosPst codigo : listaIDOs) {
				if (codigo.getId().compareTo(codigoRango.getId()) == 0) {
					dataForm.setIdoSelected(codigo);
					logger.debug("se llenó ida selected:" + dataForm.getIdoSelected().getCodigo());
					break;
				}
			}
		}
		dataForm.setYaGuardado(false);
	}

	/**
	 * Método que permite validar la fecha de implementación elegida por el usuario.
	 * La fecha de implementación programada siempre es a partir de mañana.
	 */
	public void validarFechaImplementacion() {
		try {

			Date fManana = FechasUtils.calculaFecha(1, 0, 0);

			if (dataForm.getFechaImplementacion() == null) {
				dataForm.setFechaImplementacion(fManana);
			} else if (dataForm.getFechaImplementacion().before(fManana)) {
				MensajesBean.addErrorMsg(MSG_ID,
						"La fecha de implementación programada no puede ser igual o inferior al día actual.", "");
				dataForm.setFechaImplementacion(fManana);
			}

			// Actualizamos los días comprendidos entre hoy y la fecha de implementación.
			int intPeriodo = (int) FechasUtils.getDiasEntre(FechasUtils.getFechaHoy(),
					dataForm.getFechaImplementacion());
			dataForm.setPeriodoImplementacion(String.valueOf(intPeriodo));
			dataForm.setYaGuardado(false);
		} catch (Exception e) {
			logger.error("Error al validarFechaImplementacion", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}

	}

	/**
	 * Método que permite actualizar la fecha de implementación deseada por el
	 * usuario en la vista
	 */
	public void actualizarFechaImplementacion() {
		// Las validaciones client-side nos aseguran que llegue un valor entero positivo
		int intPeriodo = Integer.parseInt(this.dataForm.getPeriodoImplementacion());
		if (intPeriodo == 0) {
			dataForm.setImplementacionInmediata(false);
			inicializarFechaImplementacion();
		} else if (intPeriodo > 0) {
			if (dataForm.getTipoPeriodoImplementacion().equals(CambioCodigoForm.TIPO_PERIODO_IMPLEMENTACION_DIAS)) {
				// Implementación indicada en días
				dataForm.setFechaImplementacion(FechasUtils.calculaFecha(intPeriodo, 0, 0));
				dataForm.setFechaImplCalendario(false);
			} else if (dataForm.getTipoPeriodoImplementacion()
					.equals(CambioCodigoForm.TIPO_PERIODO_IMPLEMENTACION_MESES)) {
				// Implementación indicada en meses
				dataForm.setFechaImplementacion(FechasUtils.calculaFecha(0, intPeriodo, 0));
				dataForm.setFechaImplCalendario(false);
			} else {
				// Implementación indicada en el calendario
				dataForm.setFechaImplCalendario(true);
			}
		} else {
			MensajesBean.addErrorMsg(MSG_ID, "El periodo de implementación indicado no es válido.", "");
			dataForm.setFechaImplementacion(FechasUtils.calculaFecha(1, 0, 0));
			dataForm.setTipoPeriodoImplementacion(CambioCodigoForm.TIPO_PERIODO_IMPLEMENTACION_CALENDARIO);
			dataForm.setPeriodoImplementacion(CambioCodigoForm.PERIODO_BASE_IMPLEMENTACION_CON_RESERVA);
			dataForm.setFechaImplCalendario(true);
		}
		dataForm.setYaGuardado(false);
	}

	/** Método invocado al pulsar sobre el botón de implementación inmediata. */
	public void inicializarFechaImplementacion() {
		dataForm.setYaGuardado(false);
		if (dataForm.isImplementacionInmediata()) {

			dataForm.setFechaImplementacion(FechasUtils.getFechaHoy());
			dataForm.limpiaImplementacion();
			dataForm.setFechaImplCalendario(false);

		} else {
			// La fecha de implementación programada siempre es a partir de mañana.
			dataForm.setFechaImplementacion(FechasUtils.calculaFecha(1, 0, 0));
			dataForm.limpiaImplementacion();
			dataForm.setFechaImplCalendario(true);
		}
		dataForm.setYaGuardado(false);
	}

	/**
	 * Método que permite inicializar los datos cuando se habilita el botón de
	 * "fraccionamiento" en la vista al habilitar el botón se inicializan las tabls
	 * y se cargan los datos del rango o serie seleccionados en la tabla de
	 * "Fraccionar serie o rango"
	 * 
	 * Habilita o deshabilita fraccionamiento Se inicializa la clase para los
	 * fraccionamientos Se agrega el rango seleccionado a la tabla de Fraccionar
	 * serie o rango Se agrega el rango seleccionado a la tabla de manejo y al
	 * objeto de manejo Agrega el rango a lista por fraccionar
	 */
	public void inicializarFraccionamiento() {
		dataForm.setYaGuardado(false);
		try {
			if (dataForm.getSelectedRangosPorCambiar() != null) {
				dataForm.setYaGuardado(false);
				if (dataForm.isFraccionamiento()) {
					dataForm.setFraccionamiento(true);
				} else {
					dataForm.setFraccionamiento(false);
				}

				fracciones = new FraccionesDeRangos();
				fracciones.seleccionUsarFraccionamiento();
				fracciones.setNngFacade(nngFacade);

				listaFraccionamiento = new ArrayList<RangoSerieNng>();
				listaFraccionamiento.add(dataForm.getSelectedRangosPorCambiar().getRango());

				fracciones.setRangoAFraccionar(dataForm.getSelectedRangosPorCambiar().getRango());
				fracciones.setRangoSeleccionado(fracciones.getRangoAFraccionar());

				fracciones.seleccionRangoAFraccionar();
				boolean tieneFraccionamiento = fracciones.validarRangoConFraccionamiento();
				fracciones.agregarPorFraccionar(tieneFraccionamiento);

				// Se inicializa el multiselect del fraccionamiento
				rangosFraccionados = new DetalleRangosFraccionadosNngLazyModel();
				selectedRangoFraccionado = new MultiSelectionOnLazyModelManager<RangoSerieNng>();
				rangosFraccionados.setMultiSelectionManager(selectedRangoFraccionado);
				rangosFraccionados.setFiltros(new FiltroBusquedaSeries());
				// Limpiamos la selección previa
				selectedRangoFraccionado.clear();
			} else {
				MensajesBean.addErrorMsg(MSG_ID, "Debe seleccionar un rango a fraccionar");
			}
		} catch (Exception e) {
			logger.error("Error al inicializar el fraccionamiento", e);
			MensajesBean.addErrorMsg(MSG_ID,
					"Hubo problemas para cargar los datos a fraccionar, favor de comunicarse con el administrador.");

		}
	}

	/**
	 * Método que permite calcular el final del rango cuando se va a fraccionar
	 */
	public void calcularFinalRango() {
		try {
			fracciones.setCantidad(dataForm.getCantidad());
			fracciones.setNumInicial(dataForm.getNumInicialF());
			if (dataForm.getCantidad() != null && dataForm.getNumInicialF() != null)
				dataForm.setNumFinalF(String.valueOf(fracciones.calcularFinalRango()));
			dataForm.setYaGuardado(false);
		} catch (Exception e) {
			logger.error("Error al calcular el número final del rango a fraccionar", e);
		}
		dataForm.setYaGuardado(false);
	}

	/**
	 * Método invocado al seleccionar todas las filas de la tabla Series Libres
	 * mediante el checkbox de cabecera.
	 * 
	 * @param event ToggleSelectEvent
	 */
	public void seleccionTotalFraccionamiento(ToggleSelectEvent event) {

		try {
			// Actualizamos la selección múltiple en paginación
			int pagina = ((DataTable) event.getSource()).getPage();
			selectedRangoFraccionado.toggleSelecction(pagina, event.isSelected());

		} catch (Exception e) {
			logger.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		}
		dataForm.setYaGuardado(false);
	}

	/**
	 * Método invocado al seleccionar una fila de la tabla de Series Libres.
	 * 
	 * @param event SelectEvent
	 */
	public void seleccionDeFraccion(SelectEvent event) {
		try {

			// Actualizamos la selección múltiple en paginación
			RangoSerieNng rangoFraccion = (RangoSerieNng) event.getObject();
			int pagina = ((DataTable) event.getSource()).getPage();
			selectedRangoFraccionado.updateSelection(rangoFraccion, pagina, true);
		} catch (Exception e) {
			logger.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		}
		dataForm.setYaGuardado(false);
	}

	/**
	 * Método invocado al deseleccionar una fila de la tabla de Series Libres. //
	 * Actualizamos la selección múltiple en paginación
	 * 
	 * @param event SelectEvent
	 */
	public void deSeleccionDeFraccion(UnselectEvent event) {
		try {

			RangoSerieNng rangoFraccion = (RangoSerieNng) event.getObject();
			int pagina = ((DataTable) event.getSource()).getPage();
			selectedRangoFraccionado.updateSelection(rangoFraccion, pagina, false);

		} catch (Exception e) {
			logger.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
		}
		dataForm.setYaGuardado(false);
	}

	/**
	 * Método que permite agregar el rango seleccionado a la tabla de fraccionadosl
	 * 
	 * @param respuesta
	 */
	public void agregarFraccionamiento() {
		try {
			if (dataForm.getNumInicialF() != null && dataForm.getNumFinalF() != null
					&& dataForm.getCantidad() != null) {
				fracciones.aplicarFraccionamiento();

				listaRangoFraccionados = new ArrayList<RangoSerieNng>();
				listaRangoFraccionados = fracciones.getListaRangoFraccionados();
				// Se agrega al multiselect
				rangosFraccionados.clear();
				// FiltroBusquedaSeries filtroLibre = new FiltroBusquedaSeries();
				// filtroLibre.setClave(selectedRangoFraccionado.getClaveServicio().getCodigo());
				rangosFraccionados.setDataSource(fracciones.getListaRangoFraccionados());
				dataForm.setYaGuardado(false);
			} else {
				MensajesBean.addErrorMsg(MSG_ID, "Debe introducir los datos para fraccionar");
			}
		} catch (Exception e) {
			logger.error("Error al aplicar el fraccionamiento", e);
			MensajesBean.addErrorMsg(MSG_ID, "Error al realizar el fraccionamiento.");
		}
		dataForm.setYaGuardado(false);
	}

	/**
	 * Método que permite agregar una integración solicitada, ya sea de la tabla de
	 * rangos y series o de la tabla fraccionamientos
	 * 
	 * Se llena tabla de estado actual Se revisa si se debe agregar el rango
	 * completo o fraccionado cuando no está fraccionado, se toma el rango completo
	 * de Se agrega error de rango sin seleccionar cuando está fraccionado, se toma
	 * los fraccionamientos Se guardan las integraciones solicitadas
	 */
	public void agregaResumenes() {
		try {
			if (dataForm.getIdoSelected() != null) {
				List<IntegracionCIRSolicitadosNng> listaPorGuardar = new ArrayList<IntegracionCIRSolicitadosNng>();
				List<IntegracionCIRSolicitadosNng> listaIntGuardada = new ArrayList<IntegracionCIRSolicitadosNng>();
				if (!dataForm.isFraccionamiento()) {
					logger.info("No se va a fraccionar");
					if (dataForm.getSelectedRangosPorCambiar().getRango() != null) {
						IntegracionCIRSolicitadosNng integAgregar = llenaIntegracion(
								dataForm.getSelectedRangosPorCambiar().getRango());
						if (revisaIntegracionesDuplicadas(integAgregar)) {
							MensajesBean.addErrorMsg("Está duplicando el  rango", "");
						} else {
							listaPorGuardar.add(integAgregar);
						}

					} else {
						MensajesBean.addErrorMsg("Debe seleccionar un rango", "");
					}
				} else {
					dataForm.setFraccionamiento(false);
					logger.info("Se va a fraccionar");
					if (!selectedRangoFraccionado.getRegistrosSeleccionados().isEmpty()) {

						List<RangoSerieNng> rangosFraccionadosPorGuardar = selectedRangoFraccionado
								.getRegistrosSeleccionados();
						// Llena el resto de los campos
						logger.info("Se van a guardar " + rangosFraccionadosPorGuardar.size() + " rangos");
						// guarda rango
						boolean isfraccionGuardada = fracciones.guardaFracciones(rangosFraccionadosPorGuardar);
						listaRangoFraccionados.addAll(fracciones.getListaFraccionesGuardados());
						// Genera integraciones solicitadas
						if (isfraccionGuardada) {
							for (RangoSerieNng rango : fracciones.getListaFraccionesGuardados()) {
								IntegracionCIRSolicitadosNng fraccionGuardar = llenaIntegracion(rango);
								if (revisaIntegracionesDuplicadas(fraccionGuardar)) {
									MensajesBean.addErrorMsg("Está duplicando el  rango", "");
								} else {
									listaPorGuardar.add(fraccionGuardar);
								}
							}
						} else {
							MensajesBean.addErrorMsg(MSG_ID, "No se puede agregar integración sin guardar rango", "");
						}
					} else {
						MensajesBean.addErrorMsg(MSG_ID, "Debe seleccionar un rango de la tabla de fracionamientos");
					}
				}

				// Genera las integraciones solicitadas
				listaIntGuardada = nngFacade.saveIntegracionesSolicitadas(listaPorGuardar);
				// agrega a la lista de integraciones solicitadas
				for (IntegracionCIRSolicitadosNng integracion : listaIntGuardada) {
					solicitud.addIntegracionesSolicitadas(integracion);
				}
				cargaIntegracionesSolicitadas();
				// Se pasan las integraciones para sacar los rangos
				cargaRangosActuales(true);
				dataForm.setYaGuardado(false);
				habilitaDeshabilitaBotones(7);
			} else {
				MensajesBean.addErrorMsg(MSG_ID, "Debe seleccionar un IDO", "");
			}
		} catch (Exception e) {
			logger.error("Error al agregarIntegracion", e);
			MensajesBean.addErrorMsg(MSG_ID, "Error al generar los datos de las tablas resumen", "");
		}
		dataForm.setYaGuardado(false);
	}

	/**
	 * Método que permite crear objetos de tipo integración solicitada, para
	 * posteriormente mostrarlos en la tabla Resumen estado actual
	 * 
	 * @param rango
	 * @return
	 */
	private IntegracionCIRSolicitadosNng llenaIntegracion(RangoSerieNng rango) {
		IntegracionCIRSolicitadosNng integracionSolicitada = new IntegracionCIRSolicitadosNng();
		if (rango != null) {

			integracionSolicitada.setId(null);
			integracionSolicitada.setSolicitudIntegracion(solicitud);

			integracionSolicitada.setClaveServicio(rango.getId().getIdClaveServicio());
			integracionSolicitada.setSna(rango.getId().getSna());
			integracionSolicitada.setInicioRango(rango.getNumInicio());
			integracionSolicitada.setFinRango(rango.getNumFinal());
			integracionSolicitada.setIdRangoSerieNng(rango);
			integracionSolicitada.setAsignatario(rango.getAsignatario());
			integracionSolicitada.setConcesionario(rango.getConcesionario());
			integracionSolicitada.setConsecutivoAsignacion(rango.getConsecutivoAsignacion());
			integracionSolicitada.setFechaAsignacion(rango.getFechaAsignacion());
			integracionSolicitada.setIdCodigoAnterior(rango.getIdCodigo());
			Proveedor pst = nngFacade
					.getProveedorByIdCodigo(Integer.valueOf(dataForm.getIdoSelected().getId().toString()));
			integracionSolicitada.setPstIntegracion(pst);

			if (dataForm.isEstaEditando()) {
				logger.debug("modo edit");
				integracionSolicitada.setIdCodigoNuevo(dataForm.getSelectedRangosPorCambiar().getRango().getIdCodigo());
			} else if (dataForm.getIdoSelected() != null) {
				logger.debug("modo de combo");
				integracionSolicitada.setIdCodigoNuevo(dataForm.getIdoSelected());
			} else {
				logger.debug("otro modo");
			}
			EstatusIntegracionNngCIR estatusIntegracion = new EstatusIntegracionNngCIR();
			estatusIntegracion.setIdEstatusIntegracion(EstatusIntegracionNngCIR.PENDIENTE);
			integracionSolicitada.setEstatusIntegracion(estatusIntegracion);
			TipoIntegracionCIR tipoIntegracion = new TipoIntegracionCIR();
			if (dataForm.isEsIda()) {
				tipoIntegracion.setIdTipoIntegracion(TipoIntegracionCIR.IDA_ASIGNATARIO);
			} else {
				tipoIntegracion.setIdTipoIntegracion(TipoIntegracionCIR.IDO_ASIGNATARIO);
			}
			integracionSolicitada.setTipoIntegracion(tipoIntegracion);

			integracionSolicitada.setTipoPeriodoImplementacion(dataForm.getTipoPeriodoImplementacion());
			this.validarFechaImplementacion();
			integracionSolicitada.setPeriodoImplementacion(dataForm.getPeriodoImplementacion());
			integracionSolicitada.setFechaImplementacion(FechasUtils.parseFecha(dataForm.getFechaImplementacion()));
		}
		dataForm.setYaGuardado(false);
		return integracionSolicitada;
	}

	/**
	 * Método que se ejecuta al presionar el botón "Aplicar redistribución"
	 */
	public void aplicarRedistribucion() {

		try {
			aplicaCambioIdoARangos();
			dataForm.setYaGuardado(false);
		} catch (Exception e) {
			logger.error("Error al aplicar la redistribución", e);
			MensajesBean.addErrorMsg(MSG_ID, "Hubo problemas al aplicar los cambios");
		}
	}

	/**
	 * Método que itera las integraciones solicitadas y obtiene los datos de cada
	 * rango para realizar el cambio de IDO y lo guarda en la BD Se obtiene los
	 * rangos a actualizar Se realiza el cambio de Ido Se guardan cambios en el
	 * rango
	 */
	private void aplicaCambioIdoARangos() {
		try {
			RangoSerieNng rangoCambiado;
			CatalogoCodigosPst idoCambio;
			if (!listaIntegracionesSolicitadas.getDataSource().isEmpty()) {
				for (IntegracionCIRSolicitadosNng integracion : listaIntegracionesSolicitadas.getDataSource()) {
					RangoSerieNng rangoPorCambiar = nngFacade
							.getRangoSerieById(integracion.getIdRangoSerieNng().getId().getId());
					idoCambio = integracion.getIdCodigoNuevo();
					rangoCambiado = actualizaIdoRango(rangoPorCambiar, idoCambio);

					nngFacade.saveRangoSerie(rangoCambiado);
				}
			}
		} catch (Exception e) {
			logger.error("Error al aplicar el cambio de código", e);
			MensajesBean.addErrorMsg(MSG_ID, "Hubo problemas al aplicar el cambio de código");
		}
		dataForm.setYaGuardado(false);
	}

	/**
	 * Método que realiza el cambio de IDO en un rango específico
	 * 
	 * @param rango al que se le cambiará el IDO
	 * @return rango con el IDO actualizado
	 */
	private RangoSerieNng actualizaIdoRango(RangoSerieNng rango, CatalogoCodigosPst idoCambio) throws Exception {

		// Obtiene PST del IDO seleccionado
		Proveedor pst = nngFacade.getProveedorByIdCodigo(idoCambio.getId().intValue());
		logger.debug("el pst del codigo " + idoCambio.getId().intValue() + " es:" + pst.getId());
		// Actualiza IDO del rango
		rango.setIdCodigo(idoCambio);
		// Actualiza PST
		rango.setAsignatario(pst);
		dataForm.setYaGuardado(false);
		return rango;
	}

	/**
	 * Método que actualiza el estatus de las integraciones pertenecientes a una
	 * solicitud
	 */
	private void cambiaEstatusIntegracionesSolicitadas() {
		try {
			for (IntegracionCIRSolicitadosNng integracion : listaIntegracionesSolicitadas.getDataSource()) {
				// Se realiza cambio de estatus a las integraciones solicitadas
				integracion.getEstatusIntegracion().setIdEstatusIntegracion(EstatusIntegracionNngCIR.INTEGRADO);
				solicitud.addIntegracionesSolicitadas(integracion);
			}
			nngFacade.saveIntegracionesSolicitadas(listaIntegracionesSolicitadas.getDataSource());
			dataForm.setYaGuardado(false);
		} catch (Exception e) {
			logger.error("Error al cambiaEstatusIntegracionesSolicitadas", e);
		}
	}

	/**
	 * Método que guarda los movimientos en integraciones solicitadas y en rangos de
	 * acuerdo a lo seleccionado o desseleccionado en la pantalla
	 */
	public void guardarCambios() {
		try {
			aplicaCambioIdoARangos();
			cambiaEstatusIntegracionesSolicitadas();
			dataForm.setYaGuardado(true);
		} catch (Exception e) {
			logger.error("Error al guardar la información", e);
			dataForm.setYaGuardado(false);
		}
	}

	@Override
	public boolean isAvanzar() {
		try {
			boolean resultado = true;
			if (this.isTabHabilitado()) {
				// Continuamos siempre y cuando haya integraciones por procesar
				if (!dataForm.isYaGuardado()) {
					MensajesBean.addErrorMsg(MSG_ID, "Se deben guardar los cambios");
					resultado = false;
				} else {
					// Se realiza cambio de estus de solicitud de integración
					solicitud.getEstadoSolicitud().setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
					// Se guarda la solicitud
					nngFacade.saveSolicitudCambioIdoBloque(solicitud);
					// resultado = (this.aplicarIntegracionesAlcambioDePestania());
				}
			} else {
				// El tab no se puede editar, permitimos pasar directamente a la siguiente
				// pestaña.
				resultado = true;
			}

			if (!resultado) {
				// Al no permitirse avanzar se muestra en el Wizard el mensaje indicado por el
				// TabWizard
				this.setSummaryError(MensajesBean.getTextoResource("error.avanzar"));
			}
			return resultado;
		} catch (Exception e) {
			logger.error("Error al cambiar la pestaña", e);
			return false;
		}
	}

	@Override
	public void resetTab() {
		if (this.isIniciado()) {
			this.limpiarBusqueda();
			dataForm.resetValues();
			// eligeTipoModulo();
		}
	}

	/**
	 * Método invocado al pulsar "eliminar" en la tabla de integraciones
	 * solicitadas, este permite eliminar una integración solicitada de la tabla
	 * Resumen actual
	 *
	 */
	public void eliminarIntegracion(IntegracionCIRSolicitadosNng integracionEliminar) {
		try {
			PeticionCancelacion checkCancelacion = null;
			EstatusIntegracionNngCIR estatus = new EstatusIntegracionNngCIR();
			estatus.setIdEstatusIntegracion(EstatusIntegracionNngCIR.CANCELADO);
			integracionEliminar.setEstatusIntegracion(estatus);
			// Se quita el rango de la tabla de Resumen actual
			for (DetalleSerieAnalisisNng rangoActual : listaRangosActuales.getDataSource()) {
				BigDecimal rangoIntegracion = integracionEliminar.getIdRangoSerieNng().getId().getId();
				BigDecimal rangoIActual = rangoActual.getRango().getId().getId();
				if (rangoIntegracion.compareTo(rangoIActual) == 0) {
					listaRangosActuales.getDataSource().remove(rangoActual);
					break;
				}
			}
			// Se quita la integracion solicitada de la tabla de resumen actualizado
			listaIntegracionesSolicitadas.getDataSource().remove(integracionEliminar);
			// Se quita la integración de la solicitud
			checkCancelacion = nngFacade.eliminaIntegracionSolicitadaNng(integracionEliminar);
			if (!checkCancelacion.isCancelacionPosible()) {
				MensajesBean.addErrorMsg(MSG_ID, checkCancelacion.getMensajeError(), "");
			}
			// Habilitamos el botón de guardar siempre y cuando haya liberaciones
			// solicitadas.
			dataForm.setSalvarHabilitado((!listaIntegracionesSolicitadas.getDataSource().isEmpty()));
			dataForm.setYaGuardado(false);
			habilitaDeshabilitaBotones(4);
			cargaRangosActuales(true);
		} catch (@SuppressWarnings("unused") RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
		} catch (Exception e) {
			logger.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Método invocado al pulsar "editar" en la tabla de integraciones solicitadas,
	 * este permite modificar los datos de una integración solicitada de la tabla
	 * Resumen actualizado
	 */
	public void editaIntegracionSol(IntegracionCIRSolicitadosNng integracionEditar) {
		try {
			dataForm.setIntegracionPorEditar(null);
			dataForm.setIntegracionPorEditar(nngFacade.getIntegracionSolicitadaById(integracionEditar.getId()));
			// dataForm.setIntegracionPorEditar(integracionEditar);
			dataForm.setEstaEditando(true);
			dataForm.setYaGuardado(false);

			// Se debe deshablitar guardar
			habilitaDeshabilitaBotones(5);
		} catch (Exception e) {
			logger.error("Error al consultar la integración", e);
		}
	}

	/**
	 * Método invocado al pulsar el botón guardar edición
	 * 
	 */
	public void guardarEdicion() {
		try {
			// Actualiza los datos de la integración seleccionada
			if (dataForm.getSelectedRangosPorCambiar() != null) {
				dataForm.getIntegracionPorEditar()
						.setIdCodigoNuevo(dataForm.getSelectedRangosPorCambiar().getRango().getIdCodigo());
			} else {
				if (dataForm.getIdoSelected() != null) {
					dataForm.getIntegracionPorEditar().setIdCodigoNuevo(dataForm.getIdoSelected());
				}
			}
			EstatusIntegracionNngCIR estatusIntegracion = new EstatusIntegracionNngCIR();
			estatusIntegracion.setIdEstatusIntegracion(EstatusIntegracionNngCIR.PENDIENTE);
			dataForm.getIntegracionPorEditar().setEstatusIntegracion(estatusIntegracion);
			TipoIntegracionCIR tipoIntegracion = new TipoIntegracionCIR();
			if (!dataForm.isEsIda()) {
				tipoIntegracion.setIdTipoIntegracion(TipoIntegracionCIR.IDO_ASIGNATARIO);
			} else {
				tipoIntegracion.setIdTipoIntegracion(TipoIntegracionCIR.IDA_ASIGNATARIO);
			}
			dataForm.getIntegracionPorEditar().setTipoIntegracion(tipoIntegracion);

			dataForm.getIntegracionPorEditar().setTipoPeriodoImplementacion(dataForm.getTipoPeriodoImplementacion());
			this.validarFechaImplementacion();
			dataForm.getIntegracionPorEditar().setPeriodoImplementacion(dataForm.getPeriodoImplementacion());
			dataForm.getIntegracionPorEditar()
					.setFechaImplementacion(FechasUtils.parseFecha(dataForm.getFechaImplementacion()));

			// Guarda en la base de datos
			nngFacade.saveIntegracionSolicitada(dataForm.getIntegracionPorEditar());
			dataForm.setEstaEditando(false);
			dataForm.setYaGuardado(false);
			habilitaDeshabilitaBotones(4);
			habilitaDeshabilitaBotones(7);
		} catch (Exception e) {
			logger.error("Error al guardar el registro editado", e);
			MensajesBean.addErrorMsg(MSG_ID, "Hubo problemas al guardar el cambio ");
		}
	}

	/**
	 * Método que permite saber si existen integraciones duplicadas en la tabla de
	 * antes de actualizar
	 * 
	 * @return regresa true cuando está duplicada
	 */
	private boolean revisaIntegracionesDuplicadas(IntegracionCIRSolicitadosNng integracionBuscada) {
		boolean duplicada = false;
		for (IntegracionCIRSolicitadosNng integracion : listaIntegracionesSolicitadas.getDataSource()) {
			if (integracion.getClaveServicio().compareTo(integracionBuscada.getClaveServicio()) == 0
					&& integracion.getSna().compareTo(integracionBuscada.getSna()) == 0
					&& integracion.getInicioRango().equalsIgnoreCase(integracionBuscada.getInicioRango())
					&& integracion.getFinRango().equalsIgnoreCase(integracionBuscada.getFinRango())) {
				duplicada = true;
				break;
			}
			duplicada = false;
		}
		return duplicada;
	}

	/********************** GETTERS Y SETTERS **************************/
	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return dataForm
	 */
	public CambioCodigoForm getDataForm() {
		return dataForm;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param dataForm the dataForm to set
	 */
	public void setDataForm(CambioCodigoForm dataForm) {
		this.dataForm = dataForm;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaClavesServicio
	 */
	public List<ClaveServicio> getListaClavesServicio() {
		return listaClavesServicio;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaClavesServicio the listaClavesServicio to set
	 */
	public void setListaClavesServicio(List<ClaveServicio> listaClavesServicio) {
		this.listaClavesServicio = listaClavesServicio;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaIDOs
	 */
	public List<CatalogoCodigosPst> getListaIDOs() {
		return listaIDOs;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaIDOs the listaIDOs to set
	 */
	public void setListaIDOs(List<CatalogoCodigosPst> listaIDOs) {
		this.listaIDOs = listaIDOs;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaIntegracionesSolicitadas
	 */
	public IntegracionSolicitadasNngLazyModel getListaIntegracionesSolicitadas() {
		return listaIntegracionesSolicitadas;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaIntegracionesSolicitadas the listaIntegracionesSolicitadas to set
	 */
	public void setListaIntegracionesSolicitadas(IntegracionSolicitadasNngLazyModel listaIntegracionesSolicitadas) {
		this.listaIntegracionesSolicitadas = listaIntegracionesSolicitadas;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaFraccionamiento
	 */
	public List<RangoSerieNng> getListaFraccionamiento() {
		return listaFraccionamiento;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaFraccionamiento the listaFraccionamiento to set
	 */
	public void setListaFraccionamiento(List<RangoSerieNng> listaFraccionamiento) {
		this.listaFraccionamiento = listaFraccionamiento;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaRangoFraccionados
	 */
	public List<RangoSerieNng> getListaRangoFraccionados() {
		return listaRangoFraccionados;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaRangoFraccionados the listaRangoFraccionados to set
	 */
	public void setListaRangoFraccionados(List<RangoSerieNng> listaRangoFraccionados) {
		this.listaRangoFraccionados = listaRangoFraccionados;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return rangosPorCambiarModel
	 */
	public RangoNngIntegracionLazyModel getRangosPorCambiarModel() {
		return rangosPorCambiarModel;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param rangosPorCambiarModel the rangosPorCambiarModel to set
	 */
	public void setRangosPorCambiarModel(RangoNngIntegracionLazyModel rangosPorCambiarModel) {
		this.rangosPorCambiarModel = rangosPorCambiarModel;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return solicitud
	 */
	public SolicitudIntegracionCIR getSolicitud() {
		return solicitud;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudIntegracionCIR solicitud) {
		this.solicitud = solicitud;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return filtros
	 */
	public FiltroBusquedaRangos getFiltros() {
		return filtros;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param filtros the filtros to set
	 */
	public void setFiltros(FiltroBusquedaRangos filtros) {
		this.filtros = filtros;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return registroPorPagina
	 */
	public int getRegistroPorPagina() {
		return registroPorPagina;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param registroPorPagina the registroPorPagina to set
	 */
	public void setRegistroPorPagina(int registroPorPagina) {
		this.registroPorPagina = registroPorPagina;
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
	 * @return fracciones
	 */
	public FraccionesDeRangos getFracciones() {
		return fracciones;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fracciones the fracciones to set
	 */
	public void setFracciones(FraccionesDeRangos fracciones) {
		this.fracciones = fracciones;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaRangosActuales
	 */
	public RangoNngIntegracionLazyModel getListaRangosActuales() {
		return listaRangosActuales;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaRangosActuales the listaRangosActuales to set
	 */
	public void setListaRangosActuales(RangoNngIntegracionLazyModel listaRangosActuales) {
		this.listaRangosActuales = listaRangosActuales;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return rangosFraccionados
	 */
	public DetalleRangosFraccionadosNngLazyModel getRangosFraccionados() {
		return rangosFraccionados;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param rangosFraccionados the rangosFraccionados to set
	 */
	public void setRangosFraccionados(DetalleRangosFraccionadosNngLazyModel rangosFraccionados) {
		this.rangosFraccionados = rangosFraccionados;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return selectedRangoFraccionado
	 */
	public MultiSelectionOnLazyModelManager<RangoSerieNng> getSelectedRangoFraccionado() {
		return selectedRangoFraccionado;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param selectedRangoFraccionado the selectedRangoFraccionado to set
	 */
	public void setSelectedRangoFraccionado(MultiSelectionOnLazyModelManager<RangoSerieNng> selectedRangoFraccionado) {
		this.selectedRangoFraccionado = selectedRangoFraccionado;
	}

}
