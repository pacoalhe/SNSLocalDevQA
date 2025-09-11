package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "CPSN_SOLICITUD_ASIGNACION")
@NamedQuery(name = "CPSNAutoAsignacion.findAll", query = "SELECT s FROM CPSNAutoAsignacion s")
public class CPSNAutoAsignacion implements Serializable {

	/** Número serial */
	private static final long serialVersionUID = -1979399908889981846L;
	
	 /** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;
    
    /** Version JPA. */
    @Column(name = "VERSION")
    private int version;

	public CPSNAutoAsignacion() {
		super();
	}

	public CPSNAutoAsignacion(BigDecimal idSolicitud, int version) {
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
}
