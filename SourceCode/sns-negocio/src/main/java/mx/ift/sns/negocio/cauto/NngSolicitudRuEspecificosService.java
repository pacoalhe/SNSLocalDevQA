package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.INngSolicitudRuEspecificosDao;
import mx.ift.sns.modelo.cauto.NngSolicitudRuEspecificos;


@Stateless(name = "NngSolicitudRuEspecificosService", mappedName = "NngSolicitudRuEspecificosService")
@Remote(ISolicitudRuEspecificosService.class)
public class NngSolicitudRuEspecificosService implements ISolicitudRuEspecificosService {
	
	/** DAO de ng liberacion. */
    @Inject
    private INngSolicitudRuEspecificosDao reportesRuEspecificosDao;
    
    @Override
    public List<NngSolicitudRuEspecificos> findAll() throws Exception {
        return reportesRuEspecificosDao.findAll();
    }

    @Override
    public NngSolicitudRuEspecificos saveOrUpdateSolicitudRuEspecificosNng(NngSolicitudRuEspecificos entidad) throws Exception {
        return reportesRuEspecificosDao.saveOrUpdateSolicitudRuEspecificosNng(entidad);
    }
    
    @Override
    public List<NngSolicitudRuEspecificos> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return reportesRuEspecificosDao.findByIdSolicitud(idSolicitud);
    }

}
