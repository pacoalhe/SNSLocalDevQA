package mx.ift.sns.modelo.cpsi;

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
@Table(name = "CPSI_RU_SOLICITUD")
@SequenceGenerator(name = "SEQ_ID_CPSI_RU_SOLICITUD", sequenceName = "SEQ_ID_CPSI_RU_SOLICITUD", allocationSize = 1)
@NamedQuery(name = "RuSolicitadaCpsi.findAll", query = "SELECT n FROM RuSolicitadaCpsi n")
public class RuSolicitadaCpsi implements Serializable, Cloneable  {
	
	/** Serialización. */
    private static final long serialVersionUID = 1L;
    
    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_CPSI_RU_SOLICITUD")
    @Column(name = "ID_SOL_CPSI_RU_SOLICITUD", unique = true, nullable = false)
    private BigDecimal id;
    
    /** Año. */
    @Column(name = "FECHA", precision = 4, nullable = false )
    private BigDecimal fecha;
    
    /** IDO. */
    @Column(name = "IDO", precision = 3, nullable = false )
    private BigDecimal ido;
    
    /** CPSN. */
    @Column(name = "CPSI", precision= 14, nullable = false )
    private String cpsi;
    
    /** EQUIPO. */
    @Column(name = "EQUIPO", nullable = false )
    private String equipo;

    /** Tipo de equipo de señalización . */
    @Column(name = "TIPO", nullable = false )
    private BigDecimal tipo;
    
    /** Relación:   muchas pueden ser de una misma solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL", nullable = false)
    private SolicitudRuCpsi solicitudRuCpsi;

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

	public BigDecimal getIdo() {
		return ido;
	}

	public void setIdo(BigDecimal ido) {
		this.ido = ido;
	}

	public String getCpsi() {
		return cpsi;
	}

	public void setCpsi(String cpsi) {
		this.cpsi = cpsi;
	}

	public String getEquipo() {
		return equipo;
	}

	public void setEquipo(String equipo) {
		this.equipo = equipo;
	}

	public BigDecimal getTipo() {
		return tipo;
	}

	public void setTipo(BigDecimal tipo) {
		this.tipo = tipo;
	}

	public SolicitudRuCpsi getSolicitudRuCpsi() {
		return solicitudRuCpsi;
	}

	public void setSolicitudRuCpsi(SolicitudRuCpsi solicitudRuCpsi) {
		this.solicitudRuCpsi = solicitudRuCpsi;
	}
    
    
    
}
