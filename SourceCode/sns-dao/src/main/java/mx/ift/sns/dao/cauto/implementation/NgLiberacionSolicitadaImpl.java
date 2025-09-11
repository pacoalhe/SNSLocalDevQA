package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INgLiberacionSolicitadaDao;
import mx.ift.sns.modelo.cauto.NgLiberacionSolicitada;

@Named
public class NgLiberacionSolicitadaImpl extends BaseDAO<NgLiberacionSolicitada> implements INgLiberacionSolicitadaDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(NgLiberacionSolicitadaImpl.class);

    @Override
    public List<NgLiberacionSolicitada> findAll() {
        String query = "SELECT t FROM NgLiberacionSolicitada t ORDER BY t.id DESC";

        TypedQuery<NgLiberacionSolicitada> consulta = getEntityManager().createQuery(query,
                NgLiberacionSolicitada.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<NgLiberacionSolicitada> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public NgLiberacionSolicitada saveOrUpdateLibSolicitada(NgLiberacionSolicitada entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<NgLiberacionSolicitada> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM NgLiberacionSolicitada t WHERE t.solicitudLiberacion = :idSolicitud";

        TypedQuery<NgLiberacionSolicitada> consulta = getEntityManager().createQuery(query,
                NgLiberacionSolicitada.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<NgLiberacionSolicitada> listado = consulta.getResultList();

        return listado;
    }

}
