package mx.ift.sns.dao.nng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NngCesionSolicitada;
import mx.ift.sns.modelo.cauto.NngLiberacionCancelacionSolicitada;
import mx.ift.sns.modelo.cauto.NngLiberacionDevolucionSolicitada;
import mx.ift.sns.modelo.cauto.NumSolicitadaNngAutoEntity;
import mx.ift.sns.modelo.nng.NumeracionSolicitadaNng;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.Solicitud;

/**
 * Interfaz del DAO de NumeracionSolicitadaNng.
 * @author X36155QU
 */
public interface INumeracionSolicitadaNngDao extends IBaseDAO<NumeracionSolicitadaNng> {

    /**
     * Obtiene todo a los que que se ha solicitado asignación de numeración por solicitud de asignación.
     * @param sol solicitud
     * @return lista
     */
    List<String> findAllClientesBySolicitud(Solicitud sol);

    /**
     * Comprueba si una numeracion solicitada tiene rango asociados.
     * @param numeracionSolicitada NumeracionSolicitadaNng
     * @return true/false
     */
    boolean isNumeracionSolicitadaWithRangos(NumeracionSolicitadaNng numeracionSolicitada);

    /**
     * Obtiene la numeraciones asignadas en una clave de servicio por año.
     * @param clave servicio
     * @param proveedor solicitante
     * @return totales
     */
    Integer getTotalNumeracionesSolicitadasByClave(String clave, Proveedor proveedor);
    
    
    /**
     * Obtiene todas las numeraciones de la tabla
     * @return listado de numeraciones
     */
    List<NumeracionSolicitadaNng> findAll();
  
    /**
     * Obtiene los datos de la numeración de una solicitud
     * @param idSolicitud 
     * @return lista de nuemraciones pertenecientes a la solicitud 
     */
    List<NumSolicitadaNngAutoEntity> findByIdSolicitud(BigDecimal idSolicitud);

    /**
     * Obtiene los datos de la numeración de una solicitud
     * @param idSolicitud 
     * @return lista de nuemraciones pertenecientes a la solicitud 
     */
    List<NngLiberacionCancelacionSolicitada> findByIdSolicitudLiberacionCancelacion(BigDecimal idSolicitud);

    /**
     * Obtiene los datos de la numeración de una solicitud
     * @param idSolicitud 
     * @return lista de nuemraciones pertenecientes a la solicitud 
     */
    List<NngCesionSolicitada> findByIdSolicitudCesionNNGEsp(BigDecimal idSolicitud);

    /**
     * Obtiene los datos de la numeración de una solicitud
     * @param idSolicitud 
     * @return lista de nuemraciones pertenecientes a la solicitud 
     */
    List<NngCesionSolicitada> findByIdSolicitudCesionNNGBlo(BigDecimal idSolicitud);
    
    /**
     * Obtiene los datos de la numeración de una solicitud
     * @param idSolicitud 
     * @return lista de nuemraciones pertenecientes a la solicitud 
     */
    List<NngLiberacionDevolucionSolicitada> findByIdSolicitudLiberacionDevolucion(BigDecimal idSolicitud);
}
