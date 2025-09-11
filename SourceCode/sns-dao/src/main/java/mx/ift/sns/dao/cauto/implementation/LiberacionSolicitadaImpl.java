package mx.ift.sns.dao.cauto.implementation;

import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ILiberacionSolicitadaDao;
import mx.ift.sns.modelo.cauto.LiberacionSolicitadaEntity;

@Named
public class LiberacionSolicitadaImpl extends BaseDAO<LiberacionSolicitadaEntity> implements ILiberacionSolicitadaDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(LiberacionSolicitadaImpl.class);

    @Override
    public List<LiberacionSolicitadaEntity> findAll() {
        String query = "SELECT t FROM LiberacionSolicitadaEntity t ORDER BY t.id DESC";

        TypedQuery<LiberacionSolicitadaEntity> consulta = getEntityManager().createQuery(query,
                LiberacionSolicitadaEntity.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<LiberacionSolicitadaEntity> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public LiberacionSolicitadaEntity saveOrUpdateLiberacion(LiberacionSolicitadaEntity entidad) {
        return this.saveOrUpdate(entidad);
    }

}
