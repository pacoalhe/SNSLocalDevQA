package mx.ift.sns.modelo.ng;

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
@Table(name = "NG_INTEGRACION_CIR_REDISTRIBUIDA_RED")
@SequenceGenerator(name = "SEQ_NG_INTEGRACION_CIR_REDISTRIBUIDA_RED", sequenceName = "SEQ_NG_INTEGRACION_CIR_REDISTRIBUIDA_RED", allocationSize = 1)
@NamedQuery(name = "IntegracionCIRRedistribuidosREDNg.findAll", query = "SELECT n FROM IntegracionCIRRedistribuidosREDNg n")
public class IntegracionCIRRedistribuidosREDNg implements Serializable {


	/** Serialización. */
	private static final long serialVersionUID = 3459466155338663480L;

	/** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_NG_INTEGRACION_CIR_REDISTRIBUIDA_RED")
    @Column(name = "ID_NG_ICIR_REDISTRIBUIDA", unique = true, nullable = false)
    private BigDecimal id;

    /** Relación: Muchas Numeraciones redistribuidas pueden pertenecer a la misma Redistribución solicitada. */
    @ManyToOne
    @JoinColumn(name = "ID_REDIST", nullable = false)
    private IntegracionCIRSolicitadosREDNg redistribucionSolicitada;

    /** Relación: Muchas Numeraciones redistribuidas pueden pertenecer a la misma Solicitud de Redistribución. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL_SOLICITUD", nullable = false)
    private SolicitudIntegracionCIRRedNn solicitudRedistribucion;

    /** Final del rango de numeración. */
    @Column(name = "FIN_RANGO", nullable = false, length = 4)
    private String finRango;

    /** Inicio del rango de numeración. */
    @Column(name = "INICIO_RANGO", nullable = false, length = 4)
    private String inicioRango;

    /** Relación: Muchas Numeraciones Redistribuidas pueden tener el mismo proveedor concesionario. */
    @ManyToOne
    @JoinColumn(name = "ID_PST_ASIGNATARIO", nullable = true)
    private Proveedor asignatario;

    /** Relación: Muchos rangos tienen un codigo (IDO o IDA) */
    @ManyToOne
	@JoinColumn(name = "ID_CODIGO_PST", nullable = true)
    private CatalogoCodigosPst codigoSolicitante;

    /** Relación: Muchas Numeraciones Redistribuidas pueden tener el mismo proveedor concesionario. */
    @ManyToOne
    @JoinColumn(name = "ID_PST_CONCESIONARIO", nullable = true)
    private Proveedor concesionario;

    /** Relación: Muchos rangos tienen un codigo (IDO o IDA) */
    @ManyToOne
	@JoinColumn(name = "ID_CODIGO_PST_CONCESIONARIO", nullable = true)
    private CatalogoCodigosPst codigoConcesionario;


    /** Constructor. **/
    public IntegracionCIRRedistribuidosREDNg() {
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
	public IntegracionCIRSolicitadosREDNg getRedistribucionSolicitada() {
		return redistribucionSolicitada;
	}

	/**
	 * @param redistribucionSolicitada the redistribucionSolicitada to set
	 */
	public void setRedistribucionSolicitada(IntegracionCIRSolicitadosREDNg redistribucionSolicitada) {
		this.redistribucionSolicitada = redistribucionSolicitada;
	}

	/**
	 * @return the solicitudRedistribucion
	 */
	public SolicitudIntegracionCIRRedNn getSolicitudRedistribucion() {
		return solicitudRedistribucion;
	}

	/**
	 * @param solicitudRedistribucion the solicitudRedistribucion to set
	 */
	public void setSolicitudRedistribucion(SolicitudIntegracionCIRRedNn solicitudRedistribucion) {
		this.solicitudRedistribucion = solicitudRedistribucion;
	}

	/**
	 * @return the finRango
	 */
	public String getFinRango() {
		return finRango;
	}

	/**
	 * @param finRango the finRango to set
	 */
	public void setFinRango(String finRango) {
		this.finRango = finRango;
	}

	/**
	 * @return the inicioRango
	 */
	public String getInicioRango() {
		return inicioRango;
	}

	/**
	 * @param inicioRango the inicioRango to set
	 */
	public void setInicioRango(String inicioRango) {
		this.inicioRango = inicioRango;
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
	 * @return the concesionario
	 */
	public Proveedor getConcesionario() {
		return concesionario;
	}

	/**
	 * @param concesionario the concesionario to set
	 */
	public void setConcesionario(Proveedor concesionario) {
		this.concesionario = concesionario;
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

	/**
	 * @return the codigoSolicitante
	 */
	public CatalogoCodigosPst getCodigoSolicitante() {
		return codigoSolicitante;
	}

	/**
	 * @param codigoSolicitante the codigoSolicitante to set
	 */
	public void setCodigoSolicitante(CatalogoCodigosPst codigoSolicitante) {
		this.codigoSolicitante = codigoSolicitante;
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
		IntegracionCIRRedistribuidosREDNg other = (IntegracionCIRRedistribuidosREDNg) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "IntegracionCIRRedistribuidosREDNg [id=" + id + ", redistribucionSolicitada=" + redistribucionSolicitada
				+ ", solicitudRedistribucion=" + solicitudRedistribucion + ", finRango=" + finRango + ", inicioRango="
				+ inicioRango + ", asignatario=" + asignatario + "]";
	}

    
}
