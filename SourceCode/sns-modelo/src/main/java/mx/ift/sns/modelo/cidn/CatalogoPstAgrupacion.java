package mx.ift.sns.modelo.cidn;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

import mx.ift.sns.modelo.pst.Proveedor;

/**
 * Representa un grupo de identificadores de PST que pertenecen a un solo PST
 *
 */

@Entity
@Table(name = "CAT_PST_AGRUPACION")
@ReadOnly
@NamedQuery(name = "CatalogoPstAgrupacion.findAll", query = "SELECT a FROM CatalogoPstAgrupacion a")
public class CatalogoPstAgrupacion implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = 7393483460749905957L;

	@Id
	@Column(name = "ID_PST_AGRUPACION", length = 1, insertable = false)
	private int idPstAgrupacion;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ID_PST", nullable = false)
	private Proveedor pst;

	/**Método que permite obtener el valor
	 * @return  idPstAgrupacion
	 */
	public int getIdPstAgrupacion() {
		return idPstAgrupacion;
	}

	/**Método que permite agregar el valor
	 * @param idPstAgrupacion the idPstAgrupacion to set
	 */
	public void setIdPstAgrupacion(int idPstAgrupacion) {
		this.idPstAgrupacion = idPstAgrupacion;
	}

	/**Metodo que permite obtener el valor
	 * @return  pst
	 */
	public Proveedor getPst() {
		return pst;
	}

	/**Método que permite agregar el valor
	 * @param pst the pst to set
	 */
	public void setPst(Proveedor pst) {
		this.pst = pst;
	}
	
	
}
