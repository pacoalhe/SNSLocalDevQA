package mx.ift.sns.dao.nng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesRedistNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedBloNng;
import mx.ift.sns.modelo.nng.cambiored.DetalleConsultaCambioRedBloNng;

public interface ICambioConcesionarioRedBloSolicitadoDAO extends IBaseDAO<SolicitudIntegracionCIRRedBloNng> {

	/**
	 * Método para obtener un registro de solicitud por id
	 * @param pConsecutivo Identificador por el que se hace la busqueda
	 * @return registro encontrado
	 */
	SolicitudIntegracionCIRRedBloNng getSolicitudIntegracionConcesionarioRedBloById(BigDecimal pConsecutivo);

	/**
	 * Método que obtiene los datos de las solicitudes de cambio de concesionario de red NNG pero con un objeto especifico que se utiliza en el front
	 * 
	 * @param pFiltrosSolicitud Objeto con los fitros que provienen de la tabla del front
	 * @return List<DetalleConsultaAsignacionMNC> lista de objetos con la información de las solicitudes encontrada
	 * @throws Exception
	 */
	List<DetalleConsultaCambioRedBloNng> findAllSolicitudesCambioConRedBlo(FiltroBusquedaSolicitudesRedistNng pFiltrosSolicitud) throws Exception;

	/**
	 * Método que obtiene el dato de la cantidad de solicitudes de cambio de concesionario de red NNG
	 * 
	 * @param pFiltrosSolicitud Objeto con los fitros que provienen de la tabla del front
	 * @return int cantidad de solicitudes encontradas
	 * @throws Exception
	 */
	int findAllSolicitudesCambioConRedBloCount(FiltroBusquedaSolicitudesRedistNng pFiltrosSolicitud) throws Exception;

	/**
	 * Método para obtener el registro de una solicitud por su id cargando tambien las numeraciones solicitadas y los oficios
	 * 
	 * @param pConsecutivo Identificador de la solicitud
	 * @return registro encontrado en forma de objeto SolicitudIntegracionCIRRedBloNng
	 */
	SolicitudIntegracionCIRRedBloNng getSolicitudCambioConRedBloNngById(BigDecimal pConsecutivo);
}
