package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICPSISolicitudRuDao;

import mx.ift.sns.modelo.cauto.CPSISolcititudRu;

public class CPSISolicitudRuDaoImpl extends BaseDAO<CPSISolcititudRu> implements ICPSISolicitudRuDao {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(CPSISolcititudRu.class);
	
	 @Override
	    public List<CPSISolcititudRu> findAll() {
	        String query = "SELECT t FROM CPSISolcititudRu t ORDER BY t.idSolicitud DESC";

	        TypedQuery<CPSISolcititudRu> consulta = getEntityManager().createQuery(query,
	        		CPSISolcititudRu.class);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<CPSISolcititudRu> listado = consulta.getResultList();

	        return listado;
	    }

	    @Override
	    public CPSISolcititudRu saveOrUpdateCpsiSolicitudRu(CPSISolcititudRu entidad) {
	        return this.saveOrUpdate(entidad);
	    }

	    @Override
	    public List<CPSISolcititudRu> findByIdSolicitud(BigDecimal idSolicitud) {
	        String query = "SELECT t FROM CPSNSolicitudRu t WHERE t.idSolicitud = :idSolicitud";

	        TypedQuery<CPSISolcititudRu> consulta = getEntityManager().createQuery(query,
	        		CPSISolcititudRu.class);
	        consulta.setParameter("idSolicitud", idSolicitud);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<CPSISolcititudRu> listado = consulta.getResultList();

	        return listado;
	    }

}
