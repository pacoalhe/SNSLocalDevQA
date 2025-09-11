/**
 * 
 */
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

import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.Solicitud;

/**
 * Objeto que representa  una Solicitud de Liberación de MNC para el apoyo en el negocio de liberar un MNC de su asignación previa a cierto proveedor.
 * @author MAVO
 * @since 25 de septiembre de 2023
 * @version 1.0
 */
@Entity
@Table(name = "MNC_SOLICITUD_LIBERACION")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("30")
@NamedQuery(name = "SolicitudLiberacionMnc.findAll", query = "SELECT s FROM SolicitudLiberacionMnc s")
public class SolicitudLiberacionMnc extends Solicitud implements Serializable {

	/** Número de Serie del objetos para hacerlo único*/
	private static final long serialVersionUID = -4888686313109903422L;
	  
	 /** Relación: Una solicitud de liberación puede tener muchas liberaciones solicitadas. */
	@OneToMany(mappedBy = "solicitudLiberacionMnc", cascade = CascadeType.ALL)
	@PrivateOwned
	private List<LiberacionSolicitadaMnc> liberacionesSolicitadas;
			
	
	/**Relación: Una solicitud puede tener una clasificación archivistica */
	@ManyToOne
	@JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA", nullable = true)
	private ClasificacionArchivistica clasificacionArchivistica;
	
	/** Indicador de Liberación solicitada por IFT. */
    @Column(name = "LIBERACION_IFT", length = 1)
    private Boolean liberacionIft;
	
	/** Version JPA. */
	@Version
	private long version;

	/**Metodo que permite obtener la lista de liberaciones solicitadas
	 * @return  liberacionesSolicitadas
	 */
	public List<LiberacionSolicitadaMnc> getLiberacionesSolicitadas() {
		return liberacionesSolicitadas;
	}

	/**Método que permite agregar la lista de liberaciones solicitadas
	 * @param liberacionesSolicitadas the liberacionesSolicitadas to set
	 */
	public void setLiberacionesSolicitadas(List<LiberacionSolicitadaMnc> liberacionesSolicitadas) {
		this.liberacionesSolicitadas = liberacionesSolicitadas;
	}
	
	/**Metodo que permite obtener el valor de la clasificacion archivistica
	 * @return  clasificacionArchivistica
	 */
	public ClasificacionArchivistica getClasificacionArchivistica() {
		return clasificacionArchivistica;
	}

	/**Método que permite agregar el valor clasificacion archivistica
	 * @param clasificacionArchivistica the clasificacionArchivistica to set
	 */
	public void setClasificacionArchivistica(ClasificacionArchivistica clasificacionArchivistica) {
		this.clasificacionArchivistica = clasificacionArchivistica;
	}


	/**Metodo que permite obtener el valor
	 * @return  liberacionIft
	 */
	public Boolean isLiberacionIft() {
		return liberacionIft;
	}

	/**Método que permite agregar el valor
	 * @param liberacionIft the liberacionIft to set
	 */
	public void setLiberacionIft(Boolean liberacionIft) {
		this.liberacionIft = liberacionIft;
	}

	/**
	  * Agrega la información de liberación de un MNC con la solicitud que lo ha requerido.
	  * @param pLiberacionSolicitada LiberacionSolicitadaMnc
	  * @return LiberacionSolicitadaMnc
	  */
	 public LiberacionSolicitadaMnc addLiberacionSolicitada(LiberacionSolicitadaMnc pLiberacionSolicitada) {
	     this.getLiberacionesSolicitadas().add(pLiberacionSolicitada);
	     pLiberacionSolicitada.setSolicitudLiberacionMnc(this);
	     return pLiberacionSolicitada;
	 }

	 /**
	  * Elimina la información de liberación de una numeración de la solicitud que lo ha requerido.
	  * @param pLiberacionSolicitada LiberacionSolicitadaMnc
	  * @return LiberacionSolicitadaMnc
	  */
	 public LiberacionSolicitadaMnc removeLiberacionSolicitada(LiberacionSolicitadaMnc pLiberacionSolicitada) {
	     this.getLiberacionesSolicitadas().remove(pLiberacionSolicitada);
	     pLiberacionSolicitada.setSolicitudLiberacionMnc(null);
	     return pLiberacionSolicitada;
	 }

	@Override
	public String toString() {
		return "SolicitudLiberacionMnc [liberacionesSolicitadas=" + liberacionesSolicitadas
				+ ", clasificacionArchivistica=" + clasificacionArchivistica + ", version=" + version
				+ ", getLiberacionesSolicitadas()=" + getLiberacionesSolicitadas() + ", getClasificacionArchivistica()="
				+ getClasificacionArchivistica() + "]";
	}
	 
	 
}
