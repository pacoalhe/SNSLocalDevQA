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

import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;

@Entity
@Table(name = "NG_SOLICITUD_REDISTRIBUCION")
@NamedQuery(name = "SolicitudRedistribucionNg.findAll", query = "SELECT s FROM SolicitudRedistribucionNg s")
public class NgAutoRedistribucion implements Serializable {
    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;

    /** Version JPA. */
    @Column(name = "VERSION")
    private int version;

    /**
     * Relación: Una solicitud puede tener una clasificación archivistica
     */
    @ManyToOne
    @JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA", nullable = true)
    private ClasificacionArchivistica clasificacionArchivistica;

    public NgAutoRedistribucion() {
        super();
    }

    public NgAutoRedistribucion(BigDecimal idSolicitud, int version) {
        super();
        this.idSolicitud = idSolicitud;
        this.version = version;
    }

    public BigDecimal getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(BigDecimal idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public ClasificacionArchivistica getClasificacionArchivistica() {
        return clasificacionArchivistica;
    }

    public void setClasificacionArchivistica(ClasificacionArchivistica clasificacionArchivistica) {
        this.clasificacionArchivistica = clasificacionArchivistica;
    }

    @Override
    public String toString() {
        return "NgAutoRedistribucion [idSolicitud=" + idSolicitud + ", version=" + version + "]";
    }
}
