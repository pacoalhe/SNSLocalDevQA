package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ISolicitudAutoDao;
import mx.ift.sns.modelo.cauto.SolicitudAutoEntity;
import mx.ift.sns.modelo.solicitud.Solicitud;

@Named
public class SolicitudAutomaticaImpl extends BaseDAO<SolicitudAutoEntity> implements ISolicitudAutoDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudAutomaticaImpl.class);

    @Override
    public List<Solicitud> findAll() {
        String query = "SELECT t FROM Solicitud t ORDER BY t.id DESC";

        TypedQuery<Solicitud> consulta = getEntityManager().createQuery(query, Solicitud.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<Solicitud> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public SolicitudAutoEntity saveOrUpdateSolicitud(SolicitudAutoEntity entidad) {
        return this.saveOrUpdate(entidad);
    }

    /**
     * @Override public SolicitudAutoEntity findByIdArchivo(BigDecimal idArchivo) { String query = "SELECT t FROM
     *           SolicitudAutoEntity t WHERE t.idArchivo = :idArchivo"; TypedQuery<SolicitudAutoEntity> consulta =
     *           getEntityManager().createQuery(query, SolicitudAutoEntity.class); LOGGER.info("Query=> " +
     *           consulta.toString()); consulta.setParameter("idArchivo", idArchivo); SolicitudAutoEntity objeto =
     *           consulta.getSingleResult(); return objeto; }
     */

    @Override
    public SolicitudAutoEntity findByFolioVE(BigDecimal idFolio) {
        String query = "SELECT t FROM SolicitudAutoEntity t WHERE t.idTramiteControl = :idFolioVE";

        TypedQuery<SolicitudAutoEntity> consulta = getEntityManager().createQuery(query, SolicitudAutoEntity.class);
        consulta.setParameter("idFolioVE", idFolio);
        LOGGER.info("Query=> " + consulta.toString());
        SolicitudAutoEntity objeto = consulta.getSingleResult();

        return objeto;
    }

    @Override
    public boolean existSolByFolioVE(BigDecimal idFolio) {
        String strQuery = "SELECT COUNT(t) FROM SolicitudAutoEntity t WHERE t.idTramiteControl = :idFolioVE";

        TypedQuery<Long> tQuery = getEntityManager().createQuery(strQuery, Long.class);
        tQuery.setParameter("idFolioVE", idFolio);
        LOGGER.info("Query=> " + tQuery.toString());

        return tQuery.getSingleResult() > 0;
    }

    @Override
    public boolean existSolByFolioVEAndDiferentSolicitud(BigDecimal idFolio, BigDecimal idSolicitud) {
        String strQuery = "SELECT COUNT(t) FROM SolicitudAutoEntity t WHERE t.idTramiteControl = :idFolioVE and t.id != :idSolicitud";

        TypedQuery<Long> tQuery = getEntityManager().createQuery(strQuery, Long.class);
        tQuery.setParameter("idFolioVE", idFolio);
        tQuery.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + tQuery.toString());

        return tQuery.getSingleResult() > 0;
    }

}
