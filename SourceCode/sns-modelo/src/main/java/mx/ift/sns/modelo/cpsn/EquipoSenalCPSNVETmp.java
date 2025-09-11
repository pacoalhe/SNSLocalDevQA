package mx.ift.sns.modelo.cpsn;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

@Entity
@Table(name = "CPSN_EQUIPOS_VE_TMP")
@Cacheable(false)
@SequenceGenerator(name = "SEQ_CPSN_EQUIPOS_VE_TMP", sequenceName = "SEQ_CPSN_EQUIPOS_VE_TMP", allocationSize = 1)
@NamedQuery(name = "EquipoSenalCPSNVETmp.findAll", query = "SELECT s FROM EquipoSenalCPSNVETmp s")
public class EquipoSenalCPSNVETmp implements Serializable {

	/** Número de serialización */
	private static final long serialVersionUID = -3540505907354833501L;

	/** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_CPSN_EQUIPOS_VE_TMP")
    @Column(name = "ID_CPSN_EQUIPOS_VE_TMP", unique = true, nullable = false)
    private BigDecimal idCPSNEquiposVETmp;

    /** Identificador de la solicitud. */
    @Column(name = "ID_SOL_SOLICITUD", unique = true, nullable = false)
    private BigDecimal idSolicitud;

    /** Nombre del equipo de señalizacion. */
    @Column(name = "NOMBRE", nullable = false, length = 100)
    private String nombre;

    /** Tipo del equipo de señalizacion. */
    @Column(name = "TIPO", nullable = false, length = 100)
    private String tipo;
    
    /** CPS en Decimal. */
    @Column(name = "CPS")
    private Integer cps;


	public EquipoSenalCPSNVETmp() {
	}

	/**
	 * @return the idCPSNEquiposVETmp
	 */
	public BigDecimal getIdCPSNEquiposVETmp() {
		return idCPSNEquiposVETmp;
	}

	/**
	 * @param idCPSNEquiposVETmp the idCPSNEquiposVETmp to set
	 */
	public void setIdCPSNEquiposVETmp(BigDecimal idCPSNEquiposVETmp) {
		this.idCPSNEquiposVETmp = idCPSNEquiposVETmp;
	}

	/**
	 * @return the idSolicitud
	 */
	public BigDecimal getIdSolicitud() {
		return idSolicitud;
	}

	/**
	 * @param idSolicitud the idSolicitud to set
	 */
	public void setIdSolicitud(BigDecimal idSolicitud) {
		this.idSolicitud = idSolicitud;
	}

	/**
	 * @return the nombre
	 */
	public String getNombre() {
		return nombre;
	}

	/**
	 * @param nombre the nombre to set
	 */
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	/**
	 * @return the tipo
	 */
	public String getTipo() {
		return tipo;
	}

	/**
	 * @param tipo the tipo to set
	 */
	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	/**
	 * @return the cps
	 */
	public Integer getCps() {
		return cps;
	}

	/**
	 * @param cps the cps to set
	 */
	public void setCps(Integer cps) {
		this.cps = cps;
	}

}
