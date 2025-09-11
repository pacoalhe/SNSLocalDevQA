/**
 * 
 */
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
import javax.persistence.Transient;

import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;

/**
 * Representa una Liberación Solicitada de códigos de red móvil. Contiene la
 * información de la MNC seleccionada para liberar y el estatus del proceso.
 * 
 * @author MAVO
 *
 */
@Entity
@Table(name = "MNC_LIBERACION_SOLICITADA")
@SequenceGenerator(name = "SEQ_MNC_LIBERACION_SOLICITADA", sequenceName = "SEQ_MNC_LIBERACION_SOLICITADA", allocationSize = 1)
@NamedQuery(name = "LiberacionSolicitadaMnc.findAll", query = "SELECT l FROM LiberacionSolicitadaMnc l")
public class LiberacionSolicitadaMnc implements Serializable {

	/**
	 * Número Serial para hacer el objeto único en el manejo de memoria
	 */
	private static final long serialVersionUID = -1072773065764857023L;

	/** Identificador. */
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_MNC_LIBERACION_SOLICITADA")
	@Column(name = "ID_MNC_LIBERACION_SOL", unique = true, nullable = false)
	private BigDecimal id;

	/**
	 * Relación: Muchas Liberaciones Solicitadas pueden ser de una misma solicitud.
	 */
	@ManyToOne
	@JoinColumn(name = "ID_SOL_SOLICITUD", nullable = false)
	private SolicitudLiberacionMnc solicitudLiberacionMnc;

	/**
	 * Relación: Muchas Liberaciones Solicitadas pueden tener el mismo Proveedor .
	 */
	@ManyToOne
	@JoinColumn(name = "ID_PST", nullable = false)
	private Proveedor proveedor;

	/** MNC de la solicitud. */
	@ManyToOne
	@JoinColumns({ @JoinColumn(name = "ID_MNC", referencedColumnName = "ID_MNC", nullable = false),
			@JoinColumn(name = "ID_MCC", referencedColumnName = "ID_MCC", nullable = false),
			@JoinColumn(name = "ID_ESTRUCTURA_MNC", referencedColumnName = "ID_ESTRUCTURA_MNC", nullable = false) })
	private MNC mnc;

	/** Inicio del rango de código de red móvil. */
	@Column(name = "MSIN_INICIO", nullable = false, precision = 9)
	private String msinInicio;

	/** Final del rango de código de red móvil. */
	@Column(name = "MSIN_FIN", nullable = false, precision = 9)
	private String msinFinal;

	/** Fecha de liberación del código de red móvil */
	@Temporal(TemporalType.DATE)
	@Column(name = "FECHA_LIBERACION", nullable = false)
	private Date fechaLiberacion;

	/** Fecha de liberación del código de red móvil */
	@Temporal(TemporalType.DATE)
	@Column(name = "FECHA_ASIGNACION", nullable = false)
	private Date fechaAsignacion;

	/** Consecutivo generado al momento de la asignación */
	@Column(name = "CONSECUTIVO_ASIGNACION", nullable = true)
	private BigDecimal consecutivoAsignacion;

	/** Indica si la liberación genera fraccionamiento sobre la numeración. */
	@Column(name = "FRACCIONAMIENTO_MSIN", nullable = true, length = 1)
	private String fraccionamientoMsin;

	/** Número de Oficio de Asignación del Rango seleccionado para Liberar. */
	@Column(name = "NUM_OFICIO_ASIG_MNC", nullable = true, length = 55)
	private String numOficioAsigMnc;

	/** Tiempo de periodo de reserva indicado. */
	@Column(name = "PERIODO_RESERVA", length = 10)
	private String periodoReserva;

	/** Fecha de finalización del periodo de reserva. */
	@Column(name = "FECHA_FIN_RESERVA", nullable = false)
	@Temporal(TemporalType.DATE)
	private Date fechaFinReserva;

	/** Relación: Muchas Liberaciones Solicitadas pueden tener el mismo estado. */
	@ManyToOne
	@JoinColumn(name = "ID_ESTATUS_LIBERACION", nullable = false)
	private EstadoLiberacionSolicitada estatus;
	/** Indicador de tiempo de implementación. */
	@Column(name = "PERIODO_IMPLEMENTACION")
	private String periodoImplementacion;

	/** Indicador de tipo de periodo de implementación (dias o meses). */
	@Column(name = "TIPO_PERIODO_IMPLEMENTACION", nullable = true, length = 1)
	private Character tipoPeriodoImplementacion;

	/** Indicador de tipo de periodo de reserva. */
	@Column(name = "TIPO_PERIODO_RESERVA", nullable = true, length = 1)
	private Character tipoPeriodoReserva;

	/** Fecha de finalización del periodo de reserva. */
	@Column(name = "FECHA_RESERVA", nullable = false)
	@Temporal(TemporalType.DATE)
	private Date fechaReserva;

	/** Fecha de finalización del periodo de reserva. */
	@Column(name = "FECHA_IMPLEMENTACION", nullable = false)
	@Temporal(TemporalType.DATE)
	private Date fechaImplementacion;

	@Transient
	private String msinCompleto;

	/** Constructor, por defecto vacío. */
	public LiberacionSolicitadaMnc() {
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return id
	 */
	public BigDecimal getId() {
		return id;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param id the id to set
	 */
	public void setId(BigDecimal id) {
		this.id = id;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return solicitudLiberacionMnc
	 */
	public SolicitudLiberacionMnc getSolicitudLiberacionMnc() {
		return solicitudLiberacionMnc;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param solicitudLiberacionMnc the solicitudLiberacionMnc to set
	 */
	public void setSolicitudLiberacionMnc(SolicitudLiberacionMnc solicitudLiberacionMnc) {
		this.solicitudLiberacionMnc = solicitudLiberacionMnc;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return proveedor
	 */
	public Proveedor getProveedor() {
		return proveedor;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param proveedor the proveedor to set
	 */
	public void setProveedor(Proveedor proveedor) {
		this.proveedor = proveedor;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return mnc
	 */
	public MNC getMnc() {
		return mnc;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param mnc the mnc to set
	 */
	public void setMnc(MNC mnc) {
		this.mnc = mnc;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return msinInicio
	 */
	public String getMsinInicio() {
		return msinInicio;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param msinInicio the msinInicio to set
	 */
	public void setMsinInicio(String msinInicio) {
		this.msinInicio = msinInicio;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return msinFinal
	 */
	public String getMsinFinal() {
		return msinFinal;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param msinFinal the msinFinal to set
	 */
	public void setMsinFinal(String msinFinal) {
		this.msinFinal = msinFinal;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaLiberacion
	 */
	public Date getFechaLiberacion() {
		return fechaLiberacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaLiberacion the fechaLiberacion to set
	 */
	public void setFechaLiberacion(Date fechaLiberacion) {
		this.fechaLiberacion = fechaLiberacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaAsignacion
	 */
	public Date getFechaAsignacion() {
		return fechaAsignacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaAsignacion the fechaAsignacion to set
	 */
	public void setFechaAsignacion(Date fechaAsignacion) {
		this.fechaAsignacion = fechaAsignacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return consecutivoAsignacion
	 */
	public BigDecimal getConsecutivoAsignacion() {
		return consecutivoAsignacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param consecutivoAsignacion the consecutivoAsignacion to set
	 */
	public void setConsecutivoAsignacion(BigDecimal consecutivoAsignacion) {
		this.consecutivoAsignacion = consecutivoAsignacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fraccionamientoMsin
	 */
	public String getFraccionamientoMsin() {
		return fraccionamientoMsin;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fraccionamientoMsin the fraccionamientoMsin to set
	 */
	public void setFraccionamientoMsin(String fraccionamientoMsin) {
		this.fraccionamientoMsin = fraccionamientoMsin;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return numOficioAsigMnc
	 */
	public String getNumOficioAsigMnc() {
		return numOficioAsigMnc;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numOficioAsigMnc the numOficioAsigMnc to set
	 */
	public void setNumOficioAsigMnc(String numOficioAsigMnc) {
		this.numOficioAsigMnc = numOficioAsigMnc;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return periodoReserva
	 */
	public String getPeriodoReserva() {
		return periodoReserva;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param periodoReserva the periodoReserva to set
	 */
	public void setPeriodoReserva(String periodoReserva) {
		this.periodoReserva = periodoReserva;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaFinReserva
	 */
	public Date getFechaFinReserva() {
		return fechaFinReserva;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaFinReserva the fechaFinReserva to set
	 */
	public void setFechaFinReserva(Date fechaFinReserva) {
		this.fechaFinReserva = fechaFinReserva;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return estatus
	 */
	public EstadoLiberacionSolicitada getEstatus() {
		return estatus;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param estatus the estatus to set
	 */
	public void setEstatus(EstadoLiberacionSolicitada estatus) {
		this.estatus = estatus;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return periodoImplementacion
	 */
	public String getPeriodoImplementacion() {
		return periodoImplementacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param periodoImplementacion the periodoImplementacion to set
	 */
	public void setPeriodoImplementacion(String periodoImplementacion) {
		this.periodoImplementacion = periodoImplementacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tipoPeriodoImplementacion
	 */
	public Character getTipoPeriodoImplementacion() {
		return tipoPeriodoImplementacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tipoPeriodoImplementacion the tipoPeriodoImplementacion to set
	 */
	public void setTipoPeriodoImplementacion(Character tipoPeriodoImplementacion) {
		this.tipoPeriodoImplementacion = tipoPeriodoImplementacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tipoPeriodoReserva
	 */
	public Character getTipoPeriodoReserva() {
		return tipoPeriodoReserva;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tipoPeriodoReserva the tipoPeriodoReserva to set
	 */
	public void setTipoPeriodoReserva(Character tipoPeriodoReserva) {
		this.tipoPeriodoReserva = tipoPeriodoReserva;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaReserva
	 */
	public Date getFechaReserva() {
		return fechaReserva;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaReserva the fechaReserva to set
	 */
	public void setFechaReserva(Date fechaReserva) {
		this.fechaReserva = fechaReserva;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaImplementacion
	 */
	public Date getFechaImplementacion() {
		return fechaImplementacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaImplementacion the fechaImplementacion to set
	 */
	public void setFechaImplementacion(Date fechaImplementacion) {
		this.fechaImplementacion = fechaImplementacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return msinCompleto
	 */
	public String getMsinCompleto() {
		String data = this.msinInicio + "-" + this.msinFinal.toString();
		return data;
	}

}
