package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INumSolicitadaAutoDao;
import mx.ift.sns.modelo.cauto.NumSolicitadaAutoEntity;
import mx.ift.sns.modelo.ng.NumeracionSolicitada;

@Named
public class NumSolicitadaAutomaticaImpl extends BaseDAO<NumSolicitadaAutoEntity> implements INumSolicitadaAutoDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(NumSolicitadaAutomaticaImpl.class);

    @Override
    public List<NumeracionSolicitada> findAll() {
        String query = "SELECT t FROM NumeracionSolicitada t ORDER BY t.id DESC";

        TypedQuery<NumeracionSolicitada> consulta = getEntityManager().createQuery(query,
                NumeracionSolicitada.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<NumeracionSolicitada> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public NumSolicitadaAutoEntity saveOrUpdateNumSolicitada(NumSolicitadaAutoEntity entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<NumSolicitadaAutoEntity> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM NumSolicitadaAutoEntity t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<NumSolicitadaAutoEntity> consulta = getEntityManager().createQuery(query,
                NumSolicitadaAutoEntity.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<NumSolicitadaAutoEntity> listado = consulta.getResultList();

        return listado;
    }

}
