package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INgRedistribucionDao;
import mx.ift.sns.modelo.cauto.NgAutoRedistribucion;

@Named
public class NgRedistribucionImpl extends BaseDAO<NgAutoRedistribucion> implements INgRedistribucionDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(NgRedistribucionImpl.class);

    @Override
    public List<NgAutoRedistribucion> findAll() {
        String query = "SELECT t FROM NgAutoRedistribucion t ORDER BY t.idSolicitud DESC";

        TypedQuery<NgAutoRedistribucion> consulta = getEntityManager().createQuery(query,
                NgAutoRedistribucion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<NgAutoRedistribucion> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public NgAutoRedistribucion saveOrUpdateNumRedistribucion(NgAutoRedistribucion entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<NgAutoRedistribucion> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM NgAutoRedistribucion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<NgAutoRedistribucion> consulta = getEntityManager().createQuery(query,
                NgAutoRedistribucion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<NgAutoRedistribucion> listado = consulta.getResultList();

        return listado;
    }

}
