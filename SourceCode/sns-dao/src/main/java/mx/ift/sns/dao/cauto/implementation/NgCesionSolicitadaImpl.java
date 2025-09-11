package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INgCesionSolicitadaDao;
import mx.ift.sns.modelo.cauto.NgCesionSolicitada;

@Named
public class NgCesionSolicitadaImpl extends BaseDAO<NgCesionSolicitada> implements INgCesionSolicitadaDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(NgCesionSolicitadaImpl.class);

    @Override
    public List<NgCesionSolicitada> findAll() {
        String query = "SELECT t FROM NgCesionSolicitada t ORDER BY t.id DESC";

        TypedQuery<NgCesionSolicitada> consulta = getEntityManager().createQuery(query,
                NgCesionSolicitada.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<NgCesionSolicitada> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public NgCesionSolicitada saveOrUpdateCesion(NgCesionSolicitada entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<NgCesionSolicitada> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM NgCesionSolicitada t WHERE t.solicitud.id = :idSolicitud";

        TypedQuery<NgCesionSolicitada> consulta = getEntityManager().createQuery(query,
                NgCesionSolicitada.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<NgCesionSolicitada> listado = consulta.getResultList();

        return listado;
    }

}
