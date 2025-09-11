package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICPSNAsignacionDAO;
import mx.ift.sns.modelo.cauto.CPSNAutoAsignacion;
import mx.ift.sns.modelo.cauto.CPSNNumeracionSolicitada;

@Stateless(name = "CPSNAsignacionService", mappedName = "CPSNAsignacionService")
@Remote(ICPSNAsignacionService.class)
public class CPSNAsignacionService implements ICPSNAsignacionService {
	
	/** DAO de asignacion CPSN . */
    @Inject
    private ICPSNAsignacionDAO asignacionSolicitadaDao;

	@Override
	public List<CPSNAutoAsignacion> findAll() throws Exception {
		return asignacionSolicitadaDao.findAll();
	}

	@Override
	public CPSNAutoAsignacion saveOrUpdateCPSNAsignacion(CPSNAutoAsignacion entidad) throws Exception {
		return asignacionSolicitadaDao.saveOrUpdateCPSNAsignacion(entidad);
	}

	@Override
	public List<CPSNAutoAsignacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return asignacionSolicitadaDao.findByIdSolicitud(idSolicitud);
	}

	@Override
	public List<CPSNNumeracionSolicitada> findNumeracionSolicitadaByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return asignacionSolicitadaDao.findNumeracionSolicitadaByIdSolicitud(idSolicitud);
	}

}
