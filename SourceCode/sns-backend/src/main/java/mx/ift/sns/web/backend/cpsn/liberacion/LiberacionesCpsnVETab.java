package mx.ift.sns.web.backend.cpsn.liberacion;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cpsn.CodigoCPSN;
import mx.ift.sns.modelo.cpsn.EstatusCPSN;
import mx.ift.sns.modelo.cpsn.LiberacionSolicitadaCpsn;
import mx.ift.sns.modelo.cpsn.SolicitudLiberacionCpsn;
import mx.ift.sns.modelo.cpsn.TipoBloqueCPSN;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.cpsn.ICodigoCPSNFacade;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/** Clase de soporte para la pestaña de 'Liberaciones' para el trámite de Liberaciones CPSN en los Wizard. */
public class LiberacionesCpsnVETab extends TabWizard {


	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(LiberacionesCpsnVETab.class);

    /** Serialización. */
    private static final long serialVersionUID = 5928318865701282825L;

    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_LiberacionesCPSN";

    /** Facade de Servicios para Códigos de Puntos de Señalización Nacional. */
    private ICodigoCPSNFacade cpsnFacade;

    /** Información de la petición de Solicitud. */
    private SolicitudLiberacionCpsn solicitud;

    /** Indica si se se ha de habilitar el botón de 'Guardar'. */
    private boolean salvarHabilitado = false;

    /** Fecha de implementación de la liberación. */
    private Date fechaImplementacion;

    /** Indica si la implementación es inmediata o programada. */
    private boolean implementacionInmediata = true;

    /** Lista de liberaciones CPSN solicitadas. */
    private List<LiberacionSolicitadaCpsn> listaLiberaciones;
    
    /** Lista de liberaciones solicitadas que se seleccionan para actualizar la fecha de reserva o implementacion. */
    private List<LiberacionSolicitadaCpsn> listaLiberacionesSeleccionadas;

    /** Tipo de Periodo de Reserva (Días / Meses). */
    private String tipoPeriodoReserva;

    /** Tipo de Fecha de Implementación (Calendario / Días / Meses). */
    private String tipoPeriodoImplementacion;

    /** Periodo de reserva de la numeración. */
    private String periodoReserva = "0";

    /** Días / meses / fecha indicada para la implementación programada. */
    private String periodoImplementacion = "0";

    /** Fecha de Finalización del Perido de Reserva. */
    private Date fechaFinReserva;

    /** Indica si la fecha de implementación se selecciona usando el calendario. */
    private boolean fechaImplCalendario = true;
    
    /** Liberación seleccionada en la tabla de Liberaciones Solicitadas. */
    private LiberacionSolicitadaCpsn libSolSeleccionada;

    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Liberaciones'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pCpsnFacade Facade de Servicios de CPSN
     */
    public LiberacionesCpsnVETab(Wizard pWizard, ICodigoCPSNFacade pCpsnFacade) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);

        // Asociamos la solicitud que usaremos en todo el Wizard. Es posible que
        // la referencia del Wizzard padre cambie en función de los pasos previos,
        // por eso hay que actualizar la referencia al llegar a éste tab usando
        // el método actualizaCampos();
        solicitud = (SolicitudLiberacionCpsn) getWizard().getSolicitud();

        // Asociamos el Servicio
        cpsnFacade = pCpsnFacade;
    }

    @Override
    public void cargaValoresIniciales() {
        try {
            // Inicializaciones
            this.listaLiberaciones = new ArrayList<LiberacionSolicitadaCpsn>();
            this.listaLiberacionesSeleccionadas = new ArrayList<LiberacionSolicitadaCpsn>();

            // Fecha de Implementación y cuarentena
            fechaImplementacion = new Date();
            tipoPeriodoImplementacion = "2"; // Calendario
            periodoImplementacion = "0";
            fechaFinReserva = new Date();
            periodoReserva = "0";
            tipoPeriodoReserva = "0"; // Días
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0004));
        }
    }

    @Override
    public void resetTab() {
        if (this.isIniciado()) {
            this.fechaImplementacion = new Date();
            this.implementacionInmediata = true;
            this.listaLiberaciones.clear();
            this.listaLiberacionesSeleccionadas.clear();
            this.salvarHabilitado = false;
            this.solicitud = null;
            this.periodoReserva = "0";
            this.tipoPeriodoReserva = "0"; // Días
            this.fechaFinReserva = new Date();
            this.periodoImplementacion = "0";
            this.tipoPeriodoImplementacion = "2"; // Calendario
            this.fechaImplCalendario = true;
            this.libSolSeleccionada = null;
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
    
    public void liberarNumeraciones() {
    	
    	if (listaLiberaciones.isEmpty()) {
            MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("liberacion.almenosUna"), "");
            return;
        } else {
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
    }

    @Override
    public void actualizaCampos() {
        // Reseteamos el Tab por si se va y viene desde los botones de navegación del wizard.
        this.resetTab();

        // La solicitud del Wizard ha cambiado de instancia desde que se generó en
        // el constructor. Es necesario actualizar la referecnia en el tab.
        solicitud = (SolicitudLiberacionCpsn) getWizard().getSolicitud();

        // Actualizamos las solicitudes pendientes
        listaLiberaciones.clear();
        listaLiberacionesSeleccionadas.clear();
        if (solicitud.getLiberacionesSolicitadas() != null) {
            listaLiberaciones.addAll(solicitud.getLiberacionesSolicitadas());
        }

        // Habilitamos el botón de guardar siempre y cuando haya liberaciones solicitadas.
        salvarHabilitado = (!listaLiberaciones.isEmpty());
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

        // Actualizamos las fechas del Periodo de Cuarentena.
        actualizarFechaFinReserva();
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
            MensajesBean.addErrorMsg(MSG_ID, "El periodo de implementación indicado no es válido.", "");
            fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            tipoPeriodoImplementacion = "2"; // Calendario
            periodoImplementacion = "1";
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

    /** Método invocado al pulsar sobre fecha de implementación. */
    public void actualizarFechaFinReserva() {
        // Las validaciones client-side nos aseguran que llegue un valor entero positivo
        int intReserva = Integer.parseInt(this.periodoReserva);
        if (intReserva == 0) {
            fechaFinReserva = fechaImplementacion;
        } else if (intReserva > 0) {
            if (tipoPeriodoReserva.equals("0")) {
                // Perido de reserva indicado en días.
                fechaFinReserva = FechasUtils.calculaFecha(fechaImplementacion, intReserva, 0, 0);
            } else {
                // Perido de reserva indicado en meses.
                fechaFinReserva = FechasUtils.calculaFecha(fechaImplementacion, 0, intReserva, 0);
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "El periodo de cuarentena indicado no es válido.", "");
            fechaFinReserva = fechaImplementacion;
            periodoReserva = "0";
        }
    }

    /**
     * Guarda los cambios realizados hasta el momento en el trámite.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {

        // Lista de Liberaciones Solicitadas a eliminar permanentemente
        ArrayList<LiberacionSolicitadaCpsn> libSolEliminar = new ArrayList<LiberacionSolicitadaCpsn>();

        try {
            // Eliminamos las liberaciones que se han deseleccionado
            for (LiberacionSolicitadaCpsn libsol : solicitud.getLiberacionesSolicitadas()) {
                // Ignoramos las liberaciones que ya se hayan ejecutado
                if (libsol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {
                    if ((!arrayContains(listaLiberaciones, libsol.getIdCpsn().intValue()))) {
                        // No podemos eliminar una liberación solicitada de la lista mientras estamos
                        // recorriendo la misma lista (ConcurrentModificationException).
                        // Por lo tanto la añadimos a otra lista para eliminarla al salir del bucle.
                        libSolEliminar.add(libsol);
                    }
                }
            }

            // Eliminamos de la solicitud las LiberacionesSolicitadas que se han eliminado de la tabla de Liberaciones.
            for (LiberacionSolicitadaCpsn libsol : libSolEliminar) {
                // Al tener marcadas las liberacionesSolicitadas como @PrivateOwned en JPA se eliminan automáticamente
                // cuando se guardan los cambios en la solicitud ya que indica que nadie más las utiliza.
                solicitud.removeLiberacionSolicitada(libsol);
            }

            // Agregamos las liberaciones que se han añadido
            for (LiberacionSolicitadaCpsn libSol : listaLiberaciones) {
                if (!arrayContains(solicitud.getLiberacionesSolicitadas(), libSol.getIdCpsn().intValue())) {
                    solicitud.addLiberacionSolicitada(libSol);
                }
            }

            // Guardamos los cambios y generamos los nuevos registros
            solicitud = cpsnFacade.saveSolicitudLiberacion(solicitud);

            // Actualizamos la solicitud para todos los tabs
            getWizard().setSolicitud(solicitud);

            // Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de liberaciones para que todas
            // tengan el id ya generado
            listaLiberaciones.clear();
            listaLiberacionesSeleccionadas.clear();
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
    
    public void agregarPeriodoImplementacionPeriodoReservaACodigos() {

    	//Validamos que no este vacia la lista de registros seleccionados
    	if (listaLiberacionesSeleccionadas.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("liberacion.almenosUna2"), "");
            return;
    	}

    	//Agregamos los datos de las fechas de implementacion y reserva
    	for (LiberacionSolicitadaCpsn registro : listaLiberacionesSeleccionadas) {
    		
    		//Limpiamos los valores primero por si anteriormente se cargaron unos
    		registro.setFechaImplementacion(null);
    		registro.setPeriodoImplementacion(null);
    		registro.setFechaFinCuarentena(null);
			
    		//IMPLEMENTACION
    		registro.setFechaImplementacion(FechasUtils.parseFecha(fechaImplementacion));
    		registro.setPeriodoImplementacion(periodoImplementacion);
    		
    		//RESERVA
            if (!StringUtils.isEmpty(periodoReserva) && Integer.valueOf(periodoReserva) > 0) {
            	registro.setFechaFinCuarentena(FechasUtils.parseFecha(fechaFinReserva));
            }
		}
    	
    	//Mandamos mensaje de éxito
        StringBuffer sBuf = new StringBuffer();
        sBuf.append(MensajesBean.getTextoResource("liberacion.exitoAplicar"));
        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
    }
    
	public void eliminarPeriodoImplementacionPeriodoReservaACodigos() {
    	
    	//Validamos que no este vacia la lista de registros seleccionados
    	if (listaLiberacionesSeleccionadas.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("liberacion.almenosUna2"), "");
            return;
    	}

    	//Eliminamos los datos de las fechas de implementacion y reserva
    	for (LiberacionSolicitadaCpsn registro : listaLiberacionesSeleccionadas) {
    		
    		//IMPLEMENTACION
    		registro.setFechaImplementacion(null);
    		registro.setPeriodoImplementacion(null);

    		//RESERVA
    		registro.setFechaFinCuarentena(null);
    	}

    	//Mandamos mensaje de éxito
        StringBuffer sBuf = new StringBuffer();
        sBuf.append(MensajesBean.getTextoResource("liberacion.exitoRemover"));
        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
    }
	
	/** Método invocado al pulsar sobre el botón 'Eliminar' en la tabla de Liberaciones seleccionadas. */
    public void eliminarLiberacion() {
        try {
            PeticionCancelacion checkCancelacion = cpsnFacade.cancelLiberacion(libSolSeleccionada, true);
            if (checkCancelacion.isCancelacionPosible()) {

                if (libSolSeleccionada.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.LIBERADO)) {
                    // Si la liberación ya se había ejecutado pero aún no se ha cumplido la cuarentena
                    // marcamos la liberación como cancelada.
                    EstadoLiberacionSolicitada estatusLibSol = new EstadoLiberacionSolicitada();
                    estatusLibSol.setCodigo(EstadoLiberacionSolicitada.CANCELADO);
                    libSolSeleccionada.setEstatus(estatusLibSol);
                } else {
                    // Si la liberación estaba como "Pendiente" directamente se elimina.
                    listaLiberaciones.remove(libSolSeleccionada);
                }

                // Actualizamos la solicitud
                this.guardarCambios();

                if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
                    // RN088: Si todas las liberaciones están canceladas el trámite pasa a estar
                    // cancelado también.
                    boolean liberacionesCanceladas = true;
                    for (LiberacionSolicitadaCpsn libSol : solicitud.getLiberacionesSolicitadas()) {
                        liberacionesCanceladas = liberacionesCanceladas
                                && (libSol.getEstatus().getCodigo().equals(
                                        EstadoLiberacionSolicitada.CANCELADO));
                    }

                    // Cambiamos el estado de la solicitud
                    if (liberacionesCanceladas) {
                        EstadoSolicitud statusCancelada = new EstadoSolicitud();
                        statusCancelada.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
                        solicitud.setEstadoSolicitud(statusCancelada);

                        MensajesBean.addInfoMsg(MSG_ID,
                                "Se han cancelado todas las liberaciones."
                                        + " El trámite pasa a estado 'Cancelado'", "");

                        // Guardamos los cambios
                        solicitud = cpsnFacade.saveSolicitudLiberacion(solicitud);
                        getWizard().setSolicitud(solicitud);
                    }
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, checkCancelacion.getMensajeError(), "");
            }

            // Acabamos de eliminar una liberación solicitada de la tabla de resúmen. Habilitamos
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
     * Aplica las liberaciones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las liberaciones.
     */
    private boolean aplicarLiberaciones() {
        try {
            if (validarCodigosALiberar()) {
                // Aplicamos la liberaciones solicitadas y reserva de rangos si es necesario.
                SolicitudLiberacionCpsn solLib = cpsnFacade.applyLiberacionesSolicitadas(solicitud);

                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(solLib);
                
                // Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de liberaciones para que todas
                // tengan el id ya generado
                solicitud = solLib;
                listaLiberaciones.clear();
                listaLiberacionesSeleccionadas.clear();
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
            if (validarCodigosALiberar()) {
                // Aplicamos la liberaciones solicitadas y reserva de rangos si es necesario.
                SolicitudLiberacionCpsn solLib = cpsnFacade.applyLiberacionesSolicitadasYActualizaEstatusSolicitud(solicitud);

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
     * Comprueba que los códigos seleccionados para liberar existen y tienen estatus disponible.
     * @return True si se pueden aplicar las liberaciones.
     * @throws Exception En caso de error.
     */
    private boolean validarCodigosALiberar() throws Exception {

        // Antes de aplicar las liberaciones comprobamos que todos los CPSN sigan
        // asignados al Proveedor y con un estatus válido.
        List<String> avisosEstatus = new ArrayList<String>();
        List<String> avisosFechaImplementacion = new ArrayList<String>();

        int cpsnModificados = 0;
        for (LiberacionSolicitadaCpsn libSol : solicitud.getLiberacionesSolicitadas()) {
            if (libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {

                CodigoCPSN cpsn = cpsnFacade.getCodigoCpsn(
                        libSol.getTipoBloqueCpsn().getId(),
                        libSol.getIdCpsn(),
                        libSol.getSolicitudLiberacion().getProveedorSolicitante());

                // Si esta libre o asignado a un proveedor diferente no será prosible encontrarlo.
                if (cpsn != null) {
                    // Comprobamos si sigue en estatus asignado.
                    if (!cpsn.getEstatusCPSN().getId().equals(EstatusCPSN.ASIGNADO)) {
                        // Si no está asignado puede estar planificado para una liberación posterior
                        if (!cpsn.getEstatusCPSN().getId().equals(EstatusCPSN.PLANIFICADO)) {
                            StringBuffer sbAviso = new StringBuffer();
                            sbAviso.append("Tipo bloque: ").append(cpsn.getTipoBloqueCPSN().getDescripcion());
                            sbAviso.append(", Binario: ").append(cpsn.getBinario());
                            if (cpsn.getTipoBloqueCPSN().getId().equals(TipoBloqueCPSN.INDIVIDUAL)) {
                                sbAviso.append(", Dec. Total: ").append(cpsn.getDecimalTotal());
                            } else {
                                sbAviso.append(", Dec. Red: ").append(cpsn.getDecimalRed());
                                sbAviso.append(", Dec. Desde: ").append(cpsn.getDecimalDesde());
                                sbAviso.append(", Dec. Hasta: ").append(cpsn.getDecimalHasta());
                            }
                            sbAviso.append(", Estatus: ").append(cpsn.getEstatusCPSN().getDescripcion());
                            sbAviso.append("<br>");
                            avisosEstatus.add(sbAviso.toString());
                        }
                    }
                } else {
                    ++cpsnModificados;
                }

                if (libSol.getFechaImplementacion() == null) {
            		StringBuffer sbAviso = new StringBuffer();
                    sbAviso.append("Tipo bloque: ").append(cpsn.getTipoBloqueCPSN().getDescripcion());
                    sbAviso.append(", Binario: ").append(cpsn.getBinario());
                    if (cpsn.getTipoBloqueCPSN().getId().equals(TipoBloqueCPSN.INDIVIDUAL)) {
                        sbAviso.append(", Dec. Total: ").append(cpsn.getDecimalTotal());
                    } else {
                        sbAviso.append(", Dec. Red: ").append(cpsn.getDecimalRed());
                        sbAviso.append(", Dec. Desde: ").append(cpsn.getDecimalDesde());
                        sbAviso.append(", Dec. Hasta: ").append(cpsn.getDecimalHasta());
                    }
                    sbAviso.append("<br>");
                    avisosFechaImplementacion.add(sbAviso.toString());
            	}
            }
        }

        // Avisos de CPSNs que ya no existen
        if (cpsnModificados != 0) {
            StringBuffer sbAviso = new StringBuffer();
            sbAviso.append("Se han encontrado ").append(cpsnModificados);
            sbAviso.append(" que han sido eliminados o modificados. Revise las liberaciones solicitadas.<br>");
            MensajesBean.addErrorMsg(MSG_ID, sbAviso.toString(), "");
        }

        // Avisos de CPSN que ya no tienen estatus 'Asignado'
        if (!avisosEstatus.isEmpty()) {
            StringBuffer sbAviso = new StringBuffer();
            sbAviso.append("Los siguientes CPSN han cambiado de estatus:<br>");
            for (String aviso : avisosEstatus) {
                sbAviso.append(aviso);
            }
            MensajesBean.addErrorMsg(MSG_ID, sbAviso.toString(), "");
        }

        if (!avisosFechaImplementacion.isEmpty()) {
        	StringBuffer sbAviso = new StringBuffer();
            sbAviso.append("Los siguientes CPSN no tienen fecha de implementación:<br>");
            for (String aviso : avisosFechaImplementacion) {
                sbAviso.append(aviso);
            }
            MensajesBean.addErrorMsg(MSG_ID, sbAviso.toString(), "");
        }

        // Si no hay avisos, continuamos con la Cesión
        return (avisosEstatus.isEmpty() && (cpsnModificados == 0) && avisosFechaImplementacion.isEmpty());
    }

    /**
     * Indica si una lista contiene una LiberacionSolicitadaNng sin usar los métos Equals de Object.
     * @param list Lista de objetos LiberacionSolicitadaNng
     * @param pCpsnId Identificador de código CPSN.
     * @return True si la LiberacionSolicitadaNng esta en la lista
     * @throws Exception en caso de error
     */
    private boolean arrayContains(List<LiberacionSolicitadaCpsn> list, int pCpsnId) throws Exception {

        // Cuando se guardan los cambios las LiberacionesSolicitadas tienen otra instancia diferente dada
        // por JPA y, por lo tanto, no se pueden comparar con las almacenadas en la lista interna. Es necesario
        // comparar por los campos clave para saber si nos estamos refiriendo a la misma.

        for (LiberacionSolicitadaCpsn libSol : list) {
            if (libSol.getIdCpsn().intValue() == pCpsnId) {
                return true;
            }
        }
        return false;
    }

    // GETTERS & SETTERS

    /**
     * Fecha de implementación de la liberación.
     * @return Date
     */
    public Date getFechaImplementacion() {
        return fechaImplementacion;
    }

    /**
     * Fecha de implementación de la liberación.
     * @param fechaImplementacion Date
     */
    public void setFechaImplementacion(Date fechaImplementacion) {
        this.fechaImplementacion = fechaImplementacion;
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
     * Indica si se se ha de habilitar el botón de 'Guardar'.
     * @return boolean
     */
    public boolean isSalvarHabilitado() {
        return salvarHabilitado;
    }

    /**
     * Lista de liberaciones CPSN solicitadas.
     * @return List
     */
    public List<LiberacionSolicitadaCpsn> getListaLiberaciones() {
        return listaLiberaciones;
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
     * @param periodoReserva String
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
     * Tipo de Fecha de Implementación (Calendario / Días / Meses).
     * @return String
     */
    public String getTipoPeriodoImplementacion() {
        return tipoPeriodoImplementacion;
    }

    /**
     * Tipo de Fecha de Implementación (Calendario / Días / Meses).
     * @param tipoPeriodoImplementacion String
     */
    public void setTipoPeriodoImplementacion(String tipoPeriodoImplementacion) {
        this.tipoPeriodoImplementacion = tipoPeriodoImplementacion;
    }

    /**
     * Días / meses / fecha indicada para la implementación programada.
     * @return String
     */
    public String getPeriodoImplementacion() {
        return periodoImplementacion;
    }

    /**
     * Días / meses / fecha indicada para la implementación programada.
     * @param periodoImplementacion String
     */
    public void setPeriodoImplementacion(String periodoImplementacion) {
        this.periodoImplementacion = periodoImplementacion;
    }

    /**
     * Indica si la fecha de implementación se selecciona usando el calendario.
     * @return boolean
     */
    public boolean isFechaImplCalendario() {
        return fechaImplCalendario;
    }

	/**
	 * @return the listaLiberacionesSeleccionadas
	 */
	public List<LiberacionSolicitadaCpsn> getListaLiberacionesSeleccionadas() {
		return listaLiberacionesSeleccionadas;
	}

	/**
	 * @param listaLiberacionesSeleccionadas the listaLiberacionesSeleccionadas to set
	 */
	public void setListaLiberacionesSeleccionadas(List<LiberacionSolicitadaCpsn> listaLiberacionesSeleccionadas) {
		this.listaLiberacionesSeleccionadas = listaLiberacionesSeleccionadas;
	}

	/**
	 * @return the libSolSeleccionada
	 */
	public LiberacionSolicitadaCpsn getLibSolSeleccionada() {
		return libSolSeleccionada;
	}

	/**
	 * @param libSolSeleccionada the libSolSeleccionada to set
	 */
	public void setLibSolSeleccionada(LiberacionSolicitadaCpsn libSolSeleccionada) {
		this.libSolSeleccionada = libSolSeleccionada;
	}

}
