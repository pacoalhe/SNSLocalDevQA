package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICIRIntegracionRedEspNngDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedEspNNG;

@Named
public class CIRIntegracionRedEspNngDAOImpl extends BaseDAO<CIRSolicitudIntegracionRedEspNNG> implements ICIRIntegracionRedEspNngDAO {

	private static final Logger LOGGER = LoggerFactory.getLogger(CIRIntegracionRedNnDAOImpl.class);

	@Override
	public List<CIRSolicitudIntegracionRedEspNNG> findAll() {
		String query = "SELECT t FROM CIRSolicitudIntegracionRedEspNNG t ORDER BY t.idSolicitud DESC";

        TypedQuery<CIRSolicitudIntegracionRedEspNNG> consulta = getEntityManager().createQuery(query,
        		CIRSolicitudIntegracionRedEspNNG.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CIRSolicitudIntegracionRedEspNNG> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public CIRSolicitudIntegracionRedEspNNG saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionRedEspNNG entidad) {
		return this.saveOrUpdate(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracionRedEspNNG> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CIRSolicitudIntegracionRedEspNNG t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<CIRSolicitudIntegracionRedEspNNG> consulta = getEntityManager().createQuery(query,
        		CIRSolicitudIntegracionRedEspNNG.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CIRSolicitudIntegracionRedEspNNG> listado = consulta.getResultList();

        return listado;
	}

}
