/**
 * 
 */
package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.CPSIAutoAsignacion;
import mx.ift.sns.negocio.cauto.ICPSIAsignacionService;

/**
 * Clase que implementa la lógica para la consulta de las solicitudes de
 * Asignación de CPSI guardadas desde la carga de archivos de VE
 * 
 * @author Roberto Shirásago Domínguez
 */
public class EFormato129 implements Serializable {

	/**
	 * dentificador serial de la clase
	 */
	private static final long serialVersionUID = -6966976872593373421L;

	/** Logger. */
	private static final Logger log = LoggerFactory.getLogger(EFormato129.class);

	/* Servicio para consumo de datos */
	private ICPSIAsignacionService cpsiService;

	/**
	 * Método que permite consultar los datos de una asignación de CPSN 
	 * 
	 * @param idSolicitud solicitud 
	 * @return lista encontrada
	 */
	public List<CPSIAutoAsignacion> verSolicitudAsignacionCPSI(BigDecimal idSolicitud) {
		// consulta para obtener el listado de datos de Liberación MNC con el id
		// de la solicitud
		List<CPSIAutoAsignacion> listaAsignacionCPSI = null;
		try {
			listaAsignacionCPSI = cpsiService.findByIdSolicitud(idSolicitud);
		} catch (Exception e) {
			log.error("Error: ", e);
		}

		return listaAsignacionCPSI;
	}

	/**
	 * @return the cpsiService
	 */
	public ICPSIAsignacionService getCpsiService() {
		return cpsiService;
	}

	/**
	 * @param cpsiService the cpsiService to set
	 */
	public void setCpsiService(ICPSIAsignacionService cpsiService) {
		this.cpsiService = cpsiService;
	}

}
