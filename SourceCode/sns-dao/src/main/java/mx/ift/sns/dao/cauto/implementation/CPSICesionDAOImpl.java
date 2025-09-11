package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICPSICesionDAO;
import mx.ift.sns.modelo.cauto.CPSIAutoCesion;

@Named
public class CPSICesionDAOImpl extends  BaseDAO<CPSIAutoCesion> implements ICPSICesionDAO {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(CPSICesionDAOImpl.class);

	@Override
	public List<CPSIAutoCesion> findAll() {
		String query = "SELECT t FROM CPSIAutoCesion t ORDER BY t.idSolicitud DESC";

        TypedQuery<CPSIAutoCesion> consulta = getEntityManager().createQuery(query,
        		CPSIAutoCesion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSIAutoCesion> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public CPSIAutoCesion saveOrUpdateCPSICesion(CPSIAutoCesion entidad) {
		 return this.saveOrUpdate(entidad);
	}

	@Override
	public List<CPSIAutoCesion> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CPSIAutoCesion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<CPSIAutoCesion> consulta = getEntityManager().createQuery(query,
        		CPSIAutoCesion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSIAutoCesion> listado = consulta.getResultList();

        return listado;
	}

}
