package mx.ift.sns.web.backend.mnc.asignacion.tabs;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.mnc.SolicitudAsignacionMNC;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoContacto;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.mnc.ICodigoMNCFacade;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/** Clase de soporte para la pestaña de 'Generales' para el trámite de Asignación MNC en los Wizard. */
public class GeneralesAsignacionMNCTab extends TabWizard {

	/** Serialización. */
	private static final long serialVersionUID = 3748962983290943529L;

	/** Id del campo de errores. */
    private static final String MSG_ID = "MSG_GeneralesAsignacion";
    
    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(GeneralesAsignacionMNCTab.class);

    /** Información de la petición de Solicitud. */
    private SolicitudAsignacionMNC solicitud;
    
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
    
    /** Facade de Servicios para Códigos de Red Movil. */
    private ICodigoMNCFacade mncFacade;
	
	
	public GeneralesAsignacionMNCTab(Wizard pWizard, ICodigoMNCFacade mncFacade) {

        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);
        setIdMensajes(MSG_ID);
        
        // Asociamos el Facade de Servicios.
        this.mncFacade = mncFacade;
	}

	@Override
    public void cargaValoresIniciales() {

        try {

        	// Asociamos la solicitud que usaremos en todo el Wizard
            solicitud = (SolicitudAsignacionMNC) getWizard().getSolicitud();

            // Cargamos el combo de proveedores
            listaProveedores = mncFacade.findAllProveedores();
            
            // Catálogo de Clasificaciones Archivisticas
            listaClasificacionArchivistica = mncFacade.findAllClasificacionesArchivisticas();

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
            // Actualizamos la Solicitud
            solicitud = (SolicitudAsignacionMNC) getWizard().getSolicitud();

            // Habilitamos el Botón de Guardar
            this.habilitarSalvarBoton();

            // Representantes
            if (solicitud.getProveedorSolicitante() != null) {
            	
            	listaRepresentantes = mncFacade.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());

            	expandirPST = true;

            } else {

            	salvarHabilitado = false;
            	expandirPST = false;
            }
            
            // Deshabilitamos el combo de selección de proveedor si ya se han grabado movimientos.
            if (solicitud.getAsignacionesSolicitadas() != null) {
                solicitudIniciada = (!solicitud.getAsignacionesSolicitadas().isEmpty());
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado en actualizaCampos", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
	}

	@Override
	public void resetTab() {

		if (this.isIniciado()) {
			this.setGuardado(false);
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
        listaRepresentantes = mncFacade.getRepresentantesLegales(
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
            listaProveedores = mncFacade.findAllProveedores();

            if (solicitud.getProveedorSolicitante() != null) {
                // Actualizamos el Proveedor Seleccionado
                int index = listaProveedores.indexOf(solicitud.getProveedorSolicitante());
                solicitud.setProveedorSolicitante(listaProveedores.get(index));

                // Se actualiza la Lista de Reprensentantes
                listaRepresentantes = mncFacade.getRepresentantesLegales(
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

            // Tipo de Solicitud de Cesión
            if (solicitud.getTipoSolicitud() == null) {
                TipoSolicitud tipoSol = new TipoSolicitud();
                tipoSol.setCdg(TipoSolicitud.ASIGNACION_CODIGO_RED_MOVIL);
                solicitud.setTipoSolicitud(tipoSol);
            }

            solicitud = mncFacade.saveSolicitudAsignacion(solicitud);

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
	public SolicitudAsignacionMNC getSolicitud() {
		return solicitud;
	}

	/**
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudAsignacionMNC solicitud) {
		this.solicitud = solicitud;
	}

	/**
     * Indica si existen movimientos para el trámite.
     * @return the solicitudIniciada
     */
    public boolean isSolicitudIniciada() {
        return solicitudIniciada;
    }

    /**
     * Indica si se se ha de habilitar el botón de 'Guardar'.
     * @return boolean
     */
    public boolean isSalvarHabilitado() {
        return salvarHabilitado;
    }

	/**
	 * @return the listaProveedores
	 */
	public List<Proveedor> getListaProveedores() {
		return listaProveedores;
	}

	/**
	 * @param listaProveedores the listaProveedores to set
	 */
	public void setListaProveedores(List<Proveedor> listaProveedores) {
		this.listaProveedores = listaProveedores;
	}

	/**
	 * @return the listaRepresentantes
	 */
	public List<Contacto> getListaRepresentantes() {
		return listaRepresentantes;
	}

	/**
	 * @param listaRepresentantes the listaRepresentantes to set
	 */
	public void setListaRepresentantes(List<Contacto> listaRepresentantes) {
		this.listaRepresentantes = listaRepresentantes;
	}

	/**
	 * @return the listaClasificacionArchivistica
	 */
	public List<ClasificacionArchivistica> getListaClasificacionArchivistica() {
		return listaClasificacionArchivistica;
	}

	/**
	 * @param listaClasificacionArchivistica the listaClasificacionArchivistica to set
	 */
	public void setListaClasificacionArchivistica(List<ClasificacionArchivistica> listaClasificacionArchivistica) {
		this.listaClasificacionArchivistica = listaClasificacionArchivistica;
	}

	/**
	 * @return the expandirPST
	 */
	public boolean isExpandirPST() {
		return expandirPST;
	}

	/**
	 * @param expandirPST the expandirPST to set
	 */
	public void setExpandirPST(boolean expandirPST) {
		this.expandirPST = expandirPST;
	}

	/**
	 * @return the expandirRepresentante
	 */
	public boolean isExpandirRepresentante() {
		return expandirRepresentante;
	}

	/**
	 * @param expandirRepresentante the expandirRepresentante to set
	 */
	public void setExpandirRepresentante(boolean expandirRepresentante) {
		this.expandirRepresentante = expandirRepresentante;
	}

}
