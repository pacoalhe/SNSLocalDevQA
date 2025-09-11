package mx.ift.sns.dao.cidn.implementation;

import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cidn.ICatalogoTipoCodigo;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;

@Named
public class CatalogoTipoCodigoImpl extends BaseDAO<CatalogoTipoCodigo> implements ICatalogoTipoCodigo {

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CatalogoTipoCodigoImpl.class);

    @Override
    public List<CatalogoTipoCodigo> findAll() {
        String query = "SELECT t FROM CatalogoTipoCodigo t";

        TypedQuery<CatalogoTipoCodigo> consulta = getEntityManager().createQuery(query, CatalogoTipoCodigo.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CatalogoTipoCodigo> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public CatalogoTipoCodigo saveOrUpdateTipoCodigo(CatalogoTipoCodigo entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public CatalogoTipoCodigo findTipoCodigoByTipo(String tipoCodigo) {
        String query = "SELECT t FROM CatalogoTipoCodigo t WHERE t.tipoCodigo = :tCodigo";

        TypedQuery<CatalogoTipoCodigo> consulta = getEntityManager().createQuery(query, CatalogoTipoCodigo.class);
        consulta.setParameter("tCodigo", tipoCodigo);
        LOGGER.info("Query=> " + consulta.toString());
        CatalogoTipoCodigo objeto = consulta.getSingleResult();

        return objeto;
    }

    @Override
    public List<Integer> findAllInteger() {
        String query = "SELECT t.id FROM CatalogoTipoCodigo t";

        TypedQuery<Integer> consulta = getEntityManager().createQuery(query, Integer.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<Integer> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public List<String> findAllValores() {
        String query = "SELECT t.tipoCodigo FROM CatalogoTipoCodigo t WHERE t.id = 1 OR t.id = 2 ORDER BY t.id";

        TypedQuery<String> consulta = getEntityManager().createQuery(query, String.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<String> listado = consulta.getResultList();

        return listado;
    }

}
