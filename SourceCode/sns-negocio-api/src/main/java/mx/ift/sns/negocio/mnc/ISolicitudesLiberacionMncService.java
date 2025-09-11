/**
 * 
 */
package mx.ift.sns.negocio.mnc;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.filtros.FiltroBusquedaRangosMnc;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.mnc.liberacion.DetalleConsultaLiberacionMNC;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.negocio.PeticionCancelacion;

/**
 * Interfaz de Servicio de Solicitudes de Liberación/Devolución de MNC
 * @author MAVO
 * @since 19 de septiembre de 2023
 */
public interface ISolicitudesLiberacionMncService {
   
	/**
     * Recupera una solicitud de liberación por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudLiberacionMnc
     */
	SolicitudLiberacionMnc getSolicitudLiberacionById(BigDecimal pConsecutivo);

	/**
	 * Obtiene las liberaciones pedidas en una solicitud
	 * @param solicitud
	 * @return datos por liberar
	 * @throws Exception
	 */
	LiberacionSolicitadaMnc getDatosSolicitud(SolicitudLiberacionMnc solicitud)  throws Exception;
	
	/**
	 *  Recupera una Solicitud de Liberación de Mnc  de la base de datos con todas sus dependencias cargadas.
	 * @param solicitud
	 * @return la solicitud guardada.
	 * @throws Exception
	 */
	SolicitudLiberacionMnc getSolicitudLiberacionMncEagerLoad(BigDecimal idSolicitud) throws Exception;
	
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
     
     /**
      * Método para obtener la cantidad de MNC asignados para liberar
      * @param pFiltros
      * @return
      * @throws Exception
      */
     int findAllMncAsignadosCount (FiltroBusquedaRangosMnc pFiltros) throws Exception;
     
     /**
      * Método para obtener la lista de MNC asignados para liberar
      * En caso de que cambie la regla de negocio y se pueda asignar mas de un rango 
      * a un MNC, este método deberá ser modificado para llamar al DAO que obtiene los datos de diferentes rangos
      * @param pFiltros
      * @return
      * @throws Exception
      */
     List<RangoMNC> findAllMncAsignados (FiltroBusquedaRangosMnc pFiltros) throws Exception;
     
     
	 /**
	 * Método que permite saber si un MNC está registrado  en la tabla de rango para un PST específico
	 * @param pst. pst al que deberá estar asignado
	 * @return true cueando está asignado.
	 */
	 boolean existeRangoMncAsigadoPorProveedor(Proveedor pst)throws Exception;
	

     /**
      * Recupera un Rango en función de los parámetros dados.
      * @param pClaveServicio Identificador de la Clave de Servicio.
      * @param pSna Indentificador de la Serie.
      * @param pNumInicial Inicio del Rango.
      * @param pAsignatario Asignatario del rango.
      * @return RangoSerieNng
      */
     RangoMNC getRangosMnc(MNC mnc,String msinInicio, Proveedor proveedor )throws Exception;
     
     
    SolicitudLiberacionMnc aplicaLiberacionesSolicitadas(SolicitudLiberacionMnc solicitud)throws Exception;
    
    SolicitudLiberacionMnc aplicaLiberacionesSolicitadasConEstatus(SolicitudLiberacionMnc solicitud)throws Exception;
    
    PeticionCancelacion cancelLiberacionCancelacion (LiberacionSolicitadaMnc libSol, boolean pUseCheck) throws Exception;
}
