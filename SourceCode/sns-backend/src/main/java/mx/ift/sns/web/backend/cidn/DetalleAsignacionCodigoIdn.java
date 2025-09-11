package mx.ift.sns.web.backend.cidn;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import mx.ift.sns.modelo.cidn.SolicitudAsignacionCodIdn;

public class DetalleAsignacionCodigoIdn implements Serializable {

	/** Serialización. */
    private static final long serialVersionUID = 1L;
    private String semaforo;
    private String consecutivo;
    private BigDecimal idTramiteControl;
    private String solicitante;
    private String estatus;
    private String nombreCorto;
    private Date fechaSolicitud;
    private String numOficioAsignacion;
    private Date fechaOficioAsignacion;
    private String numOficioModificacion;
    private Date fechaOficioModificacion;
    private String numOficioBaja;
    private Date fechaOficioBaja;
    private boolean cancelarDisponible = false;
    private SolicitudAsignacionCodIdn solicitud;
  
    /** Fecha del Oficio del Pst Solicitante. */
    private String fechaOficio = "";

    /** Tipo de oficio que hay en ese momento generado */
    private String tipoOficio = "";
    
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
    
    /** Fecha de desistimiento. */
    private String fechaDesechamiento = "";

    /** Fecha de negativa. */
    private String fechaNegativa= "";

    private String fechaLimiteResponderPrevencion="";
    
    private String fechaLimiteResponderProrroga="";
    
    private String oficioPrevencion="";
    
    private String oficioDesechamiento="";
    
    private String oficioNegativa="";
    
    public DetalleAsignacionCodigoIdn() {
    }

    public String getSemaforo() {
        return semaforo;
    }

    public void setSemaforo(String semaforo) {
        this.semaforo = semaforo;
    }

    public String getConsecutivo() {
        return consecutivo;
    }

    public void setConsecutivo(String consecutivo) {
        this.consecutivo = consecutivo;
    }

    public BigDecimal getIdTramiteControl() {
        return idTramiteControl;
    }

    public void setIdTramiteControl(BigDecimal idTramiteControl) {
        this.idTramiteControl = idTramiteControl;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(String solicitante) {
        this.solicitante = solicitante;
    }

    public String getEstatus() {
        return estatus;
    }

    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    public String getNombreCorto() {
        return nombreCorto;
    }

    public void setNombreCorto(String nombreCorto) {
        this.nombreCorto = nombreCorto;
    }

    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public String getNumOficioAsignacion() {
        return numOficioAsignacion;
    }

    public void setNumOficioAsignacion(String numOficioAsignacion) {
        this.numOficioAsignacion = numOficioAsignacion;
    }

    public Date getFechaOficioAsignacion() {
        return fechaOficioAsignacion;
    }

    public void setFechaOficioAsignacion(Date fechaOficioAsignacion) {
        this.fechaOficioAsignacion = fechaOficioAsignacion;
    }

    public String getNumOficioModificacion() {
        return numOficioModificacion;
    }

    public void setNumOficioModificacion(String numOficioModificacion) {
        this.numOficioModificacion = numOficioModificacion;
    }

    public Date getFechaOficioModificacion() {
        return fechaOficioModificacion;
    }

    public void setFechaOficioModificacion(Date fechaOficioModificacion) {
        this.fechaOficioModificacion = fechaOficioModificacion;
    }

    public String getNumOficioBaja() {
        return numOficioBaja;
    }

    public void setNumOficioBaja(String numOficioBaja) {
        this.numOficioBaja = numOficioBaja;
    }

    public Date getFechaOficioBaja() {
        return fechaOficioBaja;
    }

    public void setFechaOficioBaja(Date fechaOficioBaja) {
        this.fechaOficioBaja = fechaOficioBaja;
    }

    public boolean isCancelarDisponible() {
        return cancelarDisponible;
    }

    public void setCancelarDisponible(boolean cancelarDisponible) {
        this.cancelarDisponible = cancelarDisponible;
    }

    public SolicitudAsignacionCodIdn getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(SolicitudAsignacionCodIdn solicitud) {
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

	@Override
	public String toString() {
		return "DetalleAsignacionCodigoIdn [semaforo=" + semaforo + ", consecutivo=" + consecutivo
				+ ", idTramiteControl=" + idTramiteControl + ", solicitante=" + solicitante + ", estatus=" + estatus
				+ ", nombreCorto=" + nombreCorto + ", fechaSolicitud=" + fechaSolicitud + ", numOficioAsignacion="
				+ numOficioAsignacion + ", fechaOficioAsignacion=" + fechaOficioAsignacion + ", numOficioModificacion="
				+ numOficioModificacion + ", fechaOficioModificacion=" + fechaOficioModificacion + ", numOficioBaja="
				+ numOficioBaja + ", fechaOficioBaja=" + fechaOficioBaja + ", cancelarDisponible=" + cancelarDisponible
				+ ", solicitud=" + solicitud + ", fechaOficio=" + fechaOficio + ", tipoOficio=" + tipoOficio
				+ ", fechaPrevencion=" + fechaPrevencion + ", fechaRespuestaPrevencion=" + fechaRespuestaPrevencion
				+ ", fechaSolicitudProrroga=" + fechaSolicitudProrroga + ", fechaRespuestaSolicitudProrroga="
				+ fechaRespuestaSolicitudProrroga + ", fechaDesistimiento=" + fechaDesistimiento
				+ ", fechaDesechamiento=" + fechaDesechamiento + ", fechaNegativa=" + fechaNegativa
				+ ", fechaLimiteResponderPrevencion=" + fechaLimiteResponderPrevencion
				+ ", fechaLimiteResponderProrroga=" + fechaLimiteResponderProrroga + ", oficioPrevencion="
				+ oficioPrevencion + ", oficioDesechamiento=" + oficioDesechamiento + ", oficioNegativa="
				+ oficioNegativa + "]";
	}

}
