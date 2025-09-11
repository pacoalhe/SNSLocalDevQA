package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INngSolicitudProvistaDao;
import mx.ift.sns.modelo.cauto.NngSolicitudProvista;

@Stateless(name = "NngSolicitudProvistaService", mappedName = "NngSolicitudProvistaService")
@Remote(ISolicitudProvistaNngService.class)
public class NngSolicitudProvistaService implements ISolicitudProvistaNngService {
	/** DAO de ng liberacion. */
    @Inject
    private INngSolicitudProvistaDao reportesRuProvistaDao;
    
    @Override
    public List<NngSolicitudProvista> findAll() throws Exception {
        return reportesRuProvistaDao.findAll();
    }

    @Override
    public NngSolicitudProvista saveOrUpdateSolicitudProvistaNng(NngSolicitudProvista entidad) throws Exception {
        return reportesRuProvistaDao.saveOrUpdateSolicitudProvistaNng(entidad);
    }
    
    @Override
    public List<NngSolicitudProvista> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return reportesRuProvistaDao.findByIdSolicitud(idSolicitud);
    }

}


