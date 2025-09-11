package mx.ift.sns.dao.pst.implementation;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.pst.IConfigWSDao;
import mx.ift.sns.modelo.config.ConexionWS;

/**
 * Implementación de los métodos para base de datos de Parámetros.
 */
@Named
public class ConfigWSDaoImpl extends BaseDAO<ConexionWS> implements IConfigWSDao {

    /** Logger de la clase. */
    // private static final Logger LOGGER = LoggerFactory.getLogger(ParametroDaoImpl.class);

    @Override
    public String getParamByName(String name) throws NoResultException {
        String query = "SELECT p.valor FROM ConexionWS p where p.parametro = :name";
        TypedQuery<String> tQuery = getEntityManager().createQuery(query, String.class);
        tQuery.setParameter("name", name);
        return tQuery.getSingleResult();
    }

}
