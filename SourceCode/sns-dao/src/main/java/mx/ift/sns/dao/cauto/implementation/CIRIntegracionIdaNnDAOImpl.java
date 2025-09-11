package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICIRIntegracionIdaNnDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionIdaNN;

@Named
public class CIRIntegracionIdaNnDAOImpl extends BaseDAO<CIRSolicitudIntegracionIdaNN> implements ICIRIntegracionIdaNnDAO {

	private static final Logger LOGGER = LoggerFactory.getLogger(CIRIntegracionIdaNnDAOImpl.class);
	
	@Override
	public List<CIRSolicitudIntegracionIdaNN> findAll() {
		String query = "SELECT t FROM CIRSolicitudIntegracionIdaNN t ORDER BY t.idSolicitud DESC";

        TypedQuery<CIRSolicitudIntegracionIdaNN> consulta = getEntityManager().createQuery(query,
        		CIRSolicitudIntegracionIdaNN.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CIRSolicitudIntegracionIdaNN> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public CIRSolicitudIntegracionIdaNN saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionIdaNN entidad) {
		return this.saveOrUpdate(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracionIdaNN> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CIRSolicitudIntegracionIdaNN t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<CIRSolicitudIntegracionIdaNN> consulta = getEntityManager().createQuery(query,
        		CIRSolicitudIntegracionIdaNN.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CIRSolicitudIntegracionIdaNN> listado = consulta.getResultList();

        return listado;
	}

}
