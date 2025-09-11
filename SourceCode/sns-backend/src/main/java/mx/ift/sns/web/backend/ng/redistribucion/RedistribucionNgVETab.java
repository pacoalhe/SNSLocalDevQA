package mx.ift.sns.web.backend.ng.redistribucion;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.faces.component.UIComponent;
import javax.faces.component.UIViewRoot;
import javax.faces.context.FacesContext;

import org.primefaces.component.api.UIColumn;
import org.primefaces.model.SortMeta;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.RangoSerie;
import mx.ift.sns.modelo.ng.RedistribucionSolicitadaNg;
import mx.ift.sns.modelo.ng.SolicitudRedistribucionNg;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.series.IRangoSerie;
import mx.ift.sns.modelo.solicitud.EstadoRedistribucionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.utils.series.RangosSeriesUtil;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/**
 * Clase de respaldo para el Tab/Pestaña de 'Redistribución'.
 */
public class RedistribucionNgVETab extends TabWizard {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(RedistribucionNgVETab.class);

    /** Serialización. */
    private static final long serialVersionUID = 822687526977158749L;

    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_Redistribuciones";

    /** Servicio del Bean. */
    private INumeracionGeograficaService ngService;

    /** Campo solicitud redistribucion. */
    private SolicitudRedistribucionNg solicitud;

    /** Habilita o deshabilita el botón de 'Guardar Cambios'. */
    private boolean salvarHabilitado = false;

    /** Lista de Redistribuciones Solicitadas. */
    private List<RedistribucionSolicitadaNg> listaRedistSol;
   
    /** Lista de Redistribuciones Solicitadas Seleccionadas. */
    private List<RedistribucionSolicitadaNg> listaRedistribucionesSeleccionadas;

    /** Redistribución Solicitada Seleccionada. */
    private RedistribucionSolicitadaNg redistSol;

    /** Lista de fracciones sobre una serie o rangos a fraccionar. */
    private List<IRangoSerie> listaRangosEstadoActual;

    /** Tiempo default para el periodo de implementación */
    private static final String PERIODO_BASE_IMPLEMENTACION = "0";

    /** Tiempo default para el periodo de implementación pero cuando tiene una fecha de reserva */
    private static final String PERIODO_BASE_IMPLEMENTACION_CON_RESERVA = "1";

    /** El tipo de periodo de reserva que se esta utilizando, een este caso es en días el cálculo */
    private static final String TIPO_PERIODO_IMPLEMENTACION_DIAS = "0";

    /** El tipo de periodo de reserva que se esta utilizando, een este caso es en meses el cálculo */
    private static final String TIPO_PERIODO_IMPLEMENTACION_MESES = "1";

    /** El tipo de periodo qe se esta utilizando, en este caso es una fecha que se selecciona del calendario */
    private static final String TIPO_PERIODO_IMPLEMENTACION_CALENDARIO = "2";

    /** Indica si la implementación es inmediata o programada. */
    private boolean implementacionInmediata = true;

    /** Fecha de implementación de la redistribución. */
    private Date fechaImplementacion;

    /** Días / meses / fecha indicada para la implementación programada. */
    private String periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;

    /** Tipo de Fecha de Implementación (Calendario / Días / Meses). */
    private String tipoPeriodoImplementacion;

    /** Indica si la fecha de implementación se selecciona usando el calendario. */
    private boolean fechaImplCalendario = true;

    /** Ayuda a ordenar por default el datatable de resumen estado actual */
    private List<SortMeta> sortByResumenActual;

    /** Ayuda a ordenar por default el datatable de resumen estado actualizado */
    private List<SortMeta> sortByResumenActualizado;



    /** Constructor DatosRedistribucionTab. */
    public RedistribucionNgVETab() {
    }

    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Generales'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pNgService Servicio de Numeración Geográfica
     */
    public RedistribucionNgVETab(Wizard pWizard, INumeracionGeograficaService pNgService) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);

        // Asociamos la solicitud que usaremos en todo el Wizard. Es posible que
        // la referencia del Wizzard padre cambie en función de los pasos previos,
        // por eso hay que actualizar la referencia al llegar a éste tab usando
        // el método actualizaCampos();
        solicitud = (SolicitudRedistribucionNg) getWizard().getSolicitud();

        // Asociamos el Servicio
        ngService = pNgService;

        //Funcionalidad para ordenar la tabla de resumen estado actual
        sortByResumenActual = new ArrayList<>();
        
        UIViewRoot viewRoot2 =  FacesContext.getCurrentInstance().getViewRoot();
        UIComponent column11 = viewRoot2.findComponent("FORM_SolicitudRedistribucion:TAB_DatosVE:TBL_EstadoActual:columnaResumenActualZona");
        SortMeta sort11 = new SortMeta();
        sort11.setSortBy((UIColumn)column11);
        sort11.setSortField("rango.zona");
        sort11.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActual.add(sort11);

        UIComponent column22 = viewRoot2.findComponent("FORM_SolicitudRedistribucion:TAB_DatosVE:TBL_EstadoActual:columnaResumenActualNir");
        SortMeta sort22 = new SortMeta();
        sort22.setSortBy((UIColumn)column22);
        sort22.setSortField("rango.serie.nir.codigo");
        sort22.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActual.add(sort22);

        UIComponent column33 = viewRoot2.findComponent("FORM_SolicitudRedistribucion:TAB_DatosVE:TBL_EstadoActual:columnaResumenActualSna");
        SortMeta sort33 = new SortMeta();
        sort33.setSortBy((UIColumn)column33);
        sort33.setSortField("rango.id.sna");
        sort33.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActual.add(sort33);

        UIComponent column44 = viewRoot2.findComponent("FORM_SolicitudRedistribucion:TAB_DatosVE:TBL_EstadoActual:columnaResumenActualNumInicio");
        SortMeta sort44 = new SortMeta();
        sort44.setSortBy((UIColumn)column44);
        sort44.setSortField("rango.numInicio");
        sort44.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActual.add(sort44);

        

        //Funcionalidad para ordenar la tabla de resumen estado actualizado
        sortByResumenActualizado = new ArrayList<>();

        UIViewRoot viewRoot =  FacesContext.getCurrentInstance().getViewRoot();
        UIComponent column = viewRoot.findComponent("FORM_SolicitudRedistribucion:TAB_DatosVE:TBL_Redistribuciones:columnaResumenZona");
        SortMeta sort = new SortMeta();
        sort.setSortBy((UIColumn)column);
        sort.setSortField("redist.idRegion.idRegion");
        sort.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActualizado.add(sort);

        UIComponent column2 = viewRoot.findComponent("FORM_SolicitudRedistribucion:TAB_DatosVE:TBL_Redistribuciones:columnaResumenNir");
        SortMeta sort2 = new SortMeta();
        sort2.setSortBy((UIColumn)column2);
        sort2.setSortField("redist.cdgNir");
        sort2.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActualizado.add(sort2);
        
        UIComponent column3 = viewRoot.findComponent("FORM_SolicitudRedistribucion:TAB_DatosVE:TBL_Redistribuciones:columnaResumenSna");
        SortMeta sort3 = new SortMeta();
        sort3.setSortBy((UIColumn)column3);
        sort3.setSortField("redist.sna");
        sort3.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActualizado.add(sort3);

        UIComponent column4 = viewRoot.findComponent("FORM_SolicitudRedistribucion:TAB_DatosVE:TBL_Redistribuciones:columnaResumenNumInicio");
        SortMeta sort4 = new SortMeta();
        sort4.setSortBy((UIColumn)column4);
        sort4.setSortField("redist.numInicio");
        sort4.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActualizado.add(sort4);
    }

    @Override
    public void cargaValoresIniciales() {
        try {
            // Fecha de Implementación
            fechaImplementacion = new Date();
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;

            listaRangosEstadoActual = new ArrayList<>();
            listaRedistSol = new ArrayList<>();
            listaRedistribucionesSeleccionadas = new ArrayList<RedistribucionSolicitadaNg>();

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0004));
        }
    }

    @Override
    public void resetTab() {
        if (this.isIniciado()) {
            listaRangosEstadoActual.clear();
            listaRedistSol.clear();
            this.limpiarFechaImplementacion();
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
            solicitud = (SolicitudRedistribucionNg) getWizard().getSolicitud();

            this.inicializarFechaImplementacion();

            // Si la solicitud no está cancelada sigue siendo editable.
            if (!solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {

                // Actualizamos las tablas de fracciones y resúmenes
                listaRedistSol.clear();
                listaRangosEstadoActual.clear();
                listaRedistribucionesSeleccionadas.clear();

                List<String> avisosRangosCambiados = new ArrayList<String>();
                boolean existeRango = true;
                for (RedistribucionSolicitadaNg redSol : solicitud.getRedistribucionesSolicitadas()) {
                    listaRedistSol.add(redSol);
                    existeRango = true;

                    if (redSol.getFraccionamientoRango().equals("N")) {
                        if (ngService.existeRangoSerie(
                                redSol.getIdNir(), redSol.getSna(), redSol.getNumInicio(),
                                redSol.getProveedorSolicitante())) {

                            listaRangosEstadoActual.add(ngService.getRangoSerie(
                                    redSol.getIdNir(), redSol.getSna(), redSol.getNumInicio(),
                                    redSol.getProveedorSolicitante()));
                        } else {
                            existeRango = false;
                        }
                    } else {
                        // Rango seleccionado para ceder completo o para fraccionar
                        RangoSerie rangoOriginal = ngService.getRangoSerieByFraccion(
                                redSol.getIdNir(), redSol.getSna(), redSol.getNumInicio(),
                                redSol.getNumFinal(), redSol.getProveedorSolicitante());

                        existeRango = (rangoOriginal != null);

                        // Agregamos el rango original a la lista de rangos originales (lista de estado actual)
                        if (existeRango && (!listaRangosEstadoActual.contains(rangoOriginal))) {
                            listaRangosEstadoActual.add(rangoOriginal);
                        }
                    }
                    if (!existeRango) {
                        StringBuffer sbAviso = new StringBuffer();
                        sbAviso.append("Asignatario: ").append(redSol.getProveedorSolicitante().getNombreCorto());
                        sbAviso.append(", Nir: ").append(redSol.getCdgNir());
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
                listaRedistSol.addAll(solicitud.getRedistribucionesSolicitadas());
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    public void aplicarCambiosModalidad() {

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

        } else {
        	MensajesBean.addErrorMsg(MSG_ID, "Error al intentar liberar la o las series favor de intentar de nuevo.", "");
        }
    }

    /** Método invocado al pulsar sobre el botón de 'Eliminar' en la tabla de redistribuciones. */
    public void eliminarRedistribucion() {
        try {
            if (redistSol.getEstado().getCodigo().equals(EstadoRedistribucionSolicitada.PENDIENTE)) {
                // La redistribución aún no se ha efectuado, basta con eliminar la RedistribuciónSolicitada

                RangoSerie rangoInicial = null;
                List<RangoSerie> rangosEstatusActual = RangosSeriesUtil.castListaRangoSerieNG(listaRangosEstadoActual);
                for (RangoSerie rango : rangosEstatusActual) {
                    if ((rango.getId().getIdNir().intValue() == redistSol.getIdNir().intValue())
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
                PeticionCancelacion checkCancelacion = ngService.cancelRedistribucion(redistSol, true);
                if (checkCancelacion.isCancelacionPosible()) {
                    EstadoRedistribucionSolicitada ers = new EstadoRedistribucionSolicitada();
                    ers.setCodigo(EstadoRedistribucionSolicitada.CANCELADO);
                    redistSol.setEstado(ers);

                    // Guardamos los cambios y actualizamos la solicitud y redistribuciones solicitadas
                    // Al guardar, los cambios se propagan a las RedistribucionesSolicitadas en cascada
                    this.guardarCambios();

                    if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
                        // RN058: Si todas las redistribuciones están canceladas el trámite pasa a estar
                        // cancelado también.
                        boolean redistCanceladas = true;
                        for (RedistribucionSolicitadaNg redSol : solicitud.getRedistribucionesSolicitadas()) {
                            redistCanceladas = redistCanceladas
                                    && (redSol.getEstado().getCodigo().equals(
                                            EstadoRedistribucionSolicitada.CANCELADO));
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
                            solicitud = ngService.saveSolicitudRedistribucion(solicitud);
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
     * Aplica las redistribuciones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las redistribuciones.
     */
    private boolean aplicarRedistribuciones() {
        try {
            if (validaRangosARedistribuir()) {
                // Aplicamos las redistribuciones solicitadas
                SolicitudRedistribucionNg solRed = ngService.applyRedistribucionesSolicitadas(solicitud);

                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(solRed);
                
                // Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de liberaciones para que todas
                // tengan el id ya generado
                solicitud = solRed;
                listaRedistSol.clear();
                listaRedistSol.addAll(solicitud.getRedistribucionesSolicitadas());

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
     * Aplica las redistribuciones seleccionadas por el usuario justo cuando se cambia de pestaña.
     * @return True si se han aplicado correctamente las liberaciones.
     */
    private boolean aplicarRedistribucionesAlcambioDePestania() {

    	try {
            if (validaRangosARedistribuir()) {
                // Aplicamos las redistribuciones solicitadas
                SolicitudRedistribucionNg solRed = ngService.applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(solicitud);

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

    /**
     * Guarda los cambios realizados hasta el momento en el trámite.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {
        try {

            // Buscamos las redistribuciones que se han deseleccionado/eliminado del resumen de redistribuciones
            // para eliminarlas de base de datos si se habían almacenado anteriormente.
            ArrayList<RedistribucionSolicitadaNg> redistSolEliminar = new ArrayList<RedistribucionSolicitadaNg>();
            for (RedistribucionSolicitadaNg redistSol : solicitud.getRedistribucionesSolicitadas()) {

                // Procesamos solo las redistribuciones en estado pendiente. Las que estan en estado Cedida
                // ya se han ejecutado o se borrar al cancelarlas.
                if (redistSol.getEstado().getCodigo().equals(EstadoRedistribucionSolicitada.PENDIENTE)) {
                    if ((!arrayContains(listaRedistSol, redistSol))) {
                        // No podemos eliminar una redistribución solicitada de la lista mientras estamos
                        // recorriendo la misma lista (ConcurrentModificationException).
                        // Por lo tanto la añadimos a otra lista para eliminarla al salir del bucle.
                        redistSolEliminar.add(redistSol);
                    }
                }
            }

            // Eliminamos las RedistribucionesSolicitadas que se han cancelado en la tabla resumen.
            for (RedistribucionSolicitadaNg redistSol : redistSolEliminar) {
                solicitud.removeRedistribucionSolicitada(redistSol);
            }

            // Agregamos a la solicitud las RedistribucionesSolicitadas agregadas a la tabla resumen
            // y las persistimos
            for (RedistribucionSolicitadaNg redistSol : listaRedistSol) {
                if ((!arrayContains(solicitud.getRedistribucionesSolicitadas(), redistSol))) {
                    solicitud.addRedistribucionSolicitada(redistSol);
                }
            }

            // Guardamos los cambios y generamos los nuevos registros
            solicitud = ngService.saveSolicitudRedistribucion(solicitud);
            // Actualizamos la solicitud para todos los tabs
            getWizard().setSolicitud(solicitud);

            // Una vez persistidas las RedistribucionesSolicitadas rehacemos la tabla resumen para que todas
            // tengan el id ya generado
            listaRedistSol.clear();
            listaRedistSol.addAll(solicitud.getRedistribucionesSolicitadas());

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

    public void agregarPeriodoImplementacionANumeraciones() {

    	//Validamos que no este vacia la lista de registros seleccionados
    	if (listaRedistribucionesSeleccionadas.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("integracion.nn.almenosUna2"), "");
            return;
    	}

    	//Agregamos los datos de las fechas de implementacion y reserva
    	for (RedistribucionSolicitadaNg registro : listaRedistribucionesSeleccionadas) {
    		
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
    	for (RedistribucionSolicitadaNg registro : listaRedistribucionesSeleccionadas) {
    		
    		//IMPLEMENTACION
    		registro.setFechaImplementacion(null);
    	}

    	//Mandamos mensaje de éxito
        StringBuffer sBuf = new StringBuffer();
        sBuf.append(MensajesBean.getTextoResource("liberacion.exitoRemover"));
        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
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
            for (RedistribucionSolicitadaNg redSol : solicitud.getRedistribucionesSolicitadas()) {

            	existeRango = true;
                statusAsignado = true;

                if (redSol.getFechaImplementacion() == null) {
                	StringBuffer sbAviso = new StringBuffer();
                	sbAviso.append("Asignatario: ").append(redSol.getProveedorSolicitante().getNombreCorto());
                    sbAviso.append(", Nir: ").append(redSol.getCdgNir());
                    sbAviso.append(", Sna: ").append(redSol.getSna());
                    sbAviso.append(", Inicio: ").append(redSol.getNumInicio());
                    sbAviso.append(", Final: ").append(redSol.getNumFinal()).append("<br>");
                    avisosFechaImplementacion.add(sbAviso.toString());
                }

                if (redSol.getEstado().getCodigo().equals(EstadoRedistribucionSolicitada.PENDIENTE)) {
                    if (redSol.getFraccionamientoRango().equals("N")) {

                        if (ngService.existeRangoSerie(
                                redSol.getIdNir(), redSol.getSna(), redSol.getNumInicio(),
                                redSol.getProveedorSolicitante())) {

                            RangoSerie rango = ngService.getRangoSerie(
                                    redSol.getIdNir(), redSol.getSna(), redSol.getNumInicio(),
                                    redSol.getProveedorSolicitante());

                            if (!rango.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
                                statusAsignado = false;
                                status = rango.getEstadoRango().getDescripcion();
                            }
                        } else {
                            existeRango = false;
                        }

                    } else {
                        // Rango seleccionado para ceder completo o para fraccionar
                        RangoSerie rangoOriginal = ngService.getRangoSerieByFraccion(
                                redSol.getIdNir(), redSol.getSna(), redSol.getNumInicio(),
                                redSol.getNumFinal(), redSol.getProveedorSolicitante());

                        if (rangoOriginal != null) {
                            if (!rangoOriginal.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
                                statusAsignado = false;
                                status = rangoOriginal.getEstadoRango().getDescripcion();
                            }
                        } else {
                            existeRango = false;
                        }
                    }

                }

                if (!existeRango) {
                    StringBuffer sbAviso = new StringBuffer();
                    sbAviso.append("Asignatario: ").append(redSol.getProveedorSolicitante().getNombreCorto());
                    sbAviso.append(", Nir: ").append(redSol.getCdgNir());
                    sbAviso.append(", Sna: ").append(redSol.getSna());
                    sbAviso.append(", Inicio: ").append(redSol.getNumInicio());
                    sbAviso.append(", Final: ").append(redSol.getNumFinal()).append("<br>");
                    avisosDisponibilidad.add(sbAviso.toString());
                }

                if (!statusAsignado) {
                    StringBuffer sbAviso = new StringBuffer();
                    sbAviso.append("Asignatario: ").append(redSol.getProveedorSolicitante().getNombreCorto());
                    sbAviso.append(", Nir: ").append(redSol.getCdgNir());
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
     * Indica si una lista contiene una RedistribucionSolicitadaNg sin usar los métos Equals de Object.
     * @param pList Lista de objetos RedistribucionSolicitadaNg
     * @param pRedSol RedistribucionSolicitadaNg a comparar
     * @return True si la RedistribucionSolicitadaNg esta en la lista
     * @throws Exception en caso de error
     */
    private boolean arrayContains(List<RedistribucionSolicitadaNg> pList, RedistribucionSolicitadaNg pRedSol)
            throws Exception {
        // Cuando se guardan los cambios las RedistribucionSolicitadaNg tienen otra instancia diferente dada
        // por JPA y, por lo tanto, no se pueden comparar con las almacenadas en la lista interna. Es necesario
        // comparar por los campos clave para saber si nos estamos refiriendo a la misma.
        for (RedistribucionSolicitadaNg rs : pList) {
            if (rs.getIdNir().equals(pRedSol.getIdNir())
                    && rs.getSna().equals(pRedSol.getSna())
                    && rs.getNumInicio().equals(pRedSol.getNumInicio())) {
                return true;
            }
        }
        return false;
    }

    /** Método invocado al pulsar sobre el botón de implementación inmediata. */
    public void inicializarFechaImplementacion() {

        if (implementacionInmediata) {

            fechaImplementacion = FechasUtils.getFechaHoy();
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
            fechaImplCalendario = false;

        } else {
            // La fecha de implementación programada siempre es a partir de mañana.
            fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION_CON_RESERVA;
            fechaImplCalendario = true;
        }
    }

    /** Método invocado al pulsar sobre fecha de implementación. */
    public void actualizarFechaImplementacion() {
        // Las validaciones client-side nos aseguran que llegue un valor entero positivo
        int intPeriodo = Integer.parseInt(this.periodoImplementacion);
        if (intPeriodo == 0) {
        	fechaImplementacion = FechasUtils.getFechaHoy();
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
            fechaImplCalendario = false;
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
        }
        else if (intPeriodo < 0) {
        	MensajesBean.addErrorMsg(MSG_ID, "El periodo de implementación indicado no es válido.", "");
            fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION_CON_RESERVA;
            fechaImplCalendario = true;
        }
        else {
            MensajesBean.addErrorMsg(MSG_ID, "El periodo de implementación indicado no es válido.", "");
            fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION_CON_RESERVA;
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

    public void limpiarFechaImplementacion() {
        implementacionInmediata = true;
        fechaImplementacion = new Date();
        periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
        fechaImplCalendario = true;
        tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
    }

    // GETTERS & SETTERS
    /**
     * Habilita o deshabilita el botón de 'Guardar Cambios'.
     * @return boolean
     */
    public boolean isSalvarHabilitado() {
        return salvarHabilitado;
    }

    /**
     * Habilita o deshabilita el botón de 'Guardar Cambios'.
     * @param salvarHabilitado boolean
     */
    public void setSalvarHabilitado(boolean salvarHabilitado) {
        this.salvarHabilitado = salvarHabilitado;
    }

    /**
     * Lista de Redistribuciones Solicitadas.
     * @return List<RedistribucionSolicitadaNg>
     */
    public List<RedistribucionSolicitadaNg> getListaRedistSol() {
        return listaRedistSol;
    }

    /**
     * Lista de Redistribuciones Solicitadas.
     * @param listaRedistSol List<RedistribucionSolicitadaNg>
     */
    public void setListaRedistSol(List<RedistribucionSolicitadaNg> listaRedistSol) {
        this.listaRedistSol = listaRedistSol;
    }

    /**
     * Redistribución Solicitada Seleccionada.
     * @return RedistribucionSolicitadaNg
     */
    public RedistribucionSolicitadaNg getRedistSol() {
        return redistSol;
    }

    /**
     * Redistribución Solicitada Seleccionada.
     * @param redistSol RedistribucionSolicitadaNg
     */
    public void setRedistSol(RedistribucionSolicitadaNg redistSol) {
        this.redistSol = redistSol;
    }

    /**
     * Lista de fracciones sobre una serie o rangos a fraccionar.
     * @return List<IRangoSerie>
     */
    public List<IRangoSerie> getListaRangosEstadoActual() {
        return listaRangosEstadoActual;
    }

    /**
     * Lista de fracciones sobre una serie o rangos a fraccionar.
     * @param listaRangosEstadoActual List<IRangoSerie>
     */
    public void setListaRangosEstadoActual(List<IRangoSerie> listaRangosEstadoActual) {
        this.listaRangosEstadoActual = listaRangosEstadoActual;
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
	 * @return the solicitud
	 */
	public SolicitudRedistribucionNg getSolicitud() {
		return solicitud;
	}

	/**
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudRedistribucionNg solicitud) {
		this.solicitud = solicitud;
	}

	/**
	 * @return the listaRedistribucionesSeleccionadas
	 */
	public List<RedistribucionSolicitadaNg> getListaRedistribucionesSeleccionadas() {
		return listaRedistribucionesSeleccionadas;
	}

	/**
	 * @param listaRedistribucionesSeleccionadas the listaRedistribucionesSeleccionadas to set
	 */
	public void setListaRedistribucionesSeleccionadas(List<RedistribucionSolicitadaNg> listaRedistribucionesSeleccionadas) {
		this.listaRedistribucionesSeleccionadas = listaRedistribucionesSeleccionadas;
	}

	/**
	 * @return the sortByResumenActual
	 */
	public List<SortMeta> getSortByResumenActual() {
		return sortByResumenActual;
	}

	/**
	 * @param sortByResumenActual the sortByResumenActual to set
	 */
	public void setSortByResumenActual(List<SortMeta> sortByResumenActual) {
		this.sortByResumenActual = sortByResumenActual;
	}

	/**
	 * @return the sortByResumenActualizado
	 */
	public List<SortMeta> getSortByResumenActualizado() {
		return sortByResumenActualizado;
	}

	/**
	 * @param sortByResumenActualizado the sortByResumenActualizado to set
	 */
	public void setSortByResumenActualizado(List<SortMeta> sortByResumenActualizado) {
		this.sortByResumenActualizado = sortByResumenActualizado;
	}
	
	/**
	 * Funcion para colocar la fecha de hoy en el selector del calendario
	 * @return
	 */

	 public Date getToday() {
	        return new Date(); // Hoy
	    }
}
