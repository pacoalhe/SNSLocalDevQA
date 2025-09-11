package mx.ift.sns.web.backend.nng.asignacion;

import java.io.Serializable;

import mx.ift.sns.modelo.nng.SolicitudAsignacionBloqueNng;
import mx.ift.sns.modelo.nng.SolicitudAsignacionNng;

/**
 * Representa la información de consulta de una solicitud de liberación adaptada al front.
 */
public class DetalleConsultaAsignacionNng implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Solictud. */
    private SolicitudAsignacionNng solicitud;
    
    /** Solictud. */
    private SolicitudAsignacionBloqueNng solicitudBloque;
    
    /** Variable para pintar el semáforo en la consulta */
    private String semaforo;

    /** Cliente. */
    private String cliente;

    /** Fecha del Oficio del Pst Solicitante. */
    private String fechaOficio = "";

    /** Tipo de oficio que hay en ese momento generado */
    private String tipoOficio = "";

	/** Fecha de desistimiento. */
	private String fechaDesechamiento = "";


	private String fechaLimiteResponderPrevencion="";

	private String fechaLimiteResponderProrroga="";

	private String oficioPrevencion="";

	private String oficioDesechamiento="";

	private String oficioNegativa="";
    /**
	 * @return the solicitudBloque
	 */
	public SolicitudAsignacionBloqueNng getSolicitudBloque() {
		return solicitudBloque;
	}

	/**
	 * @param solicitudBloque the solicitudBloque to set
	 */
	public void setSolicitudBloque(SolicitudAsignacionBloqueNng solicitudBloque) {
		this.solicitudBloque = solicitudBloque;
	}

	/**
     * Solictud.
     * @return solicitud
     */
    public SolicitudAsignacionNng getSolicitud() {
        return solicitud;
    }

    /**
     * Solictud.
     * @param solicitud solicitud to set
     */
    public void setSolicitud(SolicitudAsignacionNng solicitud) {
        this.solicitud = solicitud;
    }

    /**
     * Cliente.
     * @return cliente
     */
    public String getCliente() {
        return cliente;
    }

    /**
     * Cliente.
     * @param cliente cliente to set
     */
    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

	/**
	 * @return the semaforo
	 */
	public String getSemaforo() {
		return semaforo;
	}

	/**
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

	public String getOficioNegativa() {
		return oficioNegativa;
	}

	public void setOficioNegativa(String oficioNegativa) {
		this.oficioNegativa = oficioNegativa;
	}

	public String getOficioDesechamiento() {
		return oficioDesechamiento;
	}

	public void setOficioDesechamiento(String oficioDesechamiento) {
		this.oficioDesechamiento = oficioDesechamiento;
	}

	public String getOficioPrevencion() {
		return oficioPrevencion;
	}

	public void setOficioPrevencion(String oficioPrevencion) {
		this.oficioPrevencion = oficioPrevencion;
	}

	public String getFechaLimiteResponderProrroga() {
		return fechaLimiteResponderProrroga;
	}

	public void setFechaLimiteResponderProrroga(String fechaLimiteResponderProrroga) {
		this.fechaLimiteResponderProrroga = fechaLimiteResponderProrroga;
	}

	public String getFechaLimiteResponderPrevencion() {
		return fechaLimiteResponderPrevencion;
	}

	public void setFechaLimiteResponderPrevencion(String fechaLimiteResponderPrevencion) {
		this.fechaLimiteResponderPrevencion = fechaLimiteResponderPrevencion;
	}

	public String getFechaDesechamiento() {
		return fechaDesechamiento;
	}

	public void setFechaDesechamiento(String fechaDesechamiento) {
		this.fechaDesechamiento = fechaDesechamiento;
	}
}
