package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INngSolicitudLiberacionDao;
import mx.ift.sns.modelo.cauto.NngSolcitudLiberacion;

@Stateless(name = "NngSolicitudLiberacion", mappedName = "NngSolicitudLiberacion")
@Remote(INngSolicitudLiberacionService.class)
public class NngSolicitudLiberacion implements INngSolicitudLiberacionService {

    /** DAO de sol liberacion. */
    @Inject
    private INngSolicitudLiberacionDao numSolicitadaDao;

    @Override
    public List<NngSolcitudLiberacion> findAll() throws Exception {
        return numSolicitadaDao.findAll();
    }

    @Override
    public NngSolcitudLiberacion saveOrUpdateSolLiberacion(NngSolcitudLiberacion entidad) throws Exception {
        return numSolicitadaDao.saveOrUpdateSolLiberacion(entidad);
    }

    @Override
    public List<NngSolcitudLiberacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return numSolicitadaDao.findByIdSolicitud(idSolicitud);
    }

}
