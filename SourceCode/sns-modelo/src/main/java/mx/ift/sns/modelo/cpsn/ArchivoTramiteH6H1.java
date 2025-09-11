package mx.ift.sns.modelo.cpsn;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import mx.ift.sns.modelo.ng.CatErrorReporteUtil;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.Solicitud;

@Entity
@Table(name = "RU_ARCHIVOS")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("36")
@NamedQuery(name = "ArchivoTramiteH6H1.findAll", query = "SELECT ar6h1 FROM ArchivoTramiteH6H1 ar6h1")
public class ArchivoTramiteH6H1 extends Solicitud implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	
	@Column(name = "ID_ARCHIVO")
    private BigDecimal idArchivo;

    /** Tipo. */
    @Column
    private String tipo;

    /** Nombre de Archivo. */
    @Column(name = "NOMBRE_ARCHIVO")
    private String nombreArchivo;
    
    /** Fecha Ventanilla. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_VE")
    private Date fechaVentanilla;
    
    /** Folio Ventanilla */
    @Column(name = "FOLIO_VE", unique = true)
    private BigDecimal folioVentanilla;

    /** Año Reporte */
    @Column(name = "ANIO_REPORTE")
    private BigDecimal anioReporte;
    
    /** periodo Reporte */
    @Column(name = "PERIODO_REPORTE")
    private BigDecimal periodoReporte;
    
    /** Relación: Un proveedor puede ser solicitante de muchas solicitudes. */
    // bi-directional many-to-one association to Proveedor
    @ManyToOne
    @JoinColumn(name = "ID_PST", nullable = false)
    private Proveedor proveedorSolicitante;

    @Transient
    private List<ReporteUtilH3106H1CPSN> reporteUtilH3106H1CPSN;

    @Transient
    private List<ReporteErrorUtilH3106H1CPSN> reporteErrorUtilH3106H1CPSN;
    
    @Transient
    private Integer TotalRegAnalisado;
    
    @Transient
    private Integer TotalRegError;
    
    /** Estatus Validacion */
    @Column(name = "ESTATUS_VALIDACION")
    private BigDecimal estatusValidacion;
    
    /** Estatus Entrega */
    @Column(name = "ESTATUS_ENTREGA")
    private BigDecimal estatusEntrega;
    
    /** Fecha de Verificacion. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_VERIFICACION")
    private Date fechaVerificacion;
    
    @Transient
    private List<CatErrorReporteUtil> errorReporte;

	public BigDecimal getIdArchivo() {
		return idArchivo;
	}

	public void setIdArchivo(BigDecimal idArchivo) {
		this.idArchivo = idArchivo;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public String getNombreArchivo() {
		return nombreArchivo;
	}

	public void setNombreArchivo(String nombreArchivo) {
		this.nombreArchivo = nombreArchivo;
	}

	public Date getFechaVentanilla() {
		return fechaVentanilla;
	}

	public void setFechaVentanilla(Date fechaVentanilla) {
		this.fechaVentanilla = fechaVentanilla;
	}

	public BigDecimal getFolioVentanilla() {
		return folioVentanilla;
	}

	public void setFolioVentanilla(BigDecimal folioVentanilla) {
		this.folioVentanilla = folioVentanilla;
	}

	public BigDecimal getAnioReporte() {
		return anioReporte;
	}

	public void setAnioReporte(BigDecimal anioReporte) {
		this.anioReporte = anioReporte;
	}

	public BigDecimal getPeriodoReporte() {
		return periodoReporte;
	}

	public void setPeriodoReporte(BigDecimal periodoReporte) {
		this.periodoReporte = periodoReporte;
	}

	public Proveedor getProveedorSolicitante() {
		return proveedorSolicitante;
	}

	public void setProveedorSolicitante(Proveedor proveedorSolicitante) {
		this.proveedorSolicitante = proveedorSolicitante;
	}

	public List<ReporteUtilH3106H1CPSN> getReporteUtilH3106H1CPSN() {
		return reporteUtilH3106H1CPSN;
	}

	public void setReporteUtilH3106H1CPSN(List<ReporteUtilH3106H1CPSN> reporteUtilH3106H1CPSN) {
		this.reporteUtilH3106H1CPSN = reporteUtilH3106H1CPSN;
	}

	public List<ReporteErrorUtilH3106H1CPSN> getReporteErrorUtilH3106H1CPSN() {
		return reporteErrorUtilH3106H1CPSN;
	}

	public void setReporteErrorUtilH3106H1CPSN(List<ReporteErrorUtilH3106H1CPSN> reporteErrorUtilH3106H1CPSN) {
		this.reporteErrorUtilH3106H1CPSN = reporteErrorUtilH3106H1CPSN;
	}

	public Integer getTotalRegAnalisado() {
		return TotalRegAnalisado;
	}

	public void setTotalRegAnalisado(Integer totalRegAnalisado) {
		TotalRegAnalisado = totalRegAnalisado;
	}

	public Integer getTotalRegError() {
		return TotalRegError;
	}

	public void setTotalRegError(Integer totalRegError) {
		TotalRegError = totalRegError;
	}

	public List<CatErrorReporteUtil> getErrorReporte() {
		return errorReporte;
	}

	public void setErrorReporte(List<CatErrorReporteUtil> errorReporte) {
		this.errorReporte = errorReporte;
	}

	public BigDecimal getEstatusValidacion() {
		return estatusValidacion;
	}

	public void setEstatusValidacion(BigDecimal estatusValidacion) {
		this.estatusValidacion = estatusValidacion;
	}

	public BigDecimal getEstatusEntrega() {
		return estatusEntrega;
	}

	public void setEstatusEntrega(BigDecimal estatusEntrega) {
		this.estatusEntrega = estatusEntrega;
	}

	public Date getFechaVerificacion() {
		return fechaVerificacion;
	}

	public void setFechaVerificacion(Date fechaVerificacion) {
		this.fechaVerificacion = fechaVerificacion;
	}
    
    
}
