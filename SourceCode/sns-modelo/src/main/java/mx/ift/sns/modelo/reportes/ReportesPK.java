package mx.ift.sns.modelo.reportes;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 * Representa el indentificador de un reporte del SNS
 * @author Silvia Esther Miranda Bravo
 */
@Embeddable
public class ReportesPK implements Serializable {

	/** Seralización. */
	private static final long serialVersionUID = -6842828773396760524L;

	/** Identificador del codigo de red movil. */
    @Column(name = "ID_REPORTE_GRUPO", unique = true, nullable = false)
    private Integer idReporteGrupo;
    
    /** Identificador del codigo de red movil. */
    @Column(name = "ID_REPORTE", unique = true, nullable = false)
    private Integer idReporte;

	/**
	 * @return the idReporteGrupo
	 */
	public Integer getIdReporteGrupo() {
		return idReporteGrupo;
	}

	/**
	 * @param idReporteGrupo the idReporteGrupo to set
	 */
	public void setIdReporteGrupo(Integer idReporteGrupo) {
		this.idReporteGrupo = idReporteGrupo;
	}

	/**
	 * @return the idReporte
	 */
	public Integer getIdReporte() {
		return idReporte;
	}

	/**
	 * @param idReporte the idReporte to set
	 */
	public void setIdReporte(Integer idReporte) {
		this.idReporte = idReporte;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idReporte == null) ? 0 : idReporte.hashCode());
		result = prime * result + ((idReporteGrupo == null) ? 0 : idReporteGrupo.hashCode());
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
		ReportesPK other = (ReportesPK) obj;
		if (idReporte == null) {
			if (other.idReporte != null)
				return false;
		} else if (!idReporte.equals(other.idReporte))
			return false;
		if (idReporteGrupo == null) {
			if (other.idReporteGrupo != null)
				return false;
		} else if (!idReporteGrupo.equals(other.idReporteGrupo))
			return false;
		return true;
	}

	@Override
    public String toString() {
		
		if (idReporte == null || idReporteGrupo == null) {
			return "";
		}
		
		return idReporte.intValue() + "-" +  idReporteGrupo.intValue();
	}
}
