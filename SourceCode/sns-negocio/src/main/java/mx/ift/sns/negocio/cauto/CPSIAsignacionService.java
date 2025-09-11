package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICPSIAsignacionDAO;
import mx.ift.sns.modelo.cauto.CPSIAutoAsignacion;

@Stateless(name = "CPSIAsignacionService", mappedName = "CPSIAsignacionService")
@Remote(ICPSIAsignacionService.class)
public class CPSIAsignacionService implements ICPSIAsignacionService {
	
	/** DAO de asignacion CPSI . */
    @Inject
    private ICPSIAsignacionDAO asignacionSolicitadaDao;

	@Override
	public List<CPSIAutoAsignacion> findAll() throws Exception {
		return asignacionSolicitadaDao.findAll();
	}

	@Override
	public CPSIAutoAsignacion saveOrUpdateCPSIAsignacion(CPSIAutoAsignacion entidad) throws Exception {
		return asignacionSolicitadaDao.saveOrUpdateCPSIAsignacion(entidad);
	}

	@Override
	public List<CPSIAutoAsignacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return asignacionSolicitadaDao.findByIdSolicitud(idSolicitud);
	}

}
