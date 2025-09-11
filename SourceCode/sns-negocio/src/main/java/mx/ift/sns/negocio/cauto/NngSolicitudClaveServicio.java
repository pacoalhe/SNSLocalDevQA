package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INngSolicitudClaveServicioDao;
import mx.ift.sns.modelo.cauto.NngSolcitudClaveServicio;

@Stateless(name = "NngSolicitudClaveServicio", mappedName = "NngSolicitudClaveServicio")
@Remote(INngSolicitudClaveServicioService.class)
public class NngSolicitudClaveServicio implements INngSolicitudClaveServicioService {

    /** DAO de sol liberacion. */
    @Inject
    private INngSolicitudClaveServicioDao numSolicitadaDao;

    @Override
    public List<NngSolcitudClaveServicio> findAll() throws Exception {
        return numSolicitadaDao.findAll();
    }

    @Override
    public NngSolcitudClaveServicio saveOrUpdateSolClaveServicio(NngSolcitudClaveServicio entidad) throws Exception {
        return numSolicitadaDao.saveOrUpdateSolClaveServicio(entidad);

    }

    @Override
    public List<NngSolcitudClaveServicio> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return numSolicitadaDao.findByIdSolicitud(idSolicitud);
    }

}
