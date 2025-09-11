/**
 * 
 */
package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

/**
 * Representa una solicitud de liberación de MNC para archivos de carga
 * @author MAVO
 * @since 25 de septiembre de 2023
 * 
 */
@Entity
@Table(name = "MNC_SOLICITUD_LIBERACION")
@NamedQuery(name = "MNCAutoLiberacion.findAll", query = "SELECT s FROM MNCAutoLiberacion s")
public class MNCAutoLiberacion implements Serializable {

	/**
	 * Número de serie de la clase
	 */
	private static final long serialVersionUID = 4176542823697834971L;
	/** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;
    
    /** Version JPA. */
    @Column(name = "VERSION")
    private int version;

	public MNCAutoLiberacion() {
		super();
	}

	public MNCAutoLiberacion(BigDecimal idSolicitud, int version) {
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
