package mx.ift.sns.modelo.mnc;

import java.io.Serializable;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;

import org.eclipse.persistence.annotations.PrivateOwned;

import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.Solicitud;

/**
 * Representa una Solicitud de Cesión de MNC. Contiene la información del trámite, información de las cesiones
 * solicitadas y el estatus del proceso.
 */
@Entity
@Table(name = "MNC_SOLICITUD_CESION")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("29")
@NamedQuery(name = "SolicitudCesionMNC.findAll", query = "SELECT s FROM SolicitudCesionMNC s")
public class SolicitudCesionMNC extends Solicitud implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = 3403155160334252268L;

	/** Relación: Muchas solicitudes de cesión pueden ser para mismo Proveedor Cesionario. */
    @ManyToOne
    @JoinColumn(name = "ID_PST_CESIONARIO", nullable = true)
    private Proveedor proveedorCesionario;
    
    /** Relación: Muchas solicitudes de cesión pueden tener el mismo representante Legal del Cesionario. */
    @ManyToOne
    @JoinColumn(name = "ID_REP_LEGAL_CESIONARIO", nullable = true)
    private Contacto representanteLegalCesionario;

    /** Folio del expediente. */
    @Column(name = "FET_CESIONARIO")
    private String FETCesionario;

    /** Relación: Una solicitud puede tener una clasificación archivistica */
    @ManyToOne
    @JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA", nullable = true)
    private ClasificacionArchivistica clasificacionArchivistica;
    
    /** Relación: Una solicitud de cesión puede tener muchas cesiones solicitadas. */
    @OneToMany(mappedBy = "solicitudCesion", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<CesionSolicitadaMNC> cesionesSolicitadas;

    /** Version JPA. */
    @Version
    private long version;

    /** Constructor. */
    public SolicitudCesionMNC() {
    }

	/**
	 * @return the proveedorCesionario
	 */
	public Proveedor getProveedorCesionario() {
		return proveedorCesionario;
	}

	/**
	 * @param proveedorCesionario the proveedorCesionario to set
	 */
	public void setProveedorCesionario(Proveedor proveedorCesionario) {
		this.proveedorCesionario = proveedorCesionario;
	}

	/**
	 * @return the representanteLegalCesionario
	 */
	public Contacto getRepresentanteLegalCesionario() {
		return representanteLegalCesionario;
	}

	/**
	 * @param representanteLegalCesionario the representanteLegalCesionario to set
	 */
	public void setRepresentanteLegalCesionario(Contacto representanteLegalCesionario) {
		this.representanteLegalCesionario = representanteLegalCesionario;
	}

	/**
	 * @return the fETCesionario
	 */
	public String getFETCesionario() {
		return FETCesionario;
	}

	/**
	 * @param fETCesionario the fETCesionario to set
	 */
	public void setFETCesionario(String fETCesionario) {
		FETCesionario = fETCesionario;
	}

	/**
	 * @return the clasificacionArchivistica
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
	 * @return the cesionesSolicitadas
	 */
	public List<CesionSolicitadaMNC> getCesionesSolicitadas() {
		return cesionesSolicitadas;
	}

	/**
	 * @param cesionesSolicitadas the cesionesSolicitadas to set
	 */
	public void setCesionesSolicitadas(List<CesionSolicitadaMNC> cesionesSolicitadas) {
		this.cesionesSolicitadas = cesionesSolicitadas;
	}

	/**
	 * @return the version
	 */
	public long getVersion() {
		return version;
	}

	/**
	 * @param version the version to set
	 */
	public void setVersion(long version) {
		this.version = version;
	}

}
