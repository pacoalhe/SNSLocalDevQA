package mx.ift.sns.web.backend.mnc.cesion.tabs;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.mnc.CesionSolicitadaMNC;
import mx.ift.sns.modelo.mnc.EstatusRangoMNC;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.SolicitudCesionMNC;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.mnc.ICodigoMNCFacade;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/** Clase de soporte para la pestaña de 'Datos de la cesión MNC' en los Wizard. */
public class CesionMNCTab extends TabWizard {

	/** Serialización. */
	private static final long serialVersionUID = 5631847906632420709L;

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CesionMNCTab.class);
    
    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_CesionMNC";
    
    /** Información de la petición de Solicitud. */
    private SolicitudCesionMNC solicitud;
    
    /** Lista de MNC. */
    private List<MNC> listaMNC;

    /** Código seleccionado en el combo. */
    private MNC mncSeleccionado;

    /** Lista de rangos MNC que pertenecen al cedente */
    private List<RangoMNC> listaRangosMNC;

    /** Listado de MNC seleccionados. */
    private List<RangoMNC> codigosSeleccionados;
    
    /** Indica si la implementación es inmediata o programada. */
    private boolean implementacionInmediata;

    /** Días / meses / fecha indicada para la implementación programada. */
    private String periodoImplementacion;
 
    /** Tipo de Fecha de Implementación (Calendario / Días / Meses). */
    private String tipoPeriodoImplementacion;

    /** Fecha de implementación de la cesión. */
    private Date fechaImplementacion;

    /** Indica si la fecha de implementación se selecciona usando el calendario. */
    private boolean fechaImplCalendario;

    /** Lista de los códigos solicitados para cesionar que se muestra en la tabla de resumen. */
    private List<CesionSolicitadaMNC> listaResumenCesiones;

    /** Objeto auxiliar que sirve para eliminarlo de la lista de listaResumenCesiones */
    private CesionSolicitadaMNC codigoCesionEliminar;
    
    /** Indica si se se ha de habilitar el botón de 'Guardar' y 'Aplicar'. */
    private boolean salvarHabilitado;



	/** Facade de Servicios de CPSI. */
    private ICodigoMNCFacade mncfacade;

	/**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Datos de la cesión MNC'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param mncfacade Facade de Servicios de Códigos de Red Móvil.
     */
	public CesionMNCTab(Wizard pWizard, ICodigoMNCFacade mncfacade) {

		// Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        this.setWizard(pWizard);

        // Asociamos la solicitud que usaremos en todo el Wizard
        this.solicitud = (SolicitudCesionMNC)getWizard().getSolicitud();

        // Asociamos el Servicio
        this.mncfacade = mncfacade;
	}

	@Override
	public boolean isAvanzar() {

		boolean resultado = true;
		
		if (this.isTabHabilitado()) {
            // Continuamos siempre y cuando haya asignaciones por procesar
            if (listaResumenCesiones.isEmpty()) {

                MensajesBean.addErrorMsg(MSG_ID,
                        MensajesBean.getTextoResource("cesion.mnc.tab.cesion.error.almenosUna"), "");
                resultado = false;

            } else {
                resultado = (this.guardarCambios() && this.aplicarCesionesAlcambioDePestania());
            }
        } else {
            resultado = true;
        }

        if (!resultado) {
            // Al no permitirse avanzar se muestra en el Wizard el mensaje indicado por el TabWizard
            this.setSummaryError(MensajesBean.getTextoResource("error.avanzar"));
        }

        return resultado;
	}

	@Override
	public void actualizaCampos() {
		
		try {

			// Reseteamos las variables del formulario
	        this.resetTab();

	        // Asociamos la solicitud que usaremos en todo el Wizard
	        this.solicitud = (SolicitudCesionMNC)getWizard().getSolicitud();

	        // Si ya trae registros de MNC se los asociamos a la tabla de resumen y activamos botones
	        if (!this.solicitud.getCesionesSolicitadas().isEmpty()) {
	        	this.listaResumenCesiones = this.solicitud.getCesionesSolicitadas();
	        	this.salvarHabilitado = true;
	        }

	        //Cargamos el combo de MNC del proveedor solicitante
            this.listaMNC = this.mncfacade.obtenerMNCPorIdPSTAsignatario(solicitud.getProveedorSolicitante().getId());

		} catch (Exception e) {
            LOGGER.error("Error actualizaCampos() ", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
	}

	@Override
	public void resetTab() {
		
		this.mncSeleccionado = null;
		this.implementacionInmediata = true;
		this.periodoImplementacion = "0";
		this.tipoPeriodoImplementacion = "2";
		this.fechaImplementacion = new Date();
		this.fechaImplCalendario = true;
		this.salvarHabilitado = false;
		this.codigosSeleccionados = null;
		this.codigoCesionEliminar = null;

		this.listaMNC = new ArrayList<MNC>();
		this.listaRangosMNC = new ArrayList<RangoMNC>();
		this.listaResumenCesiones = new ArrayList<CesionSolicitadaMNC>();
	}

	/**
	 * Método que se manda llamar cuando se ejecuta el botón de limpiar 
	 */
	public void limpiar() {

		this.mncSeleccionado = null;
		this.listaRangosMNC = new ArrayList<RangoMNC>();
		this.codigosSeleccionados = null;
	}

	/**
	 * Método para hacer la búsqueda de los MNC que tiene asignado el cedente
	 */
	public void buscarMNCsCedente() {

		try {

			//Buscamos todos los rango mnc de cedente
			if (this.mncSeleccionado == null) {
				this.listaRangosMNC = this.mncfacade.findCodigoRedMovilPorProveedor(this.solicitud.getProveedorSolicitante());
			} 
			//Buscamos el rango mnc del cedente
			else {
				this.listaRangosMNC.add(this.mncfacade.findCodigoRedMovilPorIDyPorProveedor(
						mncSeleccionado.getId().getIdMNC(), this.solicitud.getProveedorSolicitante()));
			}
			
			if (this.listaRangosMNC.isEmpty()) {
				MensajesBean.addInfoMsg(MSG_ID, MensajesBean.getTextoResource("cesion.mnc.tab.cesion.info.noresultado"), "");
			}
			
		} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("cesion.mnc.tab.cesion.error.inesperadobusqueda"));
        }
	}

	/** Método invocado al pulsar sobre el botón de implementación inmediata. */
    public void inicializarFechaImplementacion() {
        if (implementacionInmediata) {
            fechaImplementacion = FechasUtils.getFechaHoy();
            tipoPeriodoImplementacion = "2"; // Calendario
            periodoImplementacion = "0";
            fechaImplCalendario = false;
        } else {
            // La fecha de implementación programada siempre es a partir de mañana.
            fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            tipoPeriodoImplementacion = "2"; // Calendario
            periodoImplementacion = "1";
            fechaImplCalendario = true;
        }
    }

    /** Método invocado al pulsar sobre fecha de implementación. */
    public void actualizarFechaImplementacion() {
        // Las validaciones client-side nos aseguran que llegue un valor entero positivo
        int intPeriodo = Integer.parseInt(this.periodoImplementacion);
        if (intPeriodo == 0) {
            implementacionInmediata = false;
            inicializarFechaImplementacion();
        } else if (intPeriodo > 0) {
            if (tipoPeriodoImplementacion.equals("0")) {
                // Implementación indicada en días
                fechaImplementacion = FechasUtils.calculaFecha(intPeriodo, 0, 0);
                fechaImplCalendario = false;
            } else if (tipoPeriodoImplementacion.equals("1")) {
                // Implementación indicada en meses
                fechaImplementacion = FechasUtils.calculaFecha(0, intPeriodo, 0);
                fechaImplCalendario = false;
            } else {
                // Implementación indicada en el calendario
                fechaImplCalendario = true;
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("cesion.mnc.tab.cesion.error.periodoimplemenacion"), "");
            fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            tipoPeriodoImplementacion = "2"; // Calendario
            periodoImplementacion = "1";
            fechaImplCalendario = true;
        }
    }

    /** Valida la fecha de Implementación. */
    public void validarFechaImplementacion() {
        try {
            // La fecha de implementación programada siempre es a partir de mañana.
            Date fManana = FechasUtils.calculaFecha(1, 0, 0);

            if (fechaImplementacion == null) {
                fechaImplementacion = fManana;
            } else if (fechaImplementacion.before(fManana)) {
                MensajesBean.addErrorMsg(MSG_ID,
                		MensajesBean.getTextoResource("cesion.mnc.tab.cesion.error.fechaimplementacion"), "");
                fechaImplementacion = fManana;
            }
            // Actualizamos los días comprendidos entre hoy y la fecha de implementación.
            int intPeriodo = (int) FechasUtils.getDiasEntre(FechasUtils.getFechaHoy(), fechaImplementacion);
            periodoImplementacion = String.valueOf(intPeriodo);

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al pulsar el botón 'Agregar'. */
    public void agregarCesion() {

    	try {

    		//Validamos
    		if (!this.validarCodigosSeleccionados()) {
    			this.salvarHabilitado = (!listaResumenCesiones.isEmpty());
    			return;
    		}

    		//Generamos 
    		this.listaResumenCesiones = this.generaListaResumenYLimpiaListaRangos();

    		//Reiniciamos los componentes de fechade implementación, actualizamos los seleccionados, habilitamos los botones
    		this.inicializarFechaImplementacion();
    		this.salvarHabilitado = true;
    		this.codigosSeleccionados = null;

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
     * Método para eliminar un registro de una asignación de código de la solicitud
     */
    public void eliminarCesion() {

    	try {

    		for (CesionSolicitadaMNC solicitudesMNC : this.listaResumenCesiones) {

    			if (solicitudesMNC.getMnc().equals(this.codigoCesionEliminar.getMnc())) {

    				this.listaResumenCesiones.remove(solicitudesMNC);
    				break;
    			}
			}

    		this.solicitud.setCesionesSolicitadas(this.listaResumenCesiones);
    		this.mncfacade.saveSolicitudCesion(this.solicitud);

    		if (this.listaResumenCesiones.isEmpty()) {
    			this.salvarHabilitado = false;
    		}

    		//Mandamos mensaje de éxito
	        StringBuffer sBuf = new StringBuffer();
	        sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.eliminar")).append(" ");
	        sBuf.append(solicitud.getId());
	        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");

    	} catch (Exception e) {
    		LOGGER.error("",e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Método que se manda llamar al dar clic en el botón de aplicar asignación
     */
    public void cesionarCodigos() {

    	if (listaResumenCesiones.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("cesion.mnc.tab.cesion.error.almenosUna"), "");
            return;
    	}

    	boolean resultado = (this.guardarCambios() && this.aplicarCesiones());

    	if (resultado) {

        	//Mandamos mensaje de éxito
            StringBuffer sBuf = new StringBuffer();
            sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.ceder")).append(" ");
            sBuf.append(solicitud.getId());
            MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");

        } else {

        	MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("cesion.mnc.tab.cesion.error.aplicar"), "");
        }
    }

    /**
     * Realiza las validaciones sobre los códigos seleccionados antes de agregar las cesiones solicitadas.
     * @return True si se han pasado todas las validaciones.
     * @throws Exception en caso de error
     */
    private boolean validarCodigosSeleccionados() throws Exception {

    	//1.- Comprueba si se han seleccionado cpsis para ceder.
        if (codigosSeleccionados.isEmpty()) {
            MensajesBean.addWarningMsg(MSG_ID, "Es necesario seleccionar al menos un MNC", "");
            return false;
        }

        //2.- Validamos que no se agreguen códigos que no esten en estatus 'asignado'
        boolean validacion = false;
        StringBuffer sbValidacion = new StringBuffer();
        sbValidacion.append("No es posible agregar los MNC seleccionados.<br>");
        sbValidacion.append("Lo siguientes MNC no tienen estatus 'asignado':<br>");
        for (RangoMNC rangoMNC : codigosSeleccionados) {
			
        	if (!rangoMNC.getEstatusRangoMNC().getIdEstatusRango().equals(EstatusRangoMNC.ASIGNADO)) {
        		sbValidacion.append(rangoMNC.getMnc().getId().getIdMNC()).append("<br>");
        		validacion = true;
        	}
		}
        
        if(validacion) {
        	MensajesBean.addWarningMsg(MSG_ID, sbValidacion.toString(), "");
        	return false;
        }

        //3.- Validamos que no se dupliquen los códigos
        validacion = false;
        sbValidacion = new StringBuffer();
        sbValidacion.append("No es posible agregar los MNC seleccionados.<br>");
        sbValidacion.append("Lo siguientes MNC ya están agregados:<br>");
        for (RangoMNC rangoMNC : codigosSeleccionados) {

        	for (CesionSolicitadaMNC solicitudes : listaResumenCesiones) {

        		if (solicitudes.getMnc().equals(rangoMNC.getMnc())) {
        			sbValidacion.append(rangoMNC.getMnc().getId().getIdMNC()).append("<br>");
            		validacion = true;
        		}
			}
		}

        if(validacion) {
        	MensajesBean.addWarningMsg(MSG_ID, sbValidacion.toString(), "");
        	return false;
        }
    	
    	return true;
    }

    /**
     * Método para generar la lista de resumen a partir de la lista de seleccionados 
     * y elimina los códigos seleccionados de la lista generada en la búsqueda(rangos MNC).
     * @return List<CesionSolicitadaMNC>: lista generada
     */
    private List<CesionSolicitadaMNC> generaListaResumenYLimpiaListaRangos() {

    	for (RangoMNC rangoMNC : codigosSeleccionados) {

    		EstadoCesionSolicitada estatus = new EstadoCesionSolicitada();
    		estatus.setCodigo(EstadoCesionSolicitada.PENDIENTE);
    		estatus.setDescripcion(EstadoCesionSolicitada.TXT_PENDIENTE);

    		CesionSolicitadaMNC nuevoRegistro = new CesionSolicitadaMNC();
    		nuevoRegistro.setEstatus(estatus);
    		nuevoRegistro.setFechaImplementacion(this.fechaImplementacion);
    		nuevoRegistro.setMnc(rangoMNC.getMnc());
    		nuevoRegistro.setMsinFin(rangoMNC.getMsinFin());
    		nuevoRegistro.setMsinInicio(rangoMNC.getMsinInicio());
    		nuevoRegistro.setPeriodoImplementacion(this.periodoImplementacion);
    		nuevoRegistro.setSolicitudCesion(this.solicitud);

    		this.listaResumenCesiones.add(nuevoRegistro);
    		this.listaRangosMNC.remove(rangoMNC);
		}

    	return this.listaResumenCesiones;
    }

    /**
     * Guarda los cambios realizados hasta el momento en el trámite/solicitud.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {

    	try {

    		//1.- Guardamos los cambios y generamos los nuevos registros
            this.solicitud.setCesionesSolicitadas(this.listaResumenCesiones);
            this.solicitud = this.mncfacade.saveSolicitudCesion(this.solicitud);

            //2.- Actualizamos la solicitud para todos los tabs
            this.getWizard().setSolicitud(this.solicitud);

            return true;

    	} catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }

    	return false;
    }

    /**
     * Aplica las asignaciones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las asignaciones.
     */
    private boolean aplicarCesiones() {

    	try {
    		
    		//1.- Aplicamos la asignaciones solicitadas y generación de rangos.
    		SolicitudCesionMNC solCesion = mncfacade.applyCesionesSolicitadas(solicitud);
 
    		//2.- Asociamos la nueva instancia de solicitud al Wizard
            this.getWizard().setSolicitud(solCesion);

            //3.- Una vez persistidas las asignaciones rehacemos la tabla de resumen para que todas
            // tengan el id ya generado
            solicitud = solCesion;
            listaResumenCesiones.clear();
            listaResumenCesiones.addAll(solicitud.getCesionesSolicitadas());

            return true;
    		
    	} catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            
            if (e.getMessage().contains("NUEVO_ASIGNATARIO")) {
        		String[] mensajeArreglo = e.getMessage().split("\\|");
        		MensajesBean.addErrorMsg(MSG_ID, "El código de red móvil "+mensajeArreglo[1]+ 
        				" ya no se encuenta asignado al solicitante, actualmente esta con " + mensajeArreglo[2] + " favor de revisar la información.", "");
        	} else if (e.getMessage().contains("CAMBIO_ESTATUS")) {
        		String[] mensajeArreglo = e.getMessage().split("\\|");
        		MensajesBean.addErrorMsg(MSG_ID, "El código de red móvil "+mensajeArreglo[1]+ 
        				" se ha modificado a estatus " + mensajeArreglo[2] + " por lo que no es posible asignarlo.", "");
        	} else {
        		MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        	}
        }

        return false;
    }

    /**
     * Aplica las asignaciones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las asignaciones.
     */
    private boolean aplicarCesionesAlcambioDePestania() {

    	try {

    		//1.- Aplicamos las cesiones solicitadas y generación de rangos.
    		SolicitudCesionMNC solCesion = mncfacade.applyCesionesSolicitadasYActualizaEstatusSolicitud(solicitud);
 
    		//2.- Asociamos la nueva instancia de solicitud al Wizard
            this.getWizard().setSolicitud(solCesion);

            return true;
    		
    	} catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            
            if (e.getMessage().contains("NUEVO_ASIGNATARIO")) {
        		String[] mensajeArreglo = e.getMessage().split("\\|");
        		MensajesBean.addErrorMsg(MSG_ID, "El código de red móvil "+mensajeArreglo[1]+ 
        				" ya no se encuenta asignado al solicitante, actualmente esta con " + mensajeArreglo[2] + " favor de revisar la información.", "");
        	} else if (e.getMessage().contains("CAMBIO_ESTATUS")) {
        		String[] mensajeArreglo = e.getMessage().split("\\|");
        		MensajesBean.addErrorMsg(MSG_ID, "El código de red móvil "+mensajeArreglo[1]+ 
        				" se ha modificado a estatus " + mensajeArreglo[2] + " por lo que no es posible asignarlo.", "");
        	} else {
        		MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        	}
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
	 * @return the listaMNC
	 */
	public List<MNC> getListaMNC() {
		return listaMNC;
	}

	/**
	 * @return the mncSeleccionado
	 */
	public MNC getMncSeleccionado() {
		return mncSeleccionado;
	}

	/**
	 * @param mncSeleccionado the mncSeleccionado to set
	 */
	public void setMncSeleccionado(MNC mncSeleccionado) {
		this.mncSeleccionado = mncSeleccionado;
	}

	/**
	 * @return the listaRangosMNC
	 */
	public List<RangoMNC> getListaRangosMNC() {
		return listaRangosMNC;
	}

	/**
	 * @param listaRangosMNC the listaRangosMNC to set
	 */
	public void setListaRangosMNC(List<RangoMNC> listaRangosMNC) {
		this.listaRangosMNC = listaRangosMNC;
	}

	/**
	 * @return the codigosSeleccionados
	 */
	public List<RangoMNC> getCodigosSeleccionados() {
		return codigosSeleccionados;
	}

	/**
	 * @param codigosSeleccionados the codigosSeleccionados to set
	 */
	public void setCodigosSeleccionados(List<RangoMNC> codigosSeleccionados) {
		this.codigosSeleccionados = codigosSeleccionados;
	}

	/**
	 * @return the implementacionInmediata
	 */
	public boolean isImplementacionInmediata() {
		return implementacionInmediata;
	}

	/**
	 * @param implementacionInmediata the implementacionInmediata to set
	 */
	public void setImplementacionInmediata(boolean implementacionInmediata) {
		this.implementacionInmediata = implementacionInmediata;
	}

	/**
	 * @return the periodoImplementacion
	 */
	public String getPeriodoImplementacion() {
		return periodoImplementacion;
	}

	/**
	 * @param periodoImplementacion the periodoImplementacion to set
	 */
	public void setPeriodoImplementacion(String periodoImplementacion) {
		this.periodoImplementacion = periodoImplementacion;
	}

	/**
	 * @return the tipoPeriodoImplementacion
	 */
	public String getTipoPeriodoImplementacion() {
		return tipoPeriodoImplementacion;
	}

	/**
	 * @param tipoPeriodoImplementacion the tipoPeriodoImplementacion to set
	 */
	public void setTipoPeriodoImplementacion(String tipoPeriodoImplementacion) {
		this.tipoPeriodoImplementacion = tipoPeriodoImplementacion;
	}

	/**
	 * @return the fechaImplementacion
	 */
	public Date getFechaImplementacion() {
		return fechaImplementacion;
	}

	/**
	 * @param fechaImplementacion the fechaImplementacion to set
	 */
	public void setFechaImplementacion(Date fechaImplementacion) {
		this.fechaImplementacion = fechaImplementacion;
	}

	/**
	 * @return the fechaImplCalendario
	 */
	public boolean isFechaImplCalendario() {
		return fechaImplCalendario;
	}

	/**
	 * @param fechaImplCalendario the fechaImplCalendario to set
	 */
	public void setFechaImplCalendario(boolean fechaImplCalendario) {
		this.fechaImplCalendario = fechaImplCalendario;
	}

	/**
	 * @return the listaResumenCesiones
	 */
	public List<CesionSolicitadaMNC> getListaResumenCesiones() {
		return listaResumenCesiones;
	}

	/**
	 * @param listaResumenCesiones the listaResumenCesiones to set
	 */
	public void setListaResumenCesiones(List<CesionSolicitadaMNC> listaResumenCesiones) {
		this.listaResumenCesiones = listaResumenCesiones;
	}

	/**
	 * @return the salvarHabilitado
	 */
	public boolean isSalvarHabilitado() {
		return salvarHabilitado;
	}

	/**
	 * @param salvarHabilitado the salvarHabilitado to set
	 */
	public void setSalvarHabilitado(boolean salvarHabilitado) {
		this.salvarHabilitado = salvarHabilitado;
	}

	/**
	 * @return the codigoCesionEliminar
	 */
	public CesionSolicitadaMNC getCodigoCesionEliminar() {
		return codigoCesionEliminar;
	}

	/**
	 * @param codigoCesionEliminar the codigoCesionEliminar to set
	 */
	public void setCodigoCesionEliminar(CesionSolicitadaMNC codigoCesionEliminar) {
		this.codigoCesionEliminar = codigoCesionEliminar;
	}

}
