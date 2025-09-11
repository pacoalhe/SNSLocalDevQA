/**
 * 
 */
package mx.ift.sns.negocio.mnc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import mx.ift.sns.dao.mnc.ILiberacionSolicitadaMncDao;
import mx.ift.sns.dao.mnc.IRangoMNCDao;
import mx.ift.sns.dao.mnc.ISolicitudLiberacionMncDao;
import mx.ift.sns.modelo.filtros.FiltroBusquedaRangosMnc;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.EstatusRangoMNC;
import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.MNCPK;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.mnc.liberacion.DetalleConsultaLiberacionMNC;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.cauto.IMNCLiberacionService;
import mx.ift.sns.utils.date.FechasUtils;

/**
 * Clase de implementación de los métodos del Servicio de Solicitudes de Liberación/Devolución de MNC
 * @author MAVO
 * @since 19 de septiembre de 2023
 * 
 */
@Stateless(name = "SolicitudesLiberacionMncService", mappedName = "SolicitudesLiberacionMncService")
@Remote(ISolicitudesLiberacionMncService.class)
public class SolicitudesLiberacionMncService implements ISolicitudesLiberacionMncService {

	/**Servicio de liberación**/
	@EJB 
	private IMNCLiberacionService MNCLiberacionService;
	
	/** DAO de liberación de MNC . */
    @Inject
    private ILiberacionSolicitadaMncDao liberacionSolicitadaDao;
    
    /** DAO de liberación de MNC . */
    @Inject
	private ISolicitudLiberacionMncDao solicitudLiberacionDao;
    
    @Inject
    private IRangoMNCDao rangoMncDao;

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudLiberacionMnc getSolicitudLiberacionById(BigDecimal pConsecutivo) {
        return solicitudLiberacionDao.getSolicitudLiberacionById(pConsecutivo);
    }
    
	public LiberacionSolicitadaMnc getDatosSolicitud(SolicitudLiberacionMnc solicitud)  throws Exception{
		return liberacionSolicitadaDao.getDatosSolicitud(solicitud);
	}
	
	@Override
    public SolicitudLiberacionMnc getSolicitudLiberacionMncEagerLoad(BigDecimal idSolicitud) throws Exception{
        return solicitudLiberacionDao.getSolicitudLiberacionMncEagerLoad(idSolicitud);
    }
	
	 @Override
     public List<DetalleConsultaLiberacionMNC> findAllSolicitudesLiberacion(FiltroBusquedaSolicitudesMNC filtros) throws Exception{
    	 return solicitudLiberacionDao.getListSolicitudesLiberacionMnc( filtros);
     }
     
     @Override
     public int findAllSolicitudesLiberacionCount (FiltroBusquedaSolicitudesMNC filtros) throws Exception{
    	 return  solicitudLiberacionDao.findAllSolicitudesLiberacioMnCCount ( filtros);
     }
     
     @Override
     public int findAllMncAsignadosCount (FiltroBusquedaRangosMnc pFiltros) throws Exception{
    	 MNC mnc= new MNC();
    	 MNCPK mncPk = new MNCPK();
    	 mncPk.setIdMNC(pFiltros.getMnc());
    	 mnc.setId(mncPk);
    	 RangoMNC rango = rangoMncDao.obtenerRangoMNCPorMNC(mnc);
    	 if (rango != null ) {
    		 return 1;
    	 }else {
    		 return 0;
    	 }
     }
     
     @Override
     public boolean existeRangoMncAsigadoPorProveedor (Proveedor pst) throws Exception{
    	
    	return rangoMncDao.existeRangoMncAsigadoPorProveedor(pst);
    	
     }
     
     @Override
     public List<RangoMNC> findAllMncAsignados (FiltroBusquedaRangosMnc pFiltros) throws Exception{
    	 List<RangoMNC> listaRangos = new ArrayList<RangoMNC>();
    	 MNC mnc= new MNC();
    	 MNCPK mncPk = new MNCPK();
    	 mncPk.setIdMNC(pFiltros.getMnc());
    	 mnc.setId(mncPk);
    	 listaRangos.add( rangoMncDao.obtenerRangoMNCPorMNC(mnc));
    	return listaRangos;
    			
     }
     
     @Override
     @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
     public SolicitudLiberacionMnc aplicaLiberacionesSolicitadas(SolicitudLiberacionMnc solicitud) throws Exception {

         // Parseamos las fechas para eliminar las horas y minutos
         Date fHoy = FechasUtils.getFechaHoy();

         EstadoLiberacionSolicitada estatusLiberado = new EstadoLiberacionSolicitada();
         estatusLiberado.setCodigo(EstadoLiberacionSolicitada.LIBERADO);

         EstadoLiberacionSolicitada estatusReserva = new EstadoLiberacionSolicitada();
         estatusReserva.setCodigo(EstadoLiberacionSolicitada.PERIODO_RESERVA);

         // Agrupamos las liberaciones por rango
         HashMap<String, List<LiberacionSolicitadaMnc>> rangosByLiberacion = new HashMap<String, List<LiberacionSolicitadaMnc>>(1);

         boolean todoLiberado = true;

         for (LiberacionSolicitadaMnc libSol : solicitud.getLiberacionesSolicitadas()) {
             // Ignoramos las liberaciones que ya se hayan ejecutado.
             if (libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)
                     || libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
                 // Recuperamos la InformaciÃ³n del Rango al que se ha solicitado Liberar
                 RangoMNC rangoOriginal = MNCLiberacionService.getRangoMncParametros(
                         libSol.getMnc().getId().getIdMCC(),
                         libSol.getMnc().getId().getIdMNC(),
                         libSol.getMsinInicio(),
                         libSol.getMsinFinal(),
                         libSol.getProveedor());

                 String key = rangoOriginal.getId() != null ? rangoOriginal.getId().toString() : null;
                 if (!rangosByLiberacion.containsKey(key)) {
                     rangosByLiberacion.put(key, new ArrayList<LiberacionSolicitadaMnc>());
                 }
                 rangosByLiberacion.get(key).add(libSol);
             }
         }

         // Si solo existe una liberaciÃ³n sobre una rango y los lÃ­mites del rango coinciden, es que se
         // quiere ceder el rango completo. 
         for (String rangoKey : rangosByLiberacion.keySet()) {
             
             	LiberacionSolicitadaMnc libSol = rangosByLiberacion.get(rangoKey).get(0);
                 Date fImplementacion = FechasUtils.parseFecha(libSol.getFechaLiberacion());

                 String resultado = MNCLiberacionService.liberarCancelarRangoCompleto(libSol, fHoy.equals(fImplementacion));
                 

                 todoLiberado = todoLiberado && resultado.equals(EstadoLiberacionSolicitada.LIBERADO);

                 // Marcamos el nuevo estado de la liberaciÃ³n
                 if (resultado.equals(EstadoLiberacionSolicitada.LIBERADO)) {
                     libSol.setEstatus(estatusLiberado);
                 } else if (resultado.equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
                     libSol.setEstatus(estatusReserva);
                 }

              
         }

         return MNCLiberacionService.saveSolicitudLiberacion(solicitud);
     }
	
     @Override
	 @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
     public SolicitudLiberacionMnc aplicaLiberacionesSolicitadasConEstatus(SolicitudLiberacionMnc solicitud)throws Exception{
    	 
    	        // Parseamos las fechas para eliminar las horas y minutos
    	        Date fHoy = FechasUtils.getFechaHoy();

    	        EstadoLiberacionSolicitada estatusLiberado = new EstadoLiberacionSolicitada();
    	        estatusLiberado.setCodigo(EstadoLiberacionSolicitada.LIBERADO);

    	        EstadoLiberacionSolicitada estatusReserva = new EstadoLiberacionSolicitada();
    	        estatusReserva.setCodigo(EstadoLiberacionSolicitada.PERIODO_RESERVA);

    	        // Agrupamos las liberaciones por rango
    	        HashMap<String, List<LiberacionSolicitadaMnc>> rangosByLiberacion = new HashMap<String, List<LiberacionSolicitadaMnc>>(
    	                1);

    	        boolean todoLiberado = true;

    	        for (LiberacionSolicitadaMnc libSol : solicitud.getLiberacionesSolicitadas()) {
    	            // Ignoramos las liberaciones que ya se hayan ejecutado.
    	            if (libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)
    	                    || libSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
    	                // Recuperamos la InformaciÃ³n del Rango al que se ha solicitado Liberar
    	            	RangoMNC rangoOriginal = MNCLiberacionService.getRangoMncParametros(
    	                        libSol.getMnc().getId().getIdMCC(),
    	                        libSol.getMnc().getId().getIdMNC(),
    	                        libSol.getMsinInicio(),
    	                        libSol.getMsinFinal(),
    	                        libSol.getProveedor());

    	                String key = rangoOriginal.getId() != null ? rangoOriginal.getId().toString() : null;
    	                if (!rangosByLiberacion.containsKey(key)) {
    	                    rangosByLiberacion.put(key, new ArrayList<LiberacionSolicitadaMnc>());
    	                }
    	                rangosByLiberacion.get(key).add(libSol);
    	            }
    	        }

    	        // Si solo existe una liberaciÃ³n sobre una rango y los lÃ­mites del rango coinciden, es que se
    	        // quiere ceder el rango completo. Si no, se quieren realizar fracciones sobre rangos.
    	        for (String rangoKey : rangosByLiberacion.keySet()) {
    	            
    	                LiberacionSolicitadaMnc libSol = rangosByLiberacion.get(rangoKey).get(0);
    	                Date fImplementacion = FechasUtils.parseFecha(libSol.getFechaLiberacion());

    	                String resultado = MNCLiberacionService.liberarRangoCompleto(libSol, fHoy.equals(fImplementacion));
    	                
    	                todoLiberado = todoLiberado && resultado.equals(EstadoLiberacionSolicitada.LIBERADO);

    	                // Marcamos el nuevo estado de la liberaciÃ³n
    	                if (resultado.equals(EstadoLiberacionSolicitada.LIBERADO)) {
    	                    libSol.setEstatus(estatusLiberado);
    	                } else if (resultado.equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
    	                    libSol.setEstatus(estatusReserva);
    	                }

    	             
    	        }

    	        // Comprobamos si se han efectuado todas las liberaciones
    	        if (!rangosByLiberacion.isEmpty()) {

    	            EstadoSolicitud es = new EstadoSolicitud();
    	            if (todoLiberado) {
    	                // Marcamos la solcitud como Terminada.
    	                es.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
    	                solicitud.setFechaAsignacion(new Date());
    	            } else {
    	                // Marcamos la solcitud como En TrÃ¡mite (por si antes estaba terminada)
    	                es.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
    	                solicitud.setFechaAsignacion(null);
    	            }
    	            solicitud.setEstadoSolicitud(es);

    	            // Guardamos los cambios
    	            return MNCLiberacionService.saveSolicitudLiberacion(solicitud);

    	        } else {
    	            if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {

    	                // Para solicitudes con todas las liberaciones realizadas que estÃ©n en TrÃ¡mite se ha de
    	                // actualizar el estado. Se da Ã©ste caso cuando se eliminan todas las liberaciones pendientes
    	                // y solo quedan las liberaciones liberadas o canceladas

    	                EstadoSolicitud es = new EstadoSolicitud();
    	                es.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
    	                solicitud.setEstadoSolicitud(es);
    	                solicitud.setFechaAsignacion(new Date());
    	                return MNCLiberacionService.saveSolicitudLiberacion(solicitud);
    	            } else {
    	                // Si no han habido cambios no hace falta actualizar la solicitud.
    	                return solicitud;
    	            }
    	        }
    	    }
     
     
     @Override
     public PeticionCancelacion cancelLiberacionCancelacion(LiberacionSolicitadaMnc pLibSol, boolean pUseCheck) throws Exception {
         PeticionCancelacion checkCancelacion = null;
         if (pUseCheck) {
             checkCancelacion = this.checkCancelLiberacionCancelada(pLibSol);
         } else {
             checkCancelacion = new PeticionCancelacion();
             checkCancelacion.setCancelacionPosible(true);
         }

         if (checkCancelacion.isCancelacionPosible()) {
             RangoMNC rango = null;
             
                 rango = this.getRangosMnc(
                         pLibSol.getMnc(), 
                         pLibSol.getMsinInicio(), 
                         pLibSol.getProveedor());
             

             // Comprobamos que el rango siga existiendo para poder reestablecerlo. Si no
             // existe permitimos la cancelaciÃ³n igualmente para poder eliminar la liberaciÃ³n solicitada.
             if (rango != null) {
                 if (!rango.getEstatusRangoMNC().getIdEstatusRango().equals(EstatusRangoMNC.ASIGNADO)) {
                     // Estado Asignado para Rangos
                     EstatusRangoMNC statusAsignado = new EstatusRangoMNC();
                     statusAsignado.setIdEstatusRango(EstatusRangoMNC.ASIGNADO);

                     Solicitud solicitudAnterior = new Solicitud();
                     solicitudAnterior.setId(pLibSol.getConsecutivoAsignacion());
                     //TODO
                     //rango.setSolicitud(solicitudAnterior);
                     rango.setEstatusRangoMNC(statusAsignado);
                     //TODO
                     //rango.setFechaFinReserva(null);
                     MNCLiberacionService.saveRangoMNC(rango);
                 }

                 //bitacoraService.add("Rango reestablecido: " + rango.toString());
             }

             // Estado Cancelada para la liberaciÃ³n. Se actualiza al guardar la solicitud.
             EstadoLiberacionSolicitada statusLibSolCancelada = new EstadoLiberacionSolicitada();
             statusLibSolCancelada.setCodigo(EstadoLiberacionSolicitada.CANCELADO);
             pLibSol.setEstatus(statusLibSolCancelada);
         }

         return checkCancelacion;
     }
     
     @Override
     public RangoMNC getRangosMnc(MNC mnc, String pNumInicial, Proveedor pAsignatario) {
         return rangoMncDao.getDataRangoMnc(mnc.getId().getIdMCC(), mnc.getId().getIdMNC(), pNumInicial, pAsignatario);
     }
     
     /**
      * Comprueba si es posible la cancelaciÃ³n de una liberaciÃ³n.
      * @param pLibSol InformaciÃ³n de la liberaciÃ³n.
      * @return Objeto PeticionCancelacion con la informaciÃ³n del proceso.
      * @throws Exception En caso de error.
      */
     private PeticionCancelacion checkCancelLiberacionCancelada(LiberacionSolicitadaMnc pLibSol) throws Exception {
         PeticionCancelacion checkCancelacion = new PeticionCancelacion();
         checkCancelacion.setCancelacionPosible(true);

         if (pLibSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)
                 || pLibSol.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PERIODO_RESERVA)) {
             // Comprobamos que exista el Consecutivo de la Solicitud que creÃ³ el rango para poder reasignÃ¡rselo.
             // Es necesario comprobarlo ya que puede haber rangos mal migrados que no dispongan de ese dato y
             // fallarÃ­a la cancelaciÃ³n
             if (pLibSol.getConsecutivoAsignacion() == null) {
                 StringBuffer sbError = new StringBuffer();
                 sbError.append("La siguiente numeraciÃ³n pendiente de liberaciÃ³n no dispone ");
                 sbError.append("de informaciÃ³n del trÃ¡mite de asignaciÃ³n que la generÃ³: ").append(pLibSol);
                 checkCancelacion.setMensajeError(sbError.toString());
                 checkCancelacion.setCancelacionPosible(false);
             }
         } else {
             StringBuffer sbAviso = new StringBuffer();
             sbAviso.append("No es posible cancelar la liberaciÃ³n del rango con ");
             sbAviso.append("MCC: ").append(pLibSol.getMnc().getId().getIdMCC()).append(", ");
             sbAviso.append("MNC:").append(pLibSol.getMnc().getId().getIdMNC()).append(", ");
             sbAviso.append("N.Inicio: ").append(pLibSol.getMsinInicio()).append(". ");
             sbAviso.append("La fecha de implementaciÃ³n (");
             sbAviso.append(FechasUtils.fechaToString(pLibSol.getFechaLiberacion()));
             sbAviso.append(") y periodo de reserva (");
             sbAviso.append(FechasUtils.fechaToString(pLibSol.getFechaFinReserva()));
             sbAviso.append(") ya se han cumplido.");
             checkCancelacion.setCancelacionPosible(false);
             checkCancelacion.setMensajeError(sbAviso.toString());
         }
         return checkCancelacion;
     }

}
