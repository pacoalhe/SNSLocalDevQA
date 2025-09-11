package mx.ift.sns.dao.nng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.nng.SolicitudRuEspecificosNng;


public interface ISolicitudRuEspecificosNngDao extends IBaseDAO<SolicitudRuEspecificosNng> {
	
	 /**
  * Recupera la lista de Solicitudes completa, sin filtros.
  * @return lista de solicitudes
  */
 List<SolicitudRuEspecificosNng> findAllSolicitudesRuEspecificosNng();


 /**
  * Recupera una solicitud de redistribución por su identificador.
  * @param pConsecutivo Identificador de la solicitud.
  * @return SolicitudRuEspecificosNng
  */
 SolicitudRuEspecificosNng getSolicitudRuEspecificosNngById(BigDecimal pConsecutivo);
 
 /**
  * Recupera la lista de solicitudes de reportes de utilizacion en función de los filtros dados.
  * @param pFiltrosSolicitud filtros de busqueda
  * @return lista de solicitudes de reportes de utilizacion filtrada
  */
 List<SolicitudRuEspecificosNng> findAllSolicitudesReportesUtilizacionEspecificos(FiltroReportesUtilizacion pFiltrosSolicitud);

 /**
  * Recupera el número de solicitudes de reporte de utilizacion que cumplen los filtros dados.
  * @param pFiltrosSolicitud filtros de busqueda
  * @return número de solicitudes de reportes de utilizacion
  */
 int findAllSolicitudesReportesUtilizacionEspecificosCount(FiltroReportesUtilizacion pFiltrosSolicitud);
 
 /**
  * Recupera una Solicitud de reportes util numeración nacional con todas sus dependencias cargadas.
  * @param pSolicitud Solicitud a cargar
  * @return SolicitudRuProvistaNng
  */
 SolicitudRuEspecificosNng getSolicitudReporteUtilEspecificoEagerLoad(SolicitudRuEspecificosNng pSolicitud);

}
