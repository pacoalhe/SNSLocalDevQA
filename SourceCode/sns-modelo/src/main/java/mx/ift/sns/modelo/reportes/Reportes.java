package mx.ift.sns.modelo.reportes;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "CAT_REPORTES")
@NamedQuery(name = "Reportes.findAll", query = "SELECT s FROM Reportes s")
public class Reportes implements Serializable {

	/** Seralización. */
	private static final long serialVersionUID = -1704971007796978589L;

	/** valores formatos para descargar */
	public static final String FORMATO_CSV = "CSV";
	public static final String FORMATO_ZIP = "ZIP";
	

	/** Clave primaria compuesta. */
    @EmbeddedId
    private ReportesPK id;

    /** Relación: Un grupo puede tener muchos reportes. */
    @ManyToOne
    @JoinColumn(name = "ID_REPORTE_GRUPO", nullable = false, updatable = false, insertable = false)
    private ReportesGrupo grupo;

    /** Descripcion del grupo de reportes */
    @Column(name = "DESCRIPCION", nullable = false)
    private String descripcion;

    /** Nombre que se usara en la descarga de los archivos */
    @Column(name = "NOMBRE_DOCUMENTO_DESCARGA", nullable = false)
    private String nombreDocumentoDescarga;

    /** Indica si es un reporte en CSV o si es ZIP, etc. */
    @Column(name = "FORMATO_REPORTE", nullable = false)
    private String formatoReporte;


    public Reportes() {
	}
    
	/**
	 * @return the id
	 */
	public ReportesPK getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(ReportesPK id) {
		this.id = id;
	}

	/**
	 * @return the grupo
	 */
	public ReportesGrupo getGrupo() {
		return grupo;
	}

	/**
	 * @param grupo the grupo to set
	 */
	public void setGrupo(ReportesGrupo grupo) {
		this.grupo = grupo;
	}

	/**
	 * @return the descripcion
	 */
	public String getDescripcion() {
		return descripcion;
	}

	/**
	 * @param descripcion the descripcion to set
	 */
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	/**
	 * @return the nombreDocumentoDescarga
	 */
	public String getNombreDocumentoDescarga() {
		return nombreDocumentoDescarga;
	}

	/**
	 * @param nombreDocumentoDescarga the nombreDocumentoDescarga to set
	 */
	public void setNombreDocumentoDescarga(String nombreDocumentoDescarga) {
		this.nombreDocumentoDescarga = nombreDocumentoDescarga;
	}

	/**
	 * @return the formatoReporte
	 */
	public String getFormatoReporte() {
		return formatoReporte;
	}

	/**
	 * @param formatoReporte the formatoReporte to set
	 */
	public void setFormatoReporte(String formatoReporte) {
		this.formatoReporte = formatoReporte;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Reportes other = (Reportes) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

}
