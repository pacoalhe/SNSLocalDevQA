package mx.ift.sns.negocio.mnc;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
import mx.ift.sns.negocio.ConfiguracionFacade;
import mx.ift.sns.negocio.oficios.IOficiosService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Implementación del Facade de servicios para Códigos de Red Móvil.
 */
@Stateless(name = "CodigoMNCFacade", mappedName = "CodigoMNCFacade")
@Remote(ICodigoMNCFacade.class)
public class CodigoMNCFacade extends ConfiguracionFacade implements ICodigoMNCFacade {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CodigoMNCFacade.class);
	
	/** Servicio de Proveedores. */
    @EJB
    private IProveedoresService proveedoresService;
	
	/** Service de solicitudes de red móvil. */
    @EJB
    private ISolicitudesMNCService iSolicitudesMNCService;

    /** Service para la generación del reporte de análisis de asignación de MNC */
    @EJB
    private IReporteAnalisisAsignacionMNCService iReporteAnalisisAsignacionMNCService;

    /** Service de Oficios. */
    @EJB
    private IOficiosService oficiosService;


    @Override
    public List<TipoDestinatario> findAllTiposDestinatarioParaFiltros() throws Exception {
        return oficiosService.findAllTiposDestinatarioParaFiltros();
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
    public List<Proveedor> findAllProveedores() throws Exception {
        return proveedoresService.findAllProveedores();
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public List<Contacto> getRepresentantesLegales(String pTipoContacto, BigDecimal pIdProveedor) {
        return proveedoresService.getRepresentantesLegales(pTipoContacto, pIdProveedor);
    }

    @Override
    public List<EstadoSolicitud> findAllEstadosSolicitud() {
        return iSolicitudesMNCService.findAllEstadosSolicitud();
    }

    @Override
    public ClasificacionArchivistica getClasificacionArchivisticaByClaveTramite(String claveTramite)
            throws Exception {
        return iSolicitudesMNCService.getClasificacionArchivisticaByClaveTramite(claveTramite);
    }
    
    @Override
    public List<ClasificacionArchivistica> findAllClasificacionesArchivisticas() throws Exception {
        return iSolicitudesMNCService.findAllClasificacionesArchivisticas();
    }

    @Override
    public List<EstructuraMNC> findAllTiposEstructuras() throws Exception {
    	return iSolicitudesMNCService.findAllTiposEstructuras();
    }

    @Override
    public EstructuraMNC getTipoEstructuraById(BigDecimal idEstructuraMNC) throws Exception {
    	return iSolicitudesMNCService.getTipoEstructuraById(idEstructuraMNC);
    }

    @Override
    public MNC getMNCById(MNCPK idMNC) throws Exception {
    	return iSolicitudesMNCService.getMNCById(idMNC);
    }
    
    @Override
    public List<MNC> obtenerMNCCompletosPorIdEstructura(BigDecimal idEstructura) throws Exception {
    	return iSolicitudesMNCService.obtenerMNCCompletosPorIdEstructura(idEstructura);
    }
    
    @Override
    public List<MNC> obtenerMNCIncompletosPorIdEstructura(BigDecimal idEstructura) throws Exception {
    	return iSolicitudesMNCService.obtenerMNCIncompletosPorIdEstructura(idEstructura);
    }

    @Override
    public List<MNC> obtenerMNCIncompletosPorIdPSTAsignatario(BigDecimal idPSTAsignatario) throws Exception {
    	return iSolicitudesMNCService.obtenerMNCIncompletosPorIdPSTAsignatario(idPSTAsignatario);
    }

    @Override
    public List<MNC> obtenerMNCPorIdPSTAsignatario(BigDecimal idPSTAsignatario) throws Exception {
    	return iSolicitudesMNCService.obtenerMNCPorIdPSTAsignatario(idPSTAsignatario);
    }
   
    @Override
    public RangoMNC findCodigoRedMovilPorIDyPorProveedor(BigDecimal idMNC, Proveedor pProveedor) throws Exception {
    	return iSolicitudesMNCService.findCodigoRedMovilPorIDyPorProveedor(idMNC, pProveedor);
    }

    @Override
    public List<RangoMNC> findCodigoRedMovilPorProveedor(Proveedor pProveedor) throws Exception {
    	return iSolicitudesMNCService.findCodigoRedMovilPorProveedor(pProveedor);
    }

    @Override
    public int findAllSolicitudesAsignacionCount(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud) throws Exception {
    	return iSolicitudesMNCService.findAllSolicitudesAsignacionCount(pFiltrosSolicitud);
    }
    
    @Override
    public List<DetalleConsultaAsignacionMNC> findAllSolicitudesAsignacion(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud)
            throws Exception {
        return iSolicitudesMNCService.findAllSolicitudesAsignacion(pFiltrosSolicitud);
    }

    @Override
    public int findAllSolicitudesCesionCount(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud) throws Exception {
    	return iSolicitudesMNCService.findAllSolicitudesCesionCount(pFiltrosSolicitud);
    }
    
    @Override
    public List<DetalleConsultaCesionMNC> findAllSolicitudesCesion(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud)
            throws Exception {
        return iSolicitudesMNCService.findAllSolicitudesCesion(pFiltrosSolicitud);
    }
    
    @Override
    public SolicitudCesionMNC getSolicitudCesionById(BigDecimal pConsecutivo) {
        return iSolicitudesMNCService.getSolicitudCesionById(pConsecutivo);
    }

    @Override
    public SolicitudCesionMNC getSolicitudCesionAndCesionesSolicitadasById(BigDecimal pConsecutivo) {
    	return iSolicitudesMNCService.getSolicitudCesionAndCesionesSolicitadasById(pConsecutivo);
    }
 
    @Override
    public SolicitudAsignacionMNC getSolicitudAsignacionById(BigDecimal pConsecutivo) {
        return iSolicitudesMNCService.getSolicitudAsignacionById(pConsecutivo);
    }

    @Override
    public SolicitudAsignacionMNC getSolicitudAsignacionAndAsignacionesSolicitadasById(BigDecimal pConsecutivo) {
        return iSolicitudesMNCService.getSolicitudAsignacionAndAsignacionesSolicitadasById(pConsecutivo);
    }

	@Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudAsignacionMNC saveSolicitudAsignacion(SolicitudAsignacionMNC pSolicitud) {
		return iSolicitudesMNCService.saveSolicitudAsignacion(pSolicitud);
	}

	@Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudCesionMNC saveSolicitudCesion(SolicitudCesionMNC pSolicitud) {
		return iSolicitudesMNCService.saveSolicitudCesion(pSolicitud);
	}

	@Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
	public String cancelarSolicitudCesion(BigDecimal idSolicitudCesion) throws Exception {
		return iSolicitudesMNCService.cancelarSolicitudCesion(idSolicitudCesion);
	}

	@Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
	public String cancelarSolicitudAsignacion(BigDecimal idSolicitudAsignacion) throws Exception {
		return iSolicitudesMNCService.cancelarSolicitudAsignacion(idSolicitudAsignacion);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudAsignacionMNC applyAsignacionesSolicitadas(SolicitudAsignacionMNC pSolicitud) throws Exception {
		return iSolicitudesMNCService.applyAsignacionesSolicitadas(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudAsignacionMNC applyAsignacionesSolicitadasYActualizaEstatusSolicitud(SolicitudAsignacionMNC pSolicitud) throws Exception {
		return iSolicitudesMNCService.applyAsignacionesSolicitadasYActualizaEstatusSolicitud(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudCesionMNC applyCesionesSolicitadas(SolicitudCesionMNC pSolicitud) throws Exception {
		return iSolicitudesMNCService.applyCesionesSolicitadas(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudCesionMNC applyCesionesSolicitadasYActualizaEstatusSolicitud(SolicitudCesionMNC pSolicitud) throws Exception {
		return iSolicitudesMNCService.applyCesionesSolicitadasYActualizaEstatusSolicitud(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public List<DetalleConsultaSugerenciaAsignacionMNC> obtenerSugerenciasCantidadMsinParaAsignar(String tipoMNCSeleccionado, MNC mnc, BigDecimal idPst) throws Exception {
		return iSolicitudesMNCService.obtenerSugerenciasCantidadMsinParaAsignar(tipoMNCSeleccionado, mnc, idPst);
	}

	@Override
    @TransactionAttribute(TransactionAttributeType.NEVER)
	public InputStream generarReporteDeAnalisisDeAsignacion(Proveedor pstSolicitante) throws Exception {

		ByteArrayInputStream bais = null;
		try {

			bais = new ByteArrayInputStream(iReporteAnalisisAsignacionMNCService.generarReporteDeAnalisisDeAsignacion(pstSolicitante));

		} catch (Exception e) {
			LOGGER.error("Error en la creación del ByteArrayInputStream en el reporte de análisis de asignación de MNC");
            LOGGER.error(e.getMessage());
        }
        return bais;
		
	}
}
