package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INumSolicitadaAutoDao;
import mx.ift.sns.modelo.cauto.NumSolicitadaAutoEntity;
import mx.ift.sns.modelo.ng.NumeracionSolicitada;

@Stateless(name = "NumSolicitadaArchivosService", mappedName = "NumSolicitadaArchivosService")
@Remote(INumSolicitadaService.class)
public class NumSolicitadaArchivosService implements INumSolicitadaService {

    /** DAO de num solicitada. */
    @Inject
    private INumSolicitadaAutoDao numSolicitadaDao;

    @Override
    public List<NumeracionSolicitada> findAll() throws Exception {
        return numSolicitadaDao.findAll();
    }

    @Override
    public NumSolicitadaAutoEntity saveOrUpdateNumSolicitada(NumSolicitadaAutoEntity entidad) throws Exception {
        return numSolicitadaDao.saveOrUpdateNumSolicitada(entidad);
    }

    @Override
    public List<NumSolicitadaAutoEntity> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return numSolicitadaDao.findByIdSolicitud(idSolicitud);
    }

}
