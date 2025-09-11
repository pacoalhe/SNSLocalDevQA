package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INumCesionDao;
import mx.ift.sns.modelo.cauto.NumAutoCesion;

@Stateless(name = "NumCesionService", mappedName = "NumCesionService")
@Remote(INumCesionService.class)
public class NumCesionService implements INumCesionService {

    /** DAO de num cesion. */
    @Inject
    private INumCesionDao numSolicitadaDao;

    @Override
    public List<NumAutoCesion> findAll() throws Exception {
        return numSolicitadaDao.findAll();
    }

    @Override
    public NumAutoCesion saveOrUpdateNumCesion(NumAutoCesion entidad) throws Exception {
        return numSolicitadaDao.saveOrUpdateNumCesion(entidad);
    }

    @Override
    public List<NumAutoCesion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return numSolicitadaDao.findByIdSolicitud(idSolicitud);
    }

}
