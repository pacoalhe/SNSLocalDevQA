package mx.ift.sns.dao.bitacora.implementation;

import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.bitacora.IModuloDAO;
import mx.ift.sns.modelo.bitacora.CatalogoModulo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementacion de ModuloDAO.
 */
@Named
public class ModuloDAOImpl extends BaseDAO<CatalogoModulo> implements IModuloDAO {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ModuloDAOImpl.class);

    @Override
    public CatalogoModulo findModulo(Integer idModulo){
        
    	String query = "SELECT cm FROM CatalogoModulo cm WHERE cm.idModulo = " + idModulo;

        TypedQuery<CatalogoModulo> tQuery = getEntityManager().createQuery(query, CatalogoModulo.class);
        
        List<CatalogoModulo> listaModulos = tQuery.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Query: " + tQuery.toString());
            LOGGER.debug("Se han encontrado {} modulos ", listaModulos.size());
        }

        return listaModulos.get(0);
    }
    
    @Override
    public List<CatalogoModulo> findAllModulos(){
    	String query = "SELECT cm FROM CatalogoModulo cm";
        TypedQuery<CatalogoModulo> tQuery = getEntityManager().createQuery(query, CatalogoModulo.class);

        List<CatalogoModulo> listaModulos = tQuery.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Modulos encontrados: " + listaModulos.size());
        }

        return listaModulos;
    }
}
