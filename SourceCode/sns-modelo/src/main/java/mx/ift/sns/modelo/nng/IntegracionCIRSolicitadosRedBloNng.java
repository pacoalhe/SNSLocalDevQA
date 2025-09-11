package mx.ift.sns.modelo.nng;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoRedistribucionSolicitada;

@Entity
@Table(name = "NNG_INTEGRACION_CIR_SOLICITADOS_RED_BLO")
@SequenceGenerator(name = "SEQ_NNG_INTEGRACION_CIR_SOLICITADOS_RED_BLO", sequenceName = "SEQ_NNG_INTEGRACION_CIR_SOLICITADOS_RED_BLO", allocationSize = 1)
@NamedQuery(name = "IntegracionCIRSolicitadosRedBloNng.findAll", query = "SELECT r FROM IntegracionCIRSolicitadosRedBloNng r")
public class IntegracionCIRSolicitadosRedBloNng implements Serializable, Cloneable {

	/** Serialización. */
	private static final long serialVersionUID = 5376672618856563538L;

	/** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_NNG_INTEGRACION_CIR_SOLICITADOS_RED_BLO")
    @Column(name = "ID_NNG_ICIR_SOL", unique = true, nullable = false)
    private BigDecimal id;

    /** Relación: Muchas Liberaciones Solicitadas pueden ser de una misma solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL_SOLICITUD", nullable = false)
    private SolicitudIntegracionCIRRedBloNng solicitudIntegracionRedBloNng;

    /** Relación: Muchas Redistribuciones Solicitadas pueden tener el mismo Proveedor Concesionario. */
    @ManyToOne
    @JoinColumn(name = "ID_PST_CONCESIONARIO", nullable = true)
    private Proveedor proveedorConcesionario;
    
    /** Relación: Muchos rangos tienen un codigo (IDO o IDA) */
    @ManyToOne
	@JoinColumn(name = "ID_CODIGO_PST_CONCESIONARIO", nullable = true)
    private CatalogoCodigosPst codigoConcesionario;

    /** Relación: Muchas Redistribuciones Solicitadas pueden tener el mismo Proveedor Solicitante. */
    @ManyToOne
    @JoinColumn(name = "ID_PST", nullable = false)
    private Proveedor proveedorSolicitante;

    /** Relación: Muchos rangos tienen un codigo (IDO o IDA) */
    @ManyToOne
	@JoinColumn(name = "ID_CODIGO_PST", nullable = true)
    private CatalogoCodigosPst codigoPst;
    
    /** Identificador de la clave de servicio. */
    @Column(name = "ID_CLAVE_SERVICIO", nullable = false)
    private BigDecimal idClaveServicio;

    /** Identificador de la Serie. */
    @Column(name = "SNA", nullable = false)
    private BigDecimal sna;

    /** Índice de final de la numeración a liberar. */
    @Column(name = "NUM_FINAL", length = 4)
    private String numFinal;

    /** Índice de inicio de la numeración a liberar. */
    @Column(name = "NUM_INICIO", length = 4)
    private String numInicio;
    
    /** Relación: Muchas Redistribuciones Solicitadas pueden tener el mismo estado. */
    @JoinColumn(name = "ID_ESTATUS_REDIST", nullable = false)
    private EstadoRedistribucionSolicitada estatus;

    /** Indica si la cesión genera fraccionamiento sobre la numeración. */
    @Column(name = "FRACCIONAMIENTO_RANGO", nullable = true, length = 1)
    private String fraccionamientoRango;

    /** Cliente. */
    @Column(name = "CLIENTE", length = 4)
    private String cliente;
    
    /** Consecutivo del trámite de asignación que generó la numeración. */
    @Column(name = "CONSECUTIVO_ASIGNACION", nullable = true)
    private BigDecimal consecutivoAsignacion;

    @Column(name = "FECHA_IMPLEMENTACION")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaImplementacion;

    @Column(name = "FECHA_ASIGNACION")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaAsignacion;

    @Column(name = "OFICIO_ASIGNACION", nullable = true, length = 100)
    private String oficioAsignacion;

    /** Relación: Una redistribución solicitada puede tener muchas numeraciones redistribuidas. */
    @OneToMany(mappedBy = "redistribucionSolicitada", fetch = FetchType.EAGER)
    private List<IntegracionCIRRedistribuidosRedBloNg> numeracionesRedistribuidas;


    public IntegracionCIRSolicitadosRedBloNng() {
	}

	/**
	 * @return the id
	 */
	public BigDecimal getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(BigDecimal id) {
		this.id = id;
	}

	/**
	 * @return the proveedorSolicitante
	 */
	public Proveedor getProveedorSolicitante() {
		return proveedorSolicitante;
	}

	/**
	 * @param proveedorSolicitante the proveedorSolicitante to set
	 */
	public void setProveedorSolicitante(Proveedor proveedorSolicitante) {
		this.proveedorSolicitante = proveedorSolicitante;
	}

	/**
	 * @return the sna
	 */
	public BigDecimal getSna() {
		return sna;
	}

	/**
	 * @param sna the sna to set
	 */
	public void setSna(BigDecimal sna) {
		this.sna = sna;
	}

	/**
	 * @return the numInicio
	 */
	public String getNumInicio() {
		return numInicio;
	}

	/**
	 * @param numInicio the numInicio to set
	 */
	public void setNumInicio(String numInicio) {
		this.numInicio = numInicio;
	}

	/**
	 * @return the numFinal
	 */
	public String getNumFinal() {
		return numFinal;
	}

	/**
	 * @param numFinal the numFinal to set
	 */
	public void setNumFinal(String numFinal) {
		this.numFinal = numFinal;
	}

	/**
	 * @return the fraccionamientoRango
	 */
	public String getFraccionamientoRango() {
		return fraccionamientoRango;
	}

	/**
	 * @param fraccionamientoRango the fraccionamientoRango to set
	 */
	public void setFraccionamientoRango(String fraccionamientoRango) {
		this.fraccionamientoRango = fraccionamientoRango;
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
	 * @return the proveedorConcesionario
	 */
	public Proveedor getProveedorConcesionario() {
		return proveedorConcesionario;
	}

	/**
	 * @param proveedorConcesionario the proveedorConcesionario to set
	 */
	public void setProveedorConcesionario(Proveedor proveedorConcesionario) {
		this.proveedorConcesionario = proveedorConcesionario;
	}

	/**
     * Devuelve el inicio de rango como un valor int.
     * @return int Inicio de Rango
     * @throws Exception si no se puede parsear el número.
     */
    public int getNumInicioAsInt() throws Exception {
        return (Integer.valueOf(numInicio).intValue());
    }

    /**
     * Devuelve el final de rango como un valor int.
     * @return int Final de Rango
     * @throws Exception si no se puede parsear el número.
     */
    public int getNumFinalAsInt() throws Exception {
        return (Integer.valueOf(numFinal).intValue());
    }

	/**
	 * @return the solicitudIntegracionRedBloNng
	 */
	public SolicitudIntegracionCIRRedBloNng getSolicitudIntegracionRedBloNng() {
		return solicitudIntegracionRedBloNng;
	}

	/**
	 * @param solicitudIntegracionRedBloNng the solicitudIntegracionRedBloNng to set
	 */
	public void setSolicitudIntegracionRedBloNng(SolicitudIntegracionCIRRedBloNng solicitudIntegracionRedBloNng) {
		this.solicitudIntegracionRedBloNng = solicitudIntegracionRedBloNng;
	}

	/**
	 * @return the idClaveServicio
	 */
	public BigDecimal getIdClaveServicio() {
		return idClaveServicio;
	}

	/**
	 * @param idClaveServicio the idClaveServicio to set
	 */
	public void setIdClaveServicio(BigDecimal idClaveServicio) {
		this.idClaveServicio = idClaveServicio;
	}

	/**
	 * @return the estatus
	 */
	public EstadoRedistribucionSolicitada getEstatus() {
		return estatus;
	}

	/**
	 * @param estatus the estatus to set
	 */
	public void setEstatus(EstadoRedistribucionSolicitada estatus) {
		this.estatus = estatus;
	}

	/**
	 * @return the cliente
	 */
	public String getCliente() {
		return cliente;
	}

	/**
	 * @param cliente the cliente to set
	 */
	public void setCliente(String cliente) {
		this.cliente = cliente;
	}

	/**
	 * @return the codigoPst
	 */
	public CatalogoCodigosPst getCodigoPst() {
		return codigoPst;
	}

	/**
	 * @param codigoPst the codigoPst to set
	 */
	public void setCodigoPst(CatalogoCodigosPst codigoPst) {
		this.codigoPst = codigoPst;
	}

	/**
	 * @return the numeracionesRedistribuidas
	 */
	public List<IntegracionCIRRedistribuidosRedBloNg> getNumeracionesRedistribuidas() {
		return numeracionesRedistribuidas;
	}

	/**
	 * @param numeracionesRedistribuidas the numeracionesRedistribuidas to set
	 */
	public void setNumeracionesRedistribuidas(List<IntegracionCIRRedistribuidosRedBloNg> numeracionesRedistribuidas) {
		this.numeracionesRedistribuidas = numeracionesRedistribuidas;
	}

	/**
	 * @return the codigoConcesionario
	 */
	public CatalogoCodigosPst getCodigoConcesionario() {
		return codigoConcesionario;
	}

	/**
	 * @param codigoConcesionario the codigoConcesionario to set
	 */
	public void setCodigoConcesionario(CatalogoCodigosPst codigoConcesionario) {
		this.codigoConcesionario = codigoConcesionario;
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
		IntegracionCIRSolicitadosRedBloNng other = (IntegracionCIRSolicitadosRedBloNng) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	/**
     * Add numeracionesRedistribuidas.
     * @param pnumeracionesRedistribuidas IntegracionCIRRedistribuidosRedBloNg
     * @return IntegracionCIRRedistribuidosRedBloNg
     */
    public IntegracionCIRRedistribuidosRedBloNg addNumeracionRedistribuida(IntegracionCIRRedistribuidosRedBloNg pnumeracionesRedistribuidas) {
        getNumeracionesRedistribuidas().add(pnumeracionesRedistribuidas);
        pnumeracionesRedistribuidas.setRedistribucionSolicitada(this);
        return pnumeracionesRedistribuidas;
    }
}
