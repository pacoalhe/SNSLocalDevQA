package mx.ift.sns.modelo.mnc.asignacion;

import java.io.Serializable;

/** Representa la información de consulta de una solicitud de asignación mnc adaptada al front. */
public class DetalleConsultaAsignacionMNC implements Serializable {

    /** Serialización. */
	private static final long serialVersionUID = -1539732746391225638L;

	/** Identificador de la solicitud. */
    private String consecutivo = "";
    
    /** Folio de la ventanilla electronica */
    private String folioVE = "";
    
    /** Proveedor. */
    private String proveedor = "";

    /** Fecha de solicitud. */
    private String fechaSolicitud = "";
    
    /** Número de Oficio. */
    private String numOficio = "";

    /** Estado de la solicitud. */
    private String estatus = "";
    
    /** Estado de la solicitud. */
    private String semaforo = "";
    
    /** Indica si es posible eliminar una solicitud de asignación. */
    private boolean cancelarDisponible;
    
    /** Fecha de asignacion de la solicitud. */
    private String fechaAsignacion = "";

    /** Tipo de oficio o tipos que se ha generado para la solicitud */
    private String tipoOficio = "";

    /** Fecha del Oficio del Pst Solicitante. */
    private String fechaOficio = "";
 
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


    // GETTERS & SETTERS
    /**
     * Identificador de solicitud.
     * @return String
     */
    public String getConsecutivo() {
        return consecutivo;
    }

    /**
     * Identificador de solicitud.
     * @param consecutivo String
     */
    public void setConsecutivo(String consecutivo) {
        this.consecutivo = consecutivo;
    }

    /**
     * Indicador de la Fecha de la solicitud.
     * @return String
     */
    public String getFechaSolicitud() {
        return fechaSolicitud;
    }

    /**
     * Indicador de la Fecha de la solicitud.
     * @param fechaSolicitud String
     */
    public void setFechaSolicitud(String fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    /**
     * Indicador del proveedor.
     * @return String
     */
    public String getProveedor() {
        return proveedor;
    }

    /**
     * Indicador del proveedor.
     * @param proveedor String
     */
    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }

    /**
     * Indicador del estado de la solicitud.
     * @return String
     */
    public String getEstatus() {
        return estatus;
    }

    /**
     * Indicador del estado de la solicitud.
     * @param estatus String
     */
    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    /**
     * Indicador del Número de Oficio de la solicitud.
     * @return String
     */
    public String getNumOficio() {
        return numOficio;
    }

    /**
     * Indicador del Número de Oficio de la solicitud.
     * @param numOficio String
     */
    public void setNumOficio(String numOficio) {
        this.numOficio = numOficio;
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
	 * @return the cancelarDisponible
	 */
	public boolean isCancelarDisponible() {
		return cancelarDisponible;
	}

	/**
	 * @param cancelarDisponible the cancelarDisponible to set
	 */
	public void setCancelarDisponible(boolean cancelarDisponible) {
		this.cancelarDisponible = cancelarDisponible;
	}

	/**
	 * @return the fechaAsignacion
	 */
	public String getFechaAsignacion() {
		return fechaAsignacion;
	}

	/**
	 * @param fechaAsignacion the fechaAsignacion to set
	 */
	public void setFechaAsignacion(String fechaAsignacion) {
		this.fechaAsignacion = fechaAsignacion;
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
