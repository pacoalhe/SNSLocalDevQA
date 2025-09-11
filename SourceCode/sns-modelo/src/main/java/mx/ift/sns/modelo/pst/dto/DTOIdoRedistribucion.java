package mx.ift.sns.modelo.pst.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * DTO Para la consulta de redistribucion que obtiene los IDO de los concesionarios de red.
 * Nota: no se usa la entidad de codigoPst, porque se necesita hacer un query especial para eso,
 * y para no regresar la entidad (codigoPst) con todos sus atributos que no se ocupan, además
 * de que el tipo de red es la que pertenece al convenio y no al proveedor (como lo marca la entidad original)
 * 
 * @author Roberto Shirasago Dominguez
 */
public class DTOIdoRedistribucion implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = -463502914494659754L;

	/** Identificador del codigo */
	private BigDecimal idCodigoPst;

	/** Valor del IDO */
	private Integer idoConcesionario;

	/** Tipo de red que tiene relacionado el IDO al convenio con este concesionario */
	private String tipoRedConvenio;

	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idCodigoPst == null) ? 0 : idCodigoPst.hashCode());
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
		DTOIdoRedistribucion other = (DTOIdoRedistribucion) obj;
		if (idCodigoPst == null) {
			if (other.idCodigoPst != null)
				return false;
		} else if (!idCodigoPst.equals(other.idCodigoPst))
			return false;
		return true;
	}

	/**
	 * @return the idCodigoPst
	 */
	public BigDecimal getIdCodigoPst() {
		return idCodigoPst;
	}

	/**
	 * @param idCodigoPst the idCodigoPst to set
	 */
	public void setIdCodigoPst(BigDecimal idCodigoPst) {
		this.idCodigoPst = idCodigoPst;
	}

	/**
	 * @return the idoConcesionario
	 */
	public Integer getIdoConcesionario() {
		return idoConcesionario;
	}

	/**
	 * @param idoConcesionario the idoConcesionario to set
	 */
	public void setIdoConcesionario(Integer idoConcesionario) {
		this.idoConcesionario = idoConcesionario;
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
