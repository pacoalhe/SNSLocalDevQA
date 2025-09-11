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

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.pst.Proveedor;

/**
 * Representa la información que tenia el rango serie antes de redistribuir.
 */
@Entity
@Table(name = "NNG_INTEGRACION_CIR_REDISTRIBUIDA_RED_BLO")
@SequenceGenerator(name = "SEQ_NNG_INTEGRACION_CIR_REDISTRIBUIDA_RED_BLO_REDISTRIBUIDA", 
	sequenceName = "SEQ_NNG_INTEGRACION_CIR_REDISTRIBUIDA_RED_BLO_REDISTRIBUIDA", allocationSize = 1)
@NamedQuery(name = "IntegracionCIRRedistribuidosRedBloNg.findAll", query = "SELECT n FROM IntegracionCIRRedistribuidosRedBloNg n")
public class IntegracionCIRRedistribuidosRedBloNg implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = -3345667329093621152L;

	/** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_NNG_INTEGRACION_CIR_REDISTRIBUIDA_RED_BLO_REDISTRIBUIDA")
    @Column(name = "ID_NNG_ICIR_REDISTRIBUIDA", unique = true, nullable = false)
    private BigDecimal id;

    /** Relación: Muchas Numeraciones redistribuidas pueden pertenecer a la misma Redistribución solicitada. */
    @ManyToOne
    @JoinColumn(name = "ID_REDIST", nullable = false)
    private IntegracionCIRSolicitadosRedBloNng redistribucionSolicitada;

    /** Relación: Muchas Numeraciones redistribuidas pueden pertenecer a la misma Solicitud de Redistribución. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL_SOLICITUD", nullable = false)
    private SolicitudIntegracionCIRRedBloNng solicitudRedistribucion;

    /** Relación: Muchas Numeraciones Redistribuidas pueden tener el mismo proveedor concesionario. */
    @ManyToOne
    @JoinColumn(name = "ID_PST_ASIGNATARIO", nullable = true)
    private Proveedor asignatario;

    /** Relación: Muchas Numeraciones Redistribuidas pueden tener el mismo proveedor concesionario. */
    @ManyToOne
    @JoinColumn(name = "ID_PST_CONCESIONARIO", nullable = true)
    private Proveedor concesionarioAnterior;

    /** Relación: Muchos rangos tienen un codigo (IDO o IDA) */
    @ManyToOne
	@JoinColumn(name = "ID_CODIGO_PST_CONCESIONARIO", nullable = true)
    private CatalogoCodigosPst codigoConcesionario;


    /** Constructor. **/
    public IntegracionCIRRedistribuidosRedBloNg() {
    }


	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		IntegracionCIRRedistribuidosRedBloNg other = (IntegracionCIRRedistribuidosRedBloNg) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}


	/**
	 * @return the id
	 */
	public BigDecimal getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(BigDecimal id) {
		this.id = id;
	}

	/**
	 * @return the redistribucionSolicitada
	 */
	public IntegracionCIRSolicitadosRedBloNng getRedistribucionSolicitada() {
		return redistribucionSolicitada;
	}

	/**
	 * @param redistribucionSolicitada the redistribucionSolicitada to set
	 */
	public void setRedistribucionSolicitada(IntegracionCIRSolicitadosRedBloNng redistribucionSolicitada) {
		this.redistribucionSolicitada = redistribucionSolicitada;
	}

	/**
	 * @return the solicitudRedistribucion
	 */
	public SolicitudIntegracionCIRRedBloNng getSolicitudRedistribucion() {
		return solicitudRedistribucion;
	}

	/**
	 * @param solicitudRedistribucion the solicitudRedistribucion to set
	 */
	public void setSolicitudRedistribucion(SolicitudIntegracionCIRRedBloNng solicitudRedistribucion) {
		this.solicitudRedistribucion = solicitudRedistribucion;
	}

	/**
	 * @return the asignatario
	 */
	public Proveedor getAsignatario() {
		return asignatario;
	}

	/**
	 * @param asignatario the asignatario to set
	 */
	public void setAsignatario(Proveedor asignatario) {
		this.asignatario = asignatario;
	}

	/**
	 * @return the concesionarioAnterior
	 */
	public Proveedor getConcesionarioAnterior() {
		return concesionarioAnterior;
	}

	/**
	 * @param concesionarioAnterior the concesionarioAnterior to set
	 */
	public void setConcesionarioAnterior(Proveedor concesionarioAnterior) {
		this.concesionarioAnterior = concesionarioAnterior;
	}


	/**
	 * @return the codigoConcesionario
	 */
	public CatalogoCodigosPst getCodigoConcesionario() {
		return codigoConcesionario;
	}


	/**
	 * @param codigoConcesionario the codigoConcesionario to set
	 */
	public void setCodigoConcesionario(CatalogoCodigosPst codigoConcesionario) {
		this.codigoConcesionario = codigoConcesionario;
	}

}
