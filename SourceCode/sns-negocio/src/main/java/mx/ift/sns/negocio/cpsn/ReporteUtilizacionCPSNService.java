package mx.ift.sns.negocio.cpsn;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.transaction.Transactional;

import mx.ift.sns.dao.cpsn.IReporteUtilizacionCPSNDao;
import mx.ift.sns.dao.solicitud.IEstadoSolicitudDao;
import mx.ift.sns.modelo.cpsn.ArchivoTramiteH6H1;
import mx.ift.sns.modelo.cpsn.ReporteUtilH3106H1CPSN;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesCpsn;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.ConfiguracionFacade;
import mx.ift.sns.negocio.oficios.IOficiosService;
import mx.ift.sns.negocio.psts.IProveedoresService;

@Stateless(name = "ReporteUtilizacionCPSNService", mappedName = "ReporteUtilizacionCPSNService")
@Remote(IReporteUtilizacionCPSNService.class)
public class ReporteUtilizacionCPSNService extends ConfiguracionFacade implements IReporteUtilizacionCPSNService {

	/** Servicio de oficios. */
	@EJB
	private IOficiosService oficiosService;
	
	/** Servicio de Proveedores. */
    @EJB
    private IProveedoresService proveedoresService;
    
    @Inject
    private IReporteUtilizacionCPSNDao reporteUtilizacionCPSNDao;
    
    /** DAO de Estados Solicitud. */
    @Inject
    private IEstadoSolicitudDao estadoSolicitudDao;
	
	@Override
	public List<Proveedor> findAllProveedores() throws Exception {
		 return proveedoresService.findAllProveedores();
	}

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<EstadoSolicitud> findAllEstadosRU() throws Exception {
        return estadoSolicitudDao.findAllEstadosTramiteRU();
    }
	
	@Override
	@Transactional
	public List<ArchivoTramiteH6H1> findH3106H1CPSN(FiltroBusquedaSolicitudesCpsn pFiltrosSolicitud) {
		return reporteUtilizacionCPSNDao.findH3106H1CPSN(pFiltrosSolicitud, "H3106H01");
	}
	
    @Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
    public int findH3106H1CPSNCount(FiltroBusquedaSolicitudesCpsn pFiltrosSolicitud) {
        return reporteUtilizacionCPSNDao.findAllH3106H1CPSNCount(pFiltrosSolicitud, "H3106H01");
    }

	@Override
	public ArchivoTramiteH6H1 getReportesH6H1ById(BigDecimal idArchivo) {
		return reporteUtilizacionCPSNDao.getReportesH1ById(idArchivo);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public ArchivoTramiteH6H1 getSolicitudReporteUtilEagerLoad(ArchivoTramiteH6H1 pArchivo) {
	    return reporteUtilizacionCPSNDao.getSolicitudReporteUtilEagerLoad(pArchivo);
	}

	@Override
	public ArchivoTramiteH6H1 saveSolicitudRu(ArchivoTramiteH6H1 pArchivo) {
		return reporteUtilizacionCPSNDao.saveOrUpdate(pArchivo);
	}

	@Override
	public List<ReporteUtilH3106H1CPSN> getListIdArchivoCPSN(BigDecimal idArchivo) {
		return reporteUtilizacionCPSNDao.getListIdArchivoCPSN(idArchivo);
	}

	@Override
	public List<Oficio> getOficiosBySolicitud(BigDecimal idSol) {
		return oficiosService.getOficiosBySolicitud(idSol);
	}

}
