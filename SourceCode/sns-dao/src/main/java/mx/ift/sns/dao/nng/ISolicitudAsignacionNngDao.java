package mx.ift.sns.dao.nng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.nng.SolicitudAsignacionBloqueNng;
import mx.ift.sns.modelo.nng.SolicitudAsignacionNng;

/**
 * Interfaz del DAO de SolicitudAsignacionNng.
 * @author X36155QU
 */
public interface ISolicitudAsignacionNngDao extends IBaseDAO<SolicitudAsignacionNng> {

    /**
     * Obtiene todas las solicitudes de asignacion no geagraficas.
     * @return lista solicitudes
     */
    List<SolicitudAsignacionNng> findAllSolicitudesAsignacion();

    /**
     * Obtiene las solicitudes de asignacion no geagraficas.
     * @param filtros busqueda
     * @return lista solicitudes
     * @throws Exception error
     */
    List<SolicitudAsignacionNng> findAllSolicitudesAsignacion(FiltroBusquedaSolicitudes filtros) throws Exception;
    
    /**
     * Obtiene las solicitudes de asignacion no geagraficas.
     * @param filtros busqueda
     * @return lista solicitudes
     * @throws Exception error
     * @author MAVO
     */
    List<SolicitudAsignacionBloqueNng> findAllSolicitudesAsignacionBloque(FiltroBusquedaSolicitudes filtros) throws Exception;

    /**
     * Obiente el numero de solicitudes de asignacion no geagraficas.
     * @param filtros busqueda
     * @return total
     * @throws Exception error
     */
    Integer findAllSolicitudesAsignacionCount(FiltroBusquedaSolicitudes filtros) throws Exception;
    /**
     * Obiente el numero de solicitudes de asignacion no geagraficas.
     * @param filtros busqueda
     * @return total
     * @throws Exception error
     * @author MAVO
     */
    Integer findAllSolicitudesAsignacionBloqueCount(FiltroBusquedaSolicitudes filtros) throws Exception;

    /**
     * Recupera una Solicitud de Asignacion NNG con todas sus dependencias cargadas: Lista de Numeraciones Solicitadas,
     * Rangos Asignados y Oficios.
     * @param pSolicitud solicitud
     * @return solicitud
     */
    SolicitudAsignacionNng getSolicitudAsignacionEagerLoad(SolicitudAsignacionNng pSolicitud);
    
    /**
     * Recupera una Solicitud de Asignacion NNG Bloque con todas sus dependencias cargadas: Lista de Numeraciones Solicitadas,
     * Rangos Asignados y Oficios.
     * @param pSolicitud solicitud
     * @return solicitud
     */
    SolicitudAsignacionBloqueNng getSolicitudAsignacionBloqueEagerLoad(SolicitudAsignacionBloqueNng pSolicitud);
    /**
   	 * Recupera una Solicitud de Asignacion NNG Bloque todas sus dependencias
   	 * cargadas: Lista de Numeraciones Solicitadas, Rangos Asignados y Oficios.
   	 * 
   	 * @param id de la solicitud
   	 * @return solicitud
   	 */
    SolicitudAsignacionBloqueNng getSolicitudAsignacionByConsecutivo(BigDecimal consecutivo);
    
    /**
   	 * Recupera una Solicitud de Asignacion NNG Específica todas sus dependencias
   	 * cargadas: Lista de Numeraciones Solicitadas, Rangos Asignados y Oficios.
   	 * 
   	 * @param id de la solicitud
   	 * @return solicitud
   	 */
    SolicitudAsignacionNng getSolicitudAsignacionEspByConsecutivo(BigDecimal consecutivo);

}
