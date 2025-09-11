package mx.ift.sns.web.backend.ng.liberacion;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.LiberacionSolicitadaNg;
import mx.ift.sns.modelo.ng.RangoSerie;
import mx.ift.sns.modelo.ng.SolicitudLiberacionNg;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

public class LiberacionesNgVETab extends TabWizard {

	/** Serialización. */
	private static final long serialVersionUID = -915555755465013837L;
	
	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(LiberacionesNgVETab.class);

    /** Tiempo default para el periodo de reserva */
    private static final String PERIODO_BASE_RESERVA = "0";
    
    /** El tipo de periodo de reserva que se esta utilizando, en este caso es en días el cálculo */
    private static final String TIPO_PERIODO_RESERVA_DIAS = "0";
    
    /** El tipo de periodo de reserva que se esta utilizando, en este caso es en meses el cálculo */
    private static final String TIPO_PERIODO_RESERVA_MESES = "1";

    /** El tipo de periodo de reserva que se esta utilizando, en este caso es una fecha que se selecciona del calendario */
    private static final String TIPO_PERIODO_IMPLEMENTACION_CALENDARIO = "2";
    
    /** Tiempo default para el periodo de implementación */
    private static final String PERIODO_BASE_IMPLEMENTACION = "0";

    /** Tiempo default para el periodo de implementación pero cuando tiene una fecha de reserva */
    private static final String PERIODO_BASE_IMPLEMENTACION_CON_RESERVA = "1";

    /** El tipo de periodo de reserva que se esta utilizando, een este caso es en días el cálculo */
    private static final String TIPO_PERIODO_IMPLEMENTACION_DIAS = "0";
    
    /** El tipo de periodo de reserva que se esta utilizando, een este caso es en meses el cálculo */
    private static final String TIPO_PERIODO_IMPLEMENTACION_MESES = "1";
    
    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_LiberacionesVE";

    /** Servicio de Numeración Geográfica. */
    private INumeracionGeograficaService ngService;

    /** Información de la petición de Solicitud. */
    private SolicitudLiberacionNg solicitud;
    
    /** Indica si la implementación es inmediata o programada. */
    private boolean implementacionInmediata;
    
    /** Tipo de Fecha de Implementación (Calendario / Días / Meses). */
    private String tipoPeriodoImplementacion;
    
    /** Días / meses / fecha indicada para la implementación programada. */
    private String periodoImplementacion;
    
    /** Indica si la fecha de implementación se selecciona usando el calendario. */
    private boolean fechaImplCalendario;
    
    /** Periodo de reserva de la numeración. */
    private String periodoReserva;
    
    /** Fecha de Finalización del Perido de Reserva. */
    private Date fechaInicioReserva;
    
    /** Fecha de Finalización del Perido de Reserva. */
    private Date fechaFinReserva;

    /** Fecha de implementación de la liberación. */
    private Date fechaImplementacion;
    
    /** Tipo de Periodo de Reserva (Días / Meses). */
    private String tipoPeriodoReserva;
    
    /** Lista de liberaciones solicitadas. */
    private List<LiberacionSolicitadaNg> listaLiberaciones;

    /** Lista de liberaciones solicitadas que se seleccionan para actualizar la fecha de reserva o implementacion. */
    private List<LiberacionSolicitadaNg> listaLiberacionesSeleccionadas;
    
    /** Liberacion Solicitada seleccionada en la tabla de liberaciones. */
    private LiberacionSolicitadaNg libSolSeleccionada;

    EstadoLiberacionSolicitada estatusLiberado = new EstadoLiberacionSolicitada();
    EstadoLiberacionSolicitada estatusProgramado = new EstadoLiberacionSolicitada();


    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Generales'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pNgService Servicio de Numeración Geográfica
     */
    public LiberacionesNgVETab(Wizard pWizard, INumeracionGeograficaService pNgService) {
    	
    	 // Asociamos el Wizard padre a la pestaña que representa este Tab
         this.setWizard(pWizard);

         // Asociamos la solicitud que usaremos en todo el Wizard. Es posible que
         // la referencia del Wizzard padre cambie en función de los pasos previos,
         // por eso hay que actualizar la referencia al llegar a éste tab usando
         // el método actualizaCampos();
         this.solicitud = (SolicitudLiberacionNg) getWizard().getSolicitud();

         // Asociamos el Servicio
         this.ngService = pNgService;

        estatusLiberado.setCodigo(EstadoLiberacionSolicitada.LIBERADO);
        estatusProgramado.setCodigo(EstadoLiberacionSolicitada.PERIODO_RESERVA);
    }
    
    @Override
    public void cargaValoresIniciales() {
    	try {

    		// Fecha de Implementación y Reserva
    		this.implementacionInmediata = true;
    		this.fechaImplCalendario = true;
    		this.periodoReserva = PERIODO_BASE_RESERVA;
    		this.tipoPeriodoReserva = TIPO_PERIODO_RESERVA_MESES;
    		this.periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
    		this.tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
    		this.fechaInicioReserva = FechasUtils.calculaFecha(1, 0, 0);
    		this.fechaFinReserva = FechasUtils.calculaFecha(1, 0, 0);
    		this.fechaImplementacion = new Date();

    		this.listaLiberaciones = new ArrayList<LiberacionSolicitadaNg>();
    		this.listaLiberacionesSeleccionadas = new ArrayList<LiberacionSolicitadaNg>();
    		
    	} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0004));
        }
    }

	@Override
	public boolean isAvanzar() {
		
		boolean resultado = true;

		if (this.isTabHabilitado()) {
			// Continuamos siempre y cuando haya liberaciones por procesar
            if (listaLiberaciones.isEmpty()) {
                MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("liberacion.almenosUna"), "");
                resultado = false;
            } else {
                resultado = (this.guardarCambios() && this.aplicarLiberacionesAlcambioDePestania());
            }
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
		
			// La solicitud del Wizard ha cambiado de instancia desde que se generó en
	        // el constructor. Es necesario actualizar la referecnia en el tab.
	        solicitud = (SolicitudLiberacionNg) getWizard().getSolicitud();
	        
	        // Mientras una solicitud no esté cancelada sigue siendo editable.
	        if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {
	        	
	        	// Para Canceladas mostramos la información de las Liberaciones realizadas
                listaLiberaciones.clear();
                listaLiberacionesSeleccionadas.clear();
                listaLiberaciones.addAll(solicitud.getLiberacionesSolicitadas());
	        	
	        } else {
	        	
                // Actualizamos las solicitudes pendientes
                listaLiberaciones.clear();
                listaLiberacionesSeleccionadas.clear();
                if (solicitud.getLiberacionesSolicitadas() != null) {
                    listaLiberaciones.addAll(solicitud.getLiberacionesSolicitadas());
                }
                
                List<String> avisosRangosCambiados = new ArrayList<String>();
                boolean existeRango = true;

                for (LiberacionSolicitadaNg libSol : listaLiberaciones) {
                    existeRango = true;
                    if (libSol.getEstado().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {
                        if (libSol.getFraccionamientoRango().equals("N")) {
                            existeRango = ngService.existeRangoSerie(
                                    libSol.getIdNir(),
                                    libSol.getSna(),
                                    libSol.getNumInicio(),
                                    libSol.getProveedorCesionario());
                        } else {
                            // Rango seleccionado para fraccionar
                            RangoSerie rangoOriginal = ngService.getRangoSerieByFraccion(
                                    libSol.getIdNir(),
                                    libSol.getSna(),
                                    libSol.getNumInicio(),
                                    libSol.getNumFinal(),
                                    libSol.getProveedorCesionario());

                            existeRango = (rangoOriginal != null);
                        }
                    }

                    if (!existeRango) {
                        StringBuffer sbAviso = new StringBuffer();
                        sbAviso.append("Asignatario: ").append(libSol.getProveedorCesionario().getNombreCorto());
                        sbAviso.append(", Nir: ").append(libSol.getCdgNir());
                        sbAviso.append(", Sna: ").append(libSol.getSna());
                        sbAviso.append(", Inicio: ").append(libSol.getNumInicio());
                        sbAviso.append(", Final: ").append(libSol.getNumFinal()).append("<br>");
                        avisosRangosCambiados.add(sbAviso.toString());
                    }
                }
                
                // Avisos de rangos que ya no existen y no se pueden ceder
                if (!avisosRangosCambiados.isEmpty()) {
                    StringBuffer sbAviso = new StringBuffer();
                    sbAviso.append("Los siguientes rangos han sido modificados o desasignados:<br>");
                    for (String aviso : avisosRangosCambiados) {
                        sbAviso.append(aviso);
                    }
                    MensajesBean.addErrorMsg(MSG_ID, sbAviso.toString(), "");
                }
                
                // Inicializamos de nuevo la parte del periodo
                this.implementacionInmediata = true;
                this.inicializarFechaImplementacion();
	        }

		} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }  
	}

	@Override
	public void resetTab() {

		if (this.isIniciado()) {

			// Fecha de Implementación y cuarentena
			this.implementacionInmediata = true;
			this.fechaImplCalendario = true;
			this.periodoReserva = PERIODO_BASE_RESERVA;
			this.tipoPeriodoReserva = TIPO_PERIODO_RESERVA_DIAS;
			this.periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
			this.tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
			this.fechaInicioReserva = FechasUtils.calculaFecha(1, 0, 0);
			this.fechaFinReserva = FechasUtils.calculaFecha(1, 0, 0);
			this.fechaImplementacion = new Date();
			
			this.listaLiberaciones.clear();
			this.listaLiberacionesSeleccionadas.clear();
			
			this.libSolSeleccionada = null;
		}
	}

	/** Método invocado al pulsar sobre el botón de implementación inmediata. */
    public void inicializarFechaImplementacion() {

    	if (this.implementacionInmediata) {

            this.fechaImplementacion = FechasUtils.getFechaHoy();
            this.tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            this.periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
            this.fechaImplCalendario = false;
            
            this.periodoReserva = PERIODO_BASE_RESERVA;
			this.tipoPeriodoReserva = TIPO_PERIODO_RESERVA_MESES;
			this.fechaInicioReserva = FechasUtils.calculaFecha(1, 0, 0);
			this.fechaFinReserva = FechasUtils.calculaFecha(1, 0, 0);
			
        } else {
            // La fecha de implementación programada siempre es a partir de mañana.
            this.fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            this.tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            this.periodoImplementacion = PERIODO_BASE_IMPLEMENTACION_CON_RESERVA;
            this.fechaImplCalendario = true;
            
            // La fecha de reserva siempre va a ser un día despues de la fecha de implementación
            this.periodoReserva = PERIODO_BASE_RESERVA;
			this.tipoPeriodoReserva = TIPO_PERIODO_RESERVA_MESES;
			this.fechaInicioReserva = FechasUtils.calculaFecha(2, 0, 0);
			this.fechaFinReserva = FechasUtils.calculaFecha(2, 0, 0);
        }

        // Actualizamos las fechas del Periodo de Cuarentena.
        actualizarFechaFinReserva();
    }

	/** Método invocado al pulsar sobre fecha de implementación. */
    public void actualizarFechaFinReserva() {
        // Las validaciones client-side nos aseguran que llegue un valor entero positivo
        int intReserva = Integer.parseInt(this.periodoReserva);
        if (intReserva == 0) {
        	//siempre van a ser un dia despues de la fecha de implementación
        	fechaInicioReserva = FechasUtils.calculaFecha(fechaImplementacion, 1, 0, 0);
            fechaFinReserva = FechasUtils.calculaFecha(fechaImplementacion, 1, 0, 0);
        } else if (intReserva > 0) {
        	
        	fechaInicioReserva = FechasUtils.calculaFecha(fechaImplementacion, 1, 0, 0);
        	
            if (this.tipoPeriodoReserva.equals(TIPO_PERIODO_RESERVA_DIAS)) {
                // Perido de reserva indicado en días.
            	this.fechaFinReserva = FechasUtils.calculaFecha(this.fechaImplementacion, intReserva, 0, 0);
            } else {
                // Perido de reserva indicado en meses.
            	this.fechaFinReserva = FechasUtils.calculaFecha(this.fechaImplementacion, 0, intReserva, 0);
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "El periodo de reserva indicado no es válido.", "");
            fechaInicioReserva = FechasUtils.calculaFecha(fechaImplementacion, 1, 0, 0);
            fechaFinReserva = FechasUtils.calculaFecha(fechaImplementacion, 1, 0, 0);
            periodoReserva = PERIODO_BASE_RESERVA;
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
            if (tipoPeriodoImplementacion.equals(TIPO_PERIODO_IMPLEMENTACION_DIAS)) {
                // Implementación indicada en días
                fechaImplementacion = FechasUtils.calculaFecha(intPeriodo, 0, 0);
                fechaImplCalendario = false;
            } else if (tipoPeriodoImplementacion.equals(TIPO_PERIODO_IMPLEMENTACION_MESES)) {
                // Implementación indicada en meses
                fechaImplementacion = FechasUtils.calculaFecha(0, intPeriodo, 0);
                fechaImplCalendario = false;
            } else {
                // Implementación indicada en el calendario
                fechaImplCalendario = true;
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "El periodo de implementación indicado no es válido.", "");
            fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO; 
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION_CON_RESERVA;
            fechaImplCalendario = true;
        }

        // Actualizamos las fechas del Periodo de Reserva.
        actualizarFechaFinReserva();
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
                        "La fecha de implementación programada no puede ser igual o inferior al día actual.", "");
                fechaImplementacion = fManana;
            }

            // Actualizamos los días comprendidos entre hoy y la fecha de implementación.
            int intPeriodo = (int) FechasUtils.getDiasEntre(FechasUtils.getFechaHoy(), fechaImplementacion);
            periodoImplementacion = String.valueOf(intPeriodo);

            // Actualizamos las fechas del Periodo de Reserva.
            this.actualizarFechaFinReserva();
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

    public void liberarNumeraciones() {
    	
    	if (listaLiberaciones.isEmpty()) {
            MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("liberacion.almenosUna"), "");
            return;
        } 

    	boolean resultado = (this.guardarCambios() && this.aplicarLiberaciones());
        
        if (resultado) {
        	
        	//Mandamos mensaje de éxito
            StringBuffer sBuf = new StringBuffer();
            sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.liberar")).append(" ");
            sBuf.append(solicitud.getId());
            MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");

        } else {

        	MensajesBean.addErrorMsg(MSG_ID, "Error al intentar liberar la o las series favor de intentar de nuevo.", "");
        }
    }

    public void agregarPeriodoImplementacionPeriodoReservaANumeraciones() {

    	//Validamos que no este vacia la lista de registros seleccionados
    	if (listaLiberacionesSeleccionadas.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("liberacion.almenosUna2"), "");
            return;
    	}

    	//Agregamos los datos de las fechas de implementacion y reserva
    	for (LiberacionSolicitadaNg registro : listaLiberacionesSeleccionadas) {
    		
    		//Limpiamos los valores primero por si anteriormente se cargaron unos
    		registro.setFechaLiberacion(null);
    		registro.setPeriodoImplementacion(null);
    		registro.setTipoPeriodoImplementacion(null);
            registro.setFechaInicioCuarentena(null);
    		registro.setFechaFinCuarentena(null);
        	registro.setPeriodoCuarentena(null);
        	registro.setTipoPeriodoCuarentena(null);
			
    		//IMPLEMENTACION
    		registro.setFechaLiberacion(FechasUtils.parseFecha(fechaImplementacion));
    		registro.setPeriodoImplementacion(periodoImplementacion);
    		registro.setTipoPeriodoImplementacion(tipoPeriodoImplementacion);
    		
    		//RESERVA
            if (!StringUtils.isEmpty(periodoReserva) && Integer.valueOf(periodoReserva) > 0) {
            	registro.setFechaInicioCuarentena(FechasUtils.parseFecha(fechaInicioReserva));
            	registro.setFechaFinCuarentena(FechasUtils.parseFecha(fechaFinReserva));
            	registro.setPeriodoCuarentena(periodoReserva);
            	registro.setTipoPeriodoCuarentena(tipoPeriodoReserva);
            }
		}
    	
    	//Mandamos mensaje de éxito
        StringBuffer sBuf = new StringBuffer();
        sBuf.append(MensajesBean.getTextoResource("liberacion.exitoAplicar"));
        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
    }

    public void eliminarPeriodoImplementacionPeriodoReservaANumeraciones() {
    	
    	//Validamos que no este vacia la lista de registros seleccionados
    	if (listaLiberacionesSeleccionadas.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("liberacion.almenosUna2"), "");
            return;
    	}

    	//Eliminamos los datos de las fechas de implementacion y reserva
    	for (LiberacionSolicitadaNg registro : listaLiberacionesSeleccionadas) {
    		
    		//IMPLEMENTACION
    		registro.setFechaLiberacion(null);
    		registro.setPeriodoImplementacion(null);
    		registro.setTipoPeriodoImplementacion(null);

    		//RESERVA
    		registro.setFechaInicioCuarentena(null);
    		registro.setFechaFinCuarentena(null);
        	registro.setPeriodoCuarentena(null);
        	registro.setTipoPeriodoCuarentena(null);
    	}

    	//Mandamos mensaje de éxito
        StringBuffer sBuf = new StringBuffer();
        sBuf.append(MensajesBean.getTextoResource("liberacion.exitoRemover"));
        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
    }

    /** Método invocado al pulsar sobre el botón 'Eliminar' en la tabla de Liberaciones seleccionadas. */
    public void eliminarLiberacion() {
        try {
            PeticionCancelacion checkCancelacion = ngService.cancelLiberacion(libSolSeleccionada, true);
            if (checkCancelacion.isCancelacionPosible()) {
                listaLiberaciones.remove(libSolSeleccionada);
                this.guardarCambios();
            } else {
                MensajesBean.addErrorMsg(MSG_ID, checkCancelacion.getMensajeError(), "");
            }
        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /**
     * Guarda los cambios realizados hasta el momento en el trámite.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {

        try {
        	
        	//Validamos que todas las liberaciones tengan fecha de implementación y/o reserva
        	for (LiberacionSolicitadaNg liberacion : listaLiberaciones) {
				
        		if (liberacion.getFechaLiberacion() == null) {
        			MensajesBean.addErrorMsg(MSG_ID, "La numeración con zona " + 
        					liberacion.getRegion().getIdRegion() + ", Nir " + liberacion.getCdgNir() + ", SNA " + 
        					liberacion.getSna() + " no tiene una fecha de implementación capturada, favor de agregarla antes de continuar.", "");
                    return false;
        		}
			}

            // Agregamos las liberaciones con los cambios que se les han hecho
        	this.solicitud.setLiberacionesSolicitadas(this.listaLiberaciones);
            
            // Guardamos los cambios y generamos los nuevos registros
            solicitud = ngService.saveSolicitudLiberacion(solicitud);

            // Actualizamos la solicitud para todos los tabs
            getWizard().setSolicitud(solicitud);

            // Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de liberaciones para que todas
            // tengan el id ya generado
            listaLiberaciones.clear();
            listaLiberaciones.addAll(solicitud.getLiberacionesSolicitadas());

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
     * Aplica las liberaciones seleccionadas por el usuario justo cuando se cambia de pestaña.
     * @return True si se han aplicado correctamente las liberaciones.
     */
    private boolean aplicarLiberacionesAlcambioDePestania() {
        try {
            if (this.validadRangosALiberar()) {
                // Aplicamos la liberaciones solicitadas y reservamos los rangos si es necesario.
            	SolicitudLiberacionNg sol = ngService.applyLiberacionesSolicitadasYActualizaEstatusSolicitud(solicitud);

                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(sol);
                
                // Continuamos a la siguiente pestaña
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
     * Comprueba que los rangos seleccionados para liberar existen y tienen estatus disponible.
     * @return True si se pueden aplicar las liberaciones.
     * @throws Exception En caso de error.
     */
    private boolean validadRangosALiberar() throws Exception {

        // Antes de aplicar las liberaciones comprobamos que todos los rangos sigan
        // con status 'Asignado'
        List<String> avisosDisponibilidad = new ArrayList<String>();
        List<String> avisosEstatus = new ArrayList<String>();
        List<String> avisosFechaImplementacion = new ArrayList<String>();
        boolean existeRango = true;
        boolean statusAsignado = true;
        String status = null;

        for (LiberacionSolicitadaNg libSol : solicitud.getLiberacionesSolicitadas()) {

            existeRango = true;
            statusAsignado = true;

            if (libSol.getFechaLiberacion() == null) {
            	StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(libSol.getProveedorCesionario().getNombreCorto());
                sbAviso.append(", Nir: ").append(libSol.getCdgNir());
                sbAviso.append(", Sna: ").append(libSol.getSna());
                sbAviso.append(", Inicio: ").append(libSol.getNumInicio());
                sbAviso.append(", Final: ").append(libSol.getNumFinal()).append("<br>");
                avisosFechaImplementacion.add(sbAviso.toString());
            }

            if (libSol.getEstado().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {
                if (libSol.getFraccionamientoRango().equals("N")) {
                    if (ngService.existeRangoSerie(
                            libSol.getIdNir(), libSol.getSna(), libSol.getNumInicio(),
                            libSol.getProveedorCesionario())) {

                        RangoSerie rango = ngService.getRangoSerie(
                                libSol.getIdNir(), libSol.getSna(), libSol.getNumInicio(),
                                libSol.getProveedorCesionario());

                        if (!rango.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
                            // Si esta Reservado puede ser de ésta misma solicitud por ser una implementación
                            // no inmediata
                            if (rango.getEstadoRango().getCodigo().equals(EstadoRango.RESERVADO)) {
                                if (rango.getSolicitud().getId().intValue() != solicitud.getId().intValue()) {
                                    statusAsignado = false;
                                    status = rango.getEstadoRango().getDescripcion();
                                }
                            } else {
                                statusAsignado = false;
                                status = rango.getEstadoRango().getDescripcion();
                            }
                        }
                    } else {
                        existeRango = false;
                    }
                } else {
                    // Rango seleccionado para ceder completo o para fraccionar
                    RangoSerie rangoOriginal = ngService.getRangoSerieByFraccion(
                            libSol.getIdNir(), libSol.getSna(), libSol.getNumInicio(),
                            libSol.getNumFinal(), libSol.getProveedorCesionario());

                    if (rangoOriginal != null) {
                        if (!rangoOriginal.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
                            // Si esta Reservado puede ser de ésta misma solicitud por ser una implementación
                            // no inmediata
                            if (rangoOriginal.getEstadoRango().getCodigo().equals(EstadoRango.RESERVADO)) {
                                if (rangoOriginal.getSolicitud().getId().intValue()
                                != solicitud.getId().intValue()) {
                                    statusAsignado = false;
                                    status = rangoOriginal.getEstadoRango().getDescripcion();
                                }
                            } else {
                                statusAsignado = false;
                                status = rangoOriginal.getEstadoRango().getDescripcion();
                            }
                        }
                    } else {
                        existeRango = false;
                    }
                }
            }

            if (!existeRango) {
                StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(libSol.getProveedorCesionario().getNombreCorto());
                sbAviso.append(", Nir: ").append(libSol.getCdgNir());
                sbAviso.append(", Sna: ").append(libSol.getSna());
                sbAviso.append(", Inicio: ").append(libSol.getNumInicio());
                sbAviso.append(", Final: ").append(libSol.getNumFinal()).append("<br>");
                avisosDisponibilidad.add(sbAviso.toString());
            }

            if (!statusAsignado) {
                StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(libSol.getProveedorCesionario().getNombreCorto());
                sbAviso.append(", Nir: ").append(libSol.getCdgNir());
                sbAviso.append(", Sna: ").append(libSol.getSna());
                sbAviso.append(", Inicio: ").append(libSol.getNumInicio());
                sbAviso.append(", Final: ").append(libSol.getNumFinal());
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

        if (!avisosFechaImplementacion.isEmpty()) {
        	StringBuffer sbAviso = new StringBuffer();
            sbAviso.append("Los siguientes rangos no tienen fecha de implementación:<br>");
            for (String aviso : avisosFechaImplementacion) {
                sbAviso.append(aviso);
            }
            MensajesBean.addErrorMsg(MSG_ID, sbAviso.toString(), "");
        }

        // Si no hay avisos, continuamos con la Cesión
        return (avisosEstatus.isEmpty() && avisosDisponibilidad.isEmpty() && avisosFechaImplementacion.isEmpty());
    }

    /**
     * Aplica las liberaciones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las liberaciones.
     */
    private boolean aplicarLiberaciones() {
        try {
            if (validadRangosALiberar()) {
                // Aplicamos la liberaciones solicitadas y reservamos los rangos si es necesario.
            	SolicitudLiberacionNg sol = ngService.applyLiberacionesSolicitadas(solicitud);

                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(sol);
                
                // Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de liberaciones para que todas
                // tengan el id ya generado
                solicitud = sol;
                listaLiberaciones.clear();
                listaLiberaciones.addAll(solicitud.getLiberacionesSolicitadas());

                // Continuamos a la siguiente pestaña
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
     * Información de la Solicitud de liberación.
     * @return the solicitud
     */
    public SolicitudLiberacionNg getSolicitud() {
        return solicitud;
    }

	/**
	 * @return the periodoReserva
	 */
	public String getPeriodoReserva() {
		return periodoReserva;
	}

	/**
	 * @param periodoReserva the periodoReserva to set
	 */
	public void setPeriodoReserva(String periodoReserva) {
		this.periodoReserva = periodoReserva;
	}

	/**
	 * @return the fechaFinReserva
	 */
	public Date getFechaFinReserva() {
		return fechaFinReserva;
	}

	/**
	 * @param fechaFinReserva the fechaFinReserva to set
	 */
	public void setFechaFinReserva(Date fechaFinReserva) {
		this.fechaFinReserva = fechaFinReserva;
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
	 * @return the tipoPeriodoReserva
	 */
	public String getTipoPeriodoReserva() {
		return tipoPeriodoReserva;
	}

	/**
	 * @param tipoPeriodoReserva the tipoPeriodoReserva to set
	 */
	public void setTipoPeriodoReserva(String tipoPeriodoReserva) {
		this.tipoPeriodoReserva = tipoPeriodoReserva;
	}

	/**
     * Indica si la implementación es inmediata o programada.
     * @return boolean
     */
    public boolean isImplementacionInmediata() {
        return implementacionInmediata;
    }

    /**
     * Indica si la implementación es inmediata o programada.
     * @param implementacionInmediata boolean
     */
    public void setImplementacionInmediata(boolean implementacionInmediata) {
        this.implementacionInmediata = implementacionInmediata;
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
	 * @return the listaLiberaciones
	 */
	public List<LiberacionSolicitadaNg> getListaLiberaciones() {
		return listaLiberaciones;
	}

	/**
	 * @param listaLiberaciones the listaLiberaciones to set
	 */
	public void setListaLiberaciones(List<LiberacionSolicitadaNg> listaLiberaciones) {
		this.listaLiberaciones = listaLiberaciones;
	}

	/**
	 * @return the listaLiberacionesSeleccionadas
	 */
	public List<LiberacionSolicitadaNg> getListaLiberacionesSeleccionadas() {
		return listaLiberacionesSeleccionadas;
	}

	/**
	 * @param listaLiberacionesSeleccionadas the listaLiberacionesSeleccionadas to set
	 */
	public void setListaLiberacionesSeleccionadas(List<LiberacionSolicitadaNg> listaLiberacionesSeleccionadas) {
		this.listaLiberacionesSeleccionadas = listaLiberacionesSeleccionadas;
	}

	/**
     * Habilita o deshabilita el botón de 'Guardar Cambios'.
     * @return True para habilitar el botón
     */
    public boolean isSalvarHabilitado() {
        return (!listaLiberaciones.isEmpty());
    }

	/**
	 * @return the fechaInicioReserva
	 */
	public Date getFechaInicioReserva() {
		return fechaInicioReserva;
	}

	/**
	 * @param fechaInicioReserva the fechaInicioReserva to set
	 */
	public void setFechaInicioReserva(Date fechaInicioReserva) {
		this.fechaInicioReserva = fechaInicioReserva;
	}

	/**
	 * @return the libSolSeleccionada
	 */
	public LiberacionSolicitadaNg getLibSolSeleccionada() {
		return libSolSeleccionada;
	}

	/**
	 * @param libSolSeleccionada the libSolSeleccionada to set
	 */
	public void setLibSolSeleccionada(LiberacionSolicitadaNg libSolSeleccionada) {
		this.libSolSeleccionada = libSolSeleccionada;
	}

}
