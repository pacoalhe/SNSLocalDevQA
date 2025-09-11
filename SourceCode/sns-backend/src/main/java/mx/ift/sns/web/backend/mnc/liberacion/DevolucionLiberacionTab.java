/**
 * 
 */
package mx.ift.sns.web.backend.mnc.liberacion;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.ToggleSelectEvent;
import org.primefaces.event.UnselectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.filtros.FiltroBusquedaRangosMnc;
import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.mnc.IDevolucionLiberacionFacade;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.lazymodels.RangoMncLazyModel;
import mx.ift.sns.web.backend.lazymodels.multiseleccion.MultiSelectionOnLazyModelManager;

/**
 * Clase que implementa la pestaña de Devolución/liberaciíon de MNC
 * 
 * @author MAVO
 * @since 20 de septiembre de 2023
 * @version 1.0
 */
public class DevolucionLiberacionTab extends TabWizard {

	/**
	 * Número de serie que hace el objeto único
	 */
	private static final long serialVersionUID = 9130992831452190415L;

	/** Logger de la clase. */
	private static final Logger log = LoggerFactory.getLogger(DevolucionLiberacionTab.class);

	/** Identificador del componente de mensajes JSF. */
	private static final String MSG_ID = "MSG_LiberacionesMnc";

	/** Variables estáticas del tab devolución **/

	/**
	 * Servicio de manejo de solicitudes de Liberación
	 */
	private IDevolucionLiberacionFacade liberacionFacade;

	/**
	 * Objetos que se encuentran en el Tab Devolucion/Liberacion
	 */

	/** Objeto que mapea la vista de la pestaña de Devolución/Liberación de MNC **/
	private LiberacionForm dataForm;

	private SolicitudLiberacionMnc solicitud;

	/** Gestor de Selección Múltiple sobre la tabla Lazy. */
	private MultiSelectionOnLazyModelManager<RangoMNC> multiSelectionManager;

	/** Liberacion Solicitada seleccionada en la tabla de liberaciones. */
	private LiberacionSolicitadaMnc libSolSeleccionada;

	/** Modelo de datos para Lazy Loading en las tablas. */
	private RangoMncLazyModel rangoMncModel = null;

	/**
	 * Se encarga de guardar el número de registros por página al cargar la misma.
	 */
	private int registroPorPagina;

	private FiltroBusquedaRangosMnc filtros;

	/**
	 * Constructor de la clase del tab/pestaña de DevolucionLiberacion.
	 * 
	 * @param pWizard Wizard
	 * @param facade  IDevolucionLiberacionFacade
	 */

	public DevolucionLiberacionTab(Wizard pWizard, IDevolucionLiberacionFacade facade) {
		log.debug("construye el tab dE DEVOLUCIÓN");
		try {
			// Asociamos el Wizard padre a la pestaña que reprsenta este Tab
			setWizard(pWizard);
			setIdMensajes(MSG_ID);
			// multiSelectionManager = new MultiSelectionOnLazyModelManager<>();

			// Asociamos la solicitud que usaremos en todo el Wizard
			solicitud = (SolicitudLiberacionMnc) getWizard().getSolicitud();
			dataForm = new LiberacionForm();

			// Asociamos el Servicio
			liberacionFacade = facade;

		} catch (Exception e) {
			log.error("Error al crear el tab de devolución " + e);
		}
	}
	
	/**
	 * Método que permite conocer qué botones se van a habilitar o deshabilitar dependiendo del momento
	 * @param accion
	 */
	private void habilitaDeshabilitaBotones(int momento){
		switch(momento) {
		case 1: 
			dataForm.setBotonBuscar(false);
		 	dataForm.setBotonLimpiar(false);
		 	dataForm.setBotonAgregar(false);
		 	dataForm.setBotonGuardar(false);
		 	dataForm.setBotonAplicar(false);
			break;
		case 2: 
			dataForm.setBotonBuscar(true);
			break;
		case 3:
			if (dataForm.getRangoSeleccionado() == null) {
				dataForm.setBotonAgregar(false);
			}else {
				dataForm.setBotonAgregar(true);
			}
			break;
		case 4:
			if (dataForm.getListaLiberaciones().isEmpty()) {
				dataForm.setBotonGuardar(false);
			 	dataForm.setBotonAplicar(false);
			}else {
				dataForm.setBotonGuardar(true);
			 	dataForm.setBotonAplicar(true);
			}
			break;
		case 5: 
			dataForm.setBotonBuscar(false);
			break;
		case 6:
			dataForm.setBotonBuscar(true);
		 	dataForm.setBotonLimpiar(true);
		 	dataForm.setBotonAgregar(false);
		 	dataForm.setBotonGuardar(false);
		 	dataForm.setBotonAplicar(false);
			break;
		default:break;
		}
	}

	@Override
	public boolean isAvanzar() {
		boolean resultado = true;
		if (this.isTabHabilitado()) {
			// Continuamos siempre y cuando haya liberaciones por procesar
			if (dataForm.getListaLiberaciones().isEmpty()) {
				MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("liberacion.almenosUna"), "");
				resultado = false;
			} else {
				resultado = (this.guardarCambios() && this.aplicarLiberacionesAlcambioDePestania());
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
	}

	public void quitarMNCSolicitado(RangoMNC rango) {
		log.debug("ENTRA A QUITAR EL RANGO SELECCIONADO");
		log.debug("datos del rango:" + rango.getId().getIdMNC());
		if (rangoMncModel != null) {
			rangoMncModel.removeMNCFromList(rango);
		}
		log.debug("TERMINA A QUITAR EL RANGO SELECCIONADO");
	}

	@Override
	public void cargaValoresIniciales() {
		try {
			dataForm.inicializaFormulario();

			this.setTabHabilitado(true);
			// Inicializaciones para cargar los campos de Faces sin errores
			multiSelectionManager = new MultiSelectionOnLazyModelManager<>();
			// fraccionesByRango.clear();

			// Lista de claves de servicio activas.
			// listaClavesServicio = liberacionFacade.findAllClaveServicioActivas();
			// Inicializamos valores
			solicitud = (SolicitudLiberacionMnc) getWizard().getSolicitud();
			dataForm.setEsIda(validaCodigoProveedor());
			//Revisa que existan MNC asignados para el proveedor seleccionado
			if (!validaPstConMnc()) {
				MensajesBean.addErrorMsg(MSG_ID, "Este PST no cuenta con MNCs asignados para ser liberados","");
				habilitaDeshabilitaBotones(1);
			}else {
				habilitaDeshabilitaBotones(6);
			}
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
			this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0004));
		}
	}

	/**
	 * Método que permite conocer si el proveedor tiene MNC asinados para devolución
	 * @return true si el PST tiene MNCs asignados
	 */
	private boolean validaPstConMnc(){
		try {
			
			boolean existe = liberacionFacade.existeRangoMncAsigadoPorProveedor(solicitud.getProveedorSolicitante());
			return existe;
		}catch(Exception ex) {
			log.error("Error al validar si el PST cuenta con MNCs asignados", ex);
			return false;
		}
	}
	/**
	 * Método que permite conocer si el proveedor tiene IDO o IDA
	 * @return regresa true cuendo es IDA o false cuando es IDO
	 */
	private boolean validaCodigoProveedor() {

		boolean esIda = false;
		try {
			// Obtiene los códigos del proveedor
			List<CatalogoCodigosPst> listaCodigos = liberacionFacade
					.findCodigosIdByPst(solicitud.getProveedorSolicitante().getId(), Estatus.ACTIVO);
			// Revisa si el cóldigo del proveedor es IDO o IDA
			for (CatalogoCodigosPst codigo : listaCodigos) {
				if (codigo.getTipoCodigo().getTipoCodigo().equalsIgnoreCase(CatalogoTipoCodigo.IDA_STR)) {
					esIda = true;
					break;
				}
			}
		} catch (Exception ex) {
			log.error("Error al obtener el tipo de código del PST", ex);
		}
		return esIda;
	}

	@Override
	public void resetTab() {
		if (this.isIniciado()) {
			this.limpiarBusqueda();

			libSolSeleccionada = null;
			dataForm.resetForm();
		}
	}

	/** Método invocado al pulsar el botón 'buscar' sobre el buscador de Series. */
	public void realizarBusqueda() {

		multiSelectionManager = new MultiSelectionOnLazyModelManager<>();

		try {
			// Cargamos el modelo y filtros bajo petición
			if (rangoMncModel == null) {
				// Filtros de búsqueda. Se asocia con el modelo de datos.
				filtros = new FiltroBusquedaRangosMnc();

				// Asociamos la clase que contendrá los filtros en cada búsqueda
				rangoMncModel = new RangoMncLazyModel();
				rangoMncModel.setFiltros(filtros);
				rangoMncModel.setFacadeServicios(liberacionFacade);
				rangoMncModel.setMultiSelectionManager(multiSelectionManager);
			}

			// Reiniciamos los filtros
			filtros.clear();
			rangoMncModel.clear();

			// Buscamos siempre por el Asignatario que es el poseedor del rango.
			filtros.setAsignatario(solicitud.getProveedorSolicitante());

			// Cuando filtran por numero especifico pasamos como inicio y fin
			if (!StringUtils.isEmpty(dataForm.getNumeroFinalBusqueda())) {
				filtros.setMsinFinal(dataForm.getNumeroFinalBusqueda());

			}

			// Cuando filtran por numero especifico pasamos como inicio y fin
			if (!StringUtils.isEmpty(dataForm.getNumeroInicioBusqueda())) {
				filtros.setMsinInicio(dataForm.getNumeroInicioBusqueda());

			}

			if (dataForm.getMcc() != null) {
				filtros.setMcc(dataForm.getMcc());
			}

			if (!StringUtils.isEmpty(dataForm.getMnc())) {
				filtros.setMnc(new BigDecimal(dataForm.getMnc()));
			}

			// Limpiamos la selección previa
			multiSelectionManager.clear();

		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Método invocado al pulsar el botón 'limpiar' sobre el buscador de
	 * solicitudes.
	 */
	public void limpiarBusqueda() {
		dataForm.setMcc(null);
		dataForm.setMnc(null);
		rangoMncModel = null;
		multiSelectionManager.clear();
		dataForm.setRangoSeleccionado(null);
		dataForm.setEsIda(validaCodigoProveedor());
	}

	/** Resetea los campos del periodo de reserva. */
	private void limpiarPeriodoReserva() {
		dataForm.limpiaReserva();
		this.actualizarFechaFinReserva();
	}

	/**
	 * Método invocado al pulsar el botón 'Agregar'.
	 * 
	 * @param pCheckArrendamiento True para comprobar si existe arrendamiento sobre
	 *                            el rango seleccionado.
	 */
	public void agregarLiberacion(boolean pCheckArrendamiento) {
		try {
			// Validación de rango asignado.
			boolean todoOk = true;

			if (!todoOk) {
				return;
			}

			// todoOk es false si no se quiere comprobar el arrendamiento de un rango (por
			// que ya se
			// haya aceptado la modal de aviso) o por que no exista arrendamiento en el
			// rango.
			if (multiSelectionManager.isEmpty()) {
				MensajesBean.addErrorMsg(MSG_ID, "Es necesario seleccionar un rango o serie.", "");
				return;
			}

			if (validarLiberacionExistente()) {
				this.liberarRangosSeleccionados();
				this.limpiarPeriodoReserva();
			}

			this.inicializarFechaImplementacion();
			this.limpiarPeriodoReserva();

			// Habilitamos el botón de guardar siempre y cuando haya liberaciones
			// solicitadas.
			//dataForm.setSalvarHabilitado((!dataForm.getListaLiberaciones().isEmpty()));
			habilitaDeshabilitaBotones(4);
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Agrega los rangos seleccionados para su liberación sin fraccionamiento.
	 * 
	 * @throws Exception En caso de error.
	 */
	private void liberarRangosSeleccionados() throws Exception {
		log.debug("entra a liberar los rangos seleccionados");

		for (RangoMNC rangoSeleccionado : multiSelectionManager.getRegistrosSeleccionados()) {
			log.debug("+++++++++++++mnc:" + rangoSeleccionado.getId().getIdMNC());
		}

		for (RangoMNC rango : multiSelectionManager.getRegistrosSeleccionados()) {
			log.debug("+++++++++++++mnc:" + rango.getId().getIdMNC());
			LiberacionSolicitadaMnc ls = getLiberacionSolicitadaFromRango(rango);
			dataForm.getListaLiberaciones().add(ls);
		}

	}

	/**
	 * Método invocado al modificar los campos de texto 'Cantidad' y 'Num.Incial'.
	 */
	public void calcularFinalRango() {
		try {
			// Los validadores de TXT_Cantidad y TXT_NumInicial en Client-Side nos aseguran
			// valores correctos.
			int cantidad = (Integer.valueOf(dataForm.getCantidad()));
			int inicio = (Integer.valueOf(dataForm.getNumInicial()));
			dataForm.setNumFinal((cantidad + inicio) - 1); // Restamos siempre 1 por que el cero cuenta
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
			dataForm.setCantidad("1");
			dataForm.setNumFinal(0);
		}
	}

	/**
	 * Método invocado al pulsar sobre el botón 'Eliminar' en la tabla de
	 * Liberaciones seleccionadas.
	 */
	public void eliminarLiberacion() {
		try {
			PeticionCancelacion checkCancelacion = liberacionFacade.cancelLiberacionCanelacion(libSolSeleccionada,
					true);
			if (checkCancelacion.isCancelacionPosible()) {
				dataForm.getListaLiberaciones().remove(libSolSeleccionada);
				this.guardarCambios();
			} else {
				MensajesBean.addErrorMsg(MSG_ID, checkCancelacion.getMensajeError(), "");
			}

			// Habilitamos el botón de guardar siempre y cuando haya liberaciones
			// solicitadas.
			//dataForm.setSalvarHabilitado((!dataForm.getListaLiberaciones().isEmpty()));
			habilitaDeshabilitaBotones(4);
		} catch (RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Guarda los cambios realizados hasta el momento en el trámite.
	 * 
	 * @return 'True' si se ha podido guardar correctamente.
	 */
	private boolean guardarCambios() {

		// Lista de Liberaciones Solicitadas a eliminar permanentemente
		ArrayList<LiberacionSolicitadaMnc> libSolEliminar = new ArrayList<LiberacionSolicitadaMnc>();

		try {
			// Eliminamos las liberaciones que se han deseleccionado
			for (LiberacionSolicitadaMnc libsol : solicitud.getLiberacionesSolicitadas()) {
				// Ignoramos las liberaciones que ya se hayan ejecutado
				if (libsol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {
					if ((!arrayContains(dataForm.getListaLiberaciones(), libsol))) {
						// No podemos eliminar una liberación solicitada de la lista mientras estamos
						// recorriendo la misma lista (ConcurrentModificationException).
						// Por lo tanto la añadimos a otra lista para eliminarla al salir del bucle.
						libSolEliminar.add(libsol);
					}
				}
			}

			// Eliminamos de la solicitud las LiberacionesSolicitadas que se han eliminado
			// de la tabla de Liberaciones.
			for (LiberacionSolicitadaMnc libsol : libSolEliminar) {
				// Al tener marcadas las liberacionesSolicitadas como @PrivateOwned en JPA se
				// eliminan automáticamente
				// cuando se guardan los cambios en la solicitud ya que indica que nadie más las
				// utiliza.

				solicitud.removeLiberacionSolicitada(libsol);
			}

			// Agregamos las liberaciones que se han añadido
			for (LiberacionSolicitadaMnc libSol : dataForm.getListaLiberaciones()) {
				if (!arrayContains(solicitud.getLiberacionesSolicitadas(), libSol)) {

					solicitud.addLiberacionSolicitada(libSol);
				}
			}

			// Guardamos los cambios y generamos los nuevos registros
			solicitud = liberacionFacade.saveSolicitudLiberacion(solicitud);

			// Actualizamos la solicitud para todos los tabs
			getWizard().setSolicitud(solicitud);

			// Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de
			// liberaciones para que todas
			// tengan el id ya generado
			dataForm.getListaLiberaciones().clear();
			dataForm.getListaLiberaciones().addAll(solicitud.getLiberacionesSolicitadas());

			return true;

		} catch (RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
		return false;
	}

	/**
	 * Método invocado al pulsar sobre el botón 'Guardar'.
	 */
	public void guardarCambiosManual() {
		// Guardamos los cambios realizados en la solicitud.
		if (this.guardarCambios()) {
			// Mensaje de información al usuario.
			StringBuffer sBuf = new StringBuffer();
			sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.guardar")).append(" ");
			sBuf.append(solicitud.getId());
			MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
		}
	}

	public void liberarNumeraciones() {

		if (dataForm.getListaLiberaciones().isEmpty()) {
			MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("liberacion.almenosUna"), "");
			return;
		} else {
			boolean resultado = (this.guardarCambios() && this.aplicarLiberaciones());

			if (resultado) {

				// Volvemos a realizar la busqueda para que los registros antes seleccionados ya
				// no aparezcan ya que fueron liberados
				// y se vean los registros anteriores
				realizarBusqueda();

				// Mandamos mensaje de éxito
				StringBuffer sBuf = new StringBuffer();
				sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.liberar")).append(" ");
				sBuf.append(solicitud.getId());
				MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");

			} else {

				MensajesBean.addErrorMsg(MSG_ID,
						"Error al intentar liberar la o las series favor de intentar de nuevo.", "");
			}
		}
	}

	@Override
	public void actualizaCampos() {
		log.debug("ENTRA A ACTUALIZAR CAMPOS DE DEVOLUCIÓN");
		try {
			// Limpiamos los datos de búsqueda por si se ha retrocedido
			// desde la página de liberación y se vuelve a ella.
			this.limpiarBusqueda();

			// La solicitud del Wizard ha cambiado de instancia desde que se generó en
			// el constructor. Es necesario actualizar la referecnia en el tab.
			solicitud = (SolicitudLiberacionMnc) getWizard().getSolicitud();
			log.debug("SE CARGÓ LA SOLICITUD");
			// Mientras una solicitud no esté cancelada sigue siendo editable.
			if (!solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {
				// Estamos en modo actualización. Evita algunas validaciones.
				dataForm.setActualizandoCampos(true);
				this.resetTab();

				// Actualizamos las solicitudes pendientes
				dataForm.getListaLiberaciones().clear();
				if (solicitud.getLiberacionesSolicitadas() != null) {
					dataForm.getListaLiberaciones().addAll(solicitud.getLiberacionesSolicitadas());
				}

				// Actualizamos las tablas

				List<String> avisosRangosCambiados = new ArrayList<String>();
				boolean existeRango = true;

				for (LiberacionSolicitadaMnc libSol : dataForm.getListaLiberaciones()) {
					existeRango = true;
					if (libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {

						RangoMNC rangoOriginal = liberacionFacade.getRangosMnc(libSol.getMnc(), libSol.getMsinInicio(),
								libSol.getProveedor());
						existeRango = (rangoOriginal != null);

					}

					if (!existeRango) {
						StringBuffer sbAviso = new StringBuffer();
						sbAviso.append("Asignatario: ").append(libSol.getProveedor().getNombreCorto());
						sbAviso.append(", MCC: ").append(libSol.getMnc().getMcc());
						sbAviso.append(", MNC: ").append(libSol.getMnc().getId());
						sbAviso.append(", Inicio: ").append(libSol.getMsinInicio());
						sbAviso.append(", Final: ").append(libSol.getMsinFinal()).append("<br>");
						avisosRangosCambiados.add(sbAviso.toString());
					}
				}

				// Habilitamos el botón de guardar siempre y cuando haya liberaciones
				// solicitadas.
				//dataForm.setSalvarHabilitado((!dataForm.getListaLiberaciones().isEmpty()));
				habilitaDeshabilitaBotones(4);
				// Reiniciamos los campos de cantidad de numeración

				dataForm.setNumInicial("0");
				dataForm.setNumFinal(0);

				// Avisos de rangos que ya no existen y no se pueden ceder
				if (!avisosRangosCambiados.isEmpty()) {
					StringBuffer sbAviso = new StringBuffer();
					sbAviso.append("Los siguientes rangos han sido modificados o desasignados:<br>");
					for (String aviso : avisosRangosCambiados) {
						sbAviso.append(aviso);
					}
					MensajesBean.addErrorMsg(MSG_ID, sbAviso.toString(), "");
				}

			} else {
				// Para Canceladas mostramos la información de las Liberaciones realizadas
				dataForm.getListaLiberaciones().clear();
				dataForm.getListaLiberaciones().addAll(solicitud.getLiberacionesSolicitadas());
			}

		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		} finally {
			this.setTabHabilitado(true);
			dataForm.setActualizandoCampos(false);
		}
	}

	/**
	 * Método invocado al seleccionar todas las filas de la tabla mediante el
	 * checkbox de cabecera.
	 * 
	 * @param event ToggleSelectEvent
	 */
	public void seleccionPagina(ToggleSelectEvent event) {
		try {
			// Actualizamos la selección múltiple en paginación
			int pagina = ((DataTable) event.getSource()).getPage();
			multiSelectionManager.toggleSelecction(pagina, event.isSelected());
			habilitaDeshabilitaBotones(3);
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Método invocado al seleccionar una fila de la tabla de Rangos.
	 * 
	 * @param event SelectEvent
	 */
	public void seleccionRango(SelectEvent event) {
		try {
			log.debug("Se seleccionó un MNC");
			// Actualizamos la selección múltiple en paginación
			dataForm.setRangoSeleccionado((RangoMNC) event.getObject());
			int pagina = ((DataTable) event.getSource()).getPage();
			multiSelectionManager.updateSelection(dataForm.getRangoSeleccionado(), pagina, true);
			habilitaDeshabilitaBotones(3);
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Método invocado al deseleccionar una fila de la tabla de Rangos.
	 * 
	 * @param event SelectEvent
	 */
	public void deSeleccionRango(UnselectEvent event) {
		try {
			// Actualizamos la selección múltiple en paginación
			dataForm.setRangoSeleccionado((RangoMNC) event.getObject());
			int pagina = ((DataTable) event.getSource()).getPage();
			multiSelectionManager.updateSelection(dataForm.getRangoSeleccionado(), pagina, false);

			// Devuelve el último registro seleccionado o null
			dataForm.setRangoSeleccionado(multiSelectionManager.getLastRegisterSelected());
			habilitaDeshabilitaBotones(3);
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/** Método invocado al pulsar sobre el botón de implementación inmediata. */
	public void inicializarFechaImplementacion() {

		if (dataForm.isImplementacionInmediata()) {

			dataForm.setFechaImplementacion(FechasUtils.getFechaHoy());
			dataForm.limpiaImplementacion();
			dataForm.setFechaImplCalendario(false);
			dataForm.limpiaReserva();
			dataForm.setFechaFinReserva(new Date());

		} else {
			// La fecha de implementación programada siempre es a partir de mañana.
			dataForm.setFechaImplementacion(FechasUtils.calculaFecha(1, 0, 0));
			dataForm.limpiaImplementacion();
			dataForm.setFechaImplCalendario(true);
		}

		// Actualizamos las fechas del Periodo de Cuarentena.
		actualizarFechaFinReserva();
	}

	/** Valida la fecha de Implementación. */
	public void validarFechaImplementacion() {
		try {
			// La fecha de implementación programada siempre es a partir de mañana.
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

			// Actualizamos las fechas del Periodo de Reserva.
			this.actualizarFechaFinReserva();
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/** Método invocado al pulsar sobre fecha de implementación. */
	public void actualizarFechaFinReserva() {
		// Las validaciones client-side nos aseguran que llegue un valor entero positivo
		int intReserva = Integer.parseInt(dataForm.getPeriodoReserva());
		if (intReserva == 0) {
			dataForm.setFechaFinReserva(dataForm.getFechaImplementacion());
		} else if (intReserva > 0) {
			if (dataForm.getTipoPeriodoReserva().equals(LiberacionForm.TIPO_PERIODO_RESERVA_DIAS)) {
				// Perido de reserva indicado en días.
				dataForm.setFechaFinReserva(
						FechasUtils.calculaFecha(dataForm.getFechaImplementacion(), intReserva, 0, 0));
			} else {
				// Perido de reserva indicado en meses.
				dataForm.setFechaFinReserva(
						FechasUtils.calculaFecha(dataForm.getFechaImplementacion(), 0, intReserva, 0));
			}
		} else {
			MensajesBean.addErrorMsg(MSG_ID, "El periodo de reserva indicado no es válido.", "");
			dataForm.setFechaFinReserva(dataForm.getFechaImplementacion());
			dataForm.setPeriodoReserva(LiberacionForm.PERIODO_BASE_RESERVA);
		}
	}

	/** Método invocado al pulsar sobre fecha de implementación. */
	public void actualizarFechaImplementacion() {
		// Las validaciones client-side nos aseguran que llegue un valor entero positivo
		int intPeriodo = Integer.parseInt(this.dataForm.getPeriodoImplementacion());
		if (intPeriodo == 0) {
			dataForm.setImplementacionInmediata(false);
			inicializarFechaImplementacion();
		} else if (intPeriodo > 0) {
			if (dataForm.getTipoPeriodoImplementacion().equals(LiberacionForm.TIPO_PERIODO_IMPLEMENTACION_DIAS)) {
				// Implementación indicada en días
				dataForm.setFechaImplementacion(FechasUtils.calculaFecha(intPeriodo, 0, 0));
				dataForm.setFechaImplCalendario(false);
			} else if (dataForm.getTipoPeriodoImplementacion()
					.equals(LiberacionForm.TIPO_PERIODO_IMPLEMENTACION_MESES)) {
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
			dataForm.setTipoPeriodoImplementacion(LiberacionForm.TIPO_PERIODO_IMPLEMENTACION_CALENDARIO);
			dataForm.setPeriodoImplementacion(LiberacionForm.PERIODO_BASE_IMPLEMENTACION_CON_RESERVA);
			dataForm.setFechaImplCalendario(true);
		}

		// Actualizamos las fechas del Periodo de Reserva.
		actualizarFechaFinReserva();
	}

	/** Valida la fecha de Implementación. */
	public void validarFechaImpl() {
		try {
			// La fecha de implementación programada siempre es a partir de mañana.
			Calendar calendar = Calendar.getInstance();
			calendar.add(Calendar.DAY_OF_MONTH, 1);

			if (dataForm.getFechaImplementacion() == null) {
				dataForm.setFechaImplementacion(calendar.getTime());
			} else {
				if (dataForm.getFechaImplementacion().before(calendar.getTime())) {
					MensajesBean.addErrorMsg(MSG_ID,
							"La fecha de implementación programada no puede ser igual o inferior al día actual.", "");
					dataForm.setFechaImplementacion(calendar.getTime());
				}
			}
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Aplica las liberaciones seleccionadas por el usuario.
	 * 
	 * @return True si se han aplicado correctamente las liberaciones.
	 */
	private boolean aplicarLiberaciones() {
		try {
			if (validadRangosALiberar()) {
				// Aplicamos la liberaciones solicitadas y reservamos los rangos si es
				// necesario.
				SolicitudLiberacionMnc sol = liberacionFacade.aplicaLiberacionesSolicitadas(solicitud);

				// Asociamos la nueva instancia de solicitud al Wizard
				this.getWizard().setSolicitud(sol);

				// Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de
				// liberaciones para que todas
				// tengan el id ya generado
				solicitud = sol;
				dataForm.getListaLiberaciones().clear();
				dataForm.getListaLiberaciones().addAll(solicitud.getLiberacionesSolicitadas());

				// Continuamos a la siguiente pestaña
				return true;
			}
		} catch (RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}

		return false;
	}

	/**
	 * Aplica las liberaciones seleccionadas por el usuario.
	 * 
	 * @return True si se han aplicado correctamente las liberaciones.
	 */
	private boolean aplicarLiberacionesAlcambioDePestania() {
		try {
			if (validadRangosALiberar()) {
				// Aplicamos la liberaciones solicitadas y reserva de rangos si es necesario.
				SolicitudLiberacionMnc solLib = liberacionFacade.aplicaLiberacionesSolicitadasConEstatus(solicitud);

				// Asociamos la nueva instancia de solicitud al Wizard
				this.getWizard().setSolicitud(solLib);

				// Continuamos a la siguiente pestaña
				return true;
			}
		} catch (RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}

		return false;
	}

	/**
	 * Comprueba que los rangos seleccionados para liberar existen y tienen estatus
	 * disponible.
	 * 
	 * @return True si se pueden aplicar las liberaciones.
	 * @throws Exception En caso de error.
	 */
	private boolean validadRangosALiberar() throws Exception {

		// Antes de aplicar las liberaciones comprobamos que todos los rangos sigan
		// con status 'Asignado'
		List<String> avisosDisponibilidad = new ArrayList<String>();
		List<String> avisosEstatus = new ArrayList<String>();
		boolean existeRango = true;
		boolean statusAsignado = true;
		String status = null;

		for (LiberacionSolicitadaMnc libSol : solicitud.getLiberacionesSolicitadas()) {
			existeRango = true;
			statusAsignado = true;

			if (libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {

				// Rango seleccionado para ceder completo
				RangoMNC rango = liberacionFacade.getRangosMnc(libSol.getMnc(), libSol.getMsinInicio(),
						libSol.getProveedor());

				if (rango != null) {
					if (!rango.getEstatusRangoMNC().getIdEstatusRango().equals(EstadoRango.ASIGNADO)) {
						// Si esta Reservado puede ser de ésta misma solicitud por ser una
						// implementación
						// no inmediata
						if (rango.getEstatusRangoMNC().getIdEstatusRango().equals(EstadoRango.RESERVADO)) {
							if (rango.getConsecutivoAsignacion().intValue() != solicitud.getId().intValue()) {
								statusAsignado = false;
								status = rango.getEstatusRangoMNC().getDescripcion();
							}
						} else {
							statusAsignado = false;
							status = rango.getEstatusRangoMNC().getDescripcion();
						}
					}
				} else {
					existeRango = false;
				}

			}

			if (!existeRango) {
				StringBuffer sbAviso = new StringBuffer();
				sbAviso.append("Asignatario: ").append(libSol.getProveedor().getNombreCorto());
				sbAviso.append(", MCC: ").append(libSol.getMnc().getMcc());
				sbAviso.append(", MNC: ").append(libSol.getMnc());
				sbAviso.append(", Inicio: ").append(libSol.getMsinInicio());
				sbAviso.append(", Final: ").append(libSol.getMsinFinal()).append("<br>");
				avisosDisponibilidad.add(sbAviso.toString());
			}

			if (!statusAsignado) {
				StringBuffer sbAviso = new StringBuffer();
				sbAviso.append("Asignatario: ").append(libSol.getProveedor().getNombreCorto());
				sbAviso.append(", MCC: ").append(libSol.getMnc().getMcc());
				sbAviso.append(", MNC: ").append(libSol.getMnc());
				sbAviso.append(", Inicio: ").append(libSol.getMsinInicio());
				sbAviso.append(", Final: ").append(libSol.getMsinFinal());
				sbAviso.append(", Estatus: ").append(status).append("<br>");
				avisosEstatus.add(sbAviso.toString());
			}
		}

		// Avisos de rangos que ya no existen y no se pueden ceder
		if (!avisosDisponibilidad.isEmpty()) {
			StringBuffer sbAviso = new StringBuffer();
			sbAviso.append("Los siguientes rangos han sido modificados o desasignados:<br>");
			for (String aviso : avisosDisponibilidad) {
				sbAviso.append(aviso);
			}
			MensajesBean.addErrorMsg(MSG_ID, sbAviso.toString(), "");
		}

		// Avisos de rangos que ya no tienen estatus 'Asignado'
		if (!avisosEstatus.isEmpty()) {
			StringBuffer sbAviso = new StringBuffer();
			sbAviso.append("Los siguientes rangos han cambiado de estatus:<br>");
			for (String aviso : avisosEstatus) {
				sbAviso.append(aviso);
			}
			MensajesBean.addErrorMsg(MSG_ID, sbAviso.toString(), "");
		}

		// Si no hay avisos, continuamos con la Cesión
		return (avisosEstatus.isEmpty() && avisosDisponibilidad.isEmpty());
	}

	/**
	 * Comprueba que el rango seleccionado para agregar como liberación no exista ya
	 * en la tabla de liberaciones solicitadas.
	 * 
	 * @return True si se puede agregar el rango para liberación
	 * @throws Exception en caso de error
	 */
	private boolean validarLiberacionExistente() throws Exception {
		log.debug("Entra a validarLiberacionExistente------------------");
		List<RangoMNC> rangosEnLiberacion = new ArrayList<RangoMNC>();
		for (RangoMNC rango : multiSelectionManager.getRegistrosSeleccionados()) {
			log.debug("datos del multis manager" + rango.getId().getIdMNC());
			LiberacionSolicitadaMnc libSolTemp = this.getLiberacionSolicitadaFromRango(rango);
			if (arrayContains(dataForm.getListaLiberaciones(), libSolTemp)) {
				rangosEnLiberacion.add(rango);
			}
		}

		if (!rangosEnLiberacion.isEmpty()) {
			StringBuffer sb = new StringBuffer();
			sb.append("No es posible agregar los rangos seleccionados. ");
			sb.append("Lo siguientes rangos ya existen para liberación:<br>");
			for (RangoMNC rango : rangosEnLiberacion) {
				sb.append("MCC: ").append(rango.getId().getIdMCC());
				sb.append(", MNC: ").append(rango.getId().getIdMNC());
				sb.append(", Inicio: ").append(rango.getMsinInicio());
				sb.append(", Final: ").append(rango.getMsinFin()).append("<br>");
			}
			MensajesBean.addErrorMsg(MSG_ID, sb.toString(), "");
			log.debug("Rangos vacíos");
			return false;
		} else {
			log.debug("Rangos llenos");
			return true;
		}
	}

	/**
	 * Crea un objeto LiberacionSolicitada con base en la información de un Rango.
	 * 
	 * @param pRango Rango con la información de la liberación.
	 * @return LiberacionSolicitadaNng
	 * @throws Exception en caso de error.
	 */
	private LiberacionSolicitadaMnc getLiberacionSolicitadaFromRango(RangoMNC pRango) throws Exception {
		LiberacionSolicitadaMnc ls = new LiberacionSolicitadaMnc();

		// Liberacion Solicitada
		ls.setId(null); // Hasta que no se guarda no se obtiene un Id
		ls.setProveedor(pRango.getAsignatario());
		ls.setMnc(pRango.getMnc());
		ls.setMsinInicio(pRango.getMsinInicio().toString());
		ls.setMsinFinal(pRango.getMsinFin().toString());
		ls.setSolicitudLiberacionMnc(solicitud);

		// Información de la solicitud de asignación.
		ls.setNumOficioAsigMnc(pRango.getOficioAsignacion());
		ls.setFechaAsignacion(pRango.getFechaAsignacion());
		ls.setConsecutivoAsignacion(pRango.getConsecutivoAsignacion());

		// IMPLEMENTACION
		ls.setFechaLiberacion(FechasUtils.parseFecha(dataForm.getFechaImplementacion()));
		ls.setPeriodoImplementacion(dataForm.getPeriodoImplementacion());
		if (dataForm.getTipoPeriodoImplementacion() != null) {
			if (dataForm.getTipoPeriodoImplementacion().equalsIgnoreCase("Programada"))
				ls.setTipoPeriodoImplementacion('P');
			else
				ls.setTipoPeriodoImplementacion('I');
		}
		// RESERVA
		if (!StringUtils.isEmpty(dataForm.getPeriodoReserva()) && Integer.valueOf(dataForm.getPeriodoReserva()) > 0) {
			ls.setFechaFinReserva(FechasUtils.parseFecha(dataForm.getFechaFinReserva()));
			ls.setPeriodoReserva(dataForm.getPeriodoReserva());

			if (dataForm.getTipoPeriodoReserva() != null) {
				if (dataForm.getTipoPeriodoReserva().equalsIgnoreCase("Programada"))
					ls.setTipoPeriodoReserva('P');
				else
					ls.setTipoPeriodoReserva('I');
			}

		}

		// Fecha de Implementación
		ls.setFechaLiberacion(FechasUtils.parseFecha(dataForm.getFechaImplementacion()));

		// Estado Reservado para su posterior liberación.
		EstadoLiberacionSolicitada els = new EstadoLiberacionSolicitada();
		els.setCodigo(EstadoLiberacionSolicitada.PENDIENTE);
		ls.setEstatus(els);

		return ls;
	}

	/**
	 * Indica si una lista contiene una LiberacionSolicitadaNng sin usar los métos
	 * Equals de Object.
	 * 
	 * @param list Lista de objetos LiberacionSolicitadaNng
	 * @param ls   LiberacionSolicitadaNng a comparar
	 * @return True si la LiberacionSolicitadaNng esta en la lista
	 * @throws Exception en caso de error
	 */
	private boolean arrayContains(List<LiberacionSolicitadaMnc> list, LiberacionSolicitadaMnc ls) throws Exception {

		// Cuando se guardan los cambios las LiberacionesSolicitadas tienen otra
		// instancia diferente dada
		// por JPA y, por lo tanto, no se pueden comparar con las almacenadas en la
		// lista interna. Es necesario
		// comparar por los campos clave para saber si nos estamos refiriendo a la
		// misma.

		for (LiberacionSolicitadaMnc libSol : list) {
			if (libSol.getMnc().getMcc().getIdMcc().intValue() == ls.getMnc().getMcc().getIdMcc().intValue()
					&& libSol.getMnc().getId().getIdMNC().intValue() == ls.getMnc().getId().getIdMNC().intValue()
					&& libSol.getMsinInicio().equals(ls.getMsinInicio())) {
				return true;
			}
		}
		return false;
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
	 * @return dataForm
	 */
	public LiberacionForm getDataForm() {
		return dataForm;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return solicitud
	 */
	public SolicitudLiberacionMnc getSolicitud() {
		return solicitud;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudLiberacionMnc solicitud) {
		this.solicitud = solicitud;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return libSolSeleccionada
	 */
	public LiberacionSolicitadaMnc getLibSolSeleccionada() {
		return libSolSeleccionada;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param libSolSeleccionada the libSolSeleccionada to set
	 */
	public void setLibSolSeleccionada(LiberacionSolicitadaMnc libSolSeleccionada) {
		this.libSolSeleccionada = libSolSeleccionada;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return rangoMncModel
	 */
	public RangoMncLazyModel getRangoMncModel() {
		return rangoMncModel;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param rangoMncModel the rangoMncModel to set
	 */
	public void setRangoMncModel(RangoMncLazyModel rangoMncModel) {
		this.rangoMncModel = rangoMncModel;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return filtros
	 */
	public FiltroBusquedaRangosMnc getFiltros() {
		return filtros;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param filtros the filtros to set
	 */
	public void setFiltros(FiltroBusquedaRangosMnc filtros) {
		this.filtros = filtros;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param dataForm the dataForm to set
	 */
	public void setDataForm(LiberacionForm dataForm) {
		this.dataForm = dataForm;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return multiSelectionManager
	 */
	public MultiSelectionOnLazyModelManager<RangoMNC> getMultiSelectionManager() {
		return multiSelectionManager;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param multiSelectionManager the multiSelectionManager to set
	 */
	public void setMultiSelectionManager(MultiSelectionOnLazyModelManager<RangoMNC> multiSelectionManager) {
		this.multiSelectionManager = multiSelectionManager;
	}

}
