package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INumLiberacionDao;
import mx.ift.sns.modelo.cauto.NumAutoLiberacion;

@Stateless(name = "NumLiberacionService", mappedName = "NumLiberacionService")
@Remote(INumLiberacionService.class)
public class NumLiberacionService implements INumLiberacionService {

    /** DAO de num liberacion. */
    @Inject
    private INumLiberacionDao numSolicitadaDao;

    @Override
    public List<NumAutoLiberacion> findAll() throws Exception {
        return numSolicitadaDao.findAll();
    }

    @Override
    public NumAutoLiberacion saveOrUpdateNumLiberacion(NumAutoLiberacion entidad) throws Exception {
        return numSolicitadaDao.saveOrUpdateNumLiberacion(entidad);
    }

    @Override
    public List<NumAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return numSolicitadaDao.findByIdSolicitud(idSolicitud);
    }
}
