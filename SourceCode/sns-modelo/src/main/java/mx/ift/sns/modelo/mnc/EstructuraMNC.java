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
@Table(name = "CAT_ESTRUCTURA_MNC")
@ReadOnly
@NamedQuery(name = "EstructuraMNC.findAll", query = "SELECT s FROM EstructuraMNC s")
public class EstructuraMNC implements Serializable {

	/** Seralización. */
	private static final long serialVersionUID = -166286841927473561L;
	
	/** Identificador de la estructura XX0 */
    public static final Integer ID_XX0 = 1;
    
    /** Identificador de la estructura XXY */
    public static final Integer ID_XXY = 2;
    
    /** Descripcion de la estructura XX0 */
    public static final String DESCRIPCION_XX0 = "XX0";
    
    /** Descripcion de la estructura XXY */
    public static final String DESCRIPCION_XXY = "XXY";

	/** Identificador. */
    @Id
	@Column(name = "ID_ESTRUCTURA_MNC", unique = true, nullable = false)
    private BigDecimal idEstructuraMnc;
    
    /** Descripcion. */
    @Column(name = "DESCRIPCION", nullable = false)
    private String descripcion;

    /** Constructor, por defecto vacío. */
    public EstructuraMNC() {
    }

	/**
	 * @return the idEstructuraMnc
	 */
	public BigDecimal getIdEstructuraMnc() {
		return idEstructuraMnc;
	}

	/**
	 * @param idEstructuraMnc the idEstructuraMnc to set
	 */
	public void setIdEstructuraMnc(BigDecimal idEstructuraMnc) {
		this.idEstructuraMnc = idEstructuraMnc;
	}

	/**
	 * @return the descripcion
	 */
	public String getDescripcion() {
		return descripcion;
	}

	/**
	 * @param descripcion the descripcion to set
	 */
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idEstructuraMnc == null) ? 0 : idEstructuraMnc.hashCode());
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
		EstructuraMNC other = (EstructuraMNC) obj;
		if (idEstructuraMnc == null) {
			if (other.idEstructuraMnc != null)
				return false;
		} else if (!idEstructuraMnc.equals(other.idEstructuraMnc))
			return false;
		return true;
	}

}
