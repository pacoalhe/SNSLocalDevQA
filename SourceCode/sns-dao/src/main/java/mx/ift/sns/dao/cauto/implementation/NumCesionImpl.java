package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INumCesionDao;
import mx.ift.sns.modelo.cauto.NumAutoCesion;

@Named
public class NumCesionImpl extends BaseDAO<NumAutoCesion> implements INumCesionDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(NumCesionImpl.class);

    @Override
    public List<NumAutoCesion> findAll() {
        String query = "SELECT t FROM NumeracionSolicitada t ORDER BY t.idSolicitud DESC";

        TypedQuery<NumAutoCesion> consulta = getEntityManager().createQuery(query,
                NumAutoCesion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<NumAutoCesion> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public NumAutoCesion saveOrUpdateNumCesion(NumAutoCesion entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<NumAutoCesion> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM NumAutoCesion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<NumAutoCesion> consulta = getEntityManager().createQuery(query,
                NumAutoCesion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<NumAutoCesion> listado = consulta.getResultList();

        return listado;
    }

}
