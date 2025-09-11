package mx.ift.sns.modelo.nng;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

/**
 * Clase que representa a un objeto de la tabla CAT_ESTATUS_INTEGRACION_CIR 
 * que contiene un identificador y su descripción 
 * @author MAVO
 *
 */
@Entity
@Table(name = "CAT_ESTATUS_INTEGRACION_CIR")
@ReadOnly
@NamedQuery(name = "EstatusIntegracionNngCIR.findAll", query = "SELECT e FROM EstatusIntegracionNngCIR e")
public class EstatusIntegracionNngCIR implements Serializable {

	/**
	 * Identificador único de objeto de clase.
	 */
	private static final long serialVersionUID = 5897884558654929269L;
	
	/**Integración en estado solicitada**/
	public static final int SOLICITADA = 1;
	
	/**Integración en estado pendiente**/
	public static final int PENDIENTE = 2;
	
	/**Integración en estado realizada**/
	public static final int INTEGRADO = 3;

	/**Integración en estado cancelado**/
	public static final int CANCELADO = 4;
	
	
	/** Identificador. */
    @Id
	@Column(name = "ID_ESTATUS_INTEGRACION", unique = true, nullable = false)
    private int idEstatusIntegracion;
    
    /** Descripción. */
    @Column(name = "DESCRIPCION", nullable = false, length = 10)
    private String descripcion;
    
	public EstatusIntegracionNngCIR() {
		// TODO Auto-generated constructor stub
	}

	/**Metodo que permite obtener el valor
	 * @return  idEstatusIntegracion
	 */
	public int getIdEstatusIntegracion() {
		return idEstatusIntegracion;
	}

	/**Método que permite agregar el valor
	 * @param idEstatusIntegracion the idEstatusIntegracion to set
	 */
	public void setIdEstatusIntegracion(int idEstatusIntegracion) {
		this.idEstatusIntegracion = idEstatusIntegracion;
	}

	/**Metodo que permite obtener el valor
	 * @return  descripcion
	 */
	public String getDescripcion() {
		return descripcion;
	}

	/**Método que permite agregar el valor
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
		result = prime * result + idEstatusIntegracion;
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
		EstatusIntegracionNngCIR other = (EstatusIntegracionNngCIR) obj;
		if (descripcion == null) {
			if (other.descripcion != null)
				return false;
		} else if (!descripcion.equals(other.descripcion))
			return false;
		if (idEstatusIntegracion != other.idEstatusIntegracion)
			return false;
		return true;
	}

	
}
