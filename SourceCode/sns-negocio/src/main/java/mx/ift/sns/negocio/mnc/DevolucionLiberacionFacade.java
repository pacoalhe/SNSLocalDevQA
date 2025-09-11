/**
 * 
 */
package mx.ift.sns.negocio.mnc;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.solicitud.IClasificacionArchivisticaDao;
import mx.ift.sns.dao.solicitud.IEstadoSolicitudDao;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.filtros.FiltroBusquedaRangosMnc;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.mnc.liberacion.DetalleConsultaLiberacionMNC;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.ConfiguracionFacade;
import mx.ift.sns.negocio.PeticionCancelacion;
import mx.ift.sns.negocio.cauto.IMNCLiberacionService;
import mx.ift.sns.negocio.cidn.devolucion.ISolicitudDevolucionService;
import mx.ift.sns.negocio.oficios.IOficiosService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Servicio de manejo de solicitudes MNC de los Beans
 * @author MAVO
 * @since 20 de septiembre de 2023
 * @version 1.0
 */
@Stateless(name = "DevolucionLiberacionFacade", mappedName = "DevolucionLiberacionFacade")
@Remote(IDevolucionLiberacionFacade.class)
public class DevolucionLiberacionFacade extends ConfiguracionFacade implements IDevolucionLiberacionFacade{

    /** Logger de la clase. */
    private static final Logger log = LoggerFactory.getLogger(DevolucionLiberacionFacade.class);

  
    /*
     * Injección de otros servicios
     */
    /**Servicio de Solicitud de liberaciones*/
    @EJB(name="MNCLiberacionService")
	private IMNCLiberacionService mncLiberacionService;
    
    /**Servicio de Solicitud de liberaciones y liberaciones solicitdas*/
    @EJB(name="SolicitudesLiberacionMncService")
	private ISolicitudesLiberacionMncService solLiberacionesMncService;
    
    /**
	 * Servicio de datos del proveedor
	 */
    @EJB
    private IProveedoresService proveedoresService;
    
    /** Service de Oficios. */
    @EJB
    private IOficiosService oficiosService;
    
    @EJB
    private ISolicitudDevolucionService solicitudDevolucionService;
    /** 

    /** DAO de clasificacion archivistica. */
    @Inject
    private IClasificacionArchivisticaDao clasificacionArchivisticaDao;
    
    /*
     * Injección de DAOs
     */
    /** DAO de EstadoSolicitud. */
    @Inject
    private IEstadoSolicitudDao estadoSolicitudDao;
    
    /**
     * Métodos de consulta de datos generales
     */
    @Override
     public List<TipoDestinatario> getAllTiposDestinatario()throws Exception{
    	 return oficiosService.findAllTiposDestinatario();
     }

    @Override
    public List<TipoDestinatario> findAllTiposDestinatarioParaFiltros() throws Exception {
        return oficiosService.findAllTiposDestinatarioParaFiltros();
    }
     
     @Override 
     public List<Proveedor> findAllProveedores() throws Exception{
    		 return proveedoresService.findAllProveedoresActivos();
     }
     
     @Override
     public List<EstadoSolicitud> findAllEstadosSolicitud() throws Exception{
    	 return estadoSolicitudDao.findAllEstadosTramiteSolicitud();
     }
     
     @Override
     public List<Contacto> getRepresentantesLegales(String pTipoContacto, BigDecimal pIdProveedor) {
         return proveedoresService.getRepresentantesLegales(pTipoContacto, pIdProveedor);
     }
     
     @Override
     public List<ClasificacionArchivistica> findAllClasificacionesArchivisticas() throws Exception {
         return clasificacionArchivisticaDao.findAllClasificacionesArchivisticas();
     }
     
     @Override
     public boolean existeConcesionarioConvenioConBcd(Proveedor proveedor) {
         return proveedoresService.existeConcesionarioConvenioConBcd(proveedor);
     }
    
    /*********************MÉTODOS DE CONSULTA DE DATOS DE MNC*****************/
    
     public boolean isSolicitudEjecutada (SolicitudLiberacionMnc solicitud) throws Exception{
	    boolean estatusValido=false;
	    boolean asignacionValida=false;
    	 try{

	    	//Obtenemos el estatus de la solicitud
	 		EstadoSolicitud estatus= mncLiberacionService.getEstatusSolicitud(solicitud);
	 		//Busca los datos de los rangos de la solicitud
	 		LiberacionSolicitadaMnc liberacionSol = solLiberacionesMncService.getDatosSolicitud(solicitud);
	     	 //revisamos si los rangos aun estan asignados al mismo proveedor
	 		RangoMNC rangos=mncLiberacionService.obtieneDatosRangoMNC(liberacionSol.getMnc());
	 		
	 		//Si el estatus de la solicitud es diferente a terminada, se activa bandera para poder cancelar la solicitud
	 		if(estatus.getCodigo().equalsIgnoreCase("T"))
	 			estatusValido=true;
	 		
	     	 //Si el rango aun está asignado al mismo proveedor, se activa bandera para poder cancelar la solicitud
	     	if(rangos.getAsignatario().getId().compareTo(liberacionSol.getProveedor().getId())==0)
	     		asignacionValida=true;
    	 }catch(Exception e) {
    		 log.error("Se produjo un error en DevolucionLiberacionFacade en el método isSolicitudEjecutada"+e.getStackTrace());
    	 }
    	 
     	if(estatusValido && asignacionValida) {
     		return true;
     	}else {
     		return false;
     	}
     	
     }
     
     @Override
     public SolicitudLiberacionMnc getSolicitudLiberacionById(BigDecimal pConsecutivo) {
         return solLiberacionesMncService.getSolicitudLiberacionById(pConsecutivo);
     }
     
     @Override
     public boolean existeRangoMncAsigadoPorProveedor(Proveedor proveedor) throws Exception{
         return solLiberacionesMncService.existeRangoMncAsigadoPorProveedor(proveedor);
     }
    
     @Override
     public SolicitudLiberacionMnc getSolicitudAsignacionEagerLoad(BigDecimal idSolicitud) throws Exception{
         return solLiberacionesMncService.getSolicitudLiberacionMncEagerLoad(idSolicitud);
     }
    
     @Override
     public List<DetalleConsultaLiberacionMNC> findAllSolicitudesLiberacion(FiltroBusquedaSolicitudesMNC filtros) throws Exception{
    	 return solLiberacionesMncService.findAllSolicitudesLiberacion( filtros);
     }
     
     @Override
     public int findAllSolicitudesLiberacionCount (FiltroBusquedaSolicitudesMNC filtros) throws Exception{
    	 return  solLiberacionesMncService.findAllSolicitudesLiberacionCount ( filtros);
     }
    
     /*
      * Método que obtiene la lista de MNC asignados por filtro
      */
     @Override
     public List<RangoMNC>findAllMncAsignados  (FiltroBusquedaRangosMnc pFiltros)throws Exception{
    	 return solLiberacionesMncService.findAllMncAsignados (pFiltros);
     }
     
     /*
      * Método que obtiene la cantidad de MNC asignados por filtro
      */
     @Override
     public int findAllMncAsignadosCount (FiltroBusquedaRangosMnc pFiltros) throws Exception{
    	 return solLiberacionesMncService.findAllMncAsignadosCount(pFiltros);
     }
     
     
     /*
      * Métodos de guardado de datos
      */
     
     public SolicitudLiberacionMnc saveSolicitudLiberacion(SolicitudLiberacionMnc solicitud) throws Exception{
    	 return mncLiberacionService.saveSolicitudLiberacion(solicitud);
     }
     
     public PeticionCancelacion cancelLiberacionCanelacion (LiberacionSolicitadaMnc libSol, boolean estado) throws Exception{
    	 return solLiberacionesMncService.cancelLiberacionCancelacion(libSol, estado);
     }
          
     public RangoMNC getRangosMnc(MNC mnc,String msinInicio, Proveedor proveedor )throws Exception{
    	 return solLiberacionesMncService.getRangosMnc( mnc, msinInicio,  proveedor);
     }
     
     public SolicitudLiberacionMnc aplicaLiberacionesSolicitadas(SolicitudLiberacionMnc solicitud)throws Exception{
    	 return solLiberacionesMncService.aplicaLiberacionesSolicitadas(solicitud);
     }
     public SolicitudLiberacionMnc aplicaLiberacionesSolicitadasConEstatus(SolicitudLiberacionMnc solicitud)throws Exception{
    	 return solLiberacionesMncService.aplicaLiberacionesSolicitadasConEstatus(solicitud);
     }
     
     public List<CatalogoCodigosPst> findCodigosIdByPst(BigDecimal pstId, String estatus){
    	 return solicitudDevolucionService.findCodigosIdByPst(pstId, estatus);
     }
  
}
