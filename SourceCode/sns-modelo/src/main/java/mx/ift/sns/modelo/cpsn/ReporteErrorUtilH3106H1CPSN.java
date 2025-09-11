package mx.ift.sns.modelo.cpsn;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import mx.ift.sns.modelo.ng.ReporteErrorUtilNNID;

@Entity
@IdClass(ReporteErrorUtilNNID.class)
@Table(name = "RU_H3106H01_ERRORES")
@NamedQuery(name = "ReporteErrorUtilH3106H1CPSN.findAll", query = "SELECT re6H1 FROM ReporteErrorUtilH3106H1CPSN re6H1")
public class ReporteErrorUtilH3106H1CPSN implements Serializable, Cloneable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	/** Año. */
	@Column(name = "ANIO")
	private String anio;

	/** Codigo IDA. */
	@Column(name = "IDO")
	private String ido;

	/** Numeracion Final */
	@Column(name = "CPSN")
	private String cpsn;
	
	/** Total de Numero Asignado */
	@Column(name = "EQUIPO")
	private String equipo;
	
	/** Total de Numero Activo */
	@Column(name = "TIPO")
	private String tipo;

	@Id
	@Column(name = "ID_ARCHIVO")
	private BigDecimal idArchivo;
	
	@Id
	@Column(name = "ID_ERROR")
	private BigDecimal idError;

	public String getAnio() {
		return anio;
	}

	public void setAnio(String anio) {
		this.anio = anio;
	}

	public String getIdo() {
		return ido;
	}

	public void setIdo(String ido) {
		this.ido = ido;
	}

	public String getCpsn() {
		return cpsn;
	}

	public void setCpsn(String cpsn) {
		this.cpsn = cpsn;
	}

	public String getEquipo() {
		return equipo;
	}

	public void setEquipo(String equipo) {
		this.equipo = equipo;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public BigDecimal getIdArchivo() {
		return idArchivo;
	}

	public void setIdArchivo(BigDecimal idArchivo) {
		this.idArchivo = idArchivo;
	}

	public BigDecimal getIdError() {
		return idError;
	}

	public void setIdError(BigDecimal idError) {
		this.idError = idError;
	}

	
}
