package mx.ift.sns.dao.calendario;

import java.text.ParseException;
import java.util.Date;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.calendario.CatalogoCalendar;

public interface ICatalogoCalendarioDao extends IBaseDAO<CatalogoCalendar> {

    /**
     * Metodo que indica si ya existe un dia inhabil configurado.
     * @param diaInhabil
     * @throws ParseException
     */
    boolean existeDiaInhabil(Date diaInhabil) throws ParseException;

    /**
     * Elimina dias inhabiles configurados.
     * @param catalogoCalendar
     */
    void removeInhabilDay(CatalogoCalendar catalogoCalendar);

    /**
     * Dias inhabiles de un mes entre dos fechas.
     * @param fechaInicio
     * @param fechaFinal
     * @return List
     */
    List<CatalogoCalendar> findDiasInhabiles(Date fechaInicio, Date fechaFinal);

}
