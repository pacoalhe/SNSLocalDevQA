package mx.ift.sns.negocio.cidn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.ProveedorEntity;
import mx.ift.sns.modelo.cauto.SolicitudAutoEntity;
import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.cidn.AsignacionesCodigoIdn;
import mx.ift.sns.modelo.cidn.CatalogoCodigosLibres;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.cidn.CodAsignacionAsignada;
import mx.ift.sns.modelo.cidn.CodAsignacionSolicitada;
import mx.ift.sns.modelo.cidn.SolicitudAsignacionCodIdn;
import mx.ift.sns.modelo.cpsi.CesionSolicitadaCpsi;
import mx.ift.sns.modelo.filtros.FiltrosBusquedaSolicitudesCodigoIdaIdo;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.ot.Estado;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.ProveedorConvenio;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.IConfiguracionFacade;

/** Interfaz del dao de equipos de señalización. */
public interface IAsignacionCodIdnService extends IConfiguracionFacade {

    /**
     * Consulta de todos los registros del catalogo de codigos pst
     * @return listado de CatalogoCodigosPst
     */
    List<CatalogoCodigosPst> findAllCatalogoCodigosPst() throws Exception;

    /**
     * Metodo que permite realizar el guardado de un registro en catalogo de codigos pst
     * @param objeto entidad
     * @return objeto de CatalogoCodigosPst
     */
    CatalogoCodigosPst saveOrUpdateCatalogoCodigosPst(CatalogoCodigosPst entidad) throws Exception;

    /** 
     * probando que se pueda hacer querys diferentes utilizando DAOs alternos 
     */
    SolicitudAutoEntity findByFolioVE(BigDecimal idFolio) throws Exception;

    /**
     * Método para buscar la solicitud al seleccionar y editar en wizard y así enviarla por estos componentes
     * @param idSolicitud
     * @return
     * @throws Exception
     */
    SolicitudAsignacionCodIdn findSolicitudAsignacionCodIdnById(BigDecimal idSolicitud) throws Exception;

    /**
     * Metodo que permite obtener listado de solicitudes de asignacion de codigos pst
     * @param objeto entidad
     * @return objeto de SolicitudAsignacionCodIdn
     */
    List<SolicitudAsignacionCodIdn> findAllSolicitudesAsignacionCodigos(FiltrosBusquedaSolicitudesCodigoIdaIdo filtros)
            throws Exception;

    /**
     * Metodo que permite obtener el dato de la cantidad listado de solicitudes de asignacion de codigos pst
     * @param objeto entidad
     * @return int cantidad
     */
    int findAllSolicitudesAsignacionCodigosCount(FiltrosBusquedaSolicitudesCodigoIdaIdo filtros) throws Exception;

    /**
     * Metodo que permite realizar el guardado de un registro en SOLICITUDES ASGINACIONES DE CODIGO
     * @param objeto entidad
     * @return objeto de SolicitudAsignacionCodIdn
     */
    SolicitudAsignacionCodIdn saveOrUpdateSolicitudAsignacionCodigo(SolicitudAsignacionCodIdn entidad) throws Exception;
    
    /**
     * Método para realizar el guardado de un registro en SOLICITUDES ASGINACIONES DE CODIGO cuando el proveedor viene del RPC
     * @param entity
     * @return
     * @throws Exception
     */
    SolicitudAsignacionCodIdn saveSolicitudAsignacionCodigoRPC(SolicitudAsignacionCodIdn entidad) throws Exception;

    /**
     * Si es posible, restablece la numeración afectada por el trámite deshaciendo los cambios.
     * @param pSolicitud Solicitud de SolicitudAsignacionCodIdn a Modififcar.
     * @return SolicitudAsignacionCodIdn con la información del proceso de cancelación.
     * @throws Exception en caso de error.
     */
    SolicitudAsignacionCodIdn cancelSolicitudAsignacionCodIdn(SolicitudAsignacionCodIdn pSolicitud) throws Exception;

    /**
     * Metodo que permite realizar el guardado de un registro en SOLICITUDES ASGINACIONES DE CODIGO
     * @param objeto entidad
     * @return objeto de AsignacionesCodigoIdn
     */
    AsignacionesCodigoIdn saveOrUpdateAsignacionCodigoIdn(AsignacionesCodigoIdn entidad) throws Exception;

    /**
     * Metodo que permite obtener el listado de asignaciones solicitadas en ASGINACIONES DE CODIGO
     * @param objeto entidad
     * @return objeto de CodAsignacionSolicitada
     */
    List<CodAsignacionSolicitada> findAllAsignacionesSolicitadas(BigDecimal idSolicitud) throws Exception;

    /**
     * Metodo que permite obtener el listado de asignaciones solicitadas en ASGINACIONES DE CODIGO
     * @param objeto entidad
     * @return objeto de CodAsignacionAsignada
     */
    List<CodAsignacionAsignada> findAllAsignacionesAsignadas(BigDecimal idSolicitud) throws Exception;

    /**
     * Metodo para ir a buscar mediante el id de la solicitud de forma eager
     * @param pSolicitud
     * @return
     */
    SolicitudAsignacionCodIdn getSolicitudAsignacionCdgEagerLoad(SolicitudAsignacionCodIdn pSolicitud);

    /**
     * Método para obtener todas las clasificaciones archivisticas del catálogo
     * @return List: Lista de registros encontrados
     * @throws Exception
     */
    List<ClasificacionArchivistica> findAllClasificacionesArchivisticas() throws Exception;

    /**
     * Método para obtener todas los proveedores activos
     * @return List: Lista de registros encontrados
     * @throws Exception
     */
    List<Proveedor> findAllProveedoresActivosAux() throws Exception;

    /**
     * Método para obtener todas los proveedoresEntity activos
     * @return List: Lista de registros encontrados
     * @throws Exception
     */
    List<Proveedor> findAllProveedoresActivos() throws Exception;

    /**
     * Recupera un Proveedor por su identificador.
     * @param pIdProveedor Identificador del Proveedor.
     * @return Proveedor
     * @throws Exception en caso de error.
     */
    Proveedor findProveedorById(BigDecimal pIdProveedor) throws Exception;

    /**
     * Recupera un Proveedor por su nombre
     * @param pIdProveedor Identificador del Proveedor.
     * @return Proveedor
     * @throws Exception en caso de error.
     */
    Proveedor findProveedorByNombre(String nombre) throws Exception;

    /**
     * Recupera un ProveedorEntity por su identificador.
     * @param pIdProveedor Identificador del Proveedor.
     * @return ProveedorEntity
     * @throws Exception en caso de error.
     */
    ProveedorEntity findProvById(BigDecimal pIdProveedor) throws Exception;

    /**
     * Recupera los representantes legales de un Proveedor seleccionado.
     * @param pTipoContacto Tipo de Contacto
     * @param pIdProveedor Identificador de Proveedor
     * @return List
     */
    List<Contacto> getRepresentantesLegales(String pTipoContacto, BigDecimal pIdProveedor) throws Exception;

    /**
     * Recupera el catálogo de tipos de proveedor.
     * @return List
     * @throws Exception en caso de error.
     */
    List<TipoProveedor> findAllTiposProveedor() throws Exception;

    /**
     * Devuelve todos los estados.
     * @return List<Estado>
     * @throws Exception Exception
     */
    List<Estado> findAllEstados() throws Exception;

    /**
     * Método que devuelve los tipos de red.
     * @return List
     */
    List<TipoRed> findAllTiposRed() throws Exception;

    /**
     * Obtiene todos los estatus posibles del PST.
     * @return List<Estatus> listado
     */
    List<Estatus> findAllEstatus() throws Exception;

    /**
     * Obtiene todos los estatus posibles del PST.
     * @return List<CatalogoTipoCodigo> listado
     */
    List<CatalogoTipoCodigo> findAllTiposCodigos() throws Exception;

    /**
     * Metodo que permite obtener todos los codigos libres
     * @return
     * @throws Exception
     */
    List<CatalogoCodigosLibres> findAllCodigosLibres() throws Exception;

    /**
     * Obtiene todos los estatus posibles del PST.
     * @return List<Integer> listado
     */
    List<Integer> findAllTiposCodigosInteger() throws Exception;

    /**
     * Metodo que permite obtener todos los codigos libres
     * @return
     * @throws Exception
     */
    List<Integer> findAllCodigosLibresInteger() throws Exception;

    /**
     * Metodo que permite obtener todos los codigos libres
     * @return
     * @throws Exception
     */
    List<String> findAllTiposCodigosValores() throws Exception;

    /**
     * Método que permite buscar una lista de los codigos del pst mediante el id
     * @param idProveedor
     * @return
     */
    List<CatalogoCodigosPst> findCodigosPstByIdProvedor(BigDecimal idProveedor) throws Exception;

    /**
     * Método para guardar un objeto de tipo ProveedorConvenio
     * @param entity
     * @return objeto ProveedorConvenio
     */
    ProveedorConvenio saveOrUpdateProveedorConvenio(ProveedorConvenio entity) throws Exception;

    /**
     * Recupera el catálogo de estados de solicitud.
     * @return List
     * @throws Exception en caso de error.
     */
    List<EstadoSolicitud> findAllEstadosSolicitud() throws Exception;

    /**
     * Obtiene la consulta del tipo de codigo posibles del PST.
     * @return CatalogoTipoCodigo
     */
    CatalogoTipoCodigo findTipoCodigoByTipo(String tipoCodigo) throws Exception;

    /**
     * Ejecuta las asignaciones asignadas de una SolicitudAsignacionCodIdn.
     * @param pSolicitud Información de la asginacion
     * @return Nueva instancia de SolicitudAsignacionCodIdn con los cambios
     * @throws Exception en caso de error.
     */
    SolicitudAsignacionCodIdn applyAsignacionesAsignadas(SolicitudAsignacionCodIdn pSolicitud) throws Exception;

    /**
     * Metodo que permite realizar el guardado de un registro en SOLICITUDES ASGINACIONES DE CODIGO
     * @param objeto entidad
     * @return objeto de CodAsignacionAsignada
     */
    CodAsignacionAsignada saveOrUpdateCodAsignacionAsignada(CodAsignacionAsignada entidad) throws Exception;

    /**
     * Metodo que permite buscar el codigo libre mediante su codigo
     * @param codigoLibre
     * @return
     * @throws Exception
     */
    CatalogoCodigosLibres findCodigoLibreByCodigo(BigDecimal codigoLibre) throws Exception;

    /**
     * Método que realiza la eliminacion del codigo libre del catalogo mediante su id
     * @param idCatalogoCodLibre
     * @return
     */
    Boolean eliminarCodigoLibre(BigDecimal idCatalogoCodLibre);

    /**
     * Metodo para realizar el conteo de codigos libres disponibles en el catalogo
     * @return
     * @throws Exception
     */
    Integer countCodigosLibresDisponibles() throws Exception;

    // /**
    // * Metodo para realizar el conteo de codigos pst asignados en el catalogo
    // * @return
    // * @throws Exception
    // */
    // Integer countCodigosPstAsignados() throws Exception;

    /**
     * Método que permite obtener el objeto de codigo pst mediante su codigo libre asignado
     * @param codigoLibre
     * @param idProveedor
     * @return
     * @throws Exception
     */
    CatalogoCodigosPst findCodigoPstByCodigoAndProv(BigDecimal codigoLibre, BigDecimal idProveedor) throws Exception;

    /**
     * Método que realiza la eliminacion del codigo pst del catalogo mediante su id
     * @param idCatalogoCodPst
     * @return
     */
    Boolean eliminarCodigoPst(BigDecimal idCatalogoCodPst);

    /**
     * Metodo para registrar un codigo libre en el catalogo correspondiente
     * @param entidad
     * @return
     * @throws Exception
     */
    CatalogoCodigosLibres saveOrUpdateCatalogoCodigosLibres(CatalogoCodigosLibres entidad) throws Exception;

    /**
     * Método para verificar si existe el codigo libre dentro del catalago
     * @param idCatalogoCodLibre
     * @return
     */
    Boolean existeCodigoLibre(BigDecimal codigoLibre);

    /**
     * Método para guaradr o editar el proveedor solicitante
     * @param entity
     * @return
     * @throws Exception
     */
    Proveedor saveOrUpdateProveedorSolicitante(Proveedor entity) throws Exception;

    /**
     * Método para buscar el provedor mediante el FET
     * @param fet
     * @return objeto Proveedor
     */
    Proveedor getProveedorByFET(String fet);

    /**
     * Método para obtener un código por el id del proveedor, el codigo y el tipo de codigo
     * @param codigo Valor IDO, IDA, etc por el que se hace la busqueda
     * @param tipoCodigo Tipo del codigo, si es IDO, IDA, etc.
     * @return codigo encontrado
     */
    CatalogoCodigosPst getCodigoByCodigoTipoCodigo(BigDecimal codigo, BigDecimal tipoCodigo);

    /**
     * Método para obtener un código pst por el FET y el campo código
     * @param folioElectronico FET
     * @param codigo valor del codigo
     * @return codigo pst encontrado
     */
    CatalogoCodigosPst getCodigoByFETAndCodigo(String folioElectronico, BigDecimal codigo);

    /**
     * Recupera la lista de registros del catálogo que en el campo 'ES_FILTRO_BUSQUEDA' tienen 1
     * Esta lista se usa en las pantallas de consulta como filtros
     * 
     * @return List<TipoDestinatario> , registros encontrados
     */
    List<TipoDestinatario> findAllTiposDestinatarioParaFiltros() throws Exception;

    /**
     * Recupera la Asignacion solicitada
     * @param idSolicitud
     * @return
     * @throws Exception
     */
    public CodAsignacionSolicitada findAsignacionSolicitadaBySolicitud(BigDecimal idSolicitud) throws Exception;

    /**
     * Recupera el codigoPst
     * @param fet
     * @return
     */
    public CatalogoCodigosPst findByFet(String fet);

    /**
     * guarda o actualiza la CodAsignacionSolicitada
     * @param entity
     * @return
     */
    public CodAsignacionSolicitada saveOrUpdateAsignacionSolicitada(CodAsignacionSolicitada entity);

	CesionSolicitadaCpsi getCesionSolicitadaCpsi(BigDecimal cpsi, Solicitud solicitud);

	
    /**
     * Método para obtener un código por el id del proveedor, el codigo y el tipo de codigo
     * @param codigo Valor IDO, IDA, etc por el que se hace la busqueda
     * @param tipoCodigo Tipo del codigo, si es IDO, IDA, etc.
     * @return codigo encontrado
     */
    CatalogoCodigosPst getCodigoByCodigo(BigDecimal codigo);
    
    /**
     * Funcion para obtener los codigos relacionados a un solo fet
     * @param fet
     * @return Lista de codigos PST
     */
    List<CatalogoCodigosPst> getCodigoByFet(String fet);
}
