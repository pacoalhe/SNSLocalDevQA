package mx.ift.sns.modelo.solicitud;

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

import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;

/**
 * Representa una Solicitud de Integración de códigos de identificaciónde red. Contiene la información del trámite, información
 * de las numeraciones solicitadas y el estatus del proceso.
 */
/**
 * @author MAVO
 *
 */
@Entity
@Table(name = "SOLICITUD_INTEGRACION_CIR")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("26")
@NamedQuery(name = "SolicitudIntegracionCIR.findAll", query = "SELECT s FROM SolicitudIntegracionCIR s")
public class SolicitudIntegracionCIR extends Solicitud implements Serializable {

	/**
	 * Identificador único de objeto de clase
	 */
	private static final long serialVersionUID = -7989673414753876123L;

	/** Version JPA. */
	@Version
	private long version;

	/** Clasificación Archivistica. */
	@ManyToOne
	@JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA", nullable = true)
	private ClasificacionArchivistica clasificacionArchivistica;

	@ManyToOne
	@JoinColumn(name = "ID_TIPO_NUMERACION", nullable = false)
	private TipoNumeracionSol idTipoNumeracion;

	@ManyToOne
	@JoinColumn(name = "ID_TIPO_CODIGO", nullable = false)
	private CatalogoTipoCodigo idTipoCodigo;

	/**
	 * Relación: Una solicitud de integración puede tener muchas integraciones
	 * solicitadas.
	 */
	@OneToMany(mappedBy = "solicitudIntegracion", cascade = CascadeType.ALL)
	@PrivateOwned
	private List<IntegracionCIRSolicitadosNng> integracionesSolicitadas;

	/** Constructor, por defecto vacío. */
	public SolicitudIntegracionCIR() {

	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return version
	 */
	public long getVersion() {
		return version;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param version the version to set
	 */
	public void setVersion(long version) {
		this.version = version;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return clasificacionArchivistica
	 */
	public ClasificacionArchivistica getClasificacionArchivistica() {
		return clasificacionArchivistica;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param clasificacionArchivistica the clasificacionArchivistica to set
	 */
	public void setClasificacionArchivistica(ClasificacionArchivistica clasificacionArchivistica) {
		this.clasificacionArchivistica = clasificacionArchivistica;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return idTipoNumeracion
	 */
	public TipoNumeracionSol getIdTipoNumeracion() {
		return idTipoNumeracion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param idTipoNumeracion the idTipoNumeracion to set
	 */
	public void setIdTipoNumeracion(TipoNumeracionSol idTipoNumeracion) {
		this.idTipoNumeracion = idTipoNumeracion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return integracionesSolicitadas
	 */
	public List<IntegracionCIRSolicitadosNng> getIntegracionesSolicitadas() {
		return integracionesSolicitadas;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param integracionesSolicitadas the integracionesSolicitadas to set
	 */
	public void setIntegracionesSolicitadas(List<IntegracionCIRSolicitadosNng> integracionesSolicitadas) {
		this.integracionesSolicitadas = integracionesSolicitadas;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return idTipoCodigo
	 */
	public CatalogoTipoCodigo getIdTipoCodigo() {
		return idTipoCodigo;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param idTipoCodigo the idTipoCodigo to set
	 */
	public void setIdTipoCodigo(CatalogoTipoCodigo idTipoCodigo) {
		this.idTipoCodigo = idTipoCodigo;
	}

	/**
	 * Agrega la información de integración de un CIR con la solicitud que lo ha
	 * requerido.
	 * 
	 * @param pIntegracionesSolicitada IntegracionCIRSolicitadosNng
	 * @return IntegracionCIRSolicitadosNng
	 */
	public IntegracionCIRSolicitadosNng addIntegracionesSolicitadas(
			IntegracionCIRSolicitadosNng pIntegracionesSolicitada) {
		this.getIntegracionesSolicitadas().add(pIntegracionesSolicitada);
		pIntegracionesSolicitada.setSolicitudIntegracion(this);
		return pIntegracionesSolicitada;
	}

	/**
	 * Elimina la información de integración de un CIR de la solicitud que lo ha
	 * requerido.
	 * 
	 * @param pIntegracionesSolicitada IntegracionCIRSolicitadosNng
	 * @return IntegracionCIRSolicitadosNng
	 */
	public IntegracionCIRSolicitadosNng removeLiberacionSolicitadas(
			IntegracionCIRSolicitadosNng pIntegracionesSolicitada) {
		this.getIntegracionesSolicitadas().remove(pIntegracionesSolicitada);
		pIntegracionesSolicitada.setSolicitudIntegracion(null);
		return pIntegracionesSolicitada;
	}

}
