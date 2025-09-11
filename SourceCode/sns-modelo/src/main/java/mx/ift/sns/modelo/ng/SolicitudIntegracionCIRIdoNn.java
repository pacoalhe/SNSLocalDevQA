package mx.ift.sns.modelo.ng;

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
 * Representa una Solicitud de Integración de códigos de identificaciónde red para IDO. Contiene la información del trámite, información
 * de las numeraciones solicitadas y el estatus del proceso.
 */
@Entity
@Table(name = "SOLICITUD_INTEGRACION_CIR_IDO_NN")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("38")
@NamedQuery(name = "SolicitudIntegracionCIRIdoNn.findAll", query = "SELECT s FROM SolicitudIntegracionCIRIdoNn s")
public class SolicitudIntegracionCIRIdoNn  extends Solicitud implements Serializable {

	/**
	 * Identificador único de objeto de clase
	 */
	private static final long serialVersionUID = -7989673414753876123L;
	
	/** Version JPA. */
    @Version
    private long version;
    
	 /** Clasificación Archivistica. */
    @ManyToOne
    @JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA" , nullable = true)
    private ClasificacionArchivistica clasificacionArchivistica;

   	/** Relación: Una solicitud de integración puede tener muchas integraciones solicitadas. */
   	@OneToMany(mappedBy = "solicitudIntegracionNNacional", cascade = CascadeType.ALL)
   	@PrivateOwned
   	private List<IntegracionCIRSolicitadosNg> integracionesSolicitadasNNacionales;

   	/** Relación: Una solicitud de redistribución puede tener muchas redistribuciones aplicadas. */
    @OneToMany(mappedBy = "solicitudRedistribucion", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<IntegracionCIRRedistribuidosNg> integracionesRedistribuidasNNacionales;


	/** Constructor, por defecto vacío. */
	public SolicitudIntegracionCIRIdoNn() {
		
	}

	/**Metodo que permite obtener el valor
	 * @return  version
	 */
	public long getVersion() {
		return version;
	}

	/**Método que permite agregar el valor
	 * @param version the version to set
	 */
	public void setVersion(long version) {
		this.version = version;
	}

	/**Metodo que permite obtener el valor
	 * @return  clasificacionArchivistica
	 */
	public ClasificacionArchivistica getClasificacionArchivistica() {
		return clasificacionArchivistica;
	}

	/**Método que permite agregar el valor
	 * @param clasificacionArchivistica the clasificacionArchivistica to set
	 */
	public void setClasificacionArchivistica(ClasificacionArchivistica clasificacionArchivistica) {
		this.clasificacionArchivistica = clasificacionArchivistica;
	}

	/**
	 * @return the integracionesSolicitadasNNacionales
	 */
	public List<IntegracionCIRSolicitadosNg> getIntegracionesSolicitadasNNacionales() {
		return integracionesSolicitadasNNacionales;
	}

	/**
	 * @param integracionesSolicitadasNNacionales the integracionesSolicitadasNNacionales to set
	 */
	public void setIntegracionesSolicitadasNNacionales(
			List<IntegracionCIRSolicitadosNg> integracionesSolicitadasNNacionales) {
		this.integracionesSolicitadasNNacionales = integracionesSolicitadasNNacionales;
	}

	/**
	 * @return the integracionesRedistribuidasNNacionales
	 */
	public List<IntegracionCIRRedistribuidosNg> getIntegracionesRedistribuidasNNacionales() {
		return integracionesRedistribuidasNNacionales;
	}

	/**
	 * @param integracionesRedistribuidasNNacionales the integracionesRedistribuidasNNacionales to set
	 */
	public void setIntegracionesRedistribuidasNNacionales(
			List<IntegracionCIRRedistribuidosNg> integracionesRedistribuidasNNacionales) {
		this.integracionesRedistribuidasNNacionales = integracionesRedistribuidasNNacionales;
	}


	 /**
	  * Agrega la información de integración de un CIR con la solicitud que lo ha requerido.
	  * @param pIntegracionesSolicitada IntegracionCIRSolicitadosNng
	  * @return IntegracionCIRSolicitadosNng
	  */
	 public IntegracionCIRSolicitadosNg addIntegracionesSolicitadas(IntegracionCIRSolicitadosNg pIntegracionesSolicitada) {
	     this.getIntegracionesSolicitadasNNacionales().add(pIntegracionesSolicitada);
	     pIntegracionesSolicitada.setSolicitudIntegracionNNacional(this);
	     return pIntegracionesSolicitada;
	 }

	 /**
	  * Elimina la información de integración de un CIR de la solicitud que lo ha requerido.
	  * @param pIntegracionesSolicitada IntegracionCIRSolicitadosNng
	  * @return IntegracionCIRSolicitadosNng
	  */
	 public IntegracionCIRSolicitadosNg removeIntegracionSolicitadas(IntegracionCIRSolicitadosNg pIntegracionesSolicitada) {
	     this.getIntegracionesSolicitadasNNacionales().remove(pIntegracionesSolicitada);
	     pIntegracionesSolicitada.setSolicitudIntegracionNNacional(null);
	     return pIntegracionesSolicitada;
	 }

	/**
     * Add numeracionesRedistribuidas.
     * @param pnumeracionesRedistribuidas IntegracionCIRRedistribuidosNg
     * @return IntegracionCIRRedistribuidosNg
     */
	 public IntegracionCIRRedistribuidosNg addNumeracionRedistribuida(IntegracionCIRRedistribuidosNg pnumeracionesRedistribuidas) {
		 this.getIntegracionesRedistribuidasNNacionales().add(pnumeracionesRedistribuidas);
         pnumeracionesRedistribuidas.setSolicitudRedistribucion(this);
         return pnumeracionesRedistribuidas;
	 }
}
