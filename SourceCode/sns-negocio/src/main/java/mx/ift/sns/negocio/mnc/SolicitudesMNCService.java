package mx.ift.sns.negocio.mnc;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import mx.ift.sns.dao.mnc.IEstructuraMNCDao;
import mx.ift.sns.dao.mnc.IMNCDao;
import mx.ift.sns.dao.mnc.IRangoMNCBitacoraDao;
import mx.ift.sns.dao.mnc.IRangoMNCDao;
import mx.ift.sns.dao.mnc.ISolicitudAsignacionMNCDao;
import mx.ift.sns.dao.mnc.ISolicitudCesionMNCDao;
import mx.ift.sns.dao.solicitud.IClasificacionArchivisticaDao;
import mx.ift.sns.dao.solicitud.IEstadoSolicitudDao;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.AsignacionCodigoAsignadoMNC;
import mx.ift.sns.modelo.mnc.CesionSolicitadaMNC;
import mx.ift.sns.modelo.mnc.EstatusRangoMNC;
import mx.ift.sns.modelo.mnc.EstructuraMNC;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.MNCPK;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.RangoMNCBitacora;
import mx.ift.sns.modelo.mnc.RangoMNCPK;
import mx.ift.sns.modelo.mnc.SolicitudAsignacionMNC;
import mx.ift.sns.modelo.mnc.SolicitudCesionMNC;
import mx.ift.sns.modelo.mnc.asignacion.DetalleConsultaAsignacionMNC;
import mx.ift.sns.modelo.mnc.asignacion.DetalleConsultaSugerenciaAsignacionMNC;
import mx.ift.sns.modelo.mnc.cesion.DetalleConsultaCesionMNC;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoAsignacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.IBitacoraService;
import mx.ift.sns.utils.date.FechasUtils;

/**
 * Implementación del servicio de Solicitudes para Codigos de red móvil.
 */
@Stateless(name = "SolicitudesMNCService", mappedName = "SolicitudesMNCService")
@Remote(ISolicitudesMNCService.class)
public class SolicitudesMNCService implements ISolicitudesMNCService {

	/** Tipo de MNC´s que tienen los MSIN libres o totalmente asignados a un proveedor */
	private static final String MNC_NUEVOS_COMPLETOS = "N";
	
    /** Tipo de MNC´s que tienen los MSIN ocupados/una parte asignada a un PST */
	private static final String MNC_ASIGNADOS_INCOMPLETOS = "A";

	/** Valor que indica la cantidad máxima de MSIN que puede tener un MNC */
	private static final String CANTIDAD_MAXIMA_MSIN = "1000000000";

	/** Servicio de Bitácora. */
    @EJB
    private IBitacoraService bitacoraService;

    /** DAO de EstadoSolicitud. */
    @Inject
    private IEstadoSolicitudDao estadoSolicitudDao;

	/** DAO Solicitudes de Asignacion MNC. */
    @Inject
    private ISolicitudAsignacionMNCDao solicitudAsignacionMNCDao;

    /** DAO Solicitudes de Cesión MNC. */
    @Inject
    private ISolicitudCesionMNCDao solicitudCesionMNCDao;
    
    /** DAO de clasificacion archivistica. */
    @Inject
    private IClasificacionArchivisticaDao clasificacionArchivisticaDao;

    /** DAO de tipos de estructura. */
    @Inject
    private IEstructuraMNCDao tipoEstructuraDao;

    /** DAO de código de red móvil. */
    @Inject
    private IMNCDao mncDao;

    /** DAO del rango de código de red móvil. */
    @Inject
    private IRangoMNCDao rangoDao;

    /** DAO de la bitácora de rango de código de red móvil. */
    @Inject
    private IRangoMNCBitacoraDao rangoBitacoraDao;
    

    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public List<EstadoSolicitud> findAllEstadosSolicitud() {
        return estadoSolicitudDao.findAllEstadosTramiteSolicitud();
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public ClasificacionArchivistica getClasificacionArchivisticaByClaveTramite(String claveTramite)
            throws Exception {
        return clasificacionArchivisticaDao.getClasificacionArchivisticaByClaveTramite(claveTramite);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<ClasificacionArchivistica> findAllClasificacionesArchivisticas() throws Exception {
        return clasificacionArchivisticaDao.findAllClasificacionesArchivisticas();
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<EstructuraMNC> findAllTiposEstructuras() throws Exception {
    	return tipoEstructuraDao.findAllTiposEstructuras();
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public EstructuraMNC getTipoEstructuraById(BigDecimal idEstructuraMNC) throws Exception {
    	return tipoEstructuraDao.getTipoEstructuraById(idEstructuraMNC);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public MNC getMNCById(MNCPK idMNC) throws Exception {
    	return mncDao.getMNCbyId(idMNC);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<MNC> obtenerMNCCompletosPorIdEstructura(BigDecimal idEstructura) throws Exception {
    	return mncDao.obtenerMNCCompletosPorIdEstructura(idEstructura);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<MNC> obtenerMNCIncompletosPorIdEstructura(BigDecimal idEstructura) throws Exception {
    	return mncDao.obtenerMNCIncompletosPorIdEstructura(idEstructura);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<MNC> obtenerMNCIncompletosPorIdPSTAsignatario(BigDecimal idPSTAsignatario) throws Exception {
    	return mncDao.obtenerMNCIncompletosPorIdPSTAsignatario(idPSTAsignatario);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<MNC> obtenerMNCPorIdPSTAsignatario(BigDecimal idPSTAsignatario) throws Exception {
    	return mncDao.obtenerMNCPorIdPSTAsignatario(idPSTAsignatario);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public RangoMNC findCodigoRedMovilPorIDyPorProveedor(BigDecimal idMNC, Proveedor pProveedor) throws Exception {
    	return rangoDao.findCodigoRedMovilPorIDyPorProveedor(idMNC, pProveedor);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<RangoMNC> findCodigoRedMovilPorProveedor(Proveedor pProveedor) throws Exception {
    	return rangoDao.findCodigoRedMovilPorProveedor(pProveedor);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public int findAllSolicitudesAsignacionCount(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud) throws Exception {
    	return solicitudAsignacionMNCDao.findAllSolicitudesAsignacionCount(pFiltrosSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<DetalleConsultaAsignacionMNC> findAllSolicitudesAsignacion(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud)
            throws Exception {
    	return solicitudAsignacionMNCDao.findAllSolicitudesAsignacion(pFiltrosSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public int findAllSolicitudesCesionCount(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud) throws Exception {
    	return solicitudCesionMNCDao.findAllSolicitudesCesionCount(pFiltrosSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<DetalleConsultaCesionMNC> findAllSolicitudesCesion(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud)
            throws Exception {
    	return solicitudCesionMNCDao.findAllSolicitudesCesion(pFiltrosSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudCesionMNC getSolicitudCesionById(BigDecimal pConsecutivo) {
        return solicitudCesionMNCDao.getSolicitudCesionById(pConsecutivo);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudCesionMNC getSolicitudCesionAndCesionesSolicitadasById(BigDecimal pConsecutivo) {
    	return solicitudCesionMNCDao.getSolicitudCesionAndCesionesSolicitadasById(pConsecutivo);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudAsignacionMNC getSolicitudAsignacionById(BigDecimal pConsecutivo) {
        return solicitudAsignacionMNCDao.getSolicitudAsignacionById(pConsecutivo);
    }
 
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudAsignacionMNC getSolicitudAsignacionAndAsignacionesSolicitadasById(BigDecimal pConsecutivo) {
        return solicitudAsignacionMNCDao.getSolicitudAsignacionAndAsignacionesSolicitadasById(pConsecutivo);
    }
    
	@Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudAsignacionMNC saveSolicitudAsignacion(SolicitudAsignacionMNC pSolicitud) {
		return solicitudAsignacionMNCDao.saveOrUpdate(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public SolicitudCesionMNC saveSolicitudCesion(SolicitudCesionMNC pSolicitud) {
		return solicitudCesionMNCDao.saveOrUpdate(pSolicitud);
	}

	@Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
	public String cancelarSolicitudCesion(BigDecimal idSolicitudCesion) throws Exception {

		StringBuffer sbMensajeError = new StringBuffer();
		
		//1.- Buscamos el registro completo en la BD (junto con sus cesiones solicitadas)
		SolicitudCesionMNC solicitudCesion = solicitudCesionMNCDao.getSolicitudCesionById(idSolicitudCesion);

		//2.- Revisamos cada una de las cesiones solicitadas para ver si se pueden cancelar
		for (CesionSolicitadaMNC cesion : solicitudCesion.getCesionesSolicitadas()) {
			
			if (cesion.getEstatus().getCodigo().equalsIgnoreCase(EstadoCesionSolicitada.CEDIDO)) {
				sbMensajeError.append("No es posible cancelar la solicitud debido a que el código de");
				sbMensajeError.append(" red móvil ").append(cesion.getMnc().getId().getIdMNC());
				sbMensajeError.append(" ya fue cedido.");
				sbMensajeError.append(" La fecha de implementación es: ");
				sbMensajeError.append(FechasUtils.fechaToString(cesion.getFechaImplementacion()));
				break;
			} 
		}

		//3.- Si hubo un error regresamos ya el mensaje
		if (!sbMensajeError.toString().isEmpty()) {
			return sbMensajeError.toString();
		}
		
		//4.- Actualizamos las cesiones solicitadas para cancelar
		for (CesionSolicitadaMNC cesion : solicitudCesion.getCesionesSolicitadas()) {
			
			//Cambiamos el estado a cancelada
            EstadoCesionSolicitada statusCancelada = new EstadoCesionSolicitada();
            statusCancelada.setCodigo(EstadoCesionSolicitada.CANCELADO);
            cesion.setEstatus(statusCancelada);
            
            //Registramos en la bitácora ese movimiento
            StringBuilder sbBitacora = new StringBuilder();
            sbBitacora.append("Cancelada cesión de MNC ").append(cesion.getMnc().getId().getIdMNC());
            bitacoraService.add(solicitudCesion, sbBitacora.toString());
		}

		//5.- Cambiamos el estatus de la solicitud
		EstadoSolicitud estatusCancelada = new EstadoSolicitud();
		estatusCancelada.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
		solicitudCesion.setEstadoSolicitud(estatusCancelada);
		
		//6.- Guardamos todos los cambios hechos a la solicitud
		solicitudCesionMNCDao.saveOrUpdate(solicitudCesion);
		
		return "";
	}

	@Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
	public String cancelarSolicitudAsignacion(BigDecimal idSolicitudAsignacion) throws Exception {

		StringBuffer sbMensajeError = new StringBuffer();
		
		//1.- Buscamos el registro completo en la BD (junto con sus asignaciones solicitadas)
		SolicitudAsignacionMNC solicitudAsignacion = solicitudAsignacionMNCDao.getSolicitudAsignacionById(idSolicitudAsignacion);

		//2.- Revisamos cada una de las asignaciones solicitadas para ver si se pueden cancelar
		for (AsignacionCodigoAsignadoMNC asignacion : solicitudAsignacion.getAsignacionesSolicitadas()) {
			
			if (asignacion.getEstatus().getCodigo().equalsIgnoreCase(EstadoAsignacionSolicitada.ASIGNADO)) {
				sbMensajeError.append("No es posible cancelar la solicitud debido a que el código de");
				sbMensajeError.append(" red móvil ").append(asignacion.getMnc().getId().getIdMNC());
				sbMensajeError.append(" ya fue asignado.");
				break;
			}
		}

		//3.- Si hubo un error regresamos ya el mensaje
		if (!sbMensajeError.toString().isEmpty()) {
			return sbMensajeError.toString();
		}
		
		//4.- Actualizamos las asignaciones solicitadas para cancelar
		for (AsignacionCodigoAsignadoMNC asignacion : solicitudAsignacion.getAsignacionesSolicitadas()) {
			
			//Cambiamos el estado a cancelada
            EstadoAsignacionSolicitada statusCancelada = new EstadoAsignacionSolicitada();
            statusCancelada.setCodigo(EstadoAsignacionSolicitada.CANCELADO);
            asignacion.setEstatus(statusCancelada);
            
            //Registramos en la bitácora ese movimiento
            StringBuilder sbBitacora = new StringBuilder();
            sbBitacora.append("Cancelada asignación de MNC ");
            bitacoraService.add(solicitudAsignacion, sbBitacora.toString());
		}

		//5.- Cambiamos el estatus de la solicitud
		EstadoSolicitud estatusCancelada = new EstadoSolicitud();
		estatusCancelada.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
		solicitudAsignacion.setEstadoSolicitud(estatusCancelada);
		
		//6.- Guardamos todos los cambios hechos a la solicitud
		solicitudAsignacionMNCDao.saveOrUpdate(solicitudAsignacion);
		
		return "";
	}
	
	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public SolicitudAsignacionMNC applyAsignacionesSolicitadasYActualizaEstatusSolicitud(SolicitudAsignacionMNC pSolicitud) throws Exception {

		pSolicitud = this.applyAsignacionesSolicitadas(pSolicitud);

		if (pSolicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {
		
			EstadoSolicitud estatusSolicitud = new EstadoSolicitud();
			estatusSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
			pSolicitud.setEstadoSolicitud(estatusSolicitud);
			pSolicitud.setFechaAsignacion(new Date());

			pSolicitud = solicitudAsignacionMNCDao.saveOrUpdate(pSolicitud);
		}

		// Guardamos los cambios
        return pSolicitud;
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public SolicitudAsignacionMNC applyAsignacionesSolicitadas(SolicitudAsignacionMNC pSolicitud) throws Exception {

		EstadoAsignacionSolicitada estatusAsignado = new EstadoAsignacionSolicitada();
		estatusAsignado.setCodigo(EstadoAsignacionSolicitada.ASIGNADO);
		
		EstatusRangoMNC estatusRangoAsignado = new EstatusRangoMNC();
		estatusRangoAsignado.setIdEstatusRango(EstatusRangoMNC.ASIGNADO);

		for (AsignacionCodigoAsignadoMNC codigoSolicitado : pSolicitud.getAsignacionesSolicitadas()) {

			if (codigoSolicitado.getEstatus().getCodigo().equals(EstadoAsignacionSolicitada.PENDIENTE)) {

				RangoMNCBitacora registroBitacora = new RangoMNCBitacora();
				
				//1.- Buscamos si ya existe el rango relacionado al MNC (en caso de que si, hay un error o es una actualización)
				RangoMNC rango = rangoDao.obtenerRangoMNCPorMNC(codigoSolicitado.getMnc());
				
				
				if (rango != null) {
					
					//Validamos que el proveedor aún tenga asignado el rango, si no, mandamos una excepción con la información
					if (!rango.getAsignatario().getId().equals(pSolicitud.getProveedorSolicitante().getId())) {
						throw new Exception("NUEVO_ASIGNATARIO|"+rango.getMnc().getId().getIdMNC()+"|"+rango.getAsignatario().getNombre());
					}
					
					//Validamos que el rango siga en asignado, si cambio, mandamos excepcion
					if (!rango.getEstatusRangoMNC().getIdEstatusRango().equals(EstatusRangoMNC.ASIGNADO)) {
						throw new Exception("CAMBIO_ESTATUS|"+rango.getMnc().getId().getIdMNC()+"|"+rango.getEstatusRangoMNC().getDescripcion());
					}

					//2.- Actualizamos el nuevo rango y la fecha de modificación
					rango.setFechaModificacionAsignacion(FechasUtils.getFechaHoy());
					rango.setMsinFin(codigoSolicitado.getMsinFin());
					rango.setMsinInicio(codigoSolicitado.getMsinInicio());
					rango.setSolicitud(pSolicitud);
					
				} else {

					//2.- Generamos el registro para el rango MNC con la asignación para el cesionario
					rango = new RangoMNC();
					RangoMNCPK idRango = new RangoMNCPK();
					idRango.setIdMCC(codigoSolicitado.getMnc().getId().getIdMCC());
					idRango.setIdMNC(codigoSolicitado.getMnc().getId().getIdMNC());
					idRango.setIdEstructuraMNC(codigoSolicitado.getMnc().getId().getIdEstructuraMNC());
					rango.setId(idRango);
					rango.setAsignatario(pSolicitud.getProveedorSolicitante());
					rango.setConsecutivoAsignacion(pSolicitud.getId());
					rango.setEstatusRangoMNC(estatusRangoAsignado);
					rango.setFechaAsignacion(FechasUtils.getFechaHoy());
					rango.setMnc(codigoSolicitado.getMnc());
					rango.setMsinFin(codigoSolicitado.getMsinFin());
					rango.setMsinInicio(codigoSolicitado.getMsinInicio());
					rango.setSolicitud(pSolicitud);

				}

				rangoDao.saveOrUpdate(rango);
				
				//3.- Generamos el registro de la bitacora con la información del rango
				registroBitacora.setMnc(rango.getMnc());
				registroBitacora.setMsinCompletos(codigoSolicitado.getMsinCompletos());
				registroBitacora.setMsinCantidad(codigoSolicitado.getMsinCantidad());
				registroBitacora.setMsinInicio(codigoSolicitado.getMsinInicio());
				registroBitacora.setMsinFin(codigoSolicitado.getMsinFin());
				registroBitacora.setAsignatario(rango.getAsignatario());
				registroBitacora.setFechaCreacion(new Date());

				rangoBitacoraDao.saveOrUpdate(registroBitacora);

				//4.- Actualizamos el estatus de los códigos solicitados en la solicitud y la fecha de asignacion
				codigoSolicitado.setEstatus(estatusAsignado);
				codigoSolicitado.setFechaAsignacion(FechasUtils.getFechaHoy());
			}
		}

		return solicitudAsignacionMNCDao.saveOrUpdate(pSolicitud);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public SolicitudCesionMNC applyCesionesSolicitadasYActualizaEstatusSolicitud(SolicitudCesionMNC pSolicitud) throws Exception {

		//1.- Aplicación de cesiones
		pSolicitud = this.applyCesionesSolicitadas(pSolicitud);

		//2.- Cambio de estatus a la solicitud
		if (pSolicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {

			EstadoSolicitud estatusSolicitud = new EstadoSolicitud();
			estatusSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
			pSolicitud.setEstadoSolicitud(estatusSolicitud);
			pSolicitud.setFechaAsignacion(new Date());
	
			pSolicitud = solicitudCesionMNCDao.saveOrUpdate(pSolicitud);
		}

		// Guardamos los cambios
        return pSolicitud;
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public SolicitudCesionMNC applyCesionesSolicitadas(SolicitudCesionMNC pSolicitud) throws Exception {

		// Parseamos las fechas para eliminar las horas y minutos
        Date fHoy = FechasUtils.getFechaHoy();

        // Estado para las cesiones que se ejecuten.
		EstadoCesionSolicitada estatusCesionado = new EstadoCesionSolicitada();
		estatusCesionado.setCodigo(EstadoCesionSolicitada.CEDIDO);

		// Estado programada para las cesiones.
        EstadoCesionSolicitada estatusProgramado = new EstadoCesionSolicitada();
        estatusProgramado.setCodigo(EstadoCesionSolicitada.PROGRAMADO);
		
		for (CesionSolicitadaMNC codigoSolicitado : pSolicitud.getCesionesSolicitadas()) {

			if (codigoSolicitado.getEstatus().getCodigo().equals(EstadoCesionSolicitada.PENDIENTE)) {
				
				//1.- Buscamos si ya existe el rango relacionado al MNC (en caso de que si, hay un error o es una actualización)
				RangoMNC rango = rangoDao.obtenerRangoMNCPorMNC(codigoSolicitado.getMnc());
				
				//Validamos que el proveedor aún tenga asignado el rango, si no, mandamos una excepción con la información
				if (!rango.getAsignatario().getId().equals(pSolicitud.getProveedorSolicitante().getId())) {
					throw new Exception("NUEVO_ASIGNATARIO|"+rango.getMnc().getId().getIdMNC()+"|"+rango.getAsignatario().getNombre());
				}
				
				//Validamos que el rango siga en asignado, si cambio, mandamos excepcion
				if (!rango.getEstatusRangoMNC().getIdEstatusRango().equals(EstatusRangoMNC.ASIGNADO)) {
					throw new Exception("CAMBIO_ESTATUS|"+rango.getMnc().getId().getIdMNC()+"|"+rango.getEstatusRangoMNC().getDescripcion());
				}

				//2.- Revisamos si va a ser programado o va a ser implementado
                Date fImplementacion = FechasUtils.parseFecha(codigoSolicitado.getFechaImplementacion());
                int respFechas = fHoy.compareTo(fImplementacion);

                if (respFechas < 0) { // PROGRAMADO
                	//Codigo
                	codigoSolicitado.setEstatus(estatusProgramado);
                	//Rango
                	EstatusRangoMNC rangoProgramado = new EstatusRangoMNC();
                	rangoProgramado.setIdEstatusRango(EstatusRangoMNC.PROGRAMADO);
                	rango.setEstatusRangoMNC(rangoProgramado);
                } else { // IMPLEMENTADO
                	//Codigo
                	codigoSolicitado.setEstatus(estatusCesionado);
                	//Rango
    				rango.setAsignatario(pSolicitud.getProveedorCesionario());
    				rango.setSolicitud(pSolicitud);
                }

				rangoDao.saveOrUpdate(rango);

			}
		}

		return solicitudCesionMNCDao.saveOrUpdate(pSolicitud);
	}

	@Override
	public List<DetalleConsultaSugerenciaAsignacionMNC> 
		obtenerSugerenciasCantidadMsinParaAsignar(String tipoMNCSeleccionado, MNC mnc, BigDecimal idPst) throws Exception {
		
		List<DetalleConsultaSugerenciaAsignacionMNC> listaBitacora = new ArrayList<DetalleConsultaSugerenciaAsignacionMNC>();
		int identificadorCount = 1;
		
		//1.- Obtenemos el registro de la bitacora relacionado al MNC y al PST (en caso de que exista)
		RangoMNCBitacora bitacora = rangoBitacoraDao.findFirstBitacoraPorMNCyPorProveedor(mnc.getId().getIdMNC(), idPst);

		//2.- Validamos si hay un registro para generar la sugerencia en base al último registro
		if (bitacora != null) {
			
			BigInteger msinCantidadActual = new BigInteger(mnc.getRangoMNC().getMsinFin()).add(new BigInteger("1")); //sumamos uno para que de la cantidad real
			BigInteger msinUltimaCantidad = new BigInteger(bitacora.getMsinCantidad());
			BigInteger msinUltimaCantidadMasActual = msinCantidadActual.add(msinUltimaCantidad);

			//2.1.-Validamos que la ultima cantidad no exceda el máximo para poderla sugereir
			if (msinUltimaCantidadMasActual.compareTo(new BigInteger(CANTIDAD_MAXIMA_MSIN)) <= 0) {

				DetalleConsultaSugerenciaAsignacionMNC sugerenciaPorBitacora = new DetalleConsultaSugerenciaAsignacionMNC();
				sugerenciaPorBitacora.setId(identificadorCount);
				sugerenciaPorBitacora.setDescripcion("Última cantidad msin capturada para el MNC:");
				sugerenciaPorBitacora.setCantidadMSIN(msinUltimaCantidad.toString());
				listaBitacora.add(sugerenciaPorBitacora);
				identificadorCount++;
			}
		} 

		//3.- Validamos el tipo de MNC seleccionado y en base a eso se genera otra sugerencia
		if (tipoMNCSeleccionado.equalsIgnoreCase(MNC_NUEVOS_COMPLETOS)) {
			
			DetalleConsultaSugerenciaAsignacionMNC sugerenciaPorBitacora = new DetalleConsultaSugerenciaAsignacionMNC();
			sugerenciaPorBitacora.setId(identificadorCount);
			sugerenciaPorBitacora.setDescripcion("El 50% msin del MNC:");
			sugerenciaPorBitacora.setCantidadMSIN("500000000");
			listaBitacora.add(sugerenciaPorBitacora);
			
		} else if (tipoMNCSeleccionado.equalsIgnoreCase(MNC_ASIGNADOS_INCOMPLETOS)) {

			BigInteger msinCantidadActual = new BigInteger(mnc.getRangoMNC().getMsinFin()).add(new BigInteger("1")); //sumamos uno para que de la cantidad real
			BigInteger msinCantidadMaxima = new BigInteger(CANTIDAD_MAXIMA_MSIN);
			BigInteger msinRestantes = msinCantidadMaxima.subtract(msinCantidadActual);
			
			DetalleConsultaSugerenciaAsignacionMNC sugerenciaPorBitacora = new DetalleConsultaSugerenciaAsignacionMNC();
			sugerenciaPorBitacora.setId(identificadorCount);
			sugerenciaPorBitacora.setDescripcion("El restante de la cantidad de msin del MNC:");
			sugerenciaPorBitacora.setCantidadMSIN(msinRestantes.toString());
			listaBitacora.add(sugerenciaPorBitacora);
		}
		
		return listaBitacora;
	}
}
