/**
 * 
 */
package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.CPSNNumeracionSolicitada;
import mx.ift.sns.negocio.cauto.ICPSNAsignacionService;

/**
 * Clase que implementa la lógica para la consulta de las solicitudes de
 * Asignación de CPSN guardadas desde la carga de archivos de VE
 * 
 * @author Roberto Shirásago Domínguez
 */
public class EFormato126 implements Serializable {

	/**
	 * dentificador serial de la clase
	 */
	private static final long serialVersionUID = -6966976872593373421L;

	/** Logger. */
	private static final Logger log = LoggerFactory.getLogger(EFormato126.class);

	/* Servicio para consumo de datos */
	private ICPSNAsignacionService cpsnService;

	/**
	 * Método que permite consultar los datos de una asignación de CPSN 
	 * 
	 * @param idSolicitud solicitud 
	 * @return lista encontrada
	 */
	public List<CPSNNumeracionSolicitada> verSolicitudAsignacionCPSN(BigDecimal idSolicitud) {
		// consulta para obtener el listado de datos de Liberación MNC con el id
		// de la solicitud
		List<CPSNNumeracionSolicitada> listaAsignacionCPSN = null;
		try {
			listaAsignacionCPSN = cpsnService.findNumeracionSolicitadaByIdSolicitud(idSolicitud);
		} catch (Exception e) {
			log.error("Error: ", e);
		}

		return listaAsignacionCPSN;
	}

	/**
	 * @return the cpsnService
	 */
	public ICPSNAsignacionService getCpsnService() {
		return cpsnService;
	}

	/**
	 * @param cpsnService the cpsnService to set
	 */
	public void setCpsnService(ICPSNAsignacionService cpsnService) {
		this.cpsnService = cpsnService;
	}

}
