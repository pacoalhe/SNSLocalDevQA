package mx.ift.sns.web.backend.ng.redistribucion.cambioido.tabs;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.SolicitudIntegracionCIRIdoNn;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoContacto;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/** Clase de soporte para la pestaña de 'Generales' para el trámite de Cambio de IDO para NN en los Wizard. */
public class GeneralesCambioIDOTab extends TabWizard {

	/** Serialización. */
	private static final long serialVersionUID = 559507053832273502L;

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(GeneralesCambioIDOTab.class);

	/** Id del campo de errores. */
    private static final String MSG_ID = "MSG_GeneralesCambioIDONn";

    /** Información de la petición de Solicitud. */
    private SolicitudIntegracionCIRIdoNn solicitud;

    /** Lista de proveedores disponibles para seleccionar. */
    private List<Proveedor> listaProveedores;

    /** Lista de representantes legales del proveedor. */
    private List<Contacto> listaRepresentantes;

    /** Lista de valores para la clasificación archivistica que provienen del catálogo de CAT_CLASIFICACION_ARCHIVISTICA */
    private List<ClasificacionArchivistica> listaClasificacionArchivistica;

    /** Indica si existen movimientos para el trámite. */
    private boolean solicitudIniciada;

    /** Indica si se se ha de habilitar el botón de 'Guardar'. */
    private boolean salvarHabilitado;
    
    /** Indica si se ha de expandir el panel de información de Proveedor. */
    private boolean expandirPST;
    
    /** Indica si se ha de expandir el panel de información de Represenatante Legal. */
    private boolean expandirRepresentante;


    /** Servicio de Numeración Geográfica. */
    private INumeracionGeograficaService ngService;


    public GeneralesCambioIDOTab(Wizard pWizard, INumeracionGeograficaService ngService) {

        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);
        setIdMensajes(MSG_ID);
        
        // Asociamos el Facade de Servicios.
        this.ngService = ngService;
	}

    @Override
    public void cargaValoresIniciales() {

        try {

        	// Asociamos la solicitud que usaremos en todo el Wizard
            solicitud = (SolicitudIntegracionCIRIdoNn) getWizard().getSolicitud();

            // Cargamos el combo de proveedores
            listaProveedores = ngService.findAllProveedores();
            
            // Catálogo de Clasificaciones Archivisticas
            listaClasificacionArchivistica = ngService.findAllClasificacionesArchivisticas();

            // Iniciamos valores
            listaRepresentantes = new ArrayList<>(1);
            solicitudIniciada = false;
            salvarHabilitado = false;
            expandirPST = false;
            expandirRepresentante = false;

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0004));
        }
    }

	@Override
	public boolean isAvanzar() {

		boolean r = false;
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

        return r;
	}

	@Override
	public void actualizaCampos() {

		try {

			// Asociamos la solicitud que usaremos en todo el Wizard
            solicitud = (SolicitudIntegracionCIRIdoNn) getWizard().getSolicitud();

            // Habilitamos el Botón de Guardar
            this.habilitarSalvarBoton();
            
            // Representantes
            if (solicitud.getProveedorSolicitante() != null) {
            	
            	listaRepresentantes = ngService.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());

            	expandirPST = true;

            } else {

            	salvarHabilitado = false;
            	expandirPST = false;
            }
			

			// Deshabilitamos el combo de selección de proveedor si ya se han grabado movimientos.
	        if (solicitud.getIntegracionesSolicitadasNNacionales() != null) {
	            solicitudIniciada = (!solicitud.getIntegracionesSolicitadasNNacionales().isEmpty());
	        }

		} catch (Exception e) {
            LOGGER.error("Error inesperado en actualizaCampos", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
	}

	@Override
	public void resetTab() {

		if (this.isIniciado()) {
			solicitud = null;
	        solicitudIniciada = false;
	        salvarHabilitado = false;
            listaRepresentantes.clear();
            expandirPST = false;
            expandirRepresentante = false;
		}
	}

	/** Habilita el boton de guardar. */
    public void habilitarSalvarBoton() {

        salvarHabilitado = false;

        if (solicitud.getProveedorSolicitante() != null 
        && solicitud.getFechaSolicitud() != null
        && solicitud.getRepresentanteLegal() != null) {
                salvarHabilitado = true;
        }
    }

    /** Acciones al seleccionar el proveedor. */
    public void seleccionProveedor() {

    	// Representantes
        listaRepresentantes = ngService.getRepresentantesLegales(
                TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());

        expandirPST = true;
        solicitud.setRepresentanteLegal(null);
    	this.habilitarSalvarBoton();
    }

    /** Método invocado al seleccionar un tipo de representante del combo de representantes legales. */
    public void seleccionRepresentante() {

    	expandirRepresentante = (solicitud.getRepresentanteLegal() != null);
    	expandirPST = false;
    	this.habilitarSalvarBoton();
    }

    /**
     * Método invocado al salir de la modal de Edición de Proveedores para actualizar el formulario con los cambios.
     */
    public void actualizarEdicionProveedor() {

    	try {

            // Se actualiza la lista de proveedores
            listaProveedores = ngService.findAllProveedores();

            if (solicitud.getProveedorSolicitante() != null) {
                // Actualizamos el Proveedor Seleccionado
                int index = listaProveedores.indexOf(solicitud.getProveedorSolicitante());
                solicitud.setProveedorSolicitante(listaProveedores.get(index));

                // Se actualiza la Lista de Reprensentantes
                listaRepresentantes = ngService.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());

                // Actualizamos el representante Legal seleccionado
                if (solicitud.getRepresentanteLegal() != null) {
                    index = listaRepresentantes.indexOf(solicitud.getRepresentanteLegal());
                    solicitud.setRepresentanteLegal(listaRepresentantes.get(index));
                }
            }

            MensajesBean.addInfoMsg(MSG_ID, "Información de Proveedor y Representantes Legales actualizada", "");

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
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

    /**
     * Guarda los cambios realizados hasta el momento en el trámite.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {

    	try {

            if (!validaGeneral()) {
            	return false;
            }

            // Solicitud en trámite
            EstadoSolicitud estado = new EstadoSolicitud();
            estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
            solicitud.setEstadoSolicitud(estado);

            // Tipo de Solicitud de Cambio de IDO
            if (solicitud.getTipoSolicitud() == null) {
                TipoSolicitud tipoSol = new TipoSolicitud();
                tipoSol.setCdg(TipoSolicitud.INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDO_IDD_NN);
                solicitud.setTipoSolicitud(tipoSol);
            }

            solicitud = ngService.saveSolicitudCambioIdo(solicitud);

            // Actualizamos la nueva instancia en el Wizard padre.
            getWizard().setSolicitud(solicitud);
            setGuardado(true);
            return true;

        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
            return false;
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            return false;
        }
    }

    /**
     * Valida los datos de la pestaña.
     * @return true/false
     */
    private boolean validaGeneral() {

        boolean fechaCorrecta = true;
        Date fechaHoy = new Date();

        if (solicitud.getFechaSolicitud() != null) {
            if (solicitud.getFechaSolicitud().after(fechaHoy)) {
                MensajesBean.addErrorMsg(MSG_ID,
                        MensajesBean.getTextoResource("manual.generales.error.fechasol.menor"), "");
                fechaCorrecta = false;
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID,
                    MensajesBean.getTextoResource("manual.generales.error.fechasol.required"), "");
            fechaCorrecta = false;
        }
 
        return (fechaCorrecta);
    }

	/**
	 * @return the solicitud
	 */
	public SolicitudIntegracionCIRIdoNn getSolicitud() {
		return solicitud;
	}

	/**
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudIntegracionCIRIdoNn solicitud) {
		this.solicitud = solicitud;
	}

	/**
	 * @return the listaProveedores
	 */
	public List<Proveedor> getListaProveedores() {
		return listaProveedores;
	}

	/**
	 * @return the listaClasificacionArchivistica
	 */
	public List<ClasificacionArchivistica> getListaClasificacionArchivistica() {
		return listaClasificacionArchivistica;
	}

	/**
	 * @return the listaRepresentantes
	 */
	public List<Contacto> getListaRepresentantes() {
		return listaRepresentantes;
	}

	/**
	 * @return the solicitudIniciada
	 */
	public boolean isSolicitudIniciada() {
		return solicitudIniciada;
	}

	/**
	 * @return the salvarHabilitado
	 */
	public boolean isSalvarHabilitado() {
		return salvarHabilitado;
	}

	/**
	 * @return the expandirPST
	 */
	public boolean isExpandirPST() {
		return expandirPST;
	}

	/**
	 * @return the expandirRepresentante
	 */
	public boolean isExpandirRepresentante() {
		return expandirRepresentante;
	}

	
}
