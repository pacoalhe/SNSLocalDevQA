package mx.ift.sns.web.backend.nng.cesion;

import java.io.Serializable;

import mx.ift.sns.modelo.nng.SolicitudCesionEspecificosNng;
import mx.ift.sns.modelo.nng.SolicitudCesionNng;

/**
 * Representa la información de consulta de una solicitud de cesión nng adaptada al front.
 */
public class DetalleConsultaCesionNng implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Identificador de la solicitud. */
    private String consecutivo = "";

    /** Nombre proveedor cedente. */
    private String cedente = "";

    /** Nombre proveedor cesionario. */
    private String cesionario = "";

    /** Fecha de creación de la solicitud. */
    private String fechaSolicitud = "";

    /** Fecha de implementación de la solicitud. */
    private String fechaImplementacion = "";

    /** Fecha de asignación de la solicitud. */
    private String fechaAsignacion = "";
    
    /** Fecha del Oficio del Pst Solicitante. */
    private String fechaOficio = "";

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

    /** Indica si es posible eliminar una solicitud de Liberación. */
    private boolean cancelarDisponible = false;

    /** Folio de la ventanilla electronica */
    private String folioVE = "";
    
    /** Variable que guarda la ruta de la imagen del semáforo que se presenta en la pantalla de consulta */
    private String semaforo;

    /** Objeto solicitud */
    private SolicitudCesionEspecificosNng solicitud;

    /** Objeto solicitud */
    private SolicitudCesionNng solicitudBloque;

    // GETTERS & SETTERS

    /**
     * Identificador de la solicitud.
     * @return String
     */
    public String getConsecutivo() {
        return consecutivo;
    }

    /**
     * Identificador de la solicitud.
     * @param consecutivo String
     */
    public void setConsecutivo(String consecutivo) {
        this.consecutivo = consecutivo;
    }

    /**
     * Nombre proveedor cedente.
     * @return String
     */
    public String getCedente() {
        return cedente;
    }

    /**
     * Nombre proveedor cedente.
     * @param cedente String
     */
    public void setCedente(String cedente) {
        this.cedente = cedente;
    }

    /**
     * Nombre proveedor cesionario.
     * @return String
     */
    public String getCesionario() {
        return cesionario;
    }

    /**
     * Nombre proveedor cesionario.
     * @param cesionario String
     */
    public void setCesionario(String cesionario) {
        this.cesionario = cesionario;
    }

    /**
     * Fecha de creación de la solicitud.
     * @return String
     */
    public String getFechaSolicitud() {
        return fechaSolicitud;
    }

    /**
     * Fecha de creación de la solicitud.
     * @param fechaSolicitud String
     */
    public void setFechaSolicitud(String fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    /**
     * Fecha de implementación de la solicitud.
     * @return String
     */
    public String getFechaImplementacion() {
        return fechaImplementacion;
    }

    /**
     * Fecha de implementación de la solicitud.
     * @param fechaImplementacion String
     */
    public void setFechaImplementacion(String fechaImplementacion) {
        this.fechaImplementacion = fechaImplementacion;
    }

    /**
     * Fecha de asignación de la solicitud.
     * @return String
     */
    public String getFechaAsignacion() {
        return fechaAsignacion;
    }

    /**
     * Fecha de asignación de la solicitud.
     * @param fechaAsignacion String
     */
    public void setFechaAsignacion(String fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    /**
     * Número de oficio del Proveedor Solicitante.
     * @return String
     */
    public String getNumOficio() {
        return numOficio;
    }

    /**
     * Número de oficio del Proveedor Solicitante.
     * @param numOficio String
     */
    public void setNumOficio(String numOficio) {
        this.numOficio = numOficio;
    }

    /**
     * Estado de la solicitud.
     * @return String
     */
    public String getEstatus() {
        return estatus;
    }

    /**
     * Estado de la solicitud.
     * @param estatus String
     */
    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    /**
     * Indica si es posible eliminar una solicitud de Cesión.
     * @return True si es posible.
     */
    public boolean isCancelarDisponible() {
        return cancelarDisponible;
    }

    /**
     * Indica si es posible eliminar una solicitud de Cesión.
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
	 * @return the solicitud
	 */
	public SolicitudCesionEspecificosNng getSolicitud() {
		return solicitud;
	}

	/**
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(SolicitudCesionEspecificosNng solicitud) {
		this.solicitud = solicitud;
	}

	/**
	 * @return the solicitudBloque
	 */
	public SolicitudCesionNng getSolicitudBloque() {
		return solicitudBloque;
	}

	/**
	 * @param solicitudBloque the solicitudBloque to set
	 */
	public void setSolicitudBloque(SolicitudCesionNng solicitudBloque) {
		this.solicitudBloque = solicitudBloque;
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

}
