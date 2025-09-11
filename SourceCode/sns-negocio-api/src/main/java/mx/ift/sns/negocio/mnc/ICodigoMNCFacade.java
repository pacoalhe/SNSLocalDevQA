package mx.ift.sns.negocio.mnc;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.EstructuraMNC;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.MNCPK;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.SolicitudAsignacionMNC;
import mx.ift.sns.modelo.mnc.SolicitudCesionMNC;
import mx.ift.sns.modelo.mnc.asignacion.DetalleConsultaAsignacionMNC;
import mx.ift.sns.modelo.mnc.asignacion.DetalleConsultaSugerenciaAsignacionMNC;
import mx.ift.sns.modelo.mnc.cesion.DetalleConsultaCesionMNC;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.IConfiguracionFacade;

/**
 * Facade de servicios para Códigos de Red Móvil.
 */
public interface ICodigoMNCFacade extends IConfiguracionFacade {

	/**
     * Recupera la lista de registros del catálogo que en el campo 'ES_FILTRO_BUSQUEDA' tienen 1
     * Esta lista se usa en las pantallas de consulta como filtros
     * 
     * @return List<TipoDestinatario> , registros encontrados
     */
    List<TipoDestinatario> findAllTiposDestinatarioParaFiltros() throws Exception;
	
	/**
     * Recupera la lista de proveedores completa sin filtros.
     * @return List<Proveedor>
     * @throws Exception en caso de error.
     */
    List<Proveedor> findAllProveedores() throws Exception;

    /**
     * Recupera la lista de Representantes legales del Proveedor indicado.
     * @param pTipoContacto Tipo de Representante Legal
     * @param pIdProveedor Identificador del Proveedor.
     * @return List<Contacto>
     */
    List<Contacto> getRepresentantesLegales(String pTipoContacto, BigDecimal pIdProveedor);

    /**
     * Recupera el catálogo de estados de solicitud.
     * @return List
     */
    List<EstadoSolicitud> findAllEstadosSolicitud();

    /***
	 * Método para obtener un registro de clasificación archivistica por el campo de clave_tramite
	 * 
	 * @param claveTramite: Cadena que tiene la clave del tramite (H3101,H3102,H3103, etc)
	 * @return registro encontrado
	 */
	ClasificacionArchivistica getClasificacionArchivisticaByClaveTramite(String claveTramite) throws Exception;

    /**
     * Método para obtener todas las clasificaciones archivisticas.
     * 
     * @return
     * @throws Exception
     */
    List<ClasificacionArchivistica> findAllClasificacionesArchivisticas() throws Exception;
    
    /**
     * Método para obtener todos los tipos de estructura de MNC
     * @return
     * @throws Exception
     */
    List<EstructuraMNC> findAllTiposEstructuras() throws Exception;
    
    /**
	 * Método para obtener un registro por identificador/llave primaria
	 * 
	 * @param idEstructuraMNC: identificador del registro que se busca
	 * @return EstructuraMNC: entidad encontrada
	 */
    EstructuraMNC getTipoEstructuraById(BigDecimal idEstructuraMNC) throws Exception;

    /**
     * Método para obtener un registro por identificador/llave primaria
     * @param idMNC: identificador del registro que se busca
     * @return MNC: entidad encontrada
     * @throws Exception
     */
    MNC getMNCById(MNCPK idMNC) throws Exception;
    
    /**
	 * Método que obtiene todos los MNC que esten libres o 
	 * que ya esten asignados pero que tengan el 100% de los MSIN ocupados por id de la estructura
	 * 
	 * @param idEstructura: identificador del tipo de estructura
	 * @return List<MNC>: Lista de MNC encontrados
	 */
	List<MNC> obtenerMNCCompletosPorIdEstructura(BigDecimal idEstructura) throws Exception;
	
	/**
	 * Método que obtiene todos los MNC que esten asignados y que tengan menos del 100% de los MSIN ocupados
	 * por id de la estructura
	 * 
	 * @param idEstructura: identificador del tipo de estructura
	 * @return List<MNC>: Lista de MNC encontrados
	 */
	List<MNC> obtenerMNCIncompletosPorIdEstructura(BigDecimal idEstructura) throws Exception;

	/**
	 * Método que obtiene todos los MNC que esten asignados y que tengan menos del 100% de los MSIN ocupados
	 * por id del asignatario
	 * 
	 * @param idPSTAsignatario: identificador del proveedor asignado
	 * @return List<MNC>: Lista de MNC encontrados
	 */
	List<MNC> obtenerMNCIncompletosPorIdPSTAsignatario(BigDecimal idPSTAsignatario) throws Exception;

	/**
	 * Método que obtiene todos los MNC que esten asignados por id del asignatario
	 * 
	 * @param idPSTAsignatario: identificador del proveedor asignado
	 * @return List<MNC>: Lista de MNC encontrados
	 */
	List<MNC> obtenerMNCPorIdPSTAsignatario(BigDecimal idPSTAsignatario) throws Exception;

	/**
	 * Método que busca un código de red móvil por su identificador y el proveedor asignado
	 * 
	 * NOTA: Se agrega la búsqueda por el proveedor para que si se esta validando que el proveedor que
	 * se esta enviando tenga efectivamente el codigo, en caso de no tenerlo, regrese nulo
	 * 
	 * @param idMNC: Identificador del MNC
	 * @param pProveedor: Objeto con la información del proveedor asignado
	 * @return MNC encontrado
	 */
	RangoMNC findCodigoRedMovilPorIDyPorProveedor(BigDecimal idMNC, Proveedor pProveedor) throws Exception;
	
	/**
	 * Método que busca los rangos de códigos de red móvil por el proveedor asignado
	 * 
	 * NOTA: Se agrega la búsqueda por el proveedor para que si se esta validando que el proveedor que
	 * se esta enviando tenga efectivamente el codigo, en caso de no tenerlo, regrese nulo
	 * 
	 * @param idMNC: Identificador del MNC
	 * @param pProveedor: Objeto con la información del proveedor asignado
	 * @return MNC encontrado
	 */
	List<RangoMNC> findCodigoRedMovilPorProveedor(Proveedor pProveedor) throws Exception;
	
    /**
     * Método que obtiene los registros de solicitudes de asignacion de MNC con un objeto especifico para el front
     * 
     * @param pFiltrosSolicitud: Objeto con la información de los filtros.
     * @return List<DetalleConsultaAsignacionMNC>: Lista con la información encontrada
     * @throws Exception
     */
    List<DetalleConsultaAsignacionMNC> findAllSolicitudesAsignacion(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud)
            throws Exception;
    
    /**
	 * Método que obtiene el dato de la cantidad de solicitudes de asignación
	 * 
	 * @param pFiltrosSolicitud: Objeto con los fitros que provienen de la tabla del front
	 * @return int: cantidad de solicitudes encontradas
	 * @throws Exception
	 */
	int findAllSolicitudesAsignacionCount(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud) throws Exception;
	
    /**
     * Método que obtiene los datos de las solicitudes de cesión pero con un objeto especifico que se utiliza en el front
     * 
     * @param pFiltrosSolicitud
     * @return
     * @throws Exception
     */
    List<DetalleConsultaCesionMNC> findAllSolicitudesCesion(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud)
            throws Exception;

    /**
	 * Método que obtiene el dato de la cantidad de solicitudes de cesión
	 * 
	 * @param pFiltrosSolicitud: Objeto con los fitros que provienen de la tabla del front
	 * @return int: cantidad de solicitudes encontradas
	 * @throws Exception
	 */
	int findAllSolicitudesCesionCount(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud) throws Exception;
	
	/**
     * Recupera una solicitud de cesión por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudCesionMNC
     */
	SolicitudCesionMNC getSolicitudCesionById(BigDecimal pConsecutivo);

	/**
     * Recupera una solicitud de cesión por su identificador así como las cesiones solicitadas que tenga esta.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudCesionMNC
     */
	SolicitudCesionMNC getSolicitudCesionAndCesionesSolicitadasById(BigDecimal pConsecutivo);

	/**
	 * Método que obtiene la entindad de la solicitud en base a su identificador
	 * 
	 * @param pConsecutivo: identificador de la solicitud
	 * @return entidad encontrada
	 */
	SolicitudAsignacionMNC getSolicitudAsignacionById(BigDecimal pConsecutivo);

	/**
	 * Recupera una solicitud de asignación por su identificador ADEMÁS de los códigos solicitados para asignar.
	 * @param pConsecutivo Identificador de la solicitud.
	 * @return SolicitudAsignacionMNC
	 */
	SolicitudAsignacionMNC getSolicitudAsignacionAndAsignacionesSolicitadasById(BigDecimal pConsecutivo);

	/**
	 * Método para guardar la información de una solicitud de asignación de MNC
	 * 
	 * @param pSolicitud: Objeto con la información que se va a guardar
	 * @return SolicitudAsignacionMNC: Objeto con la información guardada
	 */
	SolicitudAsignacionMNC saveSolicitudAsignacion(SolicitudAsignacionMNC pSolicitud);

	/**
	 * Método para guardar la información de una solicitud de cesión de MNC
	 * 
	 * @param pSolicitud: Objeto con la información que se va a guardar
	 * @return SolicitudCesionMNC: Objeto con la información guardada
	 */
	SolicitudCesionMNC saveSolicitudCesion(SolicitudCesionMNC pSolicitud);

	/**
	 * Método para cancelar una solicitud de cesión
	 * 
	 * @param idSolicitudCesion: Identificador de la solicitud que se quiere cancelar
	 * @return String: Mensaje de error en caso de que no se pueda cancelar la solicitud
	 * @throws Exception
	 */
	String cancelarSolicitudCesion(BigDecimal idSolicitudCesion) throws Exception;

	/**
	 * Método para cancelar una solicitud de asignación
	 * 
	 * @param idSolicitudAsignacion: Identificador de la solicitud que se quiere cancelar
	 * @return String: Mensaje de error en caso de que no se pueda cancelar la solicitud
	 * @throws Exception
	 */
	String cancelarSolicitudAsignacion(BigDecimal idSolicitudAsignacion) throws Exception;

	/**
	 * Método para aplicar la asignación de uno o varios de los códigos asignados a una solicitud
	 * 
	 * @param pSolicitud: Objeto con la información de la solicitud
	 * @return SolicitudAsignacionMNC: objeto guardado.
	 * @throws Exception
	 */
	SolicitudAsignacionMNC applyAsignacionesSolicitadas(SolicitudAsignacionMNC pSolicitud) throws Exception;

	/**
	 * Método para aplicar la asignación de uno o varios de los códigos asignados a una solicitud y actualizar la solicitud a terminada
	 * 
	 * @param pSolicitud: Objeto con la información de la solicitud
	 * @return SolicitudAsignacionMNC: objeto guardado.
	 * @throws Exception
	 */
	SolicitudAsignacionMNC applyAsignacionesSolicitadasYActualizaEstatusSolicitud(SolicitudAsignacionMNC pSolicitud) throws Exception;

	/**
	 * Método para aplicar la cesión de uno o varios de los códigos relacionados a una solicitud
	 * 
	 * @param pSolicitud: Objeto con la información de la solicitud
	 * @return SolicitudCesionMNC: objeto guardado.
	 * @throws Exception
	 */
	SolicitudCesionMNC applyCesionesSolicitadas(SolicitudCesionMNC pSolicitud) throws Exception;

	/**
	 * Método para aplicar la cesión de uno o varios de los códigos relacionados a una solicitud y actualiza la solicitud a terminada
	 * 
	 * @param pSolicitud: Objeto con la información de la solicitud
	 * @return SolicitudCesionMNC: objeto guardado.
	 * @throws Exception
	 */
	SolicitudCesionMNC applyCesionesSolicitadasYActualizaEstatusSolicitud(SolicitudCesionMNC pSolicitud) throws Exception;

	/**
	 * Método la lista de sugerencias para el módulo de asignación para la cantidad de MSIN que puede se puede asignar al proveedor de su MNC
	 * 
	 * @param tipoMNCSeleccionado: Tipo de MNC seleccionado por el usuario en pantalla (incompleto o completo)
	 * @param MNC: Objeto con la información del MNC
	 * @param idPst: Identificador del proveedor
	 * @return RangoMNCBitacora registro encontrado
	 */
	List<DetalleConsultaSugerenciaAsignacionMNC> obtenerSugerenciasCantidadMsinParaAsignar(String tipoMNCSeleccionado, MNC mnc, BigDecimal idPst) throws Exception;

	/**
	 * Método para generar el reporte de análisis de asignación de MNC para el proveedor solicitante
	 * 
	 * @param pstSolicitante: Objeto con la información del proveedor solicitante
	 * @return InputStream: Objeto con la información del reporte generado
	 * @throws Exception
	 */
	InputStream generarReporteDeAnalisisDeAsignacion(Proveedor pstSolicitante) throws Exception;
}
