package mx.ift.sns.web.backend.cidn.devolucion;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;

public class DevolucionModel implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    private BigDecimal devolucionId;

    private Proveedor pst;

    private CatalogoCodigosPst codigosPst;

    private EstadoLiberacionSolicitada estatus;

    private Date fechaAsignacion;

    private String numeroOficio;

    public DevolucionModel() {
    }

    public DevolucionModel(BigDecimal devolucionId, Proveedor pst, CatalogoCodigosPst codigosPst,
            EstadoLiberacionSolicitada estatus, Date fechaAsignacion, String numeroOficio) {
        this.devolucionId = devolucionId;
        this.pst = pst;
        this.codigosPst = codigosPst;
        this.estatus = estatus;
        this.fechaAsignacion = fechaAsignacion;
        this.numeroOficio = numeroOficio;
    }

    public BigDecimal getDevolucionId() {
        return devolucionId;
    }

    public void setDevolucionId(BigDecimal devolucionId) {
        this.devolucionId = devolucionId;
    }

    public Proveedor getPst() {
        return pst;
    }

    public void setPst(Proveedor pst) {
        this.pst = pst;
    }

    public CatalogoCodigosPst getCodigosPst() {
        return codigosPst;
    }

    public void setCodigosPst(CatalogoCodigosPst codigosPst) {
        this.codigosPst = codigosPst;
    }

    public EstadoLiberacionSolicitada getEstatus() {
        return estatus;
    }

    public void setEstatus(EstadoLiberacionSolicitada estatus) {
        this.estatus = estatus;
    }

    public Date getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(Date fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public String getNumeroOficio() {
        return numeroOficio;
    }

    public void setNumeroOficio(String numeroOficio) {
        this.numeroOficio = numeroOficio;
    }

}
