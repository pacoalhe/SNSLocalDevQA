package mx.ift.sns.web.backend.util;

import mx.ift.sns.negocio.calendario.ICalendarioService;
import org.apache.commons.lang3.time.DateUtils;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;

public class OficiosUtil {

    public static Date calculaFechaLimite(Integer diasLimite, Date fechaInicial, ICalendarioService calendarioService) throws ParseException {
        Calendar cal = Calendar.getInstance();

        for (int i = 0; i <= diasLimite; i++) {
            //Se agrega 1 día a la fecha límite
            fechaInicial = DateUtils.addDays(fechaInicial, 1);
            cal.setTime(fechaInicial);

            //Se valida si la nueva fecha es un día del fin de semana o un día inhábil para sumar a los días para realizar la prevención
            if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
                    cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY ||
                    calendarioService.diaInhabilExistente(fechaInicial)) {
                diasLimite++;
            }
        }
        fechaInicial=DateUtils.addDays(fechaInicial, -1);

        return fechaInicial;
    }

}
