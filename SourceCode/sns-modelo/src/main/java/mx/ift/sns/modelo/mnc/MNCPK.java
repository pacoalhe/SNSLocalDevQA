package mx.ift.sns.modelo.mnc;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 * Representa el indentificador de un Mobile network code (MNC).
 */
@Embeddable
public class MNCPK implements Serializable {

	/** default serial version id, required for serializable classes. */
	private static final long serialVersionUID = -321875845308062686L;

	/** Identificador del codigo de red movil. */
    @Column(name = "ID_MNC", unique = true, nullable = false)
	private BigDecimal idMNC;

    /** Identificador del codigo del pais. */
    @Column(name = "ID_MCC", insertable = false, unique = true, updatable = false, nullable = false)
	private BigDecimal idMCC;

    /** Identificador de la estructura del mnc. */
    @Column(name = "ID_ESTRUCTURA_MNC", insertable = false, unique = true, updatable = false, nullable = false)
	private BigDecimal idEstructuraMNC;

    /** Constructor. */
    public MNCPK() {
    }

	/**
	 * @return the idMNC
	 */
	public BigDecimal getIdMNC() {
		return idMNC;
	}

	/**
	 * @param idMNC the idMNC to set
	 */
	public void setIdMNC(BigDecimal idMNC) {
		this.idMNC = idMNC;
	}

	/**
	 * @return the idMCC
	 */
	public BigDecimal getIdMCC() {
		return idMCC;
	}

	/**
	 * @param idMCC the idMCC to set
	 */
	public void setIdMCC(BigDecimal idMCC) {
		this.idMCC = idMCC;
	}

	/**
	 * @return the idEstructuraMNC
	 */
	public BigDecimal getIdEstructuraMNC() {
		return idEstructuraMNC;
	}

	/**
	 * @param idEstructuraMNC the idEstructuraMNC to set
	 */
	public void setIdEstructuraMNC(BigDecimal idEstructuraMNC) {
		this.idEstructuraMNC = idEstructuraMNC;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idEstructuraMNC == null) ? 0 : idEstructuraMNC.hashCode());
		result = prime * result + ((idMCC == null) ? 0 : idMCC.hashCode());
		result = prime * result + ((idMNC == null) ? 0 : idMNC.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		MNCPK other = (MNCPK) obj;
		if (idEstructuraMNC == null) {
			if (other.idEstructuraMNC != null)
				return false;
		} else if (!idEstructuraMNC.equals(other.idEstructuraMNC))
			return false;
		if (idMCC == null) {
			if (other.idMCC != null)
				return false;
		} else if (!idMCC.equals(other.idMCC))
			return false;
		if (idMNC == null) {
			if (other.idMNC != null)
				return false;
		} else if (!idMNC.equals(other.idMNC))
			return false;
		return true;
	}

	@Override
    public String toString() {
		
		if (idMCC == null || idEstructuraMNC == null || idMNC == null) {
			return "";
		}
		
		return idMCC.intValue() + "-" +  idEstructuraMNC.intValue() + "-" + idMNC.intValue();
	}
}
