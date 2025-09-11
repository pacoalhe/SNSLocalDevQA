package mx.ift.sns.negocio.nng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesClavesServicio;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.nng.CesionSolicitadaEspecificosNng;
import mx.ift.sns.modelo.nng.CesionSolicitadaNng;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosRedBloNng;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosRedEspNng;
import mx.ift.sns.modelo.nng.LiberacionSolicitadaCancelacionNng;
import mx.ift.sns.modelo.nng.LiberacionSolicitadaNng;
import mx.ift.sns.modelo.nng.NumeracionAsignadaNng;
import mx.ift.sns.modelo.nng.NumeracionAsignadaNngBloque;
import mx.ift.sns.modelo.nng.NumeracionSolicitadaNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.RedistribucionSolicitadaNng;
import mx.ift.sns.modelo.nng.SolicitudAsignacionBloqueNng;
import mx.ift.sns.modelo.nng.SolicitudAsignacionNng;
import mx.ift.sns.modelo.nng.SolicitudCesionEspecificosNng;
import mx.ift.sns.modelo.nng.SolicitudCesionNng;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedBloNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedEspNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionCancelacionNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionNng;
import mx.ift.sns.modelo.nng.SolicitudLineasActivasNng;
import mx.ift.sns.modelo.nng.SolicitudProvistaNng;
import mx.ift.sns.modelo.nng.SolicitudRedistribucionNng;
import mx.ift.sns.modelo.nng.SolicitudReportesUtilNng;
import mx.ift.sns.modelo.nng.SolicitudRuEspecificosNng;
import mx.ift.sns.modelo.nng.SolicitudRuProvistaNng;
import mx.ift.sns.modelo.nng.TipoAsignacion;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.PeticionCancelacion;

/**
 * Servicio de Solicitudes de Numeración No Geográfica.
 */
public interface ISolicitudesNngService {

    /**
     * Recupera el catálogo de estados de solicitud.
     * @return List
     */
    List<EstadoSolicitud> findAllEstadosSolicitud();

    /**
     * Recupera el catálogo de estados de RU.
     * @return List
     */
    List<EstadoSolicitud> findAllEstadosRU();

    /**
     * Méotodo que salva una solicitud de cesión de numeración no geográfica.
     * @param pSolicitudCesion solicitud a salvar
     * @return solicitud persistida
     */
    SolicitudCesionNng saveSolicitudCesion(SolicitudCesionNng pSolicitudCesion);

    /**
     * Méotodo que salva una solicitud de cesión de numeración no geográfica.
     * @param pSolicitudCesion solicitud a salvar
     * @return solicitud persistida
     */
    SolicitudCesionEspecificosNng saveSolicitudCesionEspecificos(SolicitudCesionEspecificosNng pSolicitudCesion);

    /**
     * Recupera una Solicitud de Cesión NNG existente por su identificador.
     * @param pConsecutivo Identificador de la solicitud de cesión nng.
     * @return SolicitudCesionNng
     */
    SolicitudCesionNng getSolicitudCesionById(BigDecimal pConsecutivo);

    /**
     * Recupera una Solicitud de Cesión NNG existente por su identificador.
     * @param pConsecutivo Identificador de la solicitud de cesión nng.
     * @return SolicitudCesionNng
     */
    SolicitudCesionEspecificosNng getSolicitudCesionEspecificosById(BigDecimal pConsecutivo);

    /**
     * Recupera una Solicitud de Cesión NNG con todas sus dependencias cargadas: Lista de Cesiones Solicitadas y
     * Oficios.
     * @param pSolicitud Solicitud a cargar
     * @return SolicitudCesionNng
     */
    SolicitudCesionNng getSolicitudCesionEagerLoad(SolicitudCesionNng pSolicitud);

    /**
     * Recupera una Solicitud de Cesión NNG con todas sus dependencias cargadas: Lista de Cesiones Solicitadas y
     * Oficios.
     * @param pSolicitud Solicitud a cargar
     * @return SolicitudCesionNng
     */
    SolicitudCesionEspecificosNng getSolicitudCesionEagerLoad(SolicitudCesionEspecificosNng pSolicitud);

    /**
     * Recupera todas las solicitudes de Cesión NNG de Base de Datos.
     * @return List
     */
    List<SolicitudCesionNng> findAllSolicitudesCesion();
    
    /**
     * Recupera la lista de solicitudes de Cesión NNG en función de los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return lista de solicitudes de cesión filtrada
     */
    List<SolicitudCesionEspecificosNng> findAllSolicitudesCesionEspecificas(FiltroBusquedaSolicitudes pFiltrosSolicitud);
    
    /**
     * Recupera el número de solicitudes de Cesión NNG que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de cesión
     */
    int findAllSolicitudesCesionEspecificasCount(FiltroBusquedaSolicitudes pFiltrosSolicitud);

    /**
     * Recupera la lista de solicitudes de Cesión NNG en función de los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return lista de solicitudes de cesión filtrada
     */
    List<SolicitudCesionNng> findAllSolicitudesCesion(FiltroBusquedaSolicitudes pFiltrosSolicitud);

    /**
     * Recupera el número de solicitudes de Cesión NNG que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de cesión
     */
    int findAllSolicitudesCesionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud);

    /**
     * Obtiene un tipo de asignacion por su codigo.
     * @param cdg codigo
     * @return TipoAsignacion
     */
    TipoAsignacion getTipoAsignacionById(String cdg);

    /**
     * Obtiene los tipos de asignacion.
     * @return List<TipoAsignacion>
     */
    List<TipoAsignacion> findAllTipoAsignacion();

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
     * Obtiene las solicitudes de Clave de Servicio no geagraficas.
     * @param filtros busqueda
     * @return lista solicitudes
     * @throws Exception error
     */
    List<SolicitudClaveServicioNng> findAllSolicitudesClaveServicio(FiltroBusquedaSolicitudesClavesServicio filtros) throws Exception;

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
     * Obiente el numero de solicitudes de asignacion no geagraficas.
     * @param filtros busqueda
     * @return total
     * @throws Exception error
     */
    Integer findAllSolicitudesClaveServicioCount(FiltroBusquedaSolicitudesClavesServicio filtros) throws Exception;

    /**
     * Obtiene todo a los que que se ha solicitado asignación de numeración por solicitud de asignación.
     * @param sol solicitud
     * @return List
     */
    List<String> findAllClientesBySolicitud(Solicitud sol);

    /**
     * Obtiene todo a los que que se ha solicitado asignación de numeración por solicitud de asignación.
     * @param sol solicitud
     * @return List
     * @author MAVO
     */
    List<String> findAllClientesBySolicitudBloque(Solicitud sol);
    
    /**
     * Méotodo que salva una solicitud de asignación de numeración no geográfica específica.
     * @param solicitud solicitud a salvar
     * @return solicitud persistida
     */
    SolicitudAsignacionNng saveSolicitudAsignacion(SolicitudAsignacionNng solicitud) throws Exception;
    
    /**
     * Méotodo que salva una solicitud de asignación de numeración no geográfica por bloque.
     * @param solicitud solicitud a salvar
     * @return solicitud persistida
     */
    SolicitudAsignacionBloqueNng saveSolicitudAsignacionBloque(SolicitudAsignacionBloqueNng solicitud) throws Exception;
    
    
    /**
     * Méotodo que salva una solicitud de clave de servicio no geográfica.
     * @param solicitud solicitud a salvar
     * @return solicitud persistida
     */
    SolicitudClaveServicioNng saveSolicitudClaveServicio(SolicitudClaveServicioNng solicitud);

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
     * @author MAVO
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

    /**
     * Recupera una Solicitud de Clave de Servicio con todas sus dependencias
     * @param pSolicitud Solicitud a cargar
     * @return solicitud
     */
    SolicitudClaveServicioNng getSolicitudClaveServicioEagerLoad(SolicitudClaveServicioNng pSolicitud);

    /**
     * Si es posible, restablece la numeración afectada por el trámite deshaciendo los cambios.
     * @param pSolicitud Solicitud de Cesión a Modififcar.
     * @return PeticionCancelacion con la información del proceso de cancelación.
     * @throws Exception en caso de error.
     */
    PeticionCancelacion cancelSolicitudCesion(SolicitudCesionNng pSolicitud) throws Exception;

    /**
     * Si es posible, restablece la numeración afectada por el trámite deshaciendo los cambios.
     * @param pSolicitud Solicitud de Cesión a Modififcar.
     * @return PeticionCancelacion con la información del proceso de cancelación.
     * @throws Exception en caso de error.
     */
    PeticionCancelacion cancelSolicitudCesionEspecifica(SolicitudCesionEspecificosNng pSolicitud) throws Exception;

    /**
     * Cancela una cesión.
     * @param pCesSol Información de la cesión.
     * @param pUseCheck Indica si es necesario validar la cancelación previamente.
     * @return Objeto PeticionCancelacion con la información del proceso.
     * @throws Exception en caso de error.
     */
    PeticionCancelacion cancelCesion(CesionSolicitadaNng pCesSol, boolean pUseCheck) throws Exception;

    /**
     * Cancela una cesión.
     * @param pCesSol Información de la cesión.
     * @param pUseCheck Indica si es necesario validar la cancelación previamente.
     * @return Objeto PeticionCancelacion con la información del proceso.
     * @throws Exception en caso de error.
     */
    PeticionCancelacion cancelCesion(CesionSolicitadaEspecificosNng pCesSol, boolean pUseCheck) throws Exception;

    /**
     * Ejecuta las cesiones solicitadas de todas las solicitudes de cesión pendientes.
     * @throws Exception en caso de error.
     */
    void applyCesionesPendientes() throws Exception;

    /**
     * Genera las notificaciones de las cesiones programadas pendientes de ejecutar.
     * @return Lista de noficitaciones.
     */
    List<String> getNotificacionesCesionesPendientes();

    /**
     * Ejecuta las cesiones solicitadas de una Solicitud de Cesión.
     * @param pSolicitud Información de la Cesión
     * @return Nueva instancia de la Solicitud de Cesión con los cambios
     * @throws Exception error
     */
    SolicitudCesionNng applyCesionesSolicitadas(SolicitudCesionNng pSolicitud) throws Exception;

    /**
     * Ejecuta las cesiones solicitadas de una Solicitud de Cesión.
     * @param pSolicitud Información de la Cesión
     * @return Nueva instancia de la Solicitud de Cesión con los cambios
     * @throws Exception error
     */
    SolicitudCesionNng applyCesionesSolicitadasYActualizaEstatusSolicitud(SolicitudCesionNng pSolicitud) throws Exception;

    /**
     * Ejecuta las cesiones solicitadas de una Solicitud de Cesión.
     * @param pSolicitud Información de la Cesión
     * @return Nueva instancia de la Solicitud de Cesión con los cambios
     * @throws Exception error
     */
    SolicitudCesionEspecificosNng applyCesionesEspecificasSolicitadasYActualizaEstatusSolicitud(SolicitudCesionEspecificosNng pSolicitud) throws Exception;
    
    /**
     * Ejecuta las cesiones solicitadas de una Solicitud de Cesión.
     * @param pSolicitud Información de la Cesión
     * @return Nueva instancia de la Solicitud de Cesión con los cambios
     * @throws Exception error
     */
    SolicitudCesionEspecificosNng applyCesionesEspecificasSolicitadas(SolicitudCesionEspecificosNng pSolicitud) throws Exception;

    /**
     * Devueve la lista de solicitudes NNG, con filtros.
     * @param pFiltrosSolicitud pFiltrosSolicitud
     * @return lista de Solicitud
     * @throws Exception Exception
     */
    List<Solicitud> findAllSolicitudes(FiltroBusquedaSolicitudes pFiltrosSolicitud)
            throws Exception;

    /**
     * Recupera el número de solicitudes NNG que cumplen los filtros dados.
     * @param pFiltrosSolicitud pFiltros filtros de busqueda
     * @return número de solicitudes
     * @throws Exception en caso de error.
     */
    int findAllSolicitudesCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) throws Exception;

    /**
     * Recupera el catálogo de tipos de solicitud NNG.
     * @return List
     * @throws Exception en caso de error.
     */
    List<TipoSolicitud> findAllTiposSolicitud() throws Exception;

    /**
     * Si es posible, restablece la numeración afectada por el trámite deshaciendo los cambios.
     * @param pSolicitud Solicitud de Liberación a Modififcar.
     * @return PeticionCancelacion con la información del proceso de cancelación.
     * @throws Exception en caso de error.
     */
    PeticionCancelacion cancelSolicitudLiberacion(SolicitudLiberacionNng pSolicitud) throws Exception;

    /**
     * Si es posible, restablece la numeración afectada por el trámite deshaciendo los cambios.
     * @param pSolicitud Solicitud de Liberación a Modififcar.
     * @return PeticionCancelacion con la información del proceso de cancelación.
     * @throws Exception en caso de error.
     */
    PeticionCancelacion cancelSolicitudLiberacionCancelacion(SolicitudLiberacionCancelacionNng pSolicitud) throws Exception;
  
    /**
     * Cancela una liberación.
     * @param pLibSol Información de la liberación.
     * @param pUseCheck Indica si es necesario validar la cancelación previamente.
     * @return Objeto PeticionCancelacion con la información del proceso.
     * @throws Exception en caso de error.
     */
    PeticionCancelacion cancelLiberacion(LiberacionSolicitadaNng pLibSol, boolean pUseCheck) throws Exception;

    /**
     * Cancela una liberación.
     * @param pLibSol Información de la liberación.
     * @param pUseCheck Indica si es necesario validar la cancelación previamente.
     * @return Objeto PeticionCancelacion con la información del proceso.
     * @throws Exception en caso de error.
     */
    PeticionCancelacion cancelLiberacionCancelacion(LiberacionSolicitadaCancelacionNng pLibSol, boolean pUseCheck) throws Exception;

    /**
     * Recupera la lista de solicitudes de liberación en función de los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return lista de solicitudes de liberación filtrada
     */
    List<SolicitudLiberacionNng> findAllSolicitudesLiberacion(FiltroBusquedaSolicitudes pFiltrosSolicitud);

    /**
     * Recupera el número de solicitudes de liberación que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de liberación
     */
    int findAllSolicitudesLiberacionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud);
    
    /**
     * Recupera la lista de solicitudes de liberación en función de los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return lista de solicitudes de liberación filtrada
     */
    List<SolicitudLiberacionCancelacionNng> findAllSolicitudesLiberacionEspecificas(FiltroBusquedaSolicitudes pFiltrosSolicitud);
    
    /**
     * Recupera el número de solicitudes de liberación que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de liberación
     */
    int findAllSolicitudesLiberacionEspecificasCount(FiltroBusquedaSolicitudes pFiltrosSolicitud);

    /**
     * Méotodo que salva una solicitud de liberación de numeración no geográfica.
     * @param pSolicitud solicitud a salvar
     * @return solicitud persistida
     */
    SolicitudLiberacionNng saveSolicitudLiberacion(SolicitudLiberacionNng pSolicitud);

    /**
     * Méotodo que salva una solicitud de liberación de numeración no geográfica.
     * @param pSolicitud solicitud a salvar
     * @return solicitud persistida
     */
    SolicitudLiberacionCancelacionNng saveSolicitudLiberacionCancelacion(SolicitudLiberacionCancelacionNng pSolicitud);

    /**
     * Recupera una solicitud de liberación por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudLiberacionNng
     */
    SolicitudLiberacionNng getSolicitudLiberacionById(BigDecimal pConsecutivo);

    /**
     * Recupera una solicitud de liberación por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudLiberacionNng
     */
    SolicitudLiberacionCancelacionNng getSolicitudLiberacionCancelacionById(BigDecimal pConsecutivo);

    /**
     * Recupera una Solicitud de Liberacion con todas sus dependencias cargadas: Lista de Liberaciones Solicitadas y
     * Oficios.
     * @param pSolicitud Solicitud a cargar
     * @return SolicitudLiberacionNg
     */
    SolicitudLiberacionNng getSolicitudLiberacionEagerLoad(SolicitudLiberacionNng pSolicitud);

    /**
     * Recupera una Solicitud de Liberacion/Cancelacion con todas sus dependencias cargadas: Lista de Liberaciones Solicitadas y
     * Oficios.
     * @param pSolicitud Solicitud a cargar
     * @return SolicitudLiberacionNg
     */
    SolicitudLiberacionCancelacionNng getSolicitudLiberacionCanelacionEagerLoad(SolicitudLiberacionCancelacionNng pSolicitud);

    /**
     * Ejecuta las liberaciones solicitadas de una Solicitud de Liberación y actualización del estado de la solicitud.
     * @param pSolicitud Información de la liberación
     * @return Nueva instancia de la Solicitud de Liberación con los cambios
     * @throws Exception en caso de error.
     */
    SolicitudLiberacionNng applyLiberacionesSolicitadasYActualizaEstatusSolicitud(SolicitudLiberacionNng pSolicitud) throws Exception;
    
    /**
     * Ejecuta las liberaciones solicitadas de una Solicitud de Liberación y actualización del estado de la solicitud.
     * @param pSolicitud Información de la liberación
     * @return Nueva instancia de la Solicitud de Liberación con los cambios
     * @throws Exception en caso de error.
     */
    SolicitudLiberacionCancelacionNng applyLiberacionesCancelacionesSolicitadasYActualizaEstatusSolicitud(SolicitudLiberacionCancelacionNng pSolicitud) throws Exception;

    /**
     * Ejecuta las liberaciones solicitadas de una Solicitud de Liberación y actualización del estado de la solicitud.
     * @param pSolicitud Información de la liberación
     * @return Nueva instancia de la Solicitud de Liberación con los cambios
     * @throws Exception en caso de error.
     */
    SolicitudLiberacionCancelacionNng applyLiberacionesCancelacionesSolicitadas(SolicitudLiberacionCancelacionNng pSolicitud) throws Exception;
    
    /**
     * Ejecuta las liberaciones solicitadas de una Solicitud de Liberación.
     * @param pSolicitud Información de la liberación
     * @return Nueva instancia de la Solicitud de Liberación con los cambios
     * @throws Exception en caso de error.
     */
    SolicitudLiberacionNng applyLiberacionesSolicitadas(SolicitudLiberacionNng pSolicitud) throws Exception;

    /**
     * Ejecuta las liberaciones solicitadas de todas las solicitudes de liberación pendientes.
     * @throws Exception en caso de error.
     */
    void applyLiberacionesPendientes() throws Exception;

    /**
     * Genera las notificaciones de las liberaciones programadas pendientes de ejecutar.
     * @return Lista de noficitaciones.
     */
    List<String> getNotificacionesLiberacionesPendientes();

    /**
     * Recupera la lista de solicitudes de redistribución en función de los filtros dados.
     * @param pFiltrosSolicitud filtros de búsqueda
     * @return lista de solicitudes de redistribución filtrada
     */
    List<SolicitudRedistribucionNng> findAllSolicitudesRedistribucion(FiltroBusquedaSolicitudes pFiltrosSolicitud);

    /**
     * Recupera el número de solicitudes de redistribucion que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de redistribucion
     */
    int findAllSolicitudesRedistribucionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud);

    /**
     * Méotodo que salva una solicitud de redistribución de numeración no geográfica.
     * @param pSolicitud solicitud a salvar
     * @return solicitud persistida
     */
    SolicitudRedistribucionNng saveSolicitudRedistribucion(SolicitudRedistribucionNng pSolicitud);

    /**
     * Recupera una solicitud de redistribución por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudRedistribucionNng
     */
    SolicitudRedistribucionNng getSolicitudRedistribucionById(BigDecimal pConsecutivo);

    /**
     * Recupera una Solicitud de redistribución con todas sus dependencias cargadas: Lista de Redistribuciones
     * Solicitadas, Aplicadas y Oficios.
     * @param pSolicitud Solicitud a cargar
     * @return SolicitudRedistribucionNng
     */
    SolicitudRedistribucionNng getSolicitudRedistribucionEagerLoad(SolicitudRedistribucionNng pSolicitud);

    /**
     * Comprueba si una numeracion solicitada tiene rango asociados.
     * @param numeracionSolicitada NumeracionSolicitadaNng
     * @return true/false
     */
    boolean isNumeracionSolicitadaWithRangos(NumeracionSolicitadaNng numeracionSolicitada);

    /**
     * Ejecuta las redistribuciones solicitadas de una Solicitud de redistribución.
     * @param pSolicitud Información de la Cesión
     * @return Nueva instancia de la Solicitud de redistribución con los cambios
     * @throws Exception error
     */
    SolicitudRedistribucionNng applyRedistribucionesSolicitadas(SolicitudRedistribucionNng pSolicitud) throws Exception;

    /**
     * Si es posible, restablece la numeración afectada por el trámite deshaciendo los cambios.
     * @param pRedSol RedistribucionSolicitadaNng a Modififcar.
     * @param pUseCheck Indica si es necesario o no validar la cancelación de la redistribución
     * @return PeticionCancelacion con la información del proceso de cancelación.
     * @throws Exception en caso de error.
     */
    PeticionCancelacion cancelRedistribucion(RedistribucionSolicitadaNng pRedSol, boolean pUseCheck) throws Exception;

    /**
     * Si es posible, restablece la numeración afectada por el trámite deshaciendo los cambios.
     * @param pSolicitud Solicitud de Redistribución a Modififcar.
     * @return PeticionCancelacion con la información del proceso de cancelación.
     * @throws Exception en caso de error.
     */
    PeticionCancelacion cancelSolicitudRedistribucion(SolicitudRedistribucionNng pSolicitud) throws Exception;

    /**
     * Comprueba si una solictud tiene rangos.
     * @param solicitud solictud
     * @return true/false
     */
    boolean isSolicitudWithRangos(Solicitud solicitud);

    /**
     * Méotodo que salva una solicitud de líneas activas de numeración no geográfica.
     * @param solicitud solicitud a salvar
     * @return solicitud persistida
     */
    SolicitudLineasActivasNng saveSolicitudLineasActivas(SolicitudLineasActivasNng solicitud);

    /**
     * Obtiene las numeraciones asignadas por la solicitud de asignacion.
     * @param solicitud asignacion
     * @return neraciones asignadas
     */
    List<NumeracionAsignadaNng> findAllNumeracionAsignadaBySolicitud(SolicitudAsignacionNng solicitud);
    
    /**
     * Obtiene las numeraciones asignadas por la solicitud de asignacion.
     * @param solicitud asignacion
     * @return neraciones asignadas
     * @author MAVO
     */
    List<NumeracionAsignadaNngBloque> findAllNumeracionAsignadaBySolicitudBloque(SolicitudAsignacionBloqueNng solicitud);
    
    /**
     * Méotodo que obtiene una solicitud de reportes util de numeros no geograficos.
     * @param id de la solicitud a obtener
     * @return solicitud obtenida
     */
    SolicitudReportesUtilNng getSolicitudReportesUtilNngById(BigDecimal pConsecutivo) throws Exception;
    
    /**
     * Méotodo que obtiene una solicitud de reportes util de numeros no geograficos.
     * @param id de la solicitud a obtener
     * @return solicitud obtenida
     */
    SolicitudRuProvistaNng saveSolicitudRuProvistaNng(SolicitudRuProvistaNng pSolicitud) throws Exception;
    
    /**
     * Méotodo que obtiene una solicitud de reportes util de numeros no geograficos.
     * @param id de la solicitud a obtener
     * @return solicitud obtenida
     */
    SolicitudRuProvistaNng getSolicitudRuProvistaNngById(BigDecimal pConsecutivo) throws Exception;
    
    /**
     * Méotodo que obtiene una solicitud de reportes util de numeros no geograficos.
     * @param solicitud a guardar
     * @return solicitud obtenida
     */
    SolicitudProvistaNng saveSolicitudProvistaNng(SolicitudProvistaNng pSolicitud) throws Exception;
    
    /**
     * Méotodo que obtiene una solicitud de reportes util de numeros no geograficos.
     * @param id de la solicitud a obtener
     * @return solicitud obtenida
     */
    SolicitudProvistaNng getSolicitudProvistaNngById(BigDecimal pConsecutivo) throws Exception;
    
    /**
     * Méotodo que obtiene una solicitud de reportes específicos de numeros no geograficos.
     * @param solicitud a guardar
     * @return solicitud obtenida
     */
    SolicitudRuEspecificosNng saveSolicitudEspecificosNng(SolicitudRuEspecificosNng pSolicitud) throws Exception;
    
    /**
     * Méotodo que obtiene una solicitud de reportes específicos de numeros no geograficos.
     * @param id de la solicitud a obtener
     * @return solicitud obtenida
     */
    SolicitudRuEspecificosNng getSolicitudEspecificosNngById(BigDecimal pConsecutivo) throws Exception;
    
    /**
     * Recupera el número de solicitudes de reportes de utilizacion NNG que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de reportes de utilizacion
     */
    int findAllSolicitudesReportesUtilizacionCount(FiltroReportesUtilizacion pFiltrosSolicitud);
    
    /**
     * Recupera la lista de solicitudes de reportes de utilizacion en función de los filtros dados.
     * @param pFiltrosSolicitud filtros de búsqueda
     * @return lista de solicitudes de reporte de utilizacion filtrada
     */
    List<SolicitudProvistaNng> findAllSolicitudesReportesUtilizacion(FiltroReportesUtilizacion pFiltrosSolicitud);
    
    /**
     * Recupera una Solicitud de códigos CPSI con todas sus dependencias cargadas.
     * @param pSolicitud Solicitud a cargar
     * @return SolicitudCpsiUit
     */
    SolicitudProvistaNng getSolicitudReporteUtilEagerLoad(SolicitudProvistaNng pSolicitud);
    
    /**
     * Recupera una Solicitud de reportes util numeración nacional con todas sus dependencias cargadas.
     * @param pSolicitud Solicitud a cargar
     * @return SolicitudRuProvistaNng
     */
    SolicitudRuProvistaNng getSolicitudReporteUtilProvistaEagerLoad(SolicitudRuProvistaNng pSolicitud);
    
    /**
     * Recupera el número de solicitudes de reportes de utilizacion NNG que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de reportes de utilizacion
     */
    int findAllSolicitudesReportesUtilizacionBloqueCount(FiltroReportesUtilizacion pFiltrosSolicitud);
    
    /**
     * Recupera la lista de solicitudes de reportes de utilización NNG en función de los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return lista de solicitudes de reportes de utilización filtrada
     */
    List<SolicitudReportesUtilNng> findAllSolicitudesReportesUtilizacionBloque(FiltroReportesUtilizacion pFiltrosSolicitud);
    
    
    /**
     * Recupera una Solicitud de reportes util numeración nacional con todas sus dependencias cargadas.
     * @param pSolicitud Solicitud a cargar
     * @return SolicitudRuProvistaNng
     */
    SolicitudReportesUtilNng getSolicitudReporteUtilBloqueEagerLoad(SolicitudReportesUtilNng pSolicitud);
    
    /**
     * Méotodo que salva una solicitud de reporte de utilizacion Nng.
     * @param pSolicitud solicitud a salvar
     * @return SolicitudReportesUtilNng
     */
    SolicitudReportesUtilNng saveSolicitudRuBloque(SolicitudReportesUtilNng pSolicitud)throws Exception;
    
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
    
    /**
     * Comprueba si existe un rango con los parámetros indicados para numeraciones NNG
     * @param pClaveServicio Clave de Servicio.
     * @param pSna Identificador de Serie.
     * @param pNumInicial Inicio de Rango.
     * @param pAsignatario Asignatario del Rango.
     * @return True si el rango existe.
     */
    boolean existeRangoSerieNng(BigDecimal pClaveServicio, BigDecimal pSna, String pNumInicial, Proveedor pAsignatario);

    /**
     * Devuelve un rango asignado a una serie en función del Sna y Numero Inicial para numeraciones NNG.
     * @param pClaveServicio Clave de Servicio
     * @param pSna Identificador de Serie
     * @param pNumInicial Número Inicial
     * @param pAsignatario Proveedor Asignatario del Rango
     * @return RangoSerie
     * @throws Exception en caso de error.
     */
    RangoSerieNng getRangoSerieNng(BigDecimal pClaveServicio, BigDecimal pSna, String pNumInicial, Proveedor pAsignatario) throws Exception;

    /**
     * Obtiene las solicitudes de asignacion no geagraficas.
     * @param filtros busqueda
     * @return lista solicitudes
     * @throws Exception error
     */
    List<SolicitudIntegracionCIR> findAllSolicitudesIntegraBloque(FiltroBusquedaSolicitudes filtros) throws Exception;
    
    /**
     * Obiente el numero de solicitudes de asignacion no geagraficas.
     * @param filtros busqueda
     * @return total
     * @throws Exception error
     */
    Integer findAllSolicitudesIntegraBloqueCount(FiltroBusquedaSolicitudes filtros) throws Exception;
    
    /**
     * Obtiene las solicitudes de asignacion no geagraficas.
     * @param filtros busqueda
     * @return lista solicitudes
     * @throws Exception error
     */
    List<SolicitudIntegracionCIR> findAllSolicitudesIntegraEspecifica(FiltroBusquedaSolicitudes filtros) throws Exception;
    
    /**
     * Obiente el numero de solicitudes de asignacion no geagraficas.
     * @param filtros busqueda
     * @return total
     * @throws Exception error
     */
    Integer findAllSolicitudesIntegraEspecíficaCount(FiltroBusquedaSolicitudes filtros) throws Exception;
  
    /**
     * Guarda una solicitud de cambio de ido no geograficade tipo Bloque
     * @param solicitud SolicitudIntegracionCIR
     * @return solicitud
     * @throws Exception error
     * @author MAVO
     */
    SolicitudIntegracionCIR saveSolicitudCambioIdoBloque(SolicitudIntegracionCIR solicitud) throws Exception;
    
    /**
     * Guarda una solicitud CIR de cambio de ido o ida de tipo bloque o específica 
     * @param solicitud SolicitudIntegracionCIR
     * @return solicitud
     * @author MAVO
     */
    SolicitudIntegracionCIR saveSolicitudCIR(SolicitudIntegracionCIR solicitud) throws Exception;

    
    /**
     * Recupera una Solicitud de Cambio de Ido NNG Bloquecon todas sus dependencias cargadas: Lista de Numeraciones por cambiar,
     * Rangos a cambiar y Oficios.
     * @param pSolicitud solicitud
     * @return solicitud
     * @author MAVO
     */
    SolicitudIntegracionCIR getSolicitudCambioIdoBloqueEagerLoad(SolicitudIntegracionCIR pSolicitud) throws Exception;
    
    /**
     * Método que permite registrar en la base de datos las integraciones solicitadas
     * @param listaIntegracionesSolicitadas listado de integraciones a guardar en la BD
     * @return regresa la lista de solicitudes integradas ya con sus identificadores
     * @throws Exception
     */
    List<IntegracionCIRSolicitadosNng> saveIntegracionesSolicitadas ( List<IntegracionCIRSolicitadosNng> listaIntegracionesSolicitadas) throws Exception;
   
    /**
     * Método que permite guardar una integración solicitada
     * @param integracion a guardar
     * @return regresa la integración actualizada
     * @throws Exception
     */
    IntegracionCIRSolicitadosNng  saveIntegracionSolicitada( IntegracionCIRSolicitadosNng integracion) throws Exception;
    
    /**
     * Obtiene todas las integraciones solicitadas en una solicitud
     * @param idSolicitud
     * @return listado de integraciones solicitadas
     */
    List<IntegracionCIRSolicitadosNng> findIntegracionesSolicitadasBySolicitud(BigDecimal idSolicitud) throws Exception;
    
    /**
     * Método que permite eliminar una integración CIR NNG de una solicitud
     * @param integracion aeliminar
     * @return regresa un objeto petición para conocer el estatus de la operación
     * @throws Exception
     */
    PeticionCancelacion eliminaIntegracionSolicitadaNng(IntegracionCIRSolicitadosNng integracion) throws Exception;

    /**
	 * Método para hacer la cancelación de una solicitud de cambio de concesionario de red para NNG Especifica
	 * @param idSolicitud: Identificador de la solicitud
	 * @return cadena/string con error en caso de haberlo
	 * @throws Exception
	 */
	String cancelarSolicitudCambioRedEspNng(BigDecimal idSolicitud) throws Exception;

	/**
     * Si es posible, restablece la numeración afectada por el trámite deshaciendo los cambios.
     * @param pRedSol IntegracionCIRSolicitadosRedEspNng a Modififcar.
     * @param pUseCheck Indica si es necesario o no validar la cancelación de la redistribución
     * @return PeticionCancelacion con la información del proceso de cancelación.
     * @throws Exception en caso de error.
     */
	PeticionCancelacion cancelRedistribucion(IntegracionCIRSolicitadosRedEspNng pRedSol, boolean pUseCheck)
            throws Exception;

	/**
	 * Método para aplicar el cambio de concesionario de red a una solicitud.
	 * @param pSolicitud 
	 * @return SolicitudIntegracionCIRRedEspNng
	 * @throws Exception
	 */
	SolicitudIntegracionCIRRedEspNng applyRedistribucionesSolicitadas(SolicitudIntegracionCIRRedEspNng pSolicitud) throws Exception;

	/**
	 * Método para aplicar y cambiar el estado de la solicitud.
	 * @param pSolicitud
	 * @return SolicitudIntegracionCIRRedEspNng
	 * @throws Exception
	 */
	SolicitudIntegracionCIRRedEspNng applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(
    		SolicitudIntegracionCIRRedEspNng pSolicitud) throws Exception;

	/**
	 * Método para cancelar una solicitud de clave de servicio
	 * @param idSolicitud identificador de la solicitud
	 * @return mensaje en caso de error
	 * @throws Exception
	 */
	String cancelarSolicitudClaveServicio(BigDecimal idSolicitud) throws Exception;

	/**
     * Si es posible, restablece la numeración afectada por el trámite deshaciendo los cambios.
     * @param pRedSol IntegracionCIRSolicitadosRedBloNng a Modififcar.
     * @param pUseCheck Indica si es necesario o no validar la cancelación de la redistribución
     * @return PeticionCancelacion con la información del proceso de cancelación.
     * @throws Exception en caso de error.
     */
	PeticionCancelacion cancelRedistribucion(IntegracionCIRSolicitadosRedBloNng pRedSol, boolean pUseCheck)
            throws Exception;

	/**
	 * Método para aplicar el cambio de concesionario de red a una solicitud.
	 * @param pSolicitud 
	 * @return SolicitudIntegracionCIRRedBloNng
	 * @throws Exception
	 */
	SolicitudIntegracionCIRRedBloNng applyRedistribucionesSolicitadas(SolicitudIntegracionCIRRedBloNng pSolicitud) throws Exception;

	/**
	 * Método para aplicar el cambio de concesionario de red a una solicitud.
	 * @param pSolicitud 
	 * @return applyRedistribucionesSolicitadasYActualizaEstatusSolicitud
	 * @throws Exception
	 */
	SolicitudIntegracionCIRRedBloNng applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(SolicitudIntegracionCIRRedBloNng pSolicitud) throws Exception;

	/**
     * Método que salva una solicitud cambio de IDO de CONCESIONARIO de Red NNG ESP
     * @param pSolicitud solicitud a salvar
     * @return SolicitudIntegracionCIRRedEspNng
     */
	SolicitudIntegracionCIRRedEspNng saveSolicitudIntegracionCIRRedEspNng(SolicitudIntegracionCIRRedEspNng pSolicitud) throws Exception;

	/**
     * Método que salva una solicitud cambio de IDO de CONCESIONARIO de Red NNG BLO
     * @param pSolicitud solicitud a salvar
     * @return SolicitudIntegracionCIRRedBloNng
     */
	SolicitudIntegracionCIRRedBloNng saveSolicitudIntegracionCIRRedBloNng(SolicitudIntegracionCIRRedBloNng pSolicitud) throws Exception;
	
	/**
	 * Método que permite obtener los datos de una integración solicitada por su ID
	 * @param id número único de una solicitud de integración
	 * @return Objeto con los datos de una integración solicitada
	 * @throws Exception error 
	 */
	IntegracionCIRSolicitadosNng getIntegracionSolicitadaById(BigDecimal id) throws Exception;
}
