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


import mx.ift.sns.modelo.pst.TipoModalidad;

@Entity
@Table(name = "NNG_RU_PROVISTA_SOLICITUD")
@SequenceGenerator(name = "SEQ_ID_NNG_RU_PROVISTA", sequenceName = "SEQ_ID_NNG_RU_PROVISTA", allocationSize = 1)
@NamedQuery(name = "RuProvistaSolicitadaNng.findAll", query = "SELECT n FROM RuProvistaSolicitadaNng n")
public class RuProvistaSolicitadaNng implements Serializable, Cloneable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;
    
    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_NNG_RU_PROVISTA")
    @Column(name = "ID_NNG_RU_PROVISTA_SOLICITUD", unique = true, nullable = false)
    private BigDecimal id;
    
    /** Año. */
    @Column(name = "FECHA", precision = 4, nullable = false )
    private BigDecimal fecha;
    
    /** Mes. */
    @Column(name = "MES", precision = 2, nullable = false )
    private BigDecimal mes;

    /** Codigo IDO. */
    @Column(name = "CODIGO_IDO_PR_PROVISTA", precision = 3)
    private BigDecimal codigoProveedor;
    
    /** ZONA */
    @Column(name = "ID_REGION")
    private BigDecimal region;
    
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
    
    /** Total de Numeración Provista a otros PST  */
    @Column(name = "TOTAL_NUM_PROVISTA")
    private BigDecimal totalNumeracionProvistaPST;
    
    /** Total de Numeración Activa Pospago/Prepago  */
    @Column(name = "TOTAL_NUM_ACTIVA")
    private BigDecimal totalNumeracionActiva;
    
    /** Total de Numeración Inactiva  */
    @Column(name = "TOTAL_NUM_INACTIVA")
    private BigDecimal totalNumeracionInactiva;
    
    /** Total de Numeración para uso interno  */
    @Column(name = "TOTAL_NUM_INTERNO")
    private BigDecimal totalNumeracionUsoInterno;
    
    /** Total de Numeración para uso interno  */
    @Column(name = "TOTAL_NUM_PORTADA")
    private BigDecimal totalNumeracionPortadaPst;
    
    /** Total de Numeración en Periodo de Recuperación  */
    @Column(name = "TOTAL_NUM_RECUPERACION")
    private BigDecimal totalNumeracionRecuperacion;
    
    /** Total de Numeración para Telefonía Pública  */
    @Column(name = "TOTAL_NUM_TELEFONIA")
    private BigDecimal totalNumeracionTelefonia;
    
    /** Total de Numeración Utilizada  */
    @Column(name = "TOTAL_NUM_UTILIZADA")
    private BigDecimal totalNumeracionUtilizada;
    
    /** Total de Numeración no  Utilizada  */
    @Column(name = "TOTAL_NUM_NO_UTILIZADA")
    private BigDecimal totalNumeracionNoUtilizada;
    
    /** Total de Numeración Utilizada  */
    @Column(name = "CODIGO_IDO_CONCESIONARIO")
    private BigDecimal codigoIDOConcesionario;
    
    /** Total de Numeración no  Utilizada  */
    @Column(name = "NOMBRE_CONCESIONARIO")
    private String nombreConcesionario;
    
    /** Relación: Muchas Liberaciones Solicitadas pueden ser de una misma solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL", nullable = false)
    private SolicitudRuProvistaNng solicitudRuProvista;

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

	public BigDecimal getMes() {
		return mes;
	}

	public void setMes(BigDecimal mes) {
		this.mes = mes;
	}

	public BigDecimal getCodigoProveedor() {
		return codigoProveedor;
	}

	public void setCodigoProveedor(BigDecimal codigoProveedor) {
		this.codigoProveedor = codigoProveedor;
	}

	public BigDecimal getRegion() {
		return region;
	}

	public void setRegion(BigDecimal region) {
		this.region = region;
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


	public SolicitudRuProvistaNng getSolicitudReportesRuProvista() {
		return solicitudRuProvista;
	}

	public void setSolicitudReportesRuProvista(SolicitudRuProvistaNng solicitudReportesUtil) {
		this.solicitudRuProvista = solicitudReportesUtil;
	}

	public BigDecimal getTotalNumeracionProvistaPST() {
		return totalNumeracionProvistaPST;
	}

	public void setTotalNumeracionProvistaPST(BigDecimal totalNumeracionProvistaPST) {
		this.totalNumeracionProvistaPST = totalNumeracionProvistaPST;
	}

	public BigDecimal getTotalNumeracionActiva() {
		return totalNumeracionActiva;
	}

	public void setTotalNumeracionActiva(BigDecimal totalNumeracionActiva) {
		this.totalNumeracionActiva = totalNumeracionActiva;
	}

	public BigDecimal getTotalNumeracionInactiva() {
		return totalNumeracionInactiva;
	}

	public void setTotalNumeracionInactiva(BigDecimal totalNumeracionInactiva) {
		this.totalNumeracionInactiva = totalNumeracionInactiva;
	}

	public BigDecimal getTotalNumeracionUsoInterno() {
		return totalNumeracionUsoInterno;
	}

	public void setTotalNumeracionUsoInterno(BigDecimal totalNumeracionUsoInterno) {
		this.totalNumeracionUsoInterno = totalNumeracionUsoInterno;
	}

	public BigDecimal getTotalNumeracionPortadaPst() {
		return totalNumeracionPortadaPst;
	}

	public void setTotalNumeracionPortadaPst(BigDecimal totalNumeracionPortadaPst) {
		this.totalNumeracionPortadaPst = totalNumeracionPortadaPst;
	}

	public BigDecimal getTotalNumeracionRecuperacion() {
		return totalNumeracionRecuperacion;
	}

	public void setTotalNumeracionRecuperacion(BigDecimal totalNumeracionRecuperacion) {
		this.totalNumeracionRecuperacion = totalNumeracionRecuperacion;
	}

	public BigDecimal getTotalNumeracionTelefonia() {
		return totalNumeracionTelefonia;
	}

	public void setTotalNumeracionTelefonia(BigDecimal totalNumeracionTelefonia) {
		this.totalNumeracionTelefonia = totalNumeracionTelefonia;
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

	public BigDecimal getCodigoIDOConcesionario() {
		return codigoIDOConcesionario;
	}

	public void setCodigoIDOConcesionario(BigDecimal codigoIDOConcesionario) {
		this.codigoIDOConcesionario = codigoIDOConcesionario;
	}

	public String getNombreConcesionario() {
		return nombreConcesionario;
	}

	public void setNombreConcesionario(String nombreConcesionario) {
		this.nombreConcesionario = nombreConcesionario;
	}

	public SolicitudRuProvistaNng getSolicitudRuProvista() {
		return solicitudRuProvista;
	}

	public void setSolicitudRuProvista(SolicitudRuProvistaNng solicitudRuProvista) {
		this.solicitudRuProvista = solicitudRuProvista;
	}
    
    

}
