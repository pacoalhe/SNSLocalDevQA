package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INngSolicitudProvistaDao;

import mx.ift.sns.modelo.cauto.NngSolicitudProvista;


public class NngSolicitudProvistaDaoImpl extends BaseDAO<NngSolicitudProvista> implements INngSolicitudProvistaDao {

	 private static final Logger LOGGER = LoggerFactory.getLogger(NngSolicitudProvista.class);
	 
	 @Override
	    public List<NngSolicitudProvista> findAll() {
	        String query = "SELECT t FROM NngSolicitudProvista t ORDER BY t.idSolicitud DESC";

	        TypedQuery<NngSolicitudProvista> consulta = getEntityManager().createQuery(query,
	        		NngSolicitudProvista.class);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<NngSolicitudProvista> listado = consulta.getResultList();

	        return listado;
	    }

	    @Override
	    public NngSolicitudProvista saveOrUpdateSolicitudProvistaNng(NngSolicitudProvista entidad) {
	        return this.saveOrUpdate(entidad);
	    }

	    @Override
	    public List<NngSolicitudProvista> findByIdSolicitud(BigDecimal idSolicitud) {
	        String query = "SELECT t FROM NngSolicitudProvista t WHERE t.idSolicitud = :idSolicitud";

	        TypedQuery<NngSolicitudProvista> consulta = getEntityManager().createQuery(query,
	        		NngSolicitudProvista.class);
	        consulta.setParameter("idSolicitud", idSolicitud);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<NngSolicitudProvista> listado = consulta.getResultList();

	        return listado;
	    }

}
