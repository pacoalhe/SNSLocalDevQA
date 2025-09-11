package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INngSolicitudAsignacionDao;
import mx.ift.sns.modelo.cauto.NngSolicitudAsignacion;

@Stateless(name = "NngSolicitudAsignacionService", mappedName = "NngSolicitudAsignacionService")
@Remote(INngSolicitudAsignacionService.class)
public class NngSolicitudAsignacionService implements INngSolicitudAsignacionService {

    /** DAO de sol asignacion. */
    @Inject
    private INngSolicitudAsignacionDao solicitudAsignacionDao;

    @Override
    public List<NngSolicitudAsignacion> findAll() throws Exception {
        return solicitudAsignacionDao.findAll();
    }

    @Override
    public NngSolicitudAsignacion saveOrUpdateSolAsignacion(NngSolicitudAsignacion entidad) throws Exception {
        return solicitudAsignacionDao.saveOrUpdateSolAsignacion(entidad);
    }

    @Override
    public List<NngSolicitudAsignacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return solicitudAsignacionDao.findByIdSolicitud(idSolicitud);
    }

}
