package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICPSILiberacionDAO;
import mx.ift.sns.modelo.cauto.CPSIAutoLiberacion;

@Named
public class CPSILiberacionDAOImpl extends  BaseDAO<CPSIAutoLiberacion> implements ICPSILiberacionDAO {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(CPSIAsignacionDAOImpl.class);

	@Override
	public List<CPSIAutoLiberacion> findAll() {
		String query = "SELECT t FROM CPSIAutoLiberacion t ORDER BY t.idSolicitud DESC";

        TypedQuery<CPSIAutoLiberacion> consulta = getEntityManager().createQuery(query,
        		CPSIAutoLiberacion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSIAutoLiberacion> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public CPSIAutoLiberacion saveOrUpdateCPSILiberacion(CPSIAutoLiberacion entidad) {
		 return this.saveOrUpdate(entidad);
	}

	@Override
	public List<CPSIAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CPSIAutoLiberacion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<CPSIAutoLiberacion> consulta = getEntityManager().createQuery(query,
        		CPSIAutoLiberacion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSIAutoLiberacion> listado = consulta.getResultList();

        return listado;
	}

}
