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
@Table(name = "RU_H3104")
@NamedQuery(name = "ReporteUtilH3104NNGP.findAll", query = "SELECT rn4 FROM ReporteUtilH3104NNGP rn4")
public class ReporteUtilH3104NNGP implements Serializable, Cloneable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	@EmbeddedId
	private ReporteUtilH3104NNGPID id;
	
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
	@Column(name = "NUM_FINAL")
	private String NumFinal;
	
	/** Total de Numero Provista */
	@Column(name = "TOTAL_NUM_PROVISTA")
	private BigDecimal totalNumeroProvista;
	
	/** Total de Numero Activo */
	@Column(name = "TOTAL_NUM_ACTIVA")
	private BigDecimal totalNumeroActivo;
	
	/** Total de Numero Portada */
	@Column(name = "TOTAL_NUM_PORTADA")
	private BigDecimal totalNumeroPortada;
	
	/** Total de Numero Recuperado */
	@Column(name = "TOTAL_NUM_RECUPERACION")
	private BigDecimal totalNumeroRecuperacion;
	
	/** Total de Numeereo Utilizado */
	@Column(name = "TOTAL_NUM_UTILIZADA")
	private BigDecimal totalNumeroUtilizado;
	
	/** Total de Numero No Utilizado */
	@Column(name = "TOTAL_NUM_NOUTILIZADA")
	private BigDecimal totalNumeroNoUtilizado;

	@Column(name = "ID_ARCHIVO")
	private BigDecimal idArchivo;



	public ReporteUtilH3104NNGPID getId() {
		return id;
	}

	public void setId(ReporteUtilH3104NNGPID id) {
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

	public String getNumFinal() {
		return NumFinal;
	}

	public void setNumFinal(String numFinal) {
		NumFinal = numFinal;
	}

	public BigDecimal getTotalNumeroProvista() {
		return totalNumeroProvista;
	}

	public void setTotalNumeroProvista(BigDecimal totalNumeroProvista) {
		this.totalNumeroProvista = totalNumeroProvista;
	}

	public BigDecimal getTotalNumeroActivo() {
		return totalNumeroActivo;
	}

	public void setTotalNumeroActivo(BigDecimal totalNumeroActivo) {
		this.totalNumeroActivo = totalNumeroActivo;
	}

	public BigDecimal getTotalNumeroPortada() {
		return totalNumeroPortada;
	}

	public void setTotalNumeroPortada(BigDecimal totalNumeroPortada) {
		this.totalNumeroPortada = totalNumeroPortada;
	}

	public BigDecimal getTotalNumeroRecuperacion() {
		return totalNumeroRecuperacion;
	}

	public void setTotalNumeroRecuperacion(BigDecimal totalNumeroRecuperacion) {
		this.totalNumeroRecuperacion = totalNumeroRecuperacion;
	}

	public BigDecimal getTotalNumeroUtilizado() {
		return totalNumeroUtilizado;
	}

	public void setTotalNumeroUtilizado(BigDecimal totalNumeroUtilizado) {
		this.totalNumeroUtilizado = totalNumeroUtilizado;
	}

	public BigDecimal getTotalNumeroNoUtilizado() {
		return totalNumeroNoUtilizado;
	}

	public void setTotalNumeroNoUtilizado(BigDecimal totalNumeroNoUtilizado) {
		this.totalNumeroNoUtilizado = totalNumeroNoUtilizado;
	}

	public BigDecimal getIdArchivo() {
		return idArchivo;
	}

	public void setIdArchivo(BigDecimal idArchivo) {
		this.idArchivo = idArchivo;
	}


}
