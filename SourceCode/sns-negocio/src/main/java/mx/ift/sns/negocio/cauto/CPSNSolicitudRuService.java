package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICPSNSolicitudRuDao;
import mx.ift.sns.modelo.cauto.CPSNSolicitudRu;

@Stateless(name = "CPSNSolicitudRuService", mappedName = "CPSNSolicitudRuService")
@Remote(ICPSNSolicitudRuService.class)
public class CPSNSolicitudRuService implements ICPSNSolicitudRuService {
	/** DAO de ng liberacion. */
    @Inject
    private ICPSNSolicitudRuDao reportesRuCpsnDao;
    
    @Override
    public List<CPSNSolicitudRu> findAll() throws Exception {
        return reportesRuCpsnDao.findAll();
    }

    @Override
    public CPSNSolicitudRu saveOrUpdateCpsnSolicitudRu(CPSNSolicitudRu entidad) throws Exception {
        return reportesRuCpsnDao.saveOrUpdateCpsnSolicitudRu(entidad);
    }
    
    @Override
    public List<CPSNSolicitudRu> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return reportesRuCpsnDao.findByIdSolicitud(idSolicitud);
    }
}
