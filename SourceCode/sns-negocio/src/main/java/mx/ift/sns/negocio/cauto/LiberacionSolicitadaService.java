package mx.ift.sns.negocio.cauto;

import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ILiberacionSolicitadaDao;
import mx.ift.sns.modelo.cauto.LiberacionSolicitadaEntity;

@Stateless(name = "LiberacionSolicitadaService", mappedName = "LiberacionSolicitadaService")
@Remote(ILiberacionSolicitadaService.class)
public class LiberacionSolicitadaService implements ILiberacionSolicitadaService {

    /** DAO de sol liberacion. */
    @Inject
    private ILiberacionSolicitadaDao solLiberacionDao;

    @Override
    public List<LiberacionSolicitadaEntity> findAll() throws Exception {
        return solLiberacionDao.findAll();
    }

    @Override
    public LiberacionSolicitadaEntity saveOrUpdateLiberacion(LiberacionSolicitadaEntity entidad) throws Exception {
        return solLiberacionDao.saveOrUpdateLiberacion(entidad);
    }

}
