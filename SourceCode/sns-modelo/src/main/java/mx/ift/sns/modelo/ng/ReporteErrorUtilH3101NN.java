package mx.ift.sns.modelo.ng;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@IdClass(ReporteErrorUtilNNID.class)
@Table(name = "RU_H3101_ERRORES")
@NamedQuery(name = "ReporteErrorUtilH3101NN.findAll", query = "SELECT re1 FROM ReporteErrorUtilH3101NN re1")
public class ReporteErrorUtilH3101NN implements Serializable, Cloneable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
//    @ManyToOne
//    @JoinColumn(name = "ID_PST", nullable = false)
//    private Proveedor proveedorSolicitante;

	/** Año. */
	@Column(name = "ANIO")
	private String anio;

	/** Bimestre. */
	@Column(name = "BIMESTRE")
	private String bimestre;

    @Column(name = "ZONA")
    private String zona;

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
	
	/** Modalidad */
	@Column
	private String modalidad;
	
	/** Total de Numero Asignado */
	@Column(name = "TOTAL_NUM_ASIG")
	private String totalNumeroAsignado;
	
	/** Total de Numero Activo */
	@Column(name = "TOTAL_NUM_ACTIVA")
	private String totalNumeroActivo;
	
	/** Total de Numero Inactiva */
	@Column(name = "TOTAL_NUM_INACTIVA")
	private String totalNumeroInactivo;
	
	/** Total de Numero Interno */
	@Column(name = "TOTAL_NUM_INTERNO")
	private String totalNumeroInterno;
	
	/** Total de Numero Portada */
	@Column(name = "TOTAL_NUM_PORTADA")
	private String totalNumeroPortada;
	
	/** Total de Numero Provista */
	@Column(name = "TOTAL_NUM_PROVISTA")
	private String totalNumeroProvista;
	
	/** Total de Numero Recuperado */
	@Column(name = "TOTAL_NUM_RECUPERACION")
	private String totalNumeroRecuperacion;
	
	/** Total de Numeero de Telefono */
	@Column(name = "TOTAL_NUM_TELEFONIA")
	private String totalNumeroTelefonia;
	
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
//	@Id
//	@ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "ID_ARCHIVO", nullable = false)
//    private ArchivoTramite archivoTramite;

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

	public String getModalidad() {
		return modalidad;
	}

	public void setModalidad(String modalidad) {
		this.modalidad = modalidad;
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

	public String getTotalNumeroInactivo() {
		return totalNumeroInactivo;
	}

	public void setTotalNumeroInactivo(String totalNumeroInactivo) {
		this.totalNumeroInactivo = totalNumeroInactivo;
	}

	public String getTotalNumeroInterno() {
		return totalNumeroInterno;
	}

	public void setTotalNumeroInterno(String totalNumeroInterno) {
		this.totalNumeroInterno = totalNumeroInterno;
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

	public String getTotalNumeroTelefonia() {
		return totalNumeroTelefonia;
	}

	public void setTotalNumeroTelefonia(String totalNumeroTelefonia) {
		this.totalNumeroTelefonia = totalNumeroTelefonia;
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

	public String getNumFinal() {
		return NumFinal;
	}

	public void setNumFinal(String numFinal) {
		NumFinal = numFinal;
	}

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

	public String getZona() {
		return zona;
	}

	public void setZona(String zona) {
		this.zona = zona;
	}

	public String getNumInicial() {
		return numInicial;
	}

	public void setNumInicial(String numInicial) {
		this.numInicial = numInicial;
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
