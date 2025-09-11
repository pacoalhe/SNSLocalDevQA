package mx.ift.sns.modelo.mnc.asignacion;

import java.io.Serializable;

/** Representa la información de la consulta de la ventana de SUGERIR de una solicitud de asignación mnc adaptada al front. */
public class DetalleConsultaSugerenciaAsignacionMNC implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = 2308688711419537967L;

	/** Identificador del registro */
	private Integer id;

	/** Descripción referente a la cantidad. */
	private String descripcion = "";

	/** Cantidad de MSIN que se sugieren. */
	private String cantidadMSIN = "";

	/**
	 * @return the id
	 */
	public Integer getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(Integer id) {
		this.id = id;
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

	/**
	 * @return the cantidadMSIN
	 */
	public String getCantidadMSIN() {
		return cantidadMSIN;
	}

	/**
	 * @param cantidadMSIN the cantidadMSIN to set
	 */
	public void setCantidadMSIN(String cantidadMSIN) {
		this.cantidadMSIN = cantidadMSIN;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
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
		DetalleConsultaSugerenciaAsignacionMNC other = (DetalleConsultaSugerenciaAsignacionMNC) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

}
