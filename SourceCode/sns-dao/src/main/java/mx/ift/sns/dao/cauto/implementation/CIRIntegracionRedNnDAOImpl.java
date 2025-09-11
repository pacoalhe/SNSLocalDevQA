package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICIRIntegracionRedNnDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedNN;

@Named
public class CIRIntegracionRedNnDAOImpl extends BaseDAO<CIRSolicitudIntegracionRedNN> implements ICIRIntegracionRedNnDAO {

	private static final Logger LOGGER = LoggerFactory.getLogger(CIRIntegracionRedNnDAOImpl.class);

	@Override
	public List<CIRSolicitudIntegracionRedNN> findAll() {
		String query = "SELECT t FROM CIRSolicitudIntegracionRedNN t ORDER BY t.idSolicitud DESC";

        TypedQuery<CIRSolicitudIntegracionRedNN> consulta = getEntityManager().createQuery(query,
        		CIRSolicitudIntegracionRedNN.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CIRSolicitudIntegracionRedNN> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public CIRSolicitudIntegracionRedNN saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionRedNN entidad) {
		return this.saveOrUpdate(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracionRedNN> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CIRSolicitudIntegracionRedNN t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<CIRSolicitudIntegracionRedNN> consulta = getEntityManager().createQuery(query,
        		CIRSolicitudIntegracionRedNN.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CIRSolicitudIntegracionRedNN> listado = consulta.getResultList();

        return listado;
	}

}
