package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICPSNSolicitudRuDao;

import mx.ift.sns.modelo.cauto.CPSNSolicitudRu;


public class CPSNSolicitudRuDaoImpl extends BaseDAO<CPSNSolicitudRu> implements ICPSNSolicitudRuDao {

	private static final Logger LOGGER = LoggerFactory.getLogger(CPSNSolicitudRu.class);
	
	
	 @Override
	    public List<CPSNSolicitudRu> findAll() {
	        String query = "SELECT t FROM CPSNSolicitudRu t ORDER BY t.idSolicitud DESC";

	        TypedQuery<CPSNSolicitudRu> consulta = getEntityManager().createQuery(query,
	        		CPSNSolicitudRu.class);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<CPSNSolicitudRu> listado = consulta.getResultList();

	        return listado;
	    }

	    @Override
	    public CPSNSolicitudRu saveOrUpdateCpsnSolicitudRu(CPSNSolicitudRu entidad) {
	        return this.saveOrUpdate(entidad);
	    }

	    @Override
	    public List<CPSNSolicitudRu> findByIdSolicitud(BigDecimal idSolicitud) {
	        String query = "SELECT t FROM CPSNSolicitudRu t WHERE t.idSolicitud = :idSolicitud";

	        TypedQuery<CPSNSolicitudRu> consulta = getEntityManager().createQuery(query,
	        		CPSNSolicitudRu.class);
	        consulta.setParameter("idSolicitud", idSolicitud);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<CPSNSolicitudRu> listado = consulta.getResultList();

	        return listado;
	    }
}
