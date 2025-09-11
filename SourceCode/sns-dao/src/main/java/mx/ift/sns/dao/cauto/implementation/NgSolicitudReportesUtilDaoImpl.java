package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INgSolicitudReportesUtilDao;

import mx.ift.sns.modelo.cauto.NgSolicitudReportesUtil;


public class NgSolicitudReportesUtilDaoImpl extends BaseDAO<NgSolicitudReportesUtil> implements INgSolicitudReportesUtilDao {

	
	   private static final Logger LOGGER = LoggerFactory.getLogger(NgSolicitudReportesUtil.class);

	    @Override
	    public List<NgSolicitudReportesUtil> findAll() {
	        String query = "SELECT t FROM NgSolicitudReportesUtil t ORDER BY t.idSolicitud DESC";

	        TypedQuery<NgSolicitudReportesUtil> consulta = getEntityManager().createQuery(query,
	        		NgSolicitudReportesUtil.class);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<NgSolicitudReportesUtil> listado = consulta.getResultList();

	        return listado;
	    }

	    @Override
	    public NgSolicitudReportesUtil saveOrUpdateSolicitudReportesUtil(NgSolicitudReportesUtil entidad) {
	        return this.saveOrUpdate(entidad);
	    }

	    @Override
	    public List<NgSolicitudReportesUtil> findByIdSolicitud(BigDecimal idSolicitud) {
	        String query = "SELECT t FROM NgSolicitudReportesUtil t WHERE t.idSolicitud = :idSolicitud";

	        TypedQuery<NgSolicitudReportesUtil> consulta = getEntityManager().createQuery(query,
	        		NgSolicitudReportesUtil.class);
	        consulta.setParameter("idSolicitud", idSolicitud);
	        LOGGER.info("Query=> " + consulta.toString());
	        List<NgSolicitudReportesUtil> listado = consulta.getResultList();

	        return listado;
	    }
	
	
}
