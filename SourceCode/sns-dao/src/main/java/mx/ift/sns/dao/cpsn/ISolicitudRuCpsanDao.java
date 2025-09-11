package mx.ift.sns.dao.cpsn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cpsn.RuSolicitadaCpsn;
import mx.ift.sns.modelo.cpsn.SolicitudRuCpsn;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesCpsn;


public interface ISolicitudRuCpsanDao extends IBaseDAO<SolicitudRuCpsn>  {
	
	/**
     * Recupera la lista de Solicitudes de asignacion completa, sin filtros.
     * @return lista de solicitudes de reportes de utilización CPSN
     */
    List<SolicitudRuCpsn> findAllSolicitudesRu();

    /**
     * Recupera una solicitud de Asignación por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudRuCpsn
     */
    SolicitudRuCpsn getSolicitudRuById(BigDecimal pConsecutivo);

    /**
     * Recupera la lista de solicitudes de asignación en función de los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return lista de solicitudes de reportes de utilizacion filtrada
     */
    List<SolicitudRuCpsn> findAllSolicitudesReportesUtilizacion(FiltroBusquedaSolicitudesCpsn pFiltrosSolicitud);

    /**
     * Recupera el número de solicitudes de asignación que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de reportes de utilizacion
     */
    int findAllSolicitudesReportesUtilizacionCount(FiltroBusquedaSolicitudesCpsn pFiltrosSolicitud);
    
    /**
     * Recupera una Solicitud de reportes de utilizacion con todas sus dependencias cargadas.
     * @param pSolicitud Solicitud a cargar
     * @return SolicitudRuCpsn
     */
    SolicitudRuCpsn getSolicitudReporteUtilEagerLoad(SolicitudRuCpsn pSolicitud);
    
    List<RuSolicitadaCpsn> findAllRegistrosReporteUtilizacion(BigDecimal pSolicitud, BigDecimal fecha);

}
