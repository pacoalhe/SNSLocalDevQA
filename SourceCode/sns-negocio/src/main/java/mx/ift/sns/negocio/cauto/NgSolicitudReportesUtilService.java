package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;


import mx.ift.sns.modelo.cauto.NgSolicitudReportesUtil;

import mx.ift.sns.dao.cauto.INgSolicitudReportesUtilDao;

@Stateless(name = "SolicitudReportesUtilNgService", mappedName = "SolicitudReportesUtilNgService")
@Remote(ISolicitudReportesUtilNgService.class)
public class NgSolicitudReportesUtilService implements ISolicitudReportesUtilNgService {

    /** DAO de ng liberacion. */
    @Inject
    private INgSolicitudReportesUtilDao reportesUtilDAao;

    @Override
    public List<NgSolicitudReportesUtil> findAll() throws Exception {
        return reportesUtilDAao.findAll();
    }

    @Override
    public NgSolicitudReportesUtil saveOrUpdateSolAsignacion(NgSolicitudReportesUtil entidad) throws Exception {
        return reportesUtilDAao.saveOrUpdateSolicitudReportesUtil(entidad);
    }
    
    @Override
    public List<NgSolicitudReportesUtil> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
        return reportesUtilDAao.findByIdSolicitud(idSolicitud);
    }



}
