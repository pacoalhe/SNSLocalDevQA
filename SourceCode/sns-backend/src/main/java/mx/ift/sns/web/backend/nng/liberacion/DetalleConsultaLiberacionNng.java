package mx.ift.sns.web.backend.nng.liberacion;

import java.io.Serializable;

import mx.ift.sns.modelo.nng.SolicitudLiberacionCancelacionNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionNng;

/**
 * Representa la información de consulta de una solicitud de liberación adaptada al front.
 */
public class DetalleConsultaLiberacionNng implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Identificador de la solicitud. */
    private String consecutivo = "";

    /** Nombre proveedor solicitante. */
    private String solicitante;

    /** Fecha del Oficio del Pst Solicitante. */
    private String fechaOficio = "";

    /** Fecha de creación de la solicitud. */
    private String fechaSolicitud = "";

    /** Fecha de liberación de la solicitud. */
    private String fechaLiberacion = "";

    /** Tipo de oficio que hay en ese momento generado */
    private String tipoOficio = "";

    /** Número de oficio del Proveedor Solicitante. */
    private String numOficio = "";

    /** Fecha de prevencion de la solicitud. */
    private String fechaPrevencion = "";

    /** Fecha de prevencion de la solicitud. */
    private String fechaRespuestaPrevencion = "";

    /** Fecha de solicitud de prorroga. */
    private String fechaSolicitudProrroga = "";
    
    /** Fecha de respuesta de prorroga. */
    private String fechaRespuestaSolicitudProrroga = "";

    /** Fecha de desistimiento. */
    private String fechaDesistimiento = "";

    /** Fecha de negativa. */
    private String fechaNegativa= "";

    /** Estado de la solicitud. */
    private String estatus = "";
    
    /** Identificador del tramite de la ventanilla electronica. */
    private String folioVE = "";

    /** Indica si es posible eliminar una solicitud de Liberación. */
    private boolean cancelarDisponible = false;
    
    /** Estado de la solicitud. */
    private String semaforo = "";

    /** Objeto con la información de la solicitud bloque. */
    private SolicitudLiberacionNng solicitud;

    /** Objeto con la información de la solicitud especifica. */
    private SolicitudLiberacionCancelacionNng solicitudEsp;

    // GETTERS & SETTERS

    /**
     * Identificador de la solicitud.
     * @return consecutivo
     */
    public String getConsecutivo() {
        return consecutivo;
    }

    /**
     * Identificador de la solicitud.
     * @param consecutivo consecutivo to set
     */
    public void setConsecutivo(String consecutivo) {
        this.consecutivo = consecutivo;
    }

    /**
     * Fecha de creación de la solicitud.
     * @return fechaSolicitud
     */
    public String getFechaSolicitud() {
        return fechaSolicitud;
    }

    /**
     * Fecha de creación de la solicitud.
     * @param fechaSolicitud fechaSolicitud to set
     */
    public void setFechaSolicitud(String fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    /**
     * Número de oficio del Proveedor Solicitante.
     * @return numOficio
     */
    public String getNumOficio() {
        return numOficio;
    }

    /**
     * Número de oficio del Proveedor Solicitante.
     * @param numOficio numOficio to set
     */
    public void setNumOficio(String numOficio) {
        this.numOficio = numOficio;
    }

    /**
     * Estado de la solicitud.
     * @return estatus
     */
    public String getEstatus() {
        return estatus;
    }

    /**
     * Estado de la solicitud.
     * @param estatus estatus to set
     */
    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    /**
     * Nombre proveedor solicitante.
     * @return solicitante
     */
    public String getSolicitante() {
        return solicitante;
    }

    /**
     * Nombre proveedor solicitante.
     * @param solicitante solicitante to set
     */
    public void setSolicitante(String solicitante) {
        this.solicitante = solicitante;
    }

    /**
     * Fecha del Oficio del Pst Solicitante.
     * @return fechaOficio
     */
    public String getFechaOficio() {
        return fechaOficio;
    }

    /**
     * Fecha del Oficio del Pst Solicitante.
     * @param fechaOficio fechaOficio to set
     */
    public void setFechaOficio(String fechaOficio) {
        this.fechaOficio = fechaOficio;
    }

    /**
     * Fecha de liberación de la solicitud.
     * @return fechaLiberacion
     */
    public String getFechaLiberacion() {
        return fechaLiberacion;
    }

    /**
     * Fecha de liberación de la solicitud.
     * @param fechaLiberacion fechaLiberacion to set
     */
    public void setFechaLiberacion(String fechaLiberacion) {
        this.fechaLiberacion = fechaLiberacion;
    }

    /**
     * Indica si es posible eliminar una solicitud de Liberación.
     * @return True si es posible.
     */
    public boolean isCancelarDisponible() {
        return cancelarDisponible;
    }

    /**
     * Indica si es posible eliminar una solicitud de Liberación.
     * @param cancelarDisponible boolean
     */
    public void setCancelarDisponible(boolean cancelarDisponible) {
        this.cancelarDisponible = cancelarDisponible;
    }

	/**
	 * @return the folioVE
	 */
	public String getFolioVE() {
		return folioVE;
	}

	/**
	 * @param folioVE the folioVE to set
	 */
	public void setFolioVE(String folioVE) {
		this.folioVE = folioVE;
	}

	/**
	 * @return the solicitud
	 */
	public SolicitudLiberacionNng getSolicitud() {
		return solicitud;
	}

	/**
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudLiberacionNng solicitud) {
		this.solicitud = solicitud;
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

	/**
	 * @return the fechaPrevencion
	 */
	public String getFechaPrevencion() {
		return fechaPrevencion;
	}

	/**
	 * @param fechaPrevencion the fechaPrevencion to set
	 */
	public void setFechaPrevencion(String fechaPrevencion) {
		this.fechaPrevencion = fechaPrevencion;
	}

	/**
	 * @return the fechaRespuestaPrevencion
	 */
	public String getFechaRespuestaPrevencion() {
		return fechaRespuestaPrevencion;
	}

	/**
	 * @param fechaRespuestaPrevencion the fechaRespuestaPrevencion to set
	 */
	public void setFechaRespuestaPrevencion(String fechaRespuestaPrevencion) {
		this.fechaRespuestaPrevencion = fechaRespuestaPrevencion;
	}

	/**
	 * @return the fechaSolicitudProrroga
	 */
	public String getFechaSolicitudProrroga() {
		return fechaSolicitudProrroga;
	}

	/**
	 * @param fechaSolicitudProrroga the fechaSolicitudProrroga to set
	 */
	public void setFechaSolicitudProrroga(String fechaSolicitudProrroga) {
		this.fechaSolicitudProrroga = fechaSolicitudProrroga;
	}

	/**
	 * @return the fechaRespuestaSolicitudProrroga
	 */
	public String getFechaRespuestaSolicitudProrroga() {
		return fechaRespuestaSolicitudProrroga;
	}

	/**
	 * @param fechaRespuestaSolicitudProrroga the fechaRespuestaSolicitudProrroga to set
	 */
	public void setFechaRespuestaSolicitudProrroga(String fechaRespuestaSolicitudProrroga) {
		this.fechaRespuestaSolicitudProrroga = fechaRespuestaSolicitudProrroga;
	}

	/**
	 * @return the fechaDesistimiento
	 */
	public String getFechaDesistimiento() {
		return fechaDesistimiento;
	}

	/**
	 * @param fechaDesistimiento the fechaDesistimiento to set
	 */
	public void setFechaDesistimiento(String fechaDesistimiento) {
		this.fechaDesistimiento = fechaDesistimiento;
	}

	/**
	 * @return the fechaNegativa
	 */
	public String getFechaNegativa() {
		return fechaNegativa;
	}

	/**
	 * @param fechaNegativa the fechaNegativa to set
	 */
	public void setFechaNegativa(String fechaNegativa) {
		this.fechaNegativa = fechaNegativa;
	}

	/**
	 * @return the solicitudEsp
	 */
	public SolicitudLiberacionCancelacionNng getSolicitudEsp() {
		return solicitudEsp;
	}

	/**
	 * @param solicitudEsp the solicitudEsp to set
	 */
	public void setSolicitudEsp(SolicitudLiberacionCancelacionNng solicitudEsp) {
		this.solicitudEsp = solicitudEsp;
	}

}
