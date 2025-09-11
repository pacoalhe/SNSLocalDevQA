package mx.ift.sns.modelo.nng;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class ReporteUtilH3103NNGID implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/** Año. */
	@Column(name = "ANIO", nullable = false)
	private BigDecimal anio;

	/** Bimestre. */
	@Column(name = "BIMESTRE", nullable = false)
	private BigDecimal bimestre;

    @Column(name = "CLAVE_NNG", nullable = false)
    private BigDecimal claveNNG;

    @Column(name = "NUM_INICIAL", nullable = false)
    private String numInicial;

    // Constructor vacío
    public ReporteUtilH3103NNGID() {}

    // Constructor con campos
    public ReporteUtilH3103NNGID(BigDecimal anio, BigDecimal bimestre, BigDecimal claveNNG, String NumInicial) {
        this.anio = anio;
        this.bimestre = bimestre;
        this.claveNNG = claveNNG;
        this.numInicial = NumInicial;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReporteUtilH3103NNGID)) return false;
        ReporteUtilH3103NNGID that = (ReporteUtilH3103NNGID) o;
        return Objects.equals(anio, that.anio) &&
               Objects.equals(bimestre, that.bimestre) &&
               Objects.equals(claveNNG, that.claveNNG) &&
               Objects.equals(numInicial, that.numInicial);
    }

    @Override
    public int hashCode() {
        return Objects.hash(anio, bimestre, claveNNG, numInicial);
    }

	public BigDecimal getAnio() {
		return anio;
	}

	public void setAnio(BigDecimal anio) {
		this.anio = anio;
	}

	public BigDecimal getBimestre() {
		return bimestre;
	}

	public void setBimestre(BigDecimal bimestre) {
		this.bimestre = bimestre;
	}

	public BigDecimal getClaveNNG() {
		return claveNNG;
	}

	public void setClaveNNG(BigDecimal claveNNG) {
		this.claveNNG = claveNNG;
	}

	public String getNumInicial() {
		return numInicial;
	}

	public void setNumInicial(String numInicial) {
		this.numInicial = numInicial;
	}
    
    
}
