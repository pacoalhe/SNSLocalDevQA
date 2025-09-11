package mx.ift.sns.modelo.cauto;

import mx.ift.sns.modelo.solicitud.TipoNumeracionSol;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.*;

@Entity
@Table(name = "SOLICITUD_INTEGRACION_CIR")
@NamedQuery(name = "CIRSolicitudIntegracion.findAll", query = "SELECT s FROM CIRSolicitudIntegracion s")
public class CIRSolicitudIntegracion implements Serializable {

	/** Número serial */
	private static final long serialVersionUID = -7993235040118684508L;

	/** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;

	@Column(name = "ID_TIPO_NUMERACION", nullable = false)
	private String tipoNumeracion;

	/** Version JPA. */
    @Column(name = "VERSION")
    private int version;

    public CIRSolicitudIntegracion() {
    	super();
    }

	public CIRSolicitudIntegracion(BigDecimal idSolicitud, int version) {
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

	public String getTipoNumeracion() {
		return tipoNumeracion;
	}

	public void setTipoNumeracion(String tipoNumeracion) {
		this.tipoNumeracion = tipoNumeracion;
	}
}
