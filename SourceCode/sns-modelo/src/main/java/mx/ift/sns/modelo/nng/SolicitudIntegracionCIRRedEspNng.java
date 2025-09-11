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
 * Representa una Solicitud de Redistribución de Numeración No Geográfica para cambio de Concesionario de Red.
 */
@Entity
@Table(name = "SOLICITUD_INTEGRACION_CIR_RED_ESP_NNG")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("39")
@NamedQuery(name = "SolicitudIntegracionCIRRedEspNng.findAll", query = "SELECT s FROM SolicitudIntegracionCIRRedEspNng s")
public class SolicitudIntegracionCIRRedEspNng extends Solicitud implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = -474700946045627739L;

	/** Version JPA. */
    @Version
    private long version;
    
	 /** Clasificación Archivistica. */
    @ManyToOne
    @JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA" , nullable = true)
    private ClasificacionArchivistica clasificacionArchivistica;

    /** Relación: Una solicitud de integración puede tener muchas integraciones solicitadas. */
   	@OneToMany(mappedBy = "solicitudIntegracionRedEspNng", cascade = CascadeType.ALL)
   	@PrivateOwned
   	private List<IntegracionCIRSolicitadosRedEspNng> integracionCIRSolicitadosRedEspNng;

    /** Relación: Una solicitud de integración puede tener muchas integraciones solicitadas. */
   	@OneToMany(mappedBy = "solicitudRedistribucion", cascade = CascadeType.ALL)
   	@PrivateOwned
   	private List<IntegracionCIRRedistribuidosRedEspNg>  integracionesCIRRedistribuidasRedEspNng;


   	/** Constructor, por defecto vacío. */
	public SolicitudIntegracionCIRRedEspNng() {
		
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
	 * @return the integracionCIRSolicitadosRedEspNng
	 */
	public List<IntegracionCIRSolicitadosRedEspNng> getIntegracionCIRSolicitadosRedEspNng() {
		return integracionCIRSolicitadosRedEspNng;
	}


	/**
	 * @param integracionCIRSolicitadosRedEspNng the integracionCIRSolicitadosRedEspNng to set
	 */
	public void setIntegracionCIRSolicitadosRedEspNng(
			List<IntegracionCIRSolicitadosRedEspNng> integracionCIRSolicitadosRedEspNng) {
		this.integracionCIRSolicitadosRedEspNng = integracionCIRSolicitadosRedEspNng;
	}

	/**
	 * @return the integracionesCIRRedistribuidasRedEspNng
	 */
	public List<IntegracionCIRRedistribuidosRedEspNg> getIntegracionesCIRRedistribuidasRedEspNng() {
		return integracionesCIRRedistribuidasRedEspNng;
	}


	/**
	 * @param integracionesCIRRedistribuidasRedEspNng the integracionesCIRRedistribuidasRedEspNng to set
	 */
	public void setIntegracionesCIRRedistribuidasRedEspNng(
			List<IntegracionCIRRedistribuidosRedEspNg> integracionesCIRRedistribuidasRedEspNng) {
		this.integracionesCIRRedistribuidasRedEspNng = integracionesCIRRedistribuidasRedEspNng;
	}


	/**
	  * Agrega la información de integración de un CIR con la solicitud que lo ha requerido.
	  * @param pIntegracionesSolicitada IntegracionCIRSolicitadosNng
	  * @return IntegracionCIRSolicitadosNng
	  */
	 public IntegracionCIRSolicitadosRedEspNng addIntegracionesSolicitadas(IntegracionCIRSolicitadosRedEspNng pIntegracionesSolicitada) {
	     this.getIntegracionCIRSolicitadosRedEspNng().add(pIntegracionesSolicitada);
	     pIntegracionesSolicitada.setSolicitudIntegracionRedEspNng(this);
	     return pIntegracionesSolicitada;
	 }

	/**
	  * Elimina la información de integración de un CIR de la solicitud que lo ha requerido.
	  * @param pIntegracionesSolicitada IntegracionCIRSolicitadosNng
	  * @return IntegracionCIRSolicitadosNng
	  */
	 public IntegracionCIRSolicitadosRedEspNng removeIntegracionSolicitadas(IntegracionCIRSolicitadosRedEspNng pIntegracionesSolicitada) {
	     this.getIntegracionCIRSolicitadosRedEspNng().remove(pIntegracionesSolicitada);
	     pIntegracionesSolicitada.setSolicitudIntegracionRedEspNng(null);
	     return pIntegracionesSolicitada;
	 }

	/**
     * Add numeracionesRedistribuidas.
     * @param pnumeracionesRedistribuidas IntegracionCIRRedistribuidosRedEspNg
     * @return IntegracionCIRRedistribuidosRedEspNg
     */
	 public IntegracionCIRRedistribuidosRedEspNg addNumeracionRedistribuida(IntegracionCIRRedistribuidosRedEspNg pnumeracionesRedistribuidas) {
		 this.getIntegracionesCIRRedistribuidasRedEspNng().add(pnumeracionesRedistribuidas);
         pnumeracionesRedistribuidas.setSolicitudRedistribucion(this);
         return pnumeracionesRedistribuidas;
	 }
}
