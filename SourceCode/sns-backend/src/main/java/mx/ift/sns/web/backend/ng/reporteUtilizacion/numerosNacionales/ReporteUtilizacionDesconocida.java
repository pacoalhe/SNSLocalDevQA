package mx.ift.sns.web.backend.ng.reporteUtilizacion.numerosNacionales;

import java.io.Serializable;
import java.math.BigDecimal;

public class ReporteUtilizacionDesconocida implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Identificador. */
    private BigDecimal id;

    /** Nombre del archivo. */
    private String nombreArchivo;
    
    /** Folio */
    private String fecha;

	public BigDecimal getId() {
		return id;
	}

	public void setId(BigDecimal id) {
		this.id = id;
	}

	public String getNombreArchivo() {
		return nombreArchivo;
	}

	public void setNombreArchivo(String nombreArchivo) {
		this.nombreArchivo = nombreArchivo;
	}

	public String getFecha() {
		return fecha;
	}

	public void setFecha(String fecha) {
		this.fecha = fecha;
	}
    
    
}
