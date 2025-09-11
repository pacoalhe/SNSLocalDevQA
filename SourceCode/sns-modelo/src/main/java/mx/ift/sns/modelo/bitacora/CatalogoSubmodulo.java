package mx.ift.sns.modelo.bitacora;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import mx.ift.sns.modelo.solicitud.TipoSolicitud;

@Entity
@Table(name = "CAT_SUBMODULO_SNS")
public class CatalogoSubmodulo implements Serializable {

	/** Serial UID. */
	private static final long serialVersionUID = 1L;
	
    public static final Integer CARGA_SOLICITUDES_TRAMITE = 1;
    public static final Integer CARGA_REPORTES_UTILIZACION = 2;
    public static final Integer ASIGNACION_NN = 3;
    public static final Integer CESION_NN = 4;
    public static final Integer CAMBIO_MODALIDAD_USO = 5;
    public static final Integer DEVOLUCION_NN = 6;
    public static final Integer CAMBIO_IDO_CONCESIONARIO_NN = 7;
    public static final Integer CAMBIO_IDO_ASIGNATARIO_NN = 8;
    public static final Integer CAMBIO_IDA_ASIGNATARIO_NN = 9;
    public static final Integer REPORTE_UTILIZACION_NUMERACION_NACIONAL = 10;
    public static final Integer REPORTE_UTILIZACION_NUMERACION_NACIONAL_PROVISTA = 11;
    public static final Integer ASIGNACION_NNGB = 12;
    public static final Integer CESION_NNGB = 13;
    public static final Integer DEVOLUCION_NNGB = 14;
    public static final Integer CAMBIO_IDO_CONCESIONARIO_NNGB = 15;
    public static final Integer CAMBIO_IDO_ASIGNATARIO_NNGB = 16;
    public static final Integer CAMBIO_IDA_ASIGNATARIO_NNGB = 17;
    public static final Integer REPORTE_UTILIZACION_NUMERACION_NO_GEOGRAFICA_POR_BLOQUE = 18;
    public static final Integer REPORTE_UTILIZACION_NUMERACION_NO_GEOGRAFICA_POR_BLOQUE_PROVISTA = 19;
    public static final Integer ASIGNACION_NNGE = 20;
    public static final Integer CESION_NNGE = 21;
    public static final Integer CANCELACION_NNGE = 22;
    public static final Integer CAMBIO_IDO_CONCESIONARIO_NNGE = 23;
    public static final Integer CAMBIO_IDO_ASIGNATARIO_NNGE = 24;
    public static final Integer CAMBIO_IDA_ASIGNATARIO_NNGE = 25;
    public static final Integer REPORTE_UTILIZACION_NUMERACION_NO_GEOGRAFICA_ESPECÍFICA = 26;
    public static final Integer ASIGNACION_CODIGO_IDENTIFICACION_A_PST = 27;
    public static final Integer DEVOLUCION_CODIGO_IDENTIFICACION_PST = 28;
    public static final Integer CREACION_CLAVES_SERVICIO = 29;
    public static final Integer MODIFICACION_BAJA_CLAVE_SERVICIO = 30;
    public static final Integer ASIGNACION_MNC = 31;
    public static final Integer CESION_MNC = 32;
    public static final Integer DEVOLUCION_MNC = 33;
    public static final Integer ASIGNACION_CPSN = 34;
    public static final Integer CESION_CPSN = 35;
    public static final Integer DEVOLUCION_CPSN = 36;
    public static final Integer REPORTE_UTILIZACION_CPSN = 37;
    public static final Integer ASIGNACION_CPSI = 38;
    public static final Integer CESION_CPSI = 39;
    public static final Integer DEVOLUCION_CPSI = 40;
    public static final Integer REPORTE_UTILIZACION_CPSI = 41;
    public static final Integer EQUIPOS_SENALIZACION_NACIONAL = 42;
    public static final Integer EQUIPOS_SENALIZACION_INTERNACIONAL = 43;
    public static final Integer CODIGOS_CPS_NACIONALES = 44;
    public static final Integer CODIGOS_CPS_INTERNACIONALES = 45;
    public static final Integer SEMAFOROS = 46;
    public static final Integer CALENDARIOS = 47;
    public static final Integer SERIES = 48;
    public static final Integer PST = 49;
    public static final Integer OFICIOS = 50;

	/** Id. */
	@Id
	@Column(name = "ID_SUBMODULO", unique = true, nullable = false)
	private Integer idSubmodulo;
	
	@ManyToOne
	@JoinColumn(name = "ID_MODULO", nullable = false)
	private CatalogoModulo modulo;
	
	@ManyToOne
	@JoinColumn(name = "ID_TIPO_SOLICITUD", nullable = true)
	private TipoSolicitud tipoSolicitud;

	@Column(name = "NOMBRE_SUBMODULO")
	private String nombreSubmodulo;

	public CatalogoSubmodulo() {
		// TODO Auto-generated constructor stub
	}

	public Integer getIdSubmodulo() {
		return idSubmodulo;
	}

	public void setIdSubmodulo(Integer idSubmodulo) {
		this.idSubmodulo = idSubmodulo;
	}
	
	public CatalogoModulo getModulo() {
		return modulo;
	}

	public void setModulo(CatalogoModulo modulo) {
		this.modulo = modulo;
	}

	public TipoSolicitud getTipoSolicitud() {
		return tipoSolicitud;
	}

	public void setTipoSolicitud(TipoSolicitud tipoSolicitud) {
		this.tipoSolicitud = tipoSolicitud;
	}

	public String getNombreSubmodulo() {
		return nombreSubmodulo;
	}

	public void setNombreSubmodulo(String nombreSubmodulo) {
		this.nombreSubmodulo = nombreSubmodulo;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idSubmodulo == null) ? 0 : idSubmodulo.hashCode());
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
		CatalogoSubmodulo other = (CatalogoSubmodulo) obj;
		if (idSubmodulo == null) {
			if (other.idSubmodulo != null)
				return false;
		} else if (!idSubmodulo.equals(other.idSubmodulo))
			return false;
		return true;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append(idSubmodulo);
		builder.append(" - ");
		builder.append(nombreSubmodulo);
		return builder.toString();
	}
}
