package mx.ift.sns.modelo.nng;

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

import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.Solicitud;

/**
 * Representa una Solicitud de Liberación de Numeración No Geográfica. Contiene la información del trámite, información
 * de las liberaciones solicitadas y el estatus del proceso.
 */
@Entity
@Table(name = "NNG_SOLICITUD_LIBERACION")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("9")
@NamedQuery(name = "SolicitudLiberacionNng.findAll", query = "SELECT s FROM SolicitudLiberacionNng s")
public class SolicitudLiberacionNng extends Solicitud implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;
    
    /** Tipo de numeración POR BLOQUE. */
    public static final String TIPO_NUMERACION_BLOQUE = "B";

    /** Relación: Una solicitud de liberación puede tener muchas liberaciones solicitadas. */
    @OneToMany(mappedBy = "solicitudLiberacion", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<LiberacionSolicitadaNng> liberacionesSolicitadas;

    /** Indicador de Liberación solicitada por IFT. */
    @Column(name = "LIBERACION_IFT", length = 1)
    private Boolean liberacionIft;
    
    /**Relación: Una solicitud puede tener una clasificación archivistica */
    @ManyToOne
    @JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA", nullable = true)
    private ClasificacionArchivistica clasificacionArchivistica;

    /** Referencia de Solicitud. */
    @Column(name = "TIPO_NUMERACION", length = 1)
    private String tipoNumeracion;

    /** Version JPA. */
    @Version
    private long version;

    /** Constructor, por defecto vacío. */
    public SolicitudLiberacionNng() {
    }

    /** GETTERS & SETTERS */

    /**
     * Lista de liberaciones solicitidas.
     * @return List
     */
    public List<LiberacionSolicitadaNng> getLiberacionesSolicitadas() {
        return liberacionesSolicitadas;
    }

    /**
     * Lista de liberaciones solicitidas.
     * @param liberacionesSolicitadas List
     */
    public void setLiberacionesSolicitadas(List<LiberacionSolicitadaNng> liberacionesSolicitadas) {
        this.liberacionesSolicitadas = liberacionesSolicitadas;
    }

    /**
     * Indicador de Liberación solicitada por IFT.
     * @return Boolean
     */
    public Boolean isLiberacionIft() {
        return liberacionIft;
    }

    /**
     * Indicador de Liberación solicitada por IFT.
     * @param liberacionIft Boolean
     */
    public void setLiberacionIft(Boolean liberacionIft) {
        this.liberacionIft = liberacionIft;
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
	 * @return the tipoNumeracion
	 */
	public String getTipoNumeracion() {
		return tipoNumeracion;
	}

	/**
	 * @param tipoNumeracion the tipoNumeracion to set
	 */
	public void setTipoNumeracion(String tipoNumeracion) {
		this.tipoNumeracion = tipoNumeracion;
	}

	@Override
    public String toString() {
        return "SolicitudLiberacionNng [liberacionesSolicitadas=" + liberacionesSolicitadas + ", liberacionIft="
                + liberacionIft + ", version=" + version + ", getLiberacionesSolicitadas()="
                + getLiberacionesSolicitadas() + ", isLiberacionIft()=" + isLiberacionIft() + ", getRangosNng()="
                + getRangosNng() + ", getRangos()=" + getRangos() + ", getId()=" + getId() + ", getComentarios()="
                + getComentarios() + ", getFechaIniPruebas()=" + getFechaIniPruebas() + ", getFechaIniUtilizacion()="
                + getFechaIniUtilizacion() + ", getFechaSolicitud()=" + getFechaSolicitud() + ", getReferencia()="
                + getReferencia() + ", getOficios()=" + getOficios() + ", getProveedorSolicitante()="
                + getProveedorSolicitante() + ", getEstadoSolicitud()=" + getEstadoSolicitud() + ", getTipoSolicitud()="
                + getTipoSolicitud() + ", getFechaAsignacion()=" + getFechaAsignacion() + ", getRepresentanteLegal()="
                + getRepresentanteLegal() + ", getRepresentanteSuplente()=" + getRepresentanteSuplente()
                + ", getNumOficioSolicitante()=" + getNumOficioSolicitante() + ", getIdTramiteControl()="
                + getIdTramiteControl() + ", getFET()=" + getFET() + ", getClass()=" + getClass() + ", hashCode()="
                + hashCode() + ", toString()=" + super.toString() + "]";
    }

	   /**
     * Asocia la información de liberación de una numeración con la solicitud que lo ha requerido.
     * @param pLiberacionSolicitada LiberacionSolicitadaNng
     * @return LiberacionSolicitadaNng
     */
    public LiberacionSolicitadaNng addLiberacionSolicitada(LiberacionSolicitadaNng pLiberacionSolicitada) {
        this.getLiberacionesSolicitadas().add(pLiberacionSolicitada);
        pLiberacionSolicitada.setSolicitudLiberacion(this);
        return pLiberacionSolicitada;
    }

    /**
     * Asocia la información de liberación de una numeración con la solicitud que lo ha requerido.
     * @param pLiberacionSolicitada LiberacionSolicitadaNng
     * @return LiberacionSolicitadaNng
     */
    public LiberacionSolicitadaNng removeLiberacionSolicitada(LiberacionSolicitadaNng pLiberacionSolicitada) {
        this.getLiberacionesSolicitadas().remove(pLiberacionSolicitada);
        pLiberacionSolicitada.setSolicitudLiberacion(null);
        return pLiberacionSolicitada;
    }
}
