package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INngSolicitudRuProvistaDao;
import mx.ift.sns.modelo.cauto.NngSolicitudRuProvista;

public class NngSolicitudRuProvistaDaoImpl extends BaseDAO<NngSolicitudRuProvista> implements INngSolicitudRuProvistaDao {

	 private static final Logger LOGGER = LoggerFactory.getLogger(NngSolicitudRuProvista.class);
	 
	 @Override
	    public List<NngSolicitudRuProvista> findAll() {
	        String query = "SELECT t FROM NngSolicitudRuProvista t ORDER BY t.idSolicitud DESC";

	        TypedQuery<NngSolicitudRuProvista> consulta = getEntityManager().createQuery(query,
	        		NngSolicitudRuProvista.class);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<NngSolicitudRuProvista> listado = consulta.getResultList();

	        return listado;
	    }

	    @Override
	    public NngSolicitudRuProvista saveOrUpdateSolicitudRuProvistaNng(NngSolicitudRuProvista entidad) {
	        return this.saveOrUpdate(entidad);
	    }

	    @Override
	    public List<NngSolicitudRuProvista> findByIdSolicitud(BigDecimal idSolicitud) {
	        String query = "SELECT t FROM NngSolicitudRuProvista t WHERE t.idSolicitud = :idSolicitud";

	        TypedQuery<NngSolicitudRuProvista> consulta = getEntityManager().createQuery(query,
	        		NngSolicitudRuProvista.class);
	        consulta.setParameter("idSolicitud", idSolicitud);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<NngSolicitudRuProvista> listado = consulta.getResultList();

	        return listado;
	    }

}
