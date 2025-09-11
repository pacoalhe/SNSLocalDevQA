package mx.ift.sns.modelo.cpsi;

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
@Table(name = "RU_H3106H02")
@NamedQuery(name = "ReporteUtilH3106H2CPSI.findAll", query = "SELECT rn6h2 FROM ReporteUtilH3106H2CPSI rn6h2")
public class ReporteUtilH3106H2CPSI implements Serializable, Cloneable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	@EmbeddedId
	private ReporteUtilH3106H2CPSIID id;
	
	@ManyToOne
    @JoinColumn(name = "ID_PST", nullable = false)
    private Proveedor proveedorSolicitante;
	
	/** Codigo EQUIPO. */
	@Column(name = "EQUIPO")
	private String equipo;

	@Column(name = "ID_ARCHIVO")
	private BigDecimal idArchivo;

	public ReporteUtilH3106H2CPSIID getId() {
		return id;
	}

	public void setId(ReporteUtilH3106H2CPSIID id) {
		this.id = id;
	}

	public Proveedor getProveedorSolicitante() {
		return proveedorSolicitante;
	}

	public void setProveedorSolicitante(Proveedor proveedorSolicitante) {
		this.proveedorSolicitante = proveedorSolicitante;
	}

	public String getEquipo() {
		return equipo;
	}

	public void setEquipo(String equipo) {
		this.equipo = equipo;
	}

	public BigDecimal getIdArchivo() {
		return idArchivo;
	}

	public void setIdArchivo(BigDecimal idArchivo) {
		this.idArchivo = idArchivo;
	}

	
}
