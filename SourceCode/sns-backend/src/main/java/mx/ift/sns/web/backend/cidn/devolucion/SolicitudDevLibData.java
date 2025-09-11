package mx.ift.sns.web.backend.cidn.devolucion;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;

public class SolicitudDevLibData implements Serializable {

    /** Serial version. */
    private static final long serialVersionUID = 1L;

    /** Semaforo del Tramite. */
    private String semaforo;

    /** ID del Tramite. */
    private String consecutivo;

    /** Folio de Ventanilla. */
    private BigDecimal folioVentanilla;

    /** Proveedor PST. */
    private String pstSolicitante;

    /** Fecha de Solicitud. */
    private Date fechaSolicitud;

    /** Numero de Oficio Devolucion/Liberacion. */
    private String numOficioDevLib;

    /** Fecha de Oficio Devolucion/Liberacion. */
    private Date fechaOficioDevLib;

    /** Fecha de Reserva. */
    private Date fechaIniReserva;

    /** Fecha Fin de Reserva. */
    private Date fechaFinReserva;

    /** Numero de Oficio Baja. */
    private String numOficioBaja;

    /** Fecha de Oficio Baja. */
    private Date fechaOficioBaja;

    /** Estado de la Solicitud. */
    private String estatusSolicitud;

    /** Fecha de Prevencion. */
    private Date fechaPrevencion;

    /** Fecha Respuesta a Prevencion. */
    private Date fechaRespuestaPrevencion;

    /** Fecha Solicitud Prorroga. */
    private Date fechaSolicitudProrroga;

    /** Fecha Respuesta a Prorroga. */
    private Date fechaRespuestaProrroga;

    /** Fecha Solicitud de Desitimiento. */
    private Date fechaSolicitudDesistimiento;

    /** Fecha de Negativa. */
    private Date fechaNegativa;

    private boolean cancelarDisponible = false;

    /** Selicitud Devolucion Liveracion CIP. */
    private SolicitudDevolucionCodId solicitudDevolucion;

    public SolicitudDevLibData() {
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

    public BigDecimal getFolioVentanilla() {
        return folioVentanilla;
    }

    public void setFolioVentanilla(BigDecimal folioVentanilla) {
        this.folioVentanilla = folioVentanilla;
    }

    public String getPstSolicitante() {
        return pstSolicitante;
    }

    public void setPstSolicitante(String pstSolicitante) {
        this.pstSolicitante = pstSolicitante;
    }

    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public String getNumOficioDevLib() {
        return numOficioDevLib;
    }

    public void setNumOficioDevLib(String numOficioDevLib) {
        this.numOficioDevLib = numOficioDevLib;
    }

    public Date getFechaOficioDevLib() {
        return fechaOficioDevLib;
    }

    public void setFechaOficioDevLib(Date fechaOficioDevLib) {
        this.fechaOficioDevLib = fechaOficioDevLib;
    }

    public Date getFechaIniReserva() {
        return fechaIniReserva;
    }

    public void setFechaIniReserva(Date fechaIniReserva) {
        this.fechaIniReserva = fechaIniReserva;
    }

    public Date getFechaFinReserva() {
        return fechaFinReserva;
    }

    public void setFechaFinReserva(Date fechaFinReserva) {
        this.fechaFinReserva = fechaFinReserva;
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

    public String getEstatusSolicitud() {
        return estatusSolicitud;
    }

    public void setEstatusSolicitud(String estatusSolicitud) {
        this.estatusSolicitud = estatusSolicitud;
    }

    public Date getFechaPrevencion() {
        return fechaPrevencion;
    }

    public void setFechaPrevencion(Date fechaPrevencion) {
        this.fechaPrevencion = fechaPrevencion;
    }

    public Date getFechaRespuestaPrevencion() {
        return fechaRespuestaPrevencion;
    }

    public void setFechaRespuestaPrevencion(Date fechaRespuestaPrevencion) {
        this.fechaRespuestaPrevencion = fechaRespuestaPrevencion;
    }

    public Date getFechaSolicitudProrroga() {
        return fechaSolicitudProrroga;
    }

    public void setFechaSolicitudProrroga(Date fechaSolicitudProrroga) {
        this.fechaSolicitudProrroga = fechaSolicitudProrroga;
    }

    public Date getFechaRespuestaProrroga() {
        return fechaRespuestaProrroga;
    }

    public void setFechaRespuestaProrroga(Date fechaRespuestaProrroga) {
        this.fechaRespuestaProrroga = fechaRespuestaProrroga;
    }

    public Date getFechaSolicitudDesistimiento() {
        return fechaSolicitudDesistimiento;
    }

    public void setFechaSolicitudDesistimiento(Date fechaSolicitudDesistimiento) {
        this.fechaSolicitudDesistimiento = fechaSolicitudDesistimiento;
    }

    public Date getFechaNegativa() {
        return fechaNegativa;
    }

    public void setFechaNegativa(Date fechaNegativa) {
        this.fechaNegativa = fechaNegativa;
    }

    public SolicitudDevolucionCodId getSolicitudDevolucion() {
        return solicitudDevolucion;
    }

    public void setSolicitudDevolucion(SolicitudDevolucionCodId solicitudDevolucion) {
        this.solicitudDevolucion = solicitudDevolucion;
    }

    public boolean isCancelarDisponible() {
        return cancelarDisponible;
    }

    public void setCancelarDisponible(boolean cancelarDisponible) {
        this.cancelarDisponible = cancelarDisponible;
    }

}
