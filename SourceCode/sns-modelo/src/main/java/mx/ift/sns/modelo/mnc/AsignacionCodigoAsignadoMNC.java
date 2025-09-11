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
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import mx.ift.sns.modelo.solicitud.EstadoAsignacionSolicitada;

/**
 * Representa una asignación de codigo de red movil solicitada (una solicitud puede tener varias de esta o solo una). 
 * Contiene la información asociada al código que se ha seleccionado para asignar y el estatus de el.
 */
@Entity
@Table(name = "MNC_ASIGNACION_CODIGO_ASIGNADO")
@SequenceGenerator(name = "SEQ_MNC_ASIGNACION_CODIGO_ASIGNADO", sequenceName = "SEQ_MNC_ASIGNACION_CODIGO_ASIGNADO", allocationSize = 1)
@NamedQuery(name = "AsignacionCodigoAsignadoMNC.findAll", query = "SELECT c FROM AsignacionCodigoAsignadoMNC c")
public class AsignacionCodigoAsignadoMNC implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = 50350848901987844L;

	/** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_MNC_ASIGNACION_CODIGO_ASIGNADO")
    @Column(name = "ID_MNC_ASIGNACION_CODIGO_ASIGNADO")
    private BigDecimal idMNCAsignacionCodigoAsignado;

    /** Solicitud de Asignación MNC. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL_SOLICITUD")
    private SolicitudAsignacionMNC solicitudAsignacion;

    /** Estatus de Cesión Solicitada de MNC. */
    @ManyToOne
    @JoinColumn(name = "ID_ESTATUS_ASIGNACION")
    private EstadoAsignacionSolicitada estatus;

    /** MNC de la solicitud. */
    @ManyToOne
    @JoinColumns({
        @JoinColumn(name = "ID_MNC", referencedColumnName = "ID_MNC", nullable = false),
        @JoinColumn(name = "ID_MCC", referencedColumnName = "ID_MCC", nullable = false),
        @JoinColumn(name = "ID_ESTRUCTURA_MNC", referencedColumnName = "ID_ESTRUCTURA_MNC", nullable = false)
    })
    private MNC mnc;

    /** Final del rango de numeración. */
    @Column(name = "MSIN_FIN", nullable = false, precision = 9)
    private String msinFin;

    /** Inicio del rango de numeración. */
    @Column(name = "MSIN_INICIO", nullable = false, precision = 9)
    private String msinInicio;

    /** Indica si se solicito un MNC con sus MSIN completos o no. */
    @Column(name = "MSIN_COMPLETOS", precision = 2)
    private String msinCompletos;

    /** Cantidad de MSIN solicitados. */
    @Column(name = "MSIN_CANTIDAD", precision = 9)
    private String msinCantidad;

    /** Fecha de asignacion del mnc en la solicitud. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_ASIGNACION")
    private Date fechaAsignacion;


    /** Constructor, por defecto vacío. */
    public AsignacionCodigoAsignadoMNC() {
    }

    // GETTERS & SETTERS
    
	/**
	 * @return the idMNCAsignacionCodigoAsignado
	 */
	public BigDecimal getIdMNCAsignacionCodigoAsignado() {
		return idMNCAsignacionCodigoAsignado;
	}

	/**
	 * @param idMNCAsignacionCodigoAsignado the idMNCAsignacionCodigoAsignado to set
	 */
	public void setIdMNCAsignacionCodigoAsignado(BigDecimal idMNCAsignacionCodigoAsignado) {
		this.idMNCAsignacionCodigoAsignado = idMNCAsignacionCodigoAsignado;
	}

	/**
	 * @return the solicitudAsignacion
	 */
	public SolicitudAsignacionMNC getSolicitudAsignacion() {
		return solicitudAsignacion;
	}

	/**
	 * @param solicitudAsignacion the solicitudAsignacion to set
	 */
	public void setSolicitudAsignacion(SolicitudAsignacionMNC solicitudAsignacion) {
		this.solicitudAsignacion = solicitudAsignacion;
	}

	/**
	 * @return the estatus
	 */
	public EstadoAsignacionSolicitada getEstatus() {
		return estatus;
	}

	/**
	 * @param estatus the estatus to set
	 */
	public void setEstatus(EstadoAsignacionSolicitada estatus) {
		this.estatus = estatus;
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

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((idMNCAsignacionCodigoAsignado == null) ? 0 : idMNCAsignacionCodigoAsignado.hashCode());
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
		AsignacionCodigoAsignadoMNC other = (AsignacionCodigoAsignadoMNC) obj;
		if (idMNCAsignacionCodigoAsignado == null) {
			if (other.idMNCAsignacionCodigoAsignado != null)
				return false;
		} else if (!idMNCAsignacionCodigoAsignado.equals(other.idMNCAsignacionCodigoAsignado))
			return false;
		return true;
	}

}
