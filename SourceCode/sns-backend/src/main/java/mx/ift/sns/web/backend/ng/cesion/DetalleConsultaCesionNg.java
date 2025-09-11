package mx.ift.sns.web.backend.ng.cesion;

import java.io.Serializable;
import java.math.BigDecimal;

import mx.ift.sns.modelo.ng.SolicitudCesionNg;

/**
 * Representa la información de consulta de una solicitud de cesión adaptada al front.
 */
public class DetalleConsultaCesionNg implements Serializable {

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
    
    /**Reprensenta el Folio VE o Folio Ventanilla Electronica. */
    private BigDecimal idTramiteControl;
    
    /** Variable que guarda la ruta de la imagen del semáforo que se presenta en la pantalla de consulta */
    private String semaforo;

    /** Solicitud. */
    private SolicitudCesionNg solicitud;
    
    private String fechaLimiteResponderPrevencion;
    
    private String fechaLimiteResponderProrroga;
    
    private String oficioPrevencion;
    
    private String fechaDesechamiento;
    
    private String oficioDesechamiento;
    
    private String oficioNegativa;
    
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
	 * @return the idTramiteControl
	 */
	public BigDecimal getIdTramiteControl() {
		return idTramiteControl;
	}

	/**
	 * @param idTramiteControl the idTramiteControl to set
	 */
	public void setIdTramiteControl(BigDecimal idTramiteControl) {
		this.idTramiteControl = idTramiteControl;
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
     * Obtiene Solicitud.
     * @return solicitud
     */
    public SolicitudCesionNg getSolicitud() {
        return solicitud;
    }

    /**
     * Carga Solicitud.
     * @param solicitud solicitud to set
     */
    public void setSolicitud(SolicitudCesionNg solicitud) {
        this.solicitud = solicitud;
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

	public String getFechaLimiteResponderPrevencion() {
		return fechaLimiteResponderPrevencion;
	}

	public void setFechaLimiteResponderPrevencion(String fechaLimiteResponderPrevencion) {
		this.fechaLimiteResponderPrevencion = fechaLimiteResponderPrevencion;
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

	public String getOficioDesechamiento() {
		return oficioDesechamiento;
	}

	public void setOficioDesechamiento(String oficioDesechamiento) {
		this.oficioDesechamiento = oficioDesechamiento;
	}

	public String getOficioNegativa() {
		return oficioNegativa;
	}

	public void setOficioNegativa(String oficioNegativa) {
		this.oficioNegativa = oficioNegativa;
	}

	public String getFechaDesechamiento() {
		return fechaDesechamiento;
	}

	public void setFechaDesechamiento(String fechaDesechamiento) {
		this.fechaDesechamiento = fechaDesechamiento;
	}

	
	
	
	

}
