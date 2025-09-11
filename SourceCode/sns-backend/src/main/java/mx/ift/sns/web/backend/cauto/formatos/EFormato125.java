/**
 * 
 */
package mx.ift.sns.web.backend.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.MNCAutoLiberacionSolicitada;
import mx.ift.sns.negocio.cauto.IMNCLiberacionService;

/**
 * Clase que implementa la lógica para la consulta de las solicitudes de
 * liberación MNC guardadas desde la carga de archivos de VE
 * 
 * @author MAVO
 * @since 26 de septiembre de 2023
 * @version 1.0
 */
public class EFormato125 implements Serializable {

	/**
	 * dentificador serial de la clase
	 */
	private static final long serialVersionUID = -8029443212790982657L;

	/** Logger. */
	private static final Logger log = LoggerFactory.getLogger(EFormato125.class);

	/* Servicio para consumo de datos */
	private IMNCLiberacionService liberacionService;

	/**
	 * Método que permite consultar los datos de una liberación de MNC de cierta
	 * solicitud
	 * 
	 * @param idSolicitud solicitud de liberación
	 * @return lista de MNC cargados para liberación
	 */
	public List<MNCAutoLiberacionSolicitada> verSolicitudLiberacionMnc(BigDecimal idSolicitud) {
		// consulta para obtener el listado de datos de Liberación MNC con el id
		// de la solicitud
		List<MNCAutoLiberacionSolicitada> listaMncPorLiberar = null;
		try {
			listaMncPorLiberar = liberacionService.findLiberacionByIdSolicitud(idSolicitud);
		} catch (Exception e) {
			log.error("Error: ", e);
		}

		return listaMncPorLiberar;
	}
	
		/**
			 * Metodo que permite obtener el valor
			 * 
			 * @return liberacionService
			 */
	
	  public IMNCLiberacionService getLiberacionService() { return
	  liberacionService; }
	  
	 /**
		 * Método que permite agregar el valor
		 * 
		 * @param liberacionService the liberacionService to set
		 */
			  public void setLiberacionService(IMNCLiberacionService liberacionService) {
			  this.liberacionService = liberacionService; }
			 

}
