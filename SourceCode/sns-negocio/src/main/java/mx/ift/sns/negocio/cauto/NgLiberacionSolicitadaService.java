package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INgLiberacionSolicitadaDao;
import mx.ift.sns.modelo.cauto.NgLiberacionSolicitada;

@Stateless(name = "NgLiberacionSolicitadaService", mappedName = "NgLiberacionSolicitadaService")
@Remote(INgLiberacionSolicitadaService.class)
public class NgLiberacionSolicitadaService implements INgLiberacionSolicitadaService {

    /** DAO de ng liberacion. */
    @Inject
    private INgLiberacionSolicitadaDao liberacionSolicitadaDao;

    @Override
    public List<NgLiberacionSolicitada> findAll() throws Exception {
        return liberacionSolicitadaDao.findAll();
    }

    @Override
    public NgLiberacionSolicitada saveOrUpdateLibSolicitada(NgLiberacionSolicitada entidad) throws Exception {
        return liberacionSolicitadaDao.saveOrUpdateLibSolicitada(entidad);
    }

    @Override
    public List<NgLiberacionSolicitada> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return liberacionSolicitadaDao.findByIdSolicitud(idSolicitud);
    }

}
