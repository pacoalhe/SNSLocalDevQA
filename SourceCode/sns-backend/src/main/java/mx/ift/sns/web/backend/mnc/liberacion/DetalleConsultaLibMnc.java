/**
 * 
 */
package mx.ift.sns.web.backend.mnc.liberacion;

import java.io.Serializable;

import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;

/**
 * Objeto que contiene la información de consulta de una solicitud de liberacion de MNC para ser mostrada en el front.
 * @author MAVO
 * @since 20 de septiembre de 2023
 * @version 1.0
 */
public class DetalleConsultaLibMnc implements Serializable{

	/**
	 * Número de serie de la clase
	 */
	private static final long serialVersionUID = 6572417636602709588L;
	
	/** Solictud. */
	private SolicitudLiberacionMnc solicitud;
	
	/** Variable para pintar el semáforo en la consulta */
    private String semaforo;

	/**Metodo que permite obtener el valor
	 * @return  solicitud
	 */
	public SolicitudLiberacionMnc getSolicitud() {
		return solicitud;
	}

	/**Método que permite agregar el valor
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudLiberacionMnc solicitud) {
		this.solicitud = solicitud;
	}

	/**Metodo que permite obtener el valor
	 * @return  semaforo
	 */
	public String getSemaforo() {
		return semaforo;
	}

	/**Método que permite agregar el valor
	 * @param semaforo the semaforo to set
	 */
	public void setSemaforo(String semaforo) {
		this.semaforo = semaforo;
	}
	

}
