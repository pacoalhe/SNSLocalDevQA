package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICIRIntegracionRedNnDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedNN;

@Stateless(name = "CIRIntegracionRedNnService", mappedName = "CIRIntegracionRedNnService")
@Remote(ICIRIntegracionRedNnService.class)
public class CIRIntegracionRedNnService implements ICIRIntegracionRedNnService {

	/** DAO . */
    @Inject
	private ICIRIntegracionRedNnDAO icirIntegracionRedDAO;
	
	@Override
	public List<CIRSolicitudIntegracionRedNN> findAll() throws Exception {
		return icirIntegracionRedDAO.findAll();
	}

	@Override
	public CIRSolicitudIntegracionRedNN saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionRedNN entidad)
			throws Exception {
		return icirIntegracionRedDAO.saveOrUpdateCIRSolicitudIntegracion(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracionRedNN> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return icirIntegracionRedDAO.findByIdSolicitud(idSolicitud);
	}

}
