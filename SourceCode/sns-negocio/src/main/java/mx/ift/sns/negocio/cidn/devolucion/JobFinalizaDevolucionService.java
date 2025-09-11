package mx.ift.sns.negocio.cidn.devolucion;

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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.semaforo.ICalculoSemaforoDao;
import mx.ift.sns.modelo.calendario.CatalogoCalendar;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.negocio.semaforo.JobSemaforoService;

/**
 * Servicio de actualizacion de Solicitud de Devolucion/Liberaciones con estatus en 'Periodo Reserva' vencidos.
 */
@Stateless(name = "JobFinalizaDevolucionService", mappedName = "JobFinalizaDevolucionService")
@Remote(IJobFinalizaDevolucionService.class)
public class JobFinalizaDevolucionService implements IJobFinalizaDevolucionService {

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(JobSemaforoService.class);

    public static final Integer HOUR_TIMER = new Integer(5);

    public static final Integer MINUTES_TIMER = new Integer(1);

    /** Localización en Castellano. */
    private static Locale localeES = new Locale("es", "ES");

    /** Parseador de fechas con formato simple. */
    private static SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", localeES);

    /** DAO de calculo de config semaforo para ejecucion de dias habiles. */
    @Inject
    private ICalculoSemaforoDao calculoSemaforoDao;

    /** Servicio de Solicitud Devolucion. */
    @EJB(name = "SolicitudDevolucionService")
    private ISolicitudDevolucionService devolucionService;

    List<DevolucionSolicitud> devolucionesList;

    /** Finaliza las liberaciones pendientes que tubieron un Periodo de Reserva y vencieron */
    @Override
    public void terminaLiberacionesPendientes() {
        log.debug("TERMINA LIBERACIONES PENDIENTES..................................!");

        devolucionesList = new ArrayList<>();

        try {
            String hoy = sdf.format(new Date());
            Date toDay = sdf.parse(hoy);
            Calendar cal = Calendar.getInstance();
            cal.setTime(toDay);
            log.debug("Fecha today up: " + cal.getTime());

            devolucionesList = devolucionService.getDevolucionesPendientes(cal.getTime());

            if (devolucionesList != null) {

                for (DevolucionSolicitud devolucion : devolucionesList) {
                    if (devolucion.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
                        if (devolucion.getFechaFinReserva() != null) {
                            if (devolucion.getFechaFinReserva().equals(cal.getTime())) {
                                String estatusCmbLib = EstadoLiberacionSolicitada.LIBERADO;
                                devolucionService.actualizaEstadoLiberacion(devolucion, estatusCmbLib);
                                log.debug("Devolucion Liberada --> " + devolucion.getSolicitudDevolucion().getId());
                            }
                        }
                    }
                }
            }

        } catch (ParseException e) {
            e.printStackTrace();
        }

    }

    @Override
    public boolean isDiaHabilEjecucionCron() throws ParseException {

        boolean diaHabil = false;

        DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy", localeES);
        String hoy = formatter.format(new Date());
        // String hoy = "22/09/2023";

        log.debug("Dia de ejecucion: " + hoy);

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
