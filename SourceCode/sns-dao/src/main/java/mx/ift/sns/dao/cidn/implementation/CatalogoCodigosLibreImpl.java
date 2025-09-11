package mx.ift.sns.dao.cidn.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cidn.ICatalogoCodigoLibre;
import mx.ift.sns.modelo.cidn.CatalogoCodigosLibres;

@Named
public class CatalogoCodigosLibreImpl extends BaseDAO<CatalogoCodigosLibres> implements ICatalogoCodigoLibre {

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CatalogoCodigosLibreImpl.class);

    @Override
    public List<CatalogoCodigosLibres> findAll() {
        String query = "SELECT t FROM CatalogoCodigosLibres t ORDER BY t.codigo DESC";

        TypedQuery<CatalogoCodigosLibres> consulta = getEntityManager().createQuery(query, CatalogoCodigosLibres.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CatalogoCodigosLibres> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public CatalogoCodigosLibres saveOrUpdateCodigoLibre(CatalogoCodigosLibres entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public CatalogoCodigosLibres findCodigoLibreById(BigDecimal idCodigoLibre) {
        String query = "SELECT t FROM CatalogoCodigosLibres t WHERE t.id = :idCodigo";

        TypedQuery<CatalogoCodigosLibres> consulta = getEntityManager().createQuery(query, CatalogoCodigosLibres.class);
        consulta.setParameter("idCodigo", idCodigoLibre);
        LOGGER.info("Query=> " + consulta.toString());
        CatalogoCodigosLibres objeto = consulta.getSingleResult();

        return objeto;
    }

    @Override
    public CatalogoCodigosLibres findCodigoLibreByCodigo(BigDecimal codigoLibre) {
        String query = "SELECT t FROM CatalogoCodigosLibres t WHERE t.codigo = :codigo";

        TypedQuery<CatalogoCodigosLibres> consulta = getEntityManager().createQuery(query, CatalogoCodigosLibres.class);
        consulta.setParameter("codigo", codigoLibre);
        LOGGER.info("Query=> " + consulta.toString());
        CatalogoCodigosLibres objeto = consulta.getSingleResult();

        return objeto;
    }

    @Override
    public List<Integer> findAllInteger() {
        String query = "SELECT t.codigo FROM CatalogoCodigosLibres t ORDER BY t.codigo DESC";

        TypedQuery<Integer> consulta = getEntityManager().createQuery(query, Integer.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<Integer> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public Boolean eliminarCodigoLibre(BigDecimal idCodigoLibre) {
        boolean eliminado = false;
        String strQuery = "DELETE FROM CatalogoCodigosLibres p WHERE p.id = :idCodigo";

        try {
            Query query = getEntityManager().createQuery(strQuery);
            query.setParameter("idCodigo", idCodigoLibre);
            LOGGER.info("Query=> " + query);
            query.executeUpdate();
            eliminado = true;
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR: " + e.getMessage());
        }

        return eliminado;
    }

    @Override
    public Integer countCodigosLibresDisponibles() {
        String query = "SELECT COUNT(t.id) FROM CatalogoCodigosLibres t";

        TypedQuery<Integer> consulta = getEntityManager().createQuery(query, Integer.class);
        LOGGER.info("Query=> " + consulta.toString());
        Integer count = ((Number) consulta.getSingleResult()).intValue();

        return count;
    }

    @Override
    public Boolean existeCodigoLibre(BigDecimal codigoLibre) {

        String squery = "SELECT COUNT(t) FROM CatalogoCodigosLibres t WHERE t.codigo = :codigo";
        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("codigo", codigoLibre);
        LOGGER.info("Query=> " + query.toString());
        Long resultado = query.getSingleResult();

        return (resultado != null && resultado > 0);
    }

}
