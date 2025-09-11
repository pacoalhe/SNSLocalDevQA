package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICPSNAsignacionDAO;
import mx.ift.sns.modelo.cauto.CPSNAutoAsignacion;
import mx.ift.sns.modelo.cauto.CPSNNumeracionSolicitada;

@Named
public class CPSNAsignacionDAOImpl extends  BaseDAO<CPSNAutoAsignacion> implements ICPSNAsignacionDAO {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(CPSNAsignacionDAOImpl.class);

	@Override
	public List<CPSNAutoAsignacion> findAll() {
		String query = "SELECT t FROM CPSNAutoAsignacion t ORDER BY t.idSolicitud DESC";

        TypedQuery<CPSNAutoAsignacion> consulta = getEntityManager().createQuery(query,
        		CPSNAutoAsignacion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSNAutoAsignacion> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public CPSNAutoAsignacion saveOrUpdateCPSNAsignacion(CPSNAutoAsignacion entidad) {
		 return this.saveOrUpdate(entidad);
	}

	@Override
	public List<CPSNAutoAsignacion> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CPSNAutoAsignacion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<CPSNAutoAsignacion> consulta = getEntityManager().createQuery(query,
        		CPSNAutoAsignacion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSNAutoAsignacion> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public List<CPSNNumeracionSolicitada> findNumeracionSolicitadaByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CPSNNumeracionSolicitada t WHERE t.idSolSolicitud = :idSolicitud";

        TypedQuery<CPSNNumeracionSolicitada> consulta = getEntityManager().createQuery(query,
        		CPSNNumeracionSolicitada.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSNNumeracionSolicitada> listado = consulta.getResultList();

        return listado;
	}
}
