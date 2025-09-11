package mx.ift.sns.modelo.ng;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.Solicitud;

@Entity
@Table(name = "RU_ARCHIVOS")
@DiscriminatorValue("31")
@NamedQuery(name = "ArchivoTramiteH1.findAll", query = "SELECT ar1 FROM ArchivoTramiteH1 ar1")
public class ArchivoTramiteH1 extends Solicitud implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	/** Identificador. */
//    @Id
//    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_ARCHIVO")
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
    @ManyToOne
    @JoinColumn(name = "ID_PST", nullable = false)
    private Proveedor proveedorSolicitante;
    
    @Transient
    private List<ReporteUtilH3101NN> reporteUtilH3101NN;

    @Transient
    private List<ReporteErrorUtilH3101NN> reporteErrorUtilH3101NN;
    
    @Transient
    private Integer TotalRegAnalisado;
    
    @Transient
    private Integer TotalRegError;
    
    @Transient
    private List<CatErrorReporteUtil> errorReporte;
    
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

    
	public List<CatErrorReporteUtil> getErrorReporte() {
		return errorReporte;
	}

	public void setErrorReporte(List<CatErrorReporteUtil> errorReporte) {
		this.errorReporte = errorReporte;
	}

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

	public Proveedor getProveedorSolicitante() {
		return proveedorSolicitante;
	}

	public void setProveedorSolicitante(Proveedor proveedorSolicitante) {
		this.proveedorSolicitante = proveedorSolicitante;
	}

	public List<ReporteUtilH3101NN> getReporteUtilH3101NN() {
		return reporteUtilH3101NN;
	}

	public void setReporteUtilH3101NN(List<ReporteUtilH3101NN> reporteUtilH3101NN) {
		this.reporteUtilH3101NN = reporteUtilH3101NN;
	}

	public List<ReporteErrorUtilH3101NN> getReporteErrorUtilH3101NN() {
		return reporteErrorUtilH3101NN;
	}

	public void setReporteErrorUtilH3101NN(List<ReporteErrorUtilH3101NN> reporteErrorUtilH3101NN) {
		this.reporteErrorUtilH3101NN = reporteErrorUtilH3101NN;
	}

	public BigDecimal getFolioVentanilla() {
		return folioVentanilla;
	}

	public void setFolioVentanilla(BigDecimal folioVentanilla) {
		this.folioVentanilla = folioVentanilla;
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
    
}
