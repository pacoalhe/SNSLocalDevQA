package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.IMNCCesionDAO;
import mx.ift.sns.modelo.cauto.MNCAutoCesion;

@Named
public class MNCCesionDAOImpl extends  BaseDAO<MNCAutoCesion> implements IMNCCesionDAO {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(MNCAsignacionDAOImpl.class);

	@Override
	public List<MNCAutoCesion> findAll() {
		String query = "SELECT t FROM MNCAutoCesion t ORDER BY t.idSolicitud DESC";

        TypedQuery<MNCAutoCesion> consulta = getEntityManager().createQuery(query,
        		MNCAutoCesion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<MNCAutoCesion> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public MNCAutoCesion saveOrUpdateMNCCesion(MNCAutoCesion entidad) {
		 return this.saveOrUpdate(entidad);
	}

	@Override
	public List<MNCAutoCesion> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM MNCAutoCesion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<MNCAutoCesion> consulta = getEntityManager().createQuery(query,
        		MNCAutoCesion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<MNCAutoCesion> listado = consulta.getResultList();

        return listado;
	}

}
