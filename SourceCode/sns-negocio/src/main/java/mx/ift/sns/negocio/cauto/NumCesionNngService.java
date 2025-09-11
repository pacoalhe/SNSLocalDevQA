package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INumCesionNngDao;
import mx.ift.sns.modelo.cauto.NumAutoCesionNngM;

@Stateless(name = "NumCesionNngService", mappedName = "NumCesionNngService")
@Remote(INumCesionNngService.class)
public class NumCesionNngService implements INumCesionNngService {

    /** DAO de num cesion. */
    @Inject
    private INumCesionNngDao numSolicitadaDao;

    @Override
    public List<NumAutoCesionNngM> findAll() throws Exception {
        return numSolicitadaDao.findAll();
    }

    @Override
    public NumAutoCesionNngM saveOrUpdateNumCesion(NumAutoCesionNngM entidad) throws Exception {
        return numSolicitadaDao.saveOrUpdateNumCesion(entidad);
    }

    @Override
    public List<NumAutoCesionNngM> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return numSolicitadaDao.findByIdSolicitud(idSolicitud);
    }

}
