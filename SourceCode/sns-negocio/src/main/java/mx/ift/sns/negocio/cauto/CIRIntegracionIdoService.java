package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICIRIntegracionIdoDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracion;

@Stateless(name = "CIRIntegracionIdoService", mappedName = "CIRIntegracionIdoService")
@Remote(ICIRIntegracionIdoService.class)
public class CIRIntegracionIdoService implements ICIRIntegracionIdoService {

	/** DAO de asignacion MNC . */
    @Inject
	private ICIRIntegracionIdoDAO icirIntegracionIdoDAO;
	
	@Override
	public List<CIRSolicitudIntegracion> findAll() throws Exception {
		return icirIntegracionIdoDAO.findAll();
	}

	@Override
	public CIRSolicitudIntegracion saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracion entidad)
			throws Exception {
		return icirIntegracionIdoDAO.saveOrUpdateCIRSolicitudIntegracion(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return icirIntegracionIdoDAO.findByIdSolicitud(idSolicitud);
	}

}
