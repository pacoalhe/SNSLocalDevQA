package mx.ift.sns.web.backend.ng.reporteUtilizacion.numerosNacionales;

import java.io.Serializable;
import java.math.BigDecimal;

import mx.ift.sns.modelo.ng.ArchivoTramiteH1;

public class DetalleConsultaReporteUtilizacionNn implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;
    
    /** Identificador de la solicitud. */
    private String consecutivo = "";

    /** Nombre proveedor solicitante. */
    private String solicitante;
    
    /** Folio de la ventanilla electronica */
    private String folioVE = "";
    
    /** Folio de la ventanilla electronica */
    private String fechaPresentacion = "";
    
    /** Folio de la ventanilla electronica */
    private String fechaRevision = "";
    
    /** Folio de la ventanilla electronica */
    private String numOficio = "";
    
    private String anio = "";
    
    /** Estatus de entrega */
    private String estatusEntrega = "";
    
    /** Estatus del reporte */
    private String EstatusReporte = "";
    
    /** Estatus de la solicitud */
    private String estatusSolicitud = "";
    
    /** Fecha de prevencion de la solicitud. */
    private String fechaPrevencion = "";

    /** Fecha de prevencion de la solicitud. */
    private String fechaRespuestaPrevencion = "";

    /** Fecha de solicitud de prorroga. */
    private String fechaSolicitudProrroga = "";
    
    /** Fecha de respuesta de prorroga. */
    private String fechaRespuestaSolicitudProrroga = "";
    
    /** Semaforo **/
    private String semaforo;
    
    /** mes **/
    private String mes ="";
    
    /** bimestre **/
    private String bimestre="";
    
    /** idArchivo **/
    private BigDecimal idArchivo;
    
    /** Objeto de la solicitud */
    private ArchivoTramiteH1 solicitud;

	public ArchivoTramiteH1 getSolicitud() {
		return solicitud;
	}

	public void setSolicitud(ArchivoTramiteH1 solicitud) {
		this.solicitud = solicitud;
	}

	public String getConsecutivo() {
		return consecutivo;
	}

	public void setConsecutivo(String consecutivo) {
		this.consecutivo = consecutivo;
	}

	public String getSolicitante() {
		return solicitante;
	}

	public void setSolicitante(String solicitante) {
		this.solicitante = solicitante;
	}

	public String getFolioVE() {
		return folioVE;
	}

	public void setFolioVE(String folioVE) {
		this.folioVE = folioVE;
	}

	public String getFechaPresentacion() {
		return fechaPresentacion;
	}

	public void setFechaPresentacion(String fechaPresentacion) {
		this.fechaPresentacion = fechaPresentacion;
	}

	public String getNumOficio() {
		return numOficio;
	}

	public void setNumOficio(String numOficio) {
		this.numOficio = numOficio;
	}

	/**
	 * @return the anio
	 */
	public String getAnio() {
		return anio;
	}

	/**
	 * @param anio the anio to set
	 */
	public void setAnio(String anio) {
		this.anio = anio;
	}

	public String getFechaRevision() {
		return fechaRevision;
	}

	public void setFechaRevision(String fechaRevision) {
		this.fechaRevision = fechaRevision;
	}

	public String getEstatusEntrega() {
		return estatusEntrega;
	}

	public void setEstatusEntrega(String estatusEntrega) {
		this.estatusEntrega = estatusEntrega;
	}

	public String getEstatusReporte() {
		return EstatusReporte;
	}

	public void setEstatusReporte(String estatusReporte) {
		EstatusReporte = estatusReporte;
	}

	public String getFechaPrevencion() {
		return fechaPrevencion;
	}

	public void setFechaPrevencion(String fechaPrevencion) {
		this.fechaPrevencion = fechaPrevencion;
	}

	public String getSemaforo() {
		return semaforo;
	}

	public void setSemaforo(String semaforo) {
		this.semaforo = semaforo;
	}

	public String getMes() {
		return mes;
	}

	public void setMes(String mes) {
		this.mes = mes;
	}

	public String getBimestre() {
		return bimestre;
	}

	public void setBimestre(String bimestre) {
		this.bimestre = bimestre;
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

	public BigDecimal getIdArchivo() {
		return idArchivo;
	}

	public void setIdArchivo(BigDecimal idArchivo) {
		this.idArchivo = idArchivo;
	}

	public String getEstatusSolicitud() {
		return estatusSolicitud;
	}

	public void setEstatusSolicitud(String estatusSolicitud) {
		this.estatusSolicitud = estatusSolicitud;
	}

}
