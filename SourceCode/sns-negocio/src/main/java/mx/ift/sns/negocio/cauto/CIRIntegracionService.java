package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICIRIntegracionDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracion;

@Stateless(name = "CIRIntegracionService", mappedName = "CIRIntegracionService")
@Remote(ICIRIntegracionService.class)
public class CIRIntegracionService implements ICIRIntegracionService {

	/** DAO de integracion NNg . */
    @Inject
	private ICIRIntegracionDAO iCIRIntegracionDAO;
	
	@Override
	public List<CIRSolicitudIntegracion> findAll() throws Exception {
		return iCIRIntegracionDAO.findAll();
	}

	@Override
	public CIRSolicitudIntegracion saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracion entidad)
			throws Exception {
		return iCIRIntegracionDAO.saveOrUpdateCIRSolicitudIntegracion(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return iCIRIntegracionDAO.findByIdSolicitud(idSolicitud);
	}

}
