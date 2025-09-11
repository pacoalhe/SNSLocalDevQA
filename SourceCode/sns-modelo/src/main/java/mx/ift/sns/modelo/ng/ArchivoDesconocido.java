package mx.ift.sns.modelo.ng;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

@Entity
@Table(name = "RU_DESCONOCIDOS")
@NamedQuery(name = "ArchivoDesconocido.findAll", query = "SELECT ad FROM ArchivoDesconocido ad")
public class ArchivoDesconocido implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_ARCHIVO_DESC")
	@Column(name = "ID")
	private BigDecimal idArchivo;

	/** Nombre de Archivo. */
	@Column(name = "NOMBRE_ARCHIVO")
	private String nombreArchivo;

	@Temporal(TemporalType.DATE)
	@Column(name = "FECHA")
	private Date fecha;

	@ManyToOne
	@JoinColumn(name = "ID_ERROR", nullable = false)
	private CatErrorReporteUtil error;

	public BigDecimal getIdArchivo() {
		return idArchivo;
	}

	public void setIdArchivo(BigDecimal idArchivo) {
		this.idArchivo = idArchivo;
	}

	public String getNombreArchivo() {
		return nombreArchivo;
	}

	public void setNombreArchivo(String nombreArchivo) {
		this.nombreArchivo = nombreArchivo;
	}

	public Date getFecha() {
		return fecha;
	}

	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}

	public CatErrorReporteUtil getError() {
		return error;
	}

	public void setError(CatErrorReporteUtil error) {
		this.error = error;
	}

	
}
