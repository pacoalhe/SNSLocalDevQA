package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICIRIntegracionRedBloNngDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedBloNNG;

@Named
public class CIRIntegracionRedBloNngDAOImpl extends BaseDAO<CIRSolicitudIntegracionRedBloNNG> implements ICIRIntegracionRedBloNngDAO {

	private static final Logger LOGGER = LoggerFactory.getLogger(CIRIntegracionRedBloNngDAOImpl.class);

	@Override
	public List<CIRSolicitudIntegracionRedBloNNG> findAll() {
		String query = "SELECT t FROM CIRSolicitudIntegracionRedBloNNG t ORDER BY t.idSolicitud DESC";

        TypedQuery<CIRSolicitudIntegracionRedBloNNG> consulta = getEntityManager().createQuery(query,
        		CIRSolicitudIntegracionRedBloNNG.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CIRSolicitudIntegracionRedBloNNG> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public CIRSolicitudIntegracionRedBloNNG saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionRedBloNNG entidad) {
		return this.saveOrUpdate(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracionRedBloNNG> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CIRSolicitudIntegracionRedBloNNG t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<CIRSolicitudIntegracionRedBloNNG> consulta = getEntityManager().createQuery(query,
        		CIRSolicitudIntegracionRedBloNNG.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CIRSolicitudIntegracionRedBloNNG> listado = consulta.getResultList();

        return listado;
	}

}
