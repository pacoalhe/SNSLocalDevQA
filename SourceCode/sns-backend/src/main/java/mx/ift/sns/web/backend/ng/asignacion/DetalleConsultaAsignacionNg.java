package mx.ift.sns.web.backend.ng.asignacion;

import java.io.Serializable;

import mx.ift.sns.modelo.ng.SolicitudAsignacion;

/**
 * Representa la información de consulta de una solicitud de liberación adaptada al front.
 */
public class DetalleConsultaAsignacionNg implements Serializable {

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

    /** Fecha de asignacion de la solicitud. */
    private String fechaAsignacion = "";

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

    /** Folio de la ventanilla electronica */
    private String folioVE = "";

    /** Variable que guarda la ruta de la imagen del semáforo que se presenta en la pantalla de consulta */
    private String semaforo;

    /** Solicitud. */
    private SolicitudAsignacion solicitud;
    
    /** Fecha de desistimiento. */
    private String fechaDesechamiento = "";
   

    private String fechaLimiteResponderPrevencion="";
    
    private String fechaLimiteResponderProrroga="";
    
    private String oficioPrevencion="";
    
    private String oficioDesechamiento="";
    
    private String oficioNegativa="";


    // GETTERS & SETTERS
    /**
     * Obtiene Identificador de la solicitud.
     * @return consecutivo
     */
    public String getConsecutivo() {
        return consecutivo;
    }

    /**
     * Carga Identificador de la solicitud.
     * @param consecutivo consecutivo to set
     */
    public void setConsecutivo(String consecutivo) {
        this.consecutivo = consecutivo;
    }

    /**
     * Obtiene Fecha de creación de la solicitud.
     * @return the fechaSolicitud
     */
    public String getFechaSolicitud() {
        return fechaSolicitud;
    }

    /**
     * Carga Fecha de creación de la solicitud.
     * @param fechaSolicitud the fechaSolicitud to set
     */
    public void setFechaSolicitud(String fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    /**
     * obtiene Número de oficio del Proveedor Solicitante.
     * @return numOficio
     */
    public String getNumOficio() {
        return numOficio;
    }

    /**
     * Carga Número de oficio del Proveedor Solicitante.
     * @param numOficio numOficio to set
     */
    public void setNumOficio(String numOficio) {
        this.numOficio = numOficio;
    }

    /**
     * Obtiene Estado de la solicitud.
     * @return the estatus
     */
    public String getEstatus() {
        return estatus;
    }

    /**
     * Carga Estado de la solicitud.
     * @param estatus the estatus to set
     */
    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    /**
     * Obtiene nombre proveedor solicitante.
     * @return solicitante
     */
    public String getSolicitante() {
        return solicitante;
    }

    /**
     * Carga nombre proveedor solicitante.
     * @param solicitante solicitante to set
     */
    public void setSolicitante(String solicitante) {
        this.solicitante = solicitante;
    }

    /**
     * Obtiene Fecha del Oficio del Pst Solicitante.
     * @return fechaOficio
     */
    public String getFechaOficio() {
        return fechaOficio;
    }

    /**
     * Carga Fecha del Oficio del Pst Solicitante.
     * @param fechaOficio fechaOficio to set
     */
    public void setFechaOficio(String fechaOficio) {
        this.fechaOficio = fechaOficio;
    }

    /**
     * Obtiene Fecha de asignacion de la solicitud.
     * @return fechaAsignacion
     */
    public String getFechaAsignacion() {
        return fechaAsignacion;
    }

    /**
     * Carga Fecha de asignacion de la solicitud.
     * @param fechaAsignacion fechaAsignacion to set
     */
    public void setFechaAsignacion(String fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    /**
     * Obtiene Solicitud.
     * @return solicitud
     */
    public SolicitudAsignacion getSolicitud() {
        return solicitud;
    }

    /**
     * Carga Solicitud.
     * @param solicitud solicitud to set
     */
    public void setSolicitud(SolicitudAsignacion solicitud) {
        this.solicitud = solicitud;
    }

    /**
     * Obtiene el folio de la ventanilla electronica
     * @return
     */
	public String getFolioVE() {
		return folioVE;
	}

	/**
	 * Carga el folio de la ventanilla electronica
	 * @param folioVE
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

	public String getFechaDesechamiento() {
		return fechaDesechamiento;
	}

	public void setFechaDesechamiento(String fechaDesechamiento) {
		this.fechaDesechamiento = fechaDesechamiento;
	}

	public String getFechaLimiteResponderPrevencion() {
		return fechaLimiteResponderPrevencion;
	}

	public void setFechaLimiteResponderPrevencion(String fechaLimiteResponderPrevencion) {
		this.fechaLimiteResponderPrevencion = fechaLimiteResponderPrevencion;
	}

	public String getFechaLimiteResponderProrroga() {
		return fechaLimiteResponderProrroga;
	}

	public void setFechaLimiteResponderProrroga(String fechaLimiteResponderProrroga) {
		this.fechaLimiteResponderProrroga = fechaLimiteResponderProrroga;
	}

	public String getOficioPrevencion() {
		return oficioPrevencion;
	}

	public void setOficioPrevencion(String oficioPrevencion) {
		this.oficioPrevencion = oficioPrevencion;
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
	
	

}
