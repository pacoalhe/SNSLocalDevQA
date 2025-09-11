package mx.ift.sns.dao.nng.implementation;

import java.math.BigDecimal;

import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.nng.ICesionSolicitadaNngDao;
import mx.ift.sns.modelo.nng.CesionSolicitadaNng;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.series.EstadoRango;

public class CesionSolicitadaNngDaoImpl extends BaseDAO<CesionSolicitadaNng> implements ICesionSolicitadaNngDao{
    private static final Logger LOGGER = LoggerFactory.getLogger(RangoSerieNngDaoImpl.class);

	@Override
	public CesionSolicitadaNng getCesionSolicitadaNngbyIdSolicitud(BigDecimal idSolSolicitud, BigDecimal claveI,
			BigDecimal idSerieI, Proveedor cedente, String numeracionInicioI, String numeracionInicioF) {
        StringBuffer sbQuery = new StringBuffer("SELECT r FROM CesionSolicitadaNng r WHERE ");
        sbQuery.append("r.solicitudCesion.id = :idSolSolicitud").append(" AND ");
        sbQuery.append("r.idClaveServicio = :claveServicio").append(" AND ");
        sbQuery.append("r.sna = :sna").append(" AND ");
        sbQuery.append("r.proveedorCesionario = :asignatario").append(" AND ");
        sbQuery.append("r.numInicio = :numeracionInicioI").append(" AND ");
        sbQuery.append("r.numFinal = :numeracionInicioF").append(" AND ");
        sbQuery.append("r.estatus.codigo = :estatus");

        TypedQuery<CesionSolicitadaNng> query = getEntityManager().createQuery(sbQuery.toString(), CesionSolicitadaNng.class);
        query.setParameter("idSolSolicitud", idSolSolicitud);
        query.setParameter("claveServicio", claveI);
        query.setParameter("sna", idSerieI);
        query.setParameter("asignatario", cedente);
        query.setParameter("numeracionInicioI", String.valueOf(numeracionInicioI));
        query.setParameter("numeracionInicioF", String.valueOf(numeracionInicioF));       
        query.setParameter("estatus", "C");        

        
        CesionSolicitadaNng cesionSolicitadaNng = null;
        try {
        	cesionSolicitadaNng = query.getSingleResult();
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("RangoNng encontrado: " + cesionSolicitadaNng.toString());
            }
        } catch (NoResultException nre) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("CesionSolicitadaNng no encontrada por idSolSolicitud {}",
                		idSolSolicitud);
            }
        }

        return cesionSolicitadaNng;
	}



}
