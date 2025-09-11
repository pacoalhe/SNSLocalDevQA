package mx.ift.sns.modelo.reportes;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

@Entity
@Table(name = "CAT_REPORTES_GRUPO")
@ReadOnly
@NamedQuery(name = "ReportesGrupo.findAll", query = "SELECT s FROM ReportesGrupo s")
public class ReportesGrupo implements Serializable {

	/** Seralización. */
	private static final long serialVersionUID = -7282385314666766471L;

	/** Identificador. */
    @Id
	@Column(name = "ID_REPORTE_GRUPO", unique = true, nullable = false)
    private Integer idReporteGrupo;

    /** Descripcion del grupo de reportes */
    @Column(name = "DESCRIPCION", nullable = false)
    private String descripcion;

    public ReportesGrupo() {
	}
    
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

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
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
		ReportesGrupo other = (ReportesGrupo) obj;
		if (idReporteGrupo == null) {
			if (other.idReporteGrupo != null)
				return false;
		} else if (!idReporteGrupo.equals(other.idReporteGrupo))
			return false;
		return true;
	}

}
