package mx.ift.sns.web.backend.ng.cesion;

import java.math.BigDecimal;
import java.util.*;

import javax.faces.component.UIComponent;
import javax.faces.component.UIViewRoot;
import javax.faces.context.FacesContext;

import org.primefaces.component.api.UIColumn;
import org.primefaces.model.SortMeta;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.CesionSolicitadaNg;
import mx.ift.sns.modelo.ng.RangoSerie;
import mx.ift.sns.modelo.ng.SolicitudCesionNg;
import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/** Clase de soporte para la pestaña de 'Cesión Numeración' en los Wizard. */
public class CesionNgNumeracionVETab extends TabWizard {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CesionNgNumeracionVETab.class);

    /** Serialización. */
    private static final long serialVersionUID = -4746453737517873776L;

    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_CesionNumeracion";

    /** Servicio de Numeración Geográfica. */
    private INumeracionGeograficaService ngService;

    /** Información de la petición de Solicitud. */
    private SolicitudCesionNg solicitud;

    /** Indica si se se ha de habilitar el botón de 'Guardar'. */
    private boolean salvarHabilitado = false;
    
    /** Fecha de implementación de la cesión. */
    private Date fechaImplementacion;

    /** Lista de Cesiones solicitadas por el Cedente para el Cesionario. */
    private List<CesionSolicitadaNg> listaCesiones = null;
    
    /** Lista de Cesiones solicitadas por el Cedente para el Cesionario. */
    private List<CesionSolicitadaNg> listaCesionesSeleccionadas = null;

    /** Indica si la implementación es inmediata o programada. */
    private boolean implementacionInmediata = true;

    /** Cesion Solicitada seleccionada de la tabla de Cesiones. */
    private CesionSolicitadaNg cesSolSeleccionada;

    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;

    /** ayuda a ordenar por default el datatable */
    private List<SortMeta> sortByResumen;

    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Cesión Numeración'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pNgService Servicio de Numeración Geográfica
     */
    public CesionNgNumeracionVETab(Wizard pWizard, INumeracionGeograficaService pNgService) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);

        // Asociamos la solicitud que usaremos en todo el Wizard
        solicitud = (SolicitudCesionNg) getWizard().getSolicitud();

        // Asociamos el Servicio
        ngService = pNgService;

      //Funcionalidad para ordenar la tabla de resumen
        sortByResumen = new ArrayList<>();

        UIViewRoot viewRoot =  FacesContext.getCurrentInstance().getViewRoot();
        UIComponent column = viewRoot.findComponent("FORM_SolicitudCesion:TAB_NumeracionVE:TBL_Cesiones:columnaResumenZona");
        SortMeta sort = new SortMeta();
        sort.setSortBy((UIColumn)column);
        sort.setSortField("cesion.region.idRegion");
        sort.setSortOrder(SortOrder.ASCENDING);
        sortByResumen.add(sort);

        UIComponent column2 = viewRoot.findComponent("FORM_SolicitudCesion:TAB_NumeracionVE:TBL_Cesiones:columnaResumenNir");
        SortMeta sort2 = new SortMeta();
        sort2.setSortBy((UIColumn)column2);
        sort2.setSortField("cesion.cdgNir");
        sort2.setSortOrder(SortOrder.ASCENDING);
        sortByResumen.add(sort2);
        
        UIComponent column3 = viewRoot.findComponent("FORM_SolicitudCesion:TAB_NumeracionVE:TBL_Cesiones:columnaResumenSna");
        SortMeta sort3 = new SortMeta();
        sort3.setSortBy((UIColumn)column3);
        sort3.setSortField("cesion.idSerieInicial");
        sort3.setSortOrder(SortOrder.ASCENDING);
        sortByResumen.add(sort3);

        UIComponent column4 = viewRoot.findComponent("FORM_SolicitudCesion:TAB_NumeracionVE:TBL_Cesiones:columnaResumenNumInicio");
        SortMeta sort4 = new SortMeta();
        sort4.setSortBy((UIColumn)column4);
        sort4.setSortField("cesion.numInicio");
        sort4.setSortOrder(SortOrder.ASCENDING);
        sortByResumen.add(sort4);
    }

    @Override
    public void cargaValoresIniciales() {
        try {
            // Inicializaciones para cargar los campos de Faces sin errores
            listaCesiones = new ArrayList<>();
            listaCesionesSeleccionadas = new ArrayList<>();
            fechaImplementacion = new Date();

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
            implementacionInmediata = true;
            fechaImplementacion = new Date();
            salvarHabilitado = false;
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
                SolicitudCesionNg solCes = ngService.applyCesionesSolicitadas(solicitud);

                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(solCes);
                
                // Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de liberaciones para que todas
                // tengan el id ya generado
                solicitud = solCes;
                listaCesiones.clear();
                listaCesiones.addAll(solicitud.getCesionesSolicitadas());

                // Continuamos a la siguiente pestaña
                return true;
            }
        } catch (RegistroModificadoException rme) {
            // Si se produce error puede que alguna cesiones hayan sido ya aplicadas. Recuperamos la solicitud para
            // mostrarlas.
            solicitud = ngService.getSolicitudCesionEagerLoad(solicitud);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            solicitud = ngService.getSolicitudCesionEagerLoad(solicitud);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }

        return false;
    }

    /**
     * Aplica las cesiones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las cesiones.
     * @throws Exception error
     */
    private boolean aplicarCesionesAlcambioDePestania() throws Exception {
        try {
            if (validadRangosACeder()) {
                // Aplicamos las cesiones solicitadas y reservamos los rangos si es necesario.
                SolicitudCesionNg solCes = ngService.applyCesionesSolicitadasYActualizaEstatusSolicitud(solicitud);

                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(solCes);

                // Continuamos a la siguiente pestaña
                return true;
            }
        } catch (RegistroModificadoException rme) {
            // Si se produce error puede que alguna cesiones hayan sido ya aplicadas. Recuperamos la solicitud para
            // mostrarlas.
            solicitud = ngService.getSolicitudCesionEagerLoad(solicitud);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            solicitud = ngService.getSolicitudCesionEagerLoad(solicitud);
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
                try {
                    resultado = (this.guardarCambios() && this.aplicarCesionesAlcambioDePestania());
                } catch (Exception e) {
                    // Error procesando error al aplicar las cesiones
                    LOGGER.error(e.getMessage());
                    resultado = false;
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
			MensajesBean.addErrorMsg(MSG_ID, "Error al intentar ceder la o las series favor de intentar de nuevo.", "");
		}
    }
    
    public void agregarPeriodoImplementacionANumeraciones() {

    	//Validamos que no este vacia la lista de registros seleccionados
    	if (listaCesionesSeleccionadas.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("cesion.errores.almenosUna2"), "");
            return;
    	}

    	//Agregamos los datos de las fechas de implementacion y reserva
    	for (CesionSolicitadaNg registro : listaCesionesSeleccionadas) {
    		
    		//Limpiamos los valores primero por si anteriormente se cargaron unos
    		registro.setFechaCesion(null);
			
    		//IMPLEMENTACION
    		registro.setFechaCesion(FechasUtils.parseFecha(fechaImplementacion));
    		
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
    	for (CesionSolicitadaNg registro : listaCesionesSeleccionadas) {
    		
    		//IMPLEMENTACION
    		registro.setFechaCesion(null);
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
            solicitud = (SolicitudCesionNg) getWizard().getSolicitud();

            // Mientras una solicitud no esté cancelada sigue siendo editable.
            if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {
            	
            	// Para Cesiones Terminadas o Canceladas mostramos la información de las Cesiones realizadas
                listaCesiones.clear();
                listaCesionesSeleccionadas.clear();
                listaCesiones.addAll(solicitud.getCesionesSolicitadas());
            
            } else {

                // Actualizamos las solicitudes pendientes
                listaCesiones.clear();
                if (solicitud.getCesionesSolicitadas() != null) {
                    listaCesiones.addAll(solicitud.getCesionesSolicitadas());
                }

                List<String> avisosRangosCambiados = new ArrayList<String>();
                boolean existeRango = true;

                for (CesionSolicitadaNg cesSol : listaCesiones) {
                    existeRango = true;
                    if (cesSol.getEstado().getCodigo().equals(EstadoCesionSolicitada.PENDIENTE)) {
                        if (cesSol.getFraccionamientoRango().equals("N")) {
                            existeRango = ngService.existeRangoSerie(
                                    cesSol.getIdNir(),
                                    cesSol.getSna(),
                                    cesSol.getNumInicio(),
                                    cesSol.getProveedorCedente());
                        } else {
                            // Rango seleccionado para fraccionar
                            RangoSerie rangoOriginal = ngService.getRangoSerieByFraccion(
                                    cesSol.getIdNir(),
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
                        sbAviso.append(", Nir: ").append(cesSol.getCdgNir());
                        sbAviso.append(", Sna: ").append(cesSol.getSna());
                        sbAviso.append(", Inicio: ").append(cesSol.getNumInicio());
                        sbAviso.append(", Final: ").append(cesSol.getNumFinal()).append("<br>");
                        avisosRangosCambiados.add(sbAviso.toString());
                    }
                }

                salvarHabilitado = (!listaCesiones.isEmpty());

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
    public void cambiarFechaImplementacion() {
        if (implementacionInmediata) {
            // La fecha de implementación inmediata siempre es el día actual.
            fechaImplementacion = new Date();
        } else {
            // La fecha de implementación programada siempre es a partir de mañana.
            fechaImplementacion = null;
        }
    }

    /** Valida la fecha de Implementación. */
    public void validarFechaImpl() {
        try {
            if (Objects.isNull(fechaImplementacion))
                return;
            // La fecha de implementación programada siempre es a partir de mañana.
            if (fechaImplementacion.before(new Date())) {
                 MensajesBean.addErrorMsg(MSG_ID,
                       "La fecha de implementación programada no puede ser igual o inferior al día actual.", "");
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al pulsar sobre el botón 'Eliminar' en la tabla de Liberaciones seleccionadas. */
    public void eliminarCesion() {
        try {
            PeticionCancelacion checkCancelacion = ngService.cancelCesion(cesSolSeleccionada, true);
            if (checkCancelacion.isCancelacionPosible()) {
                listaCesiones.remove(cesSolSeleccionada);
                this.guardarCambios();
            } else {
                MensajesBean.addErrorMsg(MSG_ID, checkCancelacion.getMensajeError(), "");
            }

            // Habilitamos el botón de guardar siempre y cuando haya cesiones solicitadas.
            salvarHabilitado = (!listaCesiones.isEmpty());

            // Si ha cesiones seleccionadas deshabilitamos la fusión.
            // fusionHabilitado = (listaCesiones.isEmpty());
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

        // Antes de aplicar las cesiones comprobamos que todos los rangos sigan
        // con status 'Asignado'
        List<String> avisosDisponibilidad = new ArrayList<String>();
        List<String> avisosEstatus = new ArrayList<String>();
        List<String> avisosFechaImplementacion = new ArrayList<String>();
        boolean existeRango = true;
        boolean statusAsignado = true;
        String status = null;

        for (CesionSolicitadaNg cesSol : solicitud.getCesionesSolicitadas()) {

        	existeRango = true;
            statusAsignado = true;
            
            if (cesSol.getFechaCesion() == null) {
            	StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(cesSol.getProveedorCedente().getNombreCorto());
                sbAviso.append(", Nir: ").append(cesSol.getCdgNir());
                sbAviso.append(", Sna: ").append(cesSol.getSna());
                sbAviso.append(", Inicio: ").append(cesSol.getNumInicio());
                sbAviso.append(", Final: ").append(cesSol.getNumFinal()).append("<br>");
                avisosFechaImplementacion.add(sbAviso.toString());
            }
            

            if (cesSol.getEstado().getCodigo().equals(EstadoCesionSolicitada.PENDIENTE)) {

            	if (cesSol.getFraccionamientoRango().equals("N")) {

                    if (ngService.existeRangoSerie(
                            cesSol.getIdNir(), cesSol.getSna(), cesSol.getNumInicio(),
                            cesSol.getProveedorCedente())) {

                        RangoSerie rango = ngService.getRangoSerie(
                                cesSol.getIdNir(), cesSol.getSna(), cesSol.getNumInicio(),
                                cesSol.getProveedorCedente());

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
                            cesSol.getIdNir(), cesSol.getSna(), cesSol.getNumInicio(),
                            cesSol.getNumFinal(), cesSol.getProveedorCedente());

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
                sbAviso.append("Asignatario: ").append(cesSol.getProveedorCedente().getNombreCorto());
                sbAviso.append(", Nir: ").append(cesSol.getCdgNir());
                sbAviso.append(", Sna: ").append(cesSol.getSna());
                sbAviso.append(", Inicio: ").append(cesSol.getNumInicio());
                sbAviso.append(", Final: ").append(cesSol.getNumFinal()).append("<br>");
                avisosDisponibilidad.add(sbAviso.toString());
            }

            if (!statusAsignado) {
                StringBuffer sbAviso = new StringBuffer();
                sbAviso.append("Asignatario: ").append(cesSol.getProveedorCedente().getNombreCorto());
                sbAviso.append(", Nir: ").append(cesSol.getCdgNir());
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
     * Indica si una lista contiene una CesionSolicitadaNg sin usar los métos Equals de Object.
     * @param pList Lista de objetos CesionSolicitadaNg
     * @param pCesSol CesionSolicitadaNg a comparar
     * @return True si la CesionSolicitadaNg esta en la lista
     * @throws Exception en caso de error
     */
    private boolean arrayContains(List<CesionSolicitadaNg> pList, CesionSolicitadaNg pCesSol) throws Exception {

        // Cuando se guardan los cambios las CesionSolicitadaNg tienen otra instancia diferente dada
        // por JPA y, por lo tanto, no se pueden comparar con las almacenadas en la lista interna. Es necesario
        // comparar por los campos clave para saber si nos estamos refiriendo a la misma.

        for (CesionSolicitadaNg cs : pList) {
            if (cs.getIdNir().equals(pCesSol.getIdNir())
                    && cs.getSna().equals(pCesSol.getSna())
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
            ArrayList<CesionSolicitadaNg> cesSolEliminar = new ArrayList<CesionSolicitadaNg>();
            for (CesionSolicitadaNg cesSol : solicitud.getCesionesSolicitadas()) {
                // Ignoramos las cesiones que ya se hayan ejecutado
                if (cesSol.getEstado().getCodigo().equals(EstadoCesionSolicitada.PENDIENTE)) {
                    if ((!arrayContains(listaCesiones, cesSol))) {
                        // No podemos eliminar una cesión solicitada de la lista mientras estamos
                        // recorriendo la misma lista (ConcurrentModificationException).
                        // Por lo tanto la añadimos a otra lista para eliminarla al salir del bucle.
                        cesSolEliminar.add(cesSol);
                    }
                }
            }

            // Eliminamos de la solicitud las CesionSolicitadas que se han eliminado de la tabla de cesiones.
            for (CesionSolicitadaNg cesSol : cesSolEliminar) {
                solicitud.removeCesionSolicitada(cesSol);
            }

            // Agregamos las cesiones que se han añadido
            for (CesionSolicitadaNg cesSol : listaCesiones) {
                if (!arrayContains(solicitud.getCesionesSolicitadas(), cesSol)) {
                    
                	cesSol.setUsarIdoCesionario("S");
                    cesSol.setUsarConvenioConcesionario("N");
                    cesSol.setConvenioCesionario(null);
                    
                    //Esta parte es para que guarde la zona al registro de la serie
                	Region zona = new Region();
                	try {
                            zona.setIdRegion(new BigDecimal(String.valueOf(cesSol.getCdgNir()).substring(0, 1)));
                            cesSol.setRegion(zona);
                	} catch (Exception e) {
                            LOGGER.error("No pudo convertir el nir a zona al momento de guardar la serie en la pestaña de liberacion del modulo de liberacion");
                            LOGGER.error("Metodo: guardarCambios, Clase: LiberacionesNgTab");
                	}
                    // Agregamos la CesionSolicitadaNg a la Solicitud
                    solicitud.addCesionSolicitada(cesSol);
                }
            }

            // Guardamos los cambios y generamos los nuevos registros
            solicitud = ngService.saveSolicitudCesion(solicitud);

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
        return salvarHabilitado;
    }

    /**
     * Habilita o deshabilita el botón de 'Guardar Cambios'.
     * @param salvarHabilitado True para habilitar el botón
     */
    public void setSalvarHabilitado(boolean salvarHabilitado) {
        this.salvarHabilitado = salvarHabilitado;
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
    public List<CesionSolicitadaNg> getListaCesiones() {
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
     * @return CesionSolicitadaNg
     */
    public CesionSolicitadaNg getCesSolSeleccionada() {
        return cesSolSeleccionada;
    }

    /**
     * Cesion Solicitada seleccionada de la tabla de Cesiones.
     * @param cesSolSeleccionada CesionSolicitadaNg
     */
    public void setCesSolSeleccionada(CesionSolicitadaNg cesSolSeleccionada) {
        this.cesSolSeleccionada = cesSolSeleccionada;
    }

    /**
     * Información de la solicitud de cesión.
     * @return SolicitudCesionNg
     */
    public SolicitudCesionNg getSolicitud() {
        return solicitud;
    }

    /**
     * @return the registroPorPagina
     */
    public int getRegistroPorPagina() {
        return registroPorPagina;
    }

    /**
     * @param registroPorPagina the registroPorPagina to set
     */
    public void setRegistroPorPagina(int registroPorPagina) {
        this.registroPorPagina = registroPorPagina;
    }

	/**
	 * @return the listaCesionesSeleccionadas
	 */
	public List<CesionSolicitadaNg> getListaCesionesSeleccionadas() {
		return listaCesionesSeleccionadas;
	}

	/**
	 * @param listaCesionesSeleccionadas the listaCesionesSeleccionadas to set
	 */
	public void setListaCesionesSeleccionadas(List<CesionSolicitadaNg> listaCesionesSeleccionadas) {
		this.listaCesionesSeleccionadas = listaCesionesSeleccionadas;
	}

	/**
	 * @return the sortByResumen
	 */
	public List<SortMeta> getSortByResumen() {
		return sortByResumen;
	}

	/**
	 * @param sortByResumen the sortByResumen to set
	 */
	public void setSortByResumen(List<SortMeta> sortByResumen) {
		this.sortByResumen = sortByResumen;
	}

}
