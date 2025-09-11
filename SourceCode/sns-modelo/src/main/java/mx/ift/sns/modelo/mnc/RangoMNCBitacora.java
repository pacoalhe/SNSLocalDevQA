package mx.ift.sns.modelo.mnc;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import mx.ift.sns.modelo.pst.Proveedor;

/**
 * Tabla auxiliar para saber que cantidad de MNSIN se van agregando al MNC cada que se le hace una actualización
 */
@Entity
@Table(name = "RANGO_MNC_BITACORA")
@SequenceGenerator(name = "SEQ_RANGO_MNC_BITACORA", sequenceName = "SEQ_RANGO_MNC_BITACORA", allocationSize = 1)
@NamedQuery(name = "RangoMNCBitacora.findAll", query = "SELECT r FROM RangoMNCBitacora r")
public class RangoMNCBitacora implements Serializable {

	/** Serial UID. */
	private static final long serialVersionUID = 1653957849761431844L;

	/** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_RANGO_MNC_BITACORA")
    @Column(name = "ID_RANGO_MNC_BITACORA")
    private BigDecimal idRangoMNCBitacora;

    /** MNC del rango. */
    @OneToOne
    @JoinColumns({
        @JoinColumn(name = "ID_MNC", referencedColumnName = "ID_MNC", nullable = false),
        @JoinColumn(name = "ID_MCC", referencedColumnName = "ID_MCC", nullable = false),
        @JoinColumn(name = "ID_ESTRUCTURA_MNC", referencedColumnName = "ID_ESTRUCTURA_MNC", nullable = false)
    })
    private MNC mnc;

    /** Indica si se solicito un MNC con sus MSIN completos o no. */
    @Column(name = "MSIN_COMPLETOS", precision = 2)
    private String msinCompletos;

    /** Cantidad de MSIN solicitados. */
    @Column(name = "MSIN_CANTIDAD", precision = 9)
    private String msinCantidad;

    /** Final del rango de numeración. */
    @Column(name = "MSIN_FIN", nullable = false, precision = 9)
    private String msinFin;

    /** Inicio del rango de numeración. */
    @Column(name = "MSIN_INICIO", nullable = false, precision = 9)
    private String msinInicio;

    /** Proovedor asignatario del rango. Peticionario de la solicitud asociada al Rango. */
    @ManyToOne
    @JoinColumn(name = "ID_PST_ASIGNATARIO", nullable = false)
    private Proveedor asignatario;

    /** Fecha de creación del registro. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_CREACION")
    private Date fechaCreacion;


	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idRangoMNCBitacora == null) ? 0 : idRangoMNCBitacora.hashCode());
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
		RangoMNCBitacora other = (RangoMNCBitacora) obj;
		if (idRangoMNCBitacora == null) {
			if (other.idRangoMNCBitacora != null)
				return false;
		} else if (!idRangoMNCBitacora.equals(other.idRangoMNCBitacora))
			return false;
		return true;
	}

	/**
	 * @return the idRangoMNCBitacora
	 */
	public BigDecimal getIdRangoMNCBitacora() {
		return idRangoMNCBitacora;
	}

	/**
	 * @param idRangoMNCBitacora the idRangoMNCBitacora to set
	 */
	public void setIdRangoMNCBitacora(BigDecimal idRangoMNCBitacora) {
		this.idRangoMNCBitacora = idRangoMNCBitacora;
	}

	/**
	 * @return the mnc
	 */
	public MNC getMnc() {
		return mnc;
	}

	/**
	 * @param mnc the mnc to set
	 */
	public void setMnc(MNC mnc) {
		this.mnc = mnc;
	}

	/**
	 * @return the msinCompletos
	 */
	public String getMsinCompletos() {
		return msinCompletos;
	}

	/**
	 * @param msinCompletos the msinCompletos to set
	 */
	public void setMsinCompletos(String msinCompletos) {
		this.msinCompletos = msinCompletos;
	}

	/**
	 * @return the msinCantidad
	 */
	public String getMsinCantidad() {
		return msinCantidad;
	}

	/**
	 * @param msinCantidad the msinCantidad to set
	 */
	public void setMsinCantidad(String msinCantidad) {
		this.msinCantidad = msinCantidad;
	}

	/**
	 * @return the msinFin
	 */
	public String getMsinFin() {
		return msinFin;
	}

	/**
	 * @param msinFin the msinFin to set
	 */
	public void setMsinFin(String msinFin) {
		this.msinFin = msinFin;
	}

	/**
	 * @return the msinInicio
	 */
	public String getMsinInicio() {
		return msinInicio;
	}

	/**
	 * @param msinInicio the msinInicio to set
	 */
	public void setMsinInicio(String msinInicio) {
		this.msinInicio = msinInicio;
	}

	/**
	 * @return the asignatario
	 */
	public Proveedor getAsignatario() {
		return asignatario;
	}

	/**
	 * @param asignatario the asignatario to set
	 */
	public void setAsignatario(Proveedor asignatario) {
		this.asignatario = asignatario;
	}

	/**
	 * @return the fechaCreacion
	 */
	public Date getFechaCreacion() {
		return fechaCreacion;
	}

	/**
	 * @param fechaCreacion the fechaCreacion to set
	 */
	public void setFechaCreacion(Date fechaCreacion) {
		this.fechaCreacion = fechaCreacion;
	}

}
