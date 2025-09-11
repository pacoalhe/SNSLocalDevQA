package mx.ift.sns.dao.nng.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.nng.IIntegracionCIRRedistribuidaRedEspDAO;
import mx.ift.sns.modelo.nng.IntegracionCIRRedistribuidosRedEspNg;

/**
 * Implementación DAO para NumeracionRedistribuida.
 */
@Named
public class IntegracionCIRRedistribuidaRedEspDaoImpl  extends BaseDAO<IntegracionCIRRedistribuidosRedEspNg> implements 
	IIntegracionCIRRedistribuidaRedEspDAO {

	@Override
    public List<IntegracionCIRRedistribuidosRedEspNg> getNumeracionRedistribuidaById(BigDecimal pIdRedistSol) {

        String jpql = "SELECT nr FROM IntegracionCIRRedistribuidosRedEspNg nr WHERE nr.solicitudRedistribucion.id = :idRedistSol";
        TypedQuery<IntegracionCIRRedistribuidosRedEspNg> tQuery = this.getEntityManager().createQuery(jpql,
        		IntegracionCIRRedistribuidosRedEspNg.class);
        tQuery.setParameter("idRedistSol", pIdRedistSol);
        return tQuery.getResultList();
    }
}
