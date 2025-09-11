package mx.ift.sns.modelo.bitacora;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "CAT_MODULO_SNS")
public class CatalogoModulo implements Serializable {

	/** Serial UID. */
	private static final long serialVersionUID = 1L;
    public static final Integer CARGA_MASIVA= 1;
    public static final Integer NUMERACION_NACIONAL= 2;
    public static final Integer NUMERACION_NO_GEOGRAFICA_POR_BLOQUE= 3;
    public static final Integer NUMERACION_NO_GEOGRAFICA_ESPECIFICA= 4;
    public static final Integer CODIGOS_DE_IDENTIFICACION= 5;
    public static final Integer CLAVE_DE_SERVICIO= 6;
    public static final Integer MNC= 7;
    public static final Integer CPSN= 8;
    public static final Integer CPSI= 9;
    public static final Integer CATALOGOS= 10;
    public static final Integer REPORTES = 11;

	/** Id. */
	@Id
	@Column(name = "ID_MODULO", unique = true, nullable = false)
	private Integer idModulo;

	@Column(name = "NOMBRE_MODULO")
	private String nombreModulo;

	public CatalogoModulo() {
		// TODO Auto-generated constructor stub
	}

	public Integer getIdModulo() {
		return idModulo;
	}

	public void setIdModulo(Integer idModulo) {
		this.idModulo = idModulo;
	}

	public String getNombreModulo() {
		return nombreModulo;
	}

	public void setNombreModulo(String nombreModulo) {
		this.nombreModulo = nombreModulo;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idModulo == null) ? 0 : idModulo.hashCode());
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
		CatalogoModulo other = (CatalogoModulo) obj;
		if (idModulo == null) {
			if (other.idModulo != null)
				return false;
		} else if (!idModulo.equals(other.idModulo))
			return false;
		return true;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append(idModulo);
		builder.append(" - ");
		builder.append(nombreModulo);
		return builder.toString();
	}
}
