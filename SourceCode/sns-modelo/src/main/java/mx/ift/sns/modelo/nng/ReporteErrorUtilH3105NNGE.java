package mx.ift.sns.modelo.nng;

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
@Table(name = "RU_H3105_ERRORES")
@NamedQuery(name = "ReporteErrorUtilH3105NNGE.findAll", query = "SELECT re5 FROM ReporteErrorUtilH3105NNGE re5")
public class ReporteErrorUtilH3105NNGE implements Serializable, Cloneable {

	private static final long serialVersionUID = 1L;
	
	/** Año. */
	@Column(name = "ANIO")
	private String anio;

	@Column
	private String bimestre;

	/** Codigo IDO_IDA. */
	@Column(name = "IDO_IDA")
	private String ida;

	/** Codigo IDA. */
	@Column(name = "IDO")
	private String ido;
	
    @Column(name = "CLAVE_NNG")
    private String claveNNG;

    @Column(name = "NUM_NGE")
    private String numNGE;
    
    @Column(name = "NOMBRE_USUARIO")
    private String usuario;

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

	public String getBimestre() {
		return bimestre;
	}

	public void setBimestre(String bimestre) {
		this.bimestre = bimestre;
	}

	public String getIda() {
		return ida;
	}

	public void setIda(String ida) {
		this.ida = ida;
	}

	public String getIdo() {
		return ido;
	}

	public void setIdo(String ido) {
		this.ido = ido;
	}

	public String getClaveNNG() {
		return claveNNG;
	}

	public void setClaveNNG(String claveNNG) {
		this.claveNNG = claveNNG;
	}

	public String getNumNGE() {
		return numNGE;
	}

	public void setNumNGE(String numNGE) {
		this.numNGE = numNGE;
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

	public BigDecimal getIdError() {
		return idError;
	}

	public void setIdError(BigDecimal idError) {
		this.idError = idError;
	}
	
	

}
