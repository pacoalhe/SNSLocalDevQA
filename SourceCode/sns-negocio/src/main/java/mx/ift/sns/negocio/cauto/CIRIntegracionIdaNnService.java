package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICIRIntegracionIdaNnDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionIdaNN;

@Stateless(name = "CIRIntegracionIdaNnService", mappedName = "CIRIntegracionIdaNnService")
@Remote(ICIRIntegracionIdaNnService.class)
public class CIRIntegracionIdaNnService implements ICIRIntegracionIdaNnService {

	/** DAO de asignacion MNC . */
    @Inject
	private ICIRIntegracionIdaNnDAO icirIntegracionIdaDAO;
	
	@Override
	public List<CIRSolicitudIntegracionIdaNN> findAll() throws Exception {
		return icirIntegracionIdaDAO.findAll();
	}

	@Override
	public CIRSolicitudIntegracionIdaNN saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionIdaNN entidad)
			throws Exception {
		return icirIntegracionIdaDAO.saveOrUpdateCIRSolicitudIntegracion(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracionIdaNN> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return icirIntegracionIdaDAO.findByIdSolicitud(idSolicitud);
	}

}
