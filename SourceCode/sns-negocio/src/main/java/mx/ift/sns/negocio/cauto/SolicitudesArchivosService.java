package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ISolicitudAutoDao;
import mx.ift.sns.modelo.cauto.SolicitudAutoEntity;
import mx.ift.sns.modelo.solicitud.Solicitud;

@Stateless(name = "SolicitudesArchivosService", mappedName = "SolicitudesArchivosService")
@Remote(ISolicitudService.class)
public class SolicitudesArchivosService implements ISolicitudService {

    /** DAO de sol solicitudes. */
    @Inject
    private ISolicitudAutoDao solSolicitudDao;

    @Override
    public List<Solicitud> findAll() throws Exception {
        return solSolicitudDao.findAll();
    }

    @Override
    public SolicitudAutoEntity saveOrUpdateSolicitud(SolicitudAutoEntity entidad) throws Exception {
        return solSolicitudDao.saveOrUpdateSolicitud(entidad);
    }

    /**
     * @Override public SolicitudAutoEntity findByIdArchivo(BigDecimal idArchivo) throws Exception { SolicitudAutoEntity
     *           solicitud = solSolicitudDao.findByIdArchivo(idArchivo); return solicitud; }
     */

    @Override
    public SolicitudAutoEntity findByFolioVE(BigDecimal idFolio) throws Exception {
        return solSolicitudDao.findByFolioVE(idFolio);
    }

    @Override
    public boolean existSolByFolioVE(BigDecimal idFolio) throws Exception {
        return solSolicitudDao.existSolByFolioVE(idFolio);
    }

    @Override
    public boolean existSolByFolioVEAndDiferentSolicitud(BigDecimal idFolio, BigDecimal idSolicitud) {
        return solSolicitudDao.existSolByFolioVEAndDiferentSolicitud(idFolio, idSolicitud);
    }
}
