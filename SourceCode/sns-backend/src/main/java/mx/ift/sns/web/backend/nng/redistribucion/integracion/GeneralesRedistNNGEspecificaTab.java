package mx.ift.sns.web.backend.nng.redistribucion.integracion;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.nng.TipoAsignacion;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoContacto;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;
import mx.ift.sns.modelo.solicitud.TipoNumeracionSol;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.ApplicationException;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/**
 * Clase que implementa la pestaña de Datos Generales de una integración NNG.
 * 
 * @author MAVO
 *
 */
public class GeneralesRedistNNGEspecificaTab extends TabWizard {

	/**
	 * Identificador único de objeto de clase
	 */
	private static final long serialVersionUID = -4551250173272715121L;
	/** logger de la clase. */
	private static final Logger logger = LoggerFactory.getLogger(GeneralesRedistNNGEspecificaTab.class);

	/** Id del campo de errores. */
	private static final String MSG_ID = "MSG_Generales";
	/** Constantes estáticas para identificar tipo de código **/
	private static final int codigoIdo = 1;
	private static final int codigoIda = 2;

	/** Servicio de Numeración No Geográfica. */
	private INumeracionNoGeograficaFacade nngFacade;

	/** Solicitud de integración. */
	private SolicitudIntegracionCIR solicitud;

	/** Lista de proveedores disponibles para seleccionar. */
	private List<Proveedor> listaProveedores;

	/** Lista de representantes legales del proveedor. */
	private List<Contacto> listaRepresentantes;

	/**
	 * Lista de valores para la clasificación archivistica que provienen del
	 * catálogo de CAT_CLASIFICACION_ARCHIVISTICA
	 */
	private List<ClasificacionArchivistica> listaClasificacionArchivistica;

	/** Indica si se ha de expandir el panel de información de Proveedor. */
	private boolean expandirPST = false;

	/**
	 * Indica si se ha de expandir el panel de información de Represenatante Legal.
	 */
	private boolean expandirRepresentante = false;

	/** Indica si se se ha de habilitar el botón de 'Guardar'. */
	private boolean salvarHabilitado = false;

	/**
	 * Muestra los campos de identificación de un Proveedor de Tipo
	 * 'Comercializadora'.
	 */
	private boolean pstComercializadora = false;

	/**
	 * Muestra los campos de identificación de un Proveedor de Tipo 'Concesionario'.
	 */
	private boolean pstConcesionario = false;

	/** Indica si se puede modificar el tipo de asignacion. */
	private boolean modificarTipo = false;

	/** Lista de tipos de asignacion. */
	private List<TipoAsignacion> listaTipoAsignacion;

	/** Indica si existen movimientos para el trámite. */
	private boolean solicitudIniciada = false;

	ClasificacionArchivistica clasif;

	/**
	 * Constructor de la clase para el tab/pestaña de 'Generales'.
	 * 
	 * @param pWizard Wizard
	 * @param facade  INumeracionNoGeograficaFacade
	 */
	public GeneralesRedistNNGEspecificaTab(Wizard pWizard, INumeracionNoGeograficaFacade facade) {
		try {
			logger.debug("Entra al constructor del GeneralesRedistNNGEspecificaTab");
			// Asociamos el Wizard padre a la pestaña que reprsenta este Tab
			setWizard(pWizard);
			setIdMensajes(MSG_ID);

			// Asociamos la solicitud que usaremos en todo el Wizard
			solicitud = (SolicitudIntegracionCIR) getWizard().getSolicitud();

			// Asociamos el Servicio
			nngFacade = facade;

			// Iniciamos valores
			listaRepresentantes = new ArrayList<Contacto>(1);

			// Catálogo de Clasificaciones Archivisticas
			listaClasificacionArchivistica = nngFacade.findAllClasificacionesArchivisticas();
			agregaClasificacionDefault(solicitud);

			// Cargamos el combo de proveedores
			if (solicitud.getIdTipoCodigo().getTipoCodigo().equalsIgnoreCase(CatalogoTipoCodigo.IDO_STR)) {
				logger.debug("----ESPECIFICA QUE CARGARÁ LOS PROVEEDORES DE IDO");
				listaProveedores = nngFacade.findProveedoresByTipoCodigo(codigoIdo);
			} else {
				logger.debug("----ESPECIFICA QUE CARGARÁ LOS PROVEEDORES DE IDA");
				listaProveedores = nngFacade.findProveedoresByTipoCodigo(codigoIda);
			}

			expandirPST = false;
			expandirRepresentante = false;
			salvarHabilitado = false;
			pstComercializadora = false;
			pstConcesionario = false;

		} catch (Exception e) {
			logger.error(e.getMessage());
			throw new ApplicationException();
		}
	}

	@Override
	public boolean isAvanzar() {

		boolean r = false;

		// Si el tab no está habilitado para edición permitimos pasar
		// directamente a la siguiente pestaña.
		logger.debug("Entró a isAvanzar" + isTabHabilitado());
		if (isTabHabilitado()) {

			if (isGuardado() || solicitud.getId() != null) {
				r = validaGeneral();
			} else {
				this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0008));

				r = false;
			}
		} else {
			// No se puede tocar el tab, dejamos pasar a la siguiente
			// pestaña.
			r = true;
		}

		logger.debug("pasa a la siguiente pestaña:", r);

		return r;
	}

	private void agregaClasificacionDefault(SolicitudIntegracionCIR solicitud) {
		clasif = new ClasificacionArchivistica();
		clasif.setId(ClasificacionArchivistica.INTEGRACION_CIR_IDO);
		solicitud.setClasificacionArchivistica(clasif);
	}

	@Override
	public void actualizaCampos() {
		try {
			solicitud = (SolicitudIntegracionCIR) getWizard().getSolicitud();
			logger.debug("Entró a generales del módulo de integracion específica de "
					+ solicitud.getIdTipoCodigo().getTipoCodigo());
			agregaClasificacionDefault(solicitud);

			// Representantes
			if (solicitud.getProveedorSolicitante() != null) {
				listaRepresentantes = nngFacade.getRepresentantesLegales(TipoContacto.REPRESENTANTE_LEGAL,
						solicitud.getProveedorSolicitante().getId());

				// Referencia de Solicitud
				salvarHabilitado = (!StringUtils.isEmpty(this.solicitud.getReferencia()));

				// Tipo de Proveedor
				String tipoProveedor = solicitud.getProveedorSolicitante().getTipoProveedor().getCdg();
				pstComercializadora = (tipoProveedor.equals(TipoProveedor.COMERCIALIZADORA));
				pstConcesionario = ((tipoProveedor.equals(TipoProveedor.CONCESIONARIO))
						|| (tipoProveedor.equals(TipoProveedor.AMBOS)));

				// Bloque de información de Proveedor
				expandirPST = true;

				modificarTipo = solicitud.getIntegracionesSolicitadas().isEmpty()
						|| solicitud.getIdTipoNumeracion() == null;

			} else {
				pstComercializadora = false;
				pstConcesionario = false;
				salvarHabilitado = false;
				expandirPST = false;
			}

			// Deshabilitamos el combo de selección de proveedor si ya se han grabado
			// movimientos.
			if (solicitud.getIntegracionesSolicitadas() != null) {
				solicitudIniciada = (!solicitud.getIntegracionesSolicitadas().isEmpty());
			}
			// Habilitamos el botón de guardar.
			this.habilitarSalvarBoton();

		} catch (Exception e) {
			logger.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	@Override
	public void resetTab() {
		solicitud = new SolicitudIntegracionCIR();
		setGuardado(false);
		listaRepresentantes = new ArrayList<Contacto>(1);
		expandirPST = false;
		expandirRepresentante = false;
		salvarHabilitado = false;
		pstComercializadora = false;
		pstConcesionario = false;
		modificarTipo = false;
		solicitudIniciada = false;
		ClasificacionArchivistica clasif = new ClasificacionArchivistica();
		clasif.setId(ClasificacionArchivistica.INTEGRACION_CIR_IDO);
		solicitud.setClasificacionArchivistica(clasif);
	}

	/**
	 * Método invocado al salir de la modal de Edición de Proveedores para
	 * actualizar el formulario con los cambios.
	 */
	public void actualizarEdicionProveedor() {
		try {
			// Se actualiza la lista de proveedores
			listaProveedores = nngFacade.findAllProveedores();

			if (solicitud.getProveedorSolicitante() != null) {
				// Actualizamos el Proveedor Seleccionado
				int index = listaProveedores.indexOf(solicitud.getProveedorSolicitante());
				solicitud.setProveedorSolicitante(listaProveedores.get(index));

				// Se actualiza la Lista de Reprensentantes
				listaRepresentantes = nngFacade.getRepresentantesLegales(TipoContacto.REPRESENTANTE_LEGAL,
						solicitud.getProveedorSolicitante().getId());

				// Actualizamos el representante Legal seleccionado
				if (solicitud.getRepresentanteLegal() != null) {
					index = listaRepresentantes.indexOf(solicitud.getRepresentanteLegal());
					solicitud.setRepresentanteLegal(listaRepresentantes.get(index));
				}
			}

			MensajesBean.addInfoMsg(MSG_ID, "Información de Proveedor y Representantes Legales actualizada", "");

		} catch (Exception e) {
			logger.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
	}

	/**
	 * Acciones al seleccionar el proveedor.
	 */
	public void seleccionProveedor() {
		if (validaProveedor()) {
			// Representantes
			listaRepresentantes = nngFacade.getRepresentantesLegales(TipoContacto.REPRESENTANTE_LEGAL,
					solicitud.getProveedorSolicitante().getId());

			// Tipo de Proveedor
			String tipoProveedor = solicitud.getProveedorSolicitante().getTipoProveedor().getCdg();
			pstComercializadora = (tipoProveedor.equals(TipoProveedor.COMERCIALIZADORA));
			pstConcesionario = ((tipoProveedor.equals(TipoProveedor.CONCESIONARIO))
					|| (tipoProveedor.equals(TipoProveedor.AMBOS)));

			// Bloque de información de Proveedor
			expandirPST = true;
			solicitud.setRepresentanteLegal(null);

			habilitarSalvarBoton();
		} else {
			solicitud.setProveedorSolicitante(null);
		}
	}

	/**
	 * Método invocado al seleccionar un tipo de representante del combo de
	 * representantes legales.
	 */
	public void seleccionRepresentante() {
		expandirRepresentante = (solicitud.getRepresentanteLegal() != null);
		expandirPST = false;
		habilitarSalvarBoton();

	}

	/**
	 * Habilita el boton de guardar.
	 */
	public void habilitarSalvarBoton() {
		salvarHabilitado = false;
		if (solicitud.getProveedorSolicitante() != null && solicitud.getFechaSolicitud() != null
				&& solicitud.getRepresentanteLegal() != null) {
			salvarHabilitado = true;

		}

	}

	/**
	 * Guarda los cambios realizados hasta el momento en el trámite.
	 * 
	 * @return 'True' si se ha podido guardar correctamente.
	 */
	private boolean guardarCambios() {
		try {
			logger.debug("Entró a guardarCambios");
			agregaClasificacionDefault(solicitud);
			if (validaGeneral()) {
				if (solicitud.getEstadoSolicitud() == null) {
					// Solicitud en trámite
					EstadoSolicitud estado = new EstadoSolicitud();
					estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);

					TipoNumeracionSol tipoNumeracion = new TipoNumeracionSol();
					tipoNumeracion.setIdTipoNumeracion(TipoNumeracionSol.NNGESPECIFICA);
					solicitud.setIdTipoNumeracion(tipoNumeracion);
					solicitud.setEstadoSolicitud(estado);

					// CatalogoTipoCodigo tipoCodigo = new CatalogoTipoCodigo();
					// tipoCodigo.setId(new BigDecimal(CatalogoTipoCodigo.IDO_ID));
					// solicitud.setIdTipoCodigo(tipoCodigo);
				}
				solicitud = nngFacade.saveSolicitudCIR(solicitud);

				// Actualizamos la nueva instancia en el Wizard padre.
				getWizard().setSolicitud(solicitud);
				setGuardado(true);

				return true;
			} else {
				return false;
			}
		} catch (RegistroModificadoException rme) {
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
			return false;
		} catch (Exception e) {
			logger.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
			return false;
		}
	}

	/**
	 * Método invocado al pulsar sobre el botón 'Guardar'.
	 */
	public void guardarCambiosManual() {
		// Guardamos los cambios realizados en la solicitud.
		logger.debug("Entró a guardar cambios manual");
		if (this.guardarCambios()) {
			// Mensaje de información al usuario.
			StringBuffer sBuf = new StringBuffer();
			sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.guardar")).append(" ");
			sBuf.append(solicitud.getId());
			MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
		}
	}

	/**
	 * Valida los datos de la pestaña.
	 * 
	 * @return true/false
	 */
	private boolean validaGeneral() {
		boolean fechaCorrecta = true;
		Date fechaHoy = new Date();
		logger.debug("Entró a validaGeneral ");
		if (solicitud.getFechaSolicitud() != null) {

			if (solicitud.getFechaSolicitud().after(fechaHoy)) {
				MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.error.fechasol.menor"),
						"");
				fechaCorrecta = false;
			}
		} else {
			MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.error.fechasol.required"),
					"");
			fechaCorrecta = false;
		}

		return validaProveedor() && fechaCorrecta;
	}

	/**
	 * Valida el proveedor seleccionado.
	 * 
	 * @return boolean
	 */
	private boolean validaProveedor() {

		boolean proveedorCorrecto = true;

		if (solicitud.getProveedorSolicitante() != null) {
			if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.CONCESIONARIO)) {
				if (solicitud.getProveedorSolicitante().getBcd() == null) {
					proveedorCorrecto = false;
					MensajesBean.addErrorMsg(MSG_ID, "El proveedor seleccionado no tiene BCD", "");
				}
			} else if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg()
					.equals(TipoProveedor.COMERCIALIZADORA)) {
				if (solicitud.getProveedorSolicitante().getIda() == null
						|| !nngFacade.existeConcesionarioConvenioConBcd(solicitud.getProveedorSolicitante())) {
					MensajesBean.addErrorMsg(MSG_ID,
							"El PST seleccionado no tiene IDA o no tiene un convenio con un concesionario con BCD", "");
				}
			} else if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.AMBOS)) {
				if (solicitud.getProveedorSolicitante().getBcd() == null) {
					proveedorCorrecto = false;
					MensajesBean.addErrorMsg(MSG_ID, "El proveedor seleccionado no tiene BCD", "");
				}
			}
		} else {
			proveedorCorrecto = false;
		}
		return proveedorCorrecto;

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
	 * @return solicitud
	 */
	public SolicitudIntegracionCIR getSolicitud() {
		return solicitud;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaProveedores
	 */
	public List<Proveedor> getListaProveedores() {
		return listaProveedores;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaRepresentantes
	 */
	public List<Contacto> getListaRepresentantes() {
		return listaRepresentantes;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaClasificacionArchivistica
	 */
	public List<ClasificacionArchivistica> getListaClasificacionArchivistica() {
		return listaClasificacionArchivistica;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return expandirPST
	 */
	public boolean isExpandirPST() {
		return expandirPST;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return expandirRepresentante
	 */
	public boolean isExpandirRepresentante() {
		return expandirRepresentante;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return salvarHabilitado
	 */
	public boolean isSalvarHabilitado() {
		return salvarHabilitado;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return pstComercializadora
	 */
	public boolean isPstComercializadora() {
		return pstComercializadora;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return pstConcesionario
	 */
	public boolean isPstConcesionario() {
		return pstConcesionario;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return modificarTipo
	 */
	public boolean isModificarTipo() {
		return modificarTipo;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaTipoAsignacion
	 */
	public List<TipoAsignacion> getListaTipoAsignacion() {
		return listaTipoAsignacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return solicitudIniciada
	 */
	public boolean isSolicitudIniciada() {
		return solicitudIniciada;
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
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudIntegracionCIR solicitud) {
		this.solicitud = solicitud;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaProveedores the listaProveedores to set
	 */
	public void setListaProveedores(List<Proveedor> listaProveedores) {
		this.listaProveedores = listaProveedores;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaRepresentantes the listaRepresentantes to set
	 */
	public void setListaRepresentantes(List<Contacto> listaRepresentantes) {
		this.listaRepresentantes = listaRepresentantes;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaClasificacionArchivistica the listaClasificacionArchivistica to
	 *                                       set
	 */
	public void setListaClasificacionArchivistica(List<ClasificacionArchivistica> listaClasificacionArchivistica) {
		this.listaClasificacionArchivistica = listaClasificacionArchivistica;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param expandirPST the expandirPST to set
	 */
	public void setExpandirPST(boolean expandirPST) {
		this.expandirPST = expandirPST;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param expandirRepresentante the expandirRepresentante to set
	 */
	public void setExpandirRepresentante(boolean expandirRepresentante) {
		this.expandirRepresentante = expandirRepresentante;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param salvarHabilitado the salvarHabilitado to set
	 */
	public void setSalvarHabilitado(boolean salvarHabilitado) {
		this.salvarHabilitado = salvarHabilitado;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param pstComercializadora the pstComercializadora to set
	 */
	public void setPstComercializadora(boolean pstComercializadora) {
		this.pstComercializadora = pstComercializadora;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param pstConcesionario the pstConcesionario to set
	 */
	public void setPstConcesionario(boolean pstConcesionario) {
		this.pstConcesionario = pstConcesionario;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param modificarTipo the modificarTipo to set
	 */
	public void setModificarTipo(boolean modificarTipo) {
		this.modificarTipo = modificarTipo;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaTipoAsignacion the listaTipoAsignacion to set
	 */
	public void setListaTipoAsignacion(List<TipoAsignacion> listaTipoAsignacion) {
		this.listaTipoAsignacion = listaTipoAsignacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param solicitudIniciada the solicitudIniciada to set
	 */
	public void setSolicitudIniciada(boolean solicitudIniciada) {
		this.solicitudIniciada = solicitudIniciada;
	}

}
