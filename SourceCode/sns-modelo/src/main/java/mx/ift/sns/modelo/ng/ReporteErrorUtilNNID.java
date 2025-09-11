package mx.ift.sns.modelo.ng;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;
import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

public class ReporteErrorUtilNNID implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private BigDecimal idArchivo;
	
    private BigDecimal idError;

    // Constructor vacío
    public ReporteErrorUtilNNID() {}

    // Constructor con campos
    public ReporteErrorUtilNNID(BigDecimal idArchivo, BigDecimal idError) {
        this.idArchivo = idArchivo;
        this.idError = idError;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReporteErrorUtilNNID)) return false;
        ReporteErrorUtilNNID that = (ReporteErrorUtilNNID) o;
        return Objects.equals(idArchivo, that.idArchivo) &&
               Objects.equals(idError, that.idError);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idArchivo, idError);
    }

	public BigDecimal getIdError() {
		return idError;
	}

	public void setIdError(BigDecimal idError) {
		this.idError = idError;
	}

	public BigDecimal getIdArchivo() {
		return idArchivo;
	}

	public void setIdArchivo(BigDecimal idArchivo) {
		this.idArchivo = idArchivo;
	}
 
}
