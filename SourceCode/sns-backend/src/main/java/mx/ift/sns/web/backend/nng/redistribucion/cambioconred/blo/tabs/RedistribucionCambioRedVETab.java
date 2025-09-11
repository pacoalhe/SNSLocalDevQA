package mx.ift.sns.web.backend.nng.redistribucion.cambioconred.blo.tabs;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.EstatusIntegracionNnCIR;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosRedBloNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedBloNng;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.series.IRangoSerie;
import mx.ift.sns.modelo.solicitud.EstadoRedistribucionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.utils.series.RangosSeriesUtil;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/**
 * Clase de respaldo para el Tab/Pestaña de 'Redistribución' ventanilla electronica.
 */
public class RedistribucionCambioRedVETab extends TabWizard {

	/** Serialización. */
	private static final long serialVersionUID = 6080052033121112748L;

	/** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_Redistribuciones";

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(RedistribucionCambioRedVETab.class);

    /** Tiempo default para el periodo de implementacion */
    private static final String PERIODO_BASE_IMPLEMENTACION = "0";

    /** Tiempo default para el periodo de implementacion pero cuando tiene una fecha de reserva */
    private static final String PERIODO_BASE_IMPLEMENTACION_CON_RESERVA = "1";

    /** El tipo de periodo de reserva que se esta utilizando, een este caso es en dias el calculo */
    private static final String TIPO_PERIODO_IMPLEMENTACION_DIAS = "0";

    /** El tipo de periodo de reserva que se esta utilizando, een este caso es en meses el calculo */
    private static final String TIPO_PERIODO_IMPLEMENTACION_MESES = "1";

    /** El tipo de periodo qe se esta utilizando, en este caso es una fecha que se selecciona del calendario */
    private static final String TIPO_PERIODO_IMPLEMENTACION_CALENDARIO = "2";
    
    /** Campo solicitud redistribucion. */
    private SolicitudIntegracionCIRRedBloNng solicitud;

    /** Indica si la implementacion es inmediata o programada. */
    private boolean implementacionInmediata = true;

    /** DÃ­as / meses / fecha indicada para la implementacion programada. */
    private String periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;

    /** Indica si la fecha de implementacion se selecciona usando el calendario. */
    private boolean fechaImplCalendario = true;

    /** Fecha de implementacion de la redistribucion. */
    private Date fechaImplementacion;

    /** Tipo de Fecha de Implementacion (Calendario / DÃ­as / Meses). */
    private String tipoPeriodoImplementacion;

    /** Lista de fracciones sobre una serie o rangos a fraccionar. */
    private List<IRangoSerie> listaRangosEstadoActual;

    /** Lista de Redistribuciones Solicitadas. */
    private List<IntegracionCIRSolicitadosRedBloNng> listaRedistSol;

    /** Lista de Redistribuciones Solicitadas Seleccionadas. */
    private List<IntegracionCIRSolicitadosRedBloNng> listaRedistribucionesSeleccionadas;

    /** Redistribucion Solicitada Seleccionada. */
    private IntegracionCIRSolicitadosRedBloNng redistSol;

    /** Habilita o deshabilita el botón de 'Guardar Cambios'. */
    private boolean salvarHabilitado = false;

    /** Indicar si hay al menos un registro con estatus programada o pendiente*/
    public boolean algunaProgramadaOPendiente = false;

    /** Servicio del Bean. */
    private INumeracionNoGeograficaFacade nngService;

    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Generales'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pNgService Servicio de Numeración Geográfica
     */
    public RedistribucionCambioRedVETab(Wizard pWizard, INumeracionNoGeograficaFacade pNngService) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);

        // Asociamos la solicitud que usaremos en todo el Wizard. Es posible que
        // la referencia del Wizzard padre cambie en función de los pasos previos,
        // por eso hay que actualizar la referencia al llegar a éste tab usando
        // el método actualizaCampos();
        solicitud = (SolicitudIntegracionCIRRedBloNng) getWizard().getSolicitud();

        // Asociamos el Servicio
        nngService = pNngService;
    }
    
    @Override
    public void cargaValoresIniciales() {
        try {
            
            // Fecha de Implementacion
            fechaImplementacion = new Date();
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;

            listaRangosEstadoActual = new ArrayList<>();
            listaRedistSol = new ArrayList<>();
            listaRedistribucionesSeleccionadas = new ArrayList<>();
        	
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
            // Continuamos siempre y cuando haya cesiones por procesar
            if (listaRedistSol.isEmpty()) {
                MensajesBean.addErrorMsg(MSG_ID,
                        MensajesBean.getTextoResource("redistribucion.errores.almenosUna"), "");
                resultado = false;
            } else {
                resultado = (this.guardarCambios() && this.aplicarRedistribucionesAlcambioDePestania());
            }
        } else {
            // El tab no se puede editar, permitimos pasar directamente a la siguiente pestaña.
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
            solicitud = (SolicitudIntegracionCIRRedBloNng) getWizard().getSolicitud();

            // Si la solicitud no está cancelada sigue siendo editable.
            if (!solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {
            	
                // Actualizamos las tablas de fracciones y resúmenes
                listaRedistSol.clear();
                listaRangosEstadoActual.clear();
                listaRedistribucionesSeleccionadas.clear();
                
                List<String> avisosRangosCambiados = new ArrayList<String>();
                boolean existeRango = true;
                for (IntegracionCIRSolicitadosRedBloNng redSol : solicitud.getIntegracionCIRSolicitadosRedBloNng()) {
                	
                	listaRedistSol.add(redSol);
                    existeRango = true;

	                    RangoSerieNng rangoOriginal = nngService.getRangoSerie(
	                    		redSol.getIdClaveServicio(),
	                    		redSol.getSna(),
	                    		redSol.getNumInicio(),
	                    		redSol.getProveedorSolicitante());
	                    existeRango = (rangoOriginal != null);
	                    
	                    if (existeRango) {
                            listaRangosEstadoActual.add(rangoOriginal);
                        }

                    if (!existeRango) {
                    	StringBuffer sbAviso = new StringBuffer();
                        sbAviso.append("Asignatario: ").append(redSol.getProveedorSolicitante().getNombreCorto());
                        sbAviso.append(", Clave Serv.: ").append(redSol.getIdClaveServicio());
                        sbAviso.append(", Sna: ").append(redSol.getSna());
                        sbAviso.append(", Inicio: ").append(redSol.getNumInicio());
                        sbAviso.append(", Final: ").append(redSol.getNumFinal()).append("<br>");
                        avisosRangosCambiados.add(sbAviso.toString());
                    }
                }

                salvarHabilitado = (!listaRedistSol.isEmpty());

                // Avisos de rangos que ya no existen y no se pueden redistribuir
                if (!avisosRangosCambiados.isEmpty()) {
                    StringBuffer sbAviso = new StringBuffer();
                    sbAviso.append("Los siguientes rangos han sido modificados o desasignados:<br>");
                    for (String aviso : avisosRangosCambiados) {
                        sbAviso.append(aviso);
                    }
                    MensajesBean.addErrorMsg(MSG_ID, sbAviso.toString(), "");
                }
            } else {
                // Para Cesiones Terminadas o Canceladas mostramos la información de las Redistribuciones realizadas
                listaRedistSol.clear();
                listaRedistSol.addAll(solicitud.getIntegracionCIRSolicitadosRedBloNng());
            }
            
            this.habilitarBotonesPorEstatus();
			
		} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
		
	}

	@Override
	public void resetTab() {
		if (this.isIniciado()) {
            listaRangosEstadoActual.clear();
            listaRedistSol.clear();
        }
	}

	/** Metodo invocado al pulsar sobre el boton de implementacion inmediata. */
    public void inicializarFechaImplementacion() {

        if (implementacionInmediata) {

            fechaImplementacion = FechasUtils.getFechaHoy();
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
            fechaImplCalendario = false;

        } else {
            // La fecha de implementacion programada siempre es a partir de mañana.
            fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION_CON_RESERVA;
            fechaImplCalendario = true;
        }
    }

    /** Metodo invocado al pulsar sobre fecha de implementacion. */
    public void actualizarFechaImplementacion() {
        // Las validaciones client-side nos aseguran que llegue un valor entero positivo
        int intPeriodo = Integer.parseInt(this.periodoImplementacion);
        if (intPeriodo == 0) {
            implementacionInmediata = false;
            inicializarFechaImplementacion();
        } else if (intPeriodo > 0) {
            if (tipoPeriodoImplementacion.equals(TIPO_PERIODO_IMPLEMENTACION_DIAS)) {
                // Implementacion indicada en dÃ­as
                fechaImplementacion = FechasUtils.calculaFecha(intPeriodo, 0, 0);
                fechaImplCalendario = false;
            } else if (tipoPeriodoImplementacion.equals(TIPO_PERIODO_IMPLEMENTACION_MESES)) {
                // Implementacion indicada en meses
                fechaImplementacion = FechasUtils.calculaFecha(0, intPeriodo, 0);
                fechaImplCalendario = false;
            } else {
                // Implementacion indicada en el calendario
                fechaImplCalendario = true;
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "El periodo de implementacion indicado no es valido.", "");
            fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION_CON_RESERVA;
            fechaImplCalendario = true;
        }
    }

    /** Valida la fecha de Implementacion. */
    public void validarFechaImplementacion() {
        try {
            // La fecha de implementacion programada siempre es a partir de mañana.
            Date fManana = FechasUtils.calculaFecha(1, 0, 0);

            if (fechaImplementacion == null) {
                fechaImplementacion = fManana;
            } else if (fechaImplementacion.before(fManana)) {
                MensajesBean.addErrorMsg(MSG_ID,
                        "La fecha de implementacion programada no puede ser igual o inferior al dia actual.", "");
                fechaImplementacion = fManana;
            }
            // Actualizamos los dÃ­as comprendidos entre hoy y la fecha de implementacion.
            int intPeriodo = (int) FechasUtils.getDiasEntre(FechasUtils.getFechaHoy(), fechaImplementacion);
            periodoImplementacion = String.valueOf(intPeriodo);

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    public void agregarPeriodoImplementacionANumeraciones() {

    	//Validamos que no este vacia la lista de registros seleccionados
    	if (listaRedistribucionesSeleccionadas.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("integracion.nn.almenosUna2"), "");
            return;
    	}

    	//Agregamos los datos de las fechas de implementacion y reserva
    	for (IntegracionCIRSolicitadosRedBloNng registro : listaRedistribucionesSeleccionadas) {
    		
    		//Limpiamos los valores primero por si anteriormente se cargaron unos
    		registro.setFechaImplementacion(null);
			
    		//IMPLEMENTACION
    		registro.setFechaImplementacion(FechasUtils.parseFecha(fechaImplementacion));

		}
    	
    	//Mandamos mensaje de éxito
        StringBuffer sBuf = new StringBuffer();
        sBuf.append(MensajesBean.getTextoResource("liberacion.exitoAplicar"));
        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
    }

    public void eliminarPeriodoImplementacionANumeraciones() {
    	
    	//Validamos que no este vacia la lista de registros seleccionados
    	if (listaRedistribucionesSeleccionadas.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("integracion.nn.almenosUna2"), "");
            return;
    	}

    	//Eliminamos los datos de las fechas de implementacion y reserva
    	for (IntegracionCIRSolicitadosRedBloNng registro : listaRedistribucionesSeleccionadas) {
    		
    		//IMPLEMENTACION
    		registro.setFechaImplementacion(null);
    	}

    	//Mandamos mensaje de éxito
        StringBuffer sBuf = new StringBuffer();
        sBuf.append(MensajesBean.getTextoResource("liberacion.exitoRemover"));
        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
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

    /** Método invocado al pulsar sobre el botón de 'Eliminar' en la tabla de redistribuciones. */
    public void eliminarRedistribucion() {
        try {
            if (redistSol.getEstatus().getCodigo().equals(EstadoRedistribucionSolicitada.PENDIENTE)) {
                // La redistribución aún no se ha efectuado, basta con eliminar la RedistribuciónSolicitada

                RangoSerieNng rangoInicial = null;
                List<RangoSerieNng> rangosEstatusActual = RangosSeriesUtil.castListaRangoSerieNNG(listaRangosEstadoActual);
                for (RangoSerieNng rango : rangosEstatusActual) {
                    if ((rango.getId().getIdClaveServicio().intValue() == redistSol.getIdClaveServicio().intValue())
                            && (rango.getId().getSna().intValue() == redistSol.getSna().intValue())
                            && (rango.getNumInicioAsInt() <= redistSol.getNumInicioAsInt())
                            && (rango.getNumFinalAsInt() >= redistSol.getNumFinalAsInt())) {
                        rangoInicial = rango;
                        break;
                    }
                }

                // Si no tiene ID, es que aún no se ha persistido y no existe en la solicitud.
                listaRedistSol.remove(redistSol);
                // Actualizamos la tabla de Rangos en Estado Actual.
                listaRangosEstadoActual.remove(rangoInicial);
                // Si ya se habían guardado los cambios, la RedistribuciónSeleccionada existe en la
                // solicitud. Hay que eliminarla.
                if (redistSol.getId() != null) {
                    // Guardamos los cambios y actualizamos la solicitud y redistribuciones solicitadas
                    this.guardarCambios();
                }
                MensajesBean.addInfoMsg(MSG_ID, "Redistribución cancelada correctamente.", "");

            } else {
                // La redistribución ya se ha efectuado, hay que revertir los cambios de redistribución
                PeticionCancelacion checkCancelacion = nngService.cancelRedistribucion(redistSol, true);
                if (checkCancelacion.isCancelacionPosible()) {
                	EstadoRedistribucionSolicitada ers = new EstadoRedistribucionSolicitada();
                    ers.setCodigo(EstadoRedistribucionSolicitada.CANCELADO);
                    redistSol.setEstatus(ers);

                    // Guardamos los cambios y actualizamos la solicitud y redistribuciones solicitadas
                    // Al guardar, los cambios se propagan a las RedistribucionesSolicitadas en cascada
                    this.guardarCambios();

                    if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
                        // RN058: Si todas las redistribuciones están canceladas el trámite pasa a estar
                        // cancelado también.
                        boolean redistCanceladas = true;
                        for (IntegracionCIRSolicitadosRedBloNng redSol : solicitud.getIntegracionCIRSolicitadosRedBloNng()) {
                            redistCanceladas = redistCanceladas
                                    && (redSol.getEstatus().getCodigo().equals(EstadoRedistribucionSolicitada.CANCELADO));
                        }

                        // Cambiamos el estado de la solicitud
                        if (redistCanceladas) {
                            EstadoSolicitud statusCancelada = new EstadoSolicitud();
                            statusCancelada.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
                            solicitud.setEstadoSolicitud(statusCancelada);

                            MensajesBean.addInfoMsg(MSG_ID,
                                    "Se han cancelado todas las redistribuciones."
                                            + " El trámite pasa a estado 'Cancelado'", "");
                            // Guardamos los cambios
                            solicitud = nngService.saveSolicitudConRedBloNng(solicitud);
                            getWizard().setSolicitud(solicitud);
                        } else {
                            MensajesBean.addInfoMsg(MSG_ID, "Redistribución cancelada correctamente.", "");
                        }
                    } else {
                        MensajesBean.addInfoMsg(MSG_ID, "Redistribución cancelada correctamente.", "");
                    }
                } else {
                    MensajesBean.addErrorMsg(MSG_ID,
                            "No ha sido posible cancelar la redistribución: " + checkCancelacion.getMensajeError(), "");
                }
            }

            // Acabamos de eliminar una redistribución solicitada de la tabla de resúmen. Habilitamos
            // el botón de guardar para salvar los cambios.
            salvarHabilitado = true;
        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Método invocado al pulsar sobre el botón 'Aplicar Cambio Concesionario'.
     */
    public void aplicarCambioRed() {

    	if (listaRedistSol.isEmpty()) {
            MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("redistribucion.errores.almenosUna"), "");
            return;
        }

    	boolean resultado = (this.guardarCambios() && this.aplicarRedistribuciones());

    	if (resultado) {

        	//Mandamos mensaje de éxito
            StringBuffer sBuf = new StringBuffer();
            sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.redistribucion")).append(" ");
            sBuf.append(solicitud.getId());
            MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
            
            this.habilitarBotonesPorEstatus();

        } else {
        	MensajesBean.addErrorMsg(MSG_ID, "Error al intentar liberar la o las series favor de intentar de nuevo.", "");
        }
    }

    /**
     * Guarda los cambios realizados hasta el momento en el trámite.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {
        try {

            // Buscamos las redistribuciones que se han deseleccionado/eliminado del resumen de redistribuciones
            // para eliminarlas de base de datos si se habían almacenado anteriormente.
            ArrayList<IntegracionCIRSolicitadosRedBloNng> redistSolEliminar = new ArrayList<IntegracionCIRSolicitadosRedBloNng>();
            for (IntegracionCIRSolicitadosRedBloNng redistSol : solicitud.getIntegracionCIRSolicitadosRedBloNng()) {

                // Procesamos solo las redistribuciones en estado pendiente. Las que estan en estado Cedida
                // ya se han ejecutado o se borrar al cancelarlas.
                if (redistSol.getEstatus().getCodigo().equals(EstadoRedistribucionSolicitada.PENDIENTE)) {
                    if ((!arrayContains(listaRedistSol, redistSol))) {
                        // No podemos eliminar una redistribución solicitada de la lista mientras estamos
                        // recorriendo la misma lista (ConcurrentModificationException).
                        // Por lo tanto la añadimos a otra lista para eliminarla al salir del bucle.
                        redistSolEliminar.add(redistSol);
                    }
                }
            }

            // Eliminamos las RedistribucionesSolicitadas que se han cancelado en la tabla resumen.
            for (IntegracionCIRSolicitadosRedBloNng redistSol : redistSolEliminar) {
                solicitud.removeIntegracionSolicitadas(redistSol);
            }

            // Agregamos a la solicitud las RedistribucionesSolicitadas agregadas a la tabla resumen
            // y las persistimos
            for (IntegracionCIRSolicitadosRedBloNng redistSol : listaRedistSol) {
                if ((!arrayContains(solicitud.getIntegracionCIRSolicitadosRedBloNng(), redistSol))) {
                    solicitud.addIntegracionesSolicitadas(redistSol);
                }
            }

            // Guardamos los cambios y generamos los nuevos registros
            solicitud = nngService.saveSolicitudConRedBloNng(solicitud);
            // Actualizamos la solicitud para todos los tabs
            getWizard().setSolicitud(solicitud);

            // Una vez persistidas las RedistribucionesSolicitadas rehacemos la tabla resumen para que todas
            // tengan el id ya generado
            listaRedistSol.clear();
            listaRedistSol.addAll(solicitud.getIntegracionCIRSolicitadosRedBloNng());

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
     * Indica si una lista contiene una IntegracionCIRSolicitadosRedBloNng sin usar los métos Equals de Object.
     * @param pList Lista de objetos IntegracionCIRSolicitadosRedBloNng
     * @param pRedSol IntegracionCIRSolicitadosRedBloNng a comparar
     * @return True si la IntegracionCIRSolicitadosRedBloNng esta en la lista
     * @throws Exception en caso de error
     */
    private boolean arrayContains(List<IntegracionCIRSolicitadosRedBloNng> pList, IntegracionCIRSolicitadosRedBloNng pRedSol)
            throws Exception {
        // Cuando se guardan los cambios las RedistribucionSolicitadaNg tienen otra instancia diferente dada
        // por JPA y, por lo tanto, no se pueden comparar con las almacenadas en la lista interna. Es necesario
        // comparar por los campos clave para saber si nos estamos refiriendo a la misma.
        for (IntegracionCIRSolicitadosRedBloNng rs : pList) {
            if (rs.getIdClaveServicio().equals(pRedSol.getIdClaveServicio())
                    && rs.getSna().equals(pRedSol.getSna())
                    && rs.getNumInicio().equals(pRedSol.getNumInicio())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Aplica las redistribuciones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las redistribuciones.
     */
    private boolean aplicarRedistribuciones() {
        try {
            if (validaRangosARedistribuir()) {
                // Aplicamos las redistribuciones solicitadas
            	SolicitudIntegracionCIRRedBloNng solRed = nngService.applyRedistribucionesSolicitadas(solicitud);//TODO

                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(solRed);
                
                // Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de liberaciones para que todas
                // tengan el id ya generado
                solicitud = solRed;
                listaRedistSol.clear();
                listaRedistSol.addAll(solicitud.getIntegracionCIRSolicitadosRedBloNng());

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
     * Comprueba que los rangos seleccionados para redistribuir existan y estén en estatus 'Asignado'.
     * @return 'True' si los rangos pueden ser redistribuidos.
     */
    private boolean validaRangosARedistribuir() {
        try {
            // Antes de aplicar las redistribuciones comprobamos que todos los rangos sigan
            // con status 'Asignado'
            List<String> avisosDisponibilidad = new ArrayList<String>();
            List<String> avisosEstatus = new ArrayList<String>();
            List<String> avisosFechaImplementacion = new ArrayList<String>();
            boolean existeRango = true;
            boolean statusAsignado = true;
            String status = null;
            for (IntegracionCIRSolicitadosRedBloNng redSol : solicitud.getIntegracionCIRSolicitadosRedBloNng()) {

         	   existeRango = true;
                statusAsignado = true;

                if (redSol.getFechaImplementacion() == null) {
                	StringBuffer sbAviso = new StringBuffer();
                	sbAviso.append("Asignatario: ").append(redSol.getProveedorSolicitante().getNombreCorto());
                    sbAviso.append(", Clave servicio: ").append(redSol.getIdClaveServicio());
                    sbAviso.append(", Sna: ").append(redSol.getSna());
                    sbAviso.append(", Inicio: ").append(redSol.getNumInicio());
                    sbAviso.append(", Final: ").append(redSol.getNumFinal()).append("<br>");
                    avisosFechaImplementacion.add(sbAviso.toString());
                }

                if (redSol.getEstatus().getCodigo().equals(EstadoRedistribucionSolicitada.PENDIENTE)) {


                    if (nngService.existeRangoSerieNng(
                    		redSol.getIdClaveServicio(), redSol.getSna(), redSol.getNumInicio(), redSol.getProveedorSolicitante())) {

                        RangoSerieNng rango = nngService.getRangoSerie(
                                redSol.getIdClaveServicio(), redSol.getSna(), redSol.getNumInicio(),
                                redSol.getProveedorSolicitante());

                        if (!rango.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)) {
                            statusAsignado = false;
                            status = rango.getEstatus().getDescripcion();
                        }
                    } else {
                        existeRango = false;
                    }

                }

                if (!existeRango) {
                    StringBuffer sbAviso = new StringBuffer();
                    sbAviso.append("Asignatario: ").append(redSol.getProveedorSolicitante().getNombreCorto());
                    sbAviso.append(", Clave servicio: ").append(redSol.getIdClaveServicio());
                    sbAviso.append(", Sna: ").append(redSol.getSna());
                    sbAviso.append(", Inicio: ").append(redSol.getNumInicio());
                    sbAviso.append(", Final: ").append(redSol.getNumFinal()).append("<br>");
                    avisosDisponibilidad.add(sbAviso.toString());
                }

                if (!statusAsignado) {
                    StringBuffer sbAviso = new StringBuffer();
                    sbAviso.append("Asignatario: ").append(redSol.getProveedorSolicitante().getNombreCorto());
                    sbAviso.append(", Clave servicio: ").append(redSol.getIdClaveServicio());
                    sbAviso.append(", Sna: ").append(redSol.getSna());
                    sbAviso.append(", Inicio: ").append(redSol.getNumInicio());
                    sbAviso.append(", Final: ").append(redSol.getNumFinal());
                    sbAviso.append(", Estatus: ").append(status).append("<br>");
                    avisosEstatus.add(sbAviso.toString());
                }
            }

            // Avisos de rangos que ya no existen y no se pueden redistribuir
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

            // Avisos de rangos que no tienen fecha implementación
            if (!avisosFechaImplementacion.isEmpty()) {
            	   StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Los siguientes rangos no tienen fecha de implementación:<br>");
                for (String aviso : avisosFechaImplementacion) {
                    sbAviso.append(aviso);
                }
                MensajesBean.addErrorMsg(MSG_ID, sbAviso.toString(), "");
            }

            // Si no hay avisos, continuamos con la redistribución
            return (avisosEstatus.isEmpty() && avisosDisponibilidad.isEmpty() && avisosFechaImplementacion.isEmpty());
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
        return false;
    }

    /**
     * Aplica las redistribuciones seleccionadas por el usuario justo cuando se cambia de pestaña.
     * @return True si se han aplicado correctamente las liberaciones.
     */
    private boolean aplicarRedistribucionesAlcambioDePestania() {

    	try {
            if (validaRangosARedistribuir()) {
                // Aplicamos las redistribuciones solicitadas
            	SolicitudIntegracionCIRRedBloNng solRed = nngService.applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(solicitud);//TODO

                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(solRed);
                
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
    
    /** Habilita botones y elementos dependiendo el estatus de los registros */
    private void habilitarBotonesPorEstatus() {
    	
    	algunaProgramadaOPendiente = false;
        
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('WIZ_SolicitudCambioRed').nextNav.prop('disabled', false);");//habilitamos el botón siguiente
        context.execute("PF('WIZ_SolicitudCambioRed').nextNav.removeClass('ui-state-disabled');");
        
        for (IntegracionCIRSolicitadosRedBloNng intSol : listaRedistSol) {
            if (intSol.getEstatus().getCodigo().equals(EstatusIntegracionNnCIR.REDISTRIBUIDO) ||
            		intSol.getEstatus().getCodigo().equals(EstatusIntegracionNnCIR.CANCELADO) ||
            		intSol.getEstatus().getCodigo().equals(EstatusIntegracionNnCIR.PROGRAMADO)) {
            	continue;
            }
            //Si llega aquí entonces hay al menos una programada o pendiente
            algunaProgramadaOPendiente = true;
            
            context.execute("PF('WIZ_SolicitudCambioRed').nextNav.prop('disabled', true);");//deshabilitamos el botón siguiente
            context.execute("PF('WIZ_SolicitudCambioRed').nextNav.addClass('ui-state-disabled');");
            break;
        }
    }
    
	/**
	 * @return the solicitud
	 */
	public SolicitudIntegracionCIRRedBloNng getSolicitud() {
		return solicitud;
	}

	/**
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudIntegracionCIRRedBloNng solicitud) {
		this.solicitud = solicitud;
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
	 * @return the listaRangosEstadoActual
	 */
	public List<IRangoSerie> getListaRangosEstadoActual() {
		return listaRangosEstadoActual;
	}

	/**
	 * @param listaRangosEstadoActual the listaRangosEstadoActual to set
	 */
	public void setListaRangosEstadoActual(List<IRangoSerie> listaRangosEstadoActual) {
		this.listaRangosEstadoActual = listaRangosEstadoActual;
	}

	/**
	 * @return the listaRedistSol
	 */
	public List<IntegracionCIRSolicitadosRedBloNng> getListaRedistSol() {
		return listaRedistSol;
	}

	/**
	 * @param listaRedistSol the listaRedistSol to set
	 */
	public void setListaRedistSol(List<IntegracionCIRSolicitadosRedBloNng> listaRedistSol) {
		this.listaRedistSol = listaRedistSol;
	}

	/**
	 * @return the listaRedistribucionesSeleccionadas
	 */
	public List<IntegracionCIRSolicitadosRedBloNng> getListaRedistribucionesSeleccionadas() {
		return listaRedistribucionesSeleccionadas;
	}

	/**
	 * @param listaRedistribucionesSeleccionadas the listaRedistribucionesSeleccionadas to set
	 */
	public void setListaRedistribucionesSeleccionadas(
			List<IntegracionCIRSolicitadosRedBloNng> listaRedistribucionesSeleccionadas) {
		this.listaRedistribucionesSeleccionadas = listaRedistribucionesSeleccionadas;
	}

	/**
	 * @return the redistSol
	 */
	public IntegracionCIRSolicitadosRedBloNng getRedistSol() {
		return redistSol;
	}

	/**
	 * @param redistSol the redistSol to set
	 */
	public void setRedistSol(IntegracionCIRSolicitadosRedBloNng redistSol) {
		this.redistSol = redistSol;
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

	public boolean isAlgunaProgramadaOPendiente() {
		return algunaProgramadaOPendiente;
	}

	public void setAlgunaProgramadaOPendiente(boolean algunaProgramadaOPendiente) {
		this.algunaProgramadaOPendiente = algunaProgramadaOPendiente;
	}
	
}
