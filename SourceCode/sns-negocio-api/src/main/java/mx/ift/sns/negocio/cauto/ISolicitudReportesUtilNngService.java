package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NngSolicitudReportesUtil;

public interface ISolicitudReportesUtilNngService {
	/**
     * Consulta de todos las solicitudes en sol_solicitud
     * @return listado de solicitudes
     */
    List<NngSolicitudReportesUtil> findAll() throws Exception;

    NngSolicitudReportesUtil saveOrUpdateSolReportesUtil(NngSolicitudReportesUtil entidad) throws Exception;
    
    List<NngSolicitudReportesUtil> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
