package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NgSolicitudReportesUtil;

public interface INgSolicitudReportesUtilDao {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de NumeracionSolicitada
     */
    List<NgSolicitudReportesUtil> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @return object NumeracionSolicitada
     */
    NgSolicitudReportesUtil saveOrUpdateSolicitudReportesUtil(NgSolicitudReportesUtil entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @return listado de NumeracionSolicitada
     */
    List<NgSolicitudReportesUtil> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
	
	
}
