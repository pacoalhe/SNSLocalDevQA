package mx.ift.sns.web.backend.ng.redistribucion;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.faces.component.UIComponent;
import javax.faces.component.UIViewRoot;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.component.api.UIColumn;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.ToggleSelectEvent;
import org.primefaces.event.UnselectEvent;
import org.primefaces.model.SortMeta;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaRangos;
import mx.ift.sns.modelo.ng.RangoSerie;
import mx.ift.sns.modelo.ng.RedistribucionSolicitadaNg;
import mx.ift.sns.modelo.ng.SolicitudRedistribucionNg;
import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.pst.TipoModalidad;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.pst.TipoRedModalidad;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.series.IRangoSerie;
import mx.ift.sns.modelo.series.Nir;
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
import mx.ift.sns.web.backend.lazymodels.RangoSerieNgLazyModel;
import mx.ift.sns.web.backend.lazymodels.multiseleccion.MultiSelectionOnLazyModelManager;
import mx.ift.sns.web.backend.util.PaginatorUtil;

/**
 * Clase de respaldo para el Tab/Pestaña de 'Redistribución'.
 */
public class RedistribucionNgTab extends TabWizard {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(RedistribucionNgTab.class);

    /** Serialización. */
    private static final long serialVersionUID = -4911242680192952596L;

    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_Redistribuciones";

    /** Servicio del Bean. */
    private INumeracionGeograficaService ngService;

    /** Campo solicitud redistribucion. */
    private SolicitudRedistribucionNg solicitud;

    /** Identificador de código de región. */
    private String nir;

    /** Identificador de código de zona. */
    private String zona;

    /** Identificador de código de noInicial. */
    private String noInicial;

    /** Identificador de código de noFinal. */
    private String noFinal;

    /** Identificador de numeración. */
    private String sna;

    /** Filtros para búsqueda de Series y rangos. */
    private FiltroBusquedaRangos filtros = null;

    /** Rango seleccionado en la búsqueda de Series. */
    private RangoSerie rangoSeleccionado;

    /** Modelo de datos para Lazy Loading en las tablas. */
    private RangoSerieNgLazyModel rangoSerieModel = null;

    /** Habilita o deshabilita el botón de 'Guardar Cambios'. */
    private boolean salvarHabilitado = false;

    /** Indica si el panel de fraccionamiento está habilitado o no. */
    private boolean fraccionarHabilitado = true;

    /** Indica si se desea fraccionar el rango o serie seleccionado. */
    private boolean usarFraccionamiento = false;

    /** Indica la cantidad de rango que se ha de fraccionar a partir del número inicial. */
    private String cantidad = "1";

    /** Indica el primer número de la serie o rango a fraccionar. */
    private String numInicial = "";

    /** Indica el último numero reservado para la serie o rango fraccionado. */
    private int numFinal = 0;

    /** Lista de fracciones sobre una serie o rangos resultado de las fracciones indicadas. */
    private List<RangoSerie> listaRangoFraccionados;

    /** Lista de fracciones sobre una serie o rangos a fraccionar. */
    private List<IRangoSerie> listaRangosAFraccionar;

    /** Rango a fraccionar. */
    private RangoSerie rangoAFraccionar;

    /** Fracción de rango en la tabla de Fracciones. */
    private RangoSerie rangoFraccionado;

    /** Lista que contiene los posibles tipo de red con su modalidad. */
    private List<TipoRedModalidad> listaTiposRedModalidad;

    /** Tipo de red y de modalidad seleccionada **/
    private TipoRedModalidad tipoRedModalidadSeleccionada;

    /** Tipo de red y de modalidad seleccionada **/
    private TipoRedModalidad tipoRedModalidadSeleccionadaEdit;

    /** Tipo de Red seleccionada para la búsqueda. */
    private TipoRed tipoRedSeleccionada;

    /** Tipo de Modalidad seleccionada para la búsqueda. */
    private TipoModalidad tipoModalidadSeleccionada;

    /** Lista de Fracciones por Rango. */
    private HashMap<String, List<IRangoSerie>> fraccionesByRango;

    /** Lista de Redistribuciones Solicitadas. */
    private List<RedistribucionSolicitadaNg> listaRedistSol;

    /** Redistribución Solicitada Seleccionada. */
    private RedistribucionSolicitadaNg redistSol;

    /** Lista de fracciones sobre una serie o rangos a fraccionar. */
    private List<IRangoSerie> listaRangosEstadoActual;

    /** Indica si estamos actualizando los campos al editar la solicitud. */
    private boolean actualizandoCampos = false;

    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;

    /** Gestor de Selección Múltiple sobre la tabla Lazy. */
    private MultiSelectionOnLazyModelManager<RangoSerie> multiSelectionManager;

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
    public RedistribucionNgTab() {
    }

    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Generales'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pNgService Servicio de Numeración Geográfica
     */
    public RedistribucionNgTab(Wizard pWizard, INumeracionGeograficaService pNgService) {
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
        UIComponent column11 = viewRoot2.findComponent("FORM_SolicitudRedistribucion:TAB_Datos:TBL_EstadoActual:columnaResumenActualZona");
        SortMeta sort11 = new SortMeta();
        sort11.setSortBy((UIColumn)column11);
        sort11.setSortField("rango.zona");
        sort11.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActual.add(sort11);

        UIComponent column22 = viewRoot2.findComponent("FORM_SolicitudRedistribucion:TAB_Datos:TBL_EstadoActual:columnaResumenActualNir");
        SortMeta sort22 = new SortMeta();
        sort22.setSortBy((UIColumn)column22);
        sort22.setSortField("rango.serie.nir.codigo");
        sort22.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActual.add(sort22);

        UIComponent column33 = viewRoot2.findComponent("FORM_SolicitudRedistribucion:TAB_Datos:TBL_EstadoActual:columnaResumenActualSna");
        SortMeta sort33 = new SortMeta();
        sort33.setSortBy((UIColumn)column33);
        sort33.setSortField("rango.id.sna");
        sort33.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActual.add(sort33);

        UIComponent column44 = viewRoot2.findComponent("FORM_SolicitudRedistribucion:TAB_Datos:TBL_EstadoActual:columnaResumenActualNumInicio");
        SortMeta sort44 = new SortMeta();
        sort44.setSortBy((UIColumn)column44);
        sort44.setSortField("rango.numInicio");
        sort44.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActual.add(sort44);

        

        //Funcionalidad para ordenar la tabla de resumen estado actualizado
        sortByResumenActualizado = new ArrayList<>();

        UIViewRoot viewRoot =  FacesContext.getCurrentInstance().getViewRoot();
        UIComponent column = viewRoot.findComponent("FORM_SolicitudRedistribucion:TAB_Datos:TBL_Redistribuciones:columnaResumenZona");
        SortMeta sort = new SortMeta();
        sort.setSortBy((UIColumn)column);
        sort.setSortField("redist.idRegion.idRegion");
        sort.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActualizado.add(sort);

        UIComponent column2 = viewRoot.findComponent("FORM_SolicitudRedistribucion:TAB_Datos:TBL_Redistribuciones:columnaResumenNir");
        SortMeta sort2 = new SortMeta();
        sort2.setSortBy((UIColumn)column2);
        sort2.setSortField("redist.cdgNir");
        sort2.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActualizado.add(sort2);
        
        UIComponent column3 = viewRoot.findComponent("FORM_SolicitudRedistribucion:TAB_Datos:TBL_Redistribuciones:columnaResumenSna");
        SortMeta sort3 = new SortMeta();
        sort3.setSortBy((UIColumn)column3);
        sort3.setSortField("redist.sna");
        sort3.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActualizado.add(sort3);

        UIComponent column4 = viewRoot.findComponent("FORM_SolicitudRedistribucion:TAB_Datos:TBL_Redistribuciones:columnaResumenNumInicio");
        SortMeta sort4 = new SortMeta();
        sort4.setSortBy((UIColumn)column4);
        sort4.setSortField("redist.numInicio");
        sort4.setSortOrder(SortOrder.ASCENDING);
        sortByResumenActualizado.add(sort4);
    }

    @Override
    public void cargaValoresIniciales() {
        try {
            // Inicializaciones
            multiSelectionManager = new MultiSelectionOnLazyModelManager<RangoSerie>();
            listaTiposRedModalidad = ngService.findAllTipoRedModalidad();

            // Fecha de Implementación
            fechaImplementacion = new Date();
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;

            fraccionesByRango = new HashMap<>(1);
            listaRangoFraccionados = new ArrayList<>();
            listaRangosAFraccionar = new ArrayList<>();
            listaRangosEstadoActual = new ArrayList<>();
            listaRedistSol = new ArrayList<>();

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0004));
        }
    }

    @Override
    public void resetTab() {
        if (this.isIniciado()) {
            usarFraccionamiento = false;
            cantidad = "1";
            numInicial = "";
            numFinal = 0;
            noInicial = null;
            noFinal = null;
            listaRangoFraccionados.clear();
            listaRangosAFraccionar.clear();
            listaRangosEstadoActual.clear();
            listaRedistSol.clear();
            fraccionesByRango.clear();
            rangoAFraccionar = null;
            multiSelectionManager.clear();
            this.limpiarBusqueda();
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

    /** Método invocado al pulsar el botón 'buscar' sobre el buscador de Series. */
    public void realizarBusqueda() {
        try {
            // Cargamos el modelo y filtros bajo petición
            if (rangoSerieModel == null) {
                // Filtros de búsqueda. Se asocia con el modelo de datos.
                filtros = new FiltroBusquedaRangos();

                // Asociamos la clase que contendrá los filtros en cada búsqueda
                rangoSerieModel = new RangoSerieNgLazyModel();
                rangoSerieModel.setFiltros(filtros);
                rangoSerieModel.setService(ngService);
                rangoSerieModel.setMultiSelectionManager(multiSelectionManager);
            }

            // Reiniciamos los filtros
            filtros.clear();
            rangoSerieModel.clear();

            filtros.setResultadosPagina(registroPorPagina);

            if (!StringUtils.isEmpty(sna)) {
                filtros.setIdSna(new BigDecimal(sna));
            }

            if (!StringUtils.isEmpty(zona)) {
                Region regio = ngService.getRegionByIdRegion(new BigDecimal(zona));
                if (regio == null) {
                    StringBuilder sbNir = new StringBuilder();
                    sbNir.append("El código de ZONA introducido (").append(zona.toString());
                    sbNir.append(") no es válido.");
                    MensajesBean.addErrorMsg(MSG_ID, sbNir.toString(), "");

                    // Ponemos un valor de NIR inexistente para que no muestre resultados en la búsqueda.
                    zona = null;
                    filtros.setIdZona(new BigDecimal(-1));
                } else {
                    filtros.setIdZona(regio.getIdRegion());
                }

            }

            if (!StringUtils.isEmpty(noInicial)) {
                filtros.setNumInicio(noInicial);
            }

            if (!StringUtils.isEmpty(noFinal)) {
                filtros.setNumFinal(noFinal);
            }

            // Info del tipomodalidad
            if (tipoRedModalidadSeleccionada != null) {
                filtros.setTipoModalidad(getTipoModalidadSeleccionada('f'));
                filtros.setTipoRed(getTipoRedSeleccionada('f'));
            }

            filtros.setAsignatario(solicitud.getProveedorSolicitante());

            // Las búsquedas se hacen por el ID, no por el código.
            if (!StringUtils.isEmpty(nir)) {
                Nir n = ngService.getNirByCodigo(Integer.parseInt(nir));
                if (n == null) {
                    StringBuilder sbNir = new StringBuilder();
                    sbNir.append("El código de NIR introducido (").append(nir.toString());
                    sbNir.append(") no es válido.");
                    MensajesBean.addErrorMsg(MSG_ID, sbNir.toString(), "");

                    // Ponemos un valor de NIR inexistente para que no muestre resultados en la búsqueda.
                    nir = null;
                    filtros.setIdNir(new BigDecimal(-1));
                } else {
                    filtros.setIdNir(n.getId());
                }
            }

            PaginatorUtil.resetPaginacion("FORM_SolicitudRedistribucion:TAB_Datos:TBL_Series",
                    filtros.getResultadosPagina());

            // Limpiamos la selección previa
            multiSelectionManager.clear();

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al pulsar el botón 'limpiar' sobre el buscador de solicitudes. */
    public void limpiarBusqueda() {
        nir = null;
        zona = null;
        sna = null;
        noInicial = null;
        noFinal = null;
        rangoSerieModel = null;
        multiSelectionManager.clear();
        rangoSeleccionado = null;
        this.limpiarEdicionSerie();
        this.limpiarFechaImplementacion();
        this.habilitarFraccionamiento();
    }

    @Override
    public void actualizaCampos() {
        try {
            // Limpiamos los datos de búsqueda por si se ha retrocedido
            // desde la página de redistribución y se vuelve a ella.
            this.limpiarBusqueda();

            // La solicitud del Wizard ha cambiado de instancia desde que se generó en
            // el constructor. Es necesario actualizar la referecnia en el tab.
            solicitud = (SolicitudRedistribucionNg) getWizard().getSolicitud();

            this.inicializarFechaImplementacion();

            // Si la solicitud no está cancelada sigue siendo editable.
            if (!solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {
                // Estamos en modo actualización. Evita algunas validaciones.
                actualizandoCampos = true;

                // Actualizamos las tablas de fracciones y resúmenes
                listaRedistSol.clear();
                listaRangosEstadoActual.clear();
                listaRangosAFraccionar.clear();
                listaRangoFraccionados.clear();
                fraccionesByRango.clear();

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
                        if (redSol.getEstado().getCodigo().equals(EstadoRedistribucionSolicitada.PENDIENTE)) {
                            if (existeRango) {
                                // Añadimos el rango a la lista de rangos fraccionados
                                if (!RangosSeriesUtil.arrayContains(listaRangosAFraccionar, rangoOriginal)) {
                                    listaRangosAFraccionar.add(rangoOriginal);
                                }
                                // Agregamos las fracciones a la tabla de fracciones.
                                this.rangoAFraccionar = rangoOriginal;
                                this.numInicial = redSol.getNumInicio();
                                this.numFinal = redSol.getNumFinalAsInt();
                                this.aplicarFraccionamiento();
                            }
                        }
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
                usarFraccionamiento = (!listaRangosAFraccionar.isEmpty());
                this.rangoAFraccionar = null;
                this.numInicial = "0";
                this.numFinal = 0;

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
        } finally {
            actualizandoCampos = false;
        }
    }

    public void aplicarCambiosModalidad() {

    	if (listaRedistSol.isEmpty()) {
            MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("redistribucion.errores.almenosUna"), "");
            return;
        }

    	boolean resultado = (this.guardarCambios() && this.aplicarRedistribuciones());

    	if (resultado) {

        	//Volvemos a realizar la busqueda para que los registros antes seleccionados ya no aparezcan ya que fueron redistribuidos
        	// y se vean los registros anteriores
        	realizarBusqueda();

        	//En caso de que hubo fraccionamientos lo reiniciamos
        	if (usarFraccionamiento) {
            	usarFraccionamiento = false;
            	this.seleccionUsarFraccionamiento();
            	listaRangosAFraccionar.clear();
                listaRangoFraccionados.clear();
        	}

        	//Mandamos mensaje de éxito
            StringBuffer sBuf = new StringBuffer();
            sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.redistribucion")).append(" ");
            sBuf.append(solicitud.getId());
            MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");

        } else {
        	MensajesBean.addErrorMsg(MSG_ID, "Error al intentar liberar la o las series favor de intentar de nuevo.", "");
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

    /**
     * Método invocado al seleccionar todas las filas de la tabla mediante el checkbox de cabecera.
     * @param event ToggleSelectEvent
     */
    public void seleccionPagina(ToggleSelectEvent event) {
        try {
            // Actualizamos la selección múltiple en paginación
            int pagina = ((DataTable) event.getSource()).getPage();
            multiSelectionManager.toggleSelecction(pagina, event.isSelected());

            this.habilitarFraccionamiento();

            if (event.isSelected()) {
                rangoSeleccionado = multiSelectionManager.getLastRegisterSelected();
            } else {
                rangoSeleccionado = null;
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Método invocado al seleccionar una fila de la tabla de Rangos.
     * @param event SelectEvent
     */
    public void seleccionRango(SelectEvent event) {
        try {
            // Actualizamos la selección múltiple en paginación
            rangoSeleccionado = (RangoSerie) event.getObject();
            int pagina = ((DataTable) event.getSource()).getPage();
            multiSelectionManager.updateSelection(rangoSeleccionado, pagina, true);

            this.habilitarFraccionamiento();
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Método invocado al deseleccionar una fila de la tabla de Rangos.
     * @param event SelectEvent
     */
    public void deSeleccionRango(UnselectEvent event) {
        try {
            // Actualizamos la selección múltiple en paginación
            rangoSeleccionado = (RangoSerie) event.getObject();
            int pagina = ((DataTable) event.getSource()).getPage();
            multiSelectionManager.updateSelection(rangoSeleccionado, pagina, false);

            if (tipoRedModalidadSeleccionadaEdit != null) {
                tipoRedModalidadSeleccionadaEdit = null;
            }

            this.habilitarFraccionamiento();

            // Devuelve el último registro seleccionado o null
            rangoSeleccionado = multiSelectionManager.getLastRegisterSelected();
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al cambiar el checkbox de 'Fraccionar'. */
    public void seleccionUsarFraccionamiento() {
        cantidad = "1";
        numInicial = "0";
        numFinal = 0;
    }


    /** Método invocado al modificar los campos de texto 'Cantidad' y 'Num.Incial'. */
    public void calcularFinalRango() {
        try {
            // Los validadores de TXT_Cantidad y TXT_NumInicial en Client-Side nos aseguran valores correctos.
            int cantidad = (Integer.valueOf(this.cantidad));
            int inicio = (Integer.valueOf(numInicial));
            numFinal = (cantidad + inicio) - 1; // Restamos siempre 1 por que el cero cuenta
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            cantidad = "1";
            numFinal = 0;
        }
    }

    /** Método encargado de generar la redistribucion. */
    public void agregarRedistribucion() {

        try {
        	
        	if (multiSelectionManager.getRegistrosSeleccionados() == null || multiSelectionManager.getRegistrosSeleccionados().isEmpty()) {
        		MensajesBean.addErrorMsg(MSG_ID,"Es necesario seleccionar al menos una numeración", "");
        		return;
        	}

            // Primero comprobamos que se hayan seleccionado cambios para redistribuir.
            if (tipoRedModalidadSeleccionadaEdit == null) {
            	MensajesBean.addErrorMsg(MSG_ID,
                        "Es necesario seleccionar un valor de tipo modalidad para redistribuir.", "");
            	return;
            }

            if (rangoSeleccionado.getTipoRed() != null
                    && rangoSeleccionado.getTipoRed().getCdg().equalsIgnoreCase("f")) {
                // es fijo no va tener tipo de modalidad
                if (getTipoRedSeleccionada('e').equals(rangoSeleccionado.getTipoRed())) {
                	 MensajesBean.addErrorMsg(MSG_ID,
                             "Es necesario seleccionar un tipo de modalidad diferente al del rango para redistribuir.", "");
                	 return;
                }

            } else if (rangoSeleccionado.getTipoModalidad() != null
                    && rangoSeleccionado.getTipoModalidad().equals(getTipoModalidadSeleccionada('e'))) {
                // es movil tiene tipo de modalidad
            	 MensajesBean.addErrorMsg(MSG_ID,
                         "Es necesario seleccionar un tipo de modalidad diferente al del rango para redistribuir.", "");
            	 return;
            }

            // Redistribuimos
            if (usarFraccionamiento) {
                if (RangosSeriesUtil.arrayContains(listaRangosEstadoActual, rangoAFraccionar)) {
                    MensajesBean.addErrorMsg(MSG_ID, "El rango ya está agregado para su redistribución.",
                            "");
                } else {
                    // Validamos si la población seleccionada pertenece al rango
                    List<RangoSerie> listaSimple = new ArrayList<RangoSerie>(1);
                    listaSimple.add(rangoAFraccionar);
                    // if (validaCambioPoblacion(listaSimple)) {
                    this.redistribuirFracciones();
                    this.seleccionUsarFraccionamiento();
                    this.limpiarEdicion();
                    // }
                }
            } else {
                // Validamos que no estemos agregando rangos ya incluídos en el resumen o en estado no
                // válido.
                boolean validacionOk = this
                        .validaRangosSinFraccion(multiSelectionManager.getRegistrosSeleccionados());
                if (validacionOk) {
                    // Si todo va bien, agregamos el rango a las redistribuciones y limpiamos los campos.
                    this.redistribuirRangos();
                    this.limpiarEdicion();
                }
            }

            // Habilitamos/Deshabilitamos el botón de guardado.
            salvarHabilitado = (!listaRedistSol.isEmpty());
            this.inicializarFechaImplementacion();

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Limpia los datos de edición. */
    private void limpiarEdicion() {
        rangoSeleccionado = null;
        multiSelectionManager.clear();
        usarFraccionamiento = false;
        this.limpiarEdicionSerie();
        this.limpiarFechaImplementacion();
        this.habilitarFraccionamiento();
    }

    /** 
     * Método para limpiar los componentes que cambian la modalidad 
     * @author Jesus Baldemar Estrada Lopez 
     */
    private void limpiarEdicionSerie() {
        tipoRedSeleccionada = null;
        tipoModalidadSeleccionada = null;
        tipoRedModalidadSeleccionada = null;
        tipoRedModalidadSeleccionadaEdit = null;
    }

    /**
     * Crea las Redistribuciones solicitadas en función de los rangos seleccionados.
     * @throws Exception en caso de error
     */
    private void redistribuirRangos() throws Exception {
        // Creamos los objetos RedistribucionSolicitadaNg
        for (RangoSerie rango : multiSelectionManager.getRegistrosSeleccionados()) {
            listaRedistSol.add(this.getRedistSolicitadaFromRango(rango));
            listaRangosEstadoActual.add(rango);
        }
    }

    /**
     * Crea las Redistribuciones solicitadas en función de las fracciones seleccionados.
     * @throws Exception en caso de error
     */
    private void redistribuirFracciones() throws Exception {
        // Agregamos una cesión solicitada por fracción
        for (RangoSerie fraccion : listaRangoFraccionados) {
            // Ignoramos los huecos temporales y agregamos las peticiones fracción
            if (fraccion.getEstadoRango().getCodigo().equals(EstadoRango.AFECTADO)) {
                // Estado Actual del Rango
                RangoSerie rangoOriginal = (RangoSerie) RangosSeriesUtil.getRangoInicial(fraccion,
                        listaRangosAFraccionar);
                if (!listaRangosEstadoActual.contains(rangoOriginal)) {
                    listaRangosEstadoActual.add(rangoOriginal);
                }
                // Redistribución Solicitada
                RedistribucionSolicitadaNg redistSol = this.getRedistSolicitadaFromRango(rangoOriginal);
                redistSol.setNumInicio(fraccion.getNumInicio());
                redistSol.setNumFinal(fraccion.getNumFinal());
                listaRedistSol.add(redistSol);
            }
        }
    }

    /**
     * Método que valida los rangos propuestos para agregar a redistribución sin fraccionar.
     * @param pContenedorRangos Lista de Rangos a validar
     * @return boolean 'True' si se cumple la regla
     * @throws Exception en caso de error
     */
    private boolean validaRangosSinFraccion(List<RangoSerie> pContenedorRangos) throws Exception {
        if (pContenedorRangos.isEmpty()) {
            MensajesBean.addErrorMsg(MSG_ID, "Es necesario seleccionar al menos una serie para redistribuir.", "");
            return false;
        }

        List<RangoSerie> rangosDuplicados = new ArrayList<RangoSerie>();
        List<RangoSerie> rangosNoAsignados = new ArrayList<RangoSerie>();
        for (RangoSerie rango : pContenedorRangos) {
            if (RangosSeriesUtil.arrayContains(listaRangosEstadoActual, rango)) {
                rangosDuplicados.add(rango);
            }
            if (!rango.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
                rangosNoAsignados.add(rango);
            }
        }

        // Rangos que ya se han agregado a redistribuir.
        if (!rangosDuplicados.isEmpty()) {
            StringBuffer sbAvisos = new StringBuffer();
            sbAvisos.append("Los siguientes rangos ya están agregados para redistribuir:<br>");
            for (RangoSerie rango : rangosDuplicados) {
                sbAvisos.append("Nir: ").append(rango.getSerie().getNir().getCodigo());
                sbAvisos.append(", Serie: ").append(rango.getId().getSna());
                sbAvisos.append(", Inicio: ").append(rango.getNumInicio()).append("<br>");
            }
            MensajesBean.addErrorMsg(MSG_ID, sbAvisos.toString(), "");
        }

        // Rangos con estado diferente a "Asignado"
        if (!rangosNoAsignados.isEmpty()) {
            StringBuffer sbAvisos = new StringBuffer();
            sbAvisos.append("Los siguientes rangos no están disponibles:<br>");
            for (RangoSerie rango : rangosNoAsignados) {
                sbAvisos.append("Nir: ").append(rango.getSerie().getNir().getCodigo());
                sbAvisos.append(", Serie: ").append(rango.getId().getSna());
                sbAvisos.append(", Inicio: ").append(rango.getNumInicio());
                sbAvisos.append(", Estado: ").append(rango.getEstadoRango().getDescripcion()).append("<br>");
            }
            MensajesBean.addErrorMsg(MSG_ID, sbAvisos.toString(), "");
        }

        return (rangosDuplicados.isEmpty() && rangosNoAsignados.isEmpty());
    }

    /**
     * Método invocado al seleccionar un rango a fraccionar en la tabla de rangos para fraccionar.
     * @param event SelectEvent
     */
    public void seleccionRangoAFraccionar(SelectEvent event) {
        try {
            if (rangoAFraccionar != null) {
                String key = rangoAFraccionar.getIdentificadorRango();
                if (!fraccionesByRango.containsKey(key)) {
                    fraccionesByRango.put(key, new ArrayList<IRangoSerie>(1));
                }
                listaRangoFraccionados = ajustarFraccionesRango(rangoAFraccionar);
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Es necesario seleccionar un rango.", "");
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Agrega un rango para su fraccionamiento. */
    public void agregarFraccionamiento() {
        try {
            if (rangoSeleccionado != null) {
                // Solo es posible ceder Rangos asignados
                if (rangoSeleccionado.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)) {
                    // El rango no se reserva hasta que no se añadan cesiones sobre él.
                    listaRangosAFraccionar.add(rangoSeleccionado);

                    // Seleccionamos la fila recién añadida a la tabla.
                    rangoAFraccionar = rangoSeleccionado;
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, "El rango no esta disponible, estado: "
                            + rangoSeleccionado.getEstadoRango().getDescripcion(), "");
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Es necesario seleccionar un rango.", "");
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al pulsar sobre el botón 'Eliminar' en la tabla de Rangos a fraccionar. */
    public void eliminarRangoAFraccionar() {
        try {
            if (rangoAFraccionar != null) {
                if (listaRangosAFraccionar.contains(rangoAFraccionar)) {
                    // Eliminamos el rango de la tabla
                    listaRangosAFraccionar.remove(rangoAFraccionar);

                    // Eliminamos las fracciones asociadas al rango
                    String key = rangoAFraccionar.getIdentificadorRango();
                    if (fraccionesByRango.containsKey(key)) {
                        fraccionesByRango.get(key).clear();
                    }
                    listaRangoFraccionados = new ArrayList<RangoSerie>(1);
                    rangoAFraccionar = null;
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID, "Seleccione un rango para eliminar", "");
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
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
     * Organiza las fracciones hechas sobre un rango.
     * @param pRango Rango original fraccionado
     * @return Lista de fracciones sobre el rango original
     * @throws Exception en caso de error.
     */
    private List<RangoSerie> ajustarFraccionesRango(RangoSerie pRango) throws Exception {

        // Lista de fracciones sobre un mismo rango
        List<IRangoSerie> fraccionesSerie = fraccionesByRango.get(pRango.getIdentificadorRango());

        // Estatus Asignado para los rangos Ficticios
        EstadoRango statusAsignado = ngService.getEstadoRangoByCodigo(EstadoRango.ASIGNADO);

        if (!fraccionesSerie.isEmpty()) {
            List<IRangoSerie> fraccionesIRango = RangosSeriesUtil.getFracciones(
                    fraccionesSerie, pRango, statusAsignado);

            List<RangoSerie> fracciones = RangosSeriesUtil.castListaRangoSerieNG(fraccionesIRango);

            // Añadimos id's ficticios para poder hacer selección en las tablas
            int counter = 0;
            for (RangoSerie rango : fracciones) {
                rango.getId().setId(new BigDecimal(counter));
                counter++;
            }
            return fracciones;
        } else {
            return new ArrayList<RangoSerie>();
        }
    }

    /** Método invocado al pulsar el botón 'Fraccionar'. */
    public void aplicarFraccionamiento() {

        try {

            if (rangoAFraccionar == null) {
               MensajesBean.addErrorMsg(MSG_ID, "Seleccione un rango para fraccionar", "");
               return;
            }

            if (numFinal == 0) {
            	MensajesBean.addErrorMsg(MSG_ID, "Introduzca la numeración a fraccionar", "");
            	return;
            }
            	
            RangoSerie fraccion = new RangoSerie();
            fraccion.setNumInicio(StringUtils.leftPad(String.valueOf(numInicial), 4, '0'));
            fraccion.setNumFinal(StringUtils.leftPad(String.valueOf(numFinal), 4, '0'));
            fraccion.setSerie(rangoAFraccionar.getSerie());
            fraccion.setId(rangoAFraccionar.getId());

            // Comprobamos que la numeración esté dentro del rango
            if ((Integer.valueOf(numInicial).intValue() >= rangoAFraccionar.getNumInicioAsInt())
                    && (numFinal <= rangoAFraccionar.getNumFinalAsInt())) {

                // Comprobamos que no se intente hacer una fracción con toda la franja del rango
                if ((Integer.valueOf(numInicial).intValue() == rangoAFraccionar.getNumInicioAsInt())
                        && (numFinal == rangoAFraccionar.getNumFinalAsInt())) {
                    MensajesBean.addErrorMsg(MSG_ID, "No se puede realizar una fracción de "
                            + "la totalidad del rango.", "");

                } else {
                    // Comprobamos que la franja no este ocupada ya por otra fracción del mismo rango
                    if (RangosSeriesUtil.fraccionRangoOcupado(fraccion, fraccionesByRango)) {
                        MensajesBean.addErrorMsg(MSG_ID, "La numeración a ceder"
                                + " ya existe en otra fracción.", "");
                    } else {

                        // Si estamos actualizando campos no es necesario volver a cargar la fracción.
                        RangoSerie rangoActualizado = null;
                        if (!actualizandoCampos) {
                            // Volvemos a comprobar el estado del rango ya que no se modifica hasta que
                            // no se agrega un fraccionamiento y mientras tanto ha podido ser reservado
                            // por otro agente.
                            rangoActualizado = ngService.getRangoSerie(
                                    rangoAFraccionar.getId().getIdNir(),
                                    rangoAFraccionar.getId().getSna(),
                                    rangoAFraccionar.getNumInicio(),
                                    rangoAFraccionar.getAsignatario());
                        } else {
                            // Si estamos actualizando campos el Rango ya está actualizado.
                            rangoActualizado = rangoAFraccionar;
                        }

                        // Si estamos actualizando campos los rangos sí estarán reservados, pero se trata
                        // solo de volver a pintarlos en la tabla. Si no, se trata de un fraccionamiento
                        // nuevo que hay que validar.
                        if (rangoActualizado.getEstadoRango().getCodigo().equals(EstadoRango.ASIGNADO)
                                || actualizandoCampos) {

                            // Clonamos el rango original para mantener los mismos valores.
                            fraccion = (RangoSerie) rangoAFraccionar.clone();

                            // Usamos el mismo id para que nos dé la misma Key en la hashmap de fracciones.
                            fraccion.getId().setId(rangoAFraccionar.getId().getId());

                            // Al clonar hemos vuelto a los valores inicial y final del origianl, los rehacemos.
                            fraccion.setNumInicio(StringUtils.leftPad(String.valueOf(numInicial), 4, '0'));
                            fraccion.setNumFinal(StringUtils.leftPad(String.valueOf(numFinal), 4, '0'));
                            fraccion.setEstadoRango(ngService.getEstadoRangoByCodigo(EstadoRango.AFECTADO));
                            fraccion.setSolicitud(rangoAFraccionar.getSolicitud());

                            // Agregamos la fracción por su serie
                            String key = fraccion.getIdentificadorRango();
                            if (!fraccionesByRango.containsKey(key)) {
                                fraccionesByRango.put(key, new ArrayList<IRangoSerie>(1));
                            }
                            fraccionesByRango.get(key).add(fraccion);

                            // Organizamos las fracciones de la tabla.
                            listaRangoFraccionados = ajustarFraccionesRango(rangoAFraccionar);
                        } else {
                            MensajesBean.addErrorMsg(MSG_ID, "El rango no esta disponible, estado: "
                                    + rangoActualizado.getEstadoRango().getDescripcion(), "");
                        }
                    }
                }
            } else {
                MensajesBean.addErrorMsg(MSG_ID,
                        "La numeración introducida no corresponde a la franja del rango.", "");
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Habilita/Deshabilita el fraccionamiento en función de la selcción de series. */
    private void habilitarFraccionamiento() {
        fraccionarHabilitado = (multiSelectionManager.size() == 1);
    }

    /**
     * Crea una Redistribución Solicitada con la información del Rango y los campos editados.
     * @param pRango Información del Rango
     * @param pInfoEdicion Información de la Redistribución
     * @return RedistribucionSolicitadaNg
     */
    private RedistribucionSolicitadaNg getRedistSolicitadaFromRango(RangoSerie pRango) {

    	RedistribucionSolicitadaNg redistSol = new RedistribucionSolicitadaNg();
        redistSol.setProveedorSolicitante(solicitud.getProveedorSolicitante());
        redistSol.setSolicitudRedistribucion(solicitud);
        redistSol.setNumFinal(pRango.getNumFinal());
        redistSol.setNumInicio(pRango.getNumInicio());
        redistSol.setIdNir(pRango.getId().getIdNir());
        redistSol.setCdgNir(pRango.getSerie().getNir().getCodigo());
        redistSol.setSna(pRango.getId().getSna());
        redistSol.setIdSerieInicial(pRango.getId().getSna());
        redistSol.setIdAbn(pRango.getSerie().getNir().getAbn().getCodigoAbn());
        redistSol.setIdaPnn(pRango.getIdaPnn());
        redistSol.setConsecutivoAsignacion(pRango.getConsecutivoAsignacion());
        redistSol.setFechaAsignacion(pRango.getFechaAsignacion());
        redistSol.setOficioAsignacion(pRango.getOficioAsignacion());
        redistSol.setTipoRedAsignada(pRango.getTipoRed());
        redistSol.setTipoModalidadAsignada(pRango.getTipoModalidad());

        if (redistSol.getCdgNir() > 0) {
            char firstCharacter = String.valueOf(redistSol.getCdgNir()).charAt(0);
            int zona = Integer.parseInt(String.valueOf(firstCharacter));
            Region regionNum = new Region();
            regionNum = ngService.getRegionByIdRegion(new BigDecimal((int) zona));
            redistSol.setIdRegion(regionNum);
        }

        // Indicamos si se ha fraccionado la numeración con la cesión
        if (usarFraccionamiento) {
            redistSol.setFraccionamientoRango("S");
        } else {
            redistSol.setFraccionamientoRango("N");
        }

        redistSol.setProveedorConcesionario(pRango.getConcesionario());

        if (this.getTipoRedSeleccionada('e') != null) {
            redistSol.setTipoRed(this.getTipoRedSeleccionada('e'));
        } else {
            redistSol.setTipoRed(pRango.getTipoRed());
        }

        if (this.getTipoModalidadSeleccionada('e') != null || redistSol.getTipoRed().getCdg().equals(TipoRed.FIJA)) {
            redistSol.setTipoModalidad(this.getTipoModalidadSeleccionada('e'));
        } else {
            redistSol.setTipoModalidad(pRango.getTipoModalidad());
        }

        if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.COMERCIALIZADORA)) {
            redistSol.setIdoPnn(pRango.getConcesionario().getIdo());

        } else if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.AMBOS)) {
            if (pRango.getConcesionario() != null) {
                redistSol.setIdoPnn(pRango.getConcesionario().getIdo());
            } else {
                if (pRango.getConcesionario() != null) {
                    redistSol.setIdoPnn(pRango.getIdoPnn());
                } else {
                    redistSol.setIdoPnn(solicitud.getProveedorSolicitante().getIdo());
                }
            }
        } else {
            redistSol.setIdoPnn(pRango.getIdoPnn());
        }
        redistSol.setFechaImplementacion(FechasUtils.parseFecha(fechaImplementacion));

        // Estado de la Redistribución
        EstadoRedistribucionSolicitada status = new EstadoRedistribucionSolicitada();
        status.setCodigo(EstadoRedistribucionSolicitada.PENDIENTE);
        redistSol.setEstado(status);

        return redistSol;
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
            boolean existeRango = true;
            boolean statusAsignado = true;
            String status = null;
            for (RedistribucionSolicitadaNg redSol : solicitud.getRedistribucionesSolicitadas()) {
                existeRango = true;
                statusAsignado = true;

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

            // Si no hay avisos, continuamos con la redistribución
            return (avisosEstatus.isEmpty() && avisosDisponibilidad.isEmpty());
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
     * Identificador de código de región.
     * @return Identificador
     */
    public String getNir() {
        return nir;
    }

    /**
     * Identificador de código de región.
     * @param nir Identificador
     */
    public void setNir(String nir) {
        this.nir = nir;
    }

    /**
     * Identificador de numeración.
     * @return Identificador
     */
    public String getSna() {
        return sna;
    }

    /**
     * Identificador de numeración.
     * @param sna Identificador
     */
    public void setSna(String sna) {
        this.sna = sna;
    }

    /**
     * Rango seleccionado en la búsqueda de Series.
     * @return RangoSerie
     */
    public RangoSerie getRangoSeleccionado() {
        return rangoSeleccionado;
    }

    /**
     * Rango seleccionado en la búsqueda de Series.
     * @param rangoSeleccionado RangoSerie
     */
    public void setRangoSeleccionado(RangoSerie rangoSeleccionado) {
        this.rangoSeleccionado = rangoSeleccionado;
    }

    /**
     * Modelo de datos para Lazy Loading en las tablas.
     * @return RangoSerieNgLazyModel
     */
    public RangoSerieNgLazyModel getRangoSerieModel() {
        return rangoSerieModel;
    }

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
     * Indica si el panel de fraccionamiento está habilitado o no.
     * @return boolean
     */
    public boolean isFraccionarHabilitado() {
        return fraccionarHabilitado;
    }

    /**
     * Indica si el panel de fraccionamiento está habilitado o no.
     * @param fraccionarHabilitado boolean
     */
    public void setFraccionarHabilitado(boolean fraccionarHabilitado) {
        this.fraccionarHabilitado = fraccionarHabilitado;
    }

    /**
     * Indica si se desea fraccionar el rango o serie seleccionado.
     * @return boolean
     */
    public boolean isUsarFraccionamiento() {
        return usarFraccionamiento;
    }

    /**
     * Indica si se desea fraccionar el rango o serie seleccionado.
     * @param usarFraccionamiento boolean
     */
    public void setUsarFraccionamiento(boolean usarFraccionamiento) {
        this.usarFraccionamiento = usarFraccionamiento;
    }

    /**
     * Indica la cantidad de rango que se ha de fraccionar a partir del número inicial.
     * @return String valor
     */
    public String getCantidad() {
        return cantidad;
    }

    /**
     * Indica la cantidad de rango que se ha de fraccionar a partir del número inicial.
     * @param cantidad String valor
     */
    public void setCantidad(String cantidad) {
        this.cantidad = cantidad;
    }

    /**
     * Indica el primer número de la serie o rango a fraccionar.
     * @return String valor
     */
    public String getNumInicial() {
        return numInicial;
    }

    /**
     * Indica el primer número de la serie o rango a fraccionar.
     * @param numInicial String valor
     */
    public void setNumInicial(String numInicial) {
        this.numInicial = numInicial;
    }

    /**
     * Indica el último numero reservado para la serie o rango fraccionado.
     * @return Valor
     */
    public int getNumFinal() {
        return numFinal;
    }

    /**
     * Indica el último numero reservado para la serie o rango fraccionado.
     * @param numFinal Valor
     */
    public void setNumFinal(int numFinal) {
        this.numFinal = numFinal;
    }

    /**
     * Lista de fracciones sobre una serie o rangos resultado de las fracciones indicadas.
     * @return List<RangoSerie>
     */
    public List<RangoSerie> getListaRangoFraccionados() {
        return listaRangoFraccionados;
    }

    /**
     * Lista de fracciones sobre una serie o rangos resultado de las fracciones indicadas.
     * @param listaRangoFraccionados List<RangoSerie>
     */
    public void setListaRangoFraccionados(List<RangoSerie> listaRangoFraccionados) {
        this.listaRangoFraccionados = listaRangoFraccionados;
    }

    /**
     * Lista de fracciones sobre una serie o rangos a fraccionar.
     * @return List<IRangoSerie>
     */
    public List<IRangoSerie> getListaRangosAFraccionar() {
        return listaRangosAFraccionar;
    }

    /**
     * Lista de fracciones sobre una serie o rangos a fraccionar.
     * @param listaRangosAFraccionar List<IRangoSerie>
     */
    public void setListaRangosAFraccionar(List<IRangoSerie> listaRangosAFraccionar) {
        this.listaRangosAFraccionar = listaRangosAFraccionar;
    }

    /**
     * Rango a fraccionar.
     * @return RangoSerie
     */
    public RangoSerie getRangoAFraccionar() {
        return rangoAFraccionar;
    }

    /**
     * Rango a fraccionar.
     * @param rangoAFraccionar RangoSerie
     */
    public void setRangoAFraccionar(RangoSerie rangoAFraccionar) {
        this.rangoAFraccionar = rangoAFraccionar;
    }

    /**
     * Fracción de rango en la tabla de Fracciones.
     * @return RangoSerie
     */
    public RangoSerie getRangoFraccionado() {
        return rangoFraccionado;
    }

    /**
     * Fracción de rango en la tabla de Fracciones.
     * @param rangoFraccionado RangoSerie
     */
    public void setRangoFraccionado(RangoSerie rangoFraccionado) {
        this.rangoFraccionado = rangoFraccionado;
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
     * Gestor de Selección Múltiple sobre la tabla Lazy.
     * @return MultiSelectionOnLazyModelManager
     */
    public MultiSelectionOnLazyModelManager<RangoSerie> getMultiSelectionManager() {
        return multiSelectionManager;
    }

    /**
	 * @return the zona
	 */
	public String getZona() {
		return zona;
	}

	/**
	 * @param zona the zona to set
	 */
	public void setZona(String zona) {
		this.zona = zona;
	}

    /**
	 * @return the noInicial
	 */
	public String getNoInicial() {
		return noInicial;
	}

	/**
	 * @param noInicial the noInicial to set
	 */
	public void setNoInicial(String noInicial) {
		this.noInicial = noInicial;
	}

    /**
	 * @return the noFinal
	 */
	public String getNoFinal() {
		return noFinal;
	}

	/**
	 * @param noFinal the noFinal to set
	 */
	public void setNoFinal(String noFinal) {
		this.noFinal = noFinal;
	}

	/**
     * @return the listaTiposRedModalidad
     */
    public List<TipoRedModalidad> getListaTiposRedModalidad() {
        return listaTiposRedModalidad;
    }

    /**
     * @param listaTiposRedModalidad the listaTiposRedModalidad to set
     */
    public void setListaTiposRedModalidad(List<TipoRedModalidad> listaTiposRedModalidad) {
        this.listaTiposRedModalidad = listaTiposRedModalidad;
    }

    /**
     * @return the tipoRedModalidadSeleccionada
     */
    public TipoRedModalidad getTipoRedModalidadSeleccionada() {
        return tipoRedModalidadSeleccionada;
    }

    /**
     * @param tipoRedModalidadSeleccionada the tipoRedModalidadSeleccionada to set
     */
    public void setTipoRedModalidadSeleccionada(TipoRedModalidad tipoRedModalidadSeleccionada) {
        this.tipoRedModalidadSeleccionada = tipoRedModalidadSeleccionada;
    }

    /**
	 * @return the tipoRedModalidadSeleccionadaEdit
	 */
	public TipoRedModalidad getTipoRedModalidadSeleccionadaEdit() {
		return tipoRedModalidadSeleccionadaEdit;
	}

	/**
	 * @param tipoRedModalidadSeleccionadaEdit the tipoRedModalidadSeleccionadaEdit to set
	 */
	public void setTipoRedModalidadSeleccionadaEdit(TipoRedModalidad tipoRedModalidadSeleccionadaEdit) {
		this.tipoRedModalidadSeleccionadaEdit = tipoRedModalidadSeleccionadaEdit;
	}

    /**
	 * @return the tipoRedSeleccionada
	 */
	public TipoRed getTipoRedSeleccionada() {
		return tipoRedSeleccionada;
	}

	/**
	 * @param tipoRedSeleccionada the tipoRedSeleccionada to set
	 */
	public void setTipoRedSeleccionada(TipoRed tipoRedSeleccionada) {
		this.tipoRedSeleccionada = tipoRedSeleccionada;
	}

    /**
	 * @return the tipoModalidadSeleccionada
	 */
	public TipoModalidad getTipoModalidadSeleccionada() {
		return tipoModalidadSeleccionada;
	}

	/**
	 * @param tipoModalidadSeleccionada the tipoModalidadSeleccionada to set
	 */
	public void setTipoModalidadSeleccionada(TipoModalidad tipoModalidadSeleccionada) {
		this.tipoModalidadSeleccionada = tipoModalidadSeleccionada;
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
     * Tipo de Red seleccionada para la búsqueda.
     * @return Tipo de Red
     */
    public TipoRed getTipoRedSeleccionada(char tipo) {
        String[] arregloIdTipoRedModalidad = null;

        if (tipo == 'e') {
            arregloIdTipoRedModalidad = this.tipoRedModalidadSeleccionadaEdit.getIdTipoRedModalidad().split("-");
        } else {
            arregloIdTipoRedModalidad = this.tipoRedModalidadSeleccionada.getIdTipoRedModalidad().split("-");
        }

        TipoRed tipoRed = new TipoRed();
        tipoRed.setCdg(arregloIdTipoRedModalidad[0]);
        tipoRed.setDescripcion(arregloIdTipoRedModalidad[1]);
        this.tipoRedSeleccionada = tipoRed;

        return tipoRedSeleccionada;
    }

    /**
     * Tipo de Modalidad seleccionada para la búsqueda.
     * @return Tipo Modalidad
     */
    public TipoModalidad getTipoModalidadSeleccionada(char tipo) {
        String[] arregloIdTipoRedModalidad = null;

        if (tipo == 'e') {
            arregloIdTipoRedModalidad = this.tipoRedModalidadSeleccionadaEdit.getIdTipoRedModalidad().split("-");
        } else {
            arregloIdTipoRedModalidad = this.tipoRedModalidadSeleccionada.getIdTipoRedModalidad().split("-");
        }

        if (arregloIdTipoRedModalidad.length > 2) {

            TipoModalidad tipoModalidad = new TipoModalidad();
            tipoModalidad.setCdg(arregloIdTipoRedModalidad[2]);
            tipoModalidad.setDescripcion(arregloIdTipoRedModalidad[3]);
            this.tipoModalidadSeleccionada = tipoModalidad;
        } else {
            this.tipoModalidadSeleccionada = null;
        }

        return tipoModalidadSeleccionada;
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

}
