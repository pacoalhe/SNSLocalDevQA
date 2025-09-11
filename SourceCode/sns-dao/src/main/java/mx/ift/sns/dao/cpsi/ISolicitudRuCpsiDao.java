package mx.ift.sns.dao.cpsi;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cpsi.RuSolicitadaCpsi;
import mx.ift.sns.modelo.cpsi.SolicitudRuCpsi;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesCPSI;


public interface ISolicitudRuCpsiDao extends IBaseDAO<SolicitudRuCpsi>  {
	
	/**
     * Recupera la lista de Solicitudes de asignacion completa, sin filtros.
     * @return lista de solicitudes de reportes de utilización CPSI
     */
    List<SolicitudRuCpsi> findAllSolicitudesRu();

    /**
     * Recupera una solicitud de Asignación por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudRuCpsi
     */
    SolicitudRuCpsi getSolicitudRuById(BigDecimal pConsecutivo);
    
    /**
     * Recupera la lista de solicitudes de asignación en función de los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return lista de solicitudes de reportes de utilizacion filtrada
     */
    List<SolicitudRuCpsi> findAllSolicitudesReportesUtilizacion(FiltroBusquedaSolicitudesCPSI pFiltrosSolicitud);

    /**
     * Recupera el número de solicitudes de asignación que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de reportes de utilizacion
     */
    int findAllSolicitudesReportesUtilizacionCount(FiltroBusquedaSolicitudesCPSI pFiltrosSolicitud);
    
    /**
     * Recupera una Solicitud de reportes de utilizacion con todas sus dependencias cargadas.
     * @param pSolicitud Solicitud a cargar
     * @return SolicitudRuCpsi
     */
    SolicitudRuCpsi getSolicitudReporteUtilEagerLoad(SolicitudRuCpsi pSolicitud);
    
    
    List<RuSolicitadaCpsi> findAllRegistrosReporteUtilizacion(BigDecimal pSolicitud, BigDecimal fecha);

}
