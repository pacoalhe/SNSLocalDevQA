package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "SOLICITUD_INTEGRACION_CIR_IDA_NN")
@NamedQuery(name = "CIRSolicitudIntegracionIdaNN.findAll", query = "SELECT s FROM CIRSolicitudIntegracionIdaNN s")
public class CIRSolicitudIntegracionIdaNN implements Serializable {

	/** Número serial */
	private static final long serialVersionUID = -7934675525481863496L;

	/** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;
    
    /** Version JPA. */
    @Column(name = "VERSION")
    private int version;

    public CIRSolicitudIntegracionIdaNN() {
    	super();
    }

    public CIRSolicitudIntegracionIdaNN(BigDecimal idSolicitud, int version) {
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
