package mx.ift.sns.dao.ng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesRedistNg;
import mx.ift.sns.modelo.ng.SolicitudIntegracionCIRRedNn;
import mx.ift.sns.modelo.ng.cambiored.DetalleConsultaCambioRedNg;

public interface ICambioRedSolicitadoDAO extends IBaseDAO<SolicitudIntegracionCIRRedNn> {

	/**
	 * Método para obtener un registro de solicitud por id
	 * @param pConsecutivo Identificador por el que se hace la busqueda
	 * @return registro encontrado
	 */
	SolicitudIntegracionCIRRedNn getSolicitudIntegracionREDById(BigDecimal pConsecutivo);

	/**
	 * Método que obtiene los datos de las solicitudes de cambio de ido NN pero con un objeto especifico que se utiliza en el front
	 * 
	 * @param pFiltrosSolicitud Objeto con los fitros que provienen de la tabla del front
	 * @return List<DetalleConsultaAsignacionMNC> lista de objetos con la información de las solicitudes encontrada
	 * @throws Exception
	 */
	List<DetalleConsultaCambioRedNg> findAllSolicitudesCambioRed(FiltroBusquedaSolicitudesRedistNg pFiltrosSolicitud) throws Exception;

	/**
	 * Método que obtiene el dato de la cantidad de solicitudes de cambio de ido NN
	 * 
	 * @param pFiltrosSolicitud Objeto con los fitros que provienen de la tabla del front
	 * @return int cantidad de solicitudes encontradas
	 * @throws Exception
	 */
	int findAllSolicitudesCambioRedCount(FiltroBusquedaSolicitudesRedistNg pFiltrosSolicitud) throws Exception;

	/**
	 * Método para obtener el registro de una solicitud por su id cargando tambien las numeraciones solicitadas y los oficios
	 * 
	 * @param pConsecutivo Identificador de la solicitud
	 * @return registro encontrado en forma de objeto SolicitudIntegracionCIRRedNn
	 */
	SolicitudIntegracionCIRRedNn getSolicitudCambioREDNnById(BigDecimal pConsecutivo);
}
