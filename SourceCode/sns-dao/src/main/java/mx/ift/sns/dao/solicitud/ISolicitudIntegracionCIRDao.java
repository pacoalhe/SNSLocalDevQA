package mx.ift.sns.dao.solicitud;

import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;

public interface ISolicitudIntegracionCIRDao extends IBaseDAO<SolicitudIntegracionCIR> {

	/**
	 * Obtiene las solicitudes de asignacion no geagraficas.
	 * 
	 * @param filtros busqueda
	 * @return lista solicitudes
	 * @throws Exception error
	 */
	List<SolicitudIntegracionCIR> findAllSolicitudesIntegraBloque(FiltroBusquedaSolicitudes filtros) throws Exception;

	/**
	 * Obiente el numero de solicitudes de asignacion no geagraficas.
	 * 
	 * @param filtros busqueda
	 * @return total
	 * @throws Exception error
	 */
	Integer findAllSolicitudesIntegraBloqueCount(FiltroBusquedaSolicitudes filtros) throws Exception;

	/**
	 * Recupera una Solicitud de Cambio de Ido NNG Bloque con todas sus dependencias
	 * cargadas: Lista de Numeraciones por cambiar, Rangos a cambiar y Oficios.
	 * 
	 * @param pSolicitud solicitud
	 * @return solicitud
	 * @author MAVO
	 */
	SolicitudIntegracionCIR getSolicitudCambioIdoBloqueEagerLoad(SolicitudIntegracionCIR pSolicitud) throws Exception;

}
