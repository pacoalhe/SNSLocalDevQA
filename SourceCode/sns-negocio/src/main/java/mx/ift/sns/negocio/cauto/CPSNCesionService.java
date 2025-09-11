package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICPSNCesionDAO;
import mx.ift.sns.modelo.cauto.CPSNAutoCesion;

@Stateless(name = "CPSNCesionService", mappedName = "CPSNCesionService")
@Remote(ICPSNCesionService.class)
public class CPSNCesionService implements ICPSNCesionService {
	
	/** DAO de ng cesion . */
    @Inject
    private ICPSNCesionDAO cesionSolicitadaDao;

	@Override
	public List<CPSNAutoCesion> findAll() throws Exception {
		return cesionSolicitadaDao.findAll();
	}

	@Override
	public CPSNAutoCesion saveOrUpdateCPSNCesion(CPSNAutoCesion entidad) throws Exception {
		return cesionSolicitadaDao.saveOrUpdateCPSNCesion(entidad);
	}

	@Override
	public List<CPSNAutoCesion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return cesionSolicitadaDao.findByIdSolicitud(idSolicitud);
	}



}
