package mx.ift.sns.modelo.cidn;

import java.io.Serializable;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.PrivateOwned;

import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.Solicitud;

/**
 * Representa una Solicitud de ASIGNACION DE CÓDIGOS. H3119
 */
@Entity
@Table(name = "CDG_SOLICITUD_ASIGNACION")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("24")
public class SolicitudAsignacionCodIdn extends Solicitud implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Relación: Una solicitud de solicitudAsignacion puede tener muchas aplicadas. */
    @OneToMany(fetch =FetchType.EAGER, mappedBy = "solicitudAsignacion", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<CodAsignacionSolicitada> asignacionesSolicitadas;

    /** Relación: Una solicitud de solicitudAsignacion puede tener muchas aplicadas. */
    @OneToMany(fetch =FetchType.EAGER, mappedBy = "solicitudAsignacion", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<CodAsignacionAsignada> asignacionesAsignadas;

    /**
     * Relación: Una solicitud puede tener una clasificación archivistica
     */
    @ManyToOne
    @JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA", nullable = true)
    private ClasificacionArchivistica clasificacionArchivistica;

    /** Version JPA. */
    // @Version
    /** Version JPA. */
    @Column(name = "VERSION")
    private int version;

    /** Constructor, por defecto vacío. */
    public SolicitudAsignacionCodIdn() {
    }

    /**
     * @return clasificacionArchivistica
     */
    public ClasificacionArchivistica getClasificacionArchivistica() {
        return clasificacionArchivistica;
    }

    /**
     * @param clasificacionArchivistica the clasificacionArchivistica to set
     */
    public void setClasificacionArchivistica(ClasificacionArchivistica clasificacionArchivistica) {
        this.clasificacionArchivistica = clasificacionArchivistica;
    }

    /**
     * Lista de CodAsignacionSolicitada de Asignaciones solicitadas.
     * @return List
     */

    public List<CodAsignacionSolicitada> getAsignacionesSolicitadas() {
        return asignacionesSolicitadas;
    }

    /**
     * Lista de CodAsignacionSolicitada de asignacionSolicitada
     * @param asignacionesSolicitadas List
     */

    public void setAsignacionesSolicitadas(List<CodAsignacionSolicitada> asignacionesSolicitadas) {
        this.asignacionesSolicitadas = asignacionesSolicitadas;
    }

    public List<CodAsignacionAsignada> getAsignacionesAsignadas() {
        return asignacionesAsignadas;
    }

    public void setAsignacionesAsignadas(List<CodAsignacionAsignada> asignacionesAsignadas) {
        this.asignacionesAsignadas = asignacionesAsignadas;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    /**
     * Agrega una CodAsignacionSolicitada Solicitada a la lista de solicitudes.
     * @param pAsignacionSolicitada Información de la asignacion solicitada
     * @return CodAsignacionSolicitada
     */
    public CodAsignacionSolicitada addAsignacionCodigoSolicitada(CodAsignacionSolicitada pAsignacionSolicitada) {
        getAsignacionesSolicitadas().add(pAsignacionSolicitada);
        pAsignacionSolicitada.setSolicitudAsignacion(this);
        return pAsignacionSolicitada;
    }

    /**
     * Elimina una CodAsignacionSolicitada Solicitada de la lista de solicitudes.
     * @param pAsignacionSolicitada Información de la redistribución solicitada
     * @return CodAsignacionSolicitada
     */
    public CodAsignacionSolicitada removeAsignacionCodigoSolicitada(
            CodAsignacionSolicitada pAsignacionSolicitada) {
        getAsignacionesSolicitadas().remove(pAsignacionSolicitada);
        pAsignacionSolicitada.setSolicitudAsignacion(null);
        return pAsignacionSolicitada;
    }

    /**
     * Agrega una CodIdentificacionConvenio Solicitada a la lista de solicitudes.
     * @param pAsignacionAsignada Información de la asignacion asignada
     * @return CodIdentificacionConvenio
     */
    public CodAsignacionAsignada addAsignacionCodigoAsignada(CodAsignacionAsignada pAsignacionAsignada) {
        getAsignacionesAsignadas().add(pAsignacionAsignada);
        pAsignacionAsignada.setSolicitudAsignacion(this);
        return pAsignacionAsignada;
    }

    /**
     * Elimina una CodIdentificacionConvenio Solicitada de la lista de solicitudes.
     * @param pAsignacionAsignada Información de la asignación solicitada
     * @return CodIdentificacionConvenio
     */
    public CodAsignacionAsignada removeAsignacionCodigoAsignada(
            CodAsignacionAsignada pAsignacionAsignada) {
        getAsignacionesAsignadas().remove(pAsignacionAsignada);
        pAsignacionAsignada.setSolicitudAsignacion(null);
        return pAsignacionAsignada;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("Solicitud AsignacionCodIdn = {");
        builder.append("id: ").append(this.getId()).append(", ");
        if (this.getProveedorSolicitante() != null) {
            builder.append("solicitante: ").append(this.getProveedorSolicitante().getNombreCorto()).append(", ");
        }
        builder.append("fecha: ").append(this.getFechaSolicitud()).append("}");
        return builder.toString();
    }
}
