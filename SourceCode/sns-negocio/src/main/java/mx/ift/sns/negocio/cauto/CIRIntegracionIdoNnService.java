package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICIRIntegracionIdoNnDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionIdoNN;

@Stateless(name = "CIRIntegracionIdoNnService", mappedName = "CIRIntegracionIdoNnService")
@Remote(ICIRIntegracionIdoNnService.class)
public class CIRIntegracionIdoNnService implements ICIRIntegracionIdoNnService {

	/** DAO de asignacion MNC . */
    @Inject
	private ICIRIntegracionIdoNnDAO icirIntegracionIdoDAO;
	
	@Override
	public List<CIRSolicitudIntegracionIdoNN> findAll() throws Exception {
		return icirIntegracionIdoDAO.findAll();
	}

	@Override
	public CIRSolicitudIntegracionIdoNN saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionIdoNN entidad)
			throws Exception {
		return icirIntegracionIdoDAO.saveOrUpdateCIRSolicitudIntegracion(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracionIdoNN> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return icirIntegracionIdoDAO.findByIdSolicitud(idSolicitud);
	}

}
