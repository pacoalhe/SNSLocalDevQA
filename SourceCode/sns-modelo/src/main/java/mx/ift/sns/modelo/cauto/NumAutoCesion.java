package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

@Entity
@Table(name = "NG_SOLICITUD_CESION")
@NamedQuery(name = "SolicitudCesionNg.findAll", query = "SELECT s FROM SolicitudCesionNg s")
public class NumAutoCesion implements Serializable {

    /**
     * Serial id.
     */
    private static final long serialVersionUID = 1L;

    /** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;

    /** Fecha de Autorización. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_AUTORIZACION")
    private Date fechaAutorizacion;

    /** Relación: Un proveedor puede ser solicitante de muchas solicitudes. */
    @Column(name = "ID_PST_CESIONARIO", nullable = false)
    private int idProveedorSolicitante;

    @Column(name = "ID_REP_LEGAL_CESIONARIO")
    private int idRepresenanteLegal;

    @Column(name = "ID_REP_SUPLENTE_CESIONARIO")
    private int idRepresenanteLegalSuplente;

    @Column(name = "FUSION_PSTS")
    private char fusion_PSTS;

    /** Version JPA. */
    @Column(name = "VERSION")
    private int version;

    // @Column(name = "ID_ZONA")
    // private int idZona;

    public NumAutoCesion() {
        super();
    }

    public NumAutoCesion(BigDecimal idSolicitud, Date fechaAutorizacion, int idProveedorSolicitante,
            int idRepresenanteLegal, int idRepresenanteLegalSuplente, char fusion_PSTS, int version, int idZona) {
        super();
        this.idSolicitud = idSolicitud;
        this.fechaAutorizacion = fechaAutorizacion;
        this.idProveedorSolicitante = idProveedorSolicitante;
        this.idRepresenanteLegal = idRepresenanteLegal;
        this.idRepresenanteLegalSuplente = idRepresenanteLegalSuplente;
        this.fusion_PSTS = fusion_PSTS;
        this.version = version;
        // this.idZona = idZona;
    }

    public BigDecimal getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(BigDecimal idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public Date getFechaAutorizacion() {
        return fechaAutorizacion;
    }

    public void setFechaAutorizacion(Date fechaAutorizacion) {
        this.fechaAutorizacion = fechaAutorizacion;
    }

    public int getIdProveedorSolicitante() {
        return idProveedorSolicitante;
    }

    public void setIdProveedorSolicitante(int idProveedorSolicitante) {
        this.idProveedorSolicitante = idProveedorSolicitante;
    }

    public int getIdRepresenanteLegal() {
        return idRepresenanteLegal;
    }

    public void setIdRepresenanteLegal(int idRepresenanteLegal) {
        this.idRepresenanteLegal = idRepresenanteLegal;
    }

    public int getIdRepresenanteLegalSuplente() {
        return idRepresenanteLegalSuplente;
    }

    public void setIdRepresenanteLegalSuplente(int idRepresenanteLegalSuplente) {
        this.idRepresenanteLegalSuplente = idRepresenanteLegalSuplente;
    }

    public char getFusion_PSTS() {
        return fusion_PSTS;
    }

    public void setFusion_PSTS(char fusion_PSTS) {
        this.fusion_PSTS = fusion_PSTS;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    // public int getIdZona() {
    // return idZona;
    // }
    //
    // public void setIdZona(int idZona) {
    // this.idZona = idZona;
    // }

    @Override
    public String toString() {
        return "NumAutoCesion [idSolicitud=" + idSolicitud + ", idProveedorSolicitante=" + idProveedorSolicitante
                + ", idRepresenanteLegal=" + idRepresenanteLegal + ", idRepresenanteLegalSuplente="
                + idRepresenanteLegalSuplente + ", fechaAutorizacion=" + fechaAutorizacion + ", fusion_PSTS="
                + fusion_PSTS + ", version=" + version + "]";
    }
}
