package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICargaAutoDao;
import mx.ift.sns.dao.cauto.ICargaAutoIFTDao;
import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cauto.CargaAutoIFTEntity;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3101;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3102;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3103;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3104;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3105;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3106H01;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3106H02;
import mx.ift.sns.negocio.centrales.ICentralesService;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.ISeriesService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.nng.IClaveServicioService;
import mx.ift.sns.negocio.nng.ISolicitudesNngService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

@Stateless(name = "CargaAutomaticaService", mappedName = "CargaAutomaticaService")
@Remote(ICargaAutoService.class)
public class CargaAutomaticaService implements ICargaAutoService {

	@EJB(name = "Solicitud")
	private ISolicitudService solSolicitud;

	@EJB(name = "ClaveServicioService")
	private IClaveServicioService claveServicioService;

	@EJB(name = "SolicitudesService")
	private ISolicitudesService solSolicitudes;

	@EJB(name = "SolicitudesNngService")
	private ISolicitudesNngService solSolicitudesNng;

	@EJB(name = "SolicitudAutoAsignacionService")
	private ISolicitudAutoAsignacionService solicitudAsignacion;

	@EJB(name = "NumSolicitadaArchivosService")
	private INumSolicitadaService numSolicitada;

	@EJB(name = "CargaAutomaticaService")
	private ICargaAutoService cargaAutomaticaService;

	@EJB(name = "ProveedoresService")
	private IProveedoresService proveedoresService;

	@EJB(name = "CentralesService")
	private ICentralesService centralesService;

	@EJB(name = "NumCesionService")
	private INumCesionService numcesionService;

	@EJB(name = "NumRedistribucionService")
	private INumRedistribucionService numRedistribucionService;

	@EJB(name = "NumLiberacionService")
	private INumLiberacionService numLiberacionService;

	@EJB(name = "CatClaveService")
	private ICatClaveService catClaveService;

	@EJB(name = "NSolicitudAsignacionService")
	private INngSolicitudAsignacionService nSolicitudAService;

	@EJB(name = "SeriesService")
	private ISeriesService seriesService;

	@EJB(name = "LiberacionSolicitadaService")
	private ILiberacionSolicitadaService liberacionSolicitadaService;

	@EJB(name = "NngSolicitudLiberacionService")
	private INngSolicitudLiberacionService nSolicitudLiberacionService;

	/** Injection de IOrganizacionTerritorialService. */
	@EJB(mappedName = "OrganizacionTerritorialService")
	private IOrganizacionTerritorialService otService;

	/** DAO de carga automatica. */
	@Inject
	private ICargaAutoDao cargaAutomaticaDao;

	/** DAO de carga automatica. */
	@Inject
	private ICargaAutoIFTDao cargaAutomaticaIFTDao;

	@Inject
	private EFormatoH3101 eFormatoH3101;

	@Inject
	private EFormatoH3102 eFormatoH3102;

	@Inject
	private EFormatoH3103 eFormatoH3103;

	@Inject
	private EFormatoH3104 eFormatoH3104;

	@Inject
	private EFormatoH3105 eFormatoH3105;

	@Inject
	private EFormatoH3106H01 eFormatoH3106H01;

	@Inject
	private EFormatoH3106H02 eFormatoH3106H02;

	@Override
	public List<CargaAutoEntity> findAll() throws Exception {
		List<CargaAutoEntity> lista = cargaAutomaticaDao.findAll();
		return lista;
	}

	@Override
	public List<CargaAutoIFTEntity> findProcesados() throws Exception {
		List<CargaAutoIFTEntity> lista = cargaAutomaticaIFTDao.findProcesados();
		return lista;
	}

	@Override
	public CargaAutoEntity saveOrUpdateArchivo(CargaAutoEntity entidad) throws Exception {
		CargaAutoEntity cArchivo = cargaAutomaticaDao.saveOrUpdateArchivo(entidad);
		return cArchivo;
	}

	@Override
	public CargaAutoIFTEntity saveOrUpdateArchivoIFT(CargaAutoIFTEntity entidad) throws Exception {
		CargaAutoIFTEntity cArchivo = cargaAutomaticaIFTDao.saveOrUpdateArchivoIFT(entidad);
		return cArchivo;
	}

	@Override
	public List<CargaAutoIFTEntity> findNoProcesadosIFT() throws Exception {
		List<CargaAutoIFTEntity> lista = cargaAutomaticaIFTDao.findNoProcesadosIFT();
		return lista;
	}

	@Override
	public CargaAutoIFTEntity findByIdIFT(BigDecimal idSolicitud) throws Exception {
		CargaAutoIFTEntity lista = cargaAutomaticaIFTDao.findByIdIFT(idSolicitud);
		return lista;
	}

	@Override
	public CargaAutoEntity findByIdArchivo(BigDecimal idArchivo) throws Exception {
		CargaAutoEntity objeto = cargaAutomaticaDao.findByIdArchivo(idArchivo);
		return objeto;
	}

	@Override
	public CargaAutoEntity findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		CargaAutoEntity objeto = cargaAutomaticaDao.findByIdSolicitud(idSolicitud);
		return objeto;
	}

	@Override
	public List<CargaAutoEntity> findNoProcesados() throws Exception {
		List<CargaAutoEntity> lista = cargaAutomaticaDao.findNoProcesados();
		return lista;
	}

	@Override
	public TipoSolicitud findTipoSolicitudById(BigDecimal idTipoSolicitud) throws Exception {
		TipoSolicitud tipoSol = cargaAutomaticaDao.findTipoSolicitudById(idTipoSolicitud);
		return tipoSol;
	}

	@Override
	public TipoSolicitud findTipoSolicitudByCodigoEFormato(String codigoEFormato) throws Exception {
		return cargaAutomaticaDao.findTipoSolicitudByCodigoEFormato(codigoEFormato);
	}

	@Override
	public List<TipoSolicitud> findAllTipoSolicitudes() throws Exception {
		List<TipoSolicitud> listado = cargaAutomaticaDao.findAllTipoSolicitudes();
		return listado;
	}

	@Override
	public List<CargaAutoEntity> findWithQuery(Proveedor prov, TipoSolicitud tipoSol, java.sql.Date fechaSolIni,
											   java.sql.Date fechaSolFin, BigDecimal folioVE, EstadoSolicitud estadoSolicitud) throws Exception {
		List<CargaAutoEntity> lista = cargaAutomaticaDao.findWithQuery(prov, tipoSol, fechaSolIni, fechaSolFin,
				folioVE, estadoSolicitud);
		return lista;
	}

	@Override
	public boolean existCargaAutoByIdSolicitud(BigDecimal idSolicitud) {
		return cargaAutomaticaDao.existCargaAutoByIdSolicitud(idSolicitud);
	}

	@Override
	public FormatoDTO validarArchivoH3101Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception {
		FormatoDTO catalogoErrores = eFormatoH3101.procesarFormatoCsv(file, objSolicitud);
		return catalogoErrores;
	}

	@Override
	public FormatoDTO validarArchivoH3103Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception {
		FormatoDTO catalogoErrores = eFormatoH3103.procesarFormatoCsv(file, objSolicitud.getId());
		return catalogoErrores;
	}

	@Override
	public FormatoDTO validarArchivoH3102Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception {
		FormatoDTO catalogoErrores = eFormatoH3102.procesarFormatoCsv(file, objSolicitud.getId());
		return catalogoErrores;
	}

	@Override
	public FormatoDTO validarArchivoH3104Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception {
		FormatoDTO catalogoErrores = eFormatoH3104.procesarFormatoCsv(file, objSolicitud.getId());
		return catalogoErrores;
	}

	@Override
	public FormatoDTO validarArchivoH3105Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception {
		FormatoDTO catalogoErrores = eFormatoH3105.procesarFormatoCsv(file, objSolicitud.getId());
		return catalogoErrores;
	}

	@Override
	public FormatoDTO validarArchivoH3106H01Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception {
		FormatoDTO catalogoErrores = eFormatoH3106H01.procesarFormatoCsv(file, objSolicitud.getId());
		return catalogoErrores;
	}

	@Override
	public FormatoDTO validarArchivoH3106H02Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception {
		FormatoDTO catalogoErrores = eFormatoH3106H02.procesarFormatoCsv(file, objSolicitud.getId());
		return catalogoErrores;
	}

	@Override
	public TipoSolicitud getTipoSolicitudByCodigoTramite(String codigoTramite) throws Exception {
		return getTipoSolicitudByCodigoTramite(codigoTramite);
	}
}
