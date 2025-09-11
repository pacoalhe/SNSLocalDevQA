package mx.ift.sns.negocio.calendario;

import java.text.ParseException;
import java.util.Date;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.calendario.ICatalogoCalendarioDao;
import mx.ift.sns.modelo.calendario.CatalogoCalendar;

@Stateless(name = "CalendarioService", mappedName = "CalendarioService")
@Remote(ICalendarioService.class)
public class CalendarioService implements ICalendarioService {

    @Inject
    private ICatalogoCalendarioDao catCalendarDao;

    @Override
    public void configuraDiaCalendario(CatalogoCalendar catalogoCalendar) {
        catCalendarDao.saveOrUpdate(catalogoCalendar);
    }

    @Override
    public boolean diaInhabilExistente(Date diaInhabil) throws ParseException {
        return catCalendarDao.existeDiaInhabil(diaInhabil);
    }

    @Override
    public void eliminaDiaInhabil(CatalogoCalendar diaSelect) {
        catCalendarDao.removeInhabilDay(diaSelect);
    }

    @Override
    public List<CatalogoCalendar> getDiasInhabilesByMonth(Date fechaInicio, Date fechaFinal) {
        return catCalendarDao.findDiasInhabiles(fechaInicio, fechaFinal);
    }

}
