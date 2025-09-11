package mx.ift.sns.negocio.nng;

import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CatClaveServicio;
import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.filtros.FiltroBusquedaHistoricoRangos;
import mx.ift.sns.modelo.filtros.FiltroBusquedaHistoricoSeries;
import mx.ift.sns.modelo.filtros.FiltroBusquedaLineasActivas;
import mx.ift.sns.modelo.filtros.FiltroBusquedaRangos;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSeries;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesClavesServicio;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesRedistNng;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.lineas.DetalleLineaArrendadorNng;
import mx.ift.sns.modelo.lineas.DetalleLineaArrendatarioNng;
import mx.ift.sns.modelo.lineas.DetalleReporteNng;
import mx.ift.sns.modelo.lineas.ReporteLineaActivaDetNng;
import mx.ift.sns.modelo.lineas.ReporteLineaActivaNng;
import mx.ift.sns.modelo.lineas.ReporteLineaArrendadorNng;
import mx.ift.sns.modelo.lineas.ReporteLineaArrendatarioNng;
import mx.ift.sns.modelo.lineas.TipoReporte;
import mx.ift.sns.modelo.nng.CesionSolicitadaEspecificosNng;
import mx.ift.sns.modelo.nng.CesionSolicitadaNng;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.HistoricoRangoSerieNng;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosRedBloNng;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosRedEspNng;
import mx.ift.sns.modelo.nng.LiberacionSolicitadaCancelacionNng;
import mx.ift.sns.modelo.nng.LiberacionSolicitadaNng;
import mx.ift.sns.modelo.nng.NumeracionAsignadaNng;
import mx.ift.sns.modelo.nng.NumeracionAsignadaNngBloque;
import mx.ift.sns.modelo.nng.NumeracionSolicitadaNng;
import mx.ift.sns.modelo.nng.NumeracionSolicitadaNngBloque;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.nng.RedistribucionSolicitadaNng;
import mx.ift.sns.modelo.nng.SerieNng;
import mx.ift.sns.modelo.nng.SerieNngPK;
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
import mx.ift.sns.modelo.nng.cambiored.DetalleConsultaCambioRedBloNng;
import mx.ift.sns.modelo.nng.cambiored.DetalleConsultaCambioRedEspNng;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.ProveedorConvenio;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.pst.dto.DTOConcesionarioRedistribucion;
import mx.ift.sns.modelo.pst.dto.DTOIdoRedistribucion;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.series.HistoricoSerieNng;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.IConfiguracionFacade;
import mx.ift.sns.negocio.PeticionCancelacion;

/**
 * Interfaz del servicio de numeracion no geografica.
 */
public interface INumeracionNoGeograficaFacade extends IConfiguracionFacade {

	/**
	 * Recupera la lista de proveedores completa sin filtros.
	 * 
	 * @return List<Proveedor>
	 * @throws Exception en caso de error.
	 */
	List<Proveedor> findAllProveedores() throws Exception;

	/**
	 * Obtiene la lista de proveedores activos filtrados por tipo de código que
	 * tienen
	 * 
	 * @param el identificador para saber el tipo de código que tiene ese PST
	 * @return List<Proveedor>
	 * @throws Exception en caso de error.
	 */
	List<Proveedor> findProveedoresByTipoCodigo(int tipoCodigo) throws Exception;

	/**
	 * Recupera la lista de proveedores activos completa filtrado por tipo de código
	 * 1 y 3
	 * 
	 * @return List<Proveedor>
	 * @throws Exception en caso de error.
	 */
	List<Proveedor> findProveedoresActivosByIdoAndBcd() throws Exception;

	/**
	 * Método para buscar al proveedor por id
	 * @param pIdProveedor
	 * @return
	 * @throws Exception
	 */
	Proveedor getProveedorById(BigDecimal pIdProveedor) throws Exception;

	/**
	 * Metodo que permite realizar la busqueda en general de todos las clave de
	 * servicio mediante query construida
	 * 
	 * @param Proveedor, TipoSolicitud, date fechaIni, date fechaFin, BigDecimal
	 *                   folioVE
	 * @return listado objeto de ClaveServicio
	 */
	List<ClaveServicio> findWithQuery(Proveedor prov, TipoSolicitud tipoSol, java.sql.Date fechaSolIni,
			java.sql.Date fechaFin, BigDecimal folioVE) throws Exception;

	/**
	 * Metodo que permite realizar la busqueda en general por el codigo
	 * 
	 * @param BigDecimal codigo
	 * @return objeto de cat_clave_servicio
	 */
	SolicitudClaveServicioNng findClaveServicioCodigo(BigDecimal codigo) throws Exception;

	/**
	 * Metodo que permite realizar la busqueda en general por el codigo
	 * 
	 * @param BigDecimal codigo
	 * @return objeto de cat_clave_servicio
	 */
	List<ClaveServicio> findClaveServicioCodigoList(BigDecimal idSolicitud) throws Exception;

	/**
	 * Metodo que permite realizar la busqueda en general por el codigo
	 * 
	 * @param BigDecimal idSolicitud
	 * @return objeto de ClaveServicio
	 */
	List<ClaveServicio> findClaveServicioId(BigDecimal idSolicitud) throws Exception;

	/**
	 * Recupera la lista de proveedores activos completa sin filtros.
	 * 
	 * @return List<Proveedor>
	 * @throws Exception en caso de error.
	 */
	List<Proveedor> findAllProveedoresActivos() throws Exception;

	/**
	 * Recupera la lista de estatus completa sin filtros.
	 * 
	 * @return List<Estatus>
	 * @throws Exception en caso de error.
	 */
	List<Estatus> findAllEstatus() throws Exception;

	/**
	 * Recupera el catálogo de estados de solicitud.
	 * 
	 * @return List
	 */
	List<EstadoSolicitud> findAllEstadosSolicitud();

	/**
	 * Recupera el catálogo de estados de RU.
	 * 
	 * @return List
	 */
	List<EstadoSolicitud> findAllEstadosRU();

	/**
	 * Persiste / Mergea un objeto SolicitudCesionNng.
	 * 
	 * @param pSolicitudCesion Objeto a almacenar.
	 * @return SolicitudCesionNng persistido / mergeado.
	 */
	SolicitudCesionNng saveSolicitudCesion(SolicitudCesionNng pSolicitudCesion);

	/**
	 * Persiste / Mergea un objeto SolicitudCesionNng.
	 * 
	 * @param pSolicitudCesion Objeto a almacenar.
	 * @return SolicitudCesionNng persistido / mergeado.
	 */
	SolicitudCesionEspecificosNng saveSolicitudCesionEspecificas(SolicitudCesionEspecificosNng pSolicitudCesion);

	/**
	 * Recupera una Solicitud de Cesión NNG existente por su identificador.
	 * 
	 * @param pConsecutivo Identificador de la solicitud de cesión nng.
	 * @return SolicitudCesionNng
	 */
	SolicitudCesionNng getSolicitudCesionById(BigDecimal pConsecutivo);

	/**
	 * Recupera una Solicitud de Cesión NNG existente por su identificador.
	 * 
	 * @param pConsecutivo Identificador de la solicitud de cesión nng.
	 * @return SolicitudCesionNng
	 */
	SolicitudCesionEspecificosNng getSolicitudCesionEspecificosById(BigDecimal pConsecutivo);

	/**
	 * Recupera una Solicitud de Cesión NNG con todas sus dependencias cargadas:
	 * Lista de Cesiones Solicitadas y Oficios.
	 * 
	 * @param pSolicitud Solicitud a cargar
	 * @return SolicitudCesionNng
	 */
	SolicitudCesionNng getSolicitudCesionEagerLoad(SolicitudCesionNng pSolicitud);

	/**
	 * Recupera una Solicitud de Cesión NNG con todas sus dependencias cargadas:
	 * Lista de Cesiones Solicitadas y Oficios.
	 * 
	 * @param pSolicitud Solicitud a cargar
	 * @return SolicitudCesionNng
	 */
	SolicitudCesionEspecificosNng getSolicitudCesionEspecificaEagerLoad(SolicitudCesionEspecificosNng pSolicitud);

	/**
	 * Recupera todas las solicitudes de Cesión NNG de Base de Datos.
	 * 
	 * @return List
	 */
	List<SolicitudCesionNng> findAllSolicitudesCesion();

	/**
	 * Recupera la lista de solicitudes de Cesión NNG en función de los filtros
	 * dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return lista de solicitudes de cesión filtrada
	 */
	List<SolicitudCesionNng> findAllSolicitudesCesion(FiltroBusquedaSolicitudes pFiltrosSolicitud);

	/**
	 * Recupera el número de solicitudes de Cesión NNG que cumplen los filtros
	 * dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return número de solicitudes de cesión
	 */
	int findAllSolicitudesCesionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud);

	/**
	 * Recupera la lista de solicitudes de Cesión NNG en función de los filtros
	 * dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return lista de solicitudes de cesión filtrada
	 */
	List<SolicitudCesionEspecificosNng> findAllSolicitudesCesionEspecificas(
			FiltroBusquedaSolicitudes pFiltrosSolicitud);

	/**
	 * Recupera el número de solicitudes de Cesión NNG que cumplen los filtros
	 * dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return número de solicitudes de cesión
	 */
	int findAllSolicitudesCesionEspecificasCount(FiltroBusquedaSolicitudes pFiltrosSolicitud);

	/**
	 * Recupera la lista de Representantes legales del Proveedor indicado.
	 * 
	 * @param pTipoContacto Tipo de Representante Legal
	 * @param pIdProveedor  Identificador del Proveedor.
	 * @return List<Contacto>
	 */
	List<Contacto> getRepresentantesLegales(String pTipoContacto, BigDecimal pIdProveedor);

	/**
	 * Recupera la lista de Proveedores que pueden ser cesionarios del proveedor
	 * cedente facilitado.
	 * 
	 * @param pCedente Proveedor Cedente (Concesionario, Comercializador o Ambos)
	 * @return lista de Proveedores que pueden ser cesionarios del proveedor cedente
	 */
	List<Proveedor> findAllCesionarios(Proveedor pCedente);

	/**
	 * Recupera los rangos solicitados en función de los parámetros facilitados.
	 * 
	 * @param pFiltros Filtros de Búsqueda
	 * @return List
	 */
	List<RangoSerieNng> findAllRangos(FiltroBusquedaRangos pFiltros);

	/**
	 * Obtiene los rangos asignados por clave de servicio.
	 * 
	 * @param clave  servicio
	 * @param numPag numero pagina
	 * @param tamPag tamaño pagina
	 * @return rangos
	 */
	List<RangoSerieNng> findAllRangosByClaveAsignados(ClaveServicio clave, int numPag, int tamPag);

	/**
	 * Obtiene los rangos asignados por filtro
	 * 
	 * @param filtro
	 * @return rangos
	 */
	List<RangoSerieNng> findAllRangosAsignadosByFiltro(FiltroBusquedaRangos pFiltros);

	/**
	 * Obtiene los rangos asignados por filtro tomaando la aprupación en lugar de
	 * PST
	 * 
	 * @param filtro
	 * @return rangos
	 */
	List<RangoSerieNng> findAllRangosAsignadosByFiltroAndAgrupacion(FiltroBusquedaRangos pFiltros);

	/**
	 * Recupera el número rangos solicitados en función de los parámetros
	 * facilitados.
	 * 
	 * @param pFiltros Filtros de Búsqueda
	 * @return int Número de registros
	 */
	int findAllRangosCount(FiltroBusquedaRangos pFiltros);

	/**
	 * Recupera un tipo de Proveedor por su código.
	 * 
	 * @param pCdgTipo Código de Tipo de Proveedor.
	 * @return TipoProveedor
	 */
	TipoProveedor getTipoProveedorByCdg(String pCdgTipo);

	/**
	 * Recupera la lista de convenios del Proveedor Comercializador con el tipo de
	 * red indicado o con ambos tipos de red.
	 * 
	 * @param pComercializador Proveedor Comercializador
	 * @param pTipoRedConvenio Tipo de Red del Convenio
	 * @return Listado de Convenios que concuerdan con los parámetros
	 */
	List<ProveedorConvenio> findAllConveniosByProveedor(Proveedor pComercializador, TipoRed pTipoRedConvenio);

	/**
	 * Recupera un Rango en función de los parámetros dados.
	 * 
	 * @param pClaveServicio Identificador de la Clave de Servicio.
	 * @param pSna           Indentificador de la Serie.
	 * @param pNumInicial    Inicio del Rango.
	 * @param pAsignatario   Asignatario del rango.
	 * @return RangoSerieNng
	 */
	RangoSerieNng getRangoSerie(BigDecimal pClaveServicio, BigDecimal pSna, String pNumInicial, Proveedor pAsignatario);

	/**
	 * Recupera el Rango original donde esta contenida la fracción indicada por los
	 * parámetros.
	 * 
	 * @param pClaveServicio Identificador de la Clave de Servicio.
	 * @param pSna           Indentificador de la Serie.
	 * @param pNumInicial    Inicio de Fracción
	 * @param pNumFinal      Fin de Fracción
	 * @param pAsignatario   Asignatario del rango.
	 * @return RangoSerieNng
	 */
	RangoSerieNng getRangoSerieByFraccion(BigDecimal pClaveServicio, BigDecimal pSna, String pNumInicial,
			String pNumFinal, Proveedor pAsignatario);

	/**
	 * Recupera un Rango por su ID
	 * 
	 * @param identificador único de rango
	 * @return el rango comleto de la BD
	 * @throws Exception
	 */
	RangoSerieNng getRangoSerieById(BigDecimal idRango) throws Exception;

	/**
	 * Devuelve un objeto EstadoRango por su codigo.
	 * 
	 * @param codigo codigo
	 * @return EstadoRango
	 */
	EstadoRango getEstadoRangoByCodigo(String codigo);

	/**
	 * Busca todas las claves de servicio activas.
	 * 
	 * @return List<ClaveServicio>
	 */
	List<ClaveServicio> findAllClaveServicioActivas();

	/**
	 * Busca todas las claves de servicio.
	 * 
	 * @return List<ClaveServicio>
	 */
	List<ClaveServicio> findAllClaveServicio();

	/**
	 * Obtiene los tipos de asignacion.
	 * 
	 * @return List<TipoAsignacion>
	 */
	List<TipoAsignacion> findAllTipoAsignacion();

	/**
	 * Obtiene las solicitudes de asignacion no geagraficas.
	 * 
	 * @param filtros busqueda
	 * @return lista solicitudes
	 * @throws Exception error
	 */
	List<SolicitudAsignacionNng> findAllSolicitudesAsignacion(FiltroBusquedaSolicitudes filtros) throws Exception;

	/**
	 * Obtiene las solicitudes de asignacion no geagraficas.
	 * 
	 * @param filtros busqueda
	 * @return lista solicitudes
	 * @throws Exception error
	 */
	List<SolicitudAsignacionBloqueNng> findAllSolicitudesAsignacionBloque(FiltroBusquedaSolicitudes filtros)
			throws Exception;

	/**
	 * Obtiene las solicitudes de claves de servicio no geagraficas.
	 * 
	 * @param filtros busqueda
	 * @return lista solicitudes
	 * @throws Exception error
	 */
	List<SolicitudClaveServicioNng> findAllSolicitudesClaveServicio(FiltroBusquedaSolicitudesClavesServicio filtros) throws Exception;

	/**
	 * Obiente el numero de solicitudes de asignacion no geagraficas.
	 * 
	 * @param filtros busqueda
	 * @return total
	 * @throws Exception error
	 */
	Integer findAllSolicitudesAsignacionCount(FiltroBusquedaSolicitudes filtros) throws Exception;

	/**
	 * Obiente el numero de solicitudes de asignacion no geagraficas.
	 * 
	 * @param filtros busqueda
	 * @return total
	 * @throws Exception error
	 * @author MAVO
	 */
	Integer findAllSolicitudesAsignacionBloqueCount(FiltroBusquedaSolicitudes filtros) throws Exception;

	/**
	 * Obiente el numero de solicitudes de asignacion no geagraficas.
	 * 
	 * @param filtros busqueda
	 * @return total
	 * @throws Exception error
	 */
	Integer findAllSolicitudesClaveServicioCount(FiltroBusquedaSolicitudesClavesServicio filtros) throws Exception;

	/**
	 * Obtiene todo a los que que se ha solicitado asignación de numeración por
	 * solicitud de asignación.
	 * 
	 * @param sol solicitud
	 * @return String
	 */
	List<String> findAllClientesBySolicitud(Solicitud sol);

	/**
	 * Obtiene todo a los que que se ha solicitado asignación de numeración por
	 * solicitud de asignación.
	 * 
	 * @param sol solicitud
	 * @return String
	 */
	List<String> findAllClientesBySolicitudBloque(Solicitud sol);

	/**
	 * Obtiene la clave servicio por su codigo.
	 * 
	 * @param codigo codigo
	 * @return clave servicio
	 */
	ClaveServicio getClaveServicioByCodigo(BigDecimal codigo);

	/**
	 * Comprueba para un proveedor si existe algun convenio con unconcesionario que
	 * tenga ABC.
	 * 
	 * @param proveedor proveedor
	 * @return boolean
	 */
	boolean existeConcesionarioConvenioConBcd(Proveedor proveedor);

	/**
	 * Guarda una solicitud de asignación no geografica.
	 * 
	 * @param solicitud SolicitudAsignacionNng
	 * @return solicitud
	 */
	SolicitudAsignacionNng saveSolicitudAsignacion(SolicitudAsignacionNng solicitud) throws Exception;

	/**
	 * Guarda una solicitud de asignación no geograficade tipo Bloque
	 * 
	 * @param solicitud SolicitudAsignacionNng
	 * @return solicitud
	 * @author MAVO
	 */
	SolicitudAsignacionBloqueNng saveSolicitudAsignacionBloque(SolicitudAsignacionBloqueNng solicitud)
			throws Exception;;

	/**
	 * Guarda una solicitud de clave de servicio no geografica.
	 * 
	 * @param solicitud SolicitudClaveServicioNng
	 * @return solicitud
	 */
	SolicitudClaveServicioNng saveSolicitudClaveServicio(SolicitudClaveServicioNng solicitud);

	/**
	 * Obtiene todos los proveedores a los que se puede arrendar numeraciones no
	 * geograficas.
	 * 
	 * @return lista proveedores
	 */
	List<Proveedor> findAllArrendatarios();

	/**
	 * Recupera una Solicitud de Asignacion NNG con todas sus dependencias cargadas:
	 * Lista de Numeraciones Solicitadas, Rangos Asignados y Oficios.
	 * 
	 * @param pSolicitud solicitud
	 * @return solicitud
	 */
	SolicitudAsignacionNng getSolicitudAsignacionEagerLoad(SolicitudAsignacionNng pSolicitud);

	/**
	 * Recupera una Solicitud de Asignacion NNG Bloquecon todas sus dependencias
	 * cargadas: Lista de Numeraciones Solicitadas, Rangos Asignados y Oficios.
	 * 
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
	 * Recupera una Solicitud de Asignacion NNG específica todas sus dependencias
	 * cargadas: Lista de Numeraciones Solicitadas, Rangos Asignados y Oficios.
	 * 
	 * @param id de la solicitud
	 * @return solicitud
	 */
	SolicitudAsignacionNng getSolicitudAsignacionEspByConsecutivo(BigDecimal consecutivo);
	
	/**
	 * Recupera una Solicitud de Clave de Servicio NNG con todas sus dependencias
	 * calve servicio
	 * 
	 * @param pSolicitud solicitud
	 * @return solicitud
	 */
	SolicitudClaveServicioNng getSolicitudClaveServicioEagerLoad(SolicitudClaveServicioNng pSolicitud);

	/**
	 * Obtiene la cantidad de series de numeración no geografiac segun filtros de
	 * busqueda.
	 * 
	 * @param filtros FiltroBusquedaSeries
	 * @return total
	 */
	Integer findAllSeriesCount(FiltroBusquedaSeries filtros);

	/**
	 * Obtiene las series de numeración no geografica segun filtros de busqueda.
	 * 
	 * @param filtros FiltroBusquedaSeries
	 * @return total
	 */
	List<SerieNng> findAllSeries(FiltroBusquedaSeries filtros);

	/**
	 * Persiste o Mergea un objeto pRangoSerieNng.
	 * 
	 * @param pRangoSerieNng objeto pRangoSerieNng
	 * @return RangoSerieNng
	 */
	RangoSerieNng saveRangoSerie(RangoSerieNng pRangoSerieNng);

	/**
	 * Obtiene la ocupacion sobre una serie.
	 * 
	 * @param serie serie
	 * @return ocupacion
	 */
	Integer getTotalOcupacionSerie(SerieNng serie);

	/**
	 * Obtiene la ocupacion sobre una serie.
	 * 
	 * @param codigoClave el identificador de la clave
	 * @param sna         el número de serie
	 * @return ocupacion
	 */
	Integer getTotalOcupacionSerie(SerieNng serie, FiltroBusquedaSeries filtros);

	/**
	 * Obtiene de forma aleatoria una cantidad de series por su clave de servicio.
	 * 
	 * @param clave ClaveServicio
	 * @param n     numero de series a obtener
	 * @return lista series
	 */
	List<SerieNng> findRandomSeriesLibreByClaveServicio(ClaveServicio clave, int n);

	/**
	 * Obtiene una serie por una clave de servicio que tenga disponible por lo menos
	 * una cantidad dada.
	 * 
	 * @param clave    servicio
	 * @param cantidad asignar
	 * @return serie
	 */
	SerieNng getRandomSerieOcupadaByClaveServicio(ClaveServicio clave, BigDecimal cantidad);

	/**
	 * Obtiene un rango por una clave de servicio que tenga un rango disponible con
	 * por lo menos una cantidad dada.
	 * 
	 * @param clave    servicio
	 * @param cantidad asignar
	 * @return serie
	 */
	RangoSerieNng getRandomRangoByClaveServicio(ClaveServicio clave, int cantidad);

	/**
	 * Si es posible, restablece la numeración afectada por el trámite deshaciendo
	 * los cambios.
	 * 
	 * @param pSolicitud Solicitud de Cesión a Modififcar.
	 * @return PeticionCancelacion con la información del proceso de cancelación.
	 * @throws Exception en caso de error.
	 */
	PeticionCancelacion cancelSolicitudCesion(SolicitudCesionNng pSolicitud) throws Exception;

	/**
	 * Si es posible, restablece la numeración afectada por el trámite deshaciendo
	 * los cambios.
	 * 
	 * @param pSolicitud Solicitud de Cesión a Modififcar.
	 * @return PeticionCancelacion con la información del proceso de cancelación.
	 * @throws Exception en caso de error.
	 */
	PeticionCancelacion cancelSolicitudCesionEspecifica(SolicitudCesionEspecificosNng pSolicitud) throws Exception;

	/**
	 * Cancela una cesión.
	 * 
	 * @param pCesSol   Información de la cesión.
	 * @param pUseCheck Indica si es necesario validar la cancelación previamente.
	 * @return Objeto PeticionCancelacion con la información del proceso.
	 * @throws Exception en caso de error.
	 */
	PeticionCancelacion cancelCesion(CesionSolicitadaNng pCesSol, boolean pUseCheck) throws Exception;

	/**
	 * Cancela una cesión.
	 * 
	 * @param pCesSol   Información de la cesión.
	 * @param pUseCheck Indica si es necesario validar la cancelación previamente.
	 * @return Objeto PeticionCancelacion con la información del proceso.
	 * @throws Exception en caso de error.
	 */
	PeticionCancelacion cancelCesionEspecificas(CesionSolicitadaEspecificosNng pCesSol, boolean pUseCheck)
			throws Exception;

	/**
	 * Ejecuta las cesiones solicitadas de una Solicitud de Cesión.
	 * 
	 * @param pSolicitud Información de la Cesión
	 * @return Nueva instancia de la Solicitud de Cesión con los cambios
	 * @throws Exception error
	 */
	SolicitudCesionNng applyCesionesSolicitadasYActualizaEstatusSolicitud(SolicitudCesionNng pSolicitud)
			throws Exception;

	/**
	 * Ejecuta las cesiones solicitadas de una Solicitud de Cesión.
	 * 
	 * @param pSolicitud Información de la Cesión
	 * @return Nueva instancia de la Solicitud de Cesión con los cambios
	 * @throws Exception error
	 */
	SolicitudCesionNng applyCesionesSolicitadas(SolicitudCesionNng pSolicitud) throws Exception;

	/**
	 * Ejecuta las cesiones solicitadas de una Solicitud de Cesión.
	 * 
	 * @param pSolicitud Información de la Cesión
	 * @return Nueva instancia de la Solicitud de Cesión con los cambios
	 * @throws Exception error
	 */
	SolicitudCesionEspecificosNng applyCesionesEspecificasSolicitadasYActualizaEstatusSolicitud(
			SolicitudCesionEspecificosNng pSolicitud) throws Exception;

	/**
	 * Ejecuta las cesiones solicitadas de una Solicitud de Cesión.
	 * 
	 * @param pSolicitud Información de la Cesión
	 * @return Nueva instancia de la Solicitud de Cesión con los cambios
	 * @throws Exception error
	 */
	SolicitudCesionEspecificosNng applyCesionesEspecificasSolicitadas(SolicitudCesionEspecificosNng pSolicitud)
			throws Exception;

	/**
	 * Obtiene las CesionesSolicitadas en Trámite con implementación próxima.
	 * 
	 * @return List<String> Notificaciones.
	 */
	List<String> getNotificacionesLoginCesion();

	/**
	 * Obtiene las LiberacionesSolicitadas en Trámite con implementación próxima.
	 * 
	 * @return List<String> Notificaciones.
	 */
	List<String> getNotificacionesLoginLiberacion();

	/**
	 * Recupera el catálogo de tipos de destinatario.
	 * 
	 * @return List
	 */
	List<TipoDestinatario> findAllTiposDestinatario();

	/**
     * Recupera la lista de registros del catálogo que en el campo 'ES_FILTRO_BUSQUEDA' tienen 1
     * Esta lista se usa en las pantallas de consulta como filtros
     * 
     * @return List<TipoDestinatario> , registros encontrados
     */
	List<TipoDestinatario> findAllTiposDestinatarioParaFiltros() throws Exception;

	/**
	 * Eliminamos un rango de numeración no geografica.
	 * 
	 * @param rango RangoSerieNng
	 */
	void removeRango(RangoSerieNng rango);

	/**
	 * Obtiene el total de numeraciones asignadas por una clave de servicio.
	 * 
	 * @param clave servicio
	 * @return total
	 */
	Integer getTotalNumeracionAsignadaByClaveServicio(ClaveServicio clave);

	/**
	 * Devueve la lista de solicitudes NNG, con filtros.
	 * 
	 * @param pFiltrosSolicitud pFiltrosSolicitud
	 * @return lista de Solicitud
	 * @throws Exception Exception
	 */
	List<Solicitud> findAllSolicitudes(FiltroBusquedaSolicitudes pFiltrosSolicitud) throws Exception;

	/**
	 * Recupera el número de solicitudes NNG que cumplen los filtros dados.
	 * 
	 * @param pFiltrosSolicitud pFiltros filtros de busqueda
	 * @return número de solicitudes
	 * @throws Exception en caso de error.
	 */
	int findAllSolicitudesCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) throws Exception;

	/**
	 * Recupera el catálogo de tipos de solicitud NNG.
	 * 
	 * @return List
	 * @throws Exception en caso de error.
	 */
	List<TipoSolicitud> findAllTiposSolicitud() throws Exception;

	/**
	 * Recupera la lista de solicitudes de liberación en función de los filtros
	 * dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return lista de solicitudes de liberación filtrada
	 */
	List<SolicitudLiberacionNng> findAllSolicitudesLiberacion(FiltroBusquedaSolicitudes pFiltrosSolicitud);

	/**
	 * Recupera el número de solicitudes de liberación que cumplen los filtros
	 * dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return número de solicitudes de liberación
	 */
	int findAllSolicitudesLiberacionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud);

	/**
	 * Recupera la lista de solicitudes de liberación en función de los filtros
	 * dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return lista de solicitudes de liberación filtrada
	 */
	List<SolicitudLiberacionCancelacionNng> findAllSolicitudesLiberacionEspecificas(
			FiltroBusquedaSolicitudes pFiltrosSolicitud);

	/**
	 * Recupera el número de solicitudes de liberación que cumplen los filtros
	 * dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return número de solicitudes de liberación
	 */
	int findAllSolicitudesLiberacionEspecificasCount(FiltroBusquedaSolicitudes pFiltrosSolicitud);

	/**
	 * Méotodo que salva una solicitud asignación.
	 * 
	 * @param pSolicitud solicitud a salvar
	 * @return solicitud persistida
	 */
	SolicitudLiberacionNng saveSolicitudLiberacion(SolicitudLiberacionNng pSolicitud);

	/**
	 * Méotodo que salva una solicitud asignación.
	 * 
	 * @param pSolicitud solicitud a salvar
	 * @return solicitud persistida
	 */
	SolicitudLiberacionCancelacionNng saveSolicitudLiberacionCancelacion(SolicitudLiberacionCancelacionNng pSolicitud);

	/**
	 * Recupera una solicitud de liberación por su identificador.
	 * 
	 * @param pConsecutivo Identificador de la solicitud.
	 * @return SolicitudLiberacionNng
	 */
	SolicitudLiberacionNng getSolicitudLiberacionById(BigDecimal pConsecutivo);

	/**
	 * Recupera una solicitud de cancelación por su identificador.
	 * 
	 * @param pConsecutivo Identificador de la solicitud.
	 * @return SolicitudLiberacionNng
	 */
	SolicitudLiberacionCancelacionNng getSolicitudLiberacionCancelacionById(BigDecimal pConsecutivo);

	/**
	 * Recupera una Solicitud de Liberacion con todas sus dependencias cargadas:
	 * Lista de Liberaciones Solicitadas y Oficios.
	 * 
	 * @param pSolicitud Solicitud a cargar
	 * @return SolicitudLiberacionNg
	 */
	SolicitudLiberacionNng getSolicitudLiberacionEagerLoad(SolicitudLiberacionNng pSolicitud);

	/**
	 * Recupera una Solicitud de Liberacion con todas sus dependencias cargadas:
	 * Lista de Liberaciones Solicitadas y Oficios.
	 * 
	 * @param pSolicitud Solicitud a cargar
	 * @return SolicitudLiberacionNg
	 */
	SolicitudLiberacionCancelacionNng getSolicitudLiberacionCancelacionEagerLoad(
			SolicitudLiberacionCancelacionNng pSolicitud);

	/**
	 * Si es posible, restablece la numeración afectada por el trámite deshaciendo
	 * los cambios.
	 * 
	 * @param pSolicitud Solicitud de Liberación a Modififcar.
	 * @return PeticionCancelacion con la información del proceso de cancelación.
	 * @throws Exception en caso de error.
	 */
	PeticionCancelacion cancelSolicitudLiberacion(SolicitudLiberacionNng pSolicitud) throws Exception;

	/**
	 * Si es posible, restablece la numeración afectada por el trámite deshaciendo
	 * los cambios.
	 * 
	 * @param pSolicitud Solicitud de Liberación a Modififcar.
	 * @return PeticionCancelacion con la información del proceso de cancelación.
	 * @throws Exception en caso de error.
	 */
	PeticionCancelacion cancelSolicitudLiberacionCancelacion(SolicitudLiberacionCancelacionNng pSolicitud)
			throws Exception;

	/**
	 * Cancela una liberación.
	 * 
	 * @param pLibSol   Información de la liberación.
	 * @param pUseCheck Indica si es necesario validar la cancelación previamente.
	 * @return Objeto PeticionCancelacion con la información del proceso.
	 * @throws Exception en caso de error.
	 */
	PeticionCancelacion cancelLiberacion(LiberacionSolicitadaNng pLibSol, boolean pUseCheck) throws Exception;

	/**
	 * Cancela una liberación.
	 * 
	 * @param pLibSol   Información de la liberación.
	 * @param pUseCheck Indica si es necesario validar la cancelación previamente.
	 * @return Objeto PeticionCancelacion con la información del proceso.
	 * @throws Exception en caso de error.
	 */
	PeticionCancelacion cancelLiberacionCanelacion(LiberacionSolicitadaCancelacionNng pLibSol, boolean pUseCheck)
			throws Exception;

	/**
	 * Ejecuta las liberaciones solicitadas de una Solicitud de Liberación y
	 * actualiza el estado de la solicitud.
	 * 
	 * @param pSolicitud Información de la liberación
	 * @return Nueva instancia de la Solicitud de Liberación con los cambios
	 * @throws Exception en caso de error.
	 */
	SolicitudLiberacionNng applyLiberacionesSolicitadasYActualizaEstatusSolicitud(SolicitudLiberacionNng pSolicitud)
			throws Exception;

	/**
	 * Ejecuta las liberaciones solicitadas de una Solicitud de Liberación y
	 * actualización del estado de la solicitud.
	 * 
	 * @param pSolicitud Información de la liberación
	 * @return Nueva instancia de la Solicitud de Liberación con los cambios
	 * @throws Exception en caso de error.
	 */
	SolicitudLiberacionCancelacionNng applyLiberacionesCancelacionesSolicitadasYActualizaEstatusSolicitud(
			SolicitudLiberacionCancelacionNng pSolicitud) throws Exception;

	/**
	 * Ejecuta las liberaciones solicitadas de una Solicitud de Liberación.
	 * 
	 * @param pSolicitud Información de la liberación
	 * @return Nueva instancia de la Solicitud de Liberación con los cambios
	 * @throws Exception en caso de error.
	 */
	SolicitudLiberacionNng applyLiberacionesSolicitadas(SolicitudLiberacionNng pSolicitud) throws Exception;

	/**
	 * Ejecuta las liberaciones solicitadas de una Solicitud de Liberación.
	 * 
	 * @param pSolicitud Información de la liberación
	 * @return Nueva instancia de la Solicitud de Liberación con los cambios
	 * @throws Exception en caso de error.
	 */
	SolicitudLiberacionCancelacionNng applyLiberacionesCancelacionesSolicitadas(
			SolicitudLiberacionCancelacionNng pSolicitud) throws Exception;

	/**
	 * Recupera la lista de solicitudes de redistribución en función de los filtros
	 * dados.
	 * 
	 * @param pFiltrosSolicitud filtros de búsqueda
	 * @return lista de solicitudes de redistribución filtrada
	 */
	List<SolicitudRedistribucionNng> findAllSolicitudesRedistribucion(FiltroBusquedaSolicitudes pFiltrosSolicitud);

	/**
	 * Recupera el número de solicitudes de redistribucion que cumplen los filtros
	 * dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return número de solicitudes de redistribucion
	 */
	int findAllSolicitudesRedistribucionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud);

	/**
	 * Méotodo que salva una solicitud redistribución.
	 * 
	 * @param pSolicitud solicitudRedistribucion a crear
	 * @return SolicitudRedistribucionNng
	 */
	SolicitudRedistribucionNng saveSolicitudRedistribucion(SolicitudRedistribucionNng pSolicitud);

	/**
	 * Recupera una solicitud de redistribución por su identificador.
	 * 
	 * @param pConsecutivo Identificador de la solicitud.
	 * @return SolicitudRedistribucionNng
	 */
	SolicitudRedistribucionNng getSolicitudRedistribucionById(BigDecimal pConsecutivo);

	/**
	 * Recupera una Solicitud de redistribución con todas sus dependencias cargadas:
	 * Lista de Redistribuciones Solicitadas, Aplicadas y Oficios.
	 * 
	 * @param pSolicitud Solicitud a cargar
	 * @return SolicitudRedistribucionNng
	 */
	SolicitudRedistribucionNng getSolicitudRedistribucionEagerLoad(SolicitudRedistribucionNng pSolicitud);

	/**
	 * Obtiene todos los concesionarios que un proveedor tiene convenio para
	 * numeración no geográfica(el concesionario tiene ABC).
	 * 
	 * @param proveedor convenio
	 * @return lista concesionario
	 */
	List<Proveedor> findAllConcesionarioConvenio(Proveedor proveedor);

	/**
	 * Valida una numeracion. Si existen rango para esta los retorna.
	 * 
	 * @param clave         servicio
	 * @param sna           serie
	 * @param numeroInicial inicio
	 * @param numeroFinal   final
	 * @return lista rango
	 */
	List<RangoSerieNng> validateRango(BigDecimal clave, BigDecimal sna, String numeroInicial, String numeroFinal);

	/**
	 * Obtiene una serie por su PK (clave servicio y sna).
	 * 
	 * @param id serie
	 * @return serie
	 */
	SerieNng getSerieById(SerieNngPK id);

	/**
	 * Comprueba si una numeracion solicitada tiene rango asociados.
	 * 
	 * @param numeracionSolicitada NumeracionSolicitadaNng
	 * @return true/false
	 */
	boolean isNumeracionSolicitadaWithRangos(NumeracionSolicitadaNng numeracionSolicitada);

	/**
	 * Recupera la lista de Proveedores que pueden ser arrendatarios del proveedor
	 * indicado por parámetros. Los arrendatarios pueden ser:<br>
	 * - Todos los Concesionarios o Comercializadoras que tengan ABC definio<br>
	 * - Comercializadores sin ABC, pero con Convenio con algún Concesionario que sí
	 * tenga ABC
	 * 
	 * @param proveedor Proveedor solicitante de la lista de arrendatarios
	 * @return lista de Proveedores que pueden ser arrendatarios del proveedor
	 *         indicado
	 */
	List<Proveedor> findAllArrendatariosByAbc(Proveedor proveedor);

	/**
	 * Recupera la lista de Proveedores con los que el solicitante tiene convenios y
	 * que, además, tengan ABC.
	 * 
	 * @param pComercializador Proveedor Solicitante.
	 * @return lista de Proveedores con los que el solicitante tiene convenios y ABC
	 *         definido.
	 */
	List<Proveedor> findAllConcesionariosFromConveniosByAbc(Proveedor pComercializador);

	/**
	 * Ejecuta las redistribuciones solicitadas de una Solicitud de redistribución.
	 * 
	 * @param pSolicitud Información de la Cesión
	 * @return Nueva instancia de la Solicitud de redistribución con los cambios
	 * @throws Exception error
	 */
	SolicitudRedistribucionNng applyRedistribucionesSolicitadas(SolicitudRedistribucionNng pSolicitud) throws Exception;

	/**
	 * Si es posible, restablece la numeración afectada por el trámite deshaciendo
	 * los cambios.
	 * 
	 * @param pRedSol   RedistribucionSolicitadaNng a Modififcar.
	 * @param pUseCheck Indica si es necesario o no validar la cancelación de la
	 *                  redistribución
	 * @return PeticionCancelacion con la información del proceso de cancelación.
	 * @throws Exception en caso de error.
	 */
	PeticionCancelacion cancelRedistribucion(RedistribucionSolicitadaNng pRedSol, boolean pUseCheck) throws Exception;

	/**
	 * Si es posible, restablece la numeración afectada por el trámite deshaciendo
	 * los cambios.
	 * 
	 * @param pSolicitud Solicitud de Redistribución a Modififcar.
	 * @return PeticionCancelacion con la información del proceso de cancelación.
	 * @throws Exception en caso de error.
	 */
	PeticionCancelacion cancelSolicitudRedistribucion(SolicitudRedistribucionNng pSolicitud) throws Exception;

	/**
	 * Recupera la lista de objetos HistoricoRangoSerieNng con la información de los
	 * movimientos sobre los Rangos Serie NNG.
	 * 
	 * @param pFiltros Información de los filtros.
	 * @return List
	 */
	List<HistoricoRangoSerieNng> findAllHistoricActionsFromRangos(FiltroBusquedaHistoricoRangos pFiltros);

	/**
	 * Recupera el número de movimientos históricos en función de los filtros
	 * indicados.
	 * 
	 * @param pFiltros Información de los filtros.
	 * @return número de movimientos históricos
	 */
	int findAllHistoricActionsFromRangosCount(FiltroBusquedaHistoricoRangos pFiltros);

	/**
	 * Comprueba si una solictud tiene rangos.
	 * 
	 * @param solicitud solictud
	 * @return true/false
	 */
	boolean isSolicitudWithRangos(Solicitud solicitud);

	/**
	 * Obtiene todo los tipo de reporte.
	 * 
	 * @return TipoReporte
	 */
	List<TipoReporte> findAllTiposReporte();

	/**
	 * Valida un reporte de lineas activa no geografica.
	 * 
	 * @param fichero fichero
	 * @return reportes
	 * @throws Exception error
	 */
	RetornoProcesaFicheroReportesNng validarFicheroLineasActivas(File fichero) throws Exception;

	/**
	 * Salva una solicitud de lineas activas.
	 * 
	 * @param solicitud lineas activas
	 * @return solicitud
	 */
	SolicitudLineasActivasNng saveSolicitudLineasActivas(SolicitudLineasActivasNng solicitud);

	/**
	 * Valida un reporte de lineas activa no geografica.
	 * 
	 * @param fichero fichero
	 * @return reportes
	 * @throws Exception error
	 */
	RetornoProcesaFicheroReportesNng validarFicheroLineasActivasDet(File fichero) throws Exception;

	/**
	 * Valida un reporte de lineas activa de arrendatario.
	 * 
	 * @param fichero fichero
	 * @return reportes
	 * @throws Exception error
	 */
	RetornoProcesaFicheroReportesNng validarFicheroLineasArrendatario(File fichero) throws Exception;

	/**
	 * Guarda un reporte de linea activas de arrendatario.
	 * 
	 * @param reporte reporte
	 * @return reporte
	 */
	ReporteLineaArrendatarioNng saveLineaArrendatario(ReporteLineaArrendatarioNng reporte);

	/**
	 * Guarda los detalles del reporte de lineas del arrendatario.
	 * 
	 * @param listaDatos detalles
	 * @param id         reporte
	 */
	void saveDetLineaArrendatario(List<String> listaDatos, BigDecimal id);

	/**
	 * Valida un reporte de lineas arrendador.
	 * 
	 * @param fichero fichero
	 * @return reportes
	 * @throws Exception error
	 */
	RetornoProcesaFicheroReportesNng validarFicheroLineasArrendada(File fichero) throws Exception;

	/**
	 * Guarda un reporte de linea activas de arrendador.
	 * 
	 * @param reporte reporte
	 * @return reporte
	 */
	ReporteLineaArrendadorNng saveLineaArrendada(ReporteLineaArrendadorNng reporte);

	/**
	 * Guarda los detalles del reporte de lineas del arrendatario.
	 * 
	 * @param listaDatos detalles
	 * @param id         reporte
	 */
	void saveDetLineaArrendada(List<String> listaDatos, BigDecimal id);

	/**
	 * Guarda un reporte de linea activas detallada.
	 * 
	 * @param reporte reporte
	 * @return reporte
	 */
	ReporteLineaActivaDetNng saveLineaActivaDet(ReporteLineaActivaDetNng reporte);

	/**
	 * Guarda los detalles del reporte de lineas activas detallado.
	 * 
	 * @param listaDatos detalles
	 * @param id         reporte
	 */
	void saveDetLineaActivaDet(List<String> listaDatos, BigDecimal id);

	/**
	 * Guarda un reporte de linea activas.
	 * 
	 * @param lineaActiva reporte
	 * @return reporte
	 */
	ReporteLineaActivaNng saveLineaActiva(ReporteLineaActivaNng lineaActiva);

	/**
	 * Guarda los detalles del reporte de lineas activas.
	 * 
	 * @param listaDatos detalles
	 * @param id         reporte
	 */
	void saveDetalleLineaActiva(List<String> listaDatos, BigDecimal id);

	/**
	 * Obtiene los detalles de los reportes de lineas activas.
	 * 
	 * @param filtro busqueda
	 * @return lista detalles
	 */
	List<DetalleReporteNng> findAllDetalleReporte(FiltroBusquedaLineasActivas filtro);

	/**
	 * Obtiene el total de detalles de los reportes de lineas activas.
	 * 
	 * @param filtro busqueda
	 * @return total
	 */
	int findAllDetalleReporteCount(FiltroBusquedaLineasActivas filtro);

	/**
	 * Genera un fichero excel con los filtros de una cosulta de lineas activas.
	 * 
	 * @param filtro busqueda
	 * @return fichero
	 * @throws Exception error
	 */
	InputStream getExportConsultaLineaActiva(FiltroBusquedaLineasActivas filtro) throws Exception;

	/**
	 * Obtiene los detalles de un reporte de lineas arrendadas.
	 * 
	 * @param idReporte reporte
	 * @param first     pagina
	 * @param pageSize  filas
	 * @return detalles
	 */
	List<DetalleLineaArrendadorNng> findAllDetLineaArrendadaByReporte(BigDecimal idReporte, int first, int pageSize);

	/**
	 * Obtiene los detalles de un reporte de lineas del arrendatario.
	 * 
	 * @param idReporte reporte
	 * @param first     pagina
	 * @param pageSize  filas
	 * @return detalles
	 */
	List<DetalleLineaArrendatarioNng> findAllDetLineaArrendatarioByReporte(BigDecimal idReporte, int first,
			int pageSize);

	/**
	 * Obtiene el total de la numeracion asignada por serie por clave de servicio y
	 * proveedor.
	 * 
	 * @param claveServicio clave
	 * @param proveedor     pst
	 * @return total
	 */
	Integer getNumeracionAsignadaSerie(ClaveServicio claveServicio, Proveedor proveedor);

	/**
	 * Obtiene el total de la numeracion asignada por rango por clave de servicio y
	 * proveedor.
	 * 
	 * @param claveServicio clave
	 * @param proveedor     pst
	 * @return total
	 */
	Integer getNumeracionAsignadaRango(ClaveServicio claveServicio, Proveedor proveedor);

	/**
	 * Obtiene el total de la numeracion asignada por especifica por clave de
	 * servicio y proveedor.
	 * 
	 * @param claveServicio clave
	 * @param proveedor     pst
	 * @return total
	 */
	Integer getNumeracionAsignadaEspecifica(ClaveServicio claveServicio, Proveedor proveedor);

	/**
	 * Obtiene el total de la numeracion asignada por serie por clave de servicio y
	 * proveedor.
	 * 
	 * @param claveServicio clave
	 * @param proveedor     pst
	 * @param idReporte     reporte
	 * @return total
	 */
	Integer getNumeracionActivaSerie(ClaveServicio claveServicio, Proveedor proveedor, BigDecimal idReporte);

	/**
	 * Obtiene el total de la numeracion asignada por rango por clave de servicio y
	 * proveedor.
	 * 
	 * @param claveServicio clave
	 * @param proveedor     pst
	 * @param idReporte     reporte
	 * @return total
	 */
	Integer getNumeracionActivaRango(ClaveServicio claveServicio, Proveedor proveedor, BigDecimal idReporte);

	/**
	 * Obtiene el total de la numeracion asignada por rango por especifica de
	 * servicio y proveedor.
	 * 
	 * @param claveServicio clave
	 * @param proveedor     pst
	 * @param idReporte     reporte
	 * @return total
	 */
	Integer getNumeracionActivaEspecifica(ClaveServicio claveServicio, Proveedor proveedor, BigDecimal idReporte);

	/**
	 * Obtiene el total de la numeracion asignada por rango por serie de servicio y
	 * proveedor.
	 * 
	 * @param claveServicio clave
	 * @param proveedor     pst
	 * @param idReporte     reporte
	 * @return total
	 */
	Integer getNumeracionActivaDetSerie(ClaveServicio claveServicio, Proveedor proveedor, BigDecimal idReporte);

	/**
	 * Obtiene el total de la numeracion asignada por rango por rango de servicio y
	 * proveedor.
	 * 
	 * @param claveServicio clave
	 * @param proveedor     pst
	 * @param idReporte     reporte
	 * @return total
	 */
	Integer getNumeracionActivaDetRango(ClaveServicio claveServicio, Proveedor proveedor, BigDecimal idReporte);

	/**
	 * Obtiene el total de la numeracion asignada por rango por rango de servicio y
	 * proveedor.
	 * 
	 * @param claveServicio clave
	 * @param proveedor     pst
	 * @param idReporte     reporte
	 * @return total
	 */
	Integer getNumeracionActivaDetEspecifica(ClaveServicio claveServicio, Proveedor proveedor, BigDecimal idReporte);

	/**
	 * Genera el analis de la numeracion de un proveedor.
	 * 
	 * @param proveedor               Información del Proveedor.
	 * @param numeracionesSolicitadas Información de las numeraciones solicitadas.
	 * @return InputStream fichero
	 * @throws Exception en caso de error.
	 */
	InputStream generarAnalisisNumeracion(Proveedor proveedor, List<NumeracionSolicitadaNng> numeracionesSolicitadas)
			throws Exception;

	/**
	 * Genera el analis de la numeracion de un proveedor.
	 * 
	 * @param proveedor               Información del Proveedor.
	 * @param numeracionesSolicitadas Información de las numeraciones solicitadas.
	 * @return InputStream fichero
	 * @throws Exception en caso de error.
	 * @author MAVO
	 */
	InputStream generarAnalisisNumeracionBloque(Proveedor proveedor,
			List<NumeracionSolicitadaNngBloque> numeracionesSolicitadas) throws Exception;

	/**
	 * Obtiene el historico de las series NNG.
	 * 
	 * @param pFiltros busqueda
	 * @return historico
	 */
	List<HistoricoSerieNng> findAllHistoricoSeries(FiltroBusquedaHistoricoSeries pFiltros);

	/**
	 * Obtiene total de historicos de las series NNG.
	 * 
	 * @param pFiltros busqueda
	 * @return total
	 */
	int findAllHistoricoSeriesCount(FiltroBusquedaHistoricoSeries pFiltros);

	/**
	 * Genera un fichero excel con los filtros de una cosulta de historico de
	 * series.
	 * 
	 * @param filtro busqueda
	 * @return fichero
	 * @throws Exception error
	 */
	InputStream getExportHistoricoSeries(FiltroBusquedaHistoricoSeries filtro) throws Exception;

	/**
	 * Obtiene las numeraciones asignadas por la solicitud de asignacion.
	 * 
	 * @param solicitud asignacion
	 * @return neraciones asignadas
	 */
	List<NumeracionAsignadaNng> findAllNumeracionAsignadaBySolicitud(SolicitudAsignacionNng solicitud);

	/**
	 * Obtiene las numeraciones asignadas por la solicitud de asignacion.
	 * 
	 * @param solicitud asignacion
	 * @return neraciones asignadas
	 * @author MAVO
	 */
	List<NumeracionAsignadaNngBloque> findAllNumeracionAsignadaBySolicitudBloque(
			SolicitudAsignacionBloqueNng solicitud);

	/**
	 * Obtiene las numeraciones asignadas por la solicitud de asignacion.
	 * 
	 * @param solicitud asignacion
	 * @return neraciones asignadas
	 * @Autor Lui Almazan 22/05/2023
	 */
	List<CatClaveServicio> findAllCatClaveServicioBySolicitud(SolicitudClaveServicioNng solicitud);

	/**
	 * Recupera una solicitud de clave servicio por su identificador.
	 * 
	 * @param pConsecutivo Identificador de la solicitud.
	 * @return SolicitudClaveServicioNng
	 */
	SolicitudClaveServicioNng getSolicitudClaveServicioById(BigDecimal pConsecutivo);

	/***
	 * Método para obtener un registro de clasificación archivistica por el campo de
	 * clave_tramite
	 * 
	 * @param claveTramite: Cadena que tiene la clave del tramite
	 *                      (H3101,H3102,H3103, etc)
	 * @return registro encontrado
	 */
	ClasificacionArchivistica getClasificacionArchivisticaByClaveTramite(String claveTramite) throws Exception;

	/**
	 * Método para obtener todas las clasificaciones archivisticas del catálogo
	 * 
	 * @return List: Lista de registros encontrados
	 * @throws Exception
	 */
	List<ClasificacionArchivistica> findAllClasificacionesArchivisticas() throws Exception;

	/**
	 * Recupera una solicitud de clave servicio por su identificador.
	 * 
	 * @param pConsecutivo Identificador de la solicitud.
	 * @return SolicitudClaveServicioNng
	 */
	SolicitudClaveServicioNng getSolicitudClaveServicioByClave(BigDecimal clave);

	/**
	 * Recupera el número de solicitudes de reportes de utilizacion NNG que cumplen
	 * los filtros dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return número de solicitudes de reportes de utilizacion
	 */
	int findAllSolicitudesReportesUtilizacionCount(FiltroReportesUtilizacion pFiltrosSolicitud);

	/**
	 * Recupera la lista de solicitudes de reportes de utilización NNG en función de
	 * los filtros dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return lista de solicitudes de reportes de utilización filtrada
	 */
	List<SolicitudProvistaNng> findAllSolicitudesReportesUtilizacion(FiltroReportesUtilizacion pFiltrosSolicitud);

	/**
	 * Recupera una Solicitud de reportes utilizacion Nng con todas sus dependencias
	 * cargadas.
	 * 
	 * @param idSolicitud id de la solicitud
	 * @return SolicitudProvistaNng
	 */
	SolicitudProvistaNng getSolicitudNngRuById(BigDecimal idSolicitud) throws Exception;

	/**
	 * Méotodo que salva una solicitud de reporte de utilizacion Nng.
	 * 
	 * @param pSolicitud solicitud a salvar
	 * @return SolicitudProvistaNng
	 */
	SolicitudProvistaNng saveSolicitudRu(SolicitudProvistaNng pSolicitud) throws Exception;

	/**
	 * Recupera una Solicitud de reportes util CPSI con todas sus dependencias
	 * cargadas.
	 * 
	 * @param pSolicitud Solicitud a cargar
	 * @return SolicitudProvistaNng
	 */
	SolicitudProvistaNng getSolicitudReporteUtilEagerLoad(SolicitudProvistaNng pSolicitud);

	/**
	 * Recupera una Solicitud de reportes utilizacion Nng con todas sus dependencias
	 * cargadas.
	 * 
	 * @param idSolicitud id de la solicitud
	 * @return SolicitudRuProvistaNng
	 */
	SolicitudRuProvistaNng getSolicitudNngRuProvistaById(BigDecimal idSolicitud) throws Exception;

	/**
	 * Méotodo que salva una solicitud de reporte de utilizacion Ng.
	 * 
	 * @param pSolicitud solicitud a salvar
	 * @return SolicitudRuProvistaNng
	 */
	SolicitudRuProvistaNng saveSolicitudRuProvista(SolicitudRuProvistaNng pSolicitud) throws Exception;

	/**
	 * Recupera una Solicitud de reportes util numeración nacional con todas sus
	 * dependencias cargadas.
	 * 
	 * @param pSolicitud Solicitud a cargar
	 * @return SolicitudRuProvistaNng
	 */
	SolicitudRuProvistaNng getSolicitudReporteUtilProvistaEagerLoad(SolicitudRuProvistaNng pSolicitud);

	/**
	 * Recupera el número de solicitudes de reportes de utilizacion NNG que cumplen
	 * los filtros dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return número de solicitudes de reportes de utilizacion
	 */
	int findAllSolicitudesReportesUtilizacionBloqueCount(FiltroReportesUtilizacion pFiltrosSolicitud);

	/**
	 * Recupera la lista de solicitudes de reportes de utilización NNG en función de
	 * los filtros dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return lista de solicitudes de reportes de utilización filtrada
	 */
	List<SolicitudReportesUtilNng> findAllSolicitudesReportesUtilizacionBloque(
			FiltroReportesUtilizacion pFiltrosSolicitud);

	/**
	 * Recupera una Solicitud de reportes utilizacion Nng con todas sus dependencias
	 * cargadas.
	 * 
	 * @param idSolicitud id de la solicitud
	 * @return SolicitudReportesUtilNng
	 */
	SolicitudReportesUtilNng getSolicitudNngRuBloqueById(BigDecimal idSolicitud) throws Exception;

	/**
	 * Méotodo que salva una solicitud de reporte de utilizacion Nng.
	 * 
	 * @param pSolicitud solicitud a salvar
	 * @return SolicitudReportesUtilNng
	 */
	SolicitudReportesUtilNng saveSolicitudRuBloque(SolicitudReportesUtilNng pSolicitud) throws Exception;

	/**
	 * Recupera una Solicitud de reportes util numeración nacional con todas sus
	 * dependencias cargadas.
	 * 
	 * @param pSolicitud Solicitud a cargar
	 * @return SolicitudReportesUtilNng
	 */
	SolicitudReportesUtilNng getSolicitudReporteUtilBloqueEagerLoad(SolicitudReportesUtilNng pSolicitud);

	/**
	 * Recupera la lista de solicitudes de reportes de utilizacion en función de los
	 * filtros dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return lista de solicitudes de reportes de utilizacion filtrada
	 */
	List<SolicitudRuEspecificosNng> findAllSolicitudesReportesUtilizacionEspecificos(
			FiltroReportesUtilizacion pFiltrosSolicitud);

	/**
	 * Recupera el número de solicitudes de reporte de utilizacion que cumplen los
	 * filtros dados.
	 * 
	 * @param pFiltrosSolicitud filtros de busqueda
	 * @return número de solicitudes de reportes de utilizacion
	 */
	int findAllSolicitudesReportesUtilizacionEspecificosCount(FiltroReportesUtilizacion pFiltrosSolicitud);

	/**
	 * Recupera una Solicitud de reportes util numeración nacional con todas sus
	 * dependencias cargadas.
	 * 
	 * @param pSolicitud Solicitud a cargar
	 * @return SolicitudRuProvistaNng
	 */
	SolicitudRuEspecificosNng getSolicitudReporteUtilEspecificoEagerLoad(SolicitudRuEspecificosNng pSolicitud);

	/**
	 * Méotodo que obtiene una solicitud de reportes específicos de numeros no
	 * geograficos.
	 * 
	 * @param solicitud a guardar
	 * @return solicitud obtenida
	 */
	SolicitudRuEspecificosNng saveSolicitudEspecificosNng(SolicitudRuEspecificosNng pSolicitud) throws Exception;

	/**
	 * Méotodo que obtiene una solicitud de reportes específicos de numeros no
	 * geograficos.
	 * 
	 * @param id de la solicitud a obtener
	 * @return solicitud obtenida
	 */
	SolicitudRuEspecificosNng getSolicitudEspecificosNngById(BigDecimal pConsecutivo) throws Exception;

	/**
	 * Comprueba si existe un rango con los parámetros indicados para numeraciones
	 * NNG
	 * 
	 * @param pClaveServicio Clave de Servicio
	 * @param pSna           Identificador de Serie.
	 * @param pNumInicial    Inicio de Rango.
	 * @param pAsignatario   Asignatario del Rango.
	 * @return True si el rango existe.
	 */
	boolean existeRangoSerieNng(BigDecimal pClaveServicio, BigDecimal pSna, String pNumInicial, Proveedor pAsignatario);

	/**
	 * Devuelve un rango asignado a una serie en función del Sna y Numero Inicial
	 * para numeraciones NNG.
	 * 
	 * @param pClaveServicio Clave de Servicio
	 * @param pSna           Identificador de Serie
	 * @param pNumInicial    Número Inicial
	 * @param pAsignatario   Proveedor Asignatario del Rango
	 * @return RangoSerie
	 * @throws Exception en caso de error.
	 */
	RangoSerieNng getRangoSerieNng(BigDecimal pClaveServicio, BigDecimal pSna, String pNumInicial,
			Proveedor pAsignatario) throws Exception;

	/**
	 * Obtiene las solicitudes de ntegración CIR no geagraficas.
	 * 
	 * @param filtros busqueda
	 * @return lista solicitudes
	 * @throws Exception error
	 */
	List<SolicitudIntegracionCIR> findAllSolicitudesIntegraBloque(FiltroBusquedaSolicitudes filtros) throws Exception;

	/**
	 * Obiente el numero de solicitudes de integración CIR no geagraficas.
	 * 
	 * @param filtros busqueda
	 * @return total
	 * @throws Exception error
	 */
	Integer findAllSolicitudesIntegraBloqueCount(FiltroBusquedaSolicitudes filtros) throws Exception;

	/**
	 * Obtiene las solicitudes de ntegración CIR no geagraficas.
	 * 
	 * @param filtros busqueda
	 * @return lista solicitudes
	 * @throws Exception error
	 */
	List<SolicitudIntegracionCIR> findAllSolicitudesIntegraEspecifica(FiltroBusquedaSolicitudes filtros)
			throws Exception;

	/**
	 * Obiente el numero de solicitudes de ntegración CIR no geagraficas.
	 * 
	 * @param filtros busqueda
	 * @return total
	 * @throws Exception error
	 */
	Integer findAllSolicitudesIntegraEspecíficaCount(FiltroBusquedaSolicitudes filtros) throws Exception;

	/**
	 * Guarda una solicitud CIR de cambio de ido o ida de tipo bloque o específica
	 * 
	 * @param solicitud SolicitudIntegracionCIR
	 * @return solicitud
	 * @author MAVO
	 */
	SolicitudIntegracionCIR saveSolicitudCIR(SolicitudIntegracionCIR solicitud) throws Exception;

	/**
	 * Guarda una solicitud de cambio de ido no geograficade tipo Bloque
	 * 
	 * @param solicitud SolicitudIntegracionCIR
	 * @return solicitud
	 * @author MAVO
	 */
	SolicitudIntegracionCIR saveSolicitudCambioIdoBloque(SolicitudIntegracionCIR solicitud) throws Exception;

	/**
	 * Recupera una Solicitud de Cambio de Ido NNG Bloquecon todas sus dependencias
	 * cargadas: Lista de Numeraciones por cambiar, Rangos a cambiar y Oficios.
	 * 
	 * @param pSolicitud solicitud
	 * @return solicitud
	 * @author MAVO
	 */
	SolicitudIntegracionCIR getSolicitudCambioIdoBloqueEagerLoad(SolicitudIntegracionCIR pSolicitud) throws Exception;

	/**
	 * Método que permite obtener el listado de códigos filtrado por proveedor y por
	 * tipo
	 * 
	 * @param idProveedor identificador del proveedor al que pertenecen los códigos
	 * @param tipoCodigo  tipo de código a buscar
	 * @return listado de códigos encontrados
	 * @throws Exception
	 */
	List<CatalogoCodigosPst> findCodigosPstByIdProveedorAndTipo(BigDecimal idProveedor, BigDecimal tipoIdo)
			throws Exception;

	/**
	 * Método que permite registrar en la base de datos las integraciones
	 * solicitadas
	 * 
	 * @param listaIntegracionesSolicitadas listado de integraciones a guardar en la
	 *                                      BD
	 * @return regresa la lista de solicitudes integradas ya con sus identificadores
	 * @throws Exception
	 */
	List<IntegracionCIRSolicitadosNng> saveIntegracionesSolicitadas(
			List<IntegracionCIRSolicitadosNng> listaIntegracionesSolicitadas) throws Exception;

	/**
	 * Método que permite guardar una integración solicitada
	 * 
	 * @param integracion a guardar
	 * @return regresa la integración actualizada
	 * @throws Exception
	 */
	IntegracionCIRSolicitadosNng saveIntegracionSolicitada(IntegracionCIRSolicitadosNng integracion) throws Exception;

	/**
	 * Método que recupera el proveedor al que pertenece el identificador del código
	 * PST
	 * 
	 * @param idCodigoPst identificador del código seleccionado al que se desea
	 *                    cambiar la numeración
	 * @return proveedor del código seleccionado
	 */
	Proveedor getProveedorByIdCodigo(int idCodigoPst);

	/**
	 * Método que recupera la lista de códigos de la agrupación a la que pertenece
	 * un proveedor
	 * 
	 * @param proveedor deseado
	 * @return lista de códigos de la agrupación
	 */
	List<CatalogoCodigosPst> getListaIdosAgrupada(Proveedor proveedor);

	/**
	 * Método que recupera la lista de códigos IDA de la agrupación a la que
	 * pertenece un proveedor
	 * 
	 * @param proveedor deseado
	 * @return lista de códigos de la agrupación
	 */
	List<CatalogoCodigosPst> getListaIdasAgrupada(Proveedor proveedor);

	/**
	 * Obtiene todas las integraciones solicitadas en una solicitud
	 * 
	 * @param idSolicitud
	 * @return listado de integraciones solicitadas
	 */
	List<IntegracionCIRSolicitadosNng> findIntegracionesSolicitadasBySolicitud(BigDecimal idSolicitud) throws Exception;
	
	/**
	 * Método que permite obtener los datos de una integración solicitada por su ID
	 * @param id número único de una solicitud de integración
	 * @return Objeto con los datos de una integración solicitada
	 * @throws Exception error 
	 */
	IntegracionCIRSolicitadosNng getIntegracionSolicitadaById(BigDecimal id) throws Exception;

	/**
	 * Método que permite cambiar el estatus a cancelada una integración CIR NNG de
	 * una solicitud
	 * 
	 * @param integracion cambiar de estatus a cancelada
	 * @return regresa un objeto petición para conocer el estatus de la operación
	 * @throws Exception
	 */
	PeticionCancelacion eliminaIntegracionSolicitadaNng(IntegracionCIRSolicitadosNng integracion) throws Exception;

	/**
	 * Método que permite consultar un código de pst por su identificador
	 * 
	 * @param idenntificador del código
	 * @return código en el objeto completo
	 * @throws Exception
	 */
	CatalogoCodigosPst getCodigoById(BigDecimal id) throws Exception;

    /**
     * Método para obtener un codigo por su id
     * @param id Identificador del codigo
     * @return codigo encontrado
     * @throws Exception
     */
    CatalogoCodigosPst getCodigoPstByIdAndFetIsNotNull(BigDecimal id)throws Exception;

	/**
	 * Método que obtiene los datos de las solicitudes de cambio de ido NN pero con
	 * un objeto especifico que se utiliza en el front
	 * 
	 * @param pFiltrosSolicitud Objeto con los fitros que provienen de la tabla del
	 *                          front
	 * @return List<DetalleConsultaAsignacionMNC> lista de objetos con la
	 *         información de las solicitudes encontrada
	 * @throws Exception
	 */
	List<DetalleConsultaCambioRedEspNng> findAllSolicitudesCambioConRedEsp(
			FiltroBusquedaSolicitudesRedistNng pFiltrosSolicitud) throws Exception;

	/**
	 * Método que obtiene el dato de la cantidad de solicitudes de cambio de ido NN
	 * 
	 * @param pFiltrosSolicitud Objeto con los fitros que provienen de la tabla del
	 *                          front
	 * @return int cantidad de solicitudes encontradas
	 * @throws Exception
	 */
	int findAllSolicitudesCambioConRedEspCount(FiltroBusquedaSolicitudesRedistNng pFiltrosSolicitud) throws Exception;

	/**
	 * Método para obtener un registro de solicitud por id
	 * 
	 * @param pConsecutivo Identificador por el que se hace la busqueda
	 * @return registro encontrado
	 */
	SolicitudIntegracionCIRRedEspNng getSolicitudIntegracionConcesionarioRedEspById(BigDecimal pConsecutivo);

	/**
	 * Método para obtener el registro de una solicitud por su id cargando tambien
	 * las numeraciones solicitadas y los oficios
	 * 
	 * @param pConsecutivo Identificador de la solicitud
	 * @return registro encontrado en forma de objeto SolicitudIntegracionCIRRedEspNng
	 */
	SolicitudIntegracionCIRRedEspNng getSolicitudCambioConRedEspNngById(BigDecimal pConsecutivo);

	/**
	 * Método para guardar una solicitud de SolicitudIntegracionCIRRedEspNng
	 * 
	 * @param pSolicitud, objeto con la información de la solicitud
	 * @return objeto SolicitudIntegracionCIRRedEspNng guardado
	 */
	SolicitudIntegracionCIRRedEspNng saveSolicitudConRedEspNng(SolicitudIntegracionCIRRedEspNng pSolicitud);

	/**
	 * Método para hacer la cancelación de una solicitud de cambio de concesionario
	 * de red para NNG Especifica
	 * 
	 * @param idSolicitud: Identificador de la solicitud
	 * @return cadena/string con error en caso de haberlo
	 * @throws Exception
	 */
	String cancelarSolicitudCambioRedEspNng(BigDecimal idSolicitud) throws Exception;

	/**
	 * Si es posible, restablece la numeración afectada por el trámite deshaciendo
	 * los cambios.
	 * 
	 * @param pRedSol   IntegracionCIRSolicitadosRedEspNng a Modififcar.
	 * @param pUseCheck Indica si es necesario o no validar la cancelación de la
	 *                  redistribución
	 * @return PeticionCancelacion con la información del proceso de cancelación.
	 * @throws Exception en caso de error.
	 */
	PeticionCancelacion cancelRedistribucion(IntegracionCIRSolicitadosRedEspNng pRedSol, boolean pUseCheck)
			throws Exception;

	/**
	 * Método para aplicar las redistribuciones de cambio de concesionario de red
	 * @param pSolicitud
	 * @return SolicitudIntegracionCIRRedEspNng
	 * @throws Exception
	 */
	SolicitudIntegracionCIRRedEspNng applyRedistribucionesSolicitadas(SolicitudIntegracionCIRRedEspNng pSolicitud) throws Exception;

	/**
	 * Método para aplicar las redistribuciones de cambio de concesionario de red y cambiar el estado de la solicitud
	 * @param pSolicitud
	 * @return SolicitudIntegracionCIRRedEspNng
	 * @throws Exception
	 */
	SolicitudIntegracionCIRRedEspNng applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(SolicitudIntegracionCIRRedEspNng pSolicitud) throws Exception;

    /**
     * Método para obtener la lista de concesionarios de red que se ocupan en la redistribución para numeraciones no geograficas
     * @param idPstConvenio Identificador del proveedor/solicitante al que se le buscan los concesionarios
     * @return List<DTOConcesionarioRedistribucion> Lista encontrada
     */
    List<DTOConcesionarioRedistribucion> findAllConcesionariosParaRedistribucionNng(BigDecimal idPstConvenio);

    /**
     * Método para obtener la lista de IDO concesionario de red que se ocupan en la redistribución para numeraciones no geograficas
     * @param idPstConvenio Identificador del proveedor/solicitante al que se le buscan los IDO de los concesionarios
     * @param idPstConcesionario Identificador del concesionario por el que se buscan los IDO´s
     * @return List<DTOIdoRedistribucion> Lista encontrada
     */
    List<DTOIdoRedistribucion> findAllIdoConcesionariosParaRedistribucionNng(BigDecimal idPstConvenio, BigDecimal idPstConcesionario);

    /**
     * Método para obtener la lista de convenios que se tienen por concesionario y por comercializador
     * @param comercializador Objeto del proveedor/solicitante al que se le buscan los convenios.
     * @param concesionario Objeto del concesionario por el que se buscan los convenios
     * @return List<DTOIdoRedistribucion> Lista encontrada
     */
    List<ProveedorConvenio> findConveniosByComercializadorAndConcesionario(Proveedor concesionario, Proveedor comercializador);

    /**
	 * Método para cancelar una solicitud de clave de servicio
	 * @param idSolicitud identificador de la solicitud
	 * @return mensaje en caso de error
	 * @throws Exception
	 */
	String cancelarSolicitudClaveServicio(BigDecimal idSolicitud) throws Exception;

	/**
	 * Método para guardar una solicitud de SolicitudIntegracionCIRRedBloNng
	 * 
	 * @param pSolicitud, objeto con la información de la solicitud
	 * @return objeto SolicitudIntegracionCIRRedBloNng guardado
	 */
	SolicitudIntegracionCIRRedBloNng saveSolicitudConRedBloNng(SolicitudIntegracionCIRRedBloNng pSolicitud);

	/**
	 * Método que obtiene los datos de las solicitudes de cambio de concesionario NNG pero con
	 * un objeto especifico que se utiliza en el front
	 * 
	 * @param pFiltrosSolicitud Objeto con los fitros que provienen de la tabla del
	 *                          front
	 * @return List<DetalleConsultaAsignacionMNC> lista de objetos con la
	 *         información de las solicitudes encontrada
	 * @throws Exception
	 */
	List<DetalleConsultaCambioRedBloNng> findAllSolicitudesCambioConRedBlo(
			FiltroBusquedaSolicitudesRedistNng pFiltrosSolicitud) throws Exception;

	/**
	 * Método que obtiene el dato de la cantidad de solicitudes de cambio de concesionario NNG
	 * 
	 * @param pFiltrosSolicitud Objeto con los fitros que provienen de la tabla del
	 *                          front
	 * @return int cantidad de solicitudes encontradas
	 * @throws Exception
	 */
	int findAllSolicitudesCambioConRedBloCount(FiltroBusquedaSolicitudesRedistNng pFiltrosSolicitud)
			throws Exception;

	/**
	 * Método para obtener el registro de una solicitud por su id cargando tambien
	 * las numeraciones solicitadas y los oficios
	 * 
	 * @param pConsecutivo Identificador de la solicitud
	 * @return registro encontrado en forma de objeto SolicitudIntegracionCIRRedBloNng
	 */
	SolicitudIntegracionCIRRedBloNng getSolicitudCambioConRedBloNngById(BigDecimal pConsecutivo);

	/**
	 * Si es posible, restablece la numeración afectada por el trámite deshaciendo
	 * los cambios.
	 * 
	 * @param pRedSol   IntegracionCIRSolicitadosRedBloNng a Modififcar.
	 * @param pUseCheck Indica si es necesario o no validar la cancelación de la
	 *                  redistribución
	 * @return PeticionCancelacion con la información del proceso de cancelación.
	 * @throws Exception en caso de error.
	 */
	PeticionCancelacion cancelRedistribucion(IntegracionCIRSolicitadosRedBloNng pRedSol, boolean pUseCheck)
			throws Exception;

	/**
	 * Método para aplicar las redistribuciones de cambio de concesionario de red
	 * @param pSolicitud
	 * @return SolicitudIntegracionCIRRedBloNng
	 * @throws Exception
	 */
	SolicitudIntegracionCIRRedBloNng applyRedistribucionesSolicitadas(SolicitudIntegracionCIRRedBloNng pSolicitud) throws Exception;

	/**
	 * Método para aplicar las redistribuciones de cambio de concesionario de red y cambiar el estado de la solicitud
	 * @param pSolicitud
	 * @return SolicitudIntegracionCIRRedBloNng
	 * @throws Exception
	 */
	SolicitudIntegracionCIRRedBloNng applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(SolicitudIntegracionCIRRedBloNng pSolicitud) throws Exception;
    /**
     * Obtiene el conteo de los rangos asignados por filtro tomaando la aprupación en lugar de PST
     * @param filtro
     * @return rangos
     */
    int findAllRangosAsignadosByFiltroAndAgrupacionCount(FiltroBusquedaRangos pFiltros);

	void saveOrUpdateCesionesSolicitadas(CesionSolicitadaNng redistribucionSolicitada);

     
}
