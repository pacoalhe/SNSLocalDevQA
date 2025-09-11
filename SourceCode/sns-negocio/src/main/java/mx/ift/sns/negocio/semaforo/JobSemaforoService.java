package mx.ift.sns.negocio.semaforo;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.OptimisticLockException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.semaforo.ICalculoSemaforoDao;
import mx.ift.sns.modelo.calendario.CatalogoCalendar;
import mx.ift.sns.modelo.constants.SemaforoConstant;
import mx.ift.sns.modelo.semaforo.CalculoDiasSemaforo;
import mx.ift.sns.modelo.semaforo.CalculoSolicitudSemaforo;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.calendario.ICalendarioService;

/**
 * Servicio de configuacion de Semaforo.
 */
@Stateless(name = "JobSemaforoService", mappedName = "JobSemaforoService")
@Remote(IJobSemaforoService.class)
public class JobSemaforoService implements IJobSemaforoService {

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(JobSemaforoService.class);

    public static final Integer PORCEN = new Integer(100);
    public static final Integer VARIACION = new Integer(1);

    public static final Integer HOUR_TIMER_INIT = new Integer(4);
    public static final Integer MINUTES_TIMER_INIT = new Integer(30);

    public static final Integer HOUR_TIMER = new Integer(4);
    public static final Integer MINUTES_TIMER = new Integer(45);

    /** Localización en Castellano. */
    private static Locale localeES = new Locale("es", "ES");
    /** Parseador de fechas con formato simple. */
    private static SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", localeES);

    /** DAO de calculo de config semaforo. */
    @Inject
    private ICalculoSemaforoDao calculoSemaforoDao;

    /** DAO de calculo solicitud semaforo. */
    // @Inject
    // private ICalculoSolicitudSemaforoDao calculoSolicitudSemaforoDao;

    private CalculoDiasSemaforo calculoSemaforo;

    private List<CalculoDiasSemaforo> listConfigToProcess;

    private List<Solicitud> listSolicitudesConfigToProcess;

    private CalculoSolicitudSemaforo calculoSolicitudSemaforo;

    private List<CalculoSolicitudSemaforo> listConfigToSolicitudSemaforo;

    /** Servicio de Semaforos. */
    @EJB(name = "SemaforoService")
    private ISemaforoService semaforoService;

    /** Servicio de Calendario. */
    @EJB(mappedName = "CalendarioService")
    private ICalendarioService calendarioService;

    public JobSemaforoService() {
        calculoSemaforo = new CalculoDiasSemaforo();
        calculoSolicitudSemaforo = new CalculoSolicitudSemaforo();
    }

    @Override
    public void procesoGeneraCalculoInicial() {
        log.debug("PROC #1. GENERAR CALCULO INICIAL.......................................!");

        if (!(listConfigToProcess == null)) {
            listConfigToProcess.clear();
        }

        boolean haySemaforosActivos = calculoSemaforoDao.haySemaforosConfigurados();

        listConfigToProcess = calculoSemaforoDao.listaConfigDias(SemaforoConstant.SEMAFORO_HABILITADO);

        if (haySemaforosActivos) {

            calculoSolicitudSemaforo = new CalculoSolicitudSemaforo();

            for (CalculoDiasSemaforo calculoDiasSemaforo : listConfigToProcess) {

                if (calculoDiasSemaforo != null) {

                    List<Solicitud> solicitudesAgregar = calculoSemaforoDao.getSolicitudesSemaforoByTipoSolicitud(
                            calculoDiasSemaforo.getConfiguraSemaforo().getTipoSolicitud().getCdg());

                    // List<Solicitud> solicitudesAgregar = calculoSemaforoDao.getSolicitudesSemaforoPendientes();

                    for (Solicitud solicitud : solicitudesAgregar) {

                        if (solicitud.getCalculoSolicitudSemaforo() == null) {

                            calculoSolicitudSemaforo.setBandColor(SemaforoConstant.VALOR_COLOR_DEFAULT);
                            calculoSolicitudSemaforo.setSolicitud(solicitud);
                            calculoSolicitudSemaforo.setCalculoDiasSemaforo(calculoDiasSemaforo);

                            String colorValue = calculoSolicitudSemaforo.getBandColor();

                            if (calculoSolicitudSemaforo != null && colorValue != null) {

                                boolean hayCalculoPrevio = calculoSemaforoDao.existeCalculoPrevio(solicitud.getId());

                                if (hayCalculoPrevio == false) {

                                    CalculoSolicitudSemaforo calculoAdded = semaforoService.saveSolicitudSemaforo(
                                            calculoSolicitudSemaforo);

                                    log.debug(
                                            "Se genero el Calculo Inicial para Calculo Dias ==> "
                                                    + calculoSemaforo.getCalculoId() + ", con Solicitud: "
                                                    + solicitud.getId());

                                    if (calculoAdded != null) {
                                        log.debug(
                                                "Se genero el Calculo ==> "
                                                        + calculoAdded.getCalculoSolicitudId() + ", con Solicitud: "
                                                        + solicitud.getId());

                                        log.debug(
                                                "Calculo Solicitud Añadido ==> " + calculoAdded.getCalculoSolicitudId());
                                        if (solicitud.getId() != null) {
                                            try {
                                                calculoSemaforoDao.updateCalculoSolicitudToSolicitud(solicitud,
                                                        calculoAdded); // added
                                                // log.debug(
                                                // "Solicitud Modificada ==> " + solicitud.getId());
                                            } catch (OptimisticLockException ex) {
                                                log.debug("La solicitud no pudo ser afectada...");
                                            }
                                        }
                                    }

                                }

                                // calculoSemaforoDao.updateCalculoSolicitudToSolicitud(solicitud,
                                // calculoSolcitudSemaforo);
                                // log.debug("Solicitud configurada...........................!");
                            }

                        }
                        // log.debug("Solicitud Semaforo #: " + solicitud.getId() + "... Total: "
                        // + solicitudesAgregar.size());
                    }
                }

            }

        }
    }

    @Override
    public void getDiasTramiteConfig() throws ParseException {
        log.debug("PROC #2. AGREGAR LA FECHA DE CONFIGURACION TEMP.................................!");

        if (!(listSolicitudesConfigToProcess == null)) {
            listSolicitudesConfigToProcess.clear();
        }

        listSolicitudesConfigToProcess = calculoSemaforoDao.getSolicitudesSemaforoToConfig();

        if (listSolicitudesConfigToProcess != null) {
            for (Solicitud sol : listSolicitudesConfigToProcess) {

                if (sol.getId() != null) {

                    CalculoSolicitudSemaforo solictudSemaforoConfig = calculoSemaforoDao
                            .getCalculoSolicitudSemaforo(sol.getCalculoSolicitudSemaforo().getCalculoSolicitudId());

                    if (solictudSemaforoConfig != null) {

                        CalculoDiasSemaforo calculoDiasSemaforo = calculoSemaforoDao
                                .getSemaforoToSolicitudDisponible(
                                        solictudSemaforoConfig.getCalculoDiasSemaforo().getCalculoId());

                        calculoSolicitudSemaforo = solictudSemaforoConfig;

                        try {
                            Integer diasConfigurados = calculoDiasSemaforo.getTotalDiasConfigurados();
                            if (!(diasConfigurados == null)) {
                                Calendar calendar = Calendar.getInstance();
                                calendar.setTime(sol.getFechaSolicitud());
                                calendar.add(Calendar.DAY_OF_YEAR, diasConfigurados);
                                Date fechaTempSimple = sdf.parse(sdf.format(calendar.getTime()));

                                log.debug("Fecha Solicitud: " + sol.getFechaSolicitud()
                                        + " ...................................!");
                                log.debug("Fecha Temp a Insertar: " + fechaTempSimple
                                        + " ...................................!");
                                calculoSemaforoDao.addFechaConfiguracionCalculada(
                                        calculoSolicitudSemaforo, fechaTempSimple);
                            }

                        } catch (Exception pe) {
                            log.debug("Error al procesar fecha configuracion temp.");
                        }

                    }

                }
            }

        }

    }

    @Override
    public void getTotalDiasTramiteConfig() throws ParseException {
        log.debug("PROC #3. CALCULAR LA FECHA DE CONFIGURACION FINAL..................................!");

        if (!(listSolicitudesConfigToProcess == null)) {
            listSolicitudesConfigToProcess.clear();
        }

        listSolicitudesConfigToProcess = calculoSemaforoDao.getSolicitudesSemaforoToConfigFechaFinal();
        for (Solicitud solicitud : listSolicitudesConfigToProcess) {

            if (!(solicitud.getCalculoSolicitudSemaforo().getCalculoSolicitudId() == null)) {
                CalculoSolicitudSemaforo solictudSemaforoConfig = calculoSemaforoDao
                        .getCalculoSolicitudSemaforo(solicitud.getCalculoSolicitudSemaforo().getCalculoSolicitudId());

                if (solictudSemaforoConfig != null) {

                    try {
                        Date fechaSolicitud = solicitud.getFechaSolicitud();
                        Date fechaConfigTemp = solictudSemaforoConfig.getFechaConfiguradaTemp();

                        Calendar fechaInicio = Calendar.getInstance();
                        fechaInicio.setTime(fechaSolicitud);

                        Calendar fechaFin = Calendar.getInstance();
                        fechaFin.setTime(fechaConfigTemp);

                        List<Date> dateList = new ArrayList<>();

                        List<CatalogoCalendar> catalogoDiasInhabiles = calculoSemaforoDao.getListCatalogoDiasInhabiles();

                        for (CatalogoCalendar catalogoCalendar : catalogoDiasInhabiles) {
                            dateList.add(catalogoCalendar.getDiaInhabil());
                            // listaDiasInhabilesCurrentYear(dateList);
                            // listaDiasInhabilesYear24(dateList);
                        }

                        log.debug("Lista deias generada: " + dateList);

                        if (fechaInicio.before(fechaFin)) {

                            int differenceDays = 0;
                            boolean diaHabil = false;

                            differenceDays = procesaDiasInabiles(fechaInicio, fechaFin, dateList, differenceDays,
                                    diaHabil);

                            log.debug("Dias Inhabiles: " + differenceDays);

                            Integer diasConfig = solictudSemaforoConfig.getCalculoDiasSemaforo()
                                    .getTotalDiasConfigurados();

                            // Si hay dias inhabiles dentro del rango de fechas entre: fechaSolicitud y
                            // fechaConfigTemp, se modifica el valor calculado.
                            if (differenceDays > 0) {
                                Integer total = differenceDays + diasConfig;
                                Calendar calendar = Calendar.getInstance();
                                calendar.setTime(solicitud.getFechaSolicitud());
                                calendar.add(Calendar.DAY_OF_YEAR, total);
                                Date fechaFinal = sdf.parse(sdf.format(calendar.getTime()));

                                log.debug("Dias Inhabiles + diasConfigFinal: " + total);

                                calculoSemaforoDao.addFechaConfiguracionFinal(
                                        solictudSemaforoConfig, fechaFinal);
                            }

                        }

                    } catch (Exception pe) {
                        log.debug("Error al procesar fecha configuracion temp.");
                    }

                }
            }
        }
    }

    // se realiza el proceso nuevamente hasta eliminar dias inhabiles sobrantes despues del cualculo aproximado.
    // Duplicar este metodo, cambiarle de nombre, se va acalcular a partir de fecha temp a fecha final en caso de que
    // queden dias inhabiles restantes
    @Override
    public void getTotalDiasSobrantesConfig() throws ParseException {
        log.debug("PROC #3.1 RE CALCULAR LA FECHA DE CONFIGURACION FINAL..................................!");

        if (!(listSolicitudesConfigToProcess == null)) {
            listSolicitudesConfigToProcess.clear();
        }

        listSolicitudesConfigToProcess = calculoSemaforoDao.getSolicitudesSemaforoToConfigDiasResultantes();
        for (Solicitud solicitud : listSolicitudesConfigToProcess) {

            if (solicitud.getId() != null) {
                CalculoSolicitudSemaforo solictudSemaforoConfig = calculoSemaforoDao
                        .getCalculoSolicitudSemaforo(solicitud.getCalculoSolicitudSemaforo().getCalculoSolicitudId());

                if (solictudSemaforoConfig != null) {
                    // CalculoDiasSemaforo calculoDiasSemaforo = calculoSemaforoDao.getSemaforoToSolicitudDisponible(
                    // solictudSemaforoConfig.getCalculoDiasSemaforo().getCalculoId());

                    try {
                        Date fechaConfigPreEstablecida = solictudSemaforoConfig.getFechaConfiguradaTemp();
                        Date fechaConfigFinalTemp = solictudSemaforoConfig.getFechaFinalConfigurada();

                        Calendar fechaInicio = Calendar.getInstance();
                        fechaInicio.setTime(fechaConfigPreEstablecida);

                        Calendar fechaFin = Calendar.getInstance();
                        fechaFin.setTime(fechaConfigFinalTemp);

                        List<Date> dateList = new ArrayList<>();

                        List<CatalogoCalendar> catalogoDiasInhabiles = calculoSemaforoDao.getListCatalogoDiasInhabiles();

                        for (CatalogoCalendar catalogoCalendar : catalogoDiasInhabiles) {
                            dateList.add(catalogoCalendar.getDiaInhabil());
                        }

                        log.debug("Lista deias generada: " + dateList);

                        if (fechaInicio.before(fechaFin)) {

                            int differenceDays = 0;
                            boolean diaHabil = false;

                            differenceDays = procesaDiasInabiles(fechaInicio, fechaFin, dateList, differenceDays,
                                    diaHabil);

                            log.debug("Dias Inhabiles: " + differenceDays);

                            // Si hay dias inhabiles dentro del rango de fechas entre: fechaConfigTemp y
                            // fechaConfigFinal, se modifica el valor calculado.
                            if (differenceDays > 0) {
                                Integer diasInhailesRestantes = differenceDays;
                                Calendar calendar = Calendar.getInstance();
                                calendar.setTime(solictudSemaforoConfig.getFechaFinalConfigurada());
                                calendar.add(Calendar.DAY_OF_YEAR, diasInhailesRestantes);
                                Date fechaFinal = sdf.parse(sdf.format(calendar.getTime()));

                                log.debug("Dias Inhabiles restantes: " + diasInhailesRestantes);

                                // log.debug("FECHA FINAL ACTUAL --> TEMP ==> "
                                // + solictudSemaforoConfig.getFechaFinalConfigurada());
                                // calculoSemaforoDao.addFechaConfiguracionCalculada(
                                // calculoSolicitudSemaforo, solictudSemaforoConfig.getFechaFinalConfigurada());

                                Date fechaFinalConfig = solictudSemaforoConfig.getFechaFinalConfigurada();
                                log.debug("FECHA FINAL ACTUAL --> TEMP ==> "
                                        + fechaFinalConfig);

                                // calculoSemaforoDao.addFechaConfiguracionCalculada(
                                // calculoSolicitudSemaforo, fechaFinalConfig);

                                calculoSemaforoDao.addFechaConfiguracionCalculada(
                                        solictudSemaforoConfig, fechaFinalConfig);

                                log.debug("FECHA FINAL A INSERTAR ==> " + fechaFinal);
                                calculoSemaforoDao.addFechaConfiguracionFinal(
                                        solictudSemaforoConfig, fechaFinal);
                            }

                        }

                    } catch (Exception pe) {
                        log.debug("Error al procesar fecha configuracion.");
                    }

                }
            }
        }
    }

    private int procesaDiasInabiles(Calendar fechaInicio, Calendar fechaFin, List<Date> dateList, int differenceDays,
            boolean diaHabil) {
        while (fechaInicio.before(fechaFin)) {

            if (!(dateList.isEmpty()) || !(dateList == null)) {
                for (Date fecha : dateList) {
                    Date fechaInhabil = fechaInicio.getTime();
                    if (fechaInicio.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY
                            && fechaInicio.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY
                            && !fechaInhabil.equals(fecha)) {
                        diaHabil = true;
                    } else {
                        diaHabil = false;
                        break;
                    }
                }

            }

            if (diaHabil == false) {
                differenceDays++;
            }
            fechaInicio.add(Calendar.DATE, 1);
        }
        return differenceDays;
    }

    @Override
    public void procesaCalculoDiasRest() {
        log.debug("PROC #4. CALCULAR LOS DIAS RESTANTES CONFIGURADOS TEMP.................................!");
        if (!(listConfigToProcess == null)) {
            listConfigToProcess.clear();
        }

        listConfigToProcess = calculoSemaforoDao.listaConfigDias(SemaforoConstant.SEMAFORO_HABILITADO);
        for (CalculoDiasSemaforo calculoDiasSemaforo : listConfigToProcess) {
            calculoSemaforo = calculoDiasSemaforo;

            Integer totalDiasConfig = calculoSemaforo.getTotalDiasConfigurados();
            Integer totalDiasTempAux;

            if (calculoSemaforo != null) {
                listConfigToSolicitudSemaforo = calculoSemaforoDao
                        .getCalculoSolicitudesSemaforos(calculoSemaforo.getCalculoId());

                for (CalculoSolicitudSemaforo calculoSolicitudSem : listConfigToSolicitudSemaforo) {
                    Integer totalDiasConfigTemp = calculoSolicitudSem.getDiasConfiguradosTemp();

                    if (totalDiasConfigTemp == null) {
                        totalDiasConfigTemp = 0;
                        // totalDiasConfigTemp = totalDiasConfig - VARIACION;
                        totalDiasConfigTemp = totalDiasConfigTemp + VARIACION;

                        if (totalDiasConfigTemp != null) {
                            log.debug("Total dias config temporal: " + totalDiasConfigTemp);
                        }

                        calculoSemaforoDao.actualizaConfigDiasTemp(calculoSolicitudSem, totalDiasConfigTemp);

                        log.debug("Total dias config temporal actual: " + totalDiasConfigTemp);

                    } else if (totalDiasConfigTemp > 0 && totalDiasConfigTemp <= totalDiasConfig) {
                        // totalDiasTempAux = totalDiasConfigTemp - VARIACION;
                        totalDiasTempAux = totalDiasConfigTemp + VARIACION;
                        calculoSemaforoDao.actualizaConfigDiasTemp(calculoSolicitudSem, totalDiasTempAux);
                        log.debug("Total dias config temporal actual: " + totalDiasTempAux);

                        // } else if (totalDiasConfigTemp == 0) {
                    } else if (totalDiasConfigTemp == totalDiasConfig) {
                        log.error("El plazo de dias configurados expiro!");
                    }
                }

            } else {
                log.error("Error al realizar la operacion!");
            }

        }
    }

    @Override
    public void procesaCalculoPorcTemp() throws ParseException {
        log.debug("PROC #5. CALCULAR EL PORCENTAJE TEMP.................................!");

        if (!(listConfigToProcess == null)) {
            listConfigToProcess.clear();
        }

        // listConfigToProcess = calculoSemaforoDao.listaConfigPorcTemp();
        listConfigToProcess = calculoSemaforoDao.listaConfigDias(SemaforoConstant.SEMAFORO_HABILITADO);
        for (CalculoDiasSemaforo calculoDiasSemaforo : listConfigToProcess) {
            // if (calculoSemaforo.getPorcentajeTemporal() == null|| calculoSemaforo.getPorcentajeTemporal() > 0) {
            if (calculoDiasSemaforo != null) {
                Integer porcDefault = calculoDiasSemaforo.getPorcentajeAlta();
                Integer diasConfig = calculoDiasSemaforo.getTotalDiasConfigurados();

                if (!(listConfigToSolicitudSemaforo == null)) {
                    listConfigToSolicitudSemaforo.clear();
                }

                listConfigToSolicitudSemaforo = calculoSemaforoDao
                        .getCalculoPorcentSolicitudesSemaforos(calculoDiasSemaforo.getCalculoId());

                for (CalculoSolicitudSemaforo calculoSolicitudSem : listConfigToSolicitudSemaforo) {

                    DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy", localeES);
                    String hoy = formatter.format(new Date());
                    Date toDay = sdf.parse(hoy);

                    Integer porcTemp = calculoSolicitudSem.getPorcentajeTemp();
                    if (porcTemp == null || porcTemp > 0 || porcTemp < 100) {
                        Integer diasTemp = calculoSolicitudSem.getDiasConfiguradosTemp();
                        log.debug("Total Dias Temp ========> " + diasTemp);

                        Integer porcTempAux = porcTemp;
                        porcTempAux = diasTemp * porcDefault / diasConfig;

                        if (!(porcTemp == null)) {
                            log.debug("El % de " + diasTemp + " es: " + porcTemp);
                        }

                        calculoSemaforoDao.actualizaConfigPorcTemp(calculoSolicitudSem, porcTempAux);
                        log.debug("El nuevo % de " + diasTemp + " es: " + porcTempAux);

                    } else if (porcTemp == 100 || toDay.after(calculoSolicitudSem.getFechaFinalConfigurada())) {
                        log.error("El plazo de dias configurados expiro!");
                    }
                }

            }

        }

    }

    @Override
    public void procesaCalculoConfigColor() {
        log.debug(
                "PROC #6. CALCULAR EL COLOR DEL SEMAFORO EN BASE AL PORCENTAGE TEMP.................................!");

        if (!(listConfigToProcess == null)) {
            listConfigToProcess.clear();
        }

        listConfigToProcess = calculoSemaforoDao.listaConfigDias(SemaforoConstant.SEMAFORO_HABILITADO);
        for (CalculoDiasSemaforo calculoDiasSemaforo : listConfigToProcess) {
            if (calculoDiasSemaforo != null) {
                if (!(listConfigToSolicitudSemaforo == null)) {
                    listConfigToSolicitudSemaforo.clear();
                }

                listConfigToSolicitudSemaforo = calculoSemaforoDao.listaConfigColor(calculoDiasSemaforo.getCalculoId());

                for (CalculoSolicitudSemaforo calculoSolicitudSem : listConfigToSolicitudSemaforo) {

                    if (calculoSolicitudSem.getPorcentajeTemp() != null) {
                        Integer configPorcTemp = calculoSolicitudSem.getPorcentajeTemp();
                        // log.debug("Porcentaje Temp. ========> " + configPorcTemp);
                        String color = null; // modificar

                        String colorAux = color;

                        // // Porcentage actual de 71 a 100.
                        // if (configPorcTemp >= 71 && configPorcTemp <= 100) {
                        // colorAux = "V";
                        //
                        // // Porcentage actual de 36 a 70.
                        // } else if (configPorcTemp >= 36 && configPorcTemp <= 70) {
                        // colorAux = "A";
                        //
                        // // Porcentage actual de 0 a 35.
                        // } else if (configPorcTemp >= 0 && configPorcTemp <= 35) {
                        // colorAux = "R";
                        // }

                        // Porcentaje actual de 0 a 35 default.
                        if (configPorcTemp >= 0
                                && configPorcTemp <= calculoDiasSemaforo.getPorcentajeColorVerde()) {
                            colorAux = "V";
                        }
                        // Porcentaje actual de 36 a 70 default.
                        else if (configPorcTemp >= calculoDiasSemaforo.getPorcentajeColorAmarillo()
                                && configPorcTemp <= calculoDiasSemaforo.getPorcentajeColorRojo()) {
                            colorAux = "A";
                        }
                        // Porcentaje actual de 71 en adelante.
                        else if (configPorcTemp >= calculoDiasSemaforo.getPorcentajeColorRojo()) {
                                //&& configPorcTemp <= 100) {
                            colorAux = "R";
                        }

                        log.debug("El % actual es: " + configPorcTemp + ". Para color ==> " + colorAux);
                        calculoSemaforoDao.actualizaConfigColorTemp(calculoSolicitudSem, colorAux);
                    }
                }
            }
        }
    }

    @Override
    public boolean isDiaHabilEjecucionInitCron() throws ParseException {

        boolean diaHabil = false;

        DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy", localeES);
        String hoy = formatter.format(new Date());
        // String hoy = "06/06/2023";

        Date horaEjecucion = new Date();

        // Fecha del dia de hoy.
        Date toDay = sdf.parse(hoy);

        Calendar toDayDate = Calendar.getInstance();
        toDayDate.setTime(toDay);

        Calendar fechaCalendarHoy = Calendar.getInstance();
        fechaCalendarHoy.setTime(toDay);

        Calendar schedProcess = Calendar.getInstance();
        schedProcess.setTime(horaEjecucion);

        List<CatalogoCalendar> catalogoDiasInhabiles = calculoSemaforoDao.getListCatalogoDiasInhabiles();

        for (CatalogoCalendar catalogoCalendar : catalogoDiasInhabiles) {
            String date = sdf.format(catalogoCalendar.getDiaInhabil());
            Date diaCatalogo = sdf.parse(date);

            Calendar fechaCatCalendar = Calendar.getInstance();
            fechaCatCalendar.setTime(diaCatalogo);

            if (!fechaCatCalendar.equals(fechaCalendarHoy)) {
                if (!(fechaCalendarHoy.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(fechaCalendarHoy.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    if (schedProcess.get(Calendar.HOUR_OF_DAY) == HOUR_TIMER_INIT
                            && schedProcess.get(Calendar.MINUTE) == MINUTES_TIMER_INIT) {
                        diaHabil = true;
                    }
                }
            }
        }

        return diaHabil;
    }

    @Override
    public boolean isDiaHabilEjecucionCron() throws ParseException {

        boolean diaHabil = false;

        DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy", localeES);
        String hoy = formatter.format(new Date());

        Date horaEjecucion = new Date();

        // Fecha del dia de hoy.
        Date toDay = sdf.parse(hoy);

        Calendar toDayDate = Calendar.getInstance();
        toDayDate.setTime(toDay);

        Calendar fechaCalendarHoy = Calendar.getInstance();
        fechaCalendarHoy.setTime(toDay);

        Calendar schedProcess = Calendar.getInstance();
        schedProcess.setTime(horaEjecucion);

        List<CatalogoCalendar> catalogoDiasInhabiles = calculoSemaforoDao.getListCatalogoDiasInhabiles();

        for (CatalogoCalendar catalogoCalendar : catalogoDiasInhabiles) {
            String date = sdf.format(catalogoCalendar.getDiaInhabil());
            Date diaCatalogo = sdf.parse(date);

            Calendar fechaCatCalendar = Calendar.getInstance();
            fechaCatCalendar.setTime(diaCatalogo);

            if (!fechaCatCalendar.equals(fechaCalendarHoy)) {
                if (!(fechaCalendarHoy.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)
                        && !(fechaCalendarHoy.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {
                    if (schedProcess.get(Calendar.HOUR_OF_DAY) == HOUR_TIMER
                            && schedProcess.get(Calendar.MINUTE) == MINUTES_TIMER) {
                        diaHabil = true;
                    }
                }
            }
        }

        return diaHabil;
    }

}
