package mx.ift.sns.modelo.pst;

import java.io.Serializable;

public class TipoRedModalidad implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = -7769858804692075207L;

	/** Contiene la descripcion de la red y el id de la modalidad */
	private String tipoRedModalidad;

	/** Contiene el id de la red y el id de la modalidad separados por un - */
	private String idTipoRedModalidad;

	/**
	 * Constructor vacio
	 */
	public TipoRedModalidad() {
	}

	/**
	 * Constructor por dos parametros
	 * 
	 * @param tipoRedModalidad
	 * @param idTipoRedModalidad
	 */
	public TipoRedModalidad(String tipoRedModalidad, String idTipoRedModalidad) {
		this.tipoRedModalidad = tipoRedModalidad;
		this.idTipoRedModalidad = idTipoRedModalidad;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idTipoRedModalidad == null) ? 0 : idTipoRedModalidad.hashCode());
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
		TipoRedModalidad other = (TipoRedModalidad) obj;
		if (idTipoRedModalidad == null) {
			if (other.idTipoRedModalidad != null)
				return false;
		} else if (!idTipoRedModalidad.equals(other.idTipoRedModalidad))
			return false;
		return true;
	}

	/**
	 * @return the tipoRedModalidad
	 */
	public String getTipoRedModalidad() {
		return tipoRedModalidad;
	}

	/**
	 * @param tipoRedModalidad the tipoRedModalidad to set
	 */
	public void setTipoRedModalidad(String tipoRedModalidad) {
		this.tipoRedModalidad = tipoRedModalidad;
	}

	/**
	 * @return the idTipoRedModalidad
	 */
	public String getIdTipoRedModalidad() {
		return idTipoRedModalidad;
	}

	/**
	 * @param idTipoRedModalidad the idTipoRedModalidad to set
	 */
	public void setIdTipoRedModalidad(String idTipoRedModalidad) {
		this.idTipoRedModalidad = idTipoRedModalidad;
	}
}
