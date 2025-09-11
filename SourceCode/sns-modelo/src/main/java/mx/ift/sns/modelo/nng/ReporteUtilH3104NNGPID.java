package mx.ift.sns.modelo.nng;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class ReporteUtilH3104NNGPID implements Serializable{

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

    @Column(name = "CLAVE_NNG", nullable = false)
    private BigDecimal claveNNG;

    @Column(name = "NUM_INICIAL", nullable = false)
    private String numInicial;

    // Constructor vacío
    public ReporteUtilH3104NNGPID() {}

    // Constructor con campos
    public ReporteUtilH3104NNGPID(BigDecimal anio, BigDecimal mes, BigDecimal claveNNG, String NumInicial) {
        this.anio = anio;
        this.mes = mes;
        this.claveNNG = claveNNG;
        this.numInicial = NumInicial;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReporteUtilH3104NNGPID)) return false;
        ReporteUtilH3104NNGPID that = (ReporteUtilH3104NNGPID) o;
        return Objects.equals(anio, that.anio) &&
               Objects.equals(mes, that.mes) &&
               Objects.equals(claveNNG, that.claveNNG) &&
               Objects.equals(numInicial, that.numInicial);
    }

    @Override
    public int hashCode() {
        return Objects.hash(anio, mes, claveNNG, numInicial);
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
