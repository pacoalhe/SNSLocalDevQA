/**
 * 
 */
package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import mx.ift.sns.modelo.cpsi.LiberacionSolicitadaCpsi;
import mx.ift.sns.negocio.cauto.ICPSILiberacionSolicitadaService;

/**
 * Clase que implementa la lógica para la consulta de las solicitudes de
 * Liberaciones solicitadas del formato H3131 de CPSI guardadas desde la carga de archivos de VE
 * @author Ana Paulina Soriano Flores,
 */
public class EFormato131 implements Serializable {

	/**
	 * dentificador serial de la clase
	 */
	private static final long serialVersionUID = -6966976872593373421L;

	/** Logger. */
	private static final Logger log = LoggerFactory.getLogger(EFormato131.class);

	/* Servicio para consumo de datos */
	private ICPSILiberacionSolicitadaService cpsiLiberacionSolicitadaService;

	/**
	 * Método que permite consultar los datos de una liberacion solicitada DE CPSI. Formato h3131.
	 * @param idSolicitud solicitud 
	 * @return lista encontrada
	 */
	public List<LiberacionSolicitadaCpsi> verLiberacionSolicitadaCPSI(BigDecimal idSolicitud) {
		// consulta para obtener el listado de datos de Liberación MNC con el id
		// de la solicitud
		List<LiberacionSolicitadaCpsi> listaLiberacionesSolicitadasCPSI = null;
		try {
			listaLiberacionesSolicitadasCPSI = cpsiLiberacionSolicitadaService.buscarLiberacionSolicitadaPorId(idSolicitud);
		} catch (Exception e) {
			log.error("Error: ", e);
		}

		return listaLiberacionesSolicitadasCPSI;
	}

	public ICPSILiberacionSolicitadaService getCpsiLiberacionSolicitadaService() {
		return cpsiLiberacionSolicitadaService;
	}

	public void setCpsiLiberacionSolicitadaService(ICPSILiberacionSolicitadaService cpsiLiberacionSolicitadaService) {
		this.cpsiLiberacionSolicitadaService = cpsiLiberacionSolicitadaService;
	}

	
	
	

}
