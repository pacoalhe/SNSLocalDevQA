package mx.ift.sns.web.backend.ng.redistribucion.cambiored.tabs;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.ToggleSelectEvent;
import org.primefaces.event.UnselectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaRangos;
import mx.ift.sns.modelo.ng.EstatusIntegracionNnCIR;
import mx.ift.sns.modelo.ng.IntegracionCIRSolicitadosREDNg;
import mx.ift.sns.modelo.ng.RangoSerie;
import mx.ift.sns.modelo.ng.SolicitudIntegracionCIRRedNn;
import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.pst.TipoModalidad;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.pst.TipoRedModalidad;
import mx.ift.sns.modelo.pst.dto.DTOConcesionarioRedistribucion;
import mx.ift.sns.modelo.pst.dto.DTOIdoRedistribucion;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.series.IRangoSerie;
import mx.ift.sns.modelo.series.Nir;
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
public class RedistribucionCambioREDTab extends TabWizard {

	/** Serialización. */
	private static final long serialVersionUID = -181442921887445679L;

	/** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_Redistribuciones";

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(RedistribucionCambioREDTab.class);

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
    
	/** Servicio del Bean. */
    private INumeracionGeograficaService ngService;

    /** Campo solicitud redistribucion. */
    private SolicitudIntegracionCIRRedNn solicitud;

    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;

    /** Identificador de código de zona. */
    private String zona;

    /** Identificador de código de región. */
    private String nir;

    /** Identificador de numeración. */
    private String sna;

    /** Identificador de código de noInicial. */
    private String noInicial;

    /** Identificador de código de noFinal. */
    private String noFinal;

    /** Tipo de red y de modalidad seleccionada **/
    private TipoRedModalidad tipoRedModalidadSeleccionada;

    /** Lista que contiene los posibles tipo de red con su modalidad. */
    private List<TipoRedModalidad> listaTiposRedModalidad;

    /** Gestor de Selección Múltiple sobre la tabla Lazy. */
    private MultiSelectionOnLazyModelManager<RangoSerie> multiSelectionManager;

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

    /** Lista de Fracciones por Rango. */
    private HashMap<String, List<IRangoSerie>> fraccionesByRango;

    /** Lista de fracciones sobre una serie o rangos resultado de las fracciones indicadas. */
    private List<RangoSerie> listaRangoFraccionados;

    /** Lista de fracciones sobre una serie o rangos a fraccionar. */
    private List<IRangoSerie> listaRangosAFraccionar;

    /** Lista de fracciones sobre una serie o rangos a fraccionar. */
    private List<IRangoSerie> listaRangosEstadoActual;

    /** Lista de Redistribuciones Solicitadas. */
    private List<IntegracionCIRSolicitadosREDNg> listaRedistSol;
    
    /** Redistribución Solicitada Seleccionada. */
    private IntegracionCIRSolicitadosREDNg redistSol;

    /** Modelo de datos para Lazy Loading en las tablas. */
    private RangoSerieNgLazyModel rangoSerieModel = null;

    /** Filtros para búsqueda de Series y rangos. */
    private FiltroBusquedaRangos filtros = null;

    /** Tipo de Red seleccionada para la búsqueda. */
    private TipoRed tipoRedSeleccionada;

    /** Tipo de Modalidad seleccionada para la búsqueda. */
    private TipoModalidad tipoModalidadSeleccionada;

    /** Indica si se desea fraccionar el rango o serie seleccionado. */
    private boolean usarFraccionamiento = false;

    /** Indica la cantidad de rango que se ha de fraccionar a partir del número inicial. */
    private String cantidad = "1";

    /** Indica el primer número de la serie o rango a fraccionar. */
    private String numInicial = "";

    /** Indica el último numero reservado para la serie o rango fraccionado. */
    private int numFinal = 0;

    /** Rango a fraccionar. */
    private RangoSerie rangoAFraccionar;

    /** Rango seleccionado en la búsqueda de Series. */
    private RangoSerie rangoSeleccionado;

    /** Indica si el panel de fraccionamiento está habilitado o no. */
    private boolean fraccionarHabilitado = true;

    /** Indica si estamos actualizando los campos al editar la solicitud. */
    private boolean actualizandoCampos = false;

    /** Habilita o deshabilita el botón de 'Guardar Cambios'. */
    private boolean salvarHabilitado = false;

    /** Fracción de rango en la tabla de Fracciones. */
    private RangoSerie rangoFraccionado;
    
    /** Lista de concesionarios. */
    private List<DTOConcesionarioRedistribucion> listaConcesionarios;

    /** Concesionario seleccionado */
    private BigDecimal idpstConcesionarioSeleccionado;

    /** Lista de idos con los que se pueden hacer la actualizacion de este PST. */
    private List<DTOIdoRedistribucion> listaCodigosIdoConcesinario;

    /** Ido del concesionario seleccionado */
    private DTOIdoRedistribucion codigoIdoConcesionarioSeleccionado;

    /** Indicar si hay al menos un registro con estatus programada o pendiente*/
    public boolean algunaProgramadaOPendiente = false;
	/**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Generales'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pNgService Servicio de Numeración Geográfica
     */
    public RedistribucionCambioREDTab(Wizard pWizard, INumeracionGeograficaService pNgService) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);

        // Asociamos la solicitud que usaremos en todo el Wizard. Es posible que
        // la referencia del Wizzard padre cambie en función de los pasos previos,
        // por eso hay que actualizar la referencia al llegar a éste tab usando
        // el método actualizaCampos();
        solicitud = (SolicitudIntegracionCIRRedNn) getWizard().getSolicitud();

        // Asociamos el Servicio
        ngService = pNgService;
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
            idpstConcesionarioSeleccionado = null;
            codigoIdoConcesionarioSeleccionado = new DTOIdoRedistribucion();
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
                filtros.setTipoModalidad(this.getTipoModalidadSeleccionada());
                filtros.setTipoRed(this.getTipoRedSeleccionada());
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

            PaginatorUtil.resetPaginacion("FORM_SolicitudCambioRED:TAB_Cambio_RED_NN:TBL_Series",
                    filtros.getResultadosPagina());

            // Limpiamos la selección previa
            multiSelectionManager.clear();

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

	@Override
	public void actualizaCampos() {
		try {

			// Limpiamos los datos de búsqueda por si se ha retrocedido
            // desde la página de redistribución y se vuelve a ella.
            this.limpiarBusqueda();

            // La solicitud del Wizard ha cambiado de instancia desde que se generó en
            // el constructor. Es necesario actualizar la referecnia en el tab.
            solicitud = (SolicitudIntegracionCIRRedNn) getWizard().getSolicitud();
            this.inicializarFechaImplementacion();

            // Si la solicitud no está cancelada sigue siendo editable.
            if (!solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA)) {
            	
            	//Concesionario de red
                listaConcesionarios = ngService.findAllConcesionariosParaRedistribucionNn(solicitud.getProveedorSolicitante().getId());
                idpstConcesionarioSeleccionado = null;
                codigoIdoConcesionarioSeleccionado = new DTOIdoRedistribucion();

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
                for (IntegracionCIRSolicitadosREDNg redSol : solicitud.getIntegracionesSolicitadasNNacionales()) {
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
                        if (redSol.getEstatusIntegracion().getCodigo().equals(EstatusIntegracionNnCIR.PENDIENTE)) {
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
                listaRedistSol.addAll(solicitud.getIntegracionesSolicitadasNNacionales());
            }
            
            this.habilitarBotonesPorEstatus();
			
		} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        } finally {
            actualizandoCampos = false;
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
        tipoRedSeleccionada = null;
        tipoModalidadSeleccionada = null;
        tipoRedModalidadSeleccionada = null;
        this.limpiarEdicionSerie();
        this.limpiarFechaImplementacion();
        this.habilitarFraccionamiento();
    }

    /**
     * Limpiar fechas de implementacion
     */
    public void limpiarFechaImplementacion() {
        implementacionInmediata = true;
        fechaImplementacion = new Date();
        periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
        fechaImplCalendario = true;
        tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
    }
    
    /** 
     * Método para limpiar los componentes que cambian la modalidad 
     */
    private void limpiarEdicionSerie() {
        this.idpstConcesionarioSeleccionado = null;
        this.codigoIdoConcesionarioSeleccionado = new DTOIdoRedistribucion();
        this.listaCodigosIdoConcesinario = new ArrayList<DTOIdoRedistribucion>();
    }

    /**
     * Método que se manda llamar cuando se selecciona un concesionario
     */
    public void seleccionaConcesionario() {
    	
    	if (idpstConcesionarioSeleccionado == null) {
    		this.listaCodigosIdoConcesinario = new ArrayList<DTOIdoRedistribucion>();
    		return;
    	}

    	//1.- Caramos los IDO´s
    	this.listaCodigosIdoConcesinario = ngService.findAllIdoConcesionariosParaRedistribucionNn(
    			solicitud.getProveedorSolicitante().getId(), idpstConcesionarioSeleccionado);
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

    /** Método invocado al cambiar el checkbox de 'Fraccionar'. */
    public void seleccionUsarFraccionamiento() {
        cantidad = "1";
        numInicial = "0";
        numFinal = 0;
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

    /** Método encargado de generar la redistribucion. */
    public void agregarRedistribucion() {

        try {
        	
        	if (multiSelectionManager.getRegistrosSeleccionados() == null || multiSelectionManager.getRegistrosSeleccionados().isEmpty()) {
        		MensajesBean.addErrorMsg(MSG_ID,"Es necesario seleccionar al menos una numeración", "");
        		return;
        	}
        	
        	// Buscamos el objeto del codigo seleccionado
        	for (DTOIdoRedistribucion dtoIdoRedistribucion : listaCodigosIdoConcesinario) {
    			if (dtoIdoRedistribucion.getIdCodigoPst().compareTo(codigoIdoConcesionarioSeleccionado.getIdCodigoPst()) == 0) {
    				codigoIdoConcesionarioSeleccionado = dtoIdoRedistribucion;
    			}
    		}

        	//1.- Validamos que haya seleccionado un concesionario de red
        	if (idpstConcesionarioSeleccionado == null) {
        		MensajesBean.addErrorMsg(MSG_ID,"Es necesario seleccionar un concesionario de red.", "");
        		return;
        	}

        	//2.- Validamos que haya seleccionado un IDO del concesionario de red
        	if (codigoIdoConcesionarioSeleccionado.getIdCodigoPst() == null) {
        		MensajesBean.addErrorMsg(MSG_ID,"Es necesario seleccionar un IDO del concesionario de red.", "");
        		return;
        	}

        	//3.- Validamos que no se haya seleccionado ni el mismo IDO ni el mismo concesionario
        	for(IRangoSerie series: multiSelectionManager.getRegistrosSeleccionados()) {
        		
        		RangoSerie serieNormal = (RangoSerie)series;
        		
        		//Validamos que el concesionario seleccionado sea diferente del que tiene la serie
        		
        		if (serieNormal.getConcesionario()!=null 
        				&& serieNormal.getConcesionario().getId()!=null 
        				&& idpstConcesionarioSeleccionado.compareTo(serieNormal.getConcesionario().getId()) == 0) {
        			StringBuffer mensaje = new StringBuffer();
        			mensaje.append("Es necesario seleccionar un Concesionario de Red diferente al del rango para redistribuir para la numeración: <br>");
        			mensaje.append("Nir: ").append(serieNormal.getSerie().getNir().getCodigo());
        			mensaje.append(", Sna: ").append(serieNormal.getSna());
        			mensaje.append(", Inicio: ").append(serieNormal.getNumInicio());
        			mensaje.append(", Final: ").append(serieNormal.getNumFinal());
        			
        			MensajesBean.addErrorMsg(MSG_ID,mensaje.toString(), "");
        			return;
            	}

        		//Validamos que el ido del concesionario seleccionado sea diferente del que tiene la serie
        		if (serieNormal.getConcesionario()!=null 
        				&& serieNormal.getConcesionario().getId()!=null 
        				&& codigoIdoConcesionarioSeleccionado.getIdCodigoPst().compareTo(serieNormal.getCodigoPstConcesionario().getId()) == 0) {
        			StringBuffer mensaje = new StringBuffer();
        			mensaje.append("Es necesario seleccionar un IDO de Concesionario de Red diferente al del rango para redistribuir para la numeración: <br>");
        			mensaje.append("Nir: ").append(serieNormal.getSerie().getNir().getCodigo());
        			mensaje.append(", Sna: ").append(serieNormal.getSna());
        			mensaje.append(", Inicio: ").append(serieNormal.getNumInicio());
        			mensaje.append(", Final: ").append(serieNormal.getNumFinal());
        			
        			MensajesBean.addErrorMsg(MSG_ID,mensaje.toString(), "");
        			return;
            	}

        		//Validamos que si el tipo de red del convenio no es "AMBAS", las numeraciones deben tener la misma numeración del convenio
        		if (!codigoIdoConcesionarioSeleccionado.getTipoRedConvenio().equalsIgnoreCase("A")
        		&& !codigoIdoConcesionarioSeleccionado.getTipoRedConvenio().equalsIgnoreCase(serieNormal.getTipoRed().getCdg())) {
        			StringBuffer mensaje = new StringBuffer();
        			mensaje.append("El tipo de red del convenio (").append(codigoIdoConcesionarioSeleccionado.getTipoRedConvenio()).append(") ");
        			mensaje.append("y el tipo de red  de la númeracion seleccionada (").append(serieNormal.getTipoRed().getCdg()).append(") ");
        			mensaje.append("no son la misma por lo que no es posible agregar, la númeración es: <br>");
        			mensaje.append("Nir: ").append(serieNormal.getSerie().getNir().getCodigo());
        			mensaje.append(", Sna: ").append(serieNormal.getSna());
        			mensaje.append(", Inicio: ").append(serieNormal.getNumInicio());
        			mensaje.append(", Final: ").append(serieNormal.getNumFinal());
        			
        			MensajesBean.addErrorMsg(MSG_ID,mensaje.toString(), "");
        			return;
        		}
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
            this.limpiarEdicionSerie();
            
            this.habilitarBotonesPorEstatus();

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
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

            this.habilitarFraccionamiento();

            // Devuelve el último registro seleccionado o null
            rangoSeleccionado = multiSelectionManager.getLastRegisterSelected();
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al pulsar sobre el botón de 'Eliminar' en la tabla de redistribuciones. */
    public void eliminarRedistribucion() {
        try {
            if (redistSol.getEstatusIntegracion().getCodigo().equals(EstatusIntegracionNnCIR.PENDIENTE)) {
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
                	EstatusIntegracionNnCIR ers = new EstatusIntegracionNnCIR();
                    ers.setCodigo(EstatusIntegracionNnCIR.CANCELADO);
                    redistSol.setEstatusIntegracion(ers);

                    // Guardamos los cambios y actualizamos la solicitud y redistribuciones solicitadas
                    // Al guardar, los cambios se propagan a las RedistribucionesSolicitadas en cascada
                    this.guardarCambios();

                    if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
                        // RN058: Si todas las redistribuciones están canceladas el trámite pasa a estar
                        // cancelado también.
                        boolean redistCanceladas = true;
                        for (IntegracionCIRSolicitadosREDNg redSol : solicitud.getIntegracionesSolicitadasNNacionales()) {
                            redistCanceladas = redistCanceladas
                                    && (redSol.getEstatusIntegracion().getCodigo().equals(EstatusIntegracionNnCIR.CANCELADO));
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
                            solicitud = ngService.saveSolicitudCambioRed(solicitud);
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
            
            this.habilitarBotonesPorEstatus();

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
     * Método invocado al pulsar sobre el botón 'Aplicar Cambio de Concesionario de Red'.
     */
    public void aplicarCambiosRed() {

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
            
            this.habilitarBotonesPorEstatus();

        } else {
        	MensajesBean.addErrorMsg(MSG_ID, "Error al intentar liberar la o las series favor de intentar de nuevo.", "");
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

    /** Habilita/Deshabilita el fraccionamiento en función de la selcción de series. */
    private void habilitarFraccionamiento() {
        fraccionarHabilitado = (multiSelectionManager.size() == 1);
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
                IntegracionCIRSolicitadosREDNg redistSol = this.getRedistSolicitadaFromRango(rangoOriginal);
                redistSol.setNumInicio(fraccion.getNumInicio());
                redistSol.setNumFinal(fraccion.getNumFinal());
                listaRedistSol.add(redistSol);
            }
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
     * Crea una Redistribución Solicitada con la información del Rango y los campos editados.
     * @param pRango Información del Rango
     * @param pInfoEdicion Información de la Redistribución
     * @return IntegracionCIRSolicitadosIDANg
     * @throws Exception 
     */
    private IntegracionCIRSolicitadosREDNg getRedistSolicitadaFromRango(RangoSerie pRango) throws Exception {
 
    	IntegracionCIRSolicitadosREDNg redistSol = new IntegracionCIRSolicitadosREDNg();
        redistSol.setSolicitudIntegracionNNacional(solicitud);
        redistSol.setNumFinal(pRango.getNumFinal());
        redistSol.setNumInicio(pRango.getNumInicio());
        redistSol.setIdNir(pRango.getId().getIdNir());
        redistSol.setCdgNir(pRango.getSerie().getNir().getCodigo());
        redistSol.setSna(pRango.getId().getSna());
        redistSol.setConsecutivoAsignacion(pRango.getConsecutivoAsignacion());
        redistSol.setFechaAsignacion(pRango.getFechaAsignacion());
        redistSol.setOficioAsignacion(pRango.getOficioAsignacion());
        redistSol.setFechaImplementacion(FechasUtils.parseFecha(fechaImplementacion));
        redistSol.setTipoRed(pRango.getTipoRed());
        redistSol.setTipoModalidad(pRango.getTipoModalidad());
        redistSol.setIdaPnn(pRango.getIdaPnn());
        redistSol.setIdoPnn(pRango.getIdoPnn());
        redistSol.setProveedorSolicitante(pRango.getAsignatario());
        redistSol.setCodigoSolicitante(pRango.getCodigoPst());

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

        //Agregamos el nuevo concesionario
        redistSol.setProveedorConcesionario(ngService.getProveedorById(idpstConcesionarioSeleccionado));
        redistSol.setCodigoConcesionario(ngService.getCodigoPstByIdAndFetIsNotNull(codigoIdoConcesionarioSeleccionado.getIdCodigoPst()));

        // Estado de la Redistribución
        EstatusIntegracionNnCIR status = new EstatusIntegracionNnCIR();
        status.setCodigo(EstatusIntegracionNnCIR.PENDIENTE);
        redistSol.setEstatusIntegracion(status);

        return redistSol;
    }

    /**
     * Guarda los cambios realizados hasta el momento en el trámite.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {
        try {

            // Buscamos las redistribuciones que se han deseleccionado/eliminado del resumen de redistribuciones
            // para eliminarlas de base de datos si se habían almacenado anteriormente.
            ArrayList<IntegracionCIRSolicitadosREDNg> redistSolEliminar = new ArrayList<IntegracionCIRSolicitadosREDNg>();
            for (IntegracionCIRSolicitadosREDNg redistSol : solicitud.getIntegracionesSolicitadasNNacionales()) {

                // Procesamos solo las redistribuciones en estado pendiente. Las que estan en estado Cedida
                // ya se han ejecutado o se borrar al cancelarlas.
                if (redistSol.getEstatusIntegracion().getCodigo().equals(EstatusIntegracionNnCIR.PENDIENTE)) {
                    if ((!arrayContains(listaRedistSol, redistSol))) {
                        // No podemos eliminar una redistribución solicitada de la lista mientras estamos
                        // recorriendo la misma lista (ConcurrentModificationException).
                        // Por lo tanto la añadimos a otra lista para eliminarla al salir del bucle.
                        redistSolEliminar.add(redistSol);
                    }
                }
            }

            // Eliminamos las RedistribucionesSolicitadas que se han cancelado en la tabla resumen.
            for (IntegracionCIRSolicitadosREDNg redistSol : redistSolEliminar) {
                solicitud.removeLiberacionSolicitadas(redistSol);
            }

            // Agregamos a la solicitud las RedistribucionesSolicitadas agregadas a la tabla resumen
            // y las persistimos
            for (IntegracionCIRSolicitadosREDNg redistSol : listaRedistSol) {
                if ((!arrayContains(solicitud.getIntegracionesSolicitadasNNacionales(), redistSol))) {
                    solicitud.addIntegracionesSolicitadas(redistSol);
                }
            }

            // Guardamos los cambios y generamos los nuevos registros
            solicitud = ngService.saveSolicitudCambioRed(solicitud);
            // Actualizamos la solicitud para todos los tabs
            getWizard().setSolicitud(solicitud);

            // Una vez persistidas las RedistribucionesSolicitadas rehacemos la tabla resumen para que todas
            // tengan el id ya generado
            listaRedistSol.clear();
            listaRedistSol.addAll(solicitud.getIntegracionesSolicitadasNNacionales());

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
    * Indica si una lista contiene una IntegracionCIRSolicitadosIDANg sin usar los métos Equals de Object.
    * @param pList Lista de objetos IntegracionCIRSolicitadosNg
    * @param pRedSol IntegracionCIRSolicitadosIDANg a comparar
    * @return True si la IntegracionCIRSolicitadosIDANg esta en la lista
    * @throws Exception en caso de error
    */
   private boolean arrayContains(List<IntegracionCIRSolicitadosREDNg> pList, IntegracionCIRSolicitadosREDNg pRedSol)
           throws Exception {
       // Cuando se guardan los cambios las RedistribucionSolicitadaNg tienen otra instancia diferente dada
       // por JPA y, por lo tanto, no se pueden comparar con las almacenadas en la lista interna. Es necesario
       // comparar por los campos clave para saber si nos estamos refiriendo a la misma.
       for (IntegracionCIRSolicitadosREDNg rs : pList) {
           if (rs.getIdNir().equals(pRedSol.getIdNir())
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
        	   SolicitudIntegracionCIRRedNn solRed = ngService.applyRedistribucionesSolicitadas(solicitud);

               // Asociamos la nueva instancia de solicitud al Wizard
               this.getWizard().setSolicitud(solRed);
               
               // Una vez persistidas las LiberacionesSolicitadas rehacemos la tabla de liberaciones para que todas
               // tengan el id ya generado
               solicitud = solRed;
               listaRedistSol.clear();
               listaRedistSol.addAll(solicitud.getIntegracionesSolicitadasNNacionales());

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
           for (IntegracionCIRSolicitadosREDNg redSol : solicitud.getIntegracionesSolicitadasNNacionales()) {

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

               if (redSol.getEstatusIntegracion().getCodigo().equals(EstatusIntegracionNnCIR.PENDIENTE)) {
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
    * Aplica las redistribuciones seleccionadas por el usuario justo cuando se cambia de pestaña.
    * @return True si se han aplicado correctamente las liberaciones.
    */
   private boolean aplicarRedistribucionesAlcambioDePestania() {

   	try {
           if (validaRangosARedistribuir()) {
               // Aplicamos las redistribuciones solicitadas
        	   SolicitudIntegracionCIRRedNn solRed = ngService.applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(solicitud);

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
	 * @return the solicitud
	 */
	public SolicitudIntegracionCIRRedNn getSolicitud() {
		return solicitud;
	}

	/**
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudIntegracionCIRRedNn solicitud) {
		this.solicitud = solicitud;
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
	 * @return the nir
	 */
	public String getNir() {
		return nir;
	}

	/**
	 * @param nir the nir to set
	 */
	public void setNir(String nir) {
		this.nir = nir;
	}

	/**
	 * @return the sna
	 */
	public String getSna() {
		return sna;
	}

	/**
	 * @param sna the sna to set
	 */
	public void setSna(String sna) {
		this.sna = sna;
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
	 * @return the listaTiposRedModalidad
	 */
	public List<TipoRedModalidad> getListaTiposRedModalidad() {
		return listaTiposRedModalidad;
	}

	/**
     * Gestor de Selección Múltiple sobre la tabla Lazy.
     * @return MultiSelectionOnLazyModelManager
     */
    public MultiSelectionOnLazyModelManager<RangoSerie> getMultiSelectionManager() {
        return multiSelectionManager;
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
	 * @return the fraccionesByRango
	 */
	public HashMap<String, List<IRangoSerie>> getFraccionesByRango() {
		return fraccionesByRango;
	}

	/**
	 * @param fraccionesByRango the fraccionesByRango to set
	 */
	public void setFraccionesByRango(HashMap<String, List<IRangoSerie>> fraccionesByRango) {
		this.fraccionesByRango = fraccionesByRango;
	}

	/**
	 * @return the listaRangoFraccionados
	 */
	public List<RangoSerie> getListaRangoFraccionados() {
		return listaRangoFraccionados;
	}

	/**
	 * @param listaRangoFraccionados the listaRangoFraccionados to set
	 */
	public void setListaRangoFraccionados(List<RangoSerie> listaRangoFraccionados) {
		this.listaRangoFraccionados = listaRangoFraccionados;
	}

	/**
	 * @return the listaRangosAFraccionar
	 */
	public List<IRangoSerie> getListaRangosAFraccionar() {
		return listaRangosAFraccionar;
	}

	/**
	 * @param listaRangosAFraccionar the listaRangosAFraccionar to set
	 */
	public void setListaRangosAFraccionar(List<IRangoSerie> listaRangosAFraccionar) {
		this.listaRangosAFraccionar = listaRangosAFraccionar;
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
	public List<IntegracionCIRSolicitadosREDNg> getListaRedistSol() {
		return listaRedistSol;
	}

	/**
	 * @param listaRedistSol the listaRedistSol to set
	 */
	public void setListaRedistSol(List<IntegracionCIRSolicitadosREDNg> listaRedistSol) {
		this.listaRedistSol = listaRedistSol;
	}

	/**
     * Modelo de datos para Lazy Loading en las tablas.
     * @return RangoSerieNgLazyModel
     */
    public RangoSerieNgLazyModel getRangoSerieModel() {
        return rangoSerieModel;
    }

	/**
	 * @param tipoRedSeleccionada the tipoRedSeleccionada to set
	 */
	public void setTipoRedSeleccionada(TipoRed tipoRedSeleccionada) {
		this.tipoRedSeleccionada = tipoRedSeleccionada;
	}

	/**
	 * @param tipoModalidadSeleccionada the tipoModalidadSeleccionada to set
	 */
	public void setTipoModalidadSeleccionada(TipoModalidad tipoModalidadSeleccionada) {
		this.tipoModalidadSeleccionada = tipoModalidadSeleccionada;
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
	 * @return the rangoAFraccionar
	 */
	public RangoSerie getRangoAFraccionar() {
		return rangoAFraccionar;
	}

	/**
	 * @param rangoAFraccionar the rangoAFraccionar to set
	 */
	public void setRangoAFraccionar(RangoSerie rangoAFraccionar) {
		this.rangoAFraccionar = rangoAFraccionar;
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
	 * @return the redistSol
	 */
	public IntegracionCIRSolicitadosREDNg getRedistSol() {
		return redistSol;
	}

	/**
	 * @param redistSol the redistSol to set
	 */
	public void setRedistSol(IntegracionCIRSolicitadosREDNg redistSol) {
		this.redistSol = redistSol;
	}

	/**
	 * @return the listaConcesionarios
	 */
	public List<DTOConcesionarioRedistribucion> getListaConcesionarios() {
		return listaConcesionarios;
	}

	/**
	 * @param listaConcesionarios the listaConcesionarios to set
	 */
	public void setListaConcesionarios(List<DTOConcesionarioRedistribucion> listaConcesionarios) {
		this.listaConcesionarios = listaConcesionarios;
	}

	/**
	 * @return the listaCodigosIdoConcesinario
	 */
	public List<DTOIdoRedistribucion> getListaCodigosIdoConcesinario() {
		return listaCodigosIdoConcesinario;
	}

	/**
	 * @param listaCodigosIdoConcesinario the listaCodigosIdoConcesinario to set
	 */
	public void setListaCodigosIdoConcesinario(List<DTOIdoRedistribucion> listaCodigosIdoConcesinario) {
		this.listaCodigosIdoConcesinario = listaCodigosIdoConcesinario;
	}

	/**
	 * @return the codigoIdoConcesionarioSeleccionado
	 */
	public DTOIdoRedistribucion getCodigoIdoConcesionarioSeleccionado() {
		return codigoIdoConcesionarioSeleccionado;
	}

	/**
	 * @param codigoIdoConcesionarioSeleccionado the codigoIdoConcesionarioSeleccionado to set
	 */
	public void setCodigoIdoConcesionarioSeleccionado(DTOIdoRedistribucion codigoIdoConcesionarioSeleccionado) {
		this.codigoIdoConcesionarioSeleccionado = codigoIdoConcesionarioSeleccionado;
	}

	/**
	 * @return the idpstConcesionarioSeleccionado
	 */
	public BigDecimal getIdpstConcesionarioSeleccionado() {
		return idpstConcesionarioSeleccionado;
	}

	/**
	 * @param idpstConcesionarioSeleccionado the idpstConcesionarioSeleccionado to set
	 */
	public void setIdpstConcesionarioSeleccionado(BigDecimal idpstConcesionarioSeleccionado) {
		this.idpstConcesionarioSeleccionado = idpstConcesionarioSeleccionado;
	}

	/**
     * Tipo de Red seleccionada para la búsqueda.
     * @return Tipo de Red
     */
    public TipoRed getTipoRedSeleccionada() {

    	String[] arregloIdTipoRedModalidad = this.tipoRedModalidadSeleccionada.getIdTipoRedModalidad().split("-");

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
    public TipoModalidad getTipoModalidadSeleccionada() {

        String[] arregloIdTipoRedModalidad = this.tipoRedModalidadSeleccionada.getIdTipoRedModalidad().split("-");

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
    
    /** Habilita botones y elementos dependiendo el estatus de los registros */
    private void habilitarBotonesPorEstatus() {
    	
    	algunaProgramadaOPendiente = false;
        
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('WIZ_SolicitudCambioRED').nextNav.prop('disabled', false);");//habilitamos el botón siguiente
        context.execute("PF('WIZ_SolicitudCambioRED').nextNav.removeClass('ui-state-disabled');");
        
        for (IntegracionCIRSolicitadosREDNg intSol : listaRedistSol) {
            if (intSol.getEstatusIntegracion().getCodigo().equals(EstatusIntegracionNnCIR.REDISTRIBUIDO) ||
            		intSol.getEstatusIntegracion().getCodigo().equals(EstatusIntegracionNnCIR.CANCELADO) ||
            		intSol.getEstatusIntegracion().getCodigo().equals(EstatusIntegracionNnCIR.PROGRAMADO)) {
            	continue;
            }
            //Si llega aquí entonces hay al menos una programada o pendiente
            algunaProgramadaOPendiente = true;
            
            context.execute("PF('WIZ_SolicitudCambioRED').nextNav.prop('disabled', true);");//deshabilitamos el botón siguiente
            context.execute("PF('WIZ_SolicitudCambioRED').nextNav.addClass('ui-state-disabled');");
            break;
        }
    }

	public boolean isAlgunaProgramadaOPendiente() {
		return algunaProgramadaOPendiente;
	}

	public void setAlgunaProgramadaOPendiente(boolean algunaProgramadaOPendiente) {
		this.algunaProgramadaOPendiente = algunaProgramadaOPendiente;
	}

}
