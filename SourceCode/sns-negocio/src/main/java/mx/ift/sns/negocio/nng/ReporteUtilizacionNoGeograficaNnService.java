package mx.ift.sns.negocio.nng;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import mx.ift.sns.dao.nng.IReporteUtilizacionNoGeograficaNnDao;
import mx.ift.sns.dao.nng.IReporteUtilizacionNoGeograficaNneDao;
import mx.ift.sns.dao.nng.IReporteUtilizacionNoGeograficaNnpDao;
import mx.ift.sns.dao.solicitud.IEstadoSolicitudDao;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.nng.ArchivoTramiteH3;
import mx.ift.sns.modelo.nng.ArchivoTramiteH4;
import mx.ift.sns.modelo.nng.ArchivoTramiteH5;
import mx.ift.sns.modelo.nng.ReporteUtilH3103NNG;
import mx.ift.sns.modelo.nng.ReporteUtilH3104NNGP;
import mx.ift.sns.modelo.nng.ReporteUtilH3105NNGE;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.ConfiguracionFacade;
import mx.ift.sns.negocio.oficios.IOficiosService;
import mx.ift.sns.negocio.psts.IProveedoresService;

@Stateless(name = "ReporteUtilizacionNoGeograficaNnService", mappedName = "ReporteUtilizacionNoGeograficaNnService")
@Remote(IReporteUtilizacionNoGeograficaNnService.class)
public class ReporteUtilizacionNoGeograficaNnService extends ConfiguracionFacade implements IReporteUtilizacionNoGeograficaNnService{

	/** Servicio de oficios. */
	@EJB
	private IOficiosService oficiosService;
	
	/** Servicio de Proveedores. */
    @EJB
    private IProveedoresService proveedoresService;

    @Inject
    private IReporteUtilizacionNoGeograficaNnDao reporteUtilizacionNoGeograficaNnDao;
    
    @Inject
    private IReporteUtilizacionNoGeograficaNnpDao reporteUtilizacionNoGeograficaNnpDao;
    
    @Inject
    private IReporteUtilizacionNoGeograficaNneDao reporteUtilizacionNoGeograficaNneDao;
    
    /** DAO de Estados Solicitud. */
    @Inject
    private IEstadoSolicitudDao estadoSolicitudDao;
    
	@Override
	public List<Proveedor> findAllProveedores() throws Exception {
		 return proveedoresService.findAllProveedores();
	}
	
	@Override
	public List<ArchivoTramiteH3> findH3103NNG(FiltroReportesUtilizacion pFiltrosSolicitud) {
		return reporteUtilizacionNoGeograficaNnDao.findH3103NNG(pFiltrosSolicitud, "H3103");
	}
	
	@Override
	public List<ArchivoTramiteH5> findH3105NNGE(FiltroReportesUtilizacion pFiltrosSolicitud) {
		return reporteUtilizacionNoGeograficaNneDao.findH3105NNGE(pFiltrosSolicitud, "H3105");
	}

	@Override
	public int findAllH3103NNGCount(FiltroReportesUtilizacion pFiltrosSolicitud) {
        return reporteUtilizacionNoGeograficaNnDao.findAllH3103NngCount(pFiltrosSolicitud, "H3103");
	}
	
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
	public ArchivoTramiteH3 saveSolicitudRuBloque(ArchivoTramiteH3 pSolicitud) throws Exception {
    	return reporteUtilizacionNoGeograficaNnDao.saveOrUpdate(pSolicitud);
	}
	
	@Override
	public int findAllH3105NNGECount(FiltroReportesUtilizacion pFiltrosSolicitud) {
		return reporteUtilizacionNoGeograficaNnDao.findAllH3105NngeCount(pFiltrosSolicitud, "H3105");
	}
	
    @Override
    public ArchivoTramiteH3 getReportesH3ById(BigDecimal pIdArchivo) {
        return reporteUtilizacionNoGeograficaNnDao.getReportesH3ById(pIdArchivo);
    }

	@Override
	public ArchivoTramiteH4 getReportesH4ById(BigDecimal pIdArchivo) {
		return reporteUtilizacionNoGeograficaNnpDao.getReportesH4ById(pIdArchivo);
	}
    
	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public ArchivoTramiteH3 getSolicitudReporteUtilBloqueEagerLoad(ArchivoTramiteH3 pArchivo) {
        return reporteUtilizacionNoGeograficaNnDao.getSolicitudReporteUtilBloqueEagerLoad(pArchivo);
	}
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<EstadoSolicitud> findAllEstadosRU() throws Exception {
        return estadoSolicitudDao.findAllEstadosTramiteRU();
    }

	@Override
	public ArchivoTramiteH5 getSolicitudReporteUtilEagerLoadNNGE(ArchivoTramiteH5 pArchivo) {
		return reporteUtilizacionNoGeograficaNneDao.getSolicitudReporteUtilEagerLoadNNGE(pArchivo);
	}

	@Override
	public List<ArchivoTramiteH4> findH3104NNGP(FiltroReportesUtilizacion pFiltrosSolicitud) {
		return reporteUtilizacionNoGeograficaNnpDao.findH3104NNGP(pFiltrosSolicitud, "H3104");
	}

	@Override
	public ArchivoTramiteH5 getReportesH5ById(BigDecimal pIdArchivo) {
		return reporteUtilizacionNoGeograficaNneDao.getReportesH5ById(pIdArchivo);
	}

	@Override
	public int findAllH3104NNGPCount(FiltroReportesUtilizacion pFiltrosSolicitud) {
		return reporteUtilizacionNoGeograficaNnpDao.findAllH3104NngpCount(pFiltrosSolicitud, "H3104");
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public ArchivoTramiteH4 getSolicitudReporteUtilEagerLoadNNGP(ArchivoTramiteH4 pArchivo) {
		return reporteUtilizacionNoGeograficaNnpDao.getSolicitudReporteUtilEagerLoadNNGP(pArchivo);
	}

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
	public ArchivoTramiteH4 saveSolicitudProvistaNng(ArchivoTramiteH4 pSolicitud) throws Exception {
    	return reporteUtilizacionNoGeograficaNnpDao.saveOrUpdate(pSolicitud);
	}

	@Override
	public ArchivoTramiteH5 saveSolicitudEspecificoNng(ArchivoTramiteH5 pSolicitud) throws Exception {
		return reporteUtilizacionNoGeograficaNneDao.saveOrUpdate(pSolicitud);
	}

	@Override
	public List<ReporteUtilH3103NNG> getListIdArchivoNng(BigDecimal idArchivo) {
		return reporteUtilizacionNoGeograficaNnDao.getListIdArchivoNng(idArchivo);
	}

	@Override
	public List<ReporteUtilH3104NNGP> getListIdArchivoNngp(BigDecimal idArchivo) {
		return reporteUtilizacionNoGeograficaNnpDao.getListIdArchivoNngp(idArchivo);
	}

	@Override
	public List<ReporteUtilH3105NNGE> getListIdArchivoNnge(BigDecimal idArchivo) {
		return reporteUtilizacionNoGeograficaNneDao.getListIdArchivoNnge(idArchivo);
	}
	
	@Override
	public List<Oficio> getOficiosBySolicitud(BigDecimal idSol) {
		return oficiosService.getOficiosBySolicitud(idSol);
	}
	
}
