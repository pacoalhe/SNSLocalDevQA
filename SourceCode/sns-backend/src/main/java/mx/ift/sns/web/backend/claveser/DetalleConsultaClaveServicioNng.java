package mx.ift.sns.web.backend.claveser;

import java.io.Serializable;
import java.math.BigDecimal;

import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;

/**
 * Representa la información de consulta de una solicitud de liberación adaptada al front.
 */
public class DetalleConsultaClaveServicioNng implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = -1062501605665384677L;
    
    /** Identificador de la solicitud. */
    private String consecutivo = "";
    
    /** Folio de ventanilla electronica. */
    private BigDecimal idTramiteControl;

    /** Clave servicio. */
    private String claveServicio;

    /** Nombre proveedor solicitante. */
    private String solicitante;

    /** Fecha de creación de la solicitud. */
    private String fechaSolicitud = "";

    /** Tipo de oficio que hay en ese momento generado */
    private String tipoOficio = "";
    
    /** Número de oficio del Proveedor Solicitante. */
    private String numOficio = "";

    /** Publicación web */
    private String visibleWeb = "";

    /** Estado de la solicitud. */
    private String estatus = "";
    
    /** Estado de la solicitud. */
    private String estatusSolicitud = "";

    /** Identificador del semaforo */
    private String semaforo;
    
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
    
    /** Cliente. */
    private String cliente;

    /** Solictud. */
    private SolicitudClaveServicioNng solicitud;

    /** Indica si es posible eliminar una solicitud de Liberación. */
    private boolean cancelarDisponible = false;

    /**
     * Solictud.
     * @return solicitud
     */
    public SolicitudClaveServicioNng getSolicitud() {
        return solicitud;
    }

    /**
     * Solictud.
     * @param solicitud solicitud to set
     */
    public void setSolicitud(SolicitudClaveServicioNng solicitud) {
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
	 * @return the consecutivo
	 */
	public String getConsecutivo() {
		return consecutivo;
	}

	/**
	 * @param consecutivo the consecutivo to set
	 */
	public void setConsecutivo(String consecutivo) {
		this.consecutivo = consecutivo;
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
	 * @return the claveServicio
	 */
	public String getClaveServicio() {
		return claveServicio;
	}

	/**
	 * @param claveServicio the claveServicio to set
	 */
	public void setClaveServicio(String claveServicio) {
		this.claveServicio = claveServicio;
	}

	/**
	 * @return the solicitante
	 */
	public String getSolicitante() {
		return solicitante;
	}

	/**
	 * @param solicitante the solicitante to set
	 */
	public void setSolicitante(String solicitante) {
		this.solicitante = solicitante;
	}

	/**
	 * @return the fechaSolicitud
	 */
	public String getFechaSolicitud() {
		return fechaSolicitud;
	}

	/**
	 * @param fechaSolicitud the fechaSolicitud to set
	 */
	public void setFechaSolicitud(String fechaSolicitud) {
		this.fechaSolicitud = fechaSolicitud;
	}

	/**
	 * @return the numOficio
	 */
	public String getNumOficio() {
		return numOficio;
	}

	/**
	 * @param numOficio the numOficio to set
	 */
	public void setNumOficio(String numOficio) {
		this.numOficio = numOficio;
	}

	/**
	 * @return the visibleWeb
	 */
	public String getVisibleWeb() {
		return visibleWeb;
	}

	/**
	 * @param visibleWeb the visibleWeb to set
	 */
	public void setVisibleWeb(String visibleWeb) {
		this.visibleWeb = visibleWeb;
	}

	/**
	 * @return the estatus
	 */
	public String getEstatus() {
		return estatus;
	}

	/**
	 * @param estatus the estatus to set
	 */
	public void setEstatus(String estatus) {
		this.estatus = estatus;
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
	 * @return the estatusSolicitud
	 */
	public String getEstatusSolicitud() {
		return estatusSolicitud;
	}

	/**
	 * @param estatusSolicitud the estatusSolicitud to set
	 */
	public void setEstatusSolicitud(String estatusSolicitud) {
		this.estatusSolicitud = estatusSolicitud;
	}

}
