package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INngSolicitudRuEspecificosDao;

import mx.ift.sns.modelo.cauto.NngSolicitudRuEspecificos;

public class NngSolicitudRuEspecificosDaoImpl extends BaseDAO<NngSolicitudRuEspecificos> implements INngSolicitudRuEspecificosDao {
	
	 private static final Logger LOGGER = LoggerFactory.getLogger(NngSolicitudRuEspecificos.class);
	 
	 @Override
	    public List<NngSolicitudRuEspecificos> findAll() {
	        String query = "SELECT t FROM NngSolicitudRuEspecificos t ORDER BY t.idSolicitud DESC";

	        TypedQuery<NngSolicitudRuEspecificos> consulta = getEntityManager().createQuery(query,
	        		NngSolicitudRuEspecificos.class);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<NngSolicitudRuEspecificos> listado = consulta.getResultList();

	        return listado;
	    }

	    @Override
	    public NngSolicitudRuEspecificos saveOrUpdateSolicitudRuEspecificosNng(NngSolicitudRuEspecificos entidad) {
	        return this.saveOrUpdate(entidad);
	    }

	    @Override
	    public List<NngSolicitudRuEspecificos> findByIdSolicitud(BigDecimal idSolicitud) {
	        String query = "SELECT t FROM NngSolicitudRuEspecificos t WHERE t.idSolicitud = :idSolicitud";

	        TypedQuery<NngSolicitudRuEspecificos> consulta = getEntityManager().createQuery(query,
	        		NngSolicitudRuEspecificos.class);
	        consulta.setParameter("idSolicitud", idSolicitud);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<NngSolicitudRuEspecificos> listado = consulta.getResultList();

	        return listado;
	    }
}
