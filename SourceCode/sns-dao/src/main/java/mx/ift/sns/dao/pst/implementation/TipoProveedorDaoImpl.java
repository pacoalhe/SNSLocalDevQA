package mx.ift.sns.dao.pst.implementation;

import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.pst.ITipoProveedorDao;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoProveedorRPC;

/**
 * Implementación de los métodos para base de datos de tipos de proveedor.
 */
@Named
public class TipoProveedorDaoImpl extends BaseDAO<TipoProveedor> implements ITipoProveedorDao {
	 private static final Logger LOGGER = LoggerFactory.getLogger(TipoProveedor.class);

    @SuppressWarnings("unchecked")
    @Override
    public List<TipoProveedor> findAllTiposProveedor() {
        return getEntityManager().createQuery("SELECT tp FROM TipoProveedor tp").getResultList();
    }

    @Override
    public TipoProveedor getTipoProveedorByCdg(String pCdgTipo) {
        return getEntityManager().find(TipoProveedor.class, pCdgTipo);
    }
    @SuppressWarnings("unchecked")
    @Override
    public TipoProveedor getTipoProveedorByName(String tipo, String uso, String tipoConcesion) {
    	  // Query
        String query = "SELECT TP.tipoProveedor FROM TipoProveedorRPC TP WHERE "
        		+ " UPPER(TP.tipo)= :tipo AND "
        		+ " UPPER(TP.uso)=  :uso  AND"
        		+ " UPPER(TP.tipoConcesion)=  :tipoConcesion ";
        TipoProveedor tp = null;

        try {
            TypedQuery<TipoProveedor> tQuery = getEntityManager().createQuery(query, TipoProveedor.class);
            tQuery.setParameter("tipo", tipo);
            tQuery.setParameter("uso", uso);
            tQuery.setParameter("tipoConcesion", tipoConcesion);
            tp = tQuery.getSingleResult();
        } catch (NoResultException nre) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Tipo proveedor  {} no encontrado.", tp);
            }
            return null;
        }

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Tipo proveedor {} encontrado. Código: ", tp.getCdg());
        }
        return tp;
    }

}
