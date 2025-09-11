package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INgCesionSolicitadaDao;
import mx.ift.sns.modelo.cauto.NgCesionSolicitada;

@Stateless(name = "NgCesionSolicitadaService", mappedName = "NgCesionSolicitadaService")
@Remote(INgCesionService.class)
public class NgCesionSolicitadaService implements INgCesionService {

    /** DAO de ng cesion . */
    @Inject
    private INgCesionSolicitadaDao cesionSolicitadaDao;

    @Override
    public List<NgCesionSolicitada> findAll() throws Exception {
        return cesionSolicitadaDao.findAll();
    }

    @Override
    public NgCesionSolicitada saveOrUpdateNgCesion(NgCesionSolicitada entidad) throws Exception {
        return cesionSolicitadaDao.saveOrUpdateCesion(entidad);
    }

    @Override
    public List<NgCesionSolicitada> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return cesionSolicitadaDao.findByIdSolicitud(idSolicitud);
    }

}
