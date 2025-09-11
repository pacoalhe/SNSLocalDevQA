package mx.ift.sns.web.backend.mnc.cesion.tabs;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.mnc.SolicitudCesionMNC;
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

/** Clase de soporte para la pestaña de 'Generales' para el trámite de Cesión MNC en los Wizard. */
public class GeneralesCesionMNCTab extends TabWizard {

	/** Serialización. */
	private static final long serialVersionUID = -6782191425476666247L;

	/** Id del campo de errores. */
    private static final String MSG_ID = "MSG_GeneralesCesion";
    
    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(GeneralesCesionMNCTab.class);
    
    /** Información de la petición de Solicitud. */
    private SolicitudCesionMNC solicitud;

    /** Indica si se se ha de habilitar el botón de 'Guardar'. */
    private boolean salvarHabilitado;
    
    /** Indica si existen movimientos para el trámite. */
    private boolean solicitudIniciada;

    /** Listado de Proveedores Cesionarios. */
    private List<Proveedor> listaProveedoresCesionarios;

    /** Lista de Representantes legales asociados al Proveedor Cesionario. */
    private List<Contacto> listaRepresentantesLegalesPstCesionario;
    
    /** Indica si se ha de expandir el panel de información de Proveedor Cesionario. */
    private boolean expandirPstCesionario = false;

    /** Indica si se ha de expandir el panel de información de Represenatante Legal del Proveedor Cesionario. */
    private boolean expandirRepLegalPstCesionario = false;

    /** Listado de Proveedores Cedentes. */
    private List<Proveedor> listaProveedoresCedentes;

    /** Lista de Representantes legales asociados al Proveedor Cedente. */
    private List<Contacto> listaRepresentantesLegalesPstCedente;
    
    /** Indica si se ha de expandir el panel de información de Proveedor Cedente. */
    private boolean expandirPstCedente = false;

    /** Indica si se ha de expandir el panel de información de Represenatante Legal del Proveedor Cedente. */
    private boolean expandirRepLegalPstCedente = false;
    
    /** Lista de valores para la clasificación archivistica que provienen del catálogo de CAT_CLASIFICACION_ARCHIVISTICA */
    private List<ClasificacionArchivistica> listaClasificacionArchivistica;


    /** Facade de Servicios para Códigos de Red Movil. */
    private ICodigoMNCFacade mncFacade;


	public GeneralesCesionMNCTab(Wizard pWizard, ICodigoMNCFacade mncFacade) {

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
            solicitud = (SolicitudCesionMNC) getWizard().getSolicitud();

            // Cargamos los combos de proveedores
            listaProveedoresCesionarios = mncFacade.findAllProveedores();
            listaRepresentantesLegalesPstCesionario = new ArrayList<>(1);
            listaProveedoresCedentes = mncFacade.findAllProveedores();
            listaRepresentantesLegalesPstCedente = new ArrayList<>(1);

            // Catálogo de Clasificaciones Archivisticas
            listaClasificacionArchivistica = mncFacade.findAllClasificacionesArchivisticas();

            solicitudIniciada = false;
            salvarHabilitado = false;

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
		
		// Asociamos la solicitud que usaremos en todo el Wizard
        solicitud = (SolicitudCesionMNC) getWizard().getSolicitud();
        
        // Recargamos la lista de representantes del PST Cedente
        if (solicitud.getProveedorSolicitante() != null) {
            listaRepresentantesLegalesPstCedente = mncFacade.getRepresentantesLegales(
                    TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());
        }

        // Mostramos la info de los proveedores seleccionados si procede
        expandirPstCedente = (solicitud.getProveedorSolicitante() != null);
        expandirPstCesionario = (solicitud.getProveedorCesionario() != null);

        // Si existe proveedor cedente solicitado cargamos el combo de cesionarios acordes
        if (solicitud.getProveedorSolicitante() != null) {
            listaRepresentantesLegalesPstCesionario = mncFacade.getRepresentantesLegales(
                    TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorCesionario().getId());
        }

        // Si existen movimientos en el trámite no permitimos modificar los Proveedores
        if (solicitud.getEstadoSolicitud() != null && !solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {
            this.setTabHabilitado(solicitud.getCesionesSolicitadas().isEmpty());
        }
        
        this.habilitarSalvarBoton();
	}

	@Override
	public void resetTab() {

		solicitud = null;
		solicitudIniciada = false;
        salvarHabilitado = false;
        expandirPstCesionario = false;
        expandirRepLegalPstCesionario = false;
        expandirPstCedente = false;
        expandirRepLegalPstCedente = false;
        listaRepresentantesLegalesPstCesionario.clear();
        listaRepresentantesLegalesPstCedente.clear();
	}
	
	/** Habilita el boton de guardar. */
    public void habilitarSalvarBoton() {

        salvarHabilitado = false;

        if (solicitud.getProveedorSolicitante() != null 
        && solicitud.getFechaSolicitud() != null
        && solicitud.getRepresentanteLegal() != null
        && solicitud.getProveedorCesionario() != null
        && solicitud.getRepresentanteLegalCesionario() != null) {
                salvarHabilitado = true;
        }
    }

    /**
     * Método invocado al salir de la modal de Edición de Proveedores para actualizar el formulario con los cambios.
     */
    public void actualizarEdicionProveedor() {

    	try {

            // Se actualiza la lista de proveedores
    		listaProveedoresCesionarios = mncFacade.findAllProveedores();
    		listaProveedoresCedentes = mncFacade.findAllProveedores();

            if (solicitud.getProveedorSolicitante() != null) {
                // Actualizamos el Proveedor Seleccionado
                int index = listaProveedoresCedentes.indexOf(solicitud.getProveedorSolicitante());
                solicitud.setProveedorSolicitante(listaProveedoresCedentes.get(index));

             // Se actualiza la Lista de Reprensentantes del Proveedor Cedente
                listaRepresentantesLegalesPstCedente = mncFacade.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());


                // Actualizamos el representante Legal seleccionado del Proveedor Cedente
                if (solicitud.getRepresentanteLegal() != null) {
                    index = listaRepresentantesLegalesPstCedente.indexOf(solicitud.getRepresentanteLegal());
                    solicitud.setRepresentanteLegal(listaRepresentantesLegalesPstCedente.get(index));
                }
            }
            
            if (solicitud.getProveedorCesionario() != null) {
                // Actualizamos el Proveedor Cesionario Seleccionado
                int index = listaProveedoresCesionarios.indexOf(solicitud.getProveedorCesionario());
                solicitud.setProveedorCesionario(listaProveedoresCesionarios.get(index));
            
                // Se actualiza la Lista de Reprensentantes del Proveedor Cedente
                listaRepresentantesLegalesPstCesionario = mncFacade.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorCesionario().getId());

                // Actualizamos el representante Legal seleccionado del Proveedor Cedente
                if (solicitud.getRepresentanteLegalCesionario() != null) {
                    index = listaRepresentantesLegalesPstCesionario
                            .indexOf(solicitud.getRepresentanteLegalCesionario());
                    solicitud.setRepresentanteLegalCesionario(listaRepresentantesLegalesPstCesionario.get(index));
                }
            }

            MensajesBean.addInfoMsg(MSG_ID, "Información de Proveedor y Representantes Legales actualizada", "");

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al seleccionar un proveedor en el combo de 'Proveedor Cesionario'. */
    public void seleccionPstCesionario() {
        try {
            if (solicitud.getProveedorCesionario() != null) {
                listaRepresentantesLegalesPstCesionario = mncFacade.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorCesionario().getId());
            } else {
                listaRepresentantesLegalesPstCesionario = new ArrayList<Contacto>(1);
            }

            // Obligamos a seleccionar de nuevo los representantes
            solicitud.setRepresentanteLegalCesionario(null);
            expandirRepLegalPstCesionario = false;

            // Mostramos la info del proveedor si procede
            expandirPstCesionario = (solicitud.getProveedorCesionario() != null);

            // Refrescamos el botón de guardar
            this.habilitarSalvarBoton();
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al seleccionar un representante en el combo de 'Representante Legal Pst Cesionario'. */
    public void seleccionRepLegalPstCesionario() {
        expandirRepLegalPstCesionario = (solicitud.getRepresentanteLegalCesionario() != null);
        this.habilitarSalvarBoton();
    }
    
    /** Método invocado al seleccionar un proveedor en el combo de 'Proveedor Cedente'. */
    public void seleccionPstCedente() {
        try {
            // El Proveedor Solicitante de la solicitud actúa como Proveedor Cedente.
            if (solicitud.getProveedorSolicitante() != null) {
                listaRepresentantesLegalesPstCedente = mncFacade.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());
            } else {
                listaRepresentantesLegalesPstCedente = new ArrayList<Contacto>(1);
            }

            // Obligamos a seleccionar de nuevo los representantes
            solicitud.setRepresentanteLegal(null);
            solicitud.setRepresentanteSuplente(null);
            expandirRepLegalPstCedente = false;

            // Mostramos la info del proveedor si procede
            expandirPstCedente = (solicitud.getProveedorSolicitante() != null);

            // Refrescamos el botón de guardar
            this.habilitarSalvarBoton();
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al seleccionar un representante en el combo de 'Representante Legal Pst Cedente'. */
    public void seleccionRepLegalPstCedente() {
        expandirRepLegalPstCedente = (solicitud.getRepresentanteLegal() != null);
        this.habilitarSalvarBoton();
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
     * Guarda los cambios realizados hasta el momento en el trámite.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {
        try {
        	if (this.validaGeneral()) {
	            // Solicitud en trámite
	            EstadoSolicitud estado = new EstadoSolicitud();
	            estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
	            solicitud.setEstadoSolicitud(estado);
	
	            // Tipo de Solicitud de Cesión
	            if (solicitud.getTipoSolicitud() == null) {
	                TipoSolicitud tipoSol = new TipoSolicitud();
	                tipoSol.setCdg(TipoSolicitud.CESION_CODIGOS_RED_MOVIL);
	                solicitud.setTipoSolicitud(tipoSol);
	            }
	
	            // Guardamos la Solicitud
	            solicitud = mncFacade.saveSolicitudCesion(solicitud);
	
	            // Actualizamos la nueva instancia en el Wizard padre.
	            this.getWizard().setSolicitud(solicitud);
	
	            this.setGuardado(true);
	            return true;
        	}
        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
        return false;
    }

	/**
	 * @return the solicitud
	 */
	public SolicitudCesionMNC getSolicitud() {
		return solicitud;
	}

	/**
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudCesionMNC solicitud) {
		this.solicitud = solicitud;
	}

	/**
     * Indica si se se ha de habilitar el botón de 'Guardar'.
     * @return boolean
     */
    public boolean isSalvarHabilitado() {
        return salvarHabilitado;
    }

	/**
	 * @return the listaProveedoresCesionarios
	 */
	public List<Proveedor> getListaProveedoresCesionarios() {
		return listaProveedoresCesionarios;
	}

	/**
	 * @param listaProveedoresCesionarios the listaProveedoresCesionarios to set
	 */
	public void setListaProveedoresCesionarios(List<Proveedor> listaProveedoresCesionarios) {
		this.listaProveedoresCesionarios = listaProveedoresCesionarios;
	}

	/**
	 * @return the listaRepresentantesLegalesPstCesionario
	 */
	public List<Contacto> getListaRepresentantesLegalesPstCesionario() {
		return listaRepresentantesLegalesPstCesionario;
	}

	/**
	 * @param listaRepresentantesLegalesPstCesionario the listaRepresentantesLegalesPstCesionario to set
	 */
	public void setListaRepresentantesLegalesPstCesionario(List<Contacto> listaRepresentantesLegalesPstCesionario) {
		this.listaRepresentantesLegalesPstCesionario = listaRepresentantesLegalesPstCesionario;
	}

	/**
	 * @return the listaProveedoresCedentes
	 */
	public List<Proveedor> getListaProveedoresCedentes() {
		return listaProveedoresCedentes;
	}

	/**
	 * @param listaProveedoresCedentes the listaProveedoresCedentes to set
	 */
	public void setListaProveedoresCedentes(List<Proveedor> listaProveedoresCedentes) {
		this.listaProveedoresCedentes = listaProveedoresCedentes;
	}

	/**
	 * @return the listaRepresentantesLegalesPstCedente
	 */
	public List<Contacto> getListaRepresentantesLegalesPstCedente() {
		return listaRepresentantesLegalesPstCedente;
	}

	/**
	 * @param listaRepresentantesLegalesPstCedente the listaRepresentantesLegalesPstCedente to set
	 */
	public void setListaRepresentantesLegalesPstCedente(List<Contacto> listaRepresentantesLegalesPstCedente) {
		this.listaRepresentantesLegalesPstCedente = listaRepresentantesLegalesPstCedente;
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
     * Indica si existen movimientos para el trámite.
     * @return the solicitudIniciada
     */
    public boolean isSolicitudIniciada() {
        return solicitudIniciada;
    }

	/**
	 * @return the expandirPstCesionario
	 */
	public boolean isExpandirPstCesionario() {
		return expandirPstCesionario;
	}

	/**
	 * @param expandirPstCesionario the expandirPstCesionario to set
	 */
	public void setExpandirPstCesionario(boolean expandirPstCesionario) {
		this.expandirPstCesionario = expandirPstCesionario;
	}

	/**
	 * @return the expandirRepLegalPstCesionario
	 */
	public boolean isExpandirRepLegalPstCesionario() {
		return expandirRepLegalPstCesionario;
	}

	/**
	 * @param expandirRepLegalPstCesionario the expandirRepLegalPstCesionario to set
	 */
	public void setExpandirRepLegalPstCesionario(boolean expandirRepLegalPstCesionario) {
		this.expandirRepLegalPstCesionario = expandirRepLegalPstCesionario;
	}

	/**
	 * @return the expandirPstCedente
	 */
	public boolean isExpandirPstCedente() {
		return expandirPstCedente;
	}

	/**
	 * @param expandirPstCedente the expandirPstCedente to set
	 */
	public void setExpandirPstCedente(boolean expandirPstCedente) {
		this.expandirPstCedente = expandirPstCedente;
	}

	/**
	 * @return the expandirRepLegalPstCedente
	 */
	public boolean isExpandirRepLegalPstCedente() {
		return expandirRepLegalPstCedente;
	}

	/**
	 * @param expandirRepLegalPstCedente the expandirRepLegalPstCedente to set
	 */
	public void setExpandirRepLegalPstCedente(boolean expandirRepLegalPstCedente) {
		this.expandirRepLegalPstCedente = expandirRepLegalPstCedente;
	}

}
