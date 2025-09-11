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
@Table(name = "NNG_PROVISTA_SOLICITUD")
@SequenceGenerator(name = "SEQ_ID_NNG_PROVISTA", sequenceName = "SEQ_ID_NNG_PROVISTA", allocationSize = 1)
@NamedQuery(name = "ProvistaSolicitadaNng.findAll", query = "SELECT n FROM ProvistaSolicitadaNng n")
public class ProvistaSolicitadaNng implements Serializable, Cloneable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;
    
    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_NNG_PROVISTA")
    @Column(name = "ID_NNG_PROVISTA_SOLICITUD", unique = true, nullable = false)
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
    
    /** Clave de servicio no geográfico   */
    @Column(name = "CLAVE_SERVICIO_NNG")
    private BigDecimal claveServicioNng;
   
    
    /** Numeracion Inicial */
    @Column(name = "NUM_INICIAL")
    private String numInicial;
    
    /** Numeracion Final */
    @Column(name = "NUM_FINAL")
    private String numFinal;
    
    /** Total de Numeración Provista a otros PST  */
    @Column(name = "TOTAL_NUM_PROVISTA")
    private BigDecimal totalNumeracionProvistaPST;
    
    /** Total de Numeración Activa Pospago/Prepago  */
    @Column(name = "TOTAL_NUM_ACTIVA")
    private BigDecimal totalNumeracionActiva;    
    
    /** Total de Numeración Activa Pospago/Prepago  */
    @Column(name = "TOTAL_NUM_PORTADA")
    private BigDecimal totalNumeracionPortada;    
    
    /** Total de Numeración en Periodo de Recuperación  */
    @Column(name = "TOTAL_NUM_RECUPERACION")
    private BigDecimal totalNumeracionRecuperacion;
    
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
    private SolicitudProvistaNng solicitudProvista;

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

	public BigDecimal getClaveServicioNng() {
		return claveServicioNng;
	}

	public void setClaveServicioNng(BigDecimal claveServicioNng) {
		this.claveServicioNng = claveServicioNng;
	}

	public SolicitudProvistaNng getSolicitudProvista() {
		return solicitudProvista;
	}

	public void setSolicitudProvista(SolicitudProvistaNng solicitudProvista) {
		this.solicitudProvista = solicitudProvista;
	}

	public String getNumInicial() {
		return numInicial;
	}

	public void setNumInicial(String numInicial) {
		this.numInicial = numInicial;
	}

	public String getNumFinal() {
		return numFinal;
	}

	public void setNumFinal(String numFinal) {
		this.numFinal = numFinal;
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

	public BigDecimal getTotalNumeracionPortada() {
		return totalNumeracionPortada;
	}

	public void setTotalNumeracionPortada(BigDecimal totalNumeracionPortada) {
		this.totalNumeracionPortada = totalNumeracionPortada;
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


    

}
