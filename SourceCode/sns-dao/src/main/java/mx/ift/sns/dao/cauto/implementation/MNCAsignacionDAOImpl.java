package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.IMNCAsignacionDAO;
import mx.ift.sns.modelo.cauto.MNCAutoAsignacion;

@Named
public class MNCAsignacionDAOImpl extends  BaseDAO<MNCAutoAsignacion> implements IMNCAsignacionDAO {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(MNCAsignacionDAOImpl.class);

	@Override
	public List<MNCAutoAsignacion> findAll() {
		String query = "SELECT t FROM MNCAutoAsignacion t ORDER BY t.idSolicitud DESC";

        TypedQuery<MNCAutoAsignacion> consulta = getEntityManager().createQuery(query,
        		MNCAutoAsignacion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<MNCAutoAsignacion> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public MNCAutoAsignacion saveOrUpdateMNCAsignacion(MNCAutoAsignacion entidad) {
		 return this.saveOrUpdate(entidad);
	}

	@Override
	public List<MNCAutoAsignacion> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM MNCAutoAsignacion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<MNCAutoAsignacion> consulta = getEntityManager().createQuery(query,
        		MNCAutoAsignacion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<MNCAutoAsignacion> listado = consulta.getResultList();

        return listado;
	}

}
