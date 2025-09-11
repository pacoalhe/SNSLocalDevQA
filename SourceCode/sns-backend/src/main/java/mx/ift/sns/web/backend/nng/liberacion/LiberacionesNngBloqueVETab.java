package mx.ift.sns.web.backend.nng.liberacion;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.nng.LiberacionSolicitadaNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionNng;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/**
 * Clase de respaldo para el Tab/Pestaña de 'Liberación' de Numeración No Geográfica.
 */
public class LiberacionesNngBloqueVETab extends TabWizard {

	/** Serialización. */
	private static final long serialVersionUID = -7706633479664097761L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(LiberacionesNngBloqueVETab.class);

    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_LiberacionesNNG";
    
    /** Tiempo default para el periodo de reserva */
    private static final String PERIODO_BASE_RESERVA = "0";
    
    /** El tipo de periodo de reserva que se esta utilizando, en este caso es en días el cálculo */
    private static final String TIPO_PERIODO_RESERVA_DIAS = "0";

    /** Tiempo default para el periodo de implementación */
    private static final String PERIODO_BASE_IMPLEMENTACION = "0";
    
    /** Tiempo default para el periodo de implementación pero cuando tiene una fecha de reserva */
    private static final String PERIODO_BASE_IMPLEMENTACION_CON_RESERVA = "1";

    /** El tipo de periodo de reserva que se esta utilizando, een este caso es en días el cálculo */
    private static final String TIPO_PERIODO_IMPLEMENTACION_DIAS = "0";
    
    /** El tipo de periodo de reserva que se esta utilizando, een este caso es en meses el cálculo */
    private static final String TIPO_PERIODO_IMPLEMENTACION_MESES = "1";
    
    /** El tipo de periodo de reserva que se esta utilizando, en este caso es una fecha que se selecciona del calendario */
    private static final String TIPO_PERIODO_IMPLEMENTACION_CALENDARIO = "2";

    /** Facade de Servicios de Numeración No Geográfica. */
    private INumeracionNoGeograficaFacade nngFacade;

    /** Información de la petición de Solicitud. */
    private SolicitudLiberacionNng solicitud;

    /** Lista de liberaciones solicitadas. */
    private List<LiberacionSolicitadaNng> listaLiberaciones;
    
    /** Lista de liberaciones solicitadas que se seleccionan para actualizar la fecha de reserva o implementacion. */
    private List<LiberacionSolicitadaNng> listaLiberacionesSeleccionadas;

    /** Fecha de implementación de la liberación. */
    private Date fechaImplementacion;

    /** Indica si la implementación es inmediata o programada. */
    private boolean implementacionInmediata = true;

    /** Liberacion Solicitada seleccionada en la tabla de liberaciones. */
    private LiberacionSolicitadaNng libSolSeleccionada;

    /** Tipo de Periodo de Reserva (Días / Meses). */
    private String tipoPeriodoReserva;

    /** Periodo de reserva de la numeración. */
    private String periodoReserva = PERIODO_BASE_RESERVA;

    /** Fecha de Finalización del Perido de Reserva. */
    private Date fechaFinReserva;

    /** Mensaje de información para liberación de rangos con arrendamiento. */
    private String rangoArrendadoMsg = "";

    /** Días / meses / fecha indicada para la implementación programada. */
    private String periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
    
    /** Tipo de Fecha de Implementación (Calendario / Días / Meses). */
    private String tipoPeriodoImplementacion;
    
    /** Indica si la fecha de implementación se selecciona usando el calendario. */
    private boolean fechaImplCalendario = true;

    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Liberaciones'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pNngFacade Facade de Servicios de Numeración No Geográfica.
     */
    public LiberacionesNngBloqueVETab(Wizard pWizard, INumeracionNoGeograficaFacade pNngFacade) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);

        // Asociamos la solicitud que usaremos en todo el Wizard. Es posible que
        // la referencia del Wizzard padre cambie en función de los pasos previos,
        // por eso hay que actualizar la referencia al llegar a éste tab usando
        // el método actualizaCampos();
        solicitud = (SolicitudLiberacionNng) getWizard().getSolicitud();

        // Asociamos el Servicio
        nngFacade = pNngFacade;
    }

    @Override
    public void cargaValoresIniciales() {
        try {
            // Inicializaciones para cargar los campos de Faces sin errores
            this.listaLiberaciones = new ArrayList<LiberacionSolicitadaNng>();
            this.listaLiberacionesSeleccionadas = new ArrayList<LiberacionSolicitadaNng>();

            // Fecha de Implementación y cuarentena
            this.implementacionInmediata = true;
            this.fechaImplCalendario = true;
            this.periodoReserva = PERIODO_BASE_RESERVA;
            this.tipoPeriodoReserva = TIPO_PERIODO_RESERVA_DIAS;
            this.periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
            this.tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            this.fechaFinReserva = new Date();
            this.fechaImplementacion = new Date();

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
            	 if(!solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
            		 resultado = (this.guardarCambios() && this.aplicarLiberacionesAlcambioDePestania());
            	 }
            	 else {
            		 resultado=true;
            	 }
            }
        } else {
            // El tab no se puede editar, permitimos pasar directamente a la siguiente
            // pestaña.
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

            // La solicitud del Wizard ha cambiado de instancia desde que se generó en
            // el constructor. Es necesario actualizar la referecnia en el tab.
            solicitud = (SolicitudLiberacionNng) getWizard().getSolicitud();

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

                for (LiberacionSolicitadaNng libSol : listaLiberaciones) {
                    existeRango = true;
                    if (libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {
                        if (libSol.getFraccionamientoRango().equals("N")) {
                            RangoSerieNng rangoOriginal = nngFacade.getRangoSerie(
                                    libSol.getIdClaveServicio(),
                                    libSol.getSna(),
                                    libSol.getNumInicio(),
                                    libSol.getProveedorCesionario());
                            existeRango = (rangoOriginal != null);
                        } else {
                            // Rango seleccionado para fraccionar
                            RangoSerieNng rangoOriginal = nngFacade.getRangoSerieByFraccion(
                                    libSol.getIdClaveServicio(),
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
                        sbAviso.append(", Clave Serv.: ").append(libSol.getIdClaveServicio());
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

            }
            
            // Inicializamos de nuevo la parte del periodo
            this.implementacionInmediata = true;
            this.inicializarFechaImplementacion();

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    @Override
    public void resetTab() {

        if (this.isIniciado()) {
            this.implementacionInmediata = true;
            this.fechaImplementacion = new Date();

            this.periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
            this.fechaImplCalendario = true;
            this.tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            this.periodoReserva = PERIODO_BASE_RESERVA;
            this.tipoPeriodoReserva = TIPO_PERIODO_RESERVA_DIAS;
            this.fechaFinReserva = new Date();
            
            this.listaLiberaciones.clear();
            this.listaLiberacionesSeleccionadas.clear();
            
            this.libSolSeleccionada = null;
        }
    }
    
    /** Método invocado al pulsar sobre el botón de implementación inmediata. */
    public void inicializarFechaImplementacion() {

    	if (implementacionInmediata) {

        	fechaImplementacion = FechasUtils.getFechaHoy();
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
            fechaImplCalendario = false;
            
            this.periodoReserva = PERIODO_BASE_RESERVA;
			this.tipoPeriodoReserva = TIPO_PERIODO_RESERVA_DIAS;
			this.fechaFinReserva = new Date();

        } else {
            // La fecha de implementación programada siempre es a partir de mañana.
            fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION_CON_RESERVA;
            fechaImplCalendario = true;
        }

        // Actualizamos las fechas del Periodo de Cuarentena.
        actualizarFechaFinReserva();
    }
    
    /** Método invocado al pulsar sobre fecha de implementación. */
    public void actualizarFechaFinReserva() {
        // Las validaciones client-side nos aseguran que llegue un valor entero positivo
        int intReserva = Integer.parseInt(this.periodoReserva);
        if (intReserva == 0) {
            fechaFinReserva = fechaImplementacion;
        } else if (intReserva > 0) {
            if (tipoPeriodoReserva.equals(TIPO_PERIODO_RESERVA_DIAS)) {
                // Perido de reserva indicado en días.
                fechaFinReserva = FechasUtils.calculaFecha(fechaImplementacion, intReserva, 0, 0);
            } else {
                // Perido de reserva indicado en meses.
                fechaFinReserva = FechasUtils.calculaFecha(fechaImplementacion, 0, intReserva, 0);
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "El periodo de reserva indicado no es válido.", "");
            fechaFinReserva = fechaImplementacion;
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
    	for (LiberacionSolicitadaNng registro : listaLiberacionesSeleccionadas) {
    		
    		//Limpiamos los valores primero por si anteriormente se cargaron unos
    		registro.setFechaLiberacion(null);
    		registro.setPeriodoImplementacion(null);
    		registro.setTipoPeriodoImplementacion(null);
    		registro.setFechaFinReserva(null);
        	registro.setPeriodoReserva(null);
        	registro.setTipoPeriodoReserva(null);
			
    		//IMPLEMENTACION
    		registro.setFechaLiberacion(FechasUtils.parseFecha(fechaImplementacion));
    		registro.setPeriodoImplementacion(periodoImplementacion);
    		registro.setTipoPeriodoImplementacion(tipoPeriodoImplementacion);
    		
    		//RESERVA
            if (!StringUtils.isEmpty(periodoReserva) && Integer.valueOf(periodoReserva) > 0) {
            	registro.setFechaFinReserva(FechasUtils.parseFecha(fechaFinReserva));
            	registro.setPeriodoReserva(periodoReserva);
            	registro.setTipoPeriodoReserva(tipoPeriodoReserva);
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
    	for (LiberacionSolicitadaNng registro : listaLiberacionesSeleccionadas) {
    		
    		//IMPLEMENTACION
    		registro.setFechaLiberacion(null);
    		registro.setPeriodoImplementacion(null);
    		registro.setTipoPeriodoImplementacion(null);

    		//RESERVA
    		registro.setFechaFinReserva(null);
        	registro.setPeriodoReserva(null);
        	registro.setTipoPeriodoReserva(null);
    	}

    	//Mandamos mensaje de éxito
        StringBuffer sBuf = new StringBuffer();
        sBuf.append(MensajesBean.getTextoResource("liberacion.exitoRemover"));
        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
    }
    
    /** Método invocado al pulsar sobre el botón 'Eliminar' en la tabla de Liberaciones seleccionadas. */
    public void eliminarLiberacion() {
        try {
            PeticionCancelacion checkCancelacion = nngFacade.cancelLiberacion(libSolSeleccionada, true);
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

        // Lista de Liberaciones Solicitadas a eliminar permanentemente
        ArrayList<LiberacionSolicitadaNng> libSolEliminar = new ArrayList<LiberacionSolicitadaNng>();

        try {
            // Eliminamos las liberaciones que se han deseleccionado
            for (LiberacionSolicitadaNng libsol : solicitud.getLiberacionesSolicitadas()) {
                // Ignoramos las liberaciones que ya se hayan ejecutado
                if (libsol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {
                    if ((!arrayContains(listaLiberaciones, libsol))) {
                        // No podemos eliminar una liberación solicitada de la lista mientras estamos
                        // recorriendo la misma lista (ConcurrentModificationException).
                        // Por lo tanto la añadimos a otra lista para eliminarla al salir del bucle.
                        libSolEliminar.add(libsol);
                    }
                }
            }

            // Eliminamos de la solicitud las LiberacionesSolicitadas que se han eliminado de la tabla de Liberaciones.
            for (LiberacionSolicitadaNng libsol : libSolEliminar) {
                // Al tener marcadas las liberacionesSolicitadas como @PrivateOwned en JPA se eliminan automáticamente
                // cuando se guardan los cambios en la solicitud ya que indica que nadie más las utiliza.
                solicitud.removeLiberacionSolicitada(libsol);
            }

            // Agregamos las liberaciones que se han añadido
            for (LiberacionSolicitadaNng libSol : listaLiberaciones) {
                if (!arrayContains(solicitud.getLiberacionesSolicitadas(), libSol)) {
                    solicitud.addLiberacionSolicitada(libSol);
                }
            }

            // Guardamos los cambios y generamos los nuevos registros
            solicitud = nngFacade.saveSolicitudLiberacion(solicitud);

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
     * Aplica las liberaciones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las liberaciones.
     */
    private boolean aplicarLiberaciones() {
        try {
            if (validadRangosALiberar()) {
                // Aplicamos la liberaciones solicitadas y reserva de rangos si es necesario.
                SolicitudLiberacionNng solLib = nngFacade.applyLiberacionesSolicitadas(solicitud);

                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(solLib);
                
                // Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de liberaciones para que todas
                // tengan el id ya generado
                solicitud = solLib;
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
     * Aplica las liberaciones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las liberaciones.
     */
    private boolean aplicarLiberacionesAlcambioDePestania() {
        try {
            if (validadRangosALiberar()) {
                // Aplicamos la liberaciones solicitadas y reserva de rangos si es necesario.
                SolicitudLiberacionNng solLib = nngFacade.applyLiberacionesSolicitadasYActualizaEstatusSolicitud(solicitud);

                    // Asociamos la nueva instancia de solicitud al Wizard
                    this.getWizard().setSolicitud(solLib);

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

        for (LiberacionSolicitadaNng libSol : solicitud.getLiberacionesSolicitadas()) {

        	existeRango = true;
            statusAsignado = true;

            if (libSol.getFechaLiberacion() == null) {
            	StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(libSol.getProveedorCesionario().getNombreCorto());
                sbAviso.append(", Clave Serv.: ").append(libSol.getIdClaveServicio());
                sbAviso.append(", Sna: ").append(libSol.getSna());
                sbAviso.append(", Inicio: ").append(libSol.getNumInicio());
                sbAviso.append(", Final: ").append(libSol.getNumFinal()).append("<br>");
                avisosFechaImplementacion.add(sbAviso.toString());
            }

            
                if (libSol.getFraccionamientoRango().equals("N")) {
                    // Rango seleccionado para ceder completo
                    RangoSerieNng rango = nngFacade.getRangoSerie(
                            libSol.getIdClaveServicio(), libSol.getSna(), libSol.getNumInicio(),
                            libSol.getProveedorCesionario());

                    if (rango != null) {
                        if (!rango.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)) {
                          
                                statusAsignado = false;
                                status = rango.getEstatus().getDescripcion();
                           
                        }
                    } else {
                        existeRango = false;
                    }
                } else {
                    // Rango seleccionado para fraccionar
                    RangoSerieNng rangoOriginal = nngFacade.getRangoSerieByFraccion(
                            libSol.getIdClaveServicio(), libSol.getSna(), libSol.getNumInicio(),
                            libSol.getNumFinal(), libSol.getProveedorCesionario());

                    if (rangoOriginal != null) {
                        if (!rangoOriginal.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)) {
                           
                                statusAsignado = false;
                                status = rangoOriginal.getEstatus().getDescripcion();
                            
                        }
                    } else {
                        existeRango = false;
                    }
                }
            

            if (!existeRango) {
                StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(libSol.getProveedorCesionario().getNombreCorto());
                sbAviso.append(", Clave Serv.: ").append(libSol.getIdClaveServicio());
                sbAviso.append(", Sna: ").append(libSol.getSna());
                sbAviso.append(", Inicio: ").append(libSol.getNumInicio());
                sbAviso.append(", Final: ").append(libSol.getNumFinal()).append("<br>");
                avisosDisponibilidad.add(sbAviso.toString());
            }

            if (!statusAsignado) {
                StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(libSol.getProveedorCesionario().getNombreCorto());
                sbAviso.append(", Clave Serv.: ").append(libSol.getIdClaveServicio());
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
     * Indica si una lista contiene una LiberacionSolicitadaNng sin usar los métos Equals de Object.
     * @param list Lista de objetos LiberacionSolicitadaNng
     * @param ls LiberacionSolicitadaNng a comparar
     * @return True si la LiberacionSolicitadaNng esta en la lista
     * @throws Exception en caso de error
     */
    private boolean arrayContains(List<LiberacionSolicitadaNng> list, LiberacionSolicitadaNng ls) throws Exception {

        // Cuando se guardan los cambios las LiberacionesSolicitadas tienen otra instancia diferente dada
        // por JPA y, por lo tanto, no se pueden comparar con las almacenadas en la lista interna. Es necesario
        // comparar por los campos clave para saber si nos estamos refiriendo a la misma.

        for (LiberacionSolicitadaNng libSol : list) {
            if (libSol.getIdClaveServicio().intValue() == ls.getIdClaveServicio().intValue()
                    && libSol.getSna().intValue() == ls.getSna().intValue()
                    && libSol.getNumInicio().equals(ls.getNumInicio())) {
                return true;
            }
        }
        return false;
    }

    // GETTERS & SETTERS
    
    /**
     * Habilita o deshabilita el botón de 'Guardar Cambios'.
     * @return True para habilitar el botón
     */
    public boolean isSalvarHabilitado() {
        return (listaLiberaciones != null && !listaLiberaciones.isEmpty());
    }

    /**
     * Fecha de implementación de la liberación.
     * @return Fecha
     */
    public Date getFechaImplementacion() {
        return fechaImplementacion;
    }

    /**
     * Fecha de implementación de la liberación.
     * @param fechaImplementacion Fecha
     */
    public void setFechaImplementacion(Date fechaImplementacion) {
        this.fechaImplementacion = fechaImplementacion;
    }

    /**
     * Lista de liberaciones solicitadas.
     * @return List
     */
    public List<LiberacionSolicitadaNng> getListaLiberaciones() {
        return listaLiberaciones;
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
     * Liberacion Solicitada seleccionada en la tabla de liberaciones.
     * @return LiberacionSolicitadaNng
     */
    public LiberacionSolicitadaNng getLibSolSeleccionada() {
        return libSolSeleccionada;
    }

    /**
     * Liberacion Solicitada seleccionada en la tabla de liberaciones.
     * @param libSolSeleccionada LiberacionSolicitadaNng
     */
    public void setLibSolSeleccionada(LiberacionSolicitadaNng libSolSeleccionada) {
        this.libSolSeleccionada = libSolSeleccionada;
    }

    /**
     * Perido de reserva de la numeración.
     * @return String
     */
    public String getPeriodoReserva() {
        return periodoReserva;
    }

    /**
     * Perido de reserva de la numeración.
     * @param periodoReserva int
     */
    public void setPeriodoReserva(String periodoReserva) {
        this.periodoReserva = periodoReserva;
    }

    /**
     * Tipo de Periodo de Reserva (Días / Meses).
     * @return String
     */
    public String getTipoPeriodoReserva() {
        return tipoPeriodoReserva;
    }

    /**
     * Tipo de Periodo de Reserva (Días / Meses).
     * @param tipoPeriodoReserva String
     */
    public void setTipoPeriodoReserva(String tipoPeriodoReserva) {
        this.tipoPeriodoReserva = tipoPeriodoReserva;
    }

    /**
     * Fecha de Finalización del Perido de Reserva.
     * @return Date
     */
    public Date getFechaFinReserva() {
        return fechaFinReserva;
    }

    /**
     * Información de la Solicitud de liberación.
     * @return the solicitud
     */
    public SolicitudLiberacionNng getSolicitud() {
        return solicitud;
    }

    /**
     * Mensaje de información para cesión de rangos con arrendamiento.
     * @return String
     */
    public String getRangoArrendadoMsg() {
        return rangoArrendadoMsg;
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
	 * @param fechaFinReserva the fechaFinReserva to set
	 */
	public void setFechaFinReserva(Date fechaFinReserva) {
		this.fechaFinReserva = fechaFinReserva;
	}

	/**
	 * @return the listaLiberacionesSeleccionadas
	 */
	public List<LiberacionSolicitadaNng> getListaLiberacionesSeleccionadas() {
		return listaLiberacionesSeleccionadas;
	}

	/**
	 * @param listaLiberacionesSeleccionadas the listaLiberacionesSeleccionadas to set
	 */
	public void setListaLiberacionesSeleccionadas(List<LiberacionSolicitadaNng> listaLiberacionesSeleccionadas) {
		this.listaLiberacionesSeleccionadas = listaLiberacionesSeleccionadas;
	}


    public Date getFechaLiberacionPlusOneDay(){
        if(fechaImplementacion!=null){
            if(periodoReserva==null || periodoReserva.equals(PERIODO_BASE_RESERVA)){
                return  fechaImplementacion;
            }
            else {
                return  FechasUtils.calculaFecha(fechaImplementacion,1,0,0);
            }

        }
        return  null;
    }
}
