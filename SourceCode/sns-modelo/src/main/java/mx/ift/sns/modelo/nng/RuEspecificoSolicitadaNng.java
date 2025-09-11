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
@Table(name = "NNG_RU_ESPECIFICOS_SOLICITUD")
@SequenceGenerator(name = "SEQ_ID_NNG_RU_ESPECIFICO", sequenceName = "SEQ_ID_NNG_RU_ESPECIFICO", allocationSize = 1)
@NamedQuery(name = "RuEspecificoSolicitadaNng.findAll", query = "SELECT n FROM RuEspecificoSolicitadaNng n")
public class RuEspecificoSolicitadaNng implements Serializable, Cloneable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_NNG_RU_ESPECIFICO")
    @Column(name = "ID_NNG_RU_ESPECIFICOS_SOLICITUD", unique = true, nullable = false)
    private BigDecimal id;
    
    /** Año. */
    @Column(name = "FECHA", precision = 4, nullable = false )
    private BigDecimal fecha;
    
    /** Mes. */
    @Column(name = "BIMESTRE", precision = 2, nullable = false )
    private BigDecimal bimestre;

    /** Codigo IDO. */
    @Column(name = "CODIGO_IDO_PR_ASIG", precision = 3)
    private BigDecimal codigoProveedorAsignatario;
    
    /** Codigo IDO Concesionario. */
    @Column(name = "CODIGO_IDO_CONCESIONARIO", precision = 3)
    private BigDecimal codigoIdoConcesionario;
    
    /** Clave de servicio de NNG. */
    @Column(name = "CLAVE_SERVICIO_NNG")
    private BigDecimal claveServicioNng;
    
    /** Nng Especifico. */
    @Column(name = "NNG_ESPECIFICO")
    private BigDecimal nngEspecifico;
    
    /** Nng Especifico. */
    @Column(name = "NOMBRE_USUARIO")
    private String nombreUsuario;
    
    /** Relación: Muchas Liberaciones Solicitadas pueden ser de una misma solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL", nullable = false)
    private SolicitudRuEspecificosNng solicitudRuEspecifico;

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

	public void setBimestre(BigDecimal mes) {
		this.bimestre = mes;
	}

	public BigDecimal getCodigoProveedorAsignatario() {
		return codigoProveedorAsignatario;
	}

	public void setCodigoProveedorAsignatario(BigDecimal codigoProveedorAsignatario) {
		this.codigoProveedorAsignatario = codigoProveedorAsignatario;
	}

	public BigDecimal getCodigoIdoConcesionario() {
		return codigoIdoConcesionario;
	}

	public void setCodigoIdoConcesionario(BigDecimal codigoIdoConcesionario) {
		this.codigoIdoConcesionario = codigoIdoConcesionario;
	}

	public BigDecimal getClaveServicioNng() {
		return claveServicioNng;
	}

	public void setClaveServicioNng(BigDecimal claveServicioNng) {
		this.claveServicioNng = claveServicioNng;
	}

	public BigDecimal getNngEspecifico() {
		return nngEspecifico;
	}

	public void setNngEspecifico(BigDecimal nngEspecifico) {
		this.nngEspecifico = nngEspecifico;
	}

	public String getNombreUsuario() {
		return nombreUsuario;
	}

	public void setNombreUsuario(String nombreUsuario) {
		this.nombreUsuario = nombreUsuario;
	}

	public SolicitudRuEspecificosNng getSolicitudRuEspecifico() {
		return solicitudRuEspecifico;
	}

	public void setSolicitudRuEspecifico(SolicitudRuEspecificosNng solicitudRuEspecifico) {
		this.solicitudRuEspecifico = solicitudRuEspecifico;
	}

	@Override
	public String toString() {
		return "RuEspecificoSolicitadaNng [id=" + id + ", fecha=" + fecha + ", bimestre=" + bimestre
				+ ", codigoProveedorAsignatario=" + codigoProveedorAsignatario + ", codigoIdoConcesionario="
				+ codigoIdoConcesionario + ", claveServicioNng=" + claveServicioNng + ", NngEspecifico=" + nngEspecifico
				+ ", nombreUsuario=" + nombreUsuario + ", solicitudRuEspecifico=" + solicitudRuEspecifico + "]";
	}
    
    

}
