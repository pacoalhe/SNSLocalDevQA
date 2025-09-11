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
@DiscriminatorValue("21")
@NamedQuery(name = "SolicitudLiberacionCancelacionNng.findAll", query = "SELECT s FROM SolicitudLiberacionCancelacionNng s")
public class SolicitudLiberacionCancelacionNng extends Solicitud implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;
    
    /** Tipo de numeración ESPECIFICA. */
    public static final String TIPO_NUMERACION_ESPECIFICA = "E";

    /** Relación: Una solicitud de liberación puede tener muchas liberaciones solicitadas. */
    @OneToMany(mappedBy = "solicitudLiberacionCancelacion", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<LiberacionSolicitadaCancelacionNng> liberacionesSolicitadasCancelacion;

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
    public SolicitudLiberacionCancelacionNng() {
    }

    /** GETTERS & SETTERS */

    /**
     * Lista de liberaciones solicitidas.
     * @return List
     */
    public List<LiberacionSolicitadaCancelacionNng> getLiberacionesSolicitadasCancelacion() {
        return liberacionesSolicitadasCancelacion;
    }

    /**
     * Lista de liberaciones solicitidas.
     * @param liberacionesSolicitadas List
     */
    public void setLiberacionesSolicitadasCancelacion(
            List<LiberacionSolicitadaCancelacionNng> liberacionesSolicitadasCancelacion) {
        this.liberacionesSolicitadasCancelacion = liberacionesSolicitadasCancelacion;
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
        StringBuilder builder = new StringBuilder();
        builder.append("Solicitud Liberación NNG = {");
        builder.append("id: ").append(this.getId()).append(", ");
        if (this.getProveedorSolicitante() != null) {
            builder.append("solicitante: ").append(this.getProveedorSolicitante().getNombreCorto()).append("}");
        }
        return builder.toString();
    }

    /**
     * Asocia la información de liberación de una numeración con la solicitud que lo ha requerido.
     * @param pLiberacionSolicitada LiberacionSolicitadaNng
     * @return LiberacionSolicitadaNng
     */
    public LiberacionSolicitadaCancelacionNng addLiberacionSolicitadaCancelacion(
            LiberacionSolicitadaCancelacionNng pLiberacionSolicitadaCancelacion) {
        this.getLiberacionesSolicitadasCancelacion().add(pLiberacionSolicitadaCancelacion);
        pLiberacionSolicitadaCancelacion.setSolicitudLiberacionCancelacion(this);
        return pLiberacionSolicitadaCancelacion;
    }

    /**
     * Asocia la información de liberación de una numeración con la solicitud que lo ha requerido.
     * @param pLiberacionSolicitada LiberacionSolicitadaNng
     * @return LiberacionSolicitadaNng
     */
    public LiberacionSolicitadaCancelacionNng removeLiberacionSolicitadaCancelacion(
            LiberacionSolicitadaCancelacionNng pLiberacionSolicitadaCancelacion) {
        this.getLiberacionesSolicitadasCancelacion().remove(pLiberacionSolicitadaCancelacion);
        pLiberacionSolicitadaCancelacion.setSolicitudLiberacionCancelacion(null);
        return pLiberacionSolicitadaCancelacion;
    }
}
