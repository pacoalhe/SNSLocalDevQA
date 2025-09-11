package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INumLiberacionDao;
import mx.ift.sns.modelo.cauto.NumAutoLiberacion;

@Named
public class NumLiberacionImpl extends BaseDAO<NumAutoLiberacion> implements INumLiberacionDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(NumLiberacionImpl.class);

    @Override
    public List<NumAutoLiberacion> findAll() {
        String query = "SELECT t FROM NumeracionSolicitada t ORDER BY t.idSolicitud DESC";

        TypedQuery<NumAutoLiberacion> consulta = getEntityManager().createQuery(query,
                NumAutoLiberacion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<NumAutoLiberacion> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public NumAutoLiberacion saveOrUpdateNumLiberacion(NumAutoLiberacion entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<NumAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM NumAutoLiberacion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<NumAutoLiberacion> consulta = getEntityManager().createQuery(query,
                NumAutoLiberacion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<NumAutoLiberacion> listado = consulta.getResultList();

        return listado;
    }

}
