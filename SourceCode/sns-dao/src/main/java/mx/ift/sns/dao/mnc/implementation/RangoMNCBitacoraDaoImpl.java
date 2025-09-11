package mx.ift.sns.dao.mnc.implementation;

import java.math.BigDecimal;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.mnc.IRangoMNCBitacoraDao;
import mx.ift.sns.modelo.mnc.RangoMNCBitacora;

/**
 * Implementación de los métodos para base de datos de la bitácora de rango de códigos de red moviles.
 */
@Named
public class RangoMNCBitacoraDaoImpl extends BaseDAO<RangoMNCBitacora> implements IRangoMNCBitacoraDao {

	/** Logger de la clase. */
    private static final Logger log = LoggerFactory.getLogger(RangoMNCBitacoraDaoImpl.class);

    @Override
    public RangoMNCBitacora findFirstBitacoraPorMNCyPorProveedor(BigDecimal idMNC, BigDecimal idPst) {

    	StringBuilder sbQuery = new StringBuilder();
        sbQuery.append("SELECT ran FROM RangoMNCBitacora ran ");
        sbQuery.append("WHERE ran.mnc.id.idMNC = :idMNC ");
        sbQuery.append("AND ran.asignatario.id = :idPst ");
        sbQuery.append("ORDER BY ran.idRangoMNCBitacora DESC ");
        
        TypedQuery<RangoMNCBitacora> tQuery = getEntityManager().createQuery(sbQuery.toString(), RangoMNCBitacora.class);
        tQuery.setParameter("idMNC", idMNC);
        tQuery.setParameter("idPst", idPst);
        tQuery.setMaxResults(1);
        tQuery.setFirstResult(0);

        RangoMNCBitacora rangoBitacora = null;

        try {
        	rangoBitacora = tQuery.getSingleResult();
            if (log.isDebugEnabled()) {
                log.debug("Rango bitacora encontrado: {}", rangoBitacora.getIdRangoMNCBitacora());
            }
        } catch (NoResultException nre) {
            if (log.isDebugEnabled()) {
            	log.debug("Rango no encontrado. idMNC {}, idPst {}", idMNC, idPst);
            }
        }
        
        return rangoBitacora;
    }
    
}
