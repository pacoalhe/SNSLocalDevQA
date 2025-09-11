package mx.ift.sns.modelo.ng;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import mx.ift.sns.modelo.pst.Proveedor;

@Entity
@Table(name = "RU_H3101")
@NamedQuery(name = "ReporteUtilH3101NN.findAll", query = "SELECT rn1 FROM ReporteUtilH3101NN rn1")
public class ReporteUtilH3101NN implements Serializable, Cloneable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private ReporteUtilH3101NNID id;
	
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
	
	/** Modalidad */
	@Column
	private BigDecimal modalidad;
	
	/** Total de Numero Asignado */
	@Column(name = "TOTAL_NUM_ASIG")
	private BigDecimal totalNumeroAsignado;
	
	/** Total de Numero Activo */
	@Column(name = "TOTAL_NUM_ACTIVA")
	private BigDecimal totalNumeroActivo;
	
	/** Total de Numero Inactiva */
	@Column(name = "TOTAL_NUM_INACTIVA")
	private BigDecimal totalNumeroInactivo;
	
	/** Total de Numero Interno */
	@Column(name = "TOTAL_NUM_INTERNO")
	private BigDecimal totalNumeroInterno;
	
	/** Total de Numero Portada */
	@Column(name = "TOTAL_NUM_PORTADA")
	private BigDecimal totalNumeroPortada;
	
	/** Total de Numero Provista */
	@Column(name = "TOTAL_NUM_PROVISTA")
	private BigDecimal totalNumeroProvista;
	
	/** Total de Numero Recuperado */
	@Column(name = "TOTAL_NUM_RECUPERACION")
	private BigDecimal totalNumeroRecuperacion;
	
	/** Total de Numeero de Telefono */
	@Column(name = "TOTAL_NUM_TELEFONIA")
	private BigDecimal totalNumeroTelefonia;
	
	/** Total de Numeereo Utilizado */
	@Column(name = "TOTAL_NUM_UTILIZADA")
	private BigDecimal totalNumeroUtilizado;
	
	/** Total de Numero No Utilizado */
	@Column(name = "TOTAL_NUM_NOUTILIZADA")
	private BigDecimal totalNumeroNoUtilizado;

	@Column(name = "ID_ARCHIVO")  // <-- este es necesario
	private BigDecimal idArchivo;
	
    /** Relación: Muchos Reportes pueden estar registrada en un archivo. */
//	@ManyToOne
//    @JoinColumn(name = "ID_ARCHIVO", nullable = false)
//    private ArchivoTramite archivoTramite;
    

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

	public BigDecimal getModalidad() {
		return modalidad;
	}

	public void setModalidad(BigDecimal modalidad) {
		this.modalidad = modalidad;
	}

	public BigDecimal getTotalNumeroAsignado() {
		return totalNumeroAsignado;
	}

	public void setTotalNumeroAsignado(BigDecimal totalNumeroAsignado) {
		this.totalNumeroAsignado = totalNumeroAsignado;
	}

	public BigDecimal getTotalNumeroActivo() {
		return totalNumeroActivo;
	}

	public void setTotalNumeroActivo(BigDecimal totalNumeroActivo) {
		this.totalNumeroActivo = totalNumeroActivo;
	}

	public BigDecimal getTotalNumeroInactivo() {
		return totalNumeroInactivo;
	}

	public void setTotalNumeroInactivo(BigDecimal totalNumeroInactivo) {
		this.totalNumeroInactivo = totalNumeroInactivo;
	}

	public BigDecimal getTotalNumeroInterno() {
		return totalNumeroInterno;
	}

	public void setTotalNumeroInterno(BigDecimal totalNumeroInterno) {
		this.totalNumeroInterno = totalNumeroInterno;
	}

	public BigDecimal getTotalNumeroPortada() {
		return totalNumeroPortada;
	}

	public void setTotalNumeroPortada(BigDecimal totalNumeroPortada) {
		this.totalNumeroPortada = totalNumeroPortada;
	}

	public BigDecimal getTotalNumeroProvista() {
		return totalNumeroProvista;
	}

	public void setTotalNumeroProvista(BigDecimal totalNumeroProvista) {
		this.totalNumeroProvista = totalNumeroProvista;
	}

	public BigDecimal getTotalNumeroRecuperacion() {
		return totalNumeroRecuperacion;
	}

	public void setTotalNumeroRecuperacion(BigDecimal totalNumeroRecuperacion) {
		this.totalNumeroRecuperacion = totalNumeroRecuperacion;
	}

	public BigDecimal getTotalNumeroTelefonia() {
		return totalNumeroTelefonia;
	}

	public BigDecimal getIdArchivo() {
		return idArchivo;
	}

	public void setIdArchivo(BigDecimal idArchivo) {
		this.idArchivo = idArchivo;
	}

	public void setTotalNumeroTelefonia(BigDecimal totalNumeroTelefonia) {
		this.totalNumeroTelefonia = totalNumeroTelefonia;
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

	public ReporteUtilH3101NNID getId() {
		return id;
	}

	public void setId(ReporteUtilH3101NNID id) {
		this.id = id;
	}

	public Proveedor getProveedorSolicitante() {
		return proveedorSolicitante;
	}

	public void setProveedorSolicitante(Proveedor proveedorSolicitante) {
		this.proveedorSolicitante = proveedorSolicitante;
	}
	
}
