package mx.ift.sns.modelo.mnc;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

@Entity
@Table(name = "CAT_MCC")
@ReadOnly
@NamedQuery(name = "MCC.findAll", query = "SELECT s FROM MCC s")
public class MCC implements Serializable {


	/** Seralización. */
	private static final long serialVersionUID = 5881348241233556285L;
	
	/** Identificador por defecto de México */
    public static final Integer MCC_MEXICO = 334;

	/** Identificador. */
    @Id
	@Column(name = "ID_MCC", unique = true, nullable = false)
    private BigDecimal idMcc;
    
    /** Pais. */
    @Column(name = "PAIS", nullable = false)
    private String pais;

    /** Constructor, por defecto vacío. */
    public MCC() {
    }

	/**
	 * @return the idMcc
	 */
	public BigDecimal getIdMcc() {
		return idMcc;
	}

	/**
	 * @param idMcc the idMcc to set
	 */
	public void setIdMcc(BigDecimal idMcc) {
		this.idMcc = idMcc;
	}

	/**
	 * @return the pais
	 */
	public String getPais() {
		return pais;
	}

	/**
	 * @param pais the pais to set
	 */
	public void setPais(String pais) {
		this.pais = pais;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idMcc == null) ? 0 : idMcc.hashCode());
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
		MCC other = (MCC) obj;
		if (idMcc == null) {
			if (other.idMcc != null)
				return false;
		} else if (!idMcc.equals(other.idMcc))
			return false;
		return true;
	}

}
