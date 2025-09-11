package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cpsn.LiberacionSolicitadaCpsn;

public interface ICPSNLiberacionSolicitadaDao extends IBaseDAO<LiberacionSolicitadaCpsn> {
	
	List<LiberacionSolicitadaCpsn> findById(BigDecimal idSolicitud);

}
