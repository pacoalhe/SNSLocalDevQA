package mx.ift.sns.negocio.ng;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.transaction.Transactional;

import mx.ift.sns.dao.ng.IReporteUtilizacionDesconocidoDao;
import mx.ift.sns.dao.ng.IReporteUtilizacionGeograficaNgDao;
import mx.ift.sns.dao.ng.IReporteUtilizacionGeograficaNnDao;
import mx.ift.sns.dao.solicitud.IEstadoSolicitudDao;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.ng.ArchivoDesconocido;
import mx.ift.sns.modelo.ng.ArchivoTramiteH1;
import mx.ift.sns.modelo.ng.ArchivoTramiteH2;
import mx.ift.sns.modelo.ng.ReporteUtilH3101NN;
import mx.ift.sns.modelo.ng.ReporteUtilH3102NNP;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.ConfiguracionFacade;
import mx.ift.sns.negocio.oficios.IOficiosService;
import mx.ift.sns.negocio.psts.IProveedoresService;

@Stateless(name = "ReporteUtilizacionGeograficaNnService", mappedName = "ReporteUtilizacionGeograficaNnService")
@Remote(IReporteUtilizacionGeograficaNnService.class)
public class ReporteUtilizacionGeograficaNnService extends ConfiguracionFacade implements IReporteUtilizacionGeograficaNnService{

    /** Servicio de Proveedores. */
    @EJB
    private IProveedoresService proveedoresService;
    
	/** Servicio de oficios. */
	@EJB
	private IOficiosService oficiosService;
	
	/** DAO de Proveedores. */
    @Inject
    private IReporteUtilizacionGeograficaNnDao reporteUtilizacionGeograficaNnDao;
    
    @Inject
    private IReporteUtilizacionGeograficaNgDao reporteUtilizacionGeograficaNgDao;
    
    /** DAO de Estados Solicitud. */
    @Inject
    private IEstadoSolicitudDao estadoSolicitudDao;
    
    @Inject
    private IReporteUtilizacionDesconocidoDao reporteUtilizacionDesconocidoDao;
	
	@Override
	@Transactional
	public List<ArchivoTramiteH1> findH3101(FiltroReportesUtilizacion pFiltrosSolicitud) {
		return reporteUtilizacionGeograficaNnDao.findH3101(pFiltrosSolicitud, "H3101");
	}
	
    @Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
    public List<Proveedor> findAllProveedores() throws Exception {
        return proveedoresService.findAllProveedores();
    }
	
    @Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
    public int findAllH3101NnCount(FiltroReportesUtilizacion pFiltrosSolicitud) {
        return reporteUtilizacionGeograficaNnDao.findAllH3101NnCount(pFiltrosSolicitud, "H3101");
    }
    
    @Override
    public ArchivoTramiteH1 getReportesH1ById(BigDecimal idArchivo) {
    	return reporteUtilizacionGeograficaNnDao.getReportesH1ById(idArchivo);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<EstadoSolicitud> findAllEstadosRU() throws Exception {
        return estadoSolicitudDao.findAllEstadosTramiteRU();
    }

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public ArchivoTramiteH1 getReporteUtilidadEagerLoadNn(ArchivoTramiteH1 pArchivo) {
		return reporteUtilizacionGeograficaNnDao.getReporteUtilidadEagerLoad(pArchivo);
	}

	@Override
	@Transactional
	public List<ArchivoTramiteH2> findH3102(FiltroReportesUtilizacion pFiltrosSolicitud) {
		return reporteUtilizacionGeograficaNgDao.findH3102(pFiltrosSolicitud, "H3102");
	}

    @Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
	public int findAllH3102NgCount(FiltroReportesUtilizacion pFiltrosSolicitud) {
        return reporteUtilizacionGeograficaNgDao.findAllH3102NgCount(pFiltrosSolicitud, "H3102");
	}

	@Override
	public ArchivoTramiteH2 getReporteUtilidadEagerLoadNg(ArchivoTramiteH2 pArchivo) {
		return reporteUtilizacionGeograficaNgDao.getSolicitudReporteUtilProvistaEagerLoad(pArchivo);

	}

	@Override
	@Transactional
	public ArchivoTramiteH2 getReportesH2ById(BigDecimal idArchivo) throws Exception {
		return reporteUtilizacionGeograficaNgDao.getReportesH2ById(idArchivo);
	}

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
	public ArchivoTramiteH1 saveSolicitudNN(ArchivoTramiteH1 pSolicitud) throws Exception {
    	return reporteUtilizacionGeograficaNnDao.saveOrUpdate(pSolicitud);
	}

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
	public ArchivoTramiteH2 saveSolicitudNNP(ArchivoTramiteH2 pSolicitud) throws Exception {
    	return reporteUtilizacionGeograficaNgDao.saveOrUpdate(pSolicitud);
	}

	@Override
	public List<ReporteUtilH3101NN> getListIdArchivoNn(BigDecimal idArchivo) {
		return reporteUtilizacionGeograficaNnDao.getListIdArchivoNn(idArchivo);
	}

	@Override
	public List<ReporteUtilH3102NNP> getListIdArchivoNg(BigDecimal idArchivo) {
		return reporteUtilizacionGeograficaNgDao.getListIdArchivoNg(idArchivo);
	}

	@Override
	public List<Oficio> getOficiosBySolicitud(BigDecimal idSol) {
		return oficiosService.getOficiosBySolicitud(idSol);
	}

	@Override
	public List<ArchivoDesconocido> findAllReporteDesc() {
		return reporteUtilizacionDesconocidoDao.findAllAD();
	}
}
