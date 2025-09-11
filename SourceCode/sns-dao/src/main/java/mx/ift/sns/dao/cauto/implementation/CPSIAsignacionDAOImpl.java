package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICPSIAsignacionDAO;
import mx.ift.sns.modelo.cauto.CPSIAutoAsignacion;


@Named
public class CPSIAsignacionDAOImpl extends  BaseDAO<CPSIAutoAsignacion> implements ICPSIAsignacionDAO {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(CPSIAsignacionDAOImpl.class);

	@Override
	public List<CPSIAutoAsignacion> findAll() {
		String query = "SELECT t FROM CPSIAutoAsignacion t ORDER BY t.idSolicitud DESC";

        TypedQuery<CPSIAutoAsignacion> consulta = getEntityManager().createQuery(query,
        		CPSIAutoAsignacion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSIAutoAsignacion> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public CPSIAutoAsignacion saveOrUpdateCPSIAsignacion(CPSIAutoAsignacion entidad) {
		 return this.saveOrUpdate(entidad);
	}

	@Override
	public List<CPSIAutoAsignacion> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CPSIAutoAsignacion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<CPSIAutoAsignacion> consulta = getEntityManager().createQuery(query,
        		CPSIAutoAsignacion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSIAutoAsignacion> listado = consulta.getResultList();

        return listado;
	}

}
