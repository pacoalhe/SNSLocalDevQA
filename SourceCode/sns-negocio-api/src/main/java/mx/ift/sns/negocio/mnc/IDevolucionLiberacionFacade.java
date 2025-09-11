/**
 * 
 */
package mx.ift.sns.negocio.mnc;

import java.math.BigDecimal;
import java.util.List;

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
import mx.ift.sns.negocio.IConfiguracionFacade;
import mx.ift.sns.negocio.PeticionCancelacion;

/**
 * Interfaz del Servicio de manejo de solicitudes MNC de los Beans
 * @author MAVO
 * @since 20 de septiembre de 2023
 * @version 1.0
 */
public interface IDevolucionLiberacionFacade extends IConfiguracionFacade {
	
	/**
     * Recupera una solicitud de liberación por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudLiberacionMnc
     */
	SolicitudLiberacionMnc getSolicitudLiberacionById(BigDecimal pConsecutivo);
	
	/**
     * Recupera la lista de registros del catálogo que en el campo 'ES_FILTRO_BUSQUEDA' tienen 1
     * Esta lista se usa en las pantallas de consulta como filtros
     * 
     * @return List<TipoDestinatario> , registros encontrados
     */
    List<TipoDestinatario> findAllTiposDestinatarioParaFiltros() throws Exception;
	
	/**
	 * Método que obtiene la lista de tipos de destinatarios para mostrar en el formulario de consulta de liberación MNC
	 * @return regresa la lista para llenar el combo
	 */
     List<TipoDestinatario> getAllTiposDestinatario() throws Exception;
    
    /**
     * Método que obtiene la lista de proveedores para mostrar en el formulario de consulta de liberación MNC
     * @return regresa la lista para llenar el combo
     */
     List<Proveedor> findAllProveedores() throws Exception;
    
    /**
     * Método que obtiene la lista de estatus de solicitudes para mostrar en el formulario de consulta de liberación MNC
     * @returnregresa la lista para llenar el combo
     */
     List<EstadoSolicitud> findAllEstadosSolicitud() throws Exception;
    
    /*********************MÉTODOS DE CONSULTA DE DATOS DE MNC*****************/
    /**
     * Método que permite conocer si la solicitud ya fue ejecutada
     * @param solicitud
     * @return true para cuando si se tienen relaciones
     */
    boolean isSolicitudEjecutada (SolicitudLiberacionMnc solicitud) throws Exception;
    
    /**
     * Método que permite obtener los datos del representante legal del proveedor.
     * @param pTipoContacto
     * @param pIdProveedor
     * @return
     * @throws Exception
     */
    List<Contacto> getRepresentantesLegales(String pTipoContacto, BigDecimal pIdProveedor)throws Exception;
    
    /**
     * Método que permite obtener la lista de clasificaciones archivisticas
     * @return lista de clasificaciones
     * @throws Exception
     */
     List<ClasificacionArchivistica> findAllClasificacionesArchivisticas() throws Exception;
    
    /**
     * Método que permite conocer si el proveedor tiene convenio o no
     * @param proveedor
     * @return
     */
     boolean existeConcesionarioConvenioConBcd(Proveedor proveedor);
     
     /**
      * Recupera una Solicitud de Liberación de Mnc  de la base de datos con todas sus dependencias cargadas.
      * @param solicitud
      * @return regresa la solicitud con todas sus dependencias
      * @throws Exception
      */
     SolicitudLiberacionMnc getSolicitudAsignacionEagerLoad(BigDecimal idSolicitud) throws Exception;
    
    /**
     * Método para guardar una solicitud de liberación de Mnc
     * @param solicitud
     * @return la solicitud guardada.
     */
    SolicitudLiberacionMnc saveSolicitudLiberacion(SolicitudLiberacionMnc solicitud) throws Exception;
    
    /**
     * Método para realizar el conteo de solicitudes de liberación que se cargan en la consulta por filtros
     * @param filtros de solicitudes MNC
     * @return número de solicitudes de liberación por filtro
     */
     int findAllSolicitudesLiberacionCount (FiltroBusquedaSolicitudesMNC filtros)throws Exception;
	
     /**
      * Método para obtener la lista de solicitudes de liberación que se cargan en la consulta por filtros
      * @param filtros de solicitudes MNC
      * @return lista de solicitudes de liberación por filtro
      */
     List<DetalleConsultaLiberacionMNC> findAllSolicitudesLiberacion(FiltroBusquedaSolicitudesMNC filtros) throws Exception;
     
     /*
      * Método que obtiene la lista de MNC asignados por filtro
      */
     List<RangoMNC>findAllMncAsignados  (FiltroBusquedaRangosMnc pFiltros)throws Exception;
     
     /*
      * Método que obtiene la cantidad de MNC asignados por filtro
      */
     int findAllMncAsignadosCount (FiltroBusquedaRangosMnc pFiltros) throws Exception;
     
	 /**
	 * Método que permite saber si un MNC está registrado  en la tabla de rango para un PST específico
	 * @param pst. pst al que deberá estar asignado
	 * @return true cueando está asignado.
	 */
	 boolean existeRangoMncAsigadoPorProveedor(Proveedor pst)throws Exception;
	
     
     PeticionCancelacion cancelLiberacionCanelacion (LiberacionSolicitadaMnc libSol, boolean estado) throws Exception;
     RangoMNC getRangosMnc(MNC mnc,String msinInicio, Proveedor proveedor )throws Exception;
     SolicitudLiberacionMnc aplicaLiberacionesSolicitadas(SolicitudLiberacionMnc solicitud)throws Exception;
     SolicitudLiberacionMnc aplicaLiberacionesSolicitadasConEstatus(SolicitudLiberacionMnc solicitud)throws Exception;
     
     /**
      * Método que permite conocer los códigos de un proveedor
      * @param pstId identificador del proveedor
      * @param estatus estatus del proveedor
      * @return
      */
     public List<CatalogoCodigosPst> findCodigosIdByPst(BigDecimal pstId, String estatus);
    

}
