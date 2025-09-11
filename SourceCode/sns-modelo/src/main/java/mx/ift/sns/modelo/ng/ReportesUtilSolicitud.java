package mx.ift.sns.modelo.ng;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import mx.ift.sns.modelo.ng.SolicitudReportesUtilNg;
import mx.ift.sns.modelo.pst.TipoModalidad;

@Entity
@Table(name = "NG_REPORTES_UTIL_SOLICITUD")
@SequenceGenerator(name = "SEQ_ID_REPORTES_UTIL", sequenceName = "SEQ_ID_REPORTES_UTIL", allocationSize = 1)
@NamedQuery(name = "ReportesUtilSolicitud.findAll", query = "SELECT n FROM ReportesUtilSolicitud n")
public class ReportesUtilSolicitud implements Serializable {
	 /**
     * Serial ID.
     */
    private static final long serialVersionUID = 1L;
    
    
    /**
     * ID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_REPORTES_UTIL")
    @Column(name = "ID_NG_REPORTES_UTIL_SOLICITUD", unique = true, nullable = false)
    private BigDecimal id;
    
    /** Año. */
    @Column(name = "FECHA", precision = 4, nullable = false )
    private BigDecimal fecha;
    
    /** Bimestre. */
    @Column(name = "BIMESTRE", precision = 1, nullable = false)
    private BigDecimal bimestre;

    /** Bimestre. */
    @Column(name = "MES", precision = 2, nullable = false)
    private Integer mes;
    
    /** Codigo IDO. */
    @Column(name = "IDO_PNN", precision = 3)
    private BigDecimal Ido;
    
    /** Codigo IDA. */
    @Column(name = "IDA_PNN", precision = 3)
    private BigDecimal Ida;
    
    /** IDO concesionario. */
    @Column(name = "IDO_CONCESIONARIO", nullable = false)
    private BigDecimal IdoConcesionario;
    
    /** ZONA */
    @Column(name = "ID_REGION")
    private BigDecimal Region;
    
    /** Numeracion Inicial */
    @Column(name = "NUM_INICIAL")
    private String NumInicial;
    
    /** Numeracion Final */
    @Column(name = "NUM_FINAL")
    private String NumFinal;
    
    /** Relación: Muchas Numeraciones Redistribuidas pueden tener el mismo tipo de modalidad de red. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_MODALIDAD", nullable = true)
    private TipoModalidad tipoModalidad;
    
    /** Total de Numeración asignada  */
    @Column(name = "TOTAL_NUM_ASIGNADA")
    private BigDecimal TotalNumeracionAsignada;
    
    /** Total de Numeración Activa Pospago/Prepago  */
    @Column(name = "TOTAL_NUM_ACTIVA")
    private BigDecimal TotalNumeracionActiva;
    
    /** Total de Numeración Inactiva  */
    @Column(name = "TOTAL_NUM_INACTIVA")
    private BigDecimal TotalNumeracionInactiva;
    
    /** Total de Numeración para Uso Interno  */
    @Column(name = "TOTAL_NUM_INTERNO")
    private BigDecimal TotalNumeracionInterno;
    
    /** Total de Numeración Portada a otros PST  */
    @Column(name = "TOTAL_NUM_PORTADA_PST")
    private BigDecimal TotalNumeracionPortadaPST;
    
    /** Total de Numeración Provista a otros PST  */
    @Column(name = "TOTAL_NUM_PROVISTA_PST")
    private BigDecimal TotalNumeracionProvistaPST;
    
    /** Total de Numeración en Periodo de Recuperación  */
    @Column(name = "TOTAL_NUM_RECUPERACION")
    private BigDecimal TotalNumeracionRecuperacion;
    
    /** Total de Numeración para Telefonía Pública  */
    @Column(name = "TOTAL_NUM_TELEFONIA")
    private BigDecimal TotalNumeracionTelefonia;
    
    /** Total de Numeración Utilizada  */
    @Column(name = "TOTAL_NUM_UTILIZADA")
    private BigDecimal TotalNumeracionUtilizada;
    
    /** Total de Numeración no  Utilizada  */
    @Column(name = "TOTAL_NUM_NO_UTILIZADA")
    private BigDecimal TotalNumeracionNoUtilizada;
    
    /** Relación: Muchas Liberaciones Solicitadas pueden ser de una misma solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL", nullable = false)
    private SolicitudReportesUtilNg solicitudReportesUtil;

	public BigDecimal getId() {
		return id;
	}

	public void setId(BigDecimal id) {
		this.id = id;
	}

	public BigDecimal getFecha() {
		return fecha;
	}

	public void setFecha(BigDecimal fecha) {
		this.fecha = fecha;
	}

	public BigDecimal getBimestre() {
		return bimestre;
	}

	public void setBimestre(BigDecimal bimestre) {
		this.bimestre = bimestre;
	}

	public BigDecimal getIdo() {
		return Ido;
	}

	public void setIdo(BigDecimal ido) {
		Ido = ido;
	}

	public BigDecimal getIda() {
		return Ida;
	}

	public void setIda(BigDecimal ida) {
		Ida = ida;
	}

	public BigDecimal getIdoConcesionario() {
		return IdoConcesionario;
	}

	public void setIdoConcesionario(BigDecimal idoConcesionario) {
		IdoConcesionario = idoConcesionario;
	}

	public BigDecimal getRegion() {
		return Region;
	}

	public void setRegion(BigDecimal region) {
		Region = region;
	}

	public String getNumInicial() {
		return NumInicial;
	}

	public void setNumInicial(String numInicial) {
		NumInicial = numInicial;
	}

	public String getNumFinal() {
		return NumFinal;
	}

	public void setNumFinal(String numFinal) {
		NumFinal = numFinal;
	}

	public TipoModalidad getTipoModalidad() {
		return tipoModalidad;
	}

	public void setTipoModalidad(TipoModalidad tipoModalidad) {
		this.tipoModalidad = tipoModalidad;
	}

	public BigDecimal getTotalNumeracionAsignada() {
		return TotalNumeracionAsignada;
	}

	public void setTotalNumeracionAsignada(BigDecimal totalNumeracionAsignada) {
		TotalNumeracionAsignada = totalNumeracionAsignada;
	}

	public BigDecimal getTotalNumeracionActiva() {
		return TotalNumeracionActiva;
	}

	public void setTotalNumeracionActiva(BigDecimal totalNumeracionActiva) {
		TotalNumeracionActiva = totalNumeracionActiva;
	}

	public BigDecimal getTotalNumeracionInactiva() {
		return TotalNumeracionInactiva;
	}

	public void setTotalNumeracionInactiva(BigDecimal totalNumeracionInactiva) {
		TotalNumeracionInactiva = totalNumeracionInactiva;
	}

	public BigDecimal getTotalNumeracionInterno() {
		return TotalNumeracionInterno;
	}

	public void setTotalNumeracionInterno(BigDecimal totalNumeracionInterno) {
		TotalNumeracionInterno = totalNumeracionInterno;
	}

	public BigDecimal getTotalNumeracionPortadaPST() {
		return TotalNumeracionPortadaPST;
	}

	public void setTotalNumeracionPortadaPST(BigDecimal totalNumeracionPortadaPST) {
		TotalNumeracionPortadaPST = totalNumeracionPortadaPST;
	}

	public BigDecimal getTotalNumeracionProvistaPST() {
		return TotalNumeracionProvistaPST;
	}

	public void setTotalNumeracionProvistaPST(BigDecimal totalNumeracionProvistaPST) {
		TotalNumeracionProvistaPST = totalNumeracionProvistaPST;
	}

	public BigDecimal getTotalNumeracionRecuperacion() {
		return TotalNumeracionRecuperacion;
	}

	public void setTotalNumeracionRecuperacion(BigDecimal totalNumeracionRecuperacion) {
		TotalNumeracionRecuperacion = totalNumeracionRecuperacion;
	}

	public BigDecimal getTotalNumeracionTelefonia() {
		return TotalNumeracionTelefonia;
	}

	public void setTotalNumeracionTelefonia(BigDecimal totalNumeracionTelefonia) {
		TotalNumeracionTelefonia = totalNumeracionTelefonia;
	}

	public BigDecimal getTotalNumeracionUtilizada() {
		return TotalNumeracionUtilizada;
	}

	public void setTotalNumeracionUtilizada(BigDecimal totalNumeracionUtilizada) {
		TotalNumeracionUtilizada = totalNumeracionUtilizada;
	}

	public BigDecimal getTotalNumeracionNoUtilizada() {
		return TotalNumeracionNoUtilizada;
	}

	public void setTotalNumeracionNoUtilizada(BigDecimal totalNumeracionNoUtilizada) {
		TotalNumeracionNoUtilizada = totalNumeracionNoUtilizada;
	}

	public SolicitudReportesUtilNg getSolicitudReportesUtil() {
		return solicitudReportesUtil;
	}

	public void setSolicitudReportesUtil(SolicitudReportesUtilNg solicitudReportesUtil) {
		this.solicitudReportesUtil = solicitudReportesUtil;
	}

	/**
	 * @return the mes
	 */
	public Integer getMes() {
		return mes;
	}

	/**
	 * @param mes the mes to set
	 */
	public void setMes(Integer mes) {
		this.mes = mes;
	}

	@Override
	public String toString() {
		return "ReportesUtilSolicitud [id=" + id + ", fecha=" + fecha + ", bimestre=" + bimestre + ", Ido=" + Ido
				+ ", Ida=" + Ida + ", IdoConcesionario=" + IdoConcesionario + ", Region=" + Region + ", NumInicial="
				+ NumInicial + ", NumFinal=" + NumFinal + ", tipoModalidad=" + tipoModalidad
				+ ", TotalNumeracionAsignada=" + TotalNumeracionAsignada + ", TotalNumeracionActiva="
				+ TotalNumeracionActiva + ", TotalNumeracionInactiva=" + TotalNumeracionInactiva
				+ ", TotalNumeracionInterno=" + TotalNumeracionInterno + ", TotalNumeracionPortadaPST="
				+ TotalNumeracionPortadaPST + ", TotalNumeracionProvistaPST=" + TotalNumeracionProvistaPST
				+ ", TotalNumeracionRecuperacion=" + TotalNumeracionRecuperacion + ", TotalNumeracionTelefonia="
				+ TotalNumeracionTelefonia + ", TotalNumeracionUtilizada=" + TotalNumeracionUtilizada
				+ ", TotalNumeracionNoUtilizada=" + TotalNumeracionNoUtilizada + ", solicitudReportesUtil="
				+ solicitudReportesUtil + "]";
	}
	
	
    
    
    
}
