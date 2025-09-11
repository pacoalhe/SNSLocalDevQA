package mx.ift.sns.dao.bitacora.implementation;

import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.bitacora.ISubmoduloDAO;
import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;

/**
 * Implementacion de SubmoduloDAO.
 */
@Named
public class SubmoduloDAOImpl extends BaseDAO<CatalogoSubmodulo> implements ISubmoduloDAO {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SubmoduloDAOImpl.class);

	@Override
	public CatalogoSubmodulo findSubmoduloTramiteByModuloSolicitud(Integer idModulo, Integer idTipoSolicitud) {
		String query = "SELECT cs FROM CatalogoSubmodulo cs WHERE cs.modulo.idModulo = " + idModulo
				+ " AND cs.tipoSolicitud.cdg = " + idTipoSolicitud;

        TypedQuery<CatalogoSubmodulo> tQuery = getEntityManager().createQuery(query, CatalogoSubmodulo.class);
        
        List<CatalogoSubmodulo> listaSubmodulos = tQuery.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Query: " + tQuery.toString());
            LOGGER.debug("Se han encontrado {} modulos ", listaSubmodulos.size());
        }

        return listaSubmodulos.get(0);
	}

	@Override
	public CatalogoSubmodulo findSubmoduloTramiteByModuloSubmodulo(Integer idModulo, Integer idSubmodulo) {
		String query = "SELECT cs FROM CatalogoSubmodulo cs WHERE cs.modulo.idModulo = :idModulo AND cs.idSubmodulo = :idSubmodulo ";

        TypedQuery<CatalogoSubmodulo> tQuery = getEntityManager().createQuery(query, CatalogoSubmodulo.class);
        tQuery.setParameter("idModulo", idModulo);
        tQuery.setParameter("idSubmodulo", idSubmodulo);
        
        List<CatalogoSubmodulo> listaSubmodulos = tQuery.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Query: " + tQuery.toString());
            LOGGER.debug("Se han encontrado {} modulos ", listaSubmodulos.size());
        }

        return listaSubmodulos.isEmpty() ? null : listaSubmodulos.get(0);
	}
	
	@Override
	public List<CatalogoSubmodulo> findSubmodulosByModulo(Integer idModulo){
    	String query = "SELECT cs FROM CatalogoSubmodulo cs WHERE cs.modulo.idModulo =  :idModulo";
        TypedQuery<CatalogoSubmodulo> tQuery = getEntityManager().createQuery(query, CatalogoSubmodulo.class);
        tQuery.setParameter("idModulo", idModulo);

        List<CatalogoSubmodulo> listaSubmodulos = tQuery.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Modulos encontrados: " + listaSubmodulos.size());
        }

        return listaSubmodulos;
    }
	
	@Override
	public CatalogoSubmodulo findSubmoduloById(Integer idSubmodulo) {
		String query = "SELECT cs FROM CatalogoSubmodulo cs WHERE cs.idSubmodulo = " + idSubmodulo;
        TypedQuery<CatalogoSubmodulo> tQuery = getEntityManager().createQuery(query, CatalogoSubmodulo.class);
        
        List<CatalogoSubmodulo> listaSubmodulos = tQuery.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Query: " + tQuery.toString());
            LOGGER.debug("Se han encontrado {} modulos ", listaSubmodulos.size());
        }

        return listaSubmodulos.get(0);
	}
	
	@Override
	public CatalogoSubmodulo findSubmoduloTramiteByTipoSolicitud(Integer idTipoSolicitud) {
		String query = "SELECT cs FROM CatalogoSubmodulo cs WHERE cs.tipoSolicitud.cdg = " + idTipoSolicitud;

        TypedQuery<CatalogoSubmodulo> tQuery = getEntityManager().createQuery(query, CatalogoSubmodulo.class);
        
        List<CatalogoSubmodulo> listaSubmodulos = tQuery.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Query: " + tQuery.toString());
            LOGGER.debug("Se han encontrado {} modulos ", listaSubmodulos.size());
        }

        return listaSubmodulos.get(0);
	}
    
}
