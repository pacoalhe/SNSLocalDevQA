package mx.ift.sns.modelo.cpsn;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class ReporteUtilH3106H1CPSNID implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	/** Año. */
	@Column(name = "ANIO", nullable = false)
	private BigDecimal anio;

	/** Bimestre. */
	@Column(name = "IDO", nullable = false)
	private BigDecimal ido;

    @Column(name = "TIPO", nullable = false)
    private BigDecimal tipo;
    
	/** Codigo CPSN. */
	@Column(name = "CPSN")
	private String cpsn;

    // Constructor vacío
    public ReporteUtilH3106H1CPSNID() {}

    // Constructor con campos
    public ReporteUtilH3106H1CPSNID(BigDecimal anio, BigDecimal ido, BigDecimal tipo, String cpsn) {
        this.anio = anio;
        this.ido = ido;
        this.tipo = tipo;
        this.cpsn = cpsn;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReporteUtilH3106H1CPSNID)) return false;
        ReporteUtilH3106H1CPSNID that = (ReporteUtilH3106H1CPSNID) o;
        return Objects.equals(anio, that.anio) &&
               Objects.equals(ido, that.ido) &&
               Objects.equals(tipo, that.tipo) &&
               Objects.equals(cpsn, that.cpsn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(anio, ido, tipo, cpsn);
    }

	public BigDecimal getAnio() {
		return anio;
	}

	public void setAnio(BigDecimal anio) {
		this.anio = anio;
	}

	public BigDecimal getIdo() {
		return ido;
	}

	public void setIdo(BigDecimal ido) {
		this.ido = ido;
	}

	public BigDecimal getTipo() {
		return tipo;
	}

	public void setTipo(BigDecimal tipo) {
		this.tipo = tipo;
	}

	public String getCpsn() {
		return cpsn;
	}

	public void setCpsn(String cpsn) {
		this.cpsn = cpsn;
	}
    
}
