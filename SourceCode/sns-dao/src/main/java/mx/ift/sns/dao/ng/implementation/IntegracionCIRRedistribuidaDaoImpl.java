package mx.ift.sns.dao.ng.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.ng.IIntegracionCIRRedistribuidaDAO;
import mx.ift.sns.modelo.ng.IntegracionCIRRedistribuidosNg;

/**
 * Implementación DAO para NumeracionRedistribuida.
 */
@Named
public class IntegracionCIRRedistribuidaDaoImpl  extends BaseDAO<IntegracionCIRRedistribuidosNg> implements 
		IIntegracionCIRRedistribuidaDAO {

	@Override
    public List<IntegracionCIRRedistribuidosNg> getNumeracionRedistribuidaById(BigDecimal pIdRedistSol) {

        String jpql = "SELECT nr FROM IntegracionCIRRedistribuidosNg nr WHERE nr.solicitudRedistribucion.id = :idRedistSol";
        TypedQuery<IntegracionCIRRedistribuidosNg> tQuery = this.getEntityManager().createQuery(jpql,
        		IntegracionCIRRedistribuidosNg.class);
        tQuery.setParameter("idRedistSol", pIdRedistSol);
        return tQuery.getResultList();
    }
}
