package mx.ift.sns.dao.nng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesClavesServicio;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;

/**
 * Interfaz del DAO de SolicitudClaveServicioNng.
 * @author X36155QU
 */
public interface ISolicitudClaveServicioNngDao extends IBaseDAO<SolicitudClaveServicioNng> {

    /**
     * Obtiene todas las solicitudes de clave servicio.
     * @return lista SolicitudClaveServicioNng
     */
    List<SolicitudClaveServicioNng> findAllSolicitudesClaveServicio();

    /**
     * Recupera una solicitud de clave servicio por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudClaveServicioNng
     */
    SolicitudClaveServicioNng getSolicitudClaveServicioById(BigDecimal pConsecutivo);

    /**
     * Obtiene las solicitudes de clave serviciono geagraficas.
     * @param filtros busqueda
     * @return lista solicitudes
     * @throws Exception error
     */
    List<SolicitudClaveServicioNng> findAllSolicitudesClaveServicio(FiltroBusquedaSolicitudesClavesServicio filtros) throws Exception;

    /**
     * Obiente el numero de solicitudes de clave serviciono geagraficas.
     * @param filtros busqueda
     * @return total
     * @throws Exception error
     */
    Integer findAllSolicitudesClaveServicioCount(FiltroBusquedaSolicitudesClavesServicio filtros) throws Exception;

    /**
     * Recupera una Solicitud de clave servicioNNG con todas sus dependencias cargadas: Lista de Numeraciones
     * Solicitadas, Rangos Asignados y Oficios.
     * @param pSolicitud solicitud
     * @return solicitud
     */
    SolicitudClaveServicioNng getSolicitudClaveServicioEagerLoad(SolicitudClaveServicioNng pSolicitud);

    SolicitudClaveServicioNng findClaveServicioCodigo(BigDecimal codigo);

    SolicitudClaveServicioNng getSolicitudClaveServicioByClave(BigDecimal clave);

}
