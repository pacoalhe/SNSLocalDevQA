package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INgRedistribucionSolicitadaDao;
import mx.ift.sns.modelo.cauto.NgRedistribucionSolicitada;

public class NgRedistribucionSolicitadaImpl extends BaseDAO<NgRedistribucionSolicitada>
        implements INgRedistribucionSolicitadaDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(NgRedistribucionSolicitadaImpl.class);

    @Override
    public List<NgRedistribucionSolicitada> findAll() {
        String query = "SELECT t FROM NgRedistribucionSolicitada t ORDER BY t.id DESC";

        TypedQuery<NgRedistribucionSolicitada> consulta = getEntityManager().createQuery(query,
                NgRedistribucionSolicitada.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<NgRedistribucionSolicitada> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public NgRedistribucionSolicitada saveOrUpdateRedistSolicitada(NgRedistribucionSolicitada entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<NgRedistribucionSolicitada> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM NgRedistribucionSolicitada t WHERE t.solicitud.id = :idSolicitud ORDER BY t.id ASC";

        TypedQuery<NgRedistribucionSolicitada> consulta = getEntityManager().createQuery(query,
                NgRedistribucionSolicitada.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<NgRedistribucionSolicitada> listado = consulta.getResultList();

        return listado;
    }

}
