package mx.ift.sns.modelo.mnc;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.SequenceGenerator;

/**
 * Representa el indentificador de un Rango de Código de Red Móvil
 */
@Embeddable
public class RangoMNCPK implements Serializable {

	/** default serial version id, required for serializable classes. */
	private static final long serialVersionUID = -7687128494048712786L;

	/** Primary Key. */
    @SequenceGenerator(name = "SEQ_RANGO_MNC", sequenceName = "SEQ_RANGO_MNC", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_RANGO_MNC")
    @Column(name = "ID_RANGO_MNC", unique = true, nullable = false)
    private BigDecimal idRangoMNC;

    /** Identificador del codigo de red movil. */
    @Column(name = "ID_MNC", unique = true, nullable = false)
	private BigDecimal idMNC;

    /** Identificador del codigo del pais. */
    @Column(name = "ID_MCC", unique = true, nullable = false)
	private BigDecimal idMCC;

    /** Identificador de la estructura del mnc. */
    @Column(name = "ID_ESTRUCTURA_MNC", unique = true, nullable = false)
	private BigDecimal idEstructuraMNC;

    /** Constructor. */
    public RangoMNCPK() {
    	
    }
    
    

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idEstructuraMNC == null) ? 0 : idEstructuraMNC.hashCode());
		result = prime * result + ((idMCC == null) ? 0 : idMCC.hashCode());
		result = prime * result + ((idMNC == null) ? 0 : idMNC.hashCode());
		result = prime * result + ((idRangoMNC == null) ? 0 : idRangoMNC.hashCode());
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
		RangoMNCPK other = (RangoMNCPK) obj;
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
		if (idRangoMNC == null) {
			if (other.idRangoMNC != null)
				return false;
		} else if (!idRangoMNC.equals(other.idRangoMNC))
			return false;
		return true;
	}


	/**
	 * @return the idRangoMNC
	 */
	public BigDecimal getIdRangoMNC() {
		return idRangoMNC;
	}

	/**
	 * @param idRangoMNC the idRangoMNC to set
	 */
	public void setIdRangoMNC(BigDecimal idRangoMNC) {
		this.idRangoMNC = idRangoMNC;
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

}
