package mx.ift.sns.modelo.nng;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

/**
 * Clase que representa a un objeto de la tabla CAT_TIPO_INTEGRACION_CIR que
 * contiene un identificador y su descripción
 * 
 * @author MAVO
 *
 */
@Entity
@Table(name = "CAT_TIPO_INTEGRACION_CIR")
@ReadOnly
@NamedQuery(name = "TipoIntegracionCIR.findAll", query = "SELECT t FROM TipoIntegracionCIR t")
public class TipoIntegracionCIR implements Serializable {

	/**
	 * Identificador único de objeto de clase.
	 */
	private static final long serialVersionUID = 3584353580294558409L;

	/** Tipo de cambio IDO de concesionario **/
	public static final int IDO_CONCESIONARIO = 1;

	/** Tipo de cambio IDO de asignatario **/
	public static final int IDO_ASIGNATARIO = 2;

	/** Tipo de cambio IDA de concesionario **/
	public static final int IDA_ASIGNATARIO = 3;

	/** Identificador. */
	@Id
	@Column(name = "ID_TIPO_INTEGRACION", unique = true, nullable = false)
	private int idTipoIntegracion;

	/** Descripción. */
	@Column(name = "DESCRIPCION", nullable = false, length = 10)
	private String descripcion;

	public TipoIntegracionCIR() {
		// TODO Auto-generated constructor stub
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return idTipoIntegracion
	 */
	public int getIdTipoIntegracion() {
		return idTipoIntegracion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param idTipoIntegracion the idTipoIntegracion to set
	 */
	public void setIdTipoIntegracion(int idTipoIntegracion) {
		this.idTipoIntegracion = idTipoIntegracion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return descripcion
	 */
	public String getDescripcion() {
		return descripcion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param descripcion the descripcion to set
	 */
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((descripcion == null) ? 0 : descripcion.hashCode());
		result = prime * result + idTipoIntegracion;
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
		TipoIntegracionCIR other = (TipoIntegracionCIR) obj;
		if (descripcion == null) {
			if (other.descripcion != null)
				return false;
		} else if (!descripcion.equals(other.descripcion))
			return false;
		if (idTipoIntegracion != other.idTipoIntegracion)
			return false;
		return true;
	}

}
