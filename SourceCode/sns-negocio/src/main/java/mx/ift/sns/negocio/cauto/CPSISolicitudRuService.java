package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICPSISolicitudRuDao;
import mx.ift.sns.modelo.cauto.CPSISolcititudRu;

@Stateless(name = "CPSISolicitudRuService", mappedName = "CPSISolicitudRuService")
@Remote(ICPSISolicitudRuService.class)
public class CPSISolicitudRuService  implements ICPSISolicitudRuService {
	
	/** DAO de ng liberacion. */
    @Inject
    private ICPSISolicitudRuDao reportesRuCpsiDao;
    
    @Override
    public List<CPSISolcititudRu> findAll() throws Exception {
        return reportesRuCpsiDao.findAll();
    }

    @Override
    public CPSISolcititudRu saveOrUpdateCpsiSolicitudRu(CPSISolcititudRu entidad) throws Exception {
        return reportesRuCpsiDao.saveOrUpdateCpsiSolicitudRu(entidad);
    }
    
    @Override
    public List<CPSISolcititudRu> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return reportesRuCpsiDao.findByIdSolicitud(idSolicitud);
    }
}
