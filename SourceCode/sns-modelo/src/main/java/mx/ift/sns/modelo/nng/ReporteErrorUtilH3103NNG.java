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
@Table(name = "RU_H3103_ERRORES")
@NamedQuery(name = "ReporteErrorUtilH3103NNG.findAll", query = "SELECT re3 FROM ReporteErrorUtilH3103NNG re3")
public class ReporteErrorUtilH3103NNG implements Serializable, Cloneable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	/** Año. */
	@Column(name = "ANIO")
	private String anio;

	@Column
	private String bimestre;

    @Column(name = "CLAVE_NNG")
    private String claveNNG;

    @Column(name = "NUM_INICIAL")
    private String numInicial;
	
	/** Codigo IDO_IDA. */
	@Column(name = "IDO_IDA")
	private String ida;

	/** Codigo IDA. */
	@Column(name = "IDO")
	private String ido;

	/** Numeracion Final */
	@Column(name = "NUM_FINAL")
	private String NumFinal;
	
	/** Total de Numero Asignado */
	@Column(name = "TOTAL_NUM_ASIG")
	private String totalNumeroAsignado;
	
	/** Total de Numero Activo */
	@Column(name = "TOTAL_NUM_ACTIVA")
	private String totalNumeroActivo;
	
	/** Total de Numero Portada */
	@Column(name = "TOTAL_NUM_PORTADA")
	private String totalNumeroPortada;
	
	/** Total de Numero Provista */
	@Column(name = "TOTAL_NUM_PROVISTA")
	private String totalNumeroProvista;
	
	/** Total de Numero Recuperado */
	@Column(name = "TOTAL_NUM_RECUPERACION")
	private String totalNumeroRecuperacion;
	
	/** Total de Numeereo Utilizado */
	@Column(name = "TOTAL_NUM_UTILIZADA")
	private String totalNumeroUtilizado;
	
	/** Total de Numero No Utilizado */
	@Column(name = "TOTAL_NUM_NOUTILIZADA")
	private String totalNumeroNoUtilizado;

	@Id
	@Column(name = "ID_ARCHIVO")
	private BigDecimal idArchivo;
	
	@Id
	@Column(name = "ID_ERROR")
	private BigDecimal idError;
	
//	@ManyToOne
//    @JoinColumn(name = "ID_ERROR", nullable = false)
//    private CatErrorReporteUtil errorReporteUtil;
	
    /** Relación: Muchos Reportes pueden estar registrada en un archivo. */
//	@ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "ID_ARCHIVO", nullable = false)
//    private ArchivoTramite archivoTramite;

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

	public String getClaveNNG() {
		return claveNNG;
	}

	public void setClaveNNG(String claveNNG) {
		this.claveNNG = claveNNG;
	}

	public String getNumInicial() {
		return numInicial;
	}

	public void setNumInicial(String numInicial) {
		this.numInicial = numInicial;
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

	public String getNumFinal() {
		return NumFinal;
	}

	public void setNumFinal(String numFinal) {
		NumFinal = numFinal;
	}

	public String getTotalNumeroAsignado() {
		return totalNumeroAsignado;
	}

	public void setTotalNumeroAsignado(String totalNumeroAsignado) {
		this.totalNumeroAsignado = totalNumeroAsignado;
	}

	public String getTotalNumeroActivo() {
		return totalNumeroActivo;
	}

	public void setTotalNumeroActivo(String totalNumeroActivo) {
		this.totalNumeroActivo = totalNumeroActivo;
	}

	public String getTotalNumeroPortada() {
		return totalNumeroPortada;
	}

	public void setTotalNumeroPortada(String totalNumeroPortada) {
		this.totalNumeroPortada = totalNumeroPortada;
	}

	public String getTotalNumeroProvista() {
		return totalNumeroProvista;
	}

	public void setTotalNumeroProvista(String totalNumeroProvista) {
		this.totalNumeroProvista = totalNumeroProvista;
	}

	public String getTotalNumeroRecuperacion() {
		return totalNumeroRecuperacion;
	}

	public void setTotalNumeroRecuperacion(String totalNumeroRecuperacion) {
		this.totalNumeroRecuperacion = totalNumeroRecuperacion;
	}

	public String getTotalNumeroUtilizado() {
		return totalNumeroUtilizado;
	}

	public void setTotalNumeroUtilizado(String totalNumeroUtilizado) {
		this.totalNumeroUtilizado = totalNumeroUtilizado;
	}

	public String getTotalNumeroNoUtilizado() {
		return totalNumeroNoUtilizado;
	}

	public void setTotalNumeroNoUtilizado(String totalNumeroNoUtilizado) {
		this.totalNumeroNoUtilizado = totalNumeroNoUtilizado;
	}

	public BigDecimal getIdError() {
		return idError;
	}

	public void setIdError(BigDecimal idError) {
		this.idError = idError;
	}

	public BigDecimal getIdArchivo() {
		return idArchivo;
	}

	public void setIdArchivo(BigDecimal idArchivo) {
		this.idArchivo = idArchivo;
	}	
	
}
