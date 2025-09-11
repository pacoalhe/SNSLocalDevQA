package mx.ift.sns.modelo.nng;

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

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;

/**
 * Representa una integración de códigos de identificación de red solicitada.
 * Contiene la información del trámite, información de las asignaciones
 * solicitadas y el estatus del proceso.
 */
@Entity
@Table(name = "NNG_INTEGRACION_CIR_SOLICITADOS")
@SequenceGenerator(name = "SEQ_NNG_INTEGRACION_CIR_SOLICITADOS", sequenceName = "SEQ_NNG_INTEGRACION_CIR_SOLICITADOS", allocationSize = 1)
@NamedQuery(name = "IntegracionCIRSolicitadosNng.findAll", query = "SELECT l FROM IntegracionCIRSolicitadosNng l")
public class IntegracionCIRSolicitadosNng implements Serializable, Cloneable {

	/**
	 * Número Serial para hacer el objeto único en el manejo de memoria
	 */
	private static final long serialVersionUID = -7457209226901075799L;

	/** Identificador. */
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_NNG_INTEGRACION_CIR_SOLICITADOS")
	@Column(name = "ID_NNG_ICIR_SOL", unique = true, nullable = false)
	private BigDecimal id;

	/**
	 * Relación: Muchas Liberaciones Solicitadas pueden ser de una misma solicitud.
	 */
	@ManyToOne
	@JoinColumn(name = "ID_SOL_SOLICITUD", nullable = false)
	private SolicitudIntegracionCIR solicitudIntegracion;

	/**
	 * Relación: tipo de integración, para saber si es de IDO asignatario, IDA
	 * asignatario o IDO concesionario.
	 */
	@ManyToOne
	@JoinColumn(name = "ID_TIPO_INTEGRACION", nullable = false)
	private TipoIntegracionCIR tipoIntegracion;

	/** Referencia a la clave de Servicio asociada a la numeración. */
	@Column(name = "ID_CLAVE_SERVICIO", length = 4, nullable = true)
	private BigDecimal claveServicio;

	/** SNA. */
	@Column(name = "SNA", length = 4, nullable = true)
	private BigDecimal sna;

	/** Numero ininicial. */
	@Column(name = "INICIO_RANGO", length = 4)
	private String inicioRango;

	/** Numero ininicial. */
	@Column(name = "FIN_RANGO", length = 4)
	private String finRango;

	@ManyToOne
	@JoinColumns({
			@JoinColumn(name = "ID_CLAVE_SERVICIO", referencedColumnName = "ID_CLAVE_SERVICIO", nullable = false, insertable = false, updatable = false),
			@JoinColumn(name = "SNA", referencedColumnName = "SNA", nullable = false, insertable = false, updatable = false),
			@JoinColumn(name = "ID_NNG_RANGO_SERIE", referencedColumnName = "ID_NNG_RANGO_SERIE", nullable = false, insertable = true, updatable = true) })
	private RangoSerieNng idRangoSerieNng;

	/** Asignatario. */
	@ManyToOne
	@JoinColumn(name = "ID_PST_ASIGNATARIO")
	private Proveedor asignatario;

	/** Concesionario. */
	@ManyToOne
	@JoinColumn(name = "ID_PST_CONCESIONARIO")
	private Proveedor concesionario;

	/** Relación: Estatus de la integración solicitada. */
	@ManyToOne
	@JoinColumn(name = "ID_ESTATUS_INTEGRACION", nullable = false)
	private EstatusIntegracionNngCIR estatusIntegracion;

	/** Identificador del rango a integrar. */
	@Column(name = "CONSECUTIVO_ASIGNACION", nullable = true)
	private BigDecimal consecutivoAsignacion;

	/** Fecha de asignación del código identificación de red */
	@Temporal(TemporalType.DATE)
	@Column(name = "FECHA_ASIGNACION", nullable = false)
	private Date fechaAsignacion;

	/** Pst al que pertenece el código nuevo. */
	@ManyToOne
	@JoinColumn(name = "ID_PST_ASIGNATARIO_INTEGRACION")
	private Proveedor pstIntegracion;

	@ManyToOne
	@JoinColumn(name = "ID_CODIGO_NUEVO", nullable = true)
	private CatalogoCodigosPst idCodigoNuevo;

	@ManyToOne
	@JoinColumn(name = "ID_TIPO_CODIGO_NUEVO", nullable = true)
	private CatalogoTipoCodigo tipoCodigonUEVO;

	/** Fecha de finalización del periodo de reserva. */
	@Column(name = "FECHA_IMPLEMENTACION", nullable = true)
	@Temporal(TemporalType.DATE)
	private Date fechaImplementacion;

	/** Indicador de tiempo de implementación. */
	@Column(name = "PERIODO")
	private String periodoImplementacion;

	/** Indicador de tipo de periodo de implementación (dias o meses). */
	@Column(name = "TIPO_PERIODO", nullable = true, length = 1)
	private String tipoPeriodoImplementacion;

	@ManyToOne
	@JoinColumn(name = "ID_CODIGO_ANTERIOR", nullable = true)
	private CatalogoCodigosPst idCodigoAnterior;

	@ManyToOne
	@JoinColumn(name = "ID_TIPO_CODIGO_ANTERIOR", nullable = true)
	private CatalogoTipoCodigo tipoCodigoAnterior;

	@Column(name = "OFICIO_SOL_INTEGRACION", nullable = true, length = 55)
	private String oficioIntegracion;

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
	 * @return solicitudIntegracion
	 */
	public SolicitudIntegracionCIR getSolicitudIntegracion() {
		return solicitudIntegracion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param solicitudIntegracion the solicitudIntegracion to set
	 */
	public void setSolicitudIntegracion(SolicitudIntegracionCIR solicitudIntegracion) {
		this.solicitudIntegracion = solicitudIntegracion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tipoIntegracion
	 */
	public TipoIntegracionCIR getTipoIntegracion() {
		return tipoIntegracion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tipoIntegracion the tipoIntegracion to set
	 */
	public void setTipoIntegracion(TipoIntegracionCIR tipoIntegracion) {
		this.tipoIntegracion = tipoIntegracion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return claveServicio
	 */
	public BigDecimal getClaveServicio() {
		return claveServicio;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param claveServicio the claveServicio to set
	 */
	public void setClaveServicio(BigDecimal claveServicio) {
		this.claveServicio = claveServicio;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return sna
	 */
	public BigDecimal getSna() {
		return sna;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param sna the sna to set
	 */
	public void setSna(BigDecimal sna) {
		this.sna = sna;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return inicioRango
	 */
	public String getInicioRango() {
		return inicioRango;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param inicioRango the inicioRango to set
	 */
	public void setInicioRango(String inicioRango) {
		this.inicioRango = inicioRango;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return finRango
	 */
	public String getFinRango() {
		return finRango;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param finRango the finRango to set
	 */
	public void setFinRango(String finRango) {
		this.finRango = finRango;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return idRangoSerieNng
	 */
	public RangoSerieNng getIdRangoSerieNng() {
		return idRangoSerieNng;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param idRangoSerieNng the idRangoSerieNng to set
	 */
	public void setIdRangoSerieNng(RangoSerieNng idRangoSerieNng) {
		this.idRangoSerieNng = idRangoSerieNng;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return asignatario
	 */
	public Proveedor getAsignatario() {
		return asignatario;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param asignatario the asignatario to set
	 */
	public void setAsignatario(Proveedor asignatario) {
		this.asignatario = asignatario;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return concesionario
	 */
	public Proveedor getConcesionario() {
		return concesionario;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param concesionario the concesionario to set
	 */
	public void setConcesionario(Proveedor concesionario) {
		this.concesionario = concesionario;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return estatusIntegracion
	 */
	public EstatusIntegracionNngCIR getEstatusIntegracion() {
		return estatusIntegracion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param estatusIntegracion the estatusIntegracion to set
	 */
	public void setEstatusIntegracion(EstatusIntegracionNngCIR estatusIntegracion) {
		this.estatusIntegracion = estatusIntegracion;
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
	public String getTipoPeriodoImplementacion() {
		return tipoPeriodoImplementacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tipoPeriodoImplementacion the tipoPeriodoImplementacion to set
	 */
	public void setTipoPeriodoImplementacion(String tipoPeriodoImplementacion) {
		this.tipoPeriodoImplementacion = tipoPeriodoImplementacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return oficioIntegracion
	 */
	public String getOficioIntegracion() {
		return oficioIntegracion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param oficioIntegracion the oficioIntegracion to set
	 */
	public void setOficioIntegracion(String oficioIntegracion) {
		this.oficioIntegracion = oficioIntegracion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return idCodigoNuevo
	 */
	public CatalogoCodigosPst getIdCodigoNuevo() {
		return idCodigoNuevo;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param idCodigoNuevo the idCodigoNuevo to set
	 */
	public void setIdCodigoNuevo(CatalogoCodigosPst idCodigoNuevo) {
		this.idCodigoNuevo = idCodigoNuevo;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tipoCodigonUEVO
	 */
	public CatalogoTipoCodigo getTipoCodigonUEVO() {
		return tipoCodigonUEVO;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tipoCodigonUEVO the tipoCodigonUEVO to set
	 */
	public void setTipoCodigonUEVO(CatalogoTipoCodigo tipoCodigonUEVO) {
		this.tipoCodigonUEVO = tipoCodigonUEVO;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return idCodigoAnterior
	 */
	public CatalogoCodigosPst getIdCodigoAnterior() {
		return idCodigoAnterior;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param idCodigoAnterior the idCodigoAnterior to set
	 */
	public void setIdCodigoAnterior(CatalogoCodigosPst idCodigoAnterior) {
		this.idCodigoAnterior = idCodigoAnterior;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tipoCodigoAnterior
	 */
	public CatalogoTipoCodigo getTipoCodigoAnterior() {
		return tipoCodigoAnterior;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tipoCodigoAnterior the tipoCodigoAnterior to set
	 */
	public void setTipoCodigoAnterior(CatalogoTipoCodigo tipoCodigoAnterior) {
		this.tipoCodigoAnterior = tipoCodigoAnterior;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return pstIntegracion
	 */
	public Proveedor getPstIntegracion() {
		return pstIntegracion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param pstIntegracion the pstIntegracion to set
	 */
	public void setPstIntegracion(Proveedor pstIntegracion) {
		this.pstIntegracion = pstIntegracion;
	}

}
