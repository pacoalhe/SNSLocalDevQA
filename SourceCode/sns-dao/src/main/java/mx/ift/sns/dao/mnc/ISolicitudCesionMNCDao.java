package mx.ift.sns.dao.mnc;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.SolicitudCesionMNC;
import mx.ift.sns.modelo.mnc.cesion.DetalleConsultaCesionMNC;

/**
 * Clase interfaz solicitudes cesión de códigos de red móvil.
 */
public interface ISolicitudCesionMNCDao extends IBaseDAO<SolicitudCesionMNC> {

	/**
     * Recupera una solicitud de cesión por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudCesionMNC
     */
	SolicitudCesionMNC getSolicitudCesionById(BigDecimal pConsecutivo);

	/**
     * Recupera una solicitud de cesión por su identificador así como las cesiones solicitadas que tenga esta.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudCesionMNC
     */
	SolicitudCesionMNC getSolicitudCesionAndCesionesSolicitadasById(BigDecimal pConsecutivo);

	/**
	 * Método que obtiene los datos de las solicitudes de cesión pero con un objeto especifico que se utiliza en el front
	 * 
	 * @param pFiltrosSolicitud: Objeto con los fitros que provienen de la tabla del front
	 * @return List<DetalleConsultaAsignacionMNC>: lista de objetos con la información de las solicitudes encontrada
	 * @throws Exception
	 */
	List<DetalleConsultaCesionMNC> findAllSolicitudesCesion(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud) throws Exception;
	
	/**
	 * Método que obtiene el dato de la cantidad de solicitudes de cesión
	 * 
	 * @param pFiltrosSolicitud: Objeto con los fitros que provienen de la tabla del front
	 * @return int: cantidad de solicitudes encontradas
	 * @throws Exception
	 */
	int findAllSolicitudesCesionCount(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud) throws Exception;
}
