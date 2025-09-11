package mx.ift.sns.dao.calendario.implementation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.inject.Named;
import javax.persistence.TemporalType;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.calendario.ICatalogoCalendarioDao;
import mx.ift.sns.modelo.calendario.CatalogoCalendar;

@Named
public class CatalogoCalendarioDaoImpl extends BaseDAO<CatalogoCalendar> implements ICatalogoCalendarioDao {

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(CatalogoCalendarioDaoImpl.class);

    /** Localización en Castellano. */
    private static Locale localeES = new Locale("es", "ES");
    /** Parseador de fechas con formato simple. */
    private static SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", localeES);

    @Override
    public boolean existeDiaInhabil(Date diaInhabil) throws ParseException {
        String squery = "SELECT COUNT(cat) FROM CatalogoCalendar cat "
                + "WHERE cat.diaInhabil = :dia";

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(diaInhabil);
        Date fechaInhabil = sdf.parse(sdf.format(calendar.getTime()));

        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("dia", fechaInhabil);

        Long resultado = query.getSingleResult();

        return (resultado != null && resultado > 0);
    }

    @Override
    public void removeInhabilDay(CatalogoCalendar catalogo) {
        CatalogoCalendar cat = new CatalogoCalendar();

        cat = getEntityManager().find(CatalogoCalendar.class, catalogo.getCalendarId());
        log.debug("ID calendar: " + cat.getCalendarId());

        getEntityManager().remove(cat);

    }

    @Override
    public List<CatalogoCalendar> findDiasInhabiles(Date fechaInicio, Date fechaFinal) {
        String query = "SELECT cat FROM CatalogoCalendar cat "
                + "WHERE cat.diaInhabil BETWEEN :startDate AND :endDate "
                + " ORDER BY cat.diaInhabil ASC";
        TypedQuery<CatalogoCalendar> tQuery = getEntityManager().createQuery(query, CatalogoCalendar.class);
        tQuery.setParameter("startDate", fechaInicio, TemporalType.DATE);
        tQuery.setParameter("endDate", fechaFinal, TemporalType.DATE);

        List<CatalogoCalendar> diasInhabiles = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Dias inhabiles por mes: " + diasInhabiles.size());
        }
        return diasInhabiles;
    }

}
