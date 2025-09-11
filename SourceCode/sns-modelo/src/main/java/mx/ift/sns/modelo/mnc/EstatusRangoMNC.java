package mx.ift.sns.modelo.mnc;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

@Entity
@Table(name = "CAT_ESTATUS_RANGO_MNC")
@ReadOnly
@NamedQuery(name = "EstatusRangoMNC.findAll", query = "SELECT s FROM EstatusRangoMNC s")
public class EstatusRangoMNC implements Serializable {

	/** Seralización. */
	private static final long serialVersionUID = 532353752920183765L;
	
	/** Rango en estado asignado. */
    public static final String ASIGNADO = "A";

    /** Rango en estado reservado. */
    public static final String RESERVADO = "R";

    /** Rango en estado de periodo de reserva. */
    public static final String PERIODO_RESERVA = "J";
    
    /** Rango en estado de programado. */
    public static final String PROGRAMADO = "O";

	/** Identificador. */
    @Id
	@Column(name = "ID_ESTATUS_RANGO_MNC", unique = true, nullable = false)
    private String idEstatusRango;

    /** Descripción. */
    @Column(name = "DESCRIPCION", nullable = false, length = 100)
    private String descripcion;

	/**
	 * @return the idEstatusRango
	 */
	public String getIdEstatusRango() {
		return idEstatusRango;
	}

	/**
	 * @param idEstatusRango the idEstatusRango to set
	 */
	public void setIdEstatusRango(String idEstatusRango) {
		this.idEstatusRango = idEstatusRango;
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
		result = prime * result + ((idEstatusRango == null) ? 0 : idEstatusRango.hashCode());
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
		EstatusRangoMNC other = (EstatusRangoMNC) obj;
		if (idEstatusRango == null) {
			if (other.idEstatusRango != null)
				return false;
		} else if (!idEstatusRango.equals(other.idEstatusRango))
			return false;
		return true;
	}

}
