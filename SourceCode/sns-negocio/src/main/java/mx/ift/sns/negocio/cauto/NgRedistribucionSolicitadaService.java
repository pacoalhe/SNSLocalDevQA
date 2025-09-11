package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INgRedistribucionSolicitadaDao;
import mx.ift.sns.modelo.cauto.NgRedistribucionSolicitada;

@Stateless(name = "NgRedistribucionSolicitadaService", mappedName = "NgRedistribucionSolicitadaService")
@Remote(INgRedistribucionService.class)
public class NgRedistribucionSolicitadaService implements INgRedistribucionService {

    /** DAO de ng redistribucion. */
    @Inject
    private INgRedistribucionSolicitadaDao redisSolicitadaDao;

    @Override
    public List<NgRedistribucionSolicitada> findAll() throws Exception {
        return redisSolicitadaDao.findAll();
    }

    @Override
    public NgRedistribucionSolicitada saveOrUpdateRedistSolicitada(NgRedistribucionSolicitada entidad) throws Exception {
        return redisSolicitadaDao.saveOrUpdateRedistSolicitada(entidad);
    }

    @Override
    public List<NgRedistribucionSolicitada> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return redisSolicitadaDao.findByIdSolicitud(idSolicitud);
    }

}
