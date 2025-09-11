package mx.ift.sns.modelo.ng;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class ReporteUtilH3101NNID implements Serializable{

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

    @Column(name = "ZONA", nullable = false)
    private BigDecimal zona;

    @Column(name = "NUM_INICIAL", nullable = false)
    private String numInicial;

    // Constructor vacío
    public ReporteUtilH3101NNID() {}

    // Constructor con campos
    public ReporteUtilH3101NNID(BigDecimal anio, BigDecimal bimestre, BigDecimal zona, String NumInicial) {
        this.anio = anio;
        this.bimestre = bimestre;
        this.zona = zona;
        this.numInicial = NumInicial;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReporteUtilH3101NNID)) return false;
        ReporteUtilH3101NNID that = (ReporteUtilH3101NNID) o;
        return Objects.equals(anio, that.anio) &&
               Objects.equals(bimestre, that.bimestre) &&
               Objects.equals(zona, that.zona) &&
               Objects.equals(numInicial, that.numInicial);
    }

    @Override
    public int hashCode() {
        return Objects.hash(anio, bimestre, zona, numInicial);
    }

	public BigDecimal getZona() {
		return zona;
	}

	public void setZona(BigDecimal zona) {
		this.zona = zona;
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

	public String getNumInicial() {
		return numInicial;
	}

	public void setNumInicial(String numInicial) {
		this.numInicial = numInicial;
	}   
    
}
