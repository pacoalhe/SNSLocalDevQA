/**
 * 
 */
package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.IMNCLiberacionDAO;
import mx.ift.sns.dao.mnc.IMNCDao;
import mx.ift.sns.dao.mnc.IRangoMNCDao;
import mx.ift.sns.dao.mnc.ISolicitudLiberacionMncDao;
import mx.ift.sns.modelo.cauto.MNCAutoLiberacion;
import mx.ift.sns.modelo.cauto.MNCAutoLiberacionSolicitada;
import mx.ift.sns.modelo.mnc.EstatusRangoMNC;
import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.RangoMNCPK;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.utils.date.FechasUtils;

/**
 * Servicio que permite consulta y guardado de datos de carga de archivos de liberación
 * @author MAVO
 * @since 25 de septiembre de 2023
 * @version 1.0
 */
@Stateless(name = "MNCLiberacionService", mappedName = "MNCLiberacionService")
@Remote(IMNCLiberacionService.class)
public class MNCLiberacionService implements IMNCLiberacionService{
	
	/** DAO de liberación Auto de MNC . */
    @Inject
	private IMNCLiberacionDAO liberacionDAO;
    
    /** DAO de liberación de MNC . */
    @Inject
	private ISolicitudLiberacionMncDao solicitudLiberacionDao;
    
    
    /** DAO de MNC . */
    @Inject
	private IMNCDao mncDAO;
    
    /** DAO de rangos de MNC */
    @Inject
    private IRangoMNCDao rangoMNCDao;
    
    //TODO arreglar este posible error del int
	@Override
	public List<MNCAutoLiberacion> findAll() throws Exception {
		return liberacionDAO.findAll();
	}

	@Override
	public MNCAutoLiberacion saveOrUpdateMNCLiberacion(MNCAutoLiberacion entidad) throws Exception {
		return liberacionDAO.saveOrUpdateMNCLiberacion(entidad);
	}

	@Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudLiberacionMnc saveSolicitudLiberacion(SolicitudLiberacionMnc solicitud) throws Exception{
        return solicitudLiberacionDao.saveOrUpdate(solicitud);
    }

	@Override
	public List<MNCAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return liberacionDAO.findByIdSolicitud(idSolicitud);
	}
	
	@Override
	public List<MNCAutoLiberacionSolicitada> findLiberacionByIdSolicitud(BigDecimal idSolicitud) throws Exception {
		return liberacionDAO.findLiberacionByIdSolicitud(idSolicitud);
	}
    
	@Override
	public boolean existeRangoMncAsigado(MNC mnc, BigDecimal idProveedor) throws Exception{
		return rangoMNCDao.existeRangoMncAsigado(mnc, idProveedor);
	}
	@Override
	public MNC findMNCComplete(Integer mnc)  throws Exception{
		return mncDAO.findMNCComplete(mnc);
	}
	
	@Override
	public RangoMNC obtieneDatosRangoMNC (MNC mnc) throws Exception{
		return rangoMNCDao.obtenerRangoMNCPorMNC(mnc);
	}
	
	@Override
	public EstadoSolicitud getEstatusSolicitud(SolicitudLiberacionMnc solicitud) throws Exception{
		return liberacionDAO.getEstatusSolicitud(solicitud);
	}

	 @Override
	    public String liberarRangoCompleto(LiberacionSolicitadaMnc pLibSol, boolean pInmediata) throws Exception {

	        // Tenemos en cuenta los minutos.
	        Date fHoy = new Date();
	        boolean fFinReservaCumplida = pLibSol.getFechaFinReserva() == null ? true :
	                (fHoy.compareTo(FechasUtils.getFechaImplementacionReal(pLibSol.getFechaFinReserva())) >= 0);

	        boolean fImplementacionCumplida = 
	                (fHoy.compareTo(FechasUtils.getFechaImplementacionReal(pLibSol.getFechaLiberacion())) >= 0);

	        // sbTraza.append(", Fecha Implementación Cumplida: ").append(fImplementacionCumplida);
	        // sbTraza.append(", Fecha Fin Reserva Cumplida: ").append(fFinReservaCumplida);
	        // LOGGER.info(sbTraza.toString());
	        // bitacoraService.add(pLibSol.getSolicitudLiberacion(), sbTraza.toString());

	        // El rango nunca debería ser nulo ya que queda reservado.
	        RangoMNC rango = this.getDataRangoMnc(
	                pLibSol.getMnc().getId().getIdMCC(),
	                pLibSol.getMnc().getId().getIdMNC(),
	                pLibSol.getMsinInicio(),
	                pLibSol.getProveedor());

	        // Si no se ha cumplido la fecha de implementación no se hace nada.
	        if ((!pInmediata) && (!fImplementacionCumplida)) {
	            // Estado Reservado para Rangos con fecha de implementación no cumplida.
	        	EstatusRangoMNC statusReservado = new EstatusRangoMNC();
	            statusReservado.setIdEstatusRango(EstatusRangoMNC.RESERVADO);
	            rango.setEstatusRangoMNC(statusReservado);
	            //rango.setSolicitud(pLibSol.getSolicitudLiberacion());
	            this.saveRangoMNC(rango);

	            // Trazas de Bitácora.
	            //bitacoraService.add(pLibSol.getSolicitudLiberacion(), "Rango reservado: " + rango.toString());

	            return EstadoLiberacionSolicitada.PENDIENTE;
	        }

	        // Control de Periodo de Reserva
	        if (fFinReservaCumplida) {
	            // Eliminamos el Rango original.
	            this.removeRangoMNC(rango);

	            // Trazas de Bitácora.
	            //bitacoraService.add(pLibSol.getSolicitudLiberacion(), "Rango liberado: " + rango.toString());

	            return EstadoLiberacionSolicitada.LIBERADO;

	        } else {
	            // Fecha de implementación cumplida pero periodo de reserva no.
	            EstatusRangoMNC estatusReserva = new EstatusRangoMNC();
	            estatusReserva.setIdEstatusRango(EstatusRangoMNC.PERIODO_RESERVA);
	            rango.setEstatusRangoMNC(estatusReserva);
	            //rango.setSolicitud(pLibSol.getSolicitudLiberacion());
	            //rango.setFechaFinReserva(pLibSol.getFechaFinReserva());
	            this.saveRangoMNC(rango);

	            // Trazas de Bitácora.
	            //bitacoraService.add(pLibSol.getSolicitudLiberacion(), "Rango en periodo de reserva: " + rango.toString());

	            return EstadoLiberacionSolicitada.PERIODO_RESERVA;
	        }
	    }
	 
	 @Override
	    public String liberarCancelarRangoCompleto(LiberacionSolicitadaMnc pLibSol, boolean pInmediata) throws Exception {

	        // Tenemos en cuenta los minutos.
	        Date fHoy = new Date();
	        boolean fFinReservaCumplida = pLibSol.getFechaFinReserva() == null ? true :
	            (fHoy.compareTo(FechasUtils.getFechaImplementacionReal(pLibSol.getFechaFinReserva())) >= 0);

	        boolean fImplementacionCumplida = 
	            (fHoy.compareTo(FechasUtils.getFechaImplementacionReal(pLibSol.getFechaLiberacion())) >= 0);


	        // sbTraza.append(", Fecha Implementación Cumplida: ").append(fImplementacionCumplida);
	        // sbTraza.append(", Fecha Fin Reserva Cumplida: ").append(fFinReservaCumplida);
	        // LOGGER.info(sbTraza.toString());
	        // bitacoraService.add(pLibSol.getSolicitudLiberacion(), sbTraza.toString());

	        // El rango nunca debería ser nulo ya que queda reservado.
	        RangoMNC rango = this.getDataRangoMnc(
	                pLibSol.getMnc().getId().getIdMCC(),
	                pLibSol.getMnc().getId().getIdMNC(),
	                pLibSol.getMsinInicio(),
	                pLibSol.getProveedor());

	        // Si no se ha cumplido la fecha de implementación no se hace nada.
	        if ((!pInmediata) && (!fImplementacionCumplida)) {
	            // Estado Reservado para Rangos con fecha de implementación no cumplida.
	            EstatusRangoMNC statusReservado = new EstatusRangoMNC();
	            statusReservado.setIdEstatusRango(EstadoRango.RESERVADO);

	            rango.setEstatusRangoMNC(statusReservado);
	            rango.setSolicitud(pLibSol.getSolicitudLiberacionMnc());
	            //rango.setFechaFinReserva(pLibSol.getFechaFinReserva());
	            this.saveRangoMNC(rango);

	            // Trazas de Bitácora.
	            //bitacoraService.add(pLibSol.getSolicitudLiberacionCancelacion(), "Rango reservado: " + rango.toString());
	            return EstadoLiberacionSolicitada.PENDIENTE;
	        }

	        // Control de Periodo de Reserva
	        if (fFinReservaCumplida) {
	            // Eliminamos el Rango original.
	            this.removeRangoMNC(rango);

	            // Trazas de Bitácora.
	            //bitacoraService.add(pLibSol.getSolicitudLiberacionCancelacion(), "Rango liberado: " + rango.toString());

	            return EstadoLiberacionSolicitada.LIBERADO;

	        } else {
	            // Fecha de implementación cumplida pero periodo de reserva no.
	            EstatusRangoMNC estatusReserva = new EstatusRangoMNC();
	            estatusReserva.setIdEstatusRango(EstadoRango.PERIODO_RESERVA);
	            rango.setEstatusRangoMNC(estatusReserva);
	            rango.setSolicitud(pLibSol.getSolicitudLiberacionMnc());
	            //rango.setFechaFinReserva(pLibSol.getFechaFinReserva());
	            this.saveRangoMNC(rango);

	            // Trazas de Bitácora.
	            //bitacoraService.add(pLibSol.getSolicitudLiberacionCancelacion(), "Rango en periodo de reserva: " + rango.toString());

	            return EstadoLiberacionSolicitada.PERIODO_RESERVA;
	        }
	    }
	 
	 @Override
	public RangoMNC getRangoMncParametros(BigDecimal mcc, BigDecimal mnc, String msinInicio,
	        String msinFinal, Proveedor proveedor) {
	    return rangoMNCDao.getRangoMncParametros(mcc, mnc, msinInicio, msinFinal, proveedor);
	}
	 
	 @Override
		public RangoMNC getDataRangoMnc(BigDecimal mcc, BigDecimal mnc, String msinInicio, Proveedor proveedor) {
		    return rangoMNCDao.getDataRangoMnc(mcc, mnc, msinInicio, proveedor);
		}
	 
	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public RangoMNC saveRangoMNC(RangoMNC pRangoMnc) {
	    if (pRangoMnc.getId() == null) {
	    	pRangoMnc.setId(new RangoMNCPK());
	    	pRangoMnc.getId().setIdMCC(pRangoMnc.getMnc().getMcc().getIdMcc());
	    	pRangoMnc.getId().setIdMNC(pRangoMnc.getMnc().getId().getIdMNC());
	    }
	    return rangoMNCDao.saveOrUpdate(pRangoMnc);
	}
	 
	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public void removeRangoMNC(RangoMNC pRangoMnc) {
	 rangoMNCDao.delete(pRangoMnc);
	}
}
