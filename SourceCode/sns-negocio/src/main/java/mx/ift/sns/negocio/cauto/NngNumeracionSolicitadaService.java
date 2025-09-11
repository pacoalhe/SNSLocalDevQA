package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.nng.INumeracionSolicitadaNngDao;
import mx.ift.sns.modelo.cauto.NngCesionSolicitada;
import mx.ift.sns.modelo.cauto.NngLiberacionCancelacionSolicitada;
import mx.ift.sns.modelo.cauto.NngLiberacionDevolucionSolicitada;
import mx.ift.sns.modelo.cauto.NumSolicitadaNngAutoEntity;
import mx.ift.sns.modelo.nng.NumeracionSolicitadaNng;

@Stateless(name = "NngNumeracionSolicitadaService", mappedName = "NngNumeracionSolicitadaService")
@Remote(INumNngSolicitadaService.class)
public class NngNumeracionSolicitadaService implements INumNngSolicitadaService{

	/** DAO de num solicitada. */
    @Inject
    private INumeracionSolicitadaNngDao numSolicitadaNngDao;

    @Override
    public List<NumeracionSolicitadaNng> findAll() throws Exception {
        return numSolicitadaNngDao.findAll();
    }

    @Override
    public List<NumSolicitadaNngAutoEntity> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return numSolicitadaNngDao.findByIdSolicitud(idSolicitud);
    }

    @Override
	public List<NngLiberacionCancelacionSolicitada> findByIdSolicitudLiberacionCancelacion(BigDecimal idSolicitud) {
		return numSolicitadaNngDao.findByIdSolicitudLiberacionCancelacion(idSolicitud);
	}

    @Override
	public List<NngCesionSolicitada> findByIdSolicitudCesionNNGEsp(BigDecimal idSolicitud) {
		return numSolicitadaNngDao.findByIdSolicitudCesionNNGEsp(idSolicitud);
	}

    @Override
	public List<NngCesionSolicitada> findByIdSolicitudCesionNNGBlo(BigDecimal idSolicitud) {
		return numSolicitadaNngDao.findByIdSolicitudCesionNNGBlo(idSolicitud);
	}

    @Override
	public List<NngLiberacionDevolucionSolicitada> findByIdSolicitudLiberacionDevolucion(BigDecimal idSolicitud) {
		return numSolicitadaNngDao.findByIdSolicitudLiberacionDevolucion(idSolicitud);
	}
}
