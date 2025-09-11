package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICIRIntegracionRedEspNngDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedEspNNG;

@Stateless(name = "CIRIntegracionRedEspNngService", mappedName = "CIRIntegracionRedEspNngService")
@Remote(ICIRIntegracionRedEspNngService.class)
public class CIRIntegracionRedEspNngService implements ICIRIntegracionRedEspNngService {

	/** DAO . */
    @Inject
	private ICIRIntegracionRedEspNngDAO icirIntegracionRedDAO;
	
	@Override
	public List<CIRSolicitudIntegracionRedEspNNG> findAll() throws Exception {
		return icirIntegracionRedDAO.findAll();
	}

	@Override
	public CIRSolicitudIntegracionRedEspNNG saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionRedEspNNG entidad)
			throws Exception {
		return icirIntegracionRedDAO.saveOrUpdateCIRSolicitudIntegracion(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracionRedEspNNG> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return icirIntegracionRedDAO.findByIdSolicitud(idSolicitud);
	}

}
