package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICPSNLiberacionDAO;
import mx.ift.sns.modelo.cauto.CPSNAutoLiberacion;

@Stateless(name = "CPSNLiberacionService", mappedName = "CPSNLiberacionService")
@Remote(ICPSNLiberacionService.class)
public class CPSNLiberacionService implements ICPSNLiberacionService {
	
	/** DAO de liberacion CPSN . */
    @Inject
    private ICPSNLiberacionDAO liberacionSolicitadaDao;

	@Override
	public List<CPSNAutoLiberacion> findAll() throws Exception {
		return liberacionSolicitadaDao.findAll();
	}

	@Override
	public CPSNAutoLiberacion saveOrUpdateCPSNLiberacion(CPSNAutoLiberacion entidad) throws Exception {
		return liberacionSolicitadaDao.saveOrUpdateCPSNLiberacion(entidad);
	}

	@Override
	public List<CPSNAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return liberacionSolicitadaDao.findByIdSolicitud(idSolicitud);
	}



}
