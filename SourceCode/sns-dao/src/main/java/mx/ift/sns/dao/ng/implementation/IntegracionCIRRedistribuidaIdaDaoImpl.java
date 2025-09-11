package mx.ift.sns.dao.ng.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.ng.IIntegracionCIRRedistribuidaIdaDAO;
import mx.ift.sns.modelo.ng.IntegracionCIRRedistribuidosIDANg;

/**
 * Implementación DAO para NumeracionRedistribuida.
 */
@Named
public class IntegracionCIRRedistribuidaIdaDaoImpl  extends BaseDAO<IntegracionCIRRedistribuidosIDANg> implements 
		IIntegracionCIRRedistribuidaIdaDAO {

	@Override
    public List<IntegracionCIRRedistribuidosIDANg> getNumeracionRedistribuidaById(BigDecimal pIdRedistSol) {

        String jpql = "SELECT nr FROM IntegracionCIRRedistribuidosIDANg nr WHERE nr.solicitudRedistribucion.id = :idRedistSol";
        TypedQuery<IntegracionCIRRedistribuidosIDANg> tQuery = this.getEntityManager().createQuery(jpql,
        		IntegracionCIRRedistribuidosIDANg.class);
        tQuery.setParameter("idRedistSol", pIdRedistSol);
        return tQuery.getResultList();
    }
}
