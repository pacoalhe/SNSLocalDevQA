package mx.ift.sns.modelo.nng;

import java.io.Serializable;
import java.util.List;

import javax.persistence.CascadeType;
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
 * Representa una Solicitud de Asignación de Numeración No Geográfica. Contiene la información del trámite, información
 * de las asignaciones solicitadas y el estatus del proceso.
 */
@Entity
@Table(name = "NNG_SOLICITUD_ASIGNACION")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("7")
@NamedQuery(name = "SolicitudAsignacionNng.findAll", query = "SELECT s FROM SolicitudAsignacionNng s")
public class SolicitudAsignacionNng extends Solicitud implements Serializable {

    /** Serial UID. */
    private static final long serialVersionUID = 1L;

    /** Tipo de Asignacion. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_ASIGNACION")
    private TipoAsignacion tipoAsignacion;

    /** Numeraciones Asignadas. */
    @OneToMany(mappedBy = "solicitudAsignacion", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<NumeracionSolicitadaNng> numeracionesSolicitadas;

    /** Version JPA. */
    @Version
    private long version;
    
    /** Clasificación Archivistica. */
    @ManyToOne
    @JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA" , nullable = true)
    private ClasificacionArchivistica clasificacionArchivistica;

    /** Constructor, por defecto vacío. */
    public SolicitudAsignacionNng() {
    }
    
    @javax.persistence.Transient
    private String numOficio;
    
    @javax.persistence.Transient
    private String tipoOficioSol;

    /**
     * Numeraciones Asignadas.
     * @return the numeracionesSolicitadas
     */
    public List<NumeracionSolicitadaNng> getNumeracionesSolicitadas() {
        return numeracionesSolicitadas;
    }

    /**
     * Numeraciones Asignadas.
     * @param numeracionesSolicitadas the numeracionesSolicitadas to set
     */
    public void setNumeracionesSolicitadas(List<NumeracionSolicitadaNng> numeracionesSolicitadas) {
        this.numeracionesSolicitadas = numeracionesSolicitadas;
    }

    /**
     * Añade una numeracion solicitada a numeracionesSolicitadas.
     * @param numeracionSolicitada NumeracionSolicitadaNng
     * @return numeracionSolicitada
     */
    public NumeracionSolicitadaNng addNumeracionSolicitada(NumeracionSolicitadaNng numeracionSolicitada) throws Exception{
        this.numeracionesSolicitadas.add(numeracionSolicitada);
        numeracionSolicitada.setSolicitudAsignacion(this);
        return numeracionSolicitada;
    }

    /**
     * Elimina una numeracion solicitada a la Solicitud .
     * @param numeracionSolicitada NumeracionSolicitadaNng
     * @return numeracionSolicitada
     */
    public NumeracionSolicitadaNng removeNumeracionSolicitada(NumeracionSolicitadaNng numeracionSolicitada) {
        this.numeracionesSolicitadas.remove(findNumeracionInList(numeracionSolicitada));
        numeracionSolicitada.setSolicitudAsignacion(null);
        return numeracionSolicitada;
    }

    private int findNumeracionInList(NumeracionSolicitadaNng numeracionSolicitada) {
        int index = 0;
        for (NumeracionSolicitadaNng numeracionSolicitadaNng : this.numeracionesSolicitadas) {

            if (numeracionSolicitadaNng == numeracionSolicitada) {
                return index;
            }
            index++;
        }

        return -1;
    }

    /**
     * Tipo de Asignacion.
     * @return the tipoAsignacion
     */
    public TipoAsignacion getTipoAsignacion() {
        return tipoAsignacion;
    }

    /**
     * Tipo de Asignacion.
     * @param tipoAsignacion the tipoAsignacion to set
     */
    public void setTipoAsignacion(TipoAsignacion tipoAsignacion) {
        this.tipoAsignacion = tipoAsignacion;
    }
    
    
    /**
     * Clasificacion Archivistica.
     * @return the clasificacionArchivistica
     */
    public ClasificacionArchivistica getClasificacionArchivistica() {
		return clasificacionArchivistica;
	}

    /**
     * Clasificacion Archivistica.
     * @param clasificacionArchivistica the clasificacionArchivistica to set
     */
	public void setClasificacionArchivistica(ClasificacionArchivistica clasificacionArchivistica) {
		this.clasificacionArchivistica = clasificacionArchivistica;
	}

	/**Metodo que permite obtener el valor
	 * @return  numOficio
	 */
	public String getNumOficio() {
		return numOficio;
	}

	/**Método que permite agregar el valor
	 * @param numOficio the numOficio to set
	 */
	public void setNumOficio(String numOficio) {
		this.numOficio = numOficio;
	}

	/**Metodo que permite obtener el valor
	 * @return  tipoOficioSol
	 */
	public String getTipoOficioSol() {		
		return tipoOficioSol;
	}

	/**Método que permite agregar el valor
	 * @param tipoOficioSol the tipoOficioSol to set
	 */
	public void setTipoOficioSol(String tipoOficioSol) {
		this.tipoOficioSol = tipoOficioSol;
	}

	@Override
    public String toString() {
        StringBuilder b = new StringBuilder();
        b.append("Solicitud Asignación {Id: ").append(getId());
        b.append(", Versión: ").append(version).append("}");
        return b.toString();
    }

}
