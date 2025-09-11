package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cpsn.LiberacionSolicitadaCpsn;

public interface ICPSNLiberacionSolicitadaService {

	
	List<LiberacionSolicitadaCpsn> findLiberacionById(BigDecimal idSol);
}
