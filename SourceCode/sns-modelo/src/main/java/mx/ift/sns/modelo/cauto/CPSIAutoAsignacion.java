package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "CPSI_SOLICITUD_ASIGNACION")
@NamedQuery(name = "CPSIAutoAsignacion.findAll", query = "SELECT s FROM CPSIAutoAsignacion s")
public class CPSIAutoAsignacion implements Serializable {

	/** Número serial */
	private static final long serialVersionUID = -6429223703017245245L;
	
	 /** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;
    
    /** Num. */
    @Column(name = "NUM_CPSI_SOLICITADOS")
    private Integer numCpsiSolicitados;
    
    /** Version JPA. */
    @Column(name = "VERSION")
    private int version;

	public CPSIAutoAsignacion() {
		super();
	}

	public CPSIAutoAsignacion(BigDecimal idSolicitud, int version) {
		super();
		this.idSolicitud = idSolicitud;
		this.version = version;
	}

	/**
	 * @return the idSolicitud
	 */
	public BigDecimal getIdSolicitud() {
		return idSolicitud;
	}

	/**
	 * @param idSolicitud the idSolicitud to set
	 */
	public void setIdSolicitud(BigDecimal idSolicitud) {
		this.idSolicitud = idSolicitud;
	}

	/**
	 * @return the version
	 */
	public int getVersion() {
		return version;
	}

	/**
	 * @param version the version to set
	 */
	public void setVersion(int version) {
		this.version = version;
	}

	/**
	 * @return the numCpsiSolicitados
	 */
	public Integer getNumCpsiSolicitados() {
		return numCpsiSolicitados;
	}

	/**
	 * @param numCpsiSolicitados the numCpsiSolicitados to set
	 */
	public void setNumCpsiSolicitados(Integer numCpsiSolicitados) {
		this.numCpsiSolicitados = numCpsiSolicitados;
	}

}
