package mx.ift.sns.web.backend.cidn.devolucion;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.series.EstadoRango;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.event.ToggleSelectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.ng.RangoSerie;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cidn.devolucion.ISolicitudDevolucionService;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;
import mx.ift.sns.web.backend.lazymodels.multiseleccion.MultiSelectionOnLazyModelManager;


public class DevolucionLibCiDpTab extends TabWizard {

    /** Logger de la clase. */
    private static final Logger log = LoggerFactory.getLogger(DevolucionLibCiDpTab.class);

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Id general de Asignaciones. */
    private static final String MSG_ID = "MSG_DevolucionLiberacion";

    /**
     * El tipo de periodo de reserva que se esta utilizando, en este caso es una fecha que se selecciona del calendario
     */
    private static final String TIPO_PERIODO_IMPLEMENTACION_CALENDARIO = "1";

    /** Tiempo default para el periodo de implementación */
    private static final String PERIODO_BASE_IMPLEMENTACION = "0";

    /** Tiempo default para el periodo de reserva */
    private static final String PERIODO_BASE_RESERVA = "0";

    /** El tipo de periodo de reserva que se esta utilizando, en este caso es en días el cálculo */
    private static final String PERIODO_RESERVA_DIAS = "0";

    /** El tipo de periodo de reserva que se esta utilizando, en este caso es en días el cálculo */
    private static final String TIPO_PERIODO_IMPLEMENTACION_DIAS = "0";

    /** Tiempo default para el periodo de implementación pero cuando tiene una fecha de reserva */
    private static final String PERIODO_BASE_IMPLEMENTACION_CON_RESERVA = "1";

    /** Estatus del Codigo de Identificacion. */
    private static final String ESTADO_CODIGO_ID = "1";

    /** Estatus de la Devolucion. Pendiente. */
    private static final String PENDIENTE = "Pendiente";

    /** Estatus de la Devolucion. Periodo de Reserva. */
    private static final String RESERVA = "Periodo de Reserva";

    /** Estatus de la Devolucion. Liberado. */
    private static final String LIBERADO = "Liberada";

    /** Habilita la liberacion del tablero.. */
    private static final String LIBERACION_HABILITADA = "1";

    /** In habilita la liberacion del tablero. */
    private static final String LIBERACION_INHABIL = "0";

    /** Días / fecha indicada para la implementación programada. */
    private String periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;

    /** Periodo de reserva de la numeración. */
    private String periodoReserva = PERIODO_BASE_RESERVA;

    /** Gestor de Selección Múltiple sobre la tabla Lazy. */
    private MultiSelectionOnLazyModelManager<DevolucionSolicitud> multiSelectionManager;

    /** Solicitud Devolucion. */
    private SolicitudDevolucionCodId solicitud;

    /** Devolucion solicitada de codigos de ID. */
    private DevolucionSolicitud devolucionSolicitada;

    // private List<DevolucionSolicitud> devolucionesSolicitadas;
    /** Lista de Devolucion solicitadas de codigos de ID. */
    private List<DevolucionSolicitud> listaLiberacionActual;

    /** Servicio de Solicitud Devolucion. */
    private ISolicitudDevolucionService devolucionService;

    /** Codigo de Identificacion ingresado. */
    private String codigoTx;

    /** Indica si el panel de TBL está habilitado o no. */
    private boolean tablaHabilitada = true;

    /** Indica si se desea dividir las selecciones. */
    private boolean usarPorFraccion = false;

    /** Clase plana de tab analisis Devolucion */
    private DevolucionLibCiDpDatos devolucionDatos;

    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;

    /** Indica si esta habilitado el boton ultimo antes de seleccionar */
    private boolean desacBotonSelect = false;

    /** Indica si esta habilitado el boton de aplicar devolucion */
    private boolean desacAplicarDevCodigo = true;

    /** Fecha de implementación. */
    private Date fechaImplementacion;

    /** Tipo de Fecha de Implementación (Calendario / Días). */
    private String tipoPeriodoImplementacion= TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;

    /** Indica si la implementación es inmediata o programada. */
    private boolean implementacionInmediata = true;

    /** Indica si la fecha de implementación se selecciona usando el calendario. */
    private boolean fechaImplCalendario = true;

    /** Tiempo de Periodo de Reserva (Días / Meses). */
    private String tiempoPeriodoReserva;

    /** Fecha de Finalización del Perido de Reserva. */
    private Date fechaInicioReserva;

    /** Fecha de Finalización del Perido de Reserva. */
    private Date fechaFinReserva;

    private BigDecimal codigoSend;

    private boolean habilita=false;

    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Análisis'.
     * @param wizard Referencia a la clase Wizard que instancia este Tab
     * @param devService Servicio de Devolucion de Códigos
     */
    public DevolucionLibCiDpTab(Wizard wizard, ISolicitudDevolucionService devService) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(wizard);
        setIdMensajes(MSG_ID);

        // Asociamos la solicitud que usaremos en todo el Wizard
        solicitud = (SolicitudDevolucionCodId) getWizard().getSolicitud();

        // Asociamos el Servicio
        devolucionService = devService;
    }

    @Override
    public void cargaValoresIniciales() {
        log.debug("Entro en cargaValoresIniciales..................!");
        try {
            listaLiberacionActual = new ArrayList<DevolucionSolicitud>();

            // Periodo de Implementación Dev-Lib
            fechaImplementacion = new Date();
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;

            // Periodo de reserva
            fechaInicioReserva = FechasUtils.calculaFecha(1, 0, 0);
            fechaFinReserva = FechasUtils.calculaFecha(1, 0, 0);
            periodoReserva = PERIODO_BASE_RESERVA;
            tiempoPeriodoReserva = PERIODO_RESERVA_DIAS;
            multiSelectionManager = new MultiSelectionOnLazyModelManager<>();
        } catch (Exception e) {
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0004));
        }
    }

    public void busquedaCodigoIdentificacion() {
        log.debug("Inicia busquedaCodigoIdentificacion..................!");
        try {

            // resetea busqueda lazy.
         

            if (codigoTx != null) {
                BigDecimal codigoSelect = new BigDecimal(codigoTx);
                log.debug("Codigo ID ingresado ==> " + codigoSelect);

                Proveedor pst = new Proveedor();
                pst = solicitud.getProveedorSolicitante();
                BigDecimal pstId = pst.getId();
                log.debug("PST ingresado: " + pstId);
                log.debug("Estado Codigo: " + ESTADO_CODIGO_ID);

                if (devolucionService.existeCodigoIdentificacion(codigoSelect, pstId)) {
                    if (devolucionService.codigoIdentificacionActivo(codigoSelect, ESTADO_CODIGO_ID, pstId)) {
                        if (!(devolucionService.codigoIdentificacionLiberado(codigoSelect, pstId))) {
                            if (!(devolucionService.getPstCesionarioWithNumAsignadaNg(pstId)
                                    || devolucionService.getPstAsignatarioWithNumAsignadaNg(pstId)
                                    || devolucionService.getPstArrendartarioWithNumAsignadaNg(pstId))) {
                                if (!(devolucionService.getPstArrendatarioWithNumAsignadaNng(pstId)
                                        || devolucionService.getPstCesionarioWithNumAsignadaNng(pstId))) {
                                    if (!(devolucionService.getPstWithNumAsignadaMNC(pstId))) {
                                        // devolucionService.getCodigosIdentificacionByCode(codigoSelect));
                                        // devolucionService.getCodigosIdentificacionByCodeAndPst(

                                        getDevolucionesList(codigoSelect, pstId);

                                    } else {
                                        MensajesBean.addErrorMsg(MSG_ID,
                                                "El proveedor ya cuenta con una Asignacion de Codigo de Red!", "");
                                    }
                                } else {
                                    MensajesBean.addErrorMsg(MSG_ID,
                                            "El proveedor ya cuenta con una Asignacion de Numeracion No Geografica!",
                                            "");
                                }
                            } else {
                                MensajesBean.addErrorMsg(MSG_ID,
                                        "El proveedor ya cuenta con una Asignacion de Numeracion Nacional!", "");
                            }
                        } else {
                            MensajesBean.addWarningMsg(MSG_ID,
                                    "El Proveedor ya cuenta con Codigo de Identificacion Liberado!", "");
                        }
                    } else {
                        MensajesBean.addErrorMsg(MSG_ID, "El Codigo de Identificacion no se encuantra Activo.", "");
                    }
                } else {
                    MensajesBean.addErrorMsg(
                            MSG_ID, "El Codigo de Identificacion no se encuentra!", "");
                }
            }
        } catch (

        Exception ex) {
            log.error("Error al ingresar Codigo de Identificacion: " + ex.getLocalizedMessage());
        }
    }

    /** Lista de Devoluciones con datos de insersion automatica o manual. */
    private void getDevolucionesList(BigDecimal codigoSelect, BigDecimal pstId) throws Exception {
        devolucionDatos = new DevolucionLibCiDpDatos();
        // Sobrecarga la lista con nuevos datos de busuqueda
        List<DevolucionSolicitud> nuevaLista = devolucionService.getDevolucionesLiberacionSolicitadas(solicitud.getId());
        Optional<DevolucionSolicitud> savedDevO = nuevaLista.stream().filter(cod -> cod.getCodigosPst().getCodigo()
                .equals(codigoSelect)).findFirst();
        Oficio oficioData = devolucionService.getDataOficioAsignacionActual(pstId);

        log.debug("DATA OFICIO ========> " + oficioData);
        DevolucionSolicitud dev = new DevolucionSolicitud();
        if(savedDevO.isPresent()) {
            DevolucionSolicitud savedDev = savedDevO.get();
            dev.setId(savedDev.getId());
            dev.setProveedorSolicitante(nuevaLista.get(0).getProveedorSolicitante());
            dev.setCodigosPst(nuevaLista.get(0).getCodigosPst());
            dev.setEstatus(nuevaLista.get(0).getEstatus());
            if (oficioData != null) {
                dev.setFechaAsignacion(oficioData.getFechaOficio());
                dev.setNumeroOficio(oficioData.getNumOficio());
            }

        }
        else{
            CatalogoCodigosPst codigo = solicitud.getProveedorSolicitante().getCodigosPst().stream()
                    .filter(catCod -> catCod.getCodigo().equals(codigoSelect)).findFirst().get();

            EstadoLiberacionSolicitada estatus = new EstadoLiberacionSolicitada();
            estatus.setCodigo("P");
            estatus.setDescripcion("Pendiente");
            dev.setProveedorSolicitante(solicitud.getProveedorSolicitante());
            dev.setSolicitudDevolucion(solicitud);
            dev.setEstatus(estatus);
            dev.setCodigosPst(codigo);
            dev.setManifestacion(DevolucionSolicitud.MANIFIESTO);
            dev.setLiberacionHabilitada(LIBERACION_HABILITADA);
            dev.setNuevoRegistro(true);
            solicitud.getDevolucionesSolicitadas().add(dev);

        }

        // Guardamos la Solicitud
        solicitud = devolucionService.saveOrUpdateSolicitudDevolucionCodigo(solicitud);
        devolucionDatos.setListaDevoluciones(solicitud.getDevolucionesSolicitadas());

        // test end
        // devolucionDatos.setListaDevoluciones(nuevaLista);
        if (devolucionDatos.getListaDevoluciones() != null || !devolucionDatos.getListaDevoluciones().isEmpty()) {
            log.debug("LISTA DEVOLUCIONES TEMP ==> " + devolucionDatos.getListaDevoluciones());
        } else {
            MensajesBean.addErrorMsg(
                    MSG_ID, "El Proveedor no cuenta con Codigo de Identificacion Asignado.", "");
        }
    }

    public void agregarDevolucion() {
        log.debug("Entra a agregarDevolucion.........................");
        listaLiberacionActual.clear();
        if(!implementacionInmediata && fechaImplementacion.compareTo(new Date())<=0){
            MensajesBean.addErrorMsg(MSG_ID, "La fecha de implementación programada no puede ser igual o inferior al día actual.", "");
            return;
        }
        List<DevolucionSolicitud> seleccionTabla = multiSelectionManager.getSeleccionTabla();


        List<DevolucionSolicitud> listaLiberacion = solicitud.getDevolucionesSolicitadas(); ///
        // Si ya existe el registro con el codigo Id Activo, codigo asignado,
        // pero no cuenta con datos completos de resumen.
        if (listaLiberacion != null) {
            listaLiberacion.stream().forEach(cLib -> {
                //revisamos si esta seleccionado en la lista, si si aplicamos ajustes
                if(seleccionTabla.contains(cLib)) {
                    cLib.setFechaImplementacion(fechaImplementacion);
                    cLib.setTiempoImplementacion(Integer.parseInt(periodoImplementacion));
                    if (!periodoReserva.equals("0")) {
                        cLib.setTiempoReserva(Integer.parseInt(periodoReserva));
                        cLib.setFechaReserva(new Date());
                        cLib.setFechaDevolucion(fechaFinReserva);
                        cLib.setFechaInicioReserva(fechaInicioReserva);
                        cLib.setFechaFinReserva(fechaFinReserva);
                    } else {
                        cLib.setTiempoReserva(null);
                        cLib.setFechaReserva(null);
                        cLib.setFechaDevolucion(null);
                        cLib.setFechaInicioReserva(null);
                        cLib.setFechaFinReserva(null);
                    }
                }


            });

            devolucionDatos.setListaDevolucionesHabilitadas(listaLiberacion);

        }
        else{
            MensajesBean.addErrorMsg(MSG_ID, "No hay ninguna liberación para asignar fechas", "");
            return;
        }


        limpiarPeriodoReserva();
    }



    private List<DevolucionSolicitud> busquedaDevolucionActual(BigDecimal codigoSelect, BigDecimal pstId) {
        listaLiberacionActual = devolucionService.getCodigosIdentificacionByCodeAndPstDos(
                codigoSelect, ESTADO_CODIGO_ID, pstId);
        return listaLiberacionActual;
    }

    /** Método invocado al pulsar sobre el botón Eliminar. */
    public DevolucionSolicitud seleccionDevolucion(DevolucionSolicitud devolucionSolicitud) {
        log.debug("Devolucion seleccionada: " + devolucionSolicitud);
        return devolucionSolicitada = devolucionSolicitud;
    }

    /** Método invocado al pulsar sobre el botón eliminar 'Aceptar' en la tabla de Devoluciones seleccionadas. */
    public void eliminarDevolucion() {
        log.debug("Inicia eliminarDevolucion...");

        try {
            if (devolucionSolicitada != null) {
                if(devolucionService.deleteDevolucionSolicitud(devolucionSolicitada)){
                    log.debug("Devolucion a Eliminar: " + devolucionSolicitada.getId());
                    // Actualiza lista devolucionActual
                    devolucionDatos.getListaDevolucionesHabilitadas().remove(devolucionSolicitada);
                    solicitud.getDevolucionesSolicitadas().remove(devolucionSolicitada);
                    MensajesBean.addInfoMsg(MSG_ID, "Se eliminó la liberación!", "");
                }

            }
        } catch (Exception e) {
            log.error("Error inesperado", e);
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
            StringBuffer str = new StringBuffer();
            str.append(MensajesBean.getTextoResource("manual.generales.exito.guardar")).append(" ");
            str.append(solicitud.getId());
            MensajesBean.addInfoMsg(MSG_ID, str.toString(), "");
        }
    }

    public void limpiarBusqueda() {
        devolucionDatos = new DevolucionLibCiDpDatos();
        codigoTx = null;
        limpiarPeriodoReserva();
    }

    /** Resetea los campos del periodo de reserva. */
    private void limpiarPeriodoReserva() {
        periodoReserva = PERIODO_BASE_RESERVA;
        tiempoPeriodoReserva = PERIODO_RESERVA_DIAS;
        this.actualizarFechaFinReserva();
    }

    /** Método invocado al pulsar sobre fecha de implementación. */
    public void actualizarFechaFinReserva() {

        // Las validaciones client-side nos aseguran que llegue un valor entero positivo
        int intReserva = Integer.parseInt(this.periodoReserva);

        if (intReserva == 0) {

            // siempre van a ser un dia despues de la fecha de implementación
            fechaInicioReserva = null;
            fechaFinReserva = null;

        } else if (intReserva > 0) {

            fechaInicioReserva = FechasUtils.calculaFecha(fechaImplementacion, 1, 0, 0);

            if (tiempoPeriodoReserva.equals(PERIODO_RESERVA_DIAS)) {
                // Perido de reserva indicado en días.
                // Se le suma 1 porque el periodo de reserva siempre va a ser un día despues de la fecha de
                // implementación/liberación
                fechaFinReserva = FechasUtils.calculaFecha(fechaImplementacion, intReserva, 0, 0);
            } else {
                // Perido de reserva indicado en meses.
                fechaFinReserva = FechasUtils.calculaFecha(fechaImplementacion, 0, intReserva, 0);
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
        log.debug("Entro en actualizarFechaImplementacion..........................................................");
        // Las validaciones client-side nos aseguran que llegue un valor entero positivo
        int intPeriodo = Integer.parseInt(this.periodoImplementacion);
        if (intPeriodo == 0) {
            implementacionInmediata = false;
            log.debug("Implementacion inmediata: " + implementacionInmediata);
            inicializarFechaImplementacion();
        } else if (intPeriodo > 0) {
            if (tipoPeriodoImplementacion.equals(TIPO_PERIODO_IMPLEMENTACION_DIAS)) {
                // Implementación indicada en días
                fechaImplementacion = FechasUtils.calculaFecha(intPeriodo, 0, 0);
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

    /** Método invocado al pulsar sobre el botón de implementación inmediata. */
    public void inicializarFechaImplementacion() {
        if (implementacionInmediata) {

            this.fechaImplementacion = FechasUtils.getFechaHoy();
            this.tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            this.periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
            this.fechaImplCalendario = false;

            this.periodoReserva = PERIODO_BASE_RESERVA;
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
            this.tiempoPeriodoReserva = PERIODO_RESERVA_DIAS;
            this.fechaInicioReserva = FechasUtils.calculaFecha(2, 0, 0);
            this.fechaFinReserva = FechasUtils.calculaFecha(2, 0, 0);
        }

        // Actualizamos las fechas del Periodo de Cuarentena.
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
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Valida la fecha de Implementación. */
    public void validarFechaImpl() {
        try {
            // La fecha de implementación programada siempre es a partir de mañana.
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_MONTH, 1);

            if (fechaImplementacion == null) {
                fechaImplementacion = calendar.getTime();
            } else {
                if (fechaImplementacion.before(calendar.getTime())) {
                    MensajesBean.addErrorMsg(MSG_ID,
                            "La fecha de implementación programada no puede ser igual o inferior al día actual.", "");
                    fechaImplementacion = calendar.getTime();
                }
            }
        } catch (Exception e) {
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    @Override
    public boolean isAvanzar() {
        log.debug("Inicio isAvanzar............." + this.isTabHabilitado());
        boolean resultado = false;

        if (this.isTabHabilitado()) {
            //revisamos si la solicitud está terminadada
            if(!solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)){
              if(this.aplicarLiberacion()){
                  resultado=true;
              }
              else{
                  resultado=false;
                  this.setSummaryError(MensajesBean.getTextoResource("error.avanzar"));
              }

            }
            else{
                resultado=true;
            }
        }

        log.debug("Resultado para avanzar: " + resultado);

        return resultado;
    }

    /**
     * Aplica las devoluciones seleccionadas por el usuario.
     */
    public boolean aplicarLiberacion()  {
        try {
            if (guardarCambios()) {
                devolucionService.applyDevolucionesSolicitadasYActualizaEstatusSolicitud(solicitud);
                List<DevolucionSolicitud> saved = devolucionService.getDevolucionesLiberacionSolicitadas(solicitud.getId());
                solicitud.setDevolucionesSolicitadas(saved);
                devolucionDatos.setListaDevoluciones(saved);
                devolucionDatos.setListaDevolucionesHabilitadas(saved);

                EstadoSolicitud estFin = new EstadoSolicitud();
                estFin.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
                solicitud.setEstadoSolicitud(estFin);
                ((SolicitudDevolucionCodId) getWizard().getSolicitud()).setEstadoSolicitud(estFin);
                habilita = true;

                MensajesBean.addInfoMsg(
                        MSG_ID, "Se aplicó la liberación exitosamente.", "");
                return true;

            }
        }
        catch (Exception e){
            return false;
        }
        return false;
    }

    /**
     * Guarda los cambios realizados hasta el momento en el trámite.
     */
    private boolean guardarCambios() {
        log.debug("Entro en guardarCambios.........");
        boolean isSave = false;
        try {
            if(guardaDevolucionFinal()) {
                log.debug("GUARDADA ==> " + solicitud.toString());
                // Asociamos la nueva instancia de solicitud al Wizard
                this.getWizard().setSolicitud(solicitud);
                isSave = true;
            }
        } catch (Exception e) {
            isSave = false;
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
        return isSave;
    }

    private boolean guardaDevolucionFinal() {
        boolean checkIfHasAtLeastImpDate= solicitud.getDevolucionesSolicitadas()
                .stream().filter(dev->dev.getFechaImplementacion()==null).collect(Collectors.toList())
                .size()==0;
        if(solicitud.getDevolucionesSolicitadas().size()==0){
            MensajesBean.addInfoMsg(
                    MSG_ID, "No existe ninguna devolución", "");
            return false;
        }
        if(checkIfHasAtLeastImpDate){
            solicitud.getDevolucionesSolicitadas().forEach(dev->{
                    devolucionService.guardarLiberacionFaltante(dev);
                    dev.setNuevoRegistro(false);
                    });
            MensajesBean.addInfoMsg(
                    MSG_ID, "Se guardo la liberacion exitosamente.", "");
            return true;
        }
        else{
            MensajesBean.addInfoMsg(
                    MSG_ID, "Almenos una devolución no tiene fecha de implementación.", "");
            return false;
        }

    }


    @Override
    public void actualizaCampos() {
        log.debug("ENTRO en actualizaCampos................");
        // La solicitud del Wizard ha cambiado de instancia desde que se generó en
        // el constructor. Es necesario actualizar la referecnia en el tab.
        solicitud = (SolicitudDevolucionCodId) getWizard().getSolicitud();
        log.debug("solicitudTAB=> " + solicitud);
        iniciarValores();
        if(solicitud.getIdTramiteControl()==null){
            List<DevolucionSolicitud> devSol = devolucionService.getDevolucionesLiberacionSolicitadas(solicitud.getId());
            if(!devSol.isEmpty()){
                codigoTx=devSol.get(0).getCodigosPst().getCodigo().toString();
            }

        }

        try {

            if (solicitud.getDevolucionesSolicitadas() != null) {

                log.error("Es registro nuevo: " + solicitud.getDevolucionesSolicitadas().get(0).isNuevoRegistro());
                if (!solicitud.getDevolucionesSolicitadas().get(0).isNuevoRegistro()) {
                    List<DevolucionSolicitud> habilitadas = solicitud.getDevolucionesSolicitadas()
                            .stream().filter(c -> c.getLiberacionHabilitada().equals(LIBERACION_HABILITADA)).collect(Collectors.toList());
                    devolucionDatos.setListaDevoluciones(habilitadas);
                    devolucionDatos.setListaDevolucionesHabilitadas(habilitadas);

                }

                devolucionDatos.setProveedor(solicitud.getProveedorSolicitante());
                log.debug("PROVEEDOR ==> " + devolucionDatos.getProveedor());
            }

        } catch (Exception ex) {
            log.error(ex.getLocalizedMessage());
        }

    }

    /**
     * Método para inicializar las variables o parametros de uso del tab.
     */
    private void iniciarValores() {
        devolucionDatos = new DevolucionLibCiDpDatos();
        devolucionSolicitada = new DevolucionSolicitud();
        desacAplicarDevCodigo = true;
        desacBotonSelect = false;
        listaLiberacionActual = new ArrayList<DevolucionSolicitud>();
        codigoSend = null;
        codigoTx = null;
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

            // Fraccionamiento habilitado solamente si no hay multiselección.
            tablaHabilitada = !(multiSelectionManager.size() > 1);
            usarPorFraccion = (usarPorFraccion && tablaHabilitada);
        } catch (Exception e) {
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    @Override
    public void resetTab() {
        log.debug("Inicializa Reset Tabs Dos");
        if (this.isIniciado()) {
            codigoTx = null;
            codigoSend = null;
            listaLiberacionActual.clear();
            implementacionInmediata = true;
            fechaImplementacion = new Date();
            periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
            fechaImplCalendario = true;
            tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
            periodoReserva = PERIODO_BASE_RESERVA;
            tiempoPeriodoReserva = PERIODO_RESERVA_DIAS;
            devolucionSolicitada = null;
            fechaInicioReserva = FechasUtils.calculaFecha(1, 0, 0);
            fechaFinReserva = FechasUtils.calculaFecha(1, 0, 0);
        }
    }

    public SolicitudDevolucionCodId getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(SolicitudDevolucionCodId solicitud) {
        this.solicitud = solicitud;
    }

    public DevolucionSolicitud getDevolucionSolicitada() {
        return devolucionSolicitada;
    }

    public void setDevolucionSolicitada(DevolucionSolicitud devolucionSolicitada) {
        this.devolucionSolicitada = devolucionSolicitada;
    }

    public DevolucionLibCiDpDatos getDevolucionDatos() {
        return devolucionDatos;
    }

    public void setDevolucionDatos(DevolucionLibCiDpDatos devolucionDatos) {
        this.devolucionDatos = devolucionDatos;
    }

    public int getRegistroPorPagina() {
        return registroPorPagina;
    }

    public void setRegistroPorPagina(int registroPorPagina) {
        this.registroPorPagina = registroPorPagina;
    }

    public boolean isDesacBotonSelect() {
        return desacBotonSelect;
    }

    public void setDesacBotonSelect(boolean desacBotonSelect) {
        this.desacBotonSelect = desacBotonSelect;
    }

    public boolean isDesacAplicarDevCodigo() {
        return desacAplicarDevCodigo;
    }

    public void setDesacAplicarDevCodigo(boolean desacAplicarDevCodigo) {
        this.desacAplicarDevCodigo = desacAplicarDevCodigo;
    }

    public Date getFechaImplementacion() {
        return fechaImplementacion;
    }

    public void setFechaImplementacion(Date fechaImplementacion) {
        this.fechaImplementacion = fechaImplementacion;
    }

    public String getTipoPeriodoImplementacion() {
        return tipoPeriodoImplementacion;
    }

    public void setTipoPeriodoImplementacion(String tipoPeriodoImplementacion) {
        this.tipoPeriodoImplementacion = tipoPeriodoImplementacion;
    }

    public String getPeriodoImplementacion() {
        return periodoImplementacion;
    }

    public void setPeriodoImplementacion(String periodoImplementacion) {
        this.periodoImplementacion = periodoImplementacion;
    }

    public boolean isFechaImplCalendario() {
        return fechaImplCalendario;
    }

    public void setFechaImplCalendario(boolean fechaImplCalendario) {
        this.fechaImplCalendario = fechaImplCalendario;
    }

    public boolean isImplementacionInmediata() {
        return implementacionInmediata;
    }

    public void setImplementacionInmediata(boolean implementacionInmediata) {
        this.implementacionInmediata = implementacionInmediata;
    }

    public String getPeriodoReserva() {
        return periodoReserva;
    }

    public void setPeriodoReserva(String periodoReserva) {
        this.periodoReserva = periodoReserva;
    }

    public String getTiempoPeriodoReserva() {
        return tiempoPeriodoReserva;
    }

    public void setTiempoPeriodoReserva(String tiempoPeriodoReserva) {
        this.tiempoPeriodoReserva = tiempoPeriodoReserva;
    }

    public Date getFechaInicioReserva() {
        return fechaInicioReserva;
    }

    public void setFechaInicioReserva(Date fechaInicioReserva) {
        this.fechaInicioReserva = fechaInicioReserva;
    }

    public Date getFechaFinReserva() {
        return fechaFinReserva;
    }

    public void setFechaFinReserva(Date fechaFinReserva) {
        this.fechaFinReserva = fechaFinReserva;
    }

    public MultiSelectionOnLazyModelManager<DevolucionSolicitud> getMultiSelectionManager() {
        return multiSelectionManager;
    }

    public void setMultiSelectionManager(MultiSelectionOnLazyModelManager<DevolucionSolicitud> multiSelectionManager) {
        this.multiSelectionManager = multiSelectionManager;
    }

    public boolean isTablaHabilitada() {
        return tablaHabilitada;
    }

    public void setTablaHabilitada(boolean tablaHabilitada) {
        this.tablaHabilitada = tablaHabilitada;
    }

    public boolean isUsarPorFraccion() {
        return usarPorFraccion;
    }

    public void setUsarPorFraccion(boolean usarPorFraccion) {
        this.usarPorFraccion = usarPorFraccion;
    }

    public String getCodigoTx() {
        return codigoTx;
    }

    public void setCodigoTx(String codigoTx) {
        this.codigoTx = codigoTx;
    }

    public List<DevolucionSolicitud> getListaLiberacionActual() {
        return listaLiberacionActual;
    }

    public void setListaLiberacionActual(List<DevolucionSolicitud> listaLiberacionActual) {
        this.listaLiberacionActual = listaLiberacionActual;
    }

    public boolean isHabilita() {
        return habilita;
    }

    public void setHabilita(boolean habilita) {
        this.habilita = habilita;
    }
}
