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
@Table(name = "SOLICITUD_INTEGRACION_CIR_RED_BLO_NNG")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("41")
@NamedQuery(name = "SolicitudIntegracionCIRRedBloNng.findAll", query = "SELECT s FROM SolicitudIntegracionCIRRedBloNng s")
public class SolicitudIntegracionCIRRedBloNng extends Solicitud implements Serializable {


	/** Serialización. */
	private static final long serialVersionUID = 3406283827552715375L;

	/** Version JPA. */
    @Version
    private long version;
    
	 /** Clasificación Archivistica. */
    @ManyToOne
    @JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA" , nullable = true)
    private ClasificacionArchivistica clasificacionArchivistica;

    /** Relación: Una solicitud de integración puede tener muchas integraciones solicitadas. */
   	@OneToMany(mappedBy = "solicitudIntegracionRedBloNng", cascade = CascadeType.ALL)
   	@PrivateOwned
   	private List<IntegracionCIRSolicitadosRedBloNng> integracionCIRSolicitadosRedBloNng;

    /** Relación: Una solicitud de integración puede tener muchas integraciones solicitadas. */
   	@OneToMany(mappedBy = "solicitudRedistribucion", cascade = CascadeType.ALL)
   	@PrivateOwned
   	private List<IntegracionCIRRedistribuidosRedBloNg>  integracionesCIRRedistribuidasRedBloNng;


   	/** Constructor, por defecto vacío. */
	public SolicitudIntegracionCIRRedBloNng() {
		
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
	 * @return the integracionCIRSolicitadosRedBloNng
	 */
	public List<IntegracionCIRSolicitadosRedBloNng> getIntegracionCIRSolicitadosRedBloNng() {
		return integracionCIRSolicitadosRedBloNng;
	}


	/**
	 * @param integracionCIRSolicitadosRedBloNng the integracionCIRSolicitadosRedBloNng to set
	 */
	public void setIntegracionCIRSolicitadosRedBloNng(
			List<IntegracionCIRSolicitadosRedBloNng> integracionCIRSolicitadosRedBloNng) {
		this.integracionCIRSolicitadosRedBloNng = integracionCIRSolicitadosRedBloNng;
	}


	/**
	 * @return the integracionesCIRRedistribuidasRedBloNng
	 */
	public List<IntegracionCIRRedistribuidosRedBloNg> getIntegracionesCIRRedistribuidasRedBloNng() {
		return integracionesCIRRedistribuidasRedBloNng;
	}


	/**
	 * @param integracionesCIRRedistribuidasRedBloNng the integracionesCIRRedistribuidasRedBloNng to set
	 */
	public void setIntegracionesCIRRedistribuidasRedBloNng(
			List<IntegracionCIRRedistribuidosRedBloNg> integracionesCIRRedistribuidasRedBloNng) {
		this.integracionesCIRRedistribuidasRedBloNng = integracionesCIRRedistribuidasRedBloNng;
	}




	/**
	  * Agrega la información de integración de un CIR con la solicitud que lo ha requerido.
	  * @param pIntegracionesSolicitada IntegracionCIRSolicitadosRedBloNng
	  * @return IntegracionCIRSolicitadosRedBloNng
	  */
	 public IntegracionCIRSolicitadosRedBloNng addIntegracionesSolicitadas(IntegracionCIRSolicitadosRedBloNng pIntegracionesSolicitada) {
	     this.getIntegracionCIRSolicitadosRedBloNng().add(pIntegracionesSolicitada);
	     pIntegracionesSolicitada.setSolicitudIntegracionRedBloNng(this);
	     return pIntegracionesSolicitada;
	 }

	/**
	  * Elimina la información de integración de un CIR de la solicitud que lo ha requerido.
	  * @param pIntegracionesSolicitada IntegracionCIRSolicitadosRedBloNng
	  * @return IntegracionCIRSolicitadosRedBloNng
	  */
	 public IntegracionCIRSolicitadosRedBloNng removeIntegracionSolicitadas(IntegracionCIRSolicitadosRedBloNng pIntegracionesSolicitada) {
	     this.getIntegracionCIRSolicitadosRedBloNng().remove(pIntegracionesSolicitada);
	     pIntegracionesSolicitada.setSolicitudIntegracionRedBloNng(null);
	     return pIntegracionesSolicitada;
	 }

	/**
     * Add numeracionesRedistribuidas.
     * @param pnumeracionesRedistribuidas IntegracionCIRRedistribuidosRedBloNg
     * @return IntegracionCIRRedistribuidosRedBloNg
     */
	 public IntegracionCIRRedistribuidosRedBloNg addNumeracionRedistribuida(IntegracionCIRRedistribuidosRedBloNg pnumeracionesRedistribuidas) {
		 this.getIntegracionesCIRRedistribuidasRedBloNng().add(pnumeracionesRedistribuidas);
         pnumeracionesRedistribuidas.setSolicitudRedistribucion(this);
         return pnumeracionesRedistribuidas;
	 }
}
