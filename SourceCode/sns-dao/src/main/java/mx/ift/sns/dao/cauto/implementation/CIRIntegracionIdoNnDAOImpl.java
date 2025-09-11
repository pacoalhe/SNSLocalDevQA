package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICIRIntegracionIdoNnDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionIdoNN;

@Named
public class CIRIntegracionIdoNnDAOImpl extends BaseDAO<CIRSolicitudIntegracionIdoNN> implements ICIRIntegracionIdoNnDAO {

	private static final Logger LOGGER = LoggerFactory.getLogger(CIRIntegracionIdoNnDAOImpl.class);
	
	@Override
	public List<CIRSolicitudIntegracionIdoNN> findAll() {
		String query = "SELECT t FROM CIRSolicitudIntegracionIdoNN t ORDER BY t.idSolicitud DESC";

        TypedQuery<CIRSolicitudIntegracionIdoNN> consulta = getEntityManager().createQuery(query,
        		CIRSolicitudIntegracionIdoNN.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CIRSolicitudIntegracionIdoNN> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public CIRSolicitudIntegracionIdoNN saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionIdoNN entidad) {
		return this.saveOrUpdate(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracionIdoNN> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CIRSolicitudIntegracionIdoNN t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<CIRSolicitudIntegracionIdoNN> consulta = getEntityManager().createQuery(query,
        		CIRSolicitudIntegracionIdoNN.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CIRSolicitudIntegracionIdoNN> listado = consulta.getResultList();

        return listado;
	}

}
