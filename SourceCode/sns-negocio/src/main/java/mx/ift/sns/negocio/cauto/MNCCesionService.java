package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.IMNCCesionDAO;
import mx.ift.sns.modelo.cauto.MNCAutoCesion;

@Stateless(name = "MNCCesionService", mappedName = "MNCCesionService")
@Remote(IMNCCesionService.class)
public class MNCCesionService implements IMNCCesionService {

	/** DAO de asignacion MNC . */
    @Inject
	private IMNCCesionDAO cesionDAO;

	@Override
	public List<MNCAutoCesion> findAll() throws Exception {
		return cesionDAO.findAll();
	}

	@Override
	public MNCAutoCesion saveOrUpdateMNCCesion(MNCAutoCesion entidad) throws Exception {
		return cesionDAO.saveOrUpdateMNCCesion(entidad);
	}

	@Override
	public List<MNCAutoCesion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return cesionDAO.findByIdSolicitud(idSolicitud);
	}

}
