package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICIRIntegracionIdoDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracion;

@Named
public class CIRIntegracionIdoDAOImpl extends BaseDAO<CIRSolicitudIntegracion> implements ICIRIntegracionIdoDAO {

	private static final Logger LOGGER = LoggerFactory.getLogger(CIRIntegracionIdoDAOImpl.class);
	
	@Override
	public List<CIRSolicitudIntegracion> findAll() {
		String query = "SELECT t FROM CIRSolicitudIntegracion t ORDER BY t.idSolicitud DESC";

        TypedQuery<CIRSolicitudIntegracion> consulta = getEntityManager().createQuery(query,
        		CIRSolicitudIntegracion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CIRSolicitudIntegracion> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public CIRSolicitudIntegracion saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracion entidad) {
		return this.saveOrUpdate(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracion> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CIRSolicitudIntegracion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<CIRSolicitudIntegracion> consulta = getEntityManager().createQuery(query,
        		CIRSolicitudIntegracion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CIRSolicitudIntegracion> listado = consulta.getResultList();

        return listado;
	}

}
