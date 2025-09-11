package mx.ift.sns.negocio.nng;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

import mx.ift.sns.modelo.filtros.FiltroBusquedaClaveServicio;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

/**
 * Interfaz para los servicios de la clave de servicio.
 * @author X23016PE
 */
public interface ISolicitudClaveServicio {
    /**
     * Obtiene todas las claves de servicio estean activas o inactivas.
     * @return List<SolicitudClaveServicioNng>
     */
    List<SolicitudClaveServicioNng> findAllClaveServicio() throws Exception;

    /**
     * Recupera el listado de Claves de Servicio que cumplen con el filtro de búsqueda.
     * @param pFiltros FiltroBusquedaClaveServicio
     * @return List<SolicitudClaveServicioNng>
     * @throws Exception ex
     */
    List<SolicitudClaveServicioNng> findAllClaveServicio(FiltroBusquedaClaveServicio pFiltros) throws Exception;

    /**
     * Recupera el listado de Claves de Servicio que cumplen con el codigo .
     * @param BigDecimal codigo
     * @return SolicitudClaveServicioNng
     * @throws Exception ex
     */
    SolicitudClaveServicioNng findClaveServicioCodigo(BigDecimal codigo) throws Exception;

    /**
     * Recupera una solicitud de clave servicio por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudClaveServicioNng
     */
    SolicitudClaveServicioNng getSolicitudClaveServicioById(BigDecimal pConsecutivo);

    /**
     * Obtiene el número de claves de servicio que cumplen los filtros de búsqueda.
     * @param pFiltros FiltroBusquedaClaveServicio
     * @return int
     * @throws Exception ex
     */
    int findAllClaveServicioCount(FiltroBusquedaClaveServicio pFiltros) throws Exception;

    /**
     * Función que guarda la clave de servicio.
     * @param claveServicio ClaveServicio
     * @param modoEdicion boolean
     * @return claveServicio ClaveServicio
     */
    SolicitudClaveServicioNng guardarClaveServicio(SolicitudClaveServicioNng claveServicio, boolean modoEdicion);

    /**
     * Función que valida que los datos a guardar de la clave de servicio.
     * @param claveServicio ClaveServicio
     * @param modoEdicion boolean
     * @return claveServicio ClaveServicio
     */
    SolicitudClaveServicioNng validaClaveServicio(SolicitudClaveServicioNng claveServicio, boolean modoEdicion);

    /**
     * Busca todas las claves de servicio activas.
     * @return List<ClaveServicio>
     */
    List<SolicitudClaveServicioNng> findAllClaveServicioActivas();

    /**
     * Obtiene la clave servicio por su codigo.
     * @param codigo codigo
     * @return clave servicio
     */
    SolicitudClaveServicioNng getClaveServicioByCodigo(BigDecimal codigo);

    /**
     * Busca todas las claves de servicio activas en la web.
     * @return List<ClaveServicio>
     */
    List<SolicitudClaveServicioNng> findAllClaveServicioActivasWeb();

    List<SolicitudClaveServicioNng> findWithQuery(Proveedor prov, TipoSolicitud tipoSol, Date fechaSolIni, Date fechaFin,
            BigDecimal folioVE);

    /**
     * Busca las claves de servicio en base a un codigo.
     * @return List<ClaveServicio>
     */
    List<SolicitudClaveServicioNng> findClaveServicioCodigoList(BigDecimal codigo);

    /**
     * Obtiene la clave servicio por clave.
     * @return clave servicio
     */
    SolicitudClaveServicioNng getSolicitudClaveServicioByClave(BigDecimal clave);
}
