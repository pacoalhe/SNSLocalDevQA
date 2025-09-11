package mx.ift.sns.modelo.nng;

import java.io.Serializable;
import java.util.Objects;

import javax.persistence.CascadeType;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.Solicitud;

/**
 * Representa una Clave de Servicio de Numeración No Geográfica.
 */
@Entity
@Table(name = "NNG_SOLICITUD_CLAVE_SERVICIO")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("19")
@NamedQuery(name = "SolicitudClaveServicioNng.findAll", query = "SELECT c FROM SolicitudClaveServicioNng c")
public class SolicitudClaveServicioNng extends Solicitud implements Serializable {

	/**
	 * Identificador único de objeto de clase
	 */
	private static final long serialVersionUID = -8248931499999761763L;

    @OneToOne(mappedBy = "solicitudClaveServicio", cascade = CascadeType.ALL)
    private ClaveServicio claveSolicitada;

    /** Relación: Una solicitud puede tener una clasificación archivistica */
    @ManyToOne
    @JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA", nullable = true)
    private ClasificacionArchivistica clasificacionArchivistica;

    /** Version JPA. */
    @Version
    private long version;


    /** Constructor. */
    public SolicitudClaveServicioNng() {
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

    public ClasificacionArchivistica getClasificacionArchivistica() {
        return clasificacionArchivistica;
    }

    public void setClasificacionArchivistica(ClasificacionArchivistica clasificacionArchivistica) {
        this.clasificacionArchivistica = clasificacionArchivistica;
    }

    /**
	 * @return the claveSolicitada
	 */
	public ClaveServicio getClaveSolicitada() {
		return claveSolicitada;
	}

	/**
	 * @param claveSolicitada the claveSolicitada to set
	 */
	public void setClaveSolicitada(ClaveServicio claveSolicitada) {
		this.claveSolicitada = claveSolicitada;
	}

	/**
     * Añade una clave de servicio a catClaveServicio.
     * @param catClaveServicio catClaveServicio
     * @return catClaveServicio
     */
    public ClaveServicio addClaveServicio(ClaveServicio claveServicioSolicitada) {
        this.setClaveSolicitada(claveServicioSolicitada);
        claveServicioSolicitada.setSolicitudClaveServicio(this);
        return claveServicioSolicitada;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SolicitudClaveServicioNng that = (SolicitudClaveServicioNng) o;
        return super.getId() == that.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(super.getId());
    }
}
