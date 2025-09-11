package mx.ift.sns.dao.ng.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.ng.IIntegracionCIRRedistribuidaRedDAO;
import mx.ift.sns.modelo.ng.IntegracionCIRRedistribuidosREDNg;

/**
 * Implementación DAO para NumeracionRedistribuida.
 */
@Named
public class IntegracionCIRRedistribuidaRedDaoImpl  
	extends BaseDAO<IntegracionCIRRedistribuidosREDNg> implements IIntegracionCIRRedistribuidaRedDAO {

	@Override
    public List<IntegracionCIRRedistribuidosREDNg> getNumeracionRedistribuidaById(BigDecimal pIdRedistSol) {

        String jpql = "SELECT nr FROM IntegracionCIRRedistribuidosREDNg nr WHERE nr.solicitudRedistribucion.id = :idRedistSol";
        TypedQuery<IntegracionCIRRedistribuidosREDNg> tQuery = this.getEntityManager().createQuery(jpql,
        		IntegracionCIRRedistribuidosREDNg.class);
        tQuery.setParameter("idRedistSol", pIdRedistSol);
        return tQuery.getResultList();
    }
}
