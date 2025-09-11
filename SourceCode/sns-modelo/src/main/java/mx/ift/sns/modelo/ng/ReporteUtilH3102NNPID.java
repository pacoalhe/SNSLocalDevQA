package mx.ift.sns.modelo.ng;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class ReporteUtilH3102NNPID implements Serializable{

	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/** Año. */
	@Column(name = "ANIO", nullable = false)
	private BigDecimal anio;

	/** Bimestre. */
	@Column(name = "MES", nullable = false)
	private BigDecimal mes;

    @Column(name = "ZONA", nullable = false)
    private BigDecimal zona;

    @Column(name = "NUM_INICIAL", nullable = false)
    private String numInicial;

    // Constructor vacío
    public ReporteUtilH3102NNPID() {}

    // Constructor con campos
    public ReporteUtilH3102NNPID(BigDecimal anio, BigDecimal mes, BigDecimal zona, String NumInicial) {
        this.anio = anio;
        this.mes = mes;
        this.zona = zona;
        this.numInicial = NumInicial;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReporteUtilH3102NNPID)) return false;
        ReporteUtilH3102NNPID that = (ReporteUtilH3102NNPID) o;
        return Objects.equals(anio, that.anio) &&
               Objects.equals(mes, that.mes) &&
               Objects.equals(zona, that.zona) &&
               Objects.equals(numInicial, that.numInicial);
    }

    @Override
    public int hashCode() {
        return Objects.hash(anio, mes, zona, numInicial);
    }

	public BigDecimal getAnio() {
		return anio;
	}

	public void setAnio(BigDecimal anio) {
		this.anio = anio;
	}

	public BigDecimal getMes() {
		return mes;
	}

	public void setMes(BigDecimal mes) {
		this.mes = mes;
	}

	public BigDecimal getZona() {
		return zona;
	}

	public void setZona(BigDecimal zona) {
		this.zona = zona;
	}

	public String getNumInicial() {
		return numInicial;
	}

	public void setNumInicial(String numInicial) {
		this.numInicial = numInicial;
	}
    
    
}
