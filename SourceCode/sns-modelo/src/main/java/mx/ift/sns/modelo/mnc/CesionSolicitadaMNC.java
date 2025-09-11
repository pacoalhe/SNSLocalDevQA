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

import mx.ift.sns.modelo.solicitud.EstadoCesionSolicitada;

/**
 * Representa una Cesión de codigo de red movil solicitada (una solicitud puede tener varias de esta o solo una). 
 * Contiene la información asociada a los códigos que se han seleccionado para ceder y el estatus del proceso.
 */
@Entity
@Table(name = "MNC_CESION_SOLICITADA")
@SequenceGenerator(name = "SEQ_MNC_CESION_SOLICITADA", sequenceName = "SEQ_MNC_CESION_SOLICITADA", allocationSize = 1)
@NamedQuery(name = "CesionSolicitadaMNC.findAll", query = "SELECT c FROM CesionSolicitadaMNC c")
public class CesionSolicitadaMNC implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = 317831581553681516L;

	/** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_MNC_CESION_SOLICITADA")
    @Column(name = "ID_MNC_CESION_SOLICITADA")
    private BigDecimal idMNCCesionSolicitada;

    /** Solicitud de Cesión. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL_SOLICITUD")
    private SolicitudCesionMNC solicitudCesion;

    /** Estatus de Cesión Solicitada de MNC. */
    @ManyToOne
    @JoinColumn(name = "ID_ESTATUS_CESION")
    private EstadoCesionSolicitada estatus;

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

    /** Fecha de Implementación de la cesión. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_IMPLEMENTACION")
    private Date fechaImplementacion;

    /** Indicador de tiempo de implementación. */
    @Column(name = "PERIODO_IMPLEMENTACION")
    private String periodoImplementacion;

    /** Constructor, por defecto vacío. */
    public CesionSolicitadaMNC() {
    }

    // GETTERS & SETTERS

	/**
	 * @return the idMNCCesionSolicitada
	 */
	public BigDecimal getIdMNCCesionSolicitada() {
		return idMNCCesionSolicitada;
	}

	/**
	 * @param idMNCCesionSolicitada the idMNCCesionSolicitada to set
	 */
	public void setIdMNCCesionSolicitada(BigDecimal idMNCCesionSolicitada) {
		this.idMNCCesionSolicitada = idMNCCesionSolicitada;
	}

	/**
	 * @return the solicitudCesion
	 */
	public SolicitudCesionMNC getSolicitudCesion() {
		return solicitudCesion;
	}

	/**
	 * @param solicitudCesion the solicitudCesion to set
	 */
	public void setSolicitudCesion(SolicitudCesionMNC solicitudCesion) {
		this.solicitudCesion = solicitudCesion;
	}

	/**
	 * @return the estatus
	 */
	public EstadoCesionSolicitada getEstatus() {
		return estatus;
	}

	/**
	 * @param estatus the estatus to set
	 */
	public void setEstatus(EstadoCesionSolicitada estatus) {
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
	 * @return the fechaImplementacion
	 */
	public Date getFechaImplementacion() {
		return fechaImplementacion;
	}

	/**
	 * @param fechaImplementacion the fechaImplementacion to set
	 */
	public void setFechaImplementacion(Date fechaImplementacion) {
		this.fechaImplementacion = fechaImplementacion;
	}

	/**
	 * @return the periodoImplementacion
	 */
	public String getPeriodoImplementacion() {
		return periodoImplementacion;
	}

	/**
	 * @param periodoImplementacion the periodoImplementacion to set
	 */
	public void setPeriodoImplementacion(String periodoImplementacion) {
		this.periodoImplementacion = periodoImplementacion;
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

}
