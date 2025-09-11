package mx.ift.sns.modelo.cauto;

import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.*;

/**
 * Representa una Solicitud de Asignación de Numeración Geográfica. Contiene la información del trámite, información de
 * las asignaciones solicitadas y el estatus del proceso.
 */
@Entity
@Table(name = "NG_SOLICITUD_ASIGNACION")
@NamedQuery(name = "SolicitudAutoAsignacion.findAll", query = "SELECT s FROM SolicitudAutoAsignacion s")
public class SolicitudAutoAsignacion implements Serializable {

    /**
     * Serial id.
     */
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

    /**
     * Constructor SolicitudAsignacion.
     */
    public SolicitudAutoAsignacion() {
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
        return "SolicitudAutoAsignacion [idSolicitud=" + idSolicitud + ", version=" + version + "]";
    }

}
