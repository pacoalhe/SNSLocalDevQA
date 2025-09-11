package mx.ift.sns.modelo.cpsn;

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
@Table(name = "CPSN_RU_SOLICITUD")
@SequenceGenerator(name = "SEQ_ID_CPSN_SOLICITUD_RU", sequenceName = "SEQ_ID_CPSN_SOLICITUD_RU", allocationSize = 1)
@NamedQuery(name = "RuSolicitadaCpsn.findAll", query = "SELECT n FROM RuSolicitadaCpsn n")
public class RuSolicitadaCpsn implements Serializable, Cloneable {
	
	/** Serialización. */
    private static final long serialVersionUID = 1L;
    
    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_CPSN_SOLICITUD_RU")
    @Column(name = "ID_CPSN_SOLICITUD_RU", unique = true, nullable = false)
    private BigDecimal id;
    
    /** Año. */
    @Column(name = "FECHA", precision = 4, nullable = false )
    private BigDecimal fecha;
    
    /** IDO. */
    @Column(name = "IDO", precision = 3, nullable = false )
    private BigDecimal Ido;
    
    /** CPSN. */
    @Column(name = "CPSN", precision= 14, nullable = false )
    private String Cpsn;
    
    /** EQUIPO. */
    @Column(name = "EQUIPO", nullable = false )
    private String Equipo;

    /** Tipo de equipo de señalización . */
    @Column(name = "TIPO", nullable = false )
    private BigDecimal Tipo;
    
    /** Relación: Muchas Liberaciones Solicitadas pueden ser de una misma solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL", nullable = false)
    private SolicitudRuCpsn solicitudRuCpsn;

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
		return Ido;
	}

	public void setIdo(BigDecimal ido) {
		Ido = ido;
	}

	public String getCpsn() {
		return Cpsn;
	}

	public void setCpsn(String cpsn) {
		Cpsn = cpsn;
	}

	public String getEquipo() {
		return Equipo;
	}

	public void setEquipo(String equipo) {
		Equipo = equipo;
	}

	public BigDecimal getTipo() {
		return Tipo;
	}

	public void setTipo(BigDecimal tipo) {
		Tipo = tipo;
	}

	public SolicitudRuCpsn getSolicitudRuCpsn() {
		return solicitudRuCpsn;
	}

	public void setSolicitudRuCpsn(SolicitudRuCpsn solicitudRuCpsn) {
		this.solicitudRuCpsn = solicitudRuCpsn;
	}
    
    

}
