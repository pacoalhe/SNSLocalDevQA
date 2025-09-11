package mx.ift.sns.dao.ng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.ng.SolicitudReportesUtilNg;

/**
 * Clase interfaz solicitudes de redistribución.
 */
public interface ISolicitudReportesUtilNgDao extends IBaseDAO<SolicitudReportesUtilNg> {
	
	 /**
     * Recupera la lista de Solicitudes completa, sin filtros.
     * @return lista de solicitudes
     */
    List<SolicitudReportesUtilNg> findAllSolicitudesReportesUtil();


    /**
     * Recupera una solicitud de redistribución por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudCesionNg
     */
    SolicitudReportesUtilNg getSolicitudReportesUtilById(BigDecimal pConsecutivo);
    
    
    /**
     * Recupera el número de solicitudes de reportes de utilizacion de numeraciones nacionales que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de reportes de utilizacion
     */
    int findAllSolicitudesReportesUtilizacionNnCount(FiltroReportesUtilizacion pFiltrosSolicitud);

    /**
     * Recupera la lista de solicitudes de reportes de utilización de numeraciones nacionales en función de los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return lista de solicitudes de reportes de utilización filtrada
     */
    List<SolicitudReportesUtilNg> findAllSolicitudesReportesUtilizacionNn(FiltroReportesUtilizacion pFiltrosSolicitud);


    /**
     * Recupera una Solicitud de reportes util de numeraciones nacionales con todas sus dependencias cargadas.
     * @param pSolicitud Solicitud a cargar
     * @return SolicitudReportesUtilNg
     */
    SolicitudReportesUtilNg getSolicitudReporteUtilEagerLoad(SolicitudReportesUtilNg pSolicitud);

}
