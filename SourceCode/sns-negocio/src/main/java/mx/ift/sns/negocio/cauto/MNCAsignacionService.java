package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.IMNCAsignacionDAO;
import mx.ift.sns.modelo.cauto.MNCAutoAsignacion;

@Stateless(name = "MNCAsignacionService", mappedName = "MNCAsignacionService")
@Remote(IMNCAsignacionService.class)
public class MNCAsignacionService implements IMNCAsignacionService {

	/** DAO de asignacion MNC . */
    @Inject
	private IMNCAsignacionDAO asignacionDAO;

	@Override
	public List<MNCAutoAsignacion> findAll() throws Exception {
		return asignacionDAO.findAll();
	}

	@Override
	public MNCAutoAsignacion saveOrUpdateMNCAsignacion(MNCAutoAsignacion entidad) throws Exception {
		return asignacionDAO.saveOrUpdateMNCAsignacion(entidad);
	}

	@Override
	public List<MNCAutoAsignacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return asignacionDAO.findByIdSolicitud(idSolicitud);
	}

}
