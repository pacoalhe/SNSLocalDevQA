package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INngSolicitudReportesUtilDao;
import mx.ift.sns.modelo.cauto.NngSolicitudReportesUtil;

public class NngSolicitudReportesUtilDaoImpl extends BaseDAO<NngSolicitudReportesUtil> implements INngSolicitudReportesUtilDao {

	 private static final Logger LOGGER = LoggerFactory.getLogger(NngSolicitudReportesUtil.class);
	 
	 @Override
	    public List<NngSolicitudReportesUtil> findAll() {
	        String query = "SELECT t FROM NngSolicitudReportesUtil t ORDER BY t.idSolicitud DESC";

	        TypedQuery<NngSolicitudReportesUtil> consulta = getEntityManager().createQuery(query,
	        		NngSolicitudReportesUtil.class);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<NngSolicitudReportesUtil> listado = consulta.getResultList();

	        return listado;
	    }

	    @Override
	    public NngSolicitudReportesUtil saveOrUpdateSolicitudReportesUtilNng(NngSolicitudReportesUtil entidad) {
	        return this.saveOrUpdate(entidad);
	    }

	    @Override
	    public List<NngSolicitudReportesUtil> findByIdSolicitud(BigDecimal idSolicitud) {
	        String query = "SELECT t FROM NngSolicitudReportesUtil t WHERE t.idSolicitud = :idSolicitud";

	        TypedQuery<NngSolicitudReportesUtil> consulta = getEntityManager().createQuery(query,
	        		NngSolicitudReportesUtil.class);
	        consulta.setParameter("idSolicitud", idSolicitud);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<NngSolicitudReportesUtil> listado = consulta.getResultList();

	        return listado;
	    }
}
