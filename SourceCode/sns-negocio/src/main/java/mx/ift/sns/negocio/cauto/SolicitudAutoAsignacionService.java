package mx.ift.sns.negocio.cauto;

import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ISolicitudAutoAsignacionDao;
import mx.ift.sns.modelo.cauto.SolicitudAutoAsignacion;

@Stateless(name = "SolicitudAutoAsignacionService", mappedName = "SolicitudAutoAsignacionService")
@Remote(ISolicitudAutoAsignacionService.class)
public class SolicitudAutoAsignacionService implements ISolicitudAutoAsignacionService {

    /** DAO de sol solicitudes. */
    @Inject
    private ISolicitudAutoAsignacionDao solSolicitudDao;

    @Override
    public List<SolicitudAutoAsignacion> findAll() throws Exception {
        return solSolicitudDao.findAll();
    }

    @Override
    public SolicitudAutoAsignacion saveOrUpdateSolAsignacion(SolicitudAutoAsignacion entidad) throws Exception {
        return solSolicitudDao.saveOrUpdateSolAsignacion(entidad);
    }

}
