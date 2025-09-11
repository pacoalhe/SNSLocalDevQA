package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NgSolicitudReportesUtil;


public interface ISolicitudReportesUtilNgService {
	
	/**
     * Consulta de todos las solicitudes en sol_solicitud
     * @return listado de solicitudes
     */
    List<NgSolicitudReportesUtil> findAll() throws Exception;

    NgSolicitudReportesUtil saveOrUpdateSolAsignacion(NgSolicitudReportesUtil entidad) throws Exception;
    
    List<NgSolicitudReportesUtil> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

}
