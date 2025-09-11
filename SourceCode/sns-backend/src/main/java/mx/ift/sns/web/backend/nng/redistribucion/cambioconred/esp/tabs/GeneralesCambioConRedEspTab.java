package mx.ift.sns.web.backend.nng.redistribucion.cambioconred.esp.tabs;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.EstatusIntegracionNnCIR;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosRedEspNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedEspNng;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoContacto;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/** Clase de soporte para la pestaña de 'Generales' para el trámite de Cambio de CONCESIONARIO DE RED para NNG en los Wizard. */
public class GeneralesCambioConRedEspTab extends TabWizard {

	/** Serialización. */
	private static final long serialVersionUID = 375609600524174313L;

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(GeneralesCambioConRedEspTab.class);

	/** Id del campo de errores. */
    private static final String MSG_ID = "MSG_GeneralesCambioRedNng";

    /** Información de la petición de Solicitud. */
    private SolicitudIntegracionCIRRedEspNng solicitud;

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

    /** Servicio de Numeración No Geográfica. */
    private INumeracionNoGeograficaFacade nngService;
    
    /** Lista de Redistribuciones Solicitadas. */
    private List<IntegracionCIRSolicitadosRedEspNng> listaRedistSol;

    public GeneralesCambioConRedEspTab(Wizard pWizard, INumeracionNoGeograficaFacade nngService) {

        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);
        setIdMensajes(MSG_ID);
        
        // Asociamos el Facade de Servicios.
        this.nngService = nngService;
	}

    @Override
    public void cargaValoresIniciales() {

        try {

        	// Asociamos la solicitud que usaremos en todo el Wizard
            solicitud = (SolicitudIntegracionCIRRedEspNng) getWizard().getSolicitud();

            // Cargamos el combo de proveedores
            listaProveedores = nngService.findAllProveedores();
            
            // Catálogo de Clasificaciones Archivisticas
            listaClasificacionArchivistica = nngService.findAllClasificacionesArchivisticas();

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
            solicitud = (SolicitudIntegracionCIRRedEspNng) getWizard().getSolicitud();

            // Habilitamos el Botón de Guardar
            this.habilitarSalvarBoton();
            
            // Representantes
            if (solicitud.getProveedorSolicitante() != null) {
            	
            	listaRepresentantes = nngService.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());

            	expandirPST = true;

            } else {

            	salvarHabilitado = false;
            	expandirPST = false;
            }
			

			// Deshabilitamos el combo de selección de proveedor si ya se han grabado movimientos.
	        if (solicitud.getIntegracionCIRSolicitadosRedEspNng() != null) {
	            solicitudIniciada = (!solicitud.getIntegracionCIRSolicitadosRedEspNng().isEmpty());
	        }

	        listaRedistSol = new ArrayList<>();
	        listaRedistSol.clear();
	        
	        if(solicitud.getIntegracionCIRSolicitadosRedEspNng()!=null && !solicitud.getIntegracionCIRSolicitadosRedEspNng().isEmpty()) {
		        for (IntegracionCIRSolicitadosRedEspNng redSol : solicitud.getIntegracionCIRSolicitadosRedEspNng()) {
	                listaRedistSol.add(redSol);
		        }
	        }
	        
	        this.setfechaSolHabilitado(true);
	        
	        for (IntegracionCIRSolicitadosRedEspNng intSol : listaRedistSol) {
                if (intSol.getEstatus().getCodigo().equals(EstatusIntegracionNnCIR.PENDIENTE)) {
                	continue;
                }
                //Si llega aquí entonces deshabilitamos el campo fecha Solicitud
                this.setfechaSolHabilitado(false);
                break;
            }
	        
	        RequestContext context = RequestContext.getCurrentInstance();
	        context.execute("PF('WIZ_SolicitudCambioRed').nextNav.prop('disabled', false);");
	        context.execute("PF('WIZ_SolicitudCambioRed').nextNav.removeClass('ui-state-disabled');");
	        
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
        listaRepresentantes = nngService.getRepresentantesLegales(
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
            listaProveedores = nngService.findAllProveedores();

            if (solicitud.getProveedorSolicitante() != null) {
                // Actualizamos el Proveedor Seleccionado
                int index = listaProveedores.indexOf(solicitud.getProveedorSolicitante());
                solicitud.setProveedorSolicitante(listaProveedores.get(index));

                // Se actualiza la Lista de Reprensentantes
                listaRepresentantes = nngService.getRepresentantesLegales(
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
                tipoSol.setCdg(TipoSolicitud.CAMBIO_CONCESIONARIO_RED_ESPECIFICAS_NNG);
                solicitud.setTipoSolicitud(tipoSol);
            }

            solicitud = nngService.saveSolicitudConRedEspNng(solicitud);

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
            
        	//Se calcula las fechas sin tomar en cuenta horas, minutos, segundos ni milisegundos
            Calendar calHoy = Calendar.getInstance();
            calHoy.setTime(fechaHoy);
        	Calendar calFechaSolicitud = Calendar.getInstance();
        	calFechaSolicitud.setTime(solicitud.getFechaSolicitud());
        	
        	calHoy.set(Calendar.HOUR_OF_DAY, 0);
        	calHoy.set(Calendar.MINUTE, 0);
        	calHoy.set(Calendar.SECOND, 0);
        	calHoy.set(Calendar.MILLISECOND, 0);
        	
        	calFechaSolicitud.set(Calendar.HOUR_OF_DAY, 0);
        	calFechaSolicitud.set(Calendar.MINUTE, 0);
        	calFechaSolicitud.set(Calendar.SECOND, 0);
        	calFechaSolicitud.set(Calendar.MILLISECOND, 0);
        	
            if (calFechaSolicitud.getTime().after(calHoy.getTime())) {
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
	public SolicitudIntegracionCIRRedEspNng getSolicitud() {
		return solicitud;
	}

	/**
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudIntegracionCIRRedEspNng solicitud) {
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
