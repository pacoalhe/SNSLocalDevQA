package mx.ift.sns.negocio.cpsi;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import mx.ift.sns.dao.cpsi.IReporteUtilizacionCPSIDao;
import mx.ift.sns.dao.solicitud.IEstadoSolicitudDao;
import mx.ift.sns.modelo.cpsi.ArchivoTramiteH6H2;
import mx.ift.sns.modelo.cpsi.ReporteUtilH3106H2CPSI;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesCPSI;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.ConfiguracionFacade;
import mx.ift.sns.negocio.oficios.IOficiosService;
import mx.ift.sns.negocio.psts.IProveedoresService;

@Stateless(name = "ReporteUtilizacionCPSIService", mappedName = "ReporteUtilizacionCPSIService")
@Remote(IReporteUtilizacionCPSIService.class)
public class ReporteUtilizacionCPSIService extends ConfiguracionFacade implements IReporteUtilizacionCPSIService {

	 /** Servicio oficios. */
    @EJB
    private IOficiosService oficiosService;
	
	/** Servicio de Proveedores. */
    @EJB
    private IProveedoresService proveedoresService;
    
    @Inject
    private IReporteUtilizacionCPSIDao reporteUtilizacionCPSIDao;
    
    /** DAO de Estados Solicitud. */
    @Inject
    private IEstadoSolicitudDao estadoSolicitudDao;
	
	@Override
	public List<Proveedor> findAllProveedores() throws Exception {
		 return proveedoresService.findAllProveedores();
	}

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<EstadoSolicitud> findAllEstadosRU() {
        return estadoSolicitudDao.findAllEstadosTramiteRU();
    }

	@Override
	public List<ArchivoTramiteH6H2> findH3106H2CPSI(FiltroBusquedaSolicitudesCPSI pFiltrosSolicitud) {
		return reporteUtilizacionCPSIDao.findH3106H2CPSI(pFiltrosSolicitud, "H3106H02");
	}

	@Override
	public int findH3106H2CPSICount(FiltroBusquedaSolicitudesCPSI pFiltrosSolicitud) {
		return reporteUtilizacionCPSIDao.findAllH3106H2CPSICount(pFiltrosSolicitud, "H3106H02");
	}

	@Override
	public ArchivoTramiteH6H2 getSolicitudCpsiRuById(BigDecimal idSolicitud) throws Exception {
		return reporteUtilizacionCPSIDao.getSolicitudCpsiRuById(idSolicitud);
	}

	@Override
	public ArchivoTramiteH6H2 saveSolicitudRu(ArchivoTramiteH6H2 pArchivo) throws Exception {
		return reporteUtilizacionCPSIDao.saveOrUpdate(pArchivo);
	}

	@Override
	public ArchivoTramiteH6H2 getSolicitudReporteUtilEagerLoad(ArchivoTramiteH6H2 pArchivo) {
		return reporteUtilizacionCPSIDao.getSolicitudReporteUtilEagerLoad(pArchivo);
	}

	@Override
	public List<ReporteUtilH3106H2CPSI> getListIdArchivoCPSI(BigDecimal idArchivo) {
		return reporteUtilizacionCPSIDao.getListIdArchivoCPSI(idArchivo);
	}

	@Override
	public List<Oficio> getOficiosBySolicitud(BigDecimal idSol) {
		return oficiosService.getOficiosBySolicitud(idSol);
	}

}
