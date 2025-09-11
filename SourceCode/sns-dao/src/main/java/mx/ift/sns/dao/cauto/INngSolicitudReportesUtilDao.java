package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NngSolicitudReportesUtil;

public interface INngSolicitudReportesUtilDao {
	
	/**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de NumeracionSolicitada
     */
    List<NngSolicitudReportesUtil> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @return object NumeracionSolicitada
     */
    NngSolicitudReportesUtil saveOrUpdateSolicitudReportesUtilNng(NngSolicitudReportesUtil entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @return listado de NumeracionSolicitada
     */
    List<NngSolicitudReportesUtil> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

}
