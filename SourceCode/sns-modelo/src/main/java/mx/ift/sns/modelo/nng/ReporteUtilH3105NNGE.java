package mx.ift.sns.modelo.nng;
import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import mx.ift.sns.modelo.pst.Proveedor;

@Entity
@Table(name = "RU_H3105")
@NamedQuery(name = "ReporteUtilH3105NNGE.findAll", query = "SELECT rn5 FROM ReporteUtilH3105NNGE rn5")
public class ReporteUtilH3105NNGE implements Serializable, Cloneable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private ReporteUtilH3105NNGEID id;
	
    @ManyToOne
    @JoinColumn(name = "ID_PST", nullable = false)
    private Proveedor proveedorSolicitante;

	/** Codigo IDO_IDA. */
	@Column(name = "IDO_IDA", precision = 3)
	private BigDecimal ida;

	/** Codigo IDA. */
	@Column(name = "IDO", precision = 3)
	private BigDecimal ido;

	/** Numeracion Final */
	@Column(name = "NOMBRE_USUARIO")
	private String usuario;

	@Column(name = "ID_ARCHIVO")
	private BigDecimal idArchivo;

	public ReporteUtilH3105NNGEID getId() {
		return id;
	}

	public void setId(ReporteUtilH3105NNGEID id) {
		this.id = id;
	}

	public Proveedor getProveedorSolicitante() {
		return proveedorSolicitante;
	}

	public void setProveedorSolicitante(Proveedor proveedorSolicitante) {
		this.proveedorSolicitante = proveedorSolicitante;
	}

	public BigDecimal getIda() {
		return ida;
	}

	public void setIda(BigDecimal ida) {
		this.ida = ida;
	}

	public BigDecimal getIdo() {
		return ido;
	}

	public void setIdo(BigDecimal ido) {
		this.ido = ido;
	}

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public BigDecimal getIdArchivo() {
		return idArchivo;
	}

	public void setIdArchivo(BigDecimal idArchivo) {
		this.idArchivo = idArchivo;
	}
	
	
}
