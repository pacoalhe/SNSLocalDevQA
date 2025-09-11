package mx.ift.sns.modelo.nng;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class ReporteUtilH3105NNGEID implements Serializable{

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

    @Column(name = "NUM_NGE", nullable = false)
    private BigDecimal numNGE;

    // Constructor vacío
    public ReporteUtilH3105NNGEID() {}

    // Constructor con campos
    public ReporteUtilH3105NNGEID(BigDecimal anio, BigDecimal mes, BigDecimal claveNNG, BigDecimal numNGE) {
        this.anio = anio;
        this.bimestre = bimestre;
        this.claveNNG = claveNNG;
        this.numNGE = numNGE;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReporteUtilH3105NNGEID)) return false;
        ReporteUtilH3105NNGEID that = (ReporteUtilH3105NNGEID) o;
        return Objects.equals(anio, that.anio) &&
               Objects.equals(bimestre, that.bimestre) &&
               Objects.equals(claveNNG, that.claveNNG) &&
               Objects.equals(numNGE, that.numNGE);
    }

    @Override
    public int hashCode() {
        return Objects.hash(anio, bimestre, claveNNG, numNGE);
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

	public BigDecimal getNumNGE() {
		return numNGE;
	}

	public void setNumNGE(BigDecimal numNGE) {
		this.numNGE = numNGE;
	}
	
}
