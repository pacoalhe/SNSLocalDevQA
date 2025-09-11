package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INumCesionEspecificosNngDao;
import mx.ift.sns.modelo.cauto.NumAutoCesionEspecificosNngM;

@Stateless(name = "NumCesionEspecificosNngService", mappedName = "NumCesionEspecificosNngService")
@Remote(INumCesionEspecificosNngService.class)
public class NumCesionEspecificosNngService implements INumCesionEspecificosNngService {

    /** DAO de num cesion. */
    @Inject
    private INumCesionEspecificosNngDao numSolicitadaDao;

    @Override
    public List<NumAutoCesionEspecificosNngM> findAll() throws Exception {
        return numSolicitadaDao.findAll();
    }

    @Override
    public NumAutoCesionEspecificosNngM saveOrUpdateNumCesion(NumAutoCesionEspecificosNngM entidad) throws Exception {
        return numSolicitadaDao.saveOrUpdateNumCesion(entidad);
    }

    @Override
    public List<NumAutoCesionEspecificosNngM> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return numSolicitadaDao.findByIdSolicitud(idSolicitud);
    }

}
