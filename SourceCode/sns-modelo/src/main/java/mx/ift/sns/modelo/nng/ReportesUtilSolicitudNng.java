package mx.ift.sns.modelo.nng;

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

@Entity
@Table(name = "NNG_REPORTES_UTIL_SOLICITUD")
@SequenceGenerator(name = "SEQ_ID_NNG_REPORTES_UTIL", sequenceName = "SEQ_ID_NNG_REPORTES_UTIL", allocationSize = 1)
@NamedQuery(name = "ReportesUtilSolicitudNng.findAll", query = "SELECT n FROM ReportesUtilSolicitudNng n")
public class ReportesUtilSolicitudNng implements Serializable, Cloneable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_NNG_REPORTES_UTIL")
    @Column(name = "ID_NNG_REPORTES_UTIL_SOLICITUD", unique = true, nullable = false)
    private BigDecimal id;
    
    /** Año. */
    @Column(name = "FECHA", precision = 4, nullable = false )
    private BigDecimal fecha;
    
    /** Bimestre. */
    @Column(name = "BIMESTRE", precision = 1, nullable = false)
    private BigDecimal bimestre;
    
    /** Codigo IDO. */
    @Column(name = "CODIGO_P_AST", precision = 3)
    private BigDecimal codigoProveedorAsignatario;
    
    /**  IDO concesionario. */
    @Column(name = "CODIGO_IDO", precision = 3)
    private BigDecimal codigoConcesionarioRed;
    
    /** Clave de servicio no geográfico **/
    @Column(name = "CLAVE_NGEOGRAFICO")
    private BigDecimal claveNumeroGeografico;
    
    /** Numeracion Inicial */
    @Column(name = "NUM_INICIAL")
    private String NumInicial;
    
    /** Numeracion Final */
    @Column(name = "NUM_FINAL")
    private String NumFinal;
    
    /** Total de Numeración asignada  */
    @Column(name = "TOTAL_NUM_ASIGNADA")
    private BigDecimal totalNumeracionAsignada;
    
    /** Total de Numeración Activa Pospago/Prepago  */
    @Column(name = "TOTAL_NUM_ACTIVA")
    private BigDecimal totalNumeracionActiva;
   
    
    /** Total de Numeración Portada a otros PST  */
    @Column(name = "TOTAL_NUM_PORTADA_PST")
    private BigDecimal totalNumeracionPortadaPST;
    
    /** Total de Numeración Provista a otros PST  */
    @Column(name = "TOTAL_NUM_PROVISTA_PST")
    private BigDecimal totalNumeracionProvistaPST;
    
    /** Total de Numeración en Periodo de Recuperación  */
    @Column(name = "TOTAL_NUM_RECUPERACION")
    private BigDecimal totalNumeracionRecuperacion;
    
    /** Total de Numeración Utilizada  */
    @Column(name = "TOTAL_NUM_UTILIZADA")
    private BigDecimal totalNumeracionUtilizada;
    
    /** Total de Numeración no  Utilizada  */
    @Column(name = "TOTAL_NUM_NO_UTILIZADA")
    private BigDecimal totalNumeracionNoUtilizada;
    
    /** Relación: Muchas Liberaciones Solicitadas pueden ser de una misma solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL", nullable = false)
    private SolicitudReportesUtilNng solicitudReportesUtil;

    /** Constructor vacio */
	public ReportesUtilSolicitudNng() {

	}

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

	public BigDecimal getCodigoProveedorAsignatario() {
		return codigoProveedorAsignatario;
	}

	public void setCodigoProveedorAsignatario(BigDecimal codigoProveedorAsignatario) {
		this.codigoProveedorAsignatario = codigoProveedorAsignatario;
	}

	public BigDecimal getCodigoConcesionarioRed() {
		return codigoConcesionarioRed;
	}

	public void setCodigoConcesionarioRed(BigDecimal codigoConcesionarioRed) {
		this.codigoConcesionarioRed = codigoConcesionarioRed;
	}

	public BigDecimal getClaveNumeroGeografico() {
		return claveNumeroGeografico;
	}

	public void setClaveNumeroGeografico(BigDecimal claveNumeroGeografico) {
		this.claveNumeroGeografico = claveNumeroGeografico;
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

	public SolicitudReportesUtilNng getSolicitudReportesUtil() {
		return solicitudReportesUtil;
	}

	public void setSolicitudReportesUtil(SolicitudReportesUtilNng solicitudReportesUtil) {
		this.solicitudReportesUtil = solicitudReportesUtil;
	}

	public BigDecimal getTotalNumeracionAsignada() {
		return totalNumeracionAsignada;
	}

	public void setTotalNumeracionAsignada(BigDecimal totalNumeracionAsignada) {
		this.totalNumeracionAsignada = totalNumeracionAsignada;
	}

	public BigDecimal getTotalNumeracionActiva() {
		return totalNumeracionActiva;
	}

	public void setTotalNumeracionActiva(BigDecimal totalNumeracionActiva) {
		this.totalNumeracionActiva = totalNumeracionActiva;
	}

	public BigDecimal getTotalNumeracionPortadaPST() {
		return totalNumeracionPortadaPST;
	}

	public void setTotalNumeracionPortadaPST(BigDecimal totalNumeracionPortadaPST) {
		this.totalNumeracionPortadaPST = totalNumeracionPortadaPST;
	}

	public BigDecimal getTotalNumeracionProvistaPST() {
		return totalNumeracionProvistaPST;
	}

	public void setTotalNumeracionProvistaPST(BigDecimal totalNumeracionProvistaPST) {
		this.totalNumeracionProvistaPST = totalNumeracionProvistaPST;
	}

	public BigDecimal getTotalNumeracionRecuperacion() {
		return totalNumeracionRecuperacion;
	}

	public void setTotalNumeracionRecuperacion(BigDecimal totalNumeracionRecuperacion) {
		this.totalNumeracionRecuperacion = totalNumeracionRecuperacion;
	}

	public BigDecimal getTotalNumeracionUtilizada() {
		return totalNumeracionUtilizada;
	}

	public void setTotalNumeracionUtilizada(BigDecimal totalNumeracionUtilizada) {
		this.totalNumeracionUtilizada = totalNumeracionUtilizada;
	}

	public BigDecimal getTotalNumeracionNoUtilizada() {
		return totalNumeracionNoUtilizada;
	}

	public void setTotalNumeracionNoUtilizada(BigDecimal totalNumeracionNoUtilizada) {
		this.totalNumeracionNoUtilizada = totalNumeracionNoUtilizada;
	}
}
