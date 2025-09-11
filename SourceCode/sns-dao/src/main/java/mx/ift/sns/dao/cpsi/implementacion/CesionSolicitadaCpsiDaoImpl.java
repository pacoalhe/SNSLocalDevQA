package mx.ift.sns.dao.cpsi.implementacion;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cpsi.ICesionSolicitadaCpsiDao;
import mx.ift.sns.modelo.cpsi.CesionSolicitadaCpsi;
import mx.ift.sns.modelo.solicitud.Solicitud;

public class CesionSolicitadaCpsiDaoImpl extends BaseDAO<CesionSolicitadaCpsi> implements ICesionSolicitadaCpsiDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(CesionSolicitadaCpsiDaoImpl.class);

	@Override
	public CesionSolicitadaCpsi getCesionSolicitadaCpsi(BigDecimal cpsi, Solicitud solicitud) {
			StringBuffer sbQuery = new StringBuffer("SELECT r FROM CesionSolicitadaCpsi r WHERE ");
	        sbQuery.append("r.solicitudCesion.id = :idSolSolicitud").append(" AND ");
	        sbQuery.append("r.idCpsi = :cpsi").append(" AND ");
	        sbQuery.append("r.estatus.codigo = :estatus ");
	        
	        TypedQuery<CesionSolicitadaCpsi> query = getEntityManager().createQuery(sbQuery.toString(), CesionSolicitadaCpsi.class);
	        query.setParameter("idSolSolicitud", solicitud.getId());
	        query.setParameter("cpsi", cpsi); 
	        query.setParameter("estatus", "C"); 
	        
	        CesionSolicitadaCpsi cesionSolicitadaCpsi = null;
	        try {
	        	cesionSolicitadaCpsi = query.getSingleResult();
	            if (LOGGER.isDebugEnabled()) {
	                LOGGER.debug("RangoNng encontrado: " + cesionSolicitadaCpsi.toString());
	            }
	        } catch (NoResultException nre) {
	            if (LOGGER.isDebugEnabled()) {
	                LOGGER.debug("cesionSolicitadaCpsi no encontrada por idSolSolicitud {}");
	            }
	        }

	        return cesionSolicitadaCpsi;
	}
	
    @Override
    public List<CesionSolicitadaCpsi> findByIdSolicitudCesion(BigDecimal idSolicitud) {
        String query = "SELECT t FROM CesionSolicitadaCpsi t WHERE t.solicitudCesion.id = :idSolicitud";

        TypedQuery<CesionSolicitadaCpsi> consulta = getEntityManager().createQuery(query,
        		CesionSolicitadaCpsi.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());

        return consulta.getResultList();
    }
 

}
