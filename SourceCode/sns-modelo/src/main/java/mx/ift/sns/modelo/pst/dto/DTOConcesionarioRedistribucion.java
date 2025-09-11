package mx.ift.sns.modelo.pst.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * DTO Para la consulta de redistribucion que obtiene los concesionarios de red.
 * Nota: no se usa la entidad de proveedor, porque se necesita hacer un query especial para eso,
 * y para no regresar la entidad (Proveedor) con todos sus atributos que no se ocupan, ademas
 * de que el tipo de red es la que pertenece al convenio y no al proveedor (como lo marca la entidad original)
 * 
 * @author Roberto Shirasago Dominguez
 */
public class DTOConcesionarioRedistribucion implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = -9156475529630049682L;

	/** Identificador del proveedor */
	private BigDecimal idPst;

	/** Nombre del proveedor */
	private String nombre;

	/** Tipo de red que tiene el convenio con este concesionario */
	private String tipoRedConvenio;
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idPst == null) ? 0 : idPst.hashCode());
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
		DTOConcesionarioRedistribucion other = (DTOConcesionarioRedistribucion) obj;
		if (idPst == null) {
			if (other.idPst != null)
				return false;
		} else if (!idPst.equals(other.idPst))
			return false;
		return true;
	}

	/**
	 * @return the idPst
	 */
	public BigDecimal getIdPst() {
		return idPst;
	}

	/**
	 * @param idPst the idPst to set
	 */
	public void setIdPst(BigDecimal idPst) {
		this.idPst = idPst;
	}

	/**
	 * @return the nombre
	 */
	public String getNombre() {
		return nombre;
	}

	/**
	 * @param nombre the nombre to set
	 */
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	/**
	 * @return the tipoRedConvenio
	 */
	public String getTipoRedConvenio() {
		return tipoRedConvenio;
	}

	/**
	 * @param tipoRedConvenio the tipoRedConvenio to set
	 */
	public void setTipoRedConvenio(String tipoRedConvenio) {
		this.tipoRedConvenio = tipoRedConvenio;
	}
}
