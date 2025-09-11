package mx.ift.sns.dao.nng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;

/**
 * Interfaz de IntegracionSolicitadaNngDao
 * 
 * @author MAVO
 *
 */
public interface IIntegracionSolicitadaNngDao extends IBaseDAO<IntegracionCIRSolicitadosNng> {

	/**
	 * Método que obtiene la lista de integraciones pedidas en una solicitud
	 * 
	 * @param solicicitud a la que pertenecen las integraciones a buscar
	 * @return lista de integraciones deseadas pertenecientes a la solicitud
	 */
	List<IntegracionCIRSolicitadosNng> findAllIntegracionesSolicitadasBySolicitud(BigDecimal sol) throws Exception;
	
	/**
	 * Método que permite obtener los datos de una integración solicitada por su ID
	 * @param id número único de una solicitud de integración
	 * @return Objeto con los datos de una integración solicitada
	 * @throws Exception error 
	 */
	IntegracionCIRSolicitadosNng getIntegracionSolicitadaById(BigDecimal id) throws Exception;
}
