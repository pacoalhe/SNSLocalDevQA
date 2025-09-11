package mx.ift.sns.web.backend.nng.reporteUtilizacion;

import java.io.Serializable;
import java.math.BigDecimal;

import mx.ift.sns.modelo.nng.ArchivoTramiteH4;
import mx.ift.sns.modelo.nng.ArchivoTramiteH5;
import mx.ift.sns.modelo.solicitud.Solicitud;

public class DetalleConsultaReporteUtilizacionNng implements Serializable {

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
    private String numOficio = "";
    
    /** Folio de la ventanilla electronica */
    private String fecha = "";
    
    /** Folio de la ventanilla electronica */
    private String fechaRevision = "";
    
    /** Estatus de entrega */
    private String estatusEntrega = "";
    
    /** Estatus del reporte */
    private String EstatusReporte = "";
    
    /** Estatus de la solicitud */
    private String estatusSolicitud = "";
    
    /** Fecha de prevención */
    private String fechaPrevencion = "";
    
    /** Fecha de respuesta prevención */
    private String fechaRespuestaPrevencion = "";
    
    /** Fecha solicitud de prórroga */
    private String fechaSolicitudProrroga = "";
    
    /** Fecha de respuesta prórroga */
    private String fechaRespuestaProrroga = "";
    
    /** Fecha de respuesta de prorroga. */
    private String fechaRespuestaSolicitudProrroga = "";
    
    /** Semaforo **/
    private String semaforo;
    
    /** mes **/
    private String mes ="";
    
    private String anio = "";
    
    /** bimestre **/
    private String bimestre="";
    
    /** Objeto de la solicitud */
    private ArchivoTramiteH4 solicitud;


	/** idArchivo **/
    private BigDecimal idArchivo;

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

	public String getFecha() {
		return fecha;
	}

	public void setFecha(String fecha) {
		this.fecha = fecha;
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

	public String getFechaRespuestaPrevencion() {
		return fechaRespuestaPrevencion;
	}

	public void setFechaRespuestaPrevencion(String fechaRespuestaPrevencion) {
		this.fechaRespuestaPrevencion = fechaRespuestaPrevencion;
	}

	public String getFechaSolicitudProrroga() {
		return fechaSolicitudProrroga;
	}

	public void setFechaSolicitudProrroga(String fechaSolicitudProrroga) {
		this.fechaSolicitudProrroga = fechaSolicitudProrroga;
	}

	public String getFechaRespuestaProrroga() {
		return fechaRespuestaProrroga;
	}

	public void setFechaRespuestaProrroga(String fechaRespuestaProrroga) {
		this.fechaRespuestaProrroga = fechaRespuestaProrroga;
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

	public String getAnio() {
		return anio;
	}

	public void setAnio(String anio) {
		this.anio = anio;
	}

	public Solicitud getSolicitud() {
		return solicitud;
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

	public String getFechaRespuestaSolicitudProrroga() {
		return fechaRespuestaSolicitudProrroga;
	}

	public void setFechaRespuestaSolicitudProrroga(String fechaRespuestaSolicitudProrroga) {
		this.fechaRespuestaSolicitudProrroga = fechaRespuestaSolicitudProrroga;
	}

	public void setSolicitud(ArchivoTramiteH4 solicitud) {
		this.solicitud = solicitud;
	}
	
    
}
