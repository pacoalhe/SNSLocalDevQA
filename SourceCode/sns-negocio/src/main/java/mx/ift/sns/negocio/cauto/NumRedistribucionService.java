package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INgRedistribucionDao;
import mx.ift.sns.modelo.cauto.NgAutoRedistribucion;

@Stateless(name = "NumRedistribucionService", mappedName = "NumRedistribucionService")
@Remote(INumRedistribucionService.class)
public class NumRedistribucionService implements INumRedistribucionService {

    /** DAO de num redistribucion. */
    @Inject
    private INgRedistribucionDao numSolicitadaDao;

    @Override
    public List<NgAutoRedistribucion> findAll() throws Exception {
        return numSolicitadaDao.findAll();
    }

    @Override
    public NgAutoRedistribucion saveOrUpdateNumRedistribucion(NgAutoRedistribucion entidad) throws Exception {
        return numSolicitadaDao.saveOrUpdateNumRedistribucion(entidad);
    }

    @Override
    public List<NgAutoRedistribucion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return numSolicitadaDao.findByIdSolicitud(idSolicitud);
    }

}
