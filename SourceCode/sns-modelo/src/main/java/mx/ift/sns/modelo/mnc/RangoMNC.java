package mx.ift.sns.modelo.mnc;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Version;

import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.Solicitud;

/**
 * Representa un Rango contenido en un código de red móvil y asignado a PST. Contiene información básica del registro del código.
 */
@Entity
@Table(name = "RANGO_MNC")
@NamedQuery(name = "RangoMNC.findAll", query = "SELECT r FROM RangoMNC r")
public class RangoMNC implements Serializable, Cloneable {

	/** Serial UID. */
	private static final long serialVersionUID = -6581928803205374649L;

	/** PK de la tabla. */
    @EmbeddedId
    private RangoMNCPK id;

    /** MNC del rango. */
    @OneToOne
    @JoinColumns({
        @JoinColumn(name = "ID_MNC", referencedColumnName = "ID_MNC", nullable = false, insertable = false, updatable = false),
        @JoinColumn(name = "ID_MCC", referencedColumnName = "ID_MCC", nullable = false, insertable = false, updatable = false),
        @JoinColumn(name = "ID_ESTRUCTURA_MNC", referencedColumnName = "ID_ESTRUCTURA_MNC", nullable = false, insertable = false, updatable = false)
    })
    private MNC mnc;

    /** Final del rango de numeración. */
    @Column(name = "MSIN_FIN", nullable = false, precision = 9)
    private String msinFin;

    /** Inicio del rango de numeración. */
    @Column(name = "MSIN_INICIO", nullable = false, precision = 9)
    private String msinInicio;
    
    /** Identificador de la Solicitud. Relación: Muchos rangos pueden pertenecer a la misma solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL_SOLICITUD", nullable = false)
    private Solicitud solicitud;

    /** Proovedor asignatario del rango. Peticionario de la solicitud asociada al Rango. */
    @ManyToOne
    @JoinColumn(name = "ID_PST_ASIGNATARIO", nullable = false)
    private Proveedor asignatario;

    /** Consecutivo del trámite de asignación que asignó al rango de los codigos. */
    @Column(name = "ID_SOL_ASIG", nullable = false)
    private BigDecimal consecutivoAsignacion;

    /** Fecha de asignación del MNC. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_SOL_ASIG", nullable = false)
    private Date fechaAsignacion;

    /** Número de Oficio de Asignación del Rango. */
    @Column(name = "OFICIO_SOL_ASIG", nullable = true, length = 55)
    private String oficioAsignacion;

    /** Fecha de modificación de la asignación. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_MODFICIACION_SOL_ASIG", nullable = true)
    private Date fechaModificacionAsignacion;
    
    /** Relación: Muchos rangos pueden tener el mismo estatus. */
    @ManyToOne
    @JoinColumn(name = "ID_ESTATUS_RANGO_MNC", nullable = false)
    private EstatusRangoMNC estatusRangoMNC;
    
    /** Fecha de fin de reserva de la Numeración. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_FIN_RESERVA")
    private Date fechaFinReserva;

    /** Version JPA. */
    @Version
    private long version;

	/**
	 * @return the id
	 */
	public RangoMNCPK getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(RangoMNCPK id) {
		this.id = id;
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
	 * @return the msinFinal
	 */
	public String getMsinFin() {
		return msinFin;
	}

	/**
	 * @param msinFin the msinFinal to set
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
	 * @return the consecutivoAsignacion
	 */
	public BigDecimal getConsecutivoAsignacion() {
		return consecutivoAsignacion;
	}

	/**
	 * @param consecutivoAsignacion the consecutivoAsignacion to set
	 */
	public void setConsecutivoAsignacion(BigDecimal consecutivoAsignacion) {
		this.consecutivoAsignacion = consecutivoAsignacion;
	}

	/**
	 * @return the fechaAsignacion
	 */
	public Date getFechaAsignacion() {
		return fechaAsignacion;
	}

	/**
	 * @param fechaAsignacion the fechaAsignacion to set
	 */
	public void setFechaAsignacion(Date fechaAsignacion) {
		this.fechaAsignacion = fechaAsignacion;
	}

	/**
	 * @return the oficioAsignacion
	 */
	public String getOficioAsignacion() {
		return oficioAsignacion;
	}

	/**
	 * @param oficioAsignacion the oficioAsignacion to set
	 */
	public void setOficioAsignacion(String oficioAsignacion) {
		this.oficioAsignacion = oficioAsignacion;
	}

	/**
	 * @return the fechaModificacionAsignacion
	 */
	public Date getFechaModificacionAsignacion() {
		return fechaModificacionAsignacion;
	}

	/**
	 * @param fechaModificacionAsignacion the fechaModificacionAsignacion to set
	 */
	public void setFechaModificacionAsignacion(Date fechaModificacionAsignacion) {
		this.fechaModificacionAsignacion = fechaModificacionAsignacion;
	}

	/**
	 * @return the estatusRangoMNC
	 */
	public EstatusRangoMNC getEstatusRangoMNC() {
		return estatusRangoMNC;
	}

	/**
	 * @param estatusRangoMNC the estatusRangoMNC to set
	 */
	public void setEstatusRangoMNC(EstatusRangoMNC estatusRangoMNC) {
		this.estatusRangoMNC = estatusRangoMNC;
	}

	/**
	 * @return the solicitud
	 */
	public Solicitud getSolicitud() {
		return solicitud;
	}
	
	/**
	 * @param solicitud the solicitud to set
	 */
	public void setSolicitud(Solicitud solicitud) {
		this.solicitud = solicitud;
	}

	/**
	 * @return the version
	 */
	public long getVersion() {
		return version;
	}

	/**
	 * @param version the version to set
	 */
	public void setVersion(long version) {
		this.version = version;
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
		RangoMNC other = (RangoMNC) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	/**Metodo que permite obtener el valor
	 * @return  fechaFinReserva
	 */
	public Date getFechaFinReserva() {
		return fechaFinReserva;
	}

	/**Método que permite agregar el valor
	 * @param fechaFinReserva the fechaFinReserva to set
	 */
	public void setFechaFinReserva(Date fechaFinReserva) {
		this.fechaFinReserva = fechaFinReserva;
	}

}
