package mx.ift.sns.web.backend.mnc.liberacion;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaRangosMnc;
import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.mnc.IDevolucionLiberacionFacade;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.lazymodels.RangoMncLazyModel;
import mx.ift.sns.web.backend.lazymodels.multiseleccion.MultiSelectionOnLazyModelManager;


/**
 * Clase que implementa la pestaña de Devolución/liberaciíon de MNC
 * 
 * @author MAVO
 * @since 20 de septiembre de 2023
 * @version 1.0
 */
public class DevolucionLiberacionVETab extends TabWizard {


	/**
	 * identificador único de clsae
	 */
	private static final long serialVersionUID = 9109951283847089705L;

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(DevolucionLiberacionVETab.class);

    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_Liberaciones";
    

	/**
	 * Servicio de manejo de solicitudes de Liberación
	 */
	private IDevolucionLiberacionFacade liberacionFacade;
	  
	/**
	 * Objetos que se encuentran en el Tab Devolucion/Liberacion
	 */
	  
	/**Objeto que mapea la vista de la pestaña de Devolución/Liberación de MNC**/
	private LiberacionForm dataForm;
	    
	private SolicitudLiberacionMnc solicitud; 
 
	/** Gestor de Selección Múltiple sobre la tabla Lazy. */
	private MultiSelectionOnLazyModelManager<RangoMNC> multiSelectionManager;
	
	/** Liberacion Solicitada seleccionada en la tabla de liberaciones. */
	private LiberacionSolicitadaMnc libSolSeleccionada;
	
	/** Modelo de datos para Lazy Loading en las tablas. */
	private RangoMncLazyModel rangoMncModel = null;

	  
	 /** Se encarga de guardar el número de registros por página al cargar la misma. */
	 private int registroPorPagina;
	 
	 private FiltroBusquedaRangosMnc filtros;
    
    /** Lista de liberaciones solicitadas que se seleccionan para actualizar la fecha de reserva o implementacion. */
    private List<LiberacionSolicitadaMnc> listaLiberacionesSeleccionadas;
    

    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Liberaciones'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pNngFacade Facade de Servicios de Numeración No Geográfica.
     */
    public DevolucionLiberacionVETab(Wizard pWizard, IDevolucionLiberacionFacade facade) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);

        // Asociamos la solicitud que usaremos en todo el Wizard. Es posible que
        // la referencia del Wizzard padre cambie en función de los pasos previos,
        // por eso hay que actualizar la referencia al llegar a éste tab usando
        // el método actualizaCampos();
        solicitud = (SolicitudLiberacionMnc) getWizard().getSolicitud();
        dataForm = new LiberacionForm();
        // Asociamos el Servicio
        liberacionFacade = facade;
    }

    @Override
    public void cargaValoresIniciales() {
        try {
            // Inicializaciones para cargar los campos de Faces sin errores
        	dataForm.inicializaFormularioVE();
          
            this.listaLiberacionesSeleccionadas = new ArrayList<LiberacionSolicitadaMnc>();
            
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
            if (dataForm.getListaLiberaciones().isEmpty()) {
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

    @Override
	public void actualizaCampos() {
		
		try {
		
			// La solicitud del Wizard ha cambiado de instancia desde que se generó en
	        // el constructor. Es necesario actualizar la referecnia en el tab.
	        solicitud = (SolicitudLiberacionMnc) getWizard().getSolicitud();
	        
	        // Mientras una solicitud no esté cancelada sigue siendo editable.
	        if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {
	        	
	        	// Para Canceladas mostramos la información de las Liberaciones realizadas
                dataForm.getListaLiberaciones().clear();
                listaLiberacionesSeleccionadas.clear();
                dataForm.getListaLiberaciones().addAll(solicitud.getLiberacionesSolicitadas());
	        	
	        } else {
	        	
                // Actualizamos las solicitudes pendientes
                dataForm.getListaLiberaciones().clear();
                listaLiberacionesSeleccionadas.clear();
                if (solicitud.getLiberacionesSolicitadas() != null) {
                    dataForm.getListaLiberaciones().addAll(solicitud.getLiberacionesSolicitadas());
                }
                
                List<String> avisosRangosCambiados = new ArrayList<String>();
                boolean existeRango = true;

                for (LiberacionSolicitadaMnc libSol : dataForm.getListaLiberaciones()) {
                    existeRango = true;
                    if (libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {
                     
                        	RangoMNC rangoOriginal = liberacionFacade.getRangosMnc(
                                    libSol.getMnc(),
                                    libSol.getMsinInicio(),
                                    libSol.getProveedor());
                            existeRango = (rangoOriginal != null);
                        
                    }

                    if (!existeRango) {
                        StringBuffer sbAviso = new StringBuffer();
                        sbAviso.append("Asignatario: ").append(libSol.getProveedor().getNombreCorto());
                        sbAviso.append(", Clave Serv.: ").append(libSol.getMnc().getId().getIdMCC());
                        sbAviso.append(", Sna: ").append(libSol.getMnc().getId().getIdMNC());
                        sbAviso.append(", Inicio: ").append(libSol.getMsinInicio());
                        sbAviso.append(", Final: ").append(libSol.getMsinFinal()).append("<br>");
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
                dataForm.setImplementacionInmediata(true);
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
          dataForm.resetFormVE();
			this.listaLiberacionesSeleccionadas.clear();
			
			libSolSeleccionada = null;
        }
    }

    /** Método invocado al pulsar sobre el botón de implementación inmediata. */
    public void inicializarFechaImplementacion() {

    	dataForm.initFechaImplementacion();

        // Actualizamos las fechas del Periodo de Cuarentena.
        actualizarFechaFinReserva();
    }

    /** Método invocado al pulsar sobre fecha de implementación. */
    public void actualizarFechaFinReserva() {
    	 // Las validaciones client-side nos aseguran que llegue un valor entero positivo
        int intReserva = Integer.parseInt(dataForm.getPeriodoReserva());
        if (intReserva == 0) {
            dataForm.setFechaFinReserva ( dataForm.getFechaImplementacion());
        } else if (intReserva > 0) {
            if (dataForm.getTipoPeriodoReserva().equals(LiberacionForm.TIPO_PERIODO_RESERVA_DIAS)) {
                // Perido de reserva indicado en días.
            	dataForm.setFechaFinReserva ( FechasUtils.calculaFecha(dataForm.getFechaImplementacion(), intReserva, 0, 0));
            } else {
                // Perido de reserva indicado en meses.
            	dataForm.setFechaFinReserva ( FechasUtils.calculaFecha(dataForm.getFechaImplementacion(), 0, intReserva, 0));
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "El periodo de reserva indicado no es válido.", "");
            dataForm.setFechaFinReserva (dataForm.getFechaImplementacion());
            dataForm.setPeriodoReserva (LiberacionForm.PERIODO_BASE_RESERVA);
        }
    }

    /** Método invocado al pulsar sobre fecha de implementación. */
    public void actualizarFechaImplementacion() {
    	 // Las validaciones client-side nos aseguran que llegue un valor entero positivo
        int intPeriodo = Integer.parseInt(this.dataForm.getPeriodoImplementacion());
        if (intPeriodo == 0) {
            dataForm.setImplementacionInmediata( false);
            inicializarFechaImplementacion();
        } else if (intPeriodo > 0) {
            if (dataForm.getTipoPeriodoImplementacion().equals(LiberacionForm.TIPO_PERIODO_IMPLEMENTACION_DIAS)) {
                // Implementación indicada en días
                dataForm.setFechaImplementacion(FechasUtils.calculaFecha(intPeriodo, 0, 0));
                dataForm.setFechaImplCalendario ( false);
            } else if (dataForm.getTipoPeriodoImplementacion().equals(LiberacionForm.TIPO_PERIODO_IMPLEMENTACION_MESES)) {
                // Implementación indicada en meses
            	dataForm.setFechaImplementacion ( FechasUtils.calculaFecha(0, intPeriodo, 0));
            	dataForm.setFechaImplCalendario ( false);
            } else {
                // Implementación indicada en el calendario
            	dataForm.setFechaImplCalendario ( true);
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "El periodo de implementación indicado no es válido.", "");
            dataForm.setFechaImplementacion ( FechasUtils.calculaFecha(1, 0, 0));
            dataForm.setTipoPeriodoImplementacion(LiberacionForm.TIPO_PERIODO_IMPLEMENTACION_CALENDARIO); 
            dataForm.setPeriodoImplementacion(LiberacionForm.PERIODO_BASE_IMPLEMENTACION_CON_RESERVA);
            dataForm.setFechaImplCalendario ( true);
        }

        // Actualizamos las fechas del Periodo de Reserva.
        actualizarFechaFinReserva();
    }

    /** Valida la fecha de Implementación. */
    public void validarFechaImplementacion() {
        try {
            // La fecha de implementación programada siempre es a partir de mañana.
            Date fManana = FechasUtils.calculaFecha(1, 0, 0);

            if (dataForm.getFechaImplementacion() == null) {
            	dataForm.setFechaImplementacion ( fManana);
            } else if (dataForm.getFechaImplementacion().before(fManana)) {
                MensajesBean.addErrorMsg(MSG_ID,
                        "La fecha de implementación programada no puede ser igual o inferior al día actual.", "");
                dataForm.setFechaImplementacion (fManana);
            }

            // Actualizamos los días comprendidos entre hoy y la fecha de implementación.
            int intPeriodo = (int) FechasUtils.getDiasEntre(FechasUtils.getFechaHoy(), dataForm.getFechaImplementacion());
            dataForm.setPeriodoImplementacion ( String.valueOf(intPeriodo));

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
    	
    	if (dataForm.getListaLiberaciones().isEmpty()) {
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
    	for (LiberacionSolicitadaMnc registro : listaLiberacionesSeleccionadas) {
    		
    		//Limpiamos los valores primero por si anteriormente se cargaron unos
    		registro.setFechaLiberacion(null);
    		registro.setPeriodoImplementacion(null);
    		registro.setTipoPeriodoImplementacion(null);
    		registro.setFechaFinReserva(null);
        	registro.setPeriodoReserva(null);
        	registro.setTipoPeriodoReserva(null);
			
    		//IMPLEMENTACION
    		registro.setFechaLiberacion(FechasUtils.parseFecha(dataForm.getFechaImplementacion()));
    		registro.setPeriodoImplementacion(dataForm.getPeriodoImplementacion());
    		if (dataForm.getTipoPeriodoImplementacion()!= null) {
    			if (dataForm.getTipoPeriodoImplementacion().equalsIgnoreCase("Programada")) {
    				registro.setTipoPeriodoImplementacion('P');
    			}else {
    				registro.setTipoPeriodoImplementacion('I');
    			}
    		}
    		
    		
    		//RESERVA
            if (!StringUtils.isEmpty(dataForm.getPeriodoReserva()) && Integer.valueOf(dataForm.getPeriodoReserva()) > 0) {
            	registro.setFechaFinReserva(FechasUtils.parseFecha(dataForm.getFechaFinReserva()));
            	registro.setPeriodoReserva(dataForm.getPeriodoReserva());
            	if (dataForm.getTipoPeriodoReserva() != null) {
    	        	if (dataForm.getTipoPeriodoReserva().equalsIgnoreCase("Programada")) {
    	        		registro.setTipoPeriodoReserva('P');
    	        	}else {
    	        		registro.setTipoPeriodoReserva('I');
    	        	}
    	        }
            	
            }
		}
    	
    	//Mandamos mensaje de éxito
        StringBuffer sBuf = new StringBuffer();
        sBuf.append(MensajesBean.getTextoResource("liberacion.exitoAplicar"));
        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
    }

    public void eliminarPeriodoImplementacionPeriodoReservaANumeraciones() {
    	LOGGER.debug("entró a eliminarPeriodoImplementacionPeriodoReservaANumeraciones");
    	//Validamos que no este vacia la lista de registros seleccionados
    	if (listaLiberacionesSeleccionadas.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("liberacion.almenosUna2"), "");
            return;
    	}

    	//Eliminamos los datos de las fechas de implementacion y reserva
    	for (LiberacionSolicitadaMnc registro : listaLiberacionesSeleccionadas) {
    		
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
            PeticionCancelacion checkCancelacion = liberacionFacade.cancelLiberacionCanelacion(libSolSeleccionada, true);
            if (checkCancelacion.isCancelacionPosible()) {
                dataForm.getListaLiberaciones().remove(libSolSeleccionada);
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
        ArrayList<LiberacionSolicitadaMnc> libSolEliminar = new ArrayList<LiberacionSolicitadaMnc>();

        try {
            // Eliminamos las liberaciones que se han deseleccionado
            for (LiberacionSolicitadaMnc libsol : solicitud.getLiberacionesSolicitadas()) {
                // Ignoramos las liberaciones que ya se hayan ejecutado
                if (libsol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {
                    if ((!arrayContains(dataForm.getListaLiberaciones(), libsol))) {
                        // No podemos eliminar una liberación solicitada de la lista mientras estamos
                        // recorriendo la misma lista (ConcurrentModificationException).
                        // Por lo tanto la añadimos a otra lista para eliminarla al salir del bucle.
                        libSolEliminar.add(libsol);
                    }
                }
            }

            // Eliminamos de la solicitud las LiberacionesSolicitadas que se han eliminado de la tabla de Liberaciones.
            for (LiberacionSolicitadaMnc libsol : libSolEliminar) {
                // Al tener marcadas las liberacionesSolicitadas como @PrivateOwned en JPA se eliminan automáticamente
                // cuando se guardan los cambios en la solicitud ya que indica que nadie más las utiliza.
                solicitud.removeLiberacionSolicitada(libsol);
            }

            // Agregamos las liberaciones que se han añadido
            for (LiberacionSolicitadaMnc libSol : dataForm.getListaLiberaciones()) {
                if (!arrayContains(solicitud.getLiberacionesSolicitadas(), libSol)) {
                    solicitud.addLiberacionSolicitada(libSol);
                }
            }

            // Guardamos los cambios y generamos los nuevos registros
            solicitud = liberacionFacade.saveSolicitudLiberacion(solicitud);

            // Actualizamos la solicitud para todos los tabs
            getWizard().setSolicitud(solicitud);

            // Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de liberaciones para que todas
            // tengan el id ya generado
            dataForm.getListaLiberaciones().clear();
            dataForm.getListaLiberaciones().addAll(solicitud.getLiberacionesSolicitadas());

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
                // Aplicamos la liberaciones solicitadas y reservamos los rangos si es necesario.
            	SolicitudLiberacionMnc sol = liberacionFacade.aplicaLiberacionesSolicitadas(solicitud);

                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(sol);
                
                // Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de liberaciones para que todas
                // tengan el id ya generado
                solicitud = sol;
                dataForm.getListaLiberaciones().clear();
                dataForm.getListaLiberaciones().addAll(solicitud.getLiberacionesSolicitadas());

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
                SolicitudLiberacionMnc solLib = liberacionFacade.aplicaLiberacionesSolicitadasConEstatus(solicitud);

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
        boolean existeRango = true;
        boolean statusAsignado = true;
        String status = null;

        for (LiberacionSolicitadaMnc libSol : solicitud.getLiberacionesSolicitadas()) {
            existeRango = true;
            statusAsignado = true;

            if (libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {

                    // Rango seleccionado para ceder completo
                    RangoMNC rango = liberacionFacade.getRangosMnc(
                            libSol.getMnc(), libSol.getMsinInicio(),
                            libSol.getProveedor());

                    if (rango != null) {
                        if (!rango.getEstatusRangoMNC().getIdEstatusRango().equals(EstadoRango.ASIGNADO)) {
                            // Si esta Reservado puede ser de ésta misma solicitud por ser una implementación
                            // no inmediata
                            if (rango.getEstatusRangoMNC().getIdEstatusRango().equals(EstadoRango.RESERVADO)) {
                                if (rango.getSolicitud().getId().intValue() != solicitud.getId().intValue()) {
                                    statusAsignado = false;
                                    status = rango.getEstatusRangoMNC().getDescripcion();
                                }
                            } else {
                                statusAsignado = false;
                                status = rango.getEstatusRangoMNC().getDescripcion();
                            }
                        }
                    } else {
                        existeRango = false;
                    }
                 
            }

            if (!existeRango) {
                StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(libSol.getProveedor().getNombreCorto());
                sbAviso.append(", Clave Serv.: ").append(libSol.getMnc().getId().getIdMCC());
                sbAviso.append(", Sna: ").append(libSol.getMnc().getId().getIdMNC());
                sbAviso.append(", Inicio: ").append(libSol.getMsinInicio());
                sbAviso.append(", Final: ").append(libSol.getMsinFinal()).append("<br>");
                avisosDisponibilidad.add(sbAviso.toString());
            }

            if (!statusAsignado) {
                StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(libSol.getProveedor().getNombreCorto());
                sbAviso.append(", Clave Serv.: ").append(libSol.getMnc().getId().getIdMCC());
                sbAviso.append(", Sna: ").append(libSol.getMnc().getId().getIdMNC());
                sbAviso.append(", Inicio: ").append(libSol.getMsinInicio());
                sbAviso.append(", Final: ").append(libSol.getMsinFinal());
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

        // Si no hay avisos, continuamos con la Cesión
        return (avisosEstatus.isEmpty() && avisosDisponibilidad.isEmpty());
    }

    /**
     * Indica si una lista contiene una LiberacionSolicitadaNng sin usar los métos Equals de Object.
     * @param list Lista de objetos LiberacionSolicitadaNng
     * @param ls LiberacionSolicitadaNng a comparar
     * @return True si la LiberacionSolicitadaNng esta en la lista
     * @throws Exception en caso de error
     */
    private boolean arrayContains(List<LiberacionSolicitadaMnc> list, LiberacionSolicitadaMnc ls) throws Exception {

        // Cuando se guardan los cambios las LiberacionesSolicitadas tienen otra instancia diferente dada
        // por JPA y, por lo tanto, no se pueden comparar con las almacenadas en la lista interna. Es necesario
        // comparar por los campos clave para saber si nos estamos refiriendo a la misma.

        for (LiberacionSolicitadaMnc libSol : list) {
            if (libSol.getMnc().getId().getIdMCC().intValue() == ls.getMnc().getId().getIdMCC().intValue()
                    && libSol.getMnc().getId().getIdMNC().intValue() == ls.getMnc().getId().getIdMNC().intValue()
                    && libSol.getMsinInicio().equals(ls.getMsinInicio())) {
                return true;
            }
        }
        return false;
    }
   


	/**Metodo que permite obtener el valor
	 * @return  liberacionFacade
	 */
	public IDevolucionLiberacionFacade getLiberacionFacade() {
		return liberacionFacade;
	}

	/**Método que permite agregar el valor
	 * @param liberacionFacade the liberacionFacade to set
	 */
	public void setLiberacionFacade(IDevolucionLiberacionFacade liberacionFacade) {
		this.liberacionFacade = liberacionFacade;
	}

	/**Metodo que permite obtener el valor
	 * @return  dataForm
	 */
	public LiberacionForm getDataForm() {
		return dataForm;
	}

	/**Método que permite agregar el valor
	 * @param dataForm the dataForm to set
	 */
	public void setDataForm(LiberacionForm dataForm) {
		this.dataForm = dataForm;
	}

	/**Metodo que permite obtener el valor
	 * @return  solicitud
	 */
	public SolicitudLiberacionMnc getSolicitud() {
		return solicitud;
	}

	/**Método que permite agregar el valor
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudLiberacionMnc solicitud) {
		this.solicitud = solicitud;
	}

	/**Metodo que permite obtener el valor
	 * @return  multiSelectionManager
	 */
	public MultiSelectionOnLazyModelManager<RangoMNC> getMultiSelectionManager() {
		return multiSelectionManager;
	}

	/**Método que permite agregar el valor
	 * @param multiSelectionManager the multiSelectionManager to set
	 */
	public void setMultiSelectionManager(MultiSelectionOnLazyModelManager<RangoMNC> multiSelectionManager) {
		this.multiSelectionManager = multiSelectionManager;
	}

	/**Metodo que permite obtener el valor
	 * @return  libSolSeleccionada
	 */
	public LiberacionSolicitadaMnc getLibSolSeleccionada() {
		return libSolSeleccionada;
	}

	/**Método que permite agregar el valor
	 * @param libSolSeleccionada the libSolSeleccionada to set
	 */
	public void setLibSolSeleccionada(LiberacionSolicitadaMnc libSolSeleccionada) {
		this.libSolSeleccionada = libSolSeleccionada;
	}

	/**Metodo que permite obtener el valor
	 * @return  rangoMncModel
	 */
	public RangoMncLazyModel getRangoMncModel() {
		return rangoMncModel;
	}

	/**Método que permite agregar el valor
	 * @param rangoMncModel the rangoMncModel to set
	 */
	public void setRangoMncModel(RangoMncLazyModel rangoMncModel) {
		this.rangoMncModel = rangoMncModel;
	}

	/**Metodo que permite obtener el valor
	 * @return  registroPorPagina
	 */
	public int getRegistroPorPagina() {
		return registroPorPagina;
	}

	/**Método que permite agregar el valor
	 * @param registroPorPagina the registroPorPagina to set
	 */
	public void setRegistroPorPagina(int registroPorPagina) {
		this.registroPorPagina = registroPorPagina;
	}

	/**Metodo que permite obtener el valor
	 * @return  filtros
	 */
	public FiltroBusquedaRangosMnc getFiltros() {
		return filtros;
	}

	/**Método que permite agregar el valor
	 * @param filtros the filtros to set
	 */
	public void setFiltros(FiltroBusquedaRangosMnc filtros) {
		this.filtros = filtros;
	}

	/**Metodo que permite obtener el valor
	 * @return  listaLiberacionesSeleccionadas
	 */
	public List<LiberacionSolicitadaMnc> getListaLiberacionesSeleccionadas() {
		return listaLiberacionesSeleccionadas;
	}

	/**Método que permite agregar el valor
	 * @param listaLiberacionesSeleccionadas the listaLiberacionesSeleccionadas to set
	 */
	public void setListaLiberacionesSeleccionadas(List<LiberacionSolicitadaMnc> listaLiberacionesSeleccionadas) {
		this.listaLiberacionesSeleccionadas = listaLiberacionesSeleccionadas;
	}
    
    

}
