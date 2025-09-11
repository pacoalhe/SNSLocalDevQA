package mx.ift.sns.dao.solicitud;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

/**
 * Clase interfaz solicitudes.
 */
public interface ISolicitudDao {

    /**
     * Recupera la lista de solicitudes en función de los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return List<Solicitud>
     */
    List<Solicitud> findAllSolicitudes(FiltroBusquedaSolicitudes pFiltrosSolicitud);

    /**
     * Recupera el número de solicitudes que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de liberación
     */
    int findAllSolicitudesCount(FiltroBusquedaSolicitudes pFiltrosSolicitud);

    // /**
    // * Recupera una Solicitud de Consolidacion con todas sus dependencias cargadas.
    // * @param pSolicitud Solicitud a cargar
    // * @return SolicitudLiberacionNg
    // */
    // Solicitud getSolicitudEagerLoad(Solicitud pSolicitud);

    /**
     * Recupera el tipo de solicitud al que pertenece la solicitud con el consecutivo indicado.
     * @param pConsecutivo Identificador de la solicitud.
     * @return TipoSolicitud
     */
    TipoSolicitud getTipoSolicitudById(BigDecimal pConsecutivo);

    /**
     * Recupera la lista de solicitudes NNG en función de los filtros dados.
     * @param pFiltrosSolicitud filtros
     * @return List<Solicitud>
     */
    List<Solicitud> findAllSolicitudesNng(FiltroBusquedaSolicitudes pFiltrosSolicitud);

    /**
     * Recupera el número de solicitudes NNG que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de liberación
     */
    int findAllSolicitudesNngCount(FiltroBusquedaSolicitudes pFiltrosSolicitud);

    /**
     * Comprueba si una solictud tiene rangos.
     * @param solicitud solictud
     * @return true/false
     */
    boolean isSolicitudWithRangos(Solicitud solicitud);

    /**
     * Compueba si existen solicitudes en trámite para el nir dado.
     * @param idNir Nir
     * @return boolean
     */
    boolean isSolicitudPendieteByNir(BigDecimal idNir);

    /**
     * Compueba si existen solicitudes en trámite para el identificador de folioVE
     * @param BigDecimal idFolio
     * @return boolean
     */
    boolean existSolByFolioVE(BigDecimal idFolio);

    /**
     * Buscar solicitudes en trámite para el identificador de folioVE
     * @param BigDecimal idFolio
     * @return objeto Solicitud
     */
    Solicitud findByFolioVE(BigDecimal idFolio);

    /**
     * Metodo que permite realizar el guardado de una solicitud
     * @return object solicitud
     */
    Solicitud saveOrUpdateSolicitud(Solicitud entidad);

    /**
     * Actualiza el estado de la solicitud CA
     * @param status Solicitud
     */
    void updateStatusSolicitudOficio(Solicitud status);

    /**
     * Actualiza el estado de la Solicitud.
     * @param solicitudReq
     * @param status
     * @param statusCurrentDate
     */
    void updateEstadoBySolicitudStatus(Solicitud solicitudReq, String status, Date statusCurrentDate);

    /**
     * Metodo que devuelve el listado de todas las solicitudes que tienen estatus PROGRAMADA - M
     * @return lista de objeto Solicitud
     * @throws Exception
     */
    List<Solicitud> findSolicitudesProgramadas();

    /**
     * Buscar solicitudes en trámite para el identificador de folioVE.
     * @param BigDecimal idFolio
     * @return Solicitud
     */
    Solicitud getByFolioVE(BigDecimal idFolio);

    /**
     * Actualiza a un estado de solicitud.
     * @param solicitudReq
     * @param estado
     * @return Solicitud
     */
    Solicitud updateEstadoSolicitud(Solicitud solicitudReq, String estado);

	Solicitud getByIdSolicitud(BigDecimal idFolio);
	
    
    /**
     * Metodo que devuelve el listado de todas las solicitudes que tienen estatus Prevencion - P
     * @return lista de objeto Solicitud
     * @throws Exception
     */
    List<Solicitud> findSolicitudesPrevenidas() throws Exception;
    
    /**
     * Metodo que devuelve el listado de todas las solicitudes que tienen estatus Prorroga - R
     * @return lista de objeto Solicitud
     * @throws Exception
     */
    List<Solicitud> findSolicitudesProrroga() throws Exception;

    /**
     * Actualiza a un estado de solicitud.
     * @param idsolicitud
     */
    Solicitud actualizarSolicitudesPrevenidas(Solicitud idSolicitud);
	
    /**
     * Actualiza a un estado de solicitud.
     * @param idsolicitud
     */
    Solicitud actualizarSolicitudesconProrroga(Solicitud idSolicitud);
}
