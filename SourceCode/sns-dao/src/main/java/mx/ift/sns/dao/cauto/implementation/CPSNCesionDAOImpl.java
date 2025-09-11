package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICPSNCesionDAO;
import mx.ift.sns.modelo.cauto.CPSNAutoCesion;

@Named
public class CPSNCesionDAOImpl extends  BaseDAO<CPSNAutoCesion> implements ICPSNCesionDAO {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(CPSNCesionDAOImpl.class);

	@Override
	public List<CPSNAutoCesion> findAll() {
		String query = "SELECT t FROM CPSNAutoCesion t ORDER BY t.idSolicitud DESC";

        TypedQuery<CPSNAutoCesion> consulta = getEntityManager().createQuery(query,
        		CPSNAutoCesion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSNAutoCesion> listado = consulta.getResultList();

        return listado;
	}

	@Override
	public CPSNAutoCesion saveOrUpdateCPSNCesion(CPSNAutoCesion entidad) {
		 return this.saveOrUpdate(entidad);
	}

	@Override
	public List<CPSNAutoCesion> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CPSNAutoCesion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<CPSNAutoCesion> consulta = getEntityManager().createQuery(query,
        		CPSNAutoCesion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CPSNAutoCesion> listado = consulta.getResultList();

        return listado;
	}

}
