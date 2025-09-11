package mx.ift.sns.negocio.cauto;


import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cpsi.ICesionSolicitadaCpsiDao;
import mx.ift.sns.modelo.cpsi.CesionSolicitadaCpsi;


@Stateless(name = "CpsiCesionSolicitadaService", mappedName = "CpsiCesionSolicitadaService")
@Remote(ICPSICesionSolicitadaService.class)
public class CpsiCesionSolicitadaService implements ICPSICesionSolicitadaService{
	/** DAO de num solicitada. */
    @Inject
    private ICesionSolicitadaCpsiDao numCesionSolicitadDao;
    
	@Override
	public List<CesionSolicitadaCpsi> findByIdSolicitudCesion(BigDecimal idSolicitud) {
		return numCesionSolicitadDao.findByIdSolicitudCesion(idSolicitud);
	}
	
}
