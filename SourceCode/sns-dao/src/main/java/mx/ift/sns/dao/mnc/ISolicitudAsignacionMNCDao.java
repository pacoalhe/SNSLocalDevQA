package mx.ift.sns.dao.mnc;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.SolicitudAsignacionMNC;
import mx.ift.sns.modelo.mnc.asignacion.DetalleConsultaAsignacionMNC;

/**
 * Clase interfaz solicitudes asignación de códigos de red móvil.
 */
public interface ISolicitudAsignacionMNCDao extends IBaseDAO<SolicitudAsignacionMNC> {

	/**
     * Recupera una solicitud de Asignación por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudAsignacionMNC
     */
	SolicitudAsignacionMNC getSolicitudAsignacionById(BigDecimal pConsecutivo);

	/**
	 * Recupera una solicitud de asignación por su identificador ADEMÁS de los códigos solicitados para asignar.
	 * @param pConsecutivo Identificador de la solicitud.
	 * @return SolicitudAsignacionMNC
	 */
	SolicitudAsignacionMNC getSolicitudAsignacionAndAsignacionesSolicitadasById(BigDecimal pConsecutivo);
	
	/**
	 * Método que obtiene los datos de las solicitudes de asignación pero con un objeto especifico que se utiliza en el front
	 * 
	 * @param pFiltrosSolicitud: Objeto con los fitros que provienen de la tabla del front
	 * @return List<DetalleConsultaAsignacionMNC>: lista de objetos con la información de las solicitudes encontrada
	 * @throws Exception
	 */
	List<DetalleConsultaAsignacionMNC> findAllSolicitudesAsignacion(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud) throws Exception;

	/**
	 * Método que obtiene el dato de la cantidad de solicitudes de asignación
	 * 
	 * @param pFiltrosSolicitud: Objeto con los fitros que provienen de la tabla del front
	 * @return int: cantidad de solicitudes encontradas
	 * @throws Exception
	 */
	int findAllSolicitudesAsignacionCount(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud) throws Exception;
}
