package mx.ift.sns.web.backend.nng.redistribucion.integracion;

import java.io.Serializable;

import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;

public class DetalleConsultaIntegracionNng implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = 2387105607718205125L;

	/** Solictud. */
	private SolicitudIntegracionCIR solicitud;

	/** Variable para pintar el semáforo en la consulta */
	private String semaforo;

	/** Fecha del Oficio del Pst Solicitante. */
    private String fechaOficio = "";

    /** Tipo de oficio que hay en ese momento generado */
    private String tipoOficio = "";
 

	public DetalleConsultaIntegracionNng() {

	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return solicitud
	 */
	public SolicitudIntegracionCIR getSolicitud() {
		return solicitud;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return semaforo
	 */
	public String getSemaforo() {
		return semaforo;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudIntegracionCIR solicitud) {
		this.solicitud = solicitud;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param semaforo the semaforo to set
	 */
	public void setSemaforo(String semaforo) {
		this.semaforo = semaforo;
	}

	/**
	 * @return the fechaOficio
	 */
	public String getFechaOficio() {
		return fechaOficio;
	}

	/**
	 * @param fechaOficio the fechaOficio to set
	 */
	public void setFechaOficio(String fechaOficio) {
		this.fechaOficio = fechaOficio;
	}

	/**
	 * @return the tipoOficio
	 */
	public String getTipoOficio() {
		return tipoOficio;
	}

	/**
	 * @param tipoOficio the tipoOficio to set
	 */
	public void setTipoOficio(String tipoOficio) {
		this.tipoOficio = tipoOficio;
	}
}
