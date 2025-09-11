package mx.ift.sns.negocio.cidn.devolucion;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CodAsignacionAsignada;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.filtros.FiltrosBusquedaSolicitudesCodigoIdaIdo;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.IConfiguracionFacade;
import mx.ift.sns.negocio.PeticionCancelacion;

/** Solicitud Devolucion en Codigos de ID PSTs. */
public interface ISolicitudDevolucionService extends IConfiguracionFacade {

    /**
     * Retorna la cantidad listado de solicitudes de devolucion de codigos psts.
     * @param filter
     * @return Integer counts
     * @throws Exception
     */
    Integer findAllDevolucionesCodigoCount(FiltrosBusquedaSolicitudesCodigoIdaIdo filter) throws Exception;

    /**
     * Retorna lista de solicitudes de devolucion lib de codigos psts.
     * @param filter
     * @return SolicitudDevolucionCIP list
     * @throws Exception
     */
    List<SolicitudDevolucionCodId> findAllDevolucionesCodigo(FiltrosBusquedaSolicitudesCodigoIdaIdo filter) throws Exception;

    /**
     * Retorna lista Provedores.
     * @return Lista Proveedor
     */
    List<Proveedor> findAllProveedores();

    /**
     * Retorna lista Redes.
     * @return Lista Red
     */
    List<TipoRed> findAllRedesDesponibles();

    /**
     * Retorna lista Estatus.
     * @return Lista EstadoSolicitud
     */
    List<EstadoSolicitud> findAllEstatusSolictud();

    /**
     * Retorna lista de Tipo de Provedores.
     * @return List TipoProveedor
     */
    List<TipoProveedor> findAllTipoProveedores();

    /**
     * Retorna lista de Clasificaciondes Archivisticas.
     * @return Lista ClasificacionArchivistica
     * @throws Exception
     */
    List<ClasificacionArchivistica> findAllClasificacionesArchivo() throws Exception;

    /**
     * Retorna lista de Clasificaciondes Archivisticas.
     * @param representanteLegal
     * @param id
     * @return Lista Contacto
     */
    List<Contacto> getRepresentantesLegales(String representanteLegal, BigDecimal id);

    /**
     * Método para buscar el provedor mediante el FET
     * @param fet
     * @return Proveedor
     */
    Proveedor getProveedorByFET(String fet);

    /**
     * Recupera un Proveedor por su nombre
     * @param idProveedor Identificador del Proveedor.
     * @return Proveedor
     * @throws Exception
     */
    Proveedor findProveedorByNombre(String idProveedor) throws Exception;

    /**
     * Persistencia de a SolicitudDevolucionCIP.
     * @param solicitud
     * @return SolicitudDevolucionCIP
     * @throws Exception
     */
    SolicitudDevolucionCodId saveOrUpdateSolicitudDevolucionCodigo(SolicitudDevolucionCodId solicitud) throws Exception;

    /**
     * Obtiene las devoluciones por consecutivo.
     * @param bigDecimal
     * @return SolicitudDevolucionCIP
     */
    SolicitudDevolucionCodId getSolicitudDevolucionById(BigDecimal consecutivo);

    /**
     * Obtiene la carga de devolucion existente por solicitud.
     * @param solicitud
     * @return SolicitudDevolucionCIP
     */
    SolicitudDevolucionCodId getSolicitudDevolucionEagerLoad(SolicitudDevolucionCodId solicitud);

    /**
     * Realiza la Devolucion de codigos asignados.
     * @param solicitud
     * @return SolicitudDevolucionCIP
     */
    SolicitudDevolucionCodId applyDevolucionCodigosAsignados(SolicitudDevolucionCodId solicitud);

    /** Devoluciones ya establecidas con su asignacion. */
    List<DevolucionSolicitud> findAllDevolucionesLiberacion(BigDecimal id);

    /**
     * Codigos de identificacion.
     * @param codigoId
     * @return List
     */
    List<CatalogoCodigosPst> getCodigosIdentificacionByCode(BigDecimal codigoId);

    /**
     * Cancela Devoluciones.
     * @param devolucionSolicitada
     * @param isCancel
     * @return PeticionCancelacion
     */
    PeticionCancelacion cancelarDevolucion(DevolucionSolicitud devolucionSolicitada, boolean isCancel);

    /**
     * Metodo que permite obtener todos los codigos de Id.
     * @return List
     * @throws Exception
     */
    List<String> findAllTiposCodigosValores() throws Exception;

    /**
     * Solicitudes agregadas a la lista para aplicacion de devolucion.
     * @param solicitudId
     * @return List
     */
    List<DevolucionSolicitud> getDevolucionesLiberacionSolicitadas(BigDecimal solicitudId);

    /**
     * Calcela la devolucion de codigos de identifiacion.
     * @param solicitud
     * @return SolicitudDevolucionCodId
     */
    SolicitudDevolucionCodId cancelarSolicitudDevolucion(SolicitudDevolucionCodId solicitud);

    /**
     * Devuelve una lista de codigos Asignados al Tramite y al PST por estatus.
     * @param codigoSelect
     * @param estadoCodigoId
     * @param proveedorSolicitante
     * @return List
     */
    List<SolicitudDevolucionCodId> getCodigosIdentificacionByCodeAndPst(BigDecimal codigoSelect, String estadoCodigoId,
            BigDecimal proveedorSolicitante);
    // List<CatalogoCodigosPst> getCodigosIdentificacionByCodeAndPst(BigDecimal codigoSelect, String estadoCodigoId,
    // BigDecimal proveedorSolicitante);

    /**
     * Indica si el codigo Id se encuentra Asignado.
     * @param codigoSelect
     * @param pstId
     * @return boolean
     */
    boolean existeCodigoIdentificacion(BigDecimal codigoSelect, BigDecimal pstId);

    /**
     * Indica si el codigo Id se encuentra Activo.
     * @param codigoSelect
     * @param status
     * @param pst
     * @return boolean
     */
    boolean codigoIdentificacionActivo(BigDecimal codigoSelect, String status, BigDecimal pstId);

    // test
    List<DevolucionSolicitud> getCodigosIdentificacionByCodeAndPstDos(BigDecimal codigoSelect, String estadoCodigoId,
            BigDecimal pstId);

    /**
     * Devuelve una lista de datos de una solicitud con devolucion de codigos liberada.
     * @param solicitud
     * @param codigoId
     * @param pstSolicitante
     * @return
     */
    List<DevolucionSolicitud> findCodigosIdentificacionByCodePstAndSolicitud(BigDecimal solicitud, BigDecimal codigoId,
            BigDecimal pstSolicitante);

    /**
     * Devuelve una lista de datos de una solicitud con devolucion de codigos liberada habilitada.
     * @param solicitud
     * @param codigoId
     * @param pstSolicitante
     * @return
     */
    List<DevolucionSolicitud> findCodigosIdentificacionByCodePstAndSolicitud(BigDecimal solicitud, BigDecimal codigoId,
            BigDecimal pstSolicitante, String estadoHabilitado);

    /**
     * Lista de codigos devueltos por Pst.
     * @param pstId
     * @return List
     */
    List<CatalogoCodigosPst> findCodigosIdByPst(BigDecimal pstId, String estatus);
    
    /**
     * Lista de codigos devueltos por idPst.
     * @param pstId
     * @return List
     */
    List<CatalogoCodigosPst> findFetsByIdPst(Long idPst);

    /**
     * Duvuelve el codigo asignado por convenio.
     * @param pstReq
     * @param estatusReq
     * @return CodAsignacionAsignada
     */
    CodAsignacionAsignada findCodigoAsignado(BigDecimal pstReq, String estatusReq);

    /**
     * Codigo y pst a ingresar previamente asignado.
     * @param pst
     * @param codgo
     * @return CatalogoCodigosPst
     */
    CatalogoCodigosPst findCodigoIdByPst(BigDecimal pst, BigDecimal codgo);

    /**
     * Completa la liberacion al realizar calculo de reserva.
     * @param devolucion
     * @return
     */
    boolean guardarLiberacionFaltante(DevolucionSolicitud devolucion);

    /**
     * Elimina o Habilita la liberacion del tablero.
     * @param devolucion
     * @param estatus
     */
    void habilitarLiberacion(DevolucionSolicitud devolucion, String estatus);

    /**
     * Actualiza el estado de la Devolucion cuando se guardan los cambios al Librerar el codigo.
     * @param devolucionSolicitud
     * @param liberado
     */
    void actualizaEstadoLiberacion(DevolucionSolicitud devolucionSolicitud, String liberado);

    /**
     * Obtiene un codigo por id.
     * @param codigoReq
     * @return CatalogoCodigosPst
     */
    CatalogoCodigosPst getCodigoIdentificacionById(BigDecimal codigoReq);

    /**
     * Obtiene un codigo por id and code.
     * @param codigoIdReq
     * @param codigoReq
     * @return CatalogoCodigosPst
     */
    CatalogoCodigosPst getCodigoIdentificacionById(BigDecimal codigoIdReq, BigDecimal codigoReq);

    /**
     * Obtinen una lista de devoluciones pendientes a liberar por periodo de reserva.
     * @param today
     * @return List
     */
    List<DevolucionSolicitud> getDevolucionesPendientes(Date today);

    /**
     * Valida si el Proveedor cesionario tiene una asignacion de numeracion actual.
     * @param pstId
     * @return boolean
     */
    boolean getPstCesionarioWithNumAsignadaNg(BigDecimal pstId);

    /**
     * Valida si el Proveedor asignatario tiene una asignacion de numeracion actual.
     * @param pstId
     * @return boolean
     */
    boolean getPstAsignatarioWithNumAsignadaNg(BigDecimal pstId);

    /**
     * Valida si el Proveedor arrendatario tiene una asignacion de numeracion actual.
     * @param pstId
     * @return boolean
     */
    boolean getPstArrendartarioWithNumAsignadaNg(BigDecimal pstId);

    /**
     * Valida si el Proveedor arrendatario tiene una asignacion de numeracion NNG actual.
     * @param pstId
     * @return boolean
     */
    boolean getPstArrendatarioWithNumAsignadaNng(BigDecimal pstId);

    /**
     * Valida si el Proveedor cesionario tiene una asignacion de numeracion NNG actual.
     * @param pstId
     * @return boolean
     */
    boolean getPstCesionarioWithNumAsignadaNng(BigDecimal pstId);

    /**
     * Valida si el Proveedor tiene una asignacion de red MNC actual.
     * @param pstId
     * @return boolean
     */
    boolean getPstWithNumAsignadaMNC(BigDecimal pstId);

    /**
     * Devuelve datos del oficio con Asignacion de codigos realizada previamente.
     * @param pstId
     * @return Oficio
     */
    Oficio getDataOficioAsignacionActual(BigDecimal pstId);

    /**
     * Obtiene los datos de una liberacion realizada.
     * @param pst
     * @return DevolucionSolicitud
     */
    DevolucionSolicitud getLiberacionRealizada(BigDecimal pst);

    /**
     * Cambia el estado de la solicitud con cualquier valor del catalogo.
     * @param solicitudReq
     * @param estado
     * @return Solicitud
     */
    Solicitud cambiaEstadoSolicitud(Solicitud solicitudReq, String estado);

    /**
     * Duevualve una solicitud por id.
     * @param solicitudId
     * @return SolicitudDevolucionCodId
     */
    SolicitudDevolucionCodId getSolicitudDevolucion(BigDecimal solicitudId);

    /**
     * Devuelve valor de codigo de Id liberado.
     * @param codigoSelect
     * @param pstId
     * @return boolean
     */
    boolean codigoIdentificacionLiberado(BigDecimal codigoSelect, BigDecimal pstId);

    /**
     * Actualiza la fecha de liberacion del codigo.
     * @param solicitudReq
     * @param fechaLiberacion
     */
    void actualizaFechaLiberacion(DevolucionSolicitud devolucion, Date fechaLiberacion);

    /**
     * Recupera la lista de registros del catálogo que en el campo 'ES_FILTRO_BUSQUEDA' tienen 1
     * Esta lista se usa en las pantallas de consulta como filtros
     * 
     * @return List<TipoDestinatario> , registros encontrados
     */
    List<TipoDestinatario> findAllTiposDestinatarioParaFiltros() throws Exception;

    public boolean checkIfPstHasNumeraciones(BigDecimal idPst);
    public boolean checkIfPstHasCPSN(BigDecimal idPst);
    public boolean checkIfPstHasCPSI(BigDecimal idPst);
    public boolean checkIfPstHasMNC(BigDecimal idPst);
    public boolean deleteDevolucionSolicitud(DevolucionSolicitud devolucionSolicitud);
    public boolean liberarCodigo(BigDecimal idCodigo);
    public void applyDevolucionesProgramadas() throws Exception;
    public SolicitudDevolucionCodId applyDevolucionesSolicitadasYActualizaEstatusSolicitud(SolicitudDevolucionCodId devolucionCodId) throws Exception;

    }
