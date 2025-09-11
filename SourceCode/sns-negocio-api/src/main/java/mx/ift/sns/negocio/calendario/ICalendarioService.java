package mx.ift.sns.negocio.calendario;

import java.text.ParseException;
import java.util.Date;
import java.util.List;

import mx.ift.sns.modelo.calendario.CatalogoCalendar;

public interface ICalendarioService {

    /**
     * Configura dias inhabiles de cada mes.
     * @param catalogoCalendar
     */
    void configuraDiaCalendario(CatalogoCalendar catalogoCalendar);

    /**
     * Indica si el dia inhabil ya fue configurado previamente.
     * @param diaInhabil
     * @return boolean
     * @throws ParseException
     */
    boolean diaInhabilExistente(Date diaInhabil) throws ParseException;

    /**
     * Elimina dia inhabil previamente configurado.
     * @param diaSelect
     */
    void eliminaDiaInhabil(CatalogoCalendar diaSelect);

    /**
     * Dias inhabiles entre dos fechas de un mes en particular.
     * @param fechaInicio
     * @param fechaFinal
     * @return Lista
     */
    List<CatalogoCalendar> getDiasInhabilesByMonth(Date fechaInicio, Date fechaFinal);

}
