package mx.ift.sns.web.backend.nng.cesion;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.primefaces.context.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.nng.CesionSolicitadaEspecificosNng;
import mx.ift.sns.modelo.nng.CesionSolicitadaNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.SolicitudCesionNng;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/** Clase de soporte para la pestaña de 'Cesión Numeración' en los Wizard. */
public class CesionNngNumeracionBloqueVETab extends TabWizard {


	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CesionNngNumeracionBloqueVETab.class);

    /** Serialización. */
    private static final long serialVersionUID = 554667873804091206L;

    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_CesionNumeracion";
    
    /** Tiempo default para el periodo de implementación */
    private static final String PERIODO_BASE_IMPLEMENTACION = "0";
    
    /** Tiempo default para el periodo de implementación pero cuando esta programada */
    private static final String PERIODO_BASE_IMPLEMENTACION_CON_PROGRAMACION = "1";
    
    /** El tipo de periodo de reserva que se esta utilizando, een este caso es en días el cálculo */
    private static final String TIPO_PERIODO_IMPLEMENTACION_DIAS = "0";
    
    /** El tipo de periodo de reserva que se esta utilizando, een este caso es en meses el cálculo */
    private static final String TIPO_PERIODO_IMPLEMENTACION_MESES = "1";
    
    /** El tipo de periodo de reserva que se esta utilizando, en este caso es una fecha que se selecciona del calendario */
    private static final String TIPO_PERIODO_IMPLEMENTACION_CALENDARIO = "2";

    /** Facade de Servicios de Numeración No Geográfica. */
    private INumeracionNoGeograficaFacade nngFacade;

    /** Información de la petición de Solicitud de Cesión NNG. */
    private SolicitudCesionNng solicitud;

    /** Fecha de implementación de la cesión. */
    private Date fechaImplementacion;

    /** Lista de Cesiones solicitadas por el Cedente para el Cesionario. */
    private List<CesionSolicitadaNng> listaCesiones = null;
    
    /** Lista de Cesiones solicitadas por el Cedente para el Cesionario. */
    private List<CesionSolicitadaNng> listaCesionesSeleccionadas = null;

    /** Indica si la implementación es inmediata o programada. */
    private boolean implementacionInmediata = true;

    /** Cesion Solicitada seleccionada de la tabla de Cesiones. */
    private CesionSolicitadaNng cesSolSeleccionada;

    /** Mensaje de información para cesión de rangos con arrendamiento. */
    private String rangoArrendadoMsg = "";
    
    /** Numero Especifico por el que se ejecutan los filtros para la busqueda de series */
    private String numeroEspecifico;
    
    /** Tipo de Fecha de Implementación (Calendario / Días / Meses). */
    private String tipoPeriodoImplementacion;
    
    /** Días / meses / fecha indicada para la implementación programada. */
    private String periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
    
    public boolean mostrarBotonGuardar=false;

    public boolean mostrarBotonEliminar=false;
    
    public boolean habilitardeshabilitarCedido=false;

    public boolean habilitardeshabilitarProgramado=false;


    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Cesión Numeración'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pNngFacade Facade de Servicios de Numeración No Geográfica.
     */
    public CesionNngNumeracionBloqueVETab(Wizard pWizard, INumeracionNoGeograficaFacade pNngFacade) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);

        // Asociamos la solicitud que usaremos en todo el Wizard
        solicitud = (SolicitudCesionNng) getWizard().getSolicitud();
        mostrarBotonGuardar=false;
        mostrarBotonEliminar=false;
        // Asociamos el Facade de Servicios
        nngFacade = pNngFacade;
    }

    @Override
    public void cargaValoresIniciales() {
        try {
            // Inicializaciones para cargar los campos de Faces sin errores
            listaCesiones = new ArrayList<>();
            listaCesionesSeleccionadas = new ArrayList<>();

            // Fecha de Implementación y cuarentena
            fechaImplementacion = new Date();
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0004));
        }
    }

    @Override
    public void resetTab() {
        if (this.isIniciado()) {
            listaCesiones.clear();
            listaCesionesSeleccionadas.clear();
            
            implementacionInmediata = true;
            fechaImplementacion = new Date();
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            
            cesSolSeleccionada = null;
        }
    }
    
    /**
     * Aplica las cesiones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las cesiones.
     * @throws Exception error
     */
    private boolean aplicarCesiones() throws Exception {
        try {
            if (validadRangosACeder()) {
                // Aplicamos las cesiones solicitadas y reservamos los rangos si es necesario.
                SolicitudCesionNng solCes = nngFacade.applyCesionesSolicitadas(solicitud);

                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(solCes);
                
                // Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de liberaciones para que todas
                // tengan el id ya generado
                solicitud = solCes;
                listaCesiones.clear();
                listaCesiones.addAll(solicitud.getCesionesSolicitadas());
                
                RequestContext context = RequestContext.getCurrentInstance();
                context.execute("PF('WIZ_SolicitudCesion').nextNav.prop('disabled', false);");//habilitamos el botón siguiente
                context.execute("PF('WIZ_SolicitudCesion').nextNav.removeClass('ui-state-disabled');");

                for (CesionSolicitadaNng cesSol : listaCesiones) {
                    if (cesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.CEDIDO) || cesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.CANCELADO)
                    		|| cesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.PROGRAMADO)) {
                    	continue;
                    }
                    
                    context.execute("PF('WIZ_SolicitudCesion').nextNav.prop('disabled', true);");//deshabilitamos el botón siguiente
                    context.execute("PF('WIZ_SolicitudCesion').nextNav.addClass('ui-state-disabled');");
                    break;
                }
            	
                if(solicitud.getCesionesSolicitadas()!=null) {
                	List<CesionSolicitadaNng> rangoSerieNng =  solicitud.getCesionesSolicitadas();
                	int cantidaddeRangos = rangoSerieNng.size();
                	int cantidad = 0;
                	for(CesionSolicitadaNng csn : rangoSerieNng) {
                		if(csn.getEstatus().getCodigo().equals("C") || csn.getEstatus().getCodigo().equals("X") || csn.getEstatus().getCodigo().equals("O")) {
                			cantidad++;
                			if(cantidad==cantidaddeRangos) {
                			habilitardeshabilitarCedido=true;
                  			habilitardeshabilitarProgramado=true;

                			}
                		}

                		
                	}
                }else {
        			habilitardeshabilitarCedido=true;
                }

                // Continuamos a la siguiente pestaña
                return true;
            }
        } catch (RegistroModificadoException rme) {
            // Si se produce error puede que alguna cesiones hayan sido ya aplicadas. Recuperamos la solicitud para
            // mostrarlas.
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }

        return false;
    }

    /**
     * Aplica las cesiones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las cesiones.
     */
    private boolean aplicarCesionesAlcambioDePestania() {
        try {
            if (validadRangosACeder()) {
                // Aplicamos las cesiones solicitadas y reservamos los rangos si es necesario
                SolicitudCesionNng solCes = nngFacade.applyCesionesSolicitadasYActualizaEstatusSolicitud(solicitud);

                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(solCes);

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

    @Override
    public boolean isAvanzar() {
        boolean resultado = true;
        if (this.isTabHabilitado()) {
            // Continuamos siempre y cuando haya cesiones por procesar
            if (listaCesiones.isEmpty()) {
                MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("cesion.errores.almenosUna"), "");
                resultado = false;
            } else {
                resultado = (this.guardarCambios() && this.aplicarCesionesAlcambioDePestania());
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
    
    public void cesionarNumeraciones() throws Exception {
    	
    	if (listaCesiones.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("cesion.errores.almenosUna"), "");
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
			MensajesBean.addErrorMsg(MSG_ID, "No es posible continuar", "");
		}
    }
    
    public void agregarPeriodoImplementacionANumeraciones() {

    	//Validamos que no este vacia la lista de registros seleccionados
    	if (listaCesionesSeleccionadas.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("cesion.errores.almenosUna2"), "");
            return;
    	}

    	//Agregamos los datos de las fechas de implementacion y reserva
    	for (CesionSolicitadaNng registro : listaCesionesSeleccionadas) {
    		
    		//Limpiamos los valores primero por si anteriormente se cargaron unos
    		registro.setFechaCesion(null);
    		registro.setPeriodoImplementacion(null);
    		registro.setTipoPeriodoImplementacion(null);
			
    		//IMPLEMENTACION
    		registro.setFechaCesion(FechasUtils.parseFecha(fechaImplementacion));
    		registro.setPeriodoImplementacion(periodoImplementacion);
    		registro.setTipoPeriodoImplementacion(tipoPeriodoImplementacion);
    		
		}
    	
    	//Mandamos mensaje de éxito
        StringBuffer sBuf = new StringBuffer();
        sBuf.append(MensajesBean.getTextoResource("liberacion.exitoAplicar"));
        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
    }

    public void eliminarPeriodoImplementacionANumeraciones() {
    	
    	//Validamos que no este vacia la lista de registros seleccionados
    	if (listaCesionesSeleccionadas.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("cesion.errores.almenosUna2"), "");
            return;
    	}

    	//Eliminamos los datos de las fechas de implementacion y reserva
    	for (CesionSolicitadaNng registro : listaCesionesSeleccionadas) {
    		
    		//IMPLEMENTACION
    		registro.setFechaCesion(null);
    		registro.setPeriodoImplementacion(null);
    		registro.setTipoPeriodoImplementacion(null);

    	}

    	//Mandamos mensaje de éxito
        StringBuffer sBuf = new StringBuffer();
        sBuf.append(MensajesBean.getTextoResource("liberacion.exitoRemover"));
        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
    }

    @Override
    public void actualizaCampos() {
        try {

            // La solicitud del Wizard ha cambiado de instancia desde que se generó en
            // el constructor. Es necesario actualizar la referecnia en el tab.
            solicitud = (SolicitudCesionNng) getWizard().getSolicitud();
            listaCesiones.addAll(solicitud.getCesionesSolicitadas());

            if(solicitud.getIdTramiteControl()!=null) {
            mostrarBotonGuardar=false;
            mostrarBotonEliminar=false;
            }else {
            	mostrarBotonGuardar=true;
                mostrarBotonEliminar=true;
            }
            if(solicitud.getCesionesSolicitadas()!=null) {
            	List<CesionSolicitadaNng> rangoSerieNng =  solicitud.getCesionesSolicitadas();
            	int cantidaddeRangos = rangoSerieNng.size();
            	int cantidad = 0;
            	for(CesionSolicitadaNng csn : rangoSerieNng) {
            		if(csn.getEstatus().getCodigo().equals("C") || csn.getEstatus().getCodigo().equals("X") || csn.getEstatus().getCodigo().equals("O")) {
            			cantidad++;
            			if(cantidad==cantidaddeRangos) {
            			habilitardeshabilitarCedido=true;
              			habilitardeshabilitarProgramado=true;

            			}
            		}

            	}
            }else {
    			habilitardeshabilitarCedido=true;
            }
            
            RequestContext context = RequestContext.getCurrentInstance();
            context.execute("PF('WIZ_SolicitudCesion').nextNav.prop('disabled', false);");//habilitamos el botón siguiente
            context.execute("PF('WIZ_SolicitudCesion').nextNav.removeClass('ui-state-disabled');");
            
            for (CesionSolicitadaNng cesSol : listaCesiones) {
                if (cesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.CEDIDO) || cesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.CANCELADO)
                		|| cesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.PROGRAMADO)) {
                	continue;
                }
                
                context.execute("PF('WIZ_SolicitudCesion').nextNav.prop('disabled', true);");//deshabilitamos el botón siguiente
                context.execute("PF('WIZ_SolicitudCesion').nextNav.addClass('ui-state-disabled');");
                break;
            }
            // Mientras una solicitud no esté cancelada sigue siendo editable.
            if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {
            	
            	 // Para Cesiones Terminadas o Canceladas mostramos la información de las Cesiones realizadas
                listaCesiones.clear();
                listaCesionesSeleccionadas.clear();
                listaCesiones.addAll(solicitud.getCesionesSolicitadas());
            	
            } else {
                // Actualizamos las solicitudes pendientes
                listaCesiones.clear();
                listaCesionesSeleccionadas.clear();
                if (solicitud.getCesionesSolicitadas() != null) {
                    listaCesiones.addAll(solicitud.getCesionesSolicitadas());
                }

                List<String> avisosRangosCambiados = new ArrayList<String>();
                boolean existeRango = true;

                for (CesionSolicitadaNng cesSol : listaCesiones) {
                    existeRango = true;
                    if (cesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.PENDIENTE)) {
                        if (cesSol.getFraccionamientoRango().equals("N")) {
                            RangoSerieNng rangoOriginal = nngFacade.getRangoSerie(
                                    cesSol.getIdClaveServicio(),
                                    cesSol.getSna(),
                                    cesSol.getNumInicio(),
                                    cesSol.getProveedorCedente());
                            existeRango = (rangoOriginal != null);
                        } else {
                            // Rango seleccionado para fraccionar
                            RangoSerieNng rangoOriginal = nngFacade.getRangoSerieByFraccion(
                                    cesSol.getIdClaveServicio(),
                                    cesSol.getSna(),
                                    cesSol.getNumInicio(),
                                    cesSol.getNumFinal(),
                                    cesSol.getProveedorCedente());

                            existeRango = (rangoOriginal != null);
                        }
                    }

                    if (!existeRango) {
                        StringBuffer sbAviso = new StringBuffer();
                        sbAviso.append("Asignatario: ").append(cesSol.getProveedorCedente().getNombreCorto());
                        sbAviso.append(", Clave Servicio: ").append(cesSol.getIdClaveServicio());
                        sbAviso.append(", Sna: ").append(cesSol.getSna());
                        sbAviso.append(", Inicio: ").append(cesSol.getNumInicio());
                        sbAviso.append(", Final: ").append(cesSol.getNumFinal()).append("<br>");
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
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al pulsar sobre fecha de implementación. */
    public void inicializarFechaImplementacion() {

        if (implementacionInmediata) {
            
        	this.fechaImplementacion = FechasUtils.getFechaHoy();
        	this.tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            this.periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;

        } else {
            
        	fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION_CON_PROGRAMACION;
        }
    }
    
    /** Método invocado al pulsar sobre fecha de implementación. */
    public void actualizarFechaImplementacion() {
        // Las validaciones client-side nos aseguran que llegue un valor entero positivo
        int intPeriodo = Integer.parseInt(this.periodoImplementacion);
        if (intPeriodo == 0) {
            implementacionInmediata = false;
            this.inicializarFechaImplementacion();
        } else if (intPeriodo > 0) {
            if (tipoPeriodoImplementacion.equals(TIPO_PERIODO_IMPLEMENTACION_DIAS)) {
                // Implementación indicada en días
                fechaImplementacion = FechasUtils.calculaFecha(intPeriodo, 0, 0);
            } else if (tipoPeriodoImplementacion.equals(TIPO_PERIODO_IMPLEMENTACION_MESES)) {
                // Implementación indicada en meses
                fechaImplementacion = FechasUtils.calculaFecha(0, intPeriodo, 0);
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID, "El periodo de implementación indicado no es válido.", "");
            fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO; 
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION_CON_PROGRAMACION;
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
                        "La fecha de implementación programada no puede ser igual o inferior al día actual.", "");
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
    
    /** Método invocado al pulsar sobre el botón 'Eliminar' en la tabla de Liberaciones seleccionadas. */
    public void eliminarCesion() {
        try {
            PeticionCancelacion checkCancelacion = nngFacade.cancelCesion(cesSolSeleccionada, true);
            if (checkCancelacion.isCancelacionPosible()) {
                listaCesiones.remove(cesSolSeleccionada);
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
     * Comprueba que los rangos seleccionados para ceder existen y tienen estatus disponible.
     * @return True si se pueden aplicar las cesiones.
     * @throws Exception En caso de error.
     */
    private boolean validadRangosACeder() throws Exception {

    	// Antes de aplicar las cesiones comprobamos que todos los rangos sigan con status 'Asignado'
        List<String> avisosDisponibilidad = new ArrayList<String>();
        List<String> avisosEstatus = new ArrayList<String>();
        List<String> avisosFechaImplementacion = new ArrayList<String>();
        boolean existeRango = true;
        boolean statusAsignado = true;
        String status = null;

        for (CesionSolicitadaNng cesSol : solicitud.getCesionesSolicitadas()) {

            existeRango = true;
            statusAsignado = true;
            
            if (cesSol.getFechaCesion() == null) {
            	StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(cesSol.getProveedorCedente().getNombreCorto());
                sbAviso.append(", Clave Servicio: ").append(cesSol.getIdClaveServicio());
                sbAviso.append(", Sna: ").append(cesSol.getSna());
                sbAviso.append(", Inicio: ").append(cesSol.getNumInicio());
                sbAviso.append(", Final: ").append(cesSol.getNumFinal()).append("<br>");
                avisosFechaImplementacion.add(sbAviso.toString());
            }

            if (cesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.PENDIENTE)) {
                if (cesSol.getFraccionamientoRango().equals("N")) {

                    // Estado actual del rango
                    RangoSerieNng rango = nngFacade.getRangoSerie(cesSol.getIdClaveServicio(), cesSol.getSna(),
                            cesSol.getNumInicio(),
                            cesSol.getProveedorCedente());

                    if (rango != null) {
                        if (!rango.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)) {
                            // Si esta Reservado puede ser de ésta misma solicitud por ser una implementación
                            // no inmediata
                            if (rango.getEstatus().getCodigo().equals(EstadoRango.RESERVADO)) {
                                if (rango.getSolicitud().getId().intValue() != solicitud.getId().intValue()) {
                                    statusAsignado = false;
                                    status = rango.getEstatus().getDescripcion();
                                }
                            } else {
                                statusAsignado = false;
                                status = rango.getEstatus().getDescripcion();
                            }
                        }
                    } else {
                        existeRango = false;
                    }
                } else {
                    // Rango seleccionado para ceder completo o para fraccionar
                    RangoSerieNng rangoOriginal = nngFacade.getRangoSerieByFraccion(
                            cesSol.getIdClaveServicio(), cesSol.getSna(), cesSol.getNumInicio(),
                            cesSol.getNumFinal(), cesSol.getProveedorCedente());

                    if (rangoOriginal != null) {
                        if (!rangoOriginal.getEstatus().getCodigo().equals(EstadoRango.ASIGNADO)) {
                            // Si esta Reservado puede ser de ésta misma solicitud por ser una implementación
                            // no inmediata
                            if (rangoOriginal.getEstatus().getCodigo().equals(EstadoRango.RESERVADO)) {
                                if (rangoOriginal.getSolicitud().getId().intValue()
                                != solicitud.getId().intValue()) {
                                    statusAsignado = false;
                                    status = rangoOriginal.getEstatus().getDescripcion();
                                }
                            } else {
                                statusAsignado = false;
                                status = rangoOriginal.getEstatus().getDescripcion();
                            }
                        }
                    } else {
                        existeRango = false;
                    }
                }
            }

            if (!existeRango) {
                StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(cesSol.getProveedorCedente().getNombreCorto());
                sbAviso.append(", Clave Servicio: ").append(cesSol.getIdClaveServicio());
                sbAviso.append(", Sna: ").append(cesSol.getSna());
                sbAviso.append(", Inicio: ").append(cesSol.getNumInicio());
                sbAviso.append(", Final: ").append(cesSol.getNumFinal()).append("<br>");
                avisosDisponibilidad.add(sbAviso.toString());
            }

            if (!statusAsignado) {
                StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(cesSol.getProveedorCedente().getNombreCorto());
                sbAviso.append(", Clave Servicio: ").append(cesSol.getIdClaveServicio());
                sbAviso.append(", Sna: ").append(cesSol.getSna());
                sbAviso.append(", Inicio: ").append(cesSol.getNumInicio());
                sbAviso.append(", Final: ").append(cesSol.getNumFinal());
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
     * Indica si una lista contiene una CesionSolicitadaNng sin usar los métos Equals de Object.
     * @param pList Lista de objetos CesionSolicitadaNng
     * @param pCesSol CesionSolicitadaNng a comparar
     * @return True si la CesionSolicitadaNg esta en la lista
     * @throws Exception en caso de error
     */
    private boolean arrayContains(List<CesionSolicitadaNng> pList, CesionSolicitadaNng pCesSol) throws Exception {

        // Cuando se guardan los cambios las CesionSolicitadaNng tienen otra instancia diferente dada
        // por JPA y, por lo tanto, no se pueden comparar con las almacenadas en la lista interna. Es necesario
        // comparar por los campos clave para saber si nos estamos refiriendo a la misma.

        for (CesionSolicitadaNng cs : pList) {
            if (cs.getIdClaveServicio().intValue() == pCesSol.getIdClaveServicio().intValue()
                    && cs.getSna().intValue() == pCesSol.getSna().intValue()
                    && cs.getNumInicio().equals(pCesSol.getNumInicio())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Guarda los cambios realizados hasta el momento en el trámite.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {
        try {
            // Buscamos las cesiones que se han deseleccionado
            ArrayList<CesionSolicitadaNng> cesSolEliminar = new ArrayList<CesionSolicitadaNng>();
            for (CesionSolicitadaNng cesSol : solicitud.getCesionesSolicitadas()) {
                // Ignoramos las cesiones que ya se hayan ejecutado
                if (cesSol.getEstatus().getCodigo().equals(EstadoCesionSolicitada.PENDIENTE)) {
                    if ((!arrayContains(listaCesiones, cesSol))) {
                        // No podemos eliminar una cesión solicitada de la lista mientras estamos
                        // recorriendo la misma lista (ConcurrentModificationException).
                        // Por lo tanto la añadimos a otra lista para eliminarla al salir del bucle.
                        cesSolEliminar.add(cesSol);
                    }
                }
            }

            // Eliminamos de la solicitud las CesionSolicitadas que se han eliminado de la tabla de cesiones.
            for (CesionSolicitadaNng cesSol : cesSolEliminar) {
                solicitud.removeCesionSolicitada(cesSol);
            }

            // Agregamos las cesiones que se han añadido
            for (CesionSolicitadaNng cesSol : listaCesiones) {
                if (!arrayContains(solicitud.getCesionesSolicitadas(), cesSol)) {
                    // Agregamos la CesionSolicitadaNg a la Solicitud
                    solicitud.addCesionSolicitada(cesSol);
                }
                
                cesSol.setUsarAbcCesionario("S");
                cesSol.setUsarConvenioCesionario("N");
                cesSol.setConvenioCesionario(null);
            }

            // Guardamos los cambios y generamos los nuevos registros
            solicitud = nngFacade.saveSolicitudCesion(solicitud);

            // Actualizamos la solicitud para todos los tabs
            getWizard().setSolicitud(solicitud);

            // Una vez persistidas las CesionesSolicitadas rehacemos la tabla de cesiones para que todas
            // tengan el id ya generado
            listaCesiones.clear();
            listaCesiones.addAll(solicitud.getCesionesSolicitadas());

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

    // GETTERS & SETTERS
    /**
     * Habilita o deshabilita el botón de 'Guardar Cambios'.
     * @return True para habilitar el botón
     */
    public boolean isSalvarHabilitado() {
        return (listaCesiones != null && !listaCesiones.isEmpty());
    }

    /**
     * Fecha de implementación de la cesión.
     * @return Fecha
     */
    public Date getFechaImplementacion() {
        return fechaImplementacion;
    }

    /**
     * Fecha de implementación de la cesión.
     * @param fechaImplementacion Fecha
     */
    public void setFechaImplementacion(Date fechaImplementacion) {
        this.fechaImplementacion = fechaImplementacion;
    }

    /**
     * Lista de Cesiones solicitadas por el Cedente para el Cesionario.
     * @return List
     */
    public List<CesionSolicitadaNng> getListaCesiones() {
        return listaCesiones;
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
     * Cesion Solicitada seleccionada de la tabla de Cesiones.
     * @return CesionSolicitadaNng
     */
    public CesionSolicitadaNng getCesSolSeleccionada() {
        return cesSolSeleccionada;
    }

    /**
     * Cesion Solicitada seleccionada de la tabla de Cesiones.
     * @param cesSolSeleccionada CesionSolicitadaNng
     */
    public void setCesSolSeleccionada(CesionSolicitadaNng cesSolSeleccionada) {
        this.cesSolSeleccionada = cesSolSeleccionada;
    }

    /**
     * Información de la solicitud de cesión.
     * @return SolicitudCesionNng
     */
    public SolicitudCesionNng getSolicitud() {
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
	 * @return the numeroEspecifico
	 */
	public String getNumeroEspecifico() {
		return numeroEspecifico;
	}

	/**
	 * @param numeroEspecifico the numeroEspecifico to set
	 */
	public void setNumeroEspecifico(String numeroEspecifico) {
		this.numeroEspecifico = numeroEspecifico;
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
	 * @return the listaCesionesSeleccionadas
	 */
	public List<CesionSolicitadaNng> getListaCesionesSeleccionadas() {
		return listaCesionesSeleccionadas;
	}

	/**
	 * @param listaCesionesSeleccionadas the listaCesionesSeleccionadas to set
	 */
	public void setListaCesionesSeleccionadas(List<CesionSolicitadaNng> listaCesionesSeleccionadas) {
		this.listaCesionesSeleccionadas = listaCesionesSeleccionadas;
	}

	public boolean isMostrarBotonGuardar() {
		return mostrarBotonGuardar;
	}

	public void setMostrarBotonGuardar(boolean mostrarBotonGuardar) {
		this.mostrarBotonGuardar = mostrarBotonGuardar;
	}

	public boolean isMostrarBotonEliminar() {
		return mostrarBotonEliminar;
	}

	public void setMostrarBotonEliminar(boolean mostrarBotonEliminar) {
		this.mostrarBotonEliminar = mostrarBotonEliminar;
	}

	public boolean isHabilitardeshabilitarCedido() {
		return habilitardeshabilitarCedido;
	}

	public void setHabilitardeshabilitarCedido(boolean habilitardeshabilitarCedido) {
		this.habilitardeshabilitarCedido = habilitardeshabilitarCedido;
	}

	public boolean isHabilitardeshabilitarProgramado() {
		return habilitardeshabilitarProgramado;
	}

	public void setHabilitardeshabilitarProgramado(boolean habilitardeshabilitarProgramado) {
		this.habilitardeshabilitarProgramado = habilitardeshabilitarProgramado;
	}


}
