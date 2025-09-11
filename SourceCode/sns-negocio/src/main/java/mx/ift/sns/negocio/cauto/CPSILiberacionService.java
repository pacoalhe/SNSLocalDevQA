package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICPSILiberacionDAO;
import mx.ift.sns.modelo.cauto.CPSIAutoLiberacion;

@Stateless(name = "CPSILiberacionService", mappedName = "CPSILiberacionService")
@Remote(ICPSILiberacionService.class)
public class CPSILiberacionService implements ICPSILiberacionService {
	
	/** DAO de liberacion CPSI . */
    @Inject
    private ICPSILiberacionDAO liberacionSolicitadaDao;

	@Override
	public List<CPSIAutoLiberacion> findAll() throws Exception {
		return liberacionSolicitadaDao.findAll();
	}

	@Override
	public CPSIAutoLiberacion saveOrUpdateCPSILiberacion(CPSIAutoLiberacion entidad) throws Exception {
		return liberacionSolicitadaDao.saveOrUpdateCPSILiberacion(entidad);
	}

	@Override
	public List<CPSIAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return liberacionSolicitadaDao.findByIdSolicitud(idSolicitud);
	}



}
