package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;


import mx.ift.sns.dao.cauto.INngSolicitudRuProvistaDao;

import mx.ift.sns.modelo.cauto.NngSolicitudRuProvista;

@Stateless(name = "NngSolicitudRuProvistaService", mappedName = "NngSolicitudRuProvistaService")
@Remote(ISolicitudRuProvistaNngService.class)
public class NngSolicitudRuProvistaService implements ISolicitudRuProvistaNngService {
	/** DAO de ng liberacion. */
    @Inject
    private INngSolicitudRuProvistaDao reportesRuProvistaDao;
    
    @Override
    public List<NngSolicitudRuProvista> findAll() throws Exception {
        return reportesRuProvistaDao.findAll();
    }

    @Override
    public NngSolicitudRuProvista saveOrUpdateSolicitudRuProvistaNng(NngSolicitudRuProvista entidad) throws Exception {
        return reportesRuProvistaDao.saveOrUpdateSolicitudRuProvistaNng(entidad);
    }
    
    @Override
    public List<NngSolicitudRuProvista> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return reportesRuProvistaDao.findByIdSolicitud(idSolicitud);
    }

}
