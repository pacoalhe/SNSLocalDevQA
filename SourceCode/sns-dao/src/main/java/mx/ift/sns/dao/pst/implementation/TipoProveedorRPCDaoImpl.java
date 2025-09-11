package mx.ift.sns.dao.pst.implementation;

import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.pst.ITipoProveedorRPCDao;
import mx.ift.sns.modelo.pst.TipoProveedorRPC;

/**
 * Implementación de los métodos para base de datos de tipos de proveedor.
 */
@Named
public class TipoProveedorRPCDaoImpl extends BaseDAO<TipoProveedorRPC> implements ITipoProveedorRPCDao {


    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(TipoProveedorRPCDaoImpl.class);
	
    @SuppressWarnings("unchecked")
    @Override
    public List<TipoProveedorRPC> findAllTiposProveedorRPC() {
        return getEntityManager().createQuery("SELECT tpRpc FROM TipoProveedorRPC tpRpc").getResultList();
    }

    @Override
    public TipoProveedorRPC getTipoProveedorByParamsRpc(String tipo, String uso, String tipoConcesion) {
    	String query = "";

    	if (isNotBlank(tipo) && isNotBlank(uso) && isNotBlank(tipoConcesion))
    		query = "SELECT t FROM TipoProveedorRPC t WHERE t.tipo = :tipoParam AND t.uso = :usoParam AND t.tipoConcesion = :tipoConcesionParam";
    	else if (isNotBlank(tipo) && (uso == null || uso.equals("")) && isNotBlank(tipoConcesion))
    		query = "SELECT t FROM TipoProveedorRPC t WHERE t.tipo = :tipoParam AND t.tipoConcesion = :tipoConcesionParam";
    	else if (isNotBlank(tipo) && isNotBlank(uso) && (tipoConcesion == null || tipoConcesion.equals("")))
    	    query = "SELECT t FROM TipoProveedorRPC t WHERE t.tipo = :tipoParam AND t.uso = :usoParam";

    	TypedQuery<TipoProveedorRPC> consulta = getEntityManager().createQuery(query, TipoProveedorRPC.class);
        consulta.setParameter("tipoParam", tipo.trim());
        if (isNotBlank(uso))
        	consulta.setParameter("usoParam", uso.trim());
        if (isNotBlank(tipoConcesion))
        	consulta.setParameter("tipoConcesionParam", tipoConcesion.trim());
        consulta.setMaxResults(1);
        LOGGER.debug("Query tipo proveedor RPC " + consulta.toString());
        List<TipoProveedorRPC> results =  consulta.getResultList();
        return results.isEmpty() ? null : results.get(0);
    }


    private boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }


}