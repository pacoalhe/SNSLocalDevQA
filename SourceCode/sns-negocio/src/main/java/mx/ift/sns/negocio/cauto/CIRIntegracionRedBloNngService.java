package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICIRIntegracionRedBloNngDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedBloNNG;

@Stateless(name = "CIRIntegracionRedBloNngService", mappedName = "CIRIntegracionRedBloNngService")
@Remote(ICIRIntegracionRedBloNngService.class)
public class CIRIntegracionRedBloNngService implements ICIRIntegracionRedBloNngService {

	/** DAO . */
    @Inject
	private ICIRIntegracionRedBloNngDAO icirIntegracionRedDAO;
	
	@Override
	public List<CIRSolicitudIntegracionRedBloNNG> findAll() throws Exception {
		return icirIntegracionRedDAO.findAll();
	}

	@Override
	public CIRSolicitudIntegracionRedBloNNG saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionRedBloNNG entidad)
			throws Exception {
		return icirIntegracionRedDAO.saveOrUpdateCIRSolicitudIntegracion(entidad);
	}

	@Override
	public List<CIRSolicitudIntegracionRedBloNNG> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return icirIntegracionRedDAO.findByIdSolicitud(idSolicitud);
	}

}
