package mx.ift.sns.dao.semaforo.implementation;

import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.semaforo.ISemaforoDao;
import mx.ift.sns.modelo.semaforo.ConfiguraSemaforo;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

@Named
public class SemaforoDaoImpl extends BaseDAO<ConfiguraSemaforo> implements ISemaforoDao {

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(SemaforoDaoImpl.class);

    @Override
    public List<ConfiguraSemaforo> findAllSemaforos() {
        String query = "SELECT sem FROM ConfiguraSemaforo sem "
                + "ORDER BY sem.semaforoId DESC";
        TypedQuery<ConfiguraSemaforo> tQuery = getEntityManager().createQuery(query, ConfiguraSemaforo.class);

        log.debug("QUERY: " + tQuery);
        List<ConfiguraSemaforo> listaSemaforos = tQuery.getResultList();
        if (log.isDebugEnabled()) {
            log.debug("Semaforos encontrados: " + listaSemaforos.size());
        }

        return listaSemaforos;
    }

    @Override
    public List<ConfiguraSemaforo> findAllSemaforosBySolicitud(TipoSolicitud solicitud) {
        String query = "SELECT conf FROM ConfiguraSemaforo conf WHERE conf.tipoSolicitud.cdg = :solicitud";
        TypedQuery<ConfiguraSemaforo> tQuery = getEntityManager().createQuery(query, ConfiguraSemaforo.class);
        tQuery.setParameter("solicitud", solicitud.getCdg());

        List<ConfiguraSemaforo> semaforos = tQuery.getResultList();

        if (log.isDebugEnabled()) {
            log.debug("Semaforos encontrados en la busqueda: " + semaforos.size());
        }
        return semaforos;
    }

    @Override
    public ConfiguraSemaforo findByTipoSolicitud(TipoSolicitud tipoSolicitud) {
        String query = "SELECT conf FROM ConfiguraSemaforo conf WHERE conf.tipoSolicitud = :tipoSolicitud";
        TypedQuery<ConfiguraSemaforo> tQuery = getEntityManager().createQuery(query, ConfiguraSemaforo.class);
        tQuery.setParameter("tipoSolicitud", tipoSolicitud);
        return tQuery.getSingleResult();
    }

}
