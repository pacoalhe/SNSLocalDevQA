package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.MNCAutoLiberacion;
import mx.ift.sns.modelo.cauto.MNCAutoLiberacionSolicitada;
import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

/**
 * Interface con los métodos del Servicio de Solicitudes de Liberación/Devolución de MNC
 * @author MAVO
 * @since 26 de septiembre de 2023
 */
public interface IMNCLiberacionService {
	
	 /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de MNCAutoLiberacion
     */
     List<MNCAutoLiberacion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object MNCAutoLiberacion
     */
     MNCAutoLiberacion saveOrUpdateMNCLiberacion(MNCAutoLiberacion entidad) throws Exception;

    /**
     * Método que permite almacenar una solicitud de liberación en la BD
     * @param solicitud a guardar
     * @return regresa la solicitud almacenada
     * @throws Exception
     */
      SolicitudLiberacionMnc saveSolicitudLiberacion(SolicitudLiberacionMnc solicitud) throws Exception;
    /**
     * Consulta de info para el rango de MSIN de MNC mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de MNCAutoLiberacion
     */
     List<MNCAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
    
    /**
     * Consulta de info para el rango de MSIN de MNC mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de MNCAutoLiberacionSolicitada
     */
    List<MNCAutoLiberacionSolicitada> findLiberacionByIdSolicitud(BigDecimal idSolicitud) throws Exception;
    
    /**
     * Permite conocer si un MNC está asignado a un PST
     * @param mnc a consultar
     * @return regresa verdadero cuando sí existe
     */
      boolean existeRangoMncAsigado(MNC mnc, BigDecimal idProveedor) throws Exception;
    
    /***
     * Método que obtiene el objeto MNC completo a partir del código de 3 dígitos
     * @param mnc
     * @return
     */
     MNC findMNCComplete(Integer mnc) throws Exception;
    
    /**
     * Método que obtiene los datos completos de la asignación que actualmente tiene un MNC
     * @param MNC a consulta
     * @return rango cosmpleto con datos de asignación actual
     * @throws Exception
     */
      RangoMNC obtieneDatosRangoMNC (MNC mnc) throws Exception;
      
      /**
       * Método que permite conocer el estatus de una solicitud
       * @param solicitud
       * @return Estatus de la solicitud deseada
       * @throws Exception
       */
       EstadoSolicitud getEstatusSolicitud(SolicitudLiberacionMnc solicitud) throws Exception;
    
      /**
       * Libera un rango completo de MNC
       * @param pLibSol Información de la liberación solicitada
       * @param pInmediata Indica si la fecha de implementación es inmediata (true) o programada (false)
       * @return Código de EstadoLiberacionSolicitada indicando el nuevo estado de la liberación solicitada.
       * @throws Exception en caso de error.
       */
      String liberarRangoCompleto(LiberacionSolicitadaMnc pLibSol, boolean pInmediata) throws Exception;

      /**
       * Recupera el Rango original donde esta contenida la fracción indicada por los parámetros.
       * @param mcc Identificador de la Clave de Servicio.
       * @param mnc Indentificador de la Serie.
       * @param msinInicio Inicio de Fracción
       * @param msinFinal Fin de Fracción
       * @param proveedor Asignatario del rango.
       * @return RangoMNC
       */
      RangoMNC getRangoMncParametros(BigDecimal mcc, BigDecimal mnc, String msinInicio,
	            String msinFinal, Proveedor proveedor);
      
      /**
       * Libera un rango sin fraccionar.
       * @param pLibSol Información de la liberación solicitada
       * @param pInmediata Indica si la fecha de implementación es inmediata (true) o programada (false)
       * @return Código de EstadoLiberacionSolicitada indicando el nuevo estado de la liberación solicitada.
       * @throws Exception en caso de error.
       */
      String liberarCancelarRangoCompleto(LiberacionSolicitadaMnc pLibSol, boolean pInmediata) throws Exception;

      /***
       * 
       * @param pRangoMnc
       * @return
       * @throws Exception
       */
      RangoMNC saveRangoMNC(RangoMNC pRangoMnc) throws Exception;
      
      /***
       * 
       * @param pRangoMnc
       * @throws Exception
       */
      void removeRangoMNC(RangoMNC pRangoMnc) throws Exception;
      
      RangoMNC getDataRangoMnc(BigDecimal mcc, BigDecimal mnc, String msinInicio, Proveedor proveedor);
}
