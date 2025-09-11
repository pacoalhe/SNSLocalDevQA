package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICPSNLiberacionDAO;
import mx.ift.sns.modelo.cauto.CPSNAutoLiberacion;

@Named
public class CPSNLiberacionDAOImpl extends  BaseDAO<CPSNAutoLiberacion> implements ICPSNLiberacionDAO {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(CPSNAsignacionDAOImpl.class);

	@Override
	public List<CPSNAutoLiberacion> findAll() {
		String query = "SELECT t FROM CPSNAutoLiberacion t ORDER BY t.idSolicitud DESC";

        TypedQuery<CPSNAutoLiberacion> consulta = getEntityManager().createQuery(query,
        		CPSNAutoLiberacion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSNAutoLiberacion> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public CPSNAutoLiberacion saveOrUpdateCPSNLiberacion(CPSNAutoLiberacion entidad) {
		 return this.saveOrUpdate(entidad);
	}

	@Override
	public List<CPSNAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CPSNAutoLiberacion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<CPSNAutoLiberacion> consulta = getEntityManager().createQuery(query,
        		CPSNAutoLiberacion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSNAutoLiberacion> listado = consulta.getResultList();

        return listado;
	}

}
