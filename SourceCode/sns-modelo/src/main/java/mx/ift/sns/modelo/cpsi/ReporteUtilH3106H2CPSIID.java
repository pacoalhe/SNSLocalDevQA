package mx.ift.sns.modelo.cpsi;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class ReporteUtilH3106H2CPSIID implements Serializable {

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
	@Column(name = "CPSI")
	private String cpsi;
    
    // Constructor vacío
    public ReporteUtilH3106H2CPSIID() {}

    // Constructor con campos
    public ReporteUtilH3106H2CPSIID(BigDecimal anio, BigDecimal ido, BigDecimal tipo, String cpsi) {
        this.anio = anio;
        this.ido = ido;
        this.tipo = tipo;
        this.cpsi = cpsi;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReporteUtilH3106H2CPSIID)) return false;
        ReporteUtilH3106H2CPSIID that = (ReporteUtilH3106H2CPSIID) o;
        return Objects.equals(anio, that.anio) &&
               Objects.equals(ido, that.ido) &&
               Objects.equals(tipo, that.tipo) &&
               Objects.equals(cpsi, that.cpsi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(anio, ido, tipo, cpsi);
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

	public String getCpsi() {
		return cpsi;
	}

	public void setCpsi(String cpsi) {
		this.cpsi = cpsi;
	}
    
    
	
}
