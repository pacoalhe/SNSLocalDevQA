package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;
import mx.ift.sns.dao.cauto.ICPSILiberacionSolicitadaDAO;
import mx.ift.sns.modelo.cpsi.LiberacionSolicitadaCpsi;

@Stateless(name = "CPSILiberacionSolicitadaService", mappedName = "CPSILiberacionSolicitadaService")
@Remote(ICPSILiberacionSolicitadaService.class)
public class CPSILiberacionSolicitadaService implements ICPSILiberacionSolicitadaService {
	
	/** DAO de liberacion CPSI . */
    @Inject
    private ICPSILiberacionSolicitadaDAO liberacionSolicitadaDAO;


	@Override
	public List<LiberacionSolicitadaCpsi> buscarLiberacionSolicitadaPorId(BigDecimal idSolicitud) {
		return liberacionSolicitadaDAO.buscarLiberacionSolicitadaPorId(idSolicitud);
	}



}
