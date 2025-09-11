package mx.ift.sns.web.backend.cpsi.cesion;

import java.util.ArrayList;
import java.util.List;

import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cpsi.CesionSolicitadaCpsi;
import mx.ift.sns.modelo.cpsi.SolicitudCesionCpsi;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoContacto;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.cpsi.ICodigoCPSIFacade;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/** Clase de soporte para la pestaña de 'GeneralesCesiones' en los Wizard. */
public class GeneralesCesionCpsiTab extends TabWizard {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(GeneralesCesionCpsiTab.class);

    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_GeneralesCesiones";

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Información de la petición de Solicitud. */
    private SolicitudCesionCpsi solicitud;

    /** Servicio de Códigos Nacionales. */
    private ICodigoCPSIFacade codigoCpsiFacade;

    /** Indica si se se ha de habilitar el botón de 'Guardar'. */
    private boolean salvarHabilitado = false;
    
    /** Lista de valores para la clasificación archivistica que provienen del catálogo de CAT_CLASIFICACION_ARCHIVISTICA */
    private List<ClasificacionArchivistica> listaClasificacionArchivistica;
    
    /** Listado de Proveedores Cesionarios. */
    private List<Proveedor> listaProveedoresCesionarios;
    
    /** Listado de Proveedores Cedentes. */
    private List<Proveedor> listaProveedoresCedentes;
    
    /** Lista de Representantes legales asociados al Proveedor Cedente. */
    private List<Contacto> listaRepresentantesLegalesPstCedente;
    
    /** Lista de Representantes legales asociados al Proveedor Cesionario. */
    private List<Contacto> listaRepresentantesLegalesPstCesionario;
    
    /** Indica si se ha de expandir el panel de información de Proveedor Cedente. */
    private boolean expandirPstCedente = false;

    /** Indica si se ha de expandir el panel de información de Represenatante Legal del Proveedor Cedente. */
    private boolean expandirRepLegalPstCedente = false;
    
    /** Indica si se ha de expandir el panel de información de Proveedor Cesionario. */
    private boolean expandirPstCesionario = false;

    /** Indica si se ha de expandir el panel de información de Represenatante Legal del Proveedor Cesionario. */
    private boolean expandirRepLegalPstCesionario = false;

    public boolean habilitarInhabilitarVE=false;
    
    public boolean habilitarInhabilitarFecha=false;
    
    public boolean habilitarInhabilitarComentarios=false;

    


    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'GeneralesCesionesCPSN'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param codigoCpsiFacade servicio de códigos
     */
    public GeneralesCesionCpsiTab(Wizard pWizard, ICodigoCPSIFacade codigoCpsiFacade) {
        try {
            setWizard(pWizard);
            solicitud = (SolicitudCesionCpsi) getWizard().getSolicitud();
            this.codigoCpsiFacade = codigoCpsiFacade;
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0004));
        }
    }
    
    @Override
    public void cargaValoresIniciales() {
    	try {
    		// Catálogo de Clasificaciones Archivisticas
    		listaClasificacionArchivistica = codigoCpsiFacade.findAllClasificacionesArchivisticas();
    		listaProveedoresCedentes = codigoCpsiFacade.findAllProveedoresActivos();
    		listaProveedoresCesionarios = codigoCpsiFacade.findAllProveedoresActivos();
	        listaRepresentantesLegalesPstCedente = new ArrayList<>(1);
	        listaRepresentantesLegalesPstCesionario = new ArrayList<>(1);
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
                r = isValido();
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

    /**
     * Método que válida generales.
     * @return boolean valida
     */
    public boolean isValido() {
        try {
            // Fecha de solicitud debe ser igual o menor a la fecha del día en curso
            if (solicitud.getFechaSolicitud().after(FechasUtils.getFechaHoy())) {
                MensajesBean.addErrorMsg(MSG_ID,
                        MensajesBean.getTextoResource("manual.generales.error.fechasol.menor"), "");
                return false;
            }

            // Si ha pasado todas las validaciones
            return true;

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            return false;
        }
    }

    /**
     * Guarda los cambios realizados hasta el momento en el trámite.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {
        try {
            if (isValido()) {
                // Solicitud en trámite
                EstadoSolicitud estado = new EstadoSolicitud();
                estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
                solicitud.setEstadoSolicitud(estado);

                // Tipo de Solicitud de Cesión
                if (solicitud.getTipoSolicitud() == null) {
                    TipoSolicitud tipoSol = new TipoSolicitud();
                    tipoSol.setCdg(TipoSolicitud.CESION_CPSI);
                    solicitud.setTipoSolicitud(tipoSol);
                }

                // Guardamos la Solicitud
                solicitud = codigoCpsiFacade.saveSolicitudCesion(solicitud);

                // Actualizamos la nueva instancia en el Wizard padre.
                getWizard().setSolicitud(solicitud);

                setGuardado(true);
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

    @Override
    public void actualizaCampos() {
        solicitud = (SolicitudCesionCpsi) getWizard().getSolicitud();
        
        // Recargamos la lista de representantes del PST Cedente
        if (solicitud.getProveedorSolicitante() != null) {
            listaRepresentantesLegalesPstCedente = codigoCpsiFacade.getRepresentantesLegales(
                    TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());
        }
        
        if(solicitud.getIdTramiteControl()!=null) {
            habilitarInhabilitarVE=true;
            }else {
            	habilitarInhabilitarVE=false;
         }
        if(solicitud.getEstadoSolicitud()!=null) {
        	if(!solicitud.getEstadoSolicitud().getCodigo().equals("T")) {
        		habilitarInhabilitarComentarios=false;
        	}else {
        		habilitarInhabilitarComentarios=true;
        	}
        }
        
        if(solicitud.getCesionesSolicitadas()!=null) {
        	List<CesionSolicitadaCpsi> rangoSerieNng =  solicitud.getCesionesSolicitadas();
        	int cantidaddeRangos = rangoSerieNng.size();
        	int cantidad = 0;
        	for(CesionSolicitadaCpsi csn : rangoSerieNng) {
        		if(csn.getEstatus().getCodigo().equals("C") || csn.getEstatus().getCodigo().equals("X")) {
        			cantidad++;
        			if(cantidad==cantidaddeRangos) {
        				habilitarInhabilitarFecha=true;
        			}
        		}
        	}
        }else {
        	habilitarInhabilitarFecha=true;
        }
        // Mostramos la info de los proveedores seleccionados si procede
        expandirPstCedente = (solicitud.getProveedorSolicitante() != null);
        expandirPstCesionario = (solicitud.getProveedorCesionario() != null);
        
        

        // Si existe proveedor cedente solicitado cargamos el combo de cesionarios acordes
        if (solicitud.getProveedorSolicitante() != null) {
            listaRepresentantesLegalesPstCesionario = codigoCpsiFacade.getRepresentantesLegales(
                    TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorCesionario().getId());
        }

        // Si existen movimientos en el trámite no permitimos modificar los Proveedores
        if (solicitud.getEstadoSolicitud() != null && !solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {
            this.setTabHabilitado(solicitud.getCesionesSolicitadas().isEmpty());
        }
        
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('WIZ_SolicitudCesion').nextNav.prop('disabled', false);");
        context.execute("PF('WIZ_SolicitudCesion').nextNav.removeClass('ui-state-disabled');");
        
        this.habilitarSalvarBoton();
    }

    /** Método invocado al procesar el formulario. */
    public void habilitarSalvarBoton() {
        salvarHabilitado = solicitud.getFechaSolicitud() != null;
    }

    @Override
    public void resetTab() {
        setGuardado(false);
        expandirPstCedente = false;
        expandirPstCesionario = false;
        expandirRepLegalPstCedente = false;
        expandirRepLegalPstCesionario = false;
        salvarHabilitado = false;
        listaRepresentantesLegalesPstCedente.clear();
        listaRepresentantesLegalesPstCesionario.clear();
    }
    
    /** Método invocado al seleccionar un proveedor en el combo de 'Proveedor Cesionario'. */
    public void seleccionPstCesionario() {
        try {
            if (solicitud.getProveedorCesionario() != null) {
                listaRepresentantesLegalesPstCesionario = codigoCpsiFacade.getRepresentantesLegales(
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

    /** Método invocado al seleccionar un proveedor en el combo de 'Proveedor Cedente'. */
    public void seleccionPstCedente() {
        try {
            // El Proveedor Solicitante de la solicitud actúa como Proveedor Cedente.
            if (solicitud.getProveedorSolicitante() != null) {
                listaRepresentantesLegalesPstCedente = codigoCpsiFacade.getRepresentantesLegales(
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
    
    /**
     * Método invocado al salir de la modal de Edición de Proveedores para actualizar el formulario con los cambios.
     */
    public void actualizarEdicionProveedor() {
        try {
            // Se actualiza la lista de Proveedores
            listaProveedoresCedentes = codigoCpsiFacade.findAllProveedoresActivos();
            listaProveedoresCesionarios = codigoCpsiFacade.findAllProveedoresActivos();

            if (solicitud.getProveedorSolicitante() != null) {
                // Actualizamos el Proveedor Cedente Seleccionado
                int index = listaProveedoresCedentes.indexOf(solicitud.getProveedorSolicitante());
                solicitud.setProveedorSolicitante(listaProveedoresCedentes.get(index));

                // Se actualiza la Lista de Reprensentantes del Proveedor Cedente
                listaRepresentantesLegalesPstCedente = codigoCpsiFacade.getRepresentantesLegales(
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
                listaRepresentantesLegalesPstCesionario = codigoCpsiFacade.getRepresentantesLegales(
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
    
    /** Método invocado al seleccionar un representante en el combo de 'Representante Legal Pst Cedente'. */
    public void seleccionRepLegalPstCedente() {
        expandirRepLegalPstCedente = (solicitud.getRepresentanteLegal() != null);
        this.habilitarSalvarBoton();
    }
    
    /** Método invocado al seleccionar un representante en el combo de 'Representante Legal Pst Cesionario'. */
    public void seleccionRepLegalPstCesionario() {
        expandirRepLegalPstCesionario = (solicitud.getRepresentanteLegalCesionario() != null);
        this.habilitarSalvarBoton();
    }

    // GETTERS & SETTERS

    /**
     * Información de la petición de Solicitud.
     * @return SolicitudCesionCpsi
     */
    public SolicitudCesionCpsi getSolicitud() {
        return solicitud;
    }

    /**
     * Indica si se se ha de habilitar el botón de 'Guardar'.
     * @return boolean
     */
    public boolean isSalvarHabilitado() {
        return salvarHabilitado;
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

	public boolean isHabilitarInhabilitarVE() {
		return habilitarInhabilitarVE;
	}

	public void setHabilitarInhabilitarVE(boolean habilitarInhabilitarVE) {
		this.habilitarInhabilitarVE = habilitarInhabilitarVE;
	}

	public boolean isHabilitarInhabilitarFecha() {
		return habilitarInhabilitarFecha;
	}

	public void setHabilitarInhabilitarFecha(boolean habilitarInhabilitarFecha) {
		this.habilitarInhabilitarFecha = habilitarInhabilitarFecha;
	}

	public boolean isHabilitarInhabilitarComentarios() {
		return habilitarInhabilitarComentarios;
	}

	public void setHabilitarInhabilitarComentarios(boolean habilitarInhabilitarComentarios) {
		this.habilitarInhabilitarComentarios = habilitarInhabilitarComentarios;
	}
	
	

}
