package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICPSNLiberacionSolicitadaDao;
import mx.ift.sns.modelo.cpsn.LiberacionSolicitadaCpsn;

@Stateless(name = "CPSNLiberacionSolicitada", mappedName = "CPSNLiberacionSolicitada")
@Remote(ICPSNLiberacionSolicitadaService.class)
public class CPSNLiberacionSolicitadaService implements ICPSNLiberacionSolicitadaService{
	
	
	 @Inject
	    private ICPSNLiberacionSolicitadaDao asignacionSolicitadaDao;


	@Override
	public List<LiberacionSolicitadaCpsn> findLiberacionById(BigDecimal idSol) {
		// TODO Auto-generated method stub
		return asignacionSolicitadaDao.findById(idSol);
	}

}
