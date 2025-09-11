package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import mx.ift.sns.modelo.nng.TipoAsignacion;

@Entity
@Table(name = "NNG_SOLICITUD_ASIGNACION")
@NamedQuery(name = "NngSolicitudAsignacion.findAll", query = "SELECT s FROM NngSolicitudAsignacion s")
public class NngSolicitudAsignacion implements Serializable {

    /**
     * Serial id.
     */
    private static final long serialVersionUID = 1L;

    /** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;

    /** Asignacion. */
    // @Column(name = "ID_TIPO_ASIGNACION")
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_ASIGNACION", nullable = false)
    private TipoAsignacion idTipoAsignacion;

    /** Version JPA. */
    @Column(name = "VERSION")
    private int version;

    public NngSolicitudAsignacion() {
        super();
    }

    public NngSolicitudAsignacion(BigDecimal idSolicitud, TipoAsignacion idTipoAsignacion, int version) {
        super();
        this.idSolicitud = idSolicitud;
        this.idTipoAsignacion = idTipoAsignacion;
        this.version = version;
    }

    public BigDecimal getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(BigDecimal idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public TipoAsignacion getIdTipoAsignacion() {
        return idTipoAsignacion;
    }

    public void setIdTipoAsignacion(TipoAsignacion idTipoAsignacion) {
        this.idTipoAsignacion = idTipoAsignacion;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    @Override
    public String toString() {
        return "NngSolicitudAsignacion [idSolicitud=" + idSolicitud + ", idTipoAsignacion=" + idTipoAsignacion
                + ", version=" + version + "]";
    }

}
