package mx.ift.sns.modelo.mnc;

import java.io.Serializable;
import java.math.BigDecimal;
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

import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.Solicitud;

/**
 * Representa una Solicitud de Asignación de MNC. Contiene la información del trámite, información de las asignaciones
 * solicitadas y el estatus del proceso.
 */
@Entity
@Table(name = "MNC_SOLICITUD_ASIGNACION")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("28")
@NamedQuery(name = "SolicitudAsignacionMNC.findAll", query = "SELECT s FROM SolicitudAsignacionMNC s")
public class SolicitudAsignacionMNC extends Solicitud implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = 6002862005194412503L;

    /** Relación: Una solicitud puede tener una clasificación archivistica */
    @ManyToOne
    @JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA", nullable = true)
    private ClasificacionArchivistica clasificacionArchivistica;

    @Column(name = "MSIN_ADICIONALES", nullable = true)
    private String msinAdicionales;

    @Column(name = "MSIN_UTILIZADOS", nullable = true)
    private BigDecimal msinUtilizados;

    @Column(name = "MSIN_NO_UTILIZADOS", nullable = true)
    private BigDecimal msinNoUtilizados;

    @Column(name = "MSIN_PORCENTAJE_UTILIZADOS", nullable = true)
    private BigDecimal msinPorcentajeUtilizados;

    /** Relación: Una solicitud de asignación puede tener muchas asignaciones de códigos solicitadas. */
    @OneToMany(mappedBy = "solicitudAsignacion", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<AsignacionCodigoAsignadoMNC> asignacionesSolicitadas;

    /** Version JPA. */
    @Version
    private long version;


    /** Constructor. */
    public SolicitudAsignacionMNC() {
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

	/**
	 * @return the msinUtilizados
	 */
	public BigDecimal getMsinUtilizados() {
		return msinUtilizados;
	}

	/**
	 * @param msinUtilizados the msinUtilizados to set
	 */
	public void setMsinUtilizados(BigDecimal msinUtilizados) {
		this.msinUtilizados = msinUtilizados;
	}

	/**
	 * @return the msinNoUtilizados
	 */
	public BigDecimal getMsinNoUtilizados() {
		return msinNoUtilizados;
	}

	/**
	 * @param msinNoUtilizados the msinNoUtilizados to set
	 */
	public void setMsinNoUtilizados(BigDecimal msinNoUtilizados) {
		this.msinNoUtilizados = msinNoUtilizados;
	}

	/**
	 * @return the msinPorcentajeUtilizados
	 */
	public BigDecimal getMsinPorcentajeUtilizados() {
		return msinPorcentajeUtilizados;
	}

	/**
	 * @param msinPorcentajeUtilizados the msinPorcentajeUtilizados to set
	 */
	public void setMsinPorcentajeUtilizados(BigDecimal msinPorcentajeUtilizados) {
		this.msinPorcentajeUtilizados = msinPorcentajeUtilizados;
	}

	/**
	 * @return the msinAdicionales
	 */
	public String getMsinAdicionales() {
		return msinAdicionales;
	}

	/**
	 * @param msinAdicionales the msinAdicionales to set
	 */
	public void setMsinAdicionales(String msinAdicionales) {
		this.msinAdicionales = msinAdicionales;
	}

	/**
	 * @return the asignacionesSolicitadas
	 */
	public List<AsignacionCodigoAsignadoMNC> getAsignacionesSolicitadas() {
		return asignacionesSolicitadas;
	}

	/**
	 * @param asignacionesSolicitadas the asignacionesSolicitadas to set
	 */
	public void setAsignacionesSolicitadas(List<AsignacionCodigoAsignadoMNC> asignacionesSolicitadas) {
		this.asignacionesSolicitadas = asignacionesSolicitadas;
	}

}
