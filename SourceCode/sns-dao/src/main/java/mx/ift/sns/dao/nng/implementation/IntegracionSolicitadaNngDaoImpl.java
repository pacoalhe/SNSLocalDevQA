
package mx.ift.sns.dao.nng.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.nng.IIntegracionSolicitadaNngDao;
import mx.ift.sns.modelo.nng.EstatusIntegracionNngCIR;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;

/**
 * Clase que implementa el DAO de movimientos de base de datos de la tabla
 * IntegracionCIRSolicitadosNng
 * 
 * @author "Mayra Victoria"
 * @since 4 de diciembre de 2023
 * @version 1.0
 */
public class IntegracionSolicitadaNngDaoImpl extends BaseDAO<IntegracionCIRSolicitadosNng>
		implements IIntegracionSolicitadaNngDao {

	/** Logger de la clase. */
	private static final Logger logger = LoggerFactory.getLogger(IntegracionSolicitadaNngDaoImpl.class);

	@Override
	public List<IntegracionCIRSolicitadosNng> findAllIntegracionesSolicitadasBySolicitud(BigDecimal idSolicitud)
			throws Exception {
		logger.info("ENTRA A OBTENER TODAS LAS INTEGRACIONES SOLICITADAS DE UN ID");
		String consulta = "SELECT cir FROM IntegracionCIRSolicitadosNng cir WHERE cir.solicitudIntegracion.id=:idSolicitud and cir.estatusIntegracion.idEstatusIntegracion != :idEstatusIntegracion";
		TypedQuery<IntegracionCIRSolicitadosNng> query = getEntityManager().createQuery(consulta,
				IntegracionCIRSolicitadosNng.class);
		query.setParameter("idSolicitud", idSolicitud);
		query.setParameter("idEstatusIntegracion", EstatusIntegracionNngCIR.CANCELADO);
		List<IntegracionCIRSolicitadosNng> result = query.getResultList();
		
		if (logger.isDebugEnabled()) {
			logger.debug("CONSULTA:"+query.toString());
			logger.debug("Integraciones encontradas: " + result.size());
		}
		return result;
	}
	
	@Override
	public IntegracionCIRSolicitadosNng getIntegracionSolicitadaById(BigDecimal id) throws Exception {
		

		IntegracionCIRSolicitadosNng resultado = new IntegracionCIRSolicitadosNng();

        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<IntegracionCIRSolicitadosNng> query = cb.createQuery(IntegracionCIRSolicitadosNng.class);
        @SuppressWarnings("rawtypes")
		Root integracion = query.from(IntegracionCIRSolicitadosNng.class);
        query.where(cb.equal(integracion.get("id"), id));

        resultado = getEntityManager().createQuery(query).getSingleResult();
            
		return resultado;
	}
	
}
