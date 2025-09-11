package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;


import mx.ift.sns.dao.cauto.INngSolicitudReportesUtilDao;

import mx.ift.sns.modelo.cauto.NngSolicitudReportesUtil;

@Stateless(name = "SolicitudReportesUtilNngService", mappedName = "SolicitudReportesUtilNngService")
@Remote(ISolicitudReportesUtilNngService.class)
public class SolicitudReportesUtilNngServiceImpl implements ISolicitudReportesUtilNngService {
	/** DAO de ng liberacion. */
    @Inject
    private INngSolicitudReportesUtilDao reportesUtilDao;
    
    @Override
    public List<NngSolicitudReportesUtil> findAll() throws Exception {
        return reportesUtilDao.findAll();
    }

    @Override
    public NngSolicitudReportesUtil saveOrUpdateSolReportesUtil(NngSolicitudReportesUtil entidad) throws Exception {
        return reportesUtilDao.saveOrUpdateSolicitudReportesUtilNng(entidad);
    }
    
    @Override
    public List<NngSolicitudReportesUtil> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return reportesUtilDao.findByIdSolicitud(idSolicitud);
    }
}
