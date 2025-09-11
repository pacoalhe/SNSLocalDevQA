package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICPSICesionDAO;
import mx.ift.sns.modelo.cauto.CPSIAutoCesion;

@Stateless(name = "CPSICesionService", mappedName = "CPSICesionService")
@Remote(ICPSICesionService.class)
public class CPSICesionService implements ICPSICesionService {
	
	/** DAO de ng cesion . */
    @Inject
    private ICPSICesionDAO cesionSolicitadaDao;

	@Override
	public List<CPSIAutoCesion> findAll() throws Exception {
		return cesionSolicitadaDao.findAll();
	}

	@Override
	public CPSIAutoCesion saveOrUpdateCPSICesion(CPSIAutoCesion entidad) throws Exception {
		return cesionSolicitadaDao.saveOrUpdateCPSICesion(entidad);
	}

	@Override
	public List<CPSIAutoCesion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return cesionSolicitadaDao.findByIdSolicitud(idSolicitud);
	}



}
