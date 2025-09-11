package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.IProveedorAutoDao;
import mx.ift.sns.modelo.cauto.ProveedorEntity;

@Named
public class ProveedorAutomaticaImpl extends BaseDAO<ProveedorEntity> implements IProveedorAutoDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProveedorAutomaticaImpl.class);

    @Override
    public List<ProveedorEntity> findAll() {
        String query = "SELECT p FROM ProveedorEntity p ORDER BY p.nombre";

        TypedQuery<ProveedorEntity> consulta = getEntityManager().createQuery(query,
                ProveedorEntity.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<ProveedorEntity> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public List<ProveedorEntity> findAllActivos() {
        String query = "SELECT p FROM ProveedorEntity p WHERE p.estatus = '1' ORDER BY p.nombre";

        TypedQuery<ProveedorEntity> consulta = getEntityManager().createQuery(query,
                ProveedorEntity.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<ProveedorEntity> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public ProveedorEntity findProveedorById(BigDecimal idProveedor) {
        String query = "SELECT p FROM ProveedorEntity p WHERE p.id = :idProv";

        TypedQuery<ProveedorEntity> consulta = getEntityManager().createQuery(query, ProveedorEntity.class);
        consulta.setParameter("idProv", idProveedor);
        LOGGER.info("Query=> " + consulta.toString());
        ProveedorEntity objeto = consulta.getSingleResult();

        return objeto;
    }
}
