package mx.ift.sns.negocio.nng;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.nng.ICambioConcesionarioRedBloSolicitadoDAO;
import mx.ift.sns.dao.nng.ICambioConcesionarioRedEspSolicitadoDAO;
import mx.ift.sns.dao.nng.ICesionSolicitadaNngDao;
import mx.ift.sns.dao.solicitud.IClasificacionArchivisticaDao;
import mx.ift.sns.modelo.cauto.CatClaveServicio;
import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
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
import mx.ift.sns.modelo.ng.RedistribucionSolicitadaNg;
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
import mx.ift.sns.negocio.ConfiguracionFacade;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.cauto.ICatClaveService;
import mx.ift.sns.negocio.centrales.ICentralesService;
import mx.ift.sns.negocio.ng.IGenerarAnalisisNumeracion;
import mx.ift.sns.negocio.ng.IValidacionFicheroReportes;
import mx.ift.sns.negocio.oficios.IOficiosService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Servicio de numeracion no geografica.
 */
@Stateless(name = "NumeracionNoGeograficaFacade", mappedName = "NumeracionNoGeograficaFacade")
@Remote(INumeracionNoGeograficaFacade.class)
public class NumeracionNoGeograficaFacade extends ConfiguracionFacade implements INumeracionNoGeograficaFacade {

	/** Logger de la clase. */
	private static final Logger LOGGER = LoggerFactory.getLogger(NumeracionNoGeograficaFacade.class);

	/** Servicio de Solicitudes NNG. */
	@EJB
	private ISolicitudesNngService solicitudesNngService;

	/** Servicio de Solicitudes NNG. */
	@EJB
	private ICatClaveService catclaveService;

	/** Servicio Generar Analis. */
	@EJB
	private IGenerarAnalisisNumeracion generarAnalisisService;

	/** Servicio de Proveedores. */
	@EJB
	private IProveedoresService proveedoresService;

	/** Servicio Centrales. */
	@EJB
	private ICentralesService centralesService;

	/** Servicio de Series NNG. */
	@EJB
	private ISeriesNngService seriesNngService;

	/** Service de Claves de Servicio. */
	@EJB
	private IClaveServicioService claveServicioService;

	/** Service de Claves de Servicio. */
	@EJB
	private ISolicitudClaveServicio solicitudClaveServicio;

	/** Service de Oficios. */
	@EJB
	private IOficiosService oficiosService;

	/** Service de Oficios. */
	@EJB
	private IOficiosService solNngServicio;

	/** Service de Reportes. */
	@EJB
	private IReportesNngService reportesService;

	/** Servicio de Validacion de archivo. */
	@EJB
	private IValidacionFicheroReportes validadorReportes;

	/** DAO de clasificacion archivistica. */
	@Inject
	private IClasificacionArchivisticaDao clasificacionArchivisticaDao;

	/** DAO de Cambio de concesionario de red especifica. */
	@Inject
	private ICambioConcesionarioRedEspSolicitadoDAO cambioConcesionarioRedEspSolicitadoDAO;

	/** DAO de Cambio de concesionario de red especifica. */
	@Inject
	private ICambioConcesionarioRedBloSolicitadoDAO cambioConcesionarioRedBloSolicitadoDAO;
	
	@Inject
	private ICesionSolicitadaNngDao cesionSolicitadaNngDao;
	
	/*************************************************************************************************/

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public List<Proveedor> findAllProveedores() throws Exception {
		return proveedoresService.findAllProveedoresActivos();
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public List<Proveedor> findProveedoresByTipoCodigo(int tipoCodigo) throws Exception {
		return proveedoresService.findProveedoresActivosByTipoCodigo(tipoCodigo);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public List<Proveedor> findProveedoresActivosByIdoAndBcd() throws Exception {
		return proveedoresService.findProveedoresActivosByIdoAndBcd();
	}

	@Override
        @TransactionAttribute(TransactionAttributeType.REQUIRED)
        public Proveedor getProveedorById(BigDecimal pIdProveedor) throws Exception {
            return proveedoresService.getProveedorById(pIdProveedor);
        }

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public List<ClaveServicio> findWithQuery(Proveedor prov, TipoSolicitud tipoSol, java.sql.Date fechaSolIni,
			java.sql.Date fechaFin, BigDecimal folioVE) throws Exception {
		return claveServicioService.findWithQuery(prov, tipoSol, fechaSolIni, fechaFin, folioVE);
	}

	@Override
	public SolicitudClaveServicioNng findClaveServicioCodigo(BigDecimal codigo) throws Exception {
		SolicitudClaveServicioNng objeto = solicitudClaveServicio.findClaveServicioCodigo(codigo);
		return objeto;
	}

	@Override
	public List<ClaveServicio> findClaveServicioCodigoList(BigDecimal codigo) throws Exception {
		List<ClaveServicio> objeto = claveServicioService.findClaveServicioCodigoList(codigo);
		return objeto;
	}

	@Override
	public List<ClaveServicio> findClaveServicioId(BigDecimal idSolicitud) throws Exception {
		List<ClaveServicio> objeto = claveServicioService.findClaveServicioId(idSolicitud);
		return objeto;
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public List<Proveedor> findAllProveedoresActivos() throws Exception {
		return proveedoresService.findAllProveedoresActivos();
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public List<Estatus> findAllEstatus() throws Exception {
		return centralesService.findAllEstatus();
	}

	@Override
	public List<EstadoSolicitud> findAllEstadosSolicitud() {
		return solicitudesNngService.findAllEstadosSolicitud();
	}
	
	@Override
	public List<EstadoSolicitud> findAllEstadosRU() {
		return solicitudesNngService.findAllEstadosRU();
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudCesionNng saveSolicitudCesion(SolicitudCesionNng pSolicitudCesion) {
		return solicitudesNngService.saveSolicitudCesion(pSolicitudCesion);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudCesionEspecificosNng saveSolicitudCesionEspecificas(
			SolicitudCesionEspecificosNng pSolicitudCesion) {
		return solicitudesNngService.saveSolicitudCesionEspecificos(pSolicitudCesion);
	}

	@Override
	public SolicitudCesionNng getSolicitudCesionById(BigDecimal pConsecutivo) {
		return solicitudesNngService.getSolicitudCesionById(pConsecutivo);
	}

	@Override
	public SolicitudCesionEspecificosNng getSolicitudCesionEspecificosById(BigDecimal pConsecutivo) {
		return solicitudesNngService.getSolicitudCesionEspecificosById(pConsecutivo);
	}

	@Override
	public SolicitudCesionNng getSolicitudCesionEagerLoad(SolicitudCesionNng pSolicitud) {
		return solicitudesNngService.getSolicitudCesionEagerLoad(pSolicitud);
	}

	@Override
	public SolicitudCesionEspecificosNng getSolicitudCesionEspecificaEagerLoad(
			SolicitudCesionEspecificosNng pSolicitud) {
		return solicitudesNngService.getSolicitudCesionEagerLoad(pSolicitud);
	}

	@Override
	public List<SolicitudCesionNng> findAllSolicitudesCesion() {
		return solicitudesNngService.findAllSolicitudesCesion();
	}

	@Override
	public List<SolicitudCesionNng> findAllSolicitudesCesion(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesCesion(pFiltrosSolicitud);
	}

	@Override
	public int findAllSolicitudesCesionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesCesionCount(pFiltrosSolicitud);
	}

	@Override
	public List<SolicitudCesionEspecificosNng> findAllSolicitudesCesionEspecificas(
			FiltroBusquedaSolicitudes pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesCesionEspecificas(pFiltrosSolicitud);
	}

	@Override
	public int findAllSolicitudesCesionEspecificasCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesCesionEspecificasCount(pFiltrosSolicitud);
	}

	@Override
	public List<Contacto> getRepresentantesLegales(String pTipoContacto, BigDecimal pIdProveedor) {
		return proveedoresService.getRepresentantesLegales(pTipoContacto, pIdProveedor);
	}

	@Override
	public List<Proveedor> findAllCesionarios(Proveedor pCedente) {
		return proveedoresService.findAllCesionarios(pCedente);
	}

	@Override
	public List<RangoSerieNng> findAllRangos(FiltroBusquedaRangos pFiltros) {
		return seriesNngService.findAllRangos(pFiltros);
	}

	@Override
	public List<RangoSerieNng> findAllRangosByClaveAsignados(ClaveServicio clave, int numPag, int tamPag) {
		return seriesNngService.findAllRangosByClaveAsignados(clave, numPag, tamPag);
	}

	@Override
	public List<RangoSerieNng> findAllRangosAsignadosByFiltro(FiltroBusquedaRangos pFiltros) {
		return seriesNngService.findAllRangosAsignadosByFiltro(pFiltros);
	}

	@Override
	public List<RangoSerieNng> findAllRangosAsignadosByFiltroAndAgrupacion(FiltroBusquedaRangos pFiltros) {
		return seriesNngService.findAllRangosAsignadosByFiltroAndAgrupacion(pFiltros);
	}

	@Override
	public int findAllRangosAsignadosByFiltroAndAgrupacionCount(FiltroBusquedaRangos pFiltros) {
		return seriesNngService.findAllRangosAsignadosByFiltroAndAgrupacionCount(pFiltros);
	}

	@Override
	public int findAllRangosCount(FiltroBusquedaRangos pFiltros) {
		return seriesNngService.findAllRangosCount(pFiltros);
	}

	@Override
	public TipoProveedor getTipoProveedorByCdg(String pCdgTipo) {
		return proveedoresService.getTipoProveedorByCdg(pCdgTipo);
	}

	@Override
	public List<ProveedorConvenio> findAllConveniosByProveedor(Proveedor pComercializador, TipoRed pTipoRedConvenio) {
		return proveedoresService.findAllConveniosByProveedor(pComercializador, pTipoRedConvenio);
	}

	@Override
	public List<DTOConcesionarioRedistribucion> findAllConcesionariosParaRedistribucionNng(BigDecimal idPstConvenio) {
		return proveedoresService.findAllConcesionariosParaRedistribucionNng(idPstConvenio);
	}

	@Override
	public List<DTOIdoRedistribucion> findAllIdoConcesionariosParaRedistribucionNng(BigDecimal idPstConvenio, BigDecimal idPstConcesionario) {
		return proveedoresService.findAllIdoConcesionariosParaRedistribucionNng(idPstConvenio, idPstConcesionario);
	}

	@Override
	public List<ProveedorConvenio> findConveniosByComercializadorAndConcesionario(Proveedor concesionario, Proveedor comercializador) {
		return proveedoresService.findConveniosByComercializadorAndConcesionario(concesionario, comercializador);
	}

	@Override
	public RangoSerieNng getRangoSerie(BigDecimal pClaveServicio, BigDecimal pSna, String pNumInicial,
			Proveedor pAsignatario) {
		return seriesNngService.getRangoSerie(pClaveServicio, pSna, pNumInicial, pAsignatario);
	}

	@Override
	public RangoSerieNng getRangoSerieByFraccion(BigDecimal pClaveServicio, BigDecimal pSna, String pNumInicial,
			String pNumFinal, Proveedor pAsignatario) {
		return seriesNngService.getRangoSerieByFraccion(pClaveServicio, pSna, pNumInicial, pNumFinal, pAsignatario);
	}

	@Override
	public RangoSerieNng getRangoSerieById(BigDecimal idRango) throws Exception {
		return seriesNngService.getRangoSerieById(idRango);
	}

	@Override
	public EstadoRango getEstadoRangoByCodigo(String codigo) {
		return seriesNngService.getEstadoRangoByCodigo(codigo);
	}

	@Override
	public List<ClaveServicio> findAllClaveServicioActivas() {
		return claveServicioService.findAllClaveServicioActivas();
	}

	@Override
	public List<ClaveServicio> findAllClaveServicio() {
		return claveServicioService.findAllClaveServicio();
	}

	@Override
	public List<TipoAsignacion> findAllTipoAsignacion() {
		return solicitudesNngService.findAllTipoAsignacion();
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public List<SolicitudAsignacionNng> findAllSolicitudesAsignacion(FiltroBusquedaSolicitudes filtros)
			throws Exception {
		return solicitudesNngService.findAllSolicitudesAsignacion(filtros);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public List<SolicitudAsignacionBloqueNng> findAllSolicitudesAsignacionBloque(FiltroBusquedaSolicitudes filtros)
			throws Exception {
		return solicitudesNngService.findAllSolicitudesAsignacionBloque(filtros);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public List<SolicitudClaveServicioNng> findAllSolicitudesClaveServicio(FiltroBusquedaSolicitudesClavesServicio filtros)
			throws Exception {
		return solicitudesNngService.findAllSolicitudesClaveServicio(filtros);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public Integer findAllSolicitudesAsignacionCount(FiltroBusquedaSolicitudes filtros) throws Exception {
		return solicitudesNngService.findAllSolicitudesAsignacionCount(filtros);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public Integer findAllSolicitudesAsignacionBloqueCount(FiltroBusquedaSolicitudes filtros) throws Exception {
		return solicitudesNngService.findAllSolicitudesAsignacionBloqueCount(filtros);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public Integer findAllSolicitudesClaveServicioCount(FiltroBusquedaSolicitudesClavesServicio filtros) throws Exception {
		return solicitudesNngService.findAllSolicitudesClaveServicioCount(filtros);
	}

	@Override
	public List<String> findAllClientesBySolicitud(Solicitud sol) {
		return solicitudesNngService.findAllClientesBySolicitud(sol);
	}

	@Override
	public List<String> findAllClientesBySolicitudBloque(Solicitud sol) {
		return solicitudesNngService.findAllClientesBySolicitudBloque(sol);
	}

	@Override
	public ClaveServicio getClaveServicioByCodigo(BigDecimal codigo) {
		return claveServicioService.getClaveServicioByCodigo(codigo);
	}

	@Override
	public boolean existeConcesionarioConvenioConBcd(Proveedor proveedor) {
		return proveedoresService.existeConcesionarioConvenioConBcd(proveedor);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudAsignacionNng saveSolicitudAsignacion(SolicitudAsignacionNng solicitud) throws Exception {
		return solicitudesNngService.saveSolicitudAsignacion(solicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudAsignacionBloqueNng saveSolicitudAsignacionBloque(SolicitudAsignacionBloqueNng solicitud)
			throws Exception {
		return solicitudesNngService.saveSolicitudAsignacionBloque(solicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudClaveServicioNng saveSolicitudClaveServicio(SolicitudClaveServicioNng solicitud) {
		return solicitudesNngService.saveSolicitudClaveServicio(solicitud);
	}

	@Override
	public List<Proveedor> findAllArrendatarios() {
		return proveedoresService.findAllArrendatariosNng();
	}

	@Override
	public SolicitudAsignacionNng getSolicitudAsignacionEagerLoad(SolicitudAsignacionNng pSolicitud) {
		return solicitudesNngService.getSolicitudAsignacionEagerLoad(pSolicitud);
	}

	@Override
	public SolicitudAsignacionBloqueNng getSolicitudAsignacionBloqueEagerLoad(SolicitudAsignacionBloqueNng pSolicitud) {
		return solicitudesNngService.getSolicitudAsignacionBloqueEagerLoad(pSolicitud);
	}
	
	@Override
	public SolicitudAsignacionBloqueNng getSolicitudAsignacionByConsecutivo(BigDecimal consecutivo) {
		return solicitudesNngService.getSolicitudAsignacionByConsecutivo(consecutivo);
	}
	
	@Override
	public SolicitudAsignacionNng getSolicitudAsignacionEspByConsecutivo(BigDecimal consecutivo) {
		return solicitudesNngService.getSolicitudAsignacionEspByConsecutivo(consecutivo);
	}

	@Override
	public SolicitudClaveServicioNng getSolicitudClaveServicioEagerLoad(SolicitudClaveServicioNng pSolicitud) {
		return solicitudesNngService.getSolicitudClaveServicioEagerLoad(pSolicitud);
	}

	@Override
	public Integer findAllSeriesCount(FiltroBusquedaSeries filtros) {
		return seriesNngService.findAllSeriesCount(filtros);
	}

	@Override
	public List<SerieNng> findAllSeries(FiltroBusquedaSeries filtros) {
		return seriesNngService.findAllSeries(filtros);
	}

	@Override
	public Integer getTotalOcupacionSerie(SerieNng serie) {
		return seriesNngService.getTotalOcupacionSerie(serie);
	}

	@Override
	public Integer getTotalOcupacionSerie(SerieNng serie, FiltroBusquedaSeries filtros) {
		return seriesNngService.getTotalOcupacionSerie(serie, filtros);
	}

	@Override
	public List<SerieNng> findRandomSeriesLibreByClaveServicio(ClaveServicio clave, int n) {
		return seriesNngService.findRandomSeriesLibreByClaveServicio(clave, n);
	}

	@Override
	public SerieNng getRandomSerieOcupadaByClaveServicio(ClaveServicio clave, BigDecimal cantidad) {
		return seriesNngService.getRandomSerieOcupadaByClaveServicio(clave, cantidad);
	}

	@Override
	public RangoSerieNng getRandomRangoByClaveServicio(ClaveServicio clave, int cantidad) {
		return seriesNngService.getRandomRangoByClaveServicio(clave, cantidad);
	}

	@Override
	public RangoSerieNng saveRangoSerie(RangoSerieNng pRangoSerieNng) {
		return seriesNngService.saveRangoSerie(pRangoSerieNng);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public PeticionCancelacion cancelSolicitudCesion(SolicitudCesionNng pSolicitud) throws Exception {
		return solicitudesNngService.cancelSolicitudCesion(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public PeticionCancelacion cancelSolicitudCesionEspecifica(SolicitudCesionEspecificosNng pSolicitud)
			throws Exception {
		return solicitudesNngService.cancelSolicitudCesionEspecifica(pSolicitud);
	}

	@Override
	public PeticionCancelacion cancelCesion(CesionSolicitadaNng pCesSol, boolean pUseCheck) throws Exception {
		return solicitudesNngService.cancelCesion(pCesSol, pUseCheck);
	}

	@Override
	public PeticionCancelacion cancelCesionEspecificas(CesionSolicitadaEspecificosNng pCesSol, boolean pUseCheck)
			throws Exception {
		return solicitudesNngService.cancelCesion(pCesSol, pUseCheck);
	}

	@Override
	public SolicitudCesionNng applyCesionesSolicitadasYActualizaEstatusSolicitud(SolicitudCesionNng pSolicitud)
			throws Exception {
		return solicitudesNngService.applyCesionesSolicitadasYActualizaEstatusSolicitud(pSolicitud);
	}

	@Override
	public SolicitudCesionNng applyCesionesSolicitadas(SolicitudCesionNng pSolicitud) throws Exception {
		return solicitudesNngService.applyCesionesSolicitadas(pSolicitud);
	}

	@Override
	public SolicitudCesionEspecificosNng applyCesionesEspecificasSolicitadasYActualizaEstatusSolicitud(
			SolicitudCesionEspecificosNng pSolicitud) throws Exception {
		return solicitudesNngService.applyCesionesEspecificasSolicitadasYActualizaEstatusSolicitud(pSolicitud);
	}

	@Override
	public SolicitudCesionEspecificosNng applyCesionesEspecificasSolicitadas(SolicitudCesionEspecificosNng pSolicitud)
			throws Exception {
		return solicitudesNngService.applyCesionesEspecificasSolicitadas(pSolicitud);
	}

	@Override
	public List<String> getNotificacionesLoginCesion() {
		return solicitudesNngService.getNotificacionesCesionesPendientes();
	}

	@Override
	public List<String> getNotificacionesLoginLiberacion() {
		return solicitudesNngService.getNotificacionesLiberacionesPendientes();
	}

	@Override
	public List<TipoDestinatario> findAllTiposDestinatario() {
		return oficiosService.findAllTiposDestinatario();
	}

	@Override
    public List<TipoDestinatario> findAllTiposDestinatarioParaFiltros() throws Exception {
        return oficiosService.findAllTiposDestinatarioParaFiltros();
    }

	@Override
	public void removeRango(RangoSerieNng rango) {
		seriesNngService.removeRangoSerie(rango);
	}

	@Override
	public Integer getTotalNumeracionAsignadaByClaveServicio(ClaveServicio clave) {
		return seriesNngService.getTotalNumeracionAsignadaByClaveServicio(clave);
	}

	@Override
	public List<Solicitud> findAllSolicitudes(FiltroBusquedaSolicitudes pFiltrosSolicitud) throws Exception {
		return solicitudesNngService.findAllSolicitudes(pFiltrosSolicitud);
	}

	@Override
	public int findAllSolicitudesCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) throws Exception {
		return solicitudesNngService.findAllSolicitudesCount(pFiltrosSolicitud);
	}

	@Override
	public List<Proveedor> findAllConcesionarioConvenio(Proveedor proveedor) {
		return proveedoresService.findAllConcesonarioConvenioNng(proveedor);
	}

	@Override
	public List<TipoSolicitud> findAllTiposSolicitud() throws Exception {
		return solicitudesNngService.findAllTiposSolicitud();
	}

	@Override
	public List<SolicitudLiberacionNng> findAllSolicitudesLiberacion(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesLiberacion(pFiltrosSolicitud);
	}

	@Override
	public int findAllSolicitudesLiberacionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesLiberacionCount(pFiltrosSolicitud);
	}

	@Override
	public List<SolicitudLiberacionCancelacionNng> findAllSolicitudesLiberacionEspecificas(
			FiltroBusquedaSolicitudes pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesLiberacionEspecificas(pFiltrosSolicitud);
	}

	@Override
	public int findAllSolicitudesLiberacionEspecificasCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesLiberacionEspecificasCount(pFiltrosSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudLiberacionNng saveSolicitudLiberacion(SolicitudLiberacionNng pSolicitud) {
		return solicitudesNngService.saveSolicitudLiberacion(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudLiberacionCancelacionNng saveSolicitudLiberacionCancelacion(
			SolicitudLiberacionCancelacionNng pSolicitud) {
		return solicitudesNngService.saveSolicitudLiberacionCancelacion(pSolicitud);
	}

	@Override
	public SolicitudLiberacionNng getSolicitudLiberacionById(BigDecimal pConsecutivo) {
		return solicitudesNngService.getSolicitudLiberacionById(pConsecutivo);
	}

	@Override
	public SolicitudLiberacionCancelacionNng getSolicitudLiberacionCancelacionById(BigDecimal pConsecutivo) {
		return solicitudesNngService.getSolicitudLiberacionCancelacionById(pConsecutivo);
	}

	@Override
	public SolicitudLiberacionNng getSolicitudLiberacionEagerLoad(SolicitudLiberacionNng pSolicitud) {
		return solicitudesNngService.getSolicitudLiberacionEagerLoad(pSolicitud);
	}

	@Override
	public SolicitudLiberacionCancelacionNng getSolicitudLiberacionCancelacionEagerLoad(
			SolicitudLiberacionCancelacionNng pSolicitud) {
		return solicitudesNngService.getSolicitudLiberacionCanelacionEagerLoad(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public PeticionCancelacion cancelSolicitudLiberacion(SolicitudLiberacionNng pSolicitud) throws Exception {
		return solicitudesNngService.cancelSolicitudLiberacion(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public PeticionCancelacion cancelSolicitudLiberacionCancelacion(SolicitudLiberacionCancelacionNng pSolicitud)
			throws Exception {
		return solicitudesNngService.cancelSolicitudLiberacionCancelacion(pSolicitud);
	}

	@Override
	public PeticionCancelacion cancelLiberacion(LiberacionSolicitadaNng pLibSol, boolean pUseCheck) throws Exception {
		return solicitudesNngService.cancelLiberacion(pLibSol, pUseCheck);
	}

	@Override
	public PeticionCancelacion cancelLiberacionCanelacion(LiberacionSolicitadaCancelacionNng pLibSol, boolean pUseCheck)
			throws Exception {
		return solicitudesNngService.cancelLiberacionCancelacion(pLibSol, pUseCheck);
	}

	@Override
	public SolicitudLiberacionNng applyLiberacionesSolicitadasYActualizaEstatusSolicitud(
			SolicitudLiberacionNng pSolicitud) throws Exception {
		return solicitudesNngService.applyLiberacionesSolicitadasYActualizaEstatusSolicitud(pSolicitud);
	}

	@Override
	public SolicitudLiberacionCancelacionNng applyLiberacionesCancelacionesSolicitadasYActualizaEstatusSolicitud(
			SolicitudLiberacionCancelacionNng pSolicitud) throws Exception {
		return solicitudesNngService.applyLiberacionesCancelacionesSolicitadasYActualizaEstatusSolicitud(pSolicitud);
	}

	@Override
	public SolicitudLiberacionNng applyLiberacionesSolicitadas(SolicitudLiberacionNng pSolicitud) throws Exception {
		return solicitudesNngService.applyLiberacionesSolicitadas(pSolicitud);
	}

	@Override
	public SolicitudLiberacionCancelacionNng applyLiberacionesCancelacionesSolicitadas(
			SolicitudLiberacionCancelacionNng pSolicitud) throws Exception {
		return solicitudesNngService.applyLiberacionesCancelacionesSolicitadas(pSolicitud);
	}

	@Override
	public List<SolicitudRedistribucionNng> findAllSolicitudesRedistribucion(
			FiltroBusquedaSolicitudes pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesRedistribucion(pFiltrosSolicitud);
	}

	@Override
	public int findAllSolicitudesRedistribucionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesRedistribucionCount(pFiltrosSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudRedistribucionNng saveSolicitudRedistribucion(SolicitudRedistribucionNng pSolicitud) {
		return solicitudesNngService.saveSolicitudRedistribucion(pSolicitud);
	}

	@Override
	public SolicitudRedistribucionNng getSolicitudRedistribucionById(BigDecimal pConsecutivo) {
		return solicitudesNngService.getSolicitudRedistribucionById(pConsecutivo);
	}

	@Override
	public SolicitudRedistribucionNng getSolicitudRedistribucionEagerLoad(SolicitudRedistribucionNng pSolicitud) {
		return solicitudesNngService.getSolicitudRedistribucionEagerLoad(pSolicitud);
	}

	@Override
	public List<RangoSerieNng> validateRango(BigDecimal clave, BigDecimal sna, String numeroInicial,
			String numeroFinal) {
		return seriesNngService.validateRango(clave, sna, numeroInicial, numeroFinal);
	}

	@Override
	public SerieNng getSerieById(SerieNngPK id) {
		return seriesNngService.getSerieById(id);
	}

	@Override
	public boolean isNumeracionSolicitadaWithRangos(NumeracionSolicitadaNng numeracionSolicitada) {

		return solicitudesNngService.isNumeracionSolicitadaWithRangos(numeracionSolicitada);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public List<Proveedor> findAllArrendatariosByAbc(Proveedor proveedor) {
		return proveedoresService.findAllArrendatariosByAbc(proveedor);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public List<Proveedor> findAllConcesionariosFromConveniosByAbc(Proveedor pComercializador) {
		return proveedoresService.findAllConcesionariosFromConveniosByAbc(pComercializador);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudRedistribucionNng applyRedistribucionesSolicitadas(SolicitudRedistribucionNng pSolicitud)
			throws Exception {
		return solicitudesNngService.applyRedistribucionesSolicitadas(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public PeticionCancelacion cancelRedistribucion(RedistribucionSolicitadaNng pRedSol, boolean pUseCheck)
			throws Exception {
		return solicitudesNngService.cancelRedistribucion(pRedSol, pUseCheck);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public PeticionCancelacion cancelSolicitudRedistribucion(SolicitudRedistribucionNng pSolicitud) throws Exception {
		return solicitudesNngService.cancelSolicitudRedistribucion(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public List<HistoricoRangoSerieNng> findAllHistoricActionsFromRangos(FiltroBusquedaHistoricoRangos pFiltros) {
		return seriesNngService.findAllHistoricActionsFromRangos(pFiltros);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public int findAllHistoricActionsFromRangosCount(FiltroBusquedaHistoricoRangos pFiltros) {
		return seriesNngService.findAllHistoricActionsFromRangosCount(pFiltros);
	}

	@Override
	public boolean isSolicitudWithRangos(Solicitud solicitud) {
		return solicitudesNngService.isSolicitudWithRangos(solicitud);
	}

	@Override
	public List<TipoReporte> findAllTiposReporte() {

		return reportesService.findAllTiposReporte();
	}

	@Override
	public RetornoProcesaFicheroReportesNng validarFicheroLineasActivas(File fichero) throws Exception {

		return validadorReportes.validarLineasActivasNng(fichero);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudLineasActivasNng saveSolicitudLineasActivas(SolicitudLineasActivasNng solicitud) {
		return solicitudesNngService.saveSolicitudLineasActivas(solicitud);
	}

	@Override
	public RetornoProcesaFicheroReportesNng validarFicheroLineasActivasDet(File fichero) throws Exception {

		return validadorReportes.validarLineasActivasDetNng(fichero);

	}

	@Override
	public RetornoProcesaFicheroReportesNng validarFicheroLineasArrendatario(File fichero) throws Exception {
		return validadorReportes.validarFicheroLineasArrendatarioNng(fichero);
	}

	@Override
	public ReporteLineaArrendatarioNng saveLineaArrendatario(ReporteLineaArrendatarioNng reporte) {

		return reportesService.saveLineaArrendatario(reporte);
	}

	@Override
	public void saveDetLineaArrendatario(List<String> listaDatos, BigDecimal id) {
		reportesService.saveDetLineaArrendatario(listaDatos, id);

	}

	@Override
	public RetornoProcesaFicheroReportesNng validarFicheroLineasArrendada(File fichero) throws Exception {

		return validadorReportes.validarFicheroLineasArrendadaNng(fichero);
	}

	@Override
	public ReporteLineaArrendadorNng saveLineaArrendada(ReporteLineaArrendadorNng reporte) {

		return reportesService.saveLineaArrendada(reporte);
	}

	@Override
	public void saveDetLineaArrendada(List<String> listaDatos, BigDecimal id) {
		reportesService.saveDetLineaArrendada(listaDatos, id);

	}

	@Override
	public ReporteLineaActivaDetNng saveLineaActivaDet(ReporteLineaActivaDetNng reporte) {

		return reportesService.saveLineaActivaDet(reporte);
	}

	@Override
	public void saveDetLineaActivaDet(List<String> listaDatos, BigDecimal id) {
		reportesService.saveDetLineaActivaDet(listaDatos, id);
	}

	@Override
	public ReporteLineaActivaNng saveLineaActiva(ReporteLineaActivaNng lineaActiva) {

		return reportesService.saveLineaActiva(lineaActiva);
	}

	@Override
	public void saveDetalleLineaActiva(List<String> listaDatos, BigDecimal id) {
		reportesService.saveDetLineaActiva(listaDatos, id);
	}

	@Override
	public List<DetalleReporteNng> findAllDetalleReporte(FiltroBusquedaLineasActivas filtro) {

		return reportesService.findAllDetalleReporte(filtro);
	}

	@Override
	public int findAllDetalleReporteCount(FiltroBusquedaLineasActivas filtros) {

		return reportesService.findAllDetalleReporteCount(filtros);
	}

	@Override
	public InputStream getExportConsultaLineaActiva(FiltroBusquedaLineasActivas filtro) throws Exception {
		ByteArrayInputStream bais = null;
		bais = new ByteArrayInputStream(reportesService.getExportConsultaLineaActiva(filtro));
		return bais;
	}

	@Override
	public List<DetalleLineaArrendadorNng> findAllDetLineaArrendadaByReporte(BigDecimal idReporte, int first,
			int pageSize) {

		return reportesService.findAllDetLineaArrendadaByReporte(idReporte, first, pageSize);
	}

	@Override
	public List<DetalleLineaArrendatarioNng> findAllDetLineaArrendatarioByReporte(BigDecimal idReporte, int first,
			int pageSize) {

		return reportesService.findAllDetLineaArrendatarioByReporte(idReporte, first, pageSize);

	}

	@Override
	public Integer getNumeracionAsignadaSerie(ClaveServicio claveServicio, Proveedor proveedor) {

		return seriesNngService.getNumeracionAsignadaSerie(claveServicio, proveedor);
	}

	@Override
	public Integer getNumeracionAsignadaRango(ClaveServicio claveServicio, Proveedor proveedor) {

		return seriesNngService.getNumeracionAsignadaRango(claveServicio, proveedor);
	}

	@Override
	public Integer getNumeracionAsignadaEspecifica(ClaveServicio claveServicio, Proveedor proveedor) {

		return seriesNngService.getNumeracionAsignadaEspecifica(claveServicio, proveedor);
	}

	@Override
	public Integer getNumeracionActivaSerie(ClaveServicio claveServicio, Proveedor proveedor, BigDecimal idReporte) {

		return reportesService.getNumeracionActivaSerie(claveServicio, proveedor, idReporte);
	}

	@Override
	public Integer getNumeracionActivaRango(ClaveServicio claveServicio, Proveedor proveedor, BigDecimal idReporte) {

		return reportesService.getNumeracionActivaRango(claveServicio, proveedor, idReporte);
	}

	@Override
	public Integer getNumeracionActivaEspecifica(ClaveServicio claveServicio, Proveedor proveedor,
			BigDecimal idReporte) {

		return reportesService.getNumeracionActivaEspecifica(claveServicio, proveedor, idReporte);
	}

	@Override
	public Integer getNumeracionActivaDetSerie(ClaveServicio claveServicio, Proveedor proveedor, BigDecimal idReporte) {

		return reportesService.getNumeracionActivaDetSerie(claveServicio, proveedor, idReporte);
	}

	@Override
	public Integer getNumeracionActivaDetRango(ClaveServicio claveServicio, Proveedor proveedor, BigDecimal idReporte) {

		return reportesService.getNumeracionActivaDetRango(claveServicio, proveedor, idReporte);
	}

	@Override
	public Integer getNumeracionActivaDetEspecifica(ClaveServicio claveServicio, Proveedor proveedor,
			BigDecimal idReporte) {

		return reportesService.getNumeracionActivaDetEspecifica(claveServicio, proveedor, idReporte);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public InputStream generarAnalisisNumeracion(Proveedor proveedor,
			List<NumeracionSolicitadaNng> numeracionesSolicitadas) throws Exception {
		ByteArrayInputStream bais = null;
		try {
			bais = new ByteArrayInputStream(
					generarAnalisisService.generarAnalisisNumeracionNng(proveedor, numeracionesSolicitadas));
		} catch (Exception e) {
			LOGGER.error(e.getMessage());
		}
		return bais;
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public InputStream generarAnalisisNumeracionBloque(Proveedor proveedor,
			List<NumeracionSolicitadaNngBloque> numeracionesSolicitadas) throws Exception {
		ByteArrayInputStream bais = null;
		try {
			bais = new ByteArrayInputStream(
					generarAnalisisService.generarAnalisisNumeracionNngBloque(proveedor, numeracionesSolicitadas));
		} catch (Exception e) {
			LOGGER.error("Error al generar en generarAnalisisNumeracionBloque", e);
		}
		return bais;
	}

	@Override
	public List<HistoricoSerieNng> findAllHistoricoSeries(FiltroBusquedaHistoricoSeries pFiltros) {

		return seriesNngService.findAllHistoricoSeries(pFiltros);
	}

	@Override
	public int findAllHistoricoSeriesCount(FiltroBusquedaHistoricoSeries pFiltros) {

		return seriesNngService.findAllHistoricoSeriesCount(pFiltros);
	}

	@Override
	public InputStream getExportHistoricoSeries(FiltroBusquedaHistoricoSeries filtro) throws Exception {
		ByteArrayInputStream bais = null;
		bais = new ByteArrayInputStream(seriesNngService.getExportHistoricoSeries(filtro));
		return bais;
	}

	@Override
	public List<NumeracionAsignadaNng> findAllNumeracionAsignadaBySolicitud(SolicitudAsignacionNng solicitud) {

		return solicitudesNngService.findAllNumeracionAsignadaBySolicitud(solicitud);
	}

	@Override
	public List<NumeracionAsignadaNngBloque> findAllNumeracionAsignadaBySolicitudBloque(
			SolicitudAsignacionBloqueNng solicitud) {

		return solicitudesNngService.findAllNumeracionAsignadaBySolicitudBloque(solicitud);
	}

	@Override
	public List<CatClaveServicio> findAllCatClaveServicioBySolicitud(SolicitudClaveServicioNng solicitud) {

		return catclaveService.findAllCatClaveServicioBySolicitud(solicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public List<ClasificacionArchivistica> findAllClasificacionesArchivisticas() throws Exception {
		return clasificacionArchivisticaDao.findAllClasificacionesArchivisticas();
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public ClasificacionArchivistica getClasificacionArchivisticaByClaveTramite(String claveTramite) throws Exception {
		return clasificacionArchivisticaDao.getClasificacionArchivisticaByClaveTramite(claveTramite);
	}

	@Override
	public SolicitudClaveServicioNng getSolicitudClaveServicioById(BigDecimal pConsecutivo) {
		return solicitudClaveServicio.getSolicitudClaveServicioById(pConsecutivo);
	}

	@Override
	public SolicitudClaveServicioNng getSolicitudClaveServicioByClave(BigDecimal clave) {
		return solicitudClaveServicio.getSolicitudClaveServicioByClave(clave);
	}

	@Override
	public int findAllSolicitudesReportesUtilizacionCount(FiltroReportesUtilizacion pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesReportesUtilizacionCount(pFiltrosSolicitud);
	}

	@Override
	public List<SolicitudProvistaNng> findAllSolicitudesReportesUtilizacion(
			FiltroReportesUtilizacion pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesReportesUtilizacion(pFiltrosSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public SolicitudProvistaNng getSolicitudNngRuById(BigDecimal idSolicitud) throws Exception {
		return solicitudesNngService.getSolicitudProvistaNngById(idSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudProvistaNng saveSolicitudRu(SolicitudProvistaNng pSolicitud) throws Exception {
		return solicitudesNngService.saveSolicitudProvistaNng(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public SolicitudProvistaNng getSolicitudReporteUtilEagerLoad(SolicitudProvistaNng pSolicitud) {
		return solicitudesNngService.getSolicitudReporteUtilEagerLoad(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public SolicitudRuProvistaNng getSolicitudNngRuProvistaById(BigDecimal idSolicitud) throws Exception {
		return solicitudesNngService.getSolicitudRuProvistaNngById(idSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudRuProvistaNng saveSolicitudRuProvista(SolicitudRuProvistaNng pSolicitud) throws Exception {
		return solicitudesNngService.saveSolicitudRuProvistaNng(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public SolicitudRuProvistaNng getSolicitudReporteUtilProvistaEagerLoad(SolicitudRuProvistaNng pSolicitud) {
		return solicitudesNngService.getSolicitudReporteUtilProvistaEagerLoad(pSolicitud);
	}

	@Override
	public int findAllSolicitudesReportesUtilizacionBloqueCount(FiltroReportesUtilizacion pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesReportesUtilizacionBloqueCount(pFiltrosSolicitud);
	}

	@Override
	public List<SolicitudReportesUtilNng> findAllSolicitudesReportesUtilizacionBloque(
			FiltroReportesUtilizacion pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesReportesUtilizacionBloque(pFiltrosSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public SolicitudReportesUtilNng getSolicitudNngRuBloqueById(BigDecimal idSolicitud) throws Exception {
		return solicitudesNngService.getSolicitudReportesUtilNngById(idSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudReportesUtilNng saveSolicitudRuBloque(SolicitudReportesUtilNng pSolicitud) throws Exception {
		return solicitudesNngService.saveSolicitudRuBloque(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public SolicitudReportesUtilNng getSolicitudReporteUtilBloqueEagerLoad(SolicitudReportesUtilNng pSolicitud) {
		return solicitudesNngService.getSolicitudReporteUtilBloqueEagerLoad(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public SolicitudRuEspecificosNng getSolicitudReporteUtilEspecificoEagerLoad(SolicitudRuEspecificosNng pSolicitud) {
		return solicitudesNngService.getSolicitudReporteUtilEspecificoEagerLoad(pSolicitud);
	}

	@Override
	public int findAllSolicitudesReportesUtilizacionEspecificosCount(FiltroReportesUtilizacion pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesReportesUtilizacionEspecificosCount(pFiltrosSolicitud);
	}

	@Override
	public List<SolicitudRuEspecificosNng> findAllSolicitudesReportesUtilizacionEspecificos(
			FiltroReportesUtilizacion pFiltrosSolicitud) {
		return solicitudesNngService.findAllSolicitudesReportesUtilizacionEspecificos(pFiltrosSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudRuEspecificosNng saveSolicitudEspecificosNng(SolicitudRuEspecificosNng pSolicitud)
			throws Exception {
		return solicitudesNngService.saveSolicitudEspecificosNng(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public SolicitudRuEspecificosNng getSolicitudEspecificosNngById(BigDecimal pConsecutivo) throws Exception {
		return solicitudesNngService.getSolicitudEspecificosNngById(pConsecutivo);
	}

	@Override
	public boolean existeRangoSerieNng(BigDecimal claveServicio, BigDecimal pSna, String pNumInicial,
			Proveedor pAsignatario) {
		return solicitudesNngService.existeRangoSerieNng(claveServicio, pSna, pNumInicial, pAsignatario);
	}

	@Override
	public RangoSerieNng getRangoSerieNng(BigDecimal pClaveServicio, BigDecimal pSna, String pNumInicial,
			Proveedor pAsignatario) throws Exception {
		return solicitudesNngService.getRangoSerieNng(pClaveServicio, pSna, pNumInicial, pAsignatario);
	}

	@Override
	public List<SolicitudIntegracionCIR> findAllSolicitudesIntegraBloque(FiltroBusquedaSolicitudes filtros)
			throws Exception {
		return solicitudesNngService.findAllSolicitudesIntegraBloque(filtros);
	}
	


	@Override
	public Integer findAllSolicitudesIntegraBloqueCount(FiltroBusquedaSolicitudes filtros) throws Exception {
		return solicitudesNngService.findAllSolicitudesIntegraBloqueCount(filtros);
	}

	@Override
	public List<SolicitudIntegracionCIR> findAllSolicitudesIntegraEspecifica(FiltroBusquedaSolicitudes filtros)
			throws Exception {
		return solicitudesNngService.findAllSolicitudesIntegraEspecifica(filtros);
	}

	@Override
	public Integer findAllSolicitudesIntegraEspecíficaCount(FiltroBusquedaSolicitudes filtros) throws Exception {
		return solicitudesNngService.findAllSolicitudesIntegraEspecíficaCount(filtros);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudIntegracionCIR saveSolicitudCambioIdoBloque(SolicitudIntegracionCIR solicitud) throws Exception {
		return solicitudesNngService.saveSolicitudCambioIdoBloque(solicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudIntegracionCIR saveSolicitudCIR(SolicitudIntegracionCIR solicitud) throws Exception {
		return solicitudesNngService.saveSolicitudCIR(solicitud);
	}

	@Override
	public SolicitudIntegracionCIR getSolicitudCambioIdoBloqueEagerLoad(SolicitudIntegracionCIR pSolicitud)
			throws Exception {
		return solicitudesNngService.getSolicitudCambioIdoBloqueEagerLoad(pSolicitud);
	}

	@Override
	public List<CatalogoCodigosPst> findCodigosPstByIdProveedorAndTipo(BigDecimal idProveedor, BigDecimal tipoCodigo)
			throws Exception {
		return proveedoresService.findCodigosPstByIdProveedorAndTipo(idProveedor, tipoCodigo);
	}

	@Override
	public List<IntegracionCIRSolicitadosNng> saveIntegracionesSolicitadas(
			List<IntegracionCIRSolicitadosNng> listaIntegracionesSolicitadas) throws Exception {
		return solicitudesNngService.saveIntegracionesSolicitadas(listaIntegracionesSolicitadas);
	}

	@Override
	public IntegracionCIRSolicitadosNng saveIntegracionSolicitada(IntegracionCIRSolicitadosNng integracion)
			throws Exception {
		return solicitudesNngService.saveIntegracionSolicitada(integracion);
	}

	@Override
	public Proveedor getProveedorByIdCodigo(int idCodigoPst) {
		return proveedoresService.getProveedorByIdCodigo(idCodigoPst);
	}

	@Override
	public List<CatalogoCodigosPst> getListaIdosAgrupada(Proveedor proveedor) {
		List<CatalogoCodigosPst> listaIdos = new ArrayList<CatalogoCodigosPst>();
		try {
			if (proveedor.getCatalogoPstAgrupacion().isEmpty()) {
				listaIdos = proveedoresService.findCodigosPstByIdProveedorAndTipo(proveedor.getId(),new BigDecimal(
						CatalogoTipoCodigo.IDO_ID));
			}else {
			listaIdos = proveedoresService.getListaIdosAgrupada(proveedor, CatalogoTipoCodigo.IDO_ID);
			}
			if (listaIdos.size() == 0) {
				listaIdos = proveedoresService.findCodigosPstByIdProveedorAndTipo(proveedor.getId(),new BigDecimal(
						CatalogoTipoCodigo.IDO_ID));
			}
		} catch (Exception e) {
			LOGGER.error("ERROR AL BUSCAR LA LISTA DE IDOS AGRUPADA", e);
		}
		return listaIdos;
	}

	@Override
	public List<CatalogoCodigosPst> getListaIdasAgrupada(Proveedor proveedor) {
		List<CatalogoCodigosPst> listaIdas = new ArrayList<CatalogoCodigosPst>();
		try {
			if (proveedor.getCatalogoPstAgrupacion().isEmpty()) {
				listaIdas = proveedoresService.findCodigosPstByIdProveedorAndTipo(proveedor.getId(),new BigDecimal(
						CatalogoTipoCodigo.IDA_ID));
			}else {
			listaIdas = proveedoresService.getListaIdosAgrupada(proveedor, CatalogoTipoCodigo.IDA_ID);
			}
			if (listaIdas.size() == 0) {
				
				listaIdas = proveedoresService.findCodigosPstByIdProveedorAndTipo(proveedor.getId(),new BigDecimal(
						CatalogoTipoCodigo.IDA_ID));
			}
		} catch (Exception e) {
			LOGGER.error("ERROR AL BUSCAR LA LISTA DE IDAS AGRUPADA", e);
		}
		return listaIdas;
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public List<IntegracionCIRSolicitadosNng> findIntegracionesSolicitadasBySolicitud(BigDecimal idSolicitud)
			throws Exception {
		return solicitudesNngService.findIntegracionesSolicitadasBySolicitud(idSolicitud);
	}

	@Override
	public IntegracionCIRSolicitadosNng getIntegracionSolicitadaById(BigDecimal id) throws Exception {
		return solicitudesNngService.getIntegracionSolicitadaById(id);
	}
	
	@Override
	public PeticionCancelacion eliminaIntegracionSolicitadaNng(IntegracionCIRSolicitadosNng integracion)
			throws Exception {
		return solicitudesNngService.eliminaIntegracionSolicitadaNng(integracion);
	}

	@Override
	public CatalogoCodigosPst getCodigoById(BigDecimal id) throws Exception {
		return proveedoresService.getCodigoById(id);
	}
	
	@Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
    public CatalogoCodigosPst getCodigoPstByIdAndFetIsNotNull(BigDecimal id)throws Exception{
    	return proveedoresService.findCodigoPstByIdAndFetIsNotNull(id);
    }
	@Override
	public List<DetalleConsultaCambioRedEspNng> findAllSolicitudesCambioConRedEsp(
			FiltroBusquedaSolicitudesRedistNng pFiltrosSolicitud) throws Exception {
		return cambioConcesionarioRedEspSolicitadoDAO.findAllSolicitudesCambioConRedEsp(pFiltrosSolicitud);
	}

	@Override
	public int findAllSolicitudesCambioConRedEspCount(FiltroBusquedaSolicitudesRedistNng pFiltrosSolicitud)
			throws Exception {
		return cambioConcesionarioRedEspSolicitadoDAO.findAllSolicitudesCambioConRedEspCount(pFiltrosSolicitud);
	}

	@Override
	public SolicitudIntegracionCIRRedEspNng getSolicitudIntegracionConcesionarioRedEspById(BigDecimal pConsecutivo) {
		return cambioConcesionarioRedEspSolicitadoDAO.getSolicitudIntegracionConcesionarioRedEspById(pConsecutivo);
	}

	@Override
	public SolicitudIntegracionCIRRedEspNng getSolicitudCambioConRedEspNngById(BigDecimal pConsecutivo) {
		return cambioConcesionarioRedEspSolicitadoDAO.getSolicitudCambioConRedEspNngById(pConsecutivo);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudIntegracionCIRRedEspNng saveSolicitudConRedEspNng(SolicitudIntegracionCIRRedEspNng pSolicitud) {
		return cambioConcesionarioRedEspSolicitadoDAO.saveOrUpdate(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public String cancelarSolicitudCambioRedEspNng(BigDecimal idSolicitud) throws Exception {
		return solicitudesNngService.cancelarSolicitudCambioRedEspNng(idSolicitud);
	}

	@Override
	public PeticionCancelacion cancelRedistribucion(IntegracionCIRSolicitadosRedEspNng pRedSol, boolean pUseCheck)
			throws Exception {
		return solicitudesNngService.cancelRedistribucion(pRedSol, pUseCheck);
	}

	@Override
	public SolicitudIntegracionCIRRedEspNng applyRedistribucionesSolicitadas(
			SolicitudIntegracionCIRRedEspNng pSolicitud) throws Exception {
		return solicitudesNngService.applyRedistribucionesSolicitadas(pSolicitud);
	}

	@Override
	public SolicitudIntegracionCIRRedEspNng applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(
			SolicitudIntegracionCIRRedEspNng pSolicitud) throws Exception {
		return solicitudesNngService.applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(pSolicitud);
	}

	@Override
	public String cancelarSolicitudClaveServicio(BigDecimal idSolicitud) throws Exception {
		return solicitudesNngService.cancelarSolicitudClaveServicio(idSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudIntegracionCIRRedBloNng saveSolicitudConRedBloNng(SolicitudIntegracionCIRRedBloNng pSolicitud) {
		return cambioConcesionarioRedBloSolicitadoDAO.saveOrUpdate(pSolicitud);
	}

	@Override
	public List<DetalleConsultaCambioRedBloNng> findAllSolicitudesCambioConRedBlo(
			FiltroBusquedaSolicitudesRedistNng pFiltrosSolicitud) throws Exception {
		return cambioConcesionarioRedBloSolicitadoDAO.findAllSolicitudesCambioConRedBlo(pFiltrosSolicitud);
	}

	@Override
	public int findAllSolicitudesCambioConRedBloCount(FiltroBusquedaSolicitudesRedistNng pFiltrosSolicitud)
			throws Exception {
		return cambioConcesionarioRedBloSolicitadoDAO.findAllSolicitudesCambioConRedBloCount(pFiltrosSolicitud);
	}

	@Override
	public SolicitudIntegracionCIRRedBloNng getSolicitudCambioConRedBloNngById(BigDecimal pConsecutivo) {
		return cambioConcesionarioRedBloSolicitadoDAO.getSolicitudCambioConRedBloNngById(pConsecutivo);
	}

	@Override
	public PeticionCancelacion cancelRedistribucion(IntegracionCIRSolicitadosRedBloNng pRedSol, boolean pUseCheck)
			throws Exception {
		return solicitudesNngService.cancelRedistribucion(pRedSol, pUseCheck);
	}

	@Override
	public SolicitudIntegracionCIRRedBloNng applyRedistribucionesSolicitadas(
			SolicitudIntegracionCIRRedBloNng pSolicitud) throws Exception {
		return solicitudesNngService.applyRedistribucionesSolicitadas(pSolicitud);
	}

	@Override
	public SolicitudIntegracionCIRRedBloNng applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(
			SolicitudIntegracionCIRRedBloNng pSolicitud) throws Exception {
		return solicitudesNngService.applyRedistribucionesSolicitadasYActualizaEstatusSolicitud(pSolicitud);
	}

	@Override
	public void saveOrUpdateCesionesSolicitadas(CesionSolicitadaNng redistribucionSolicitada) {
        this.cesionSolicitadaNngDao.saveOrUpdate(redistribucionSolicitada);
	}
	
	
}
