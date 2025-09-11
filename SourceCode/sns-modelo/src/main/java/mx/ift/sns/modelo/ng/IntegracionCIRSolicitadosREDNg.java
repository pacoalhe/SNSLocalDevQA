package mx.ift.sns.modelo.ng;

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
import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoModalidad;
import mx.ift.sns.modelo.pst.TipoRed;

@Entity
@Table(name = "NG_INTEGRACION_CIR_SOLICITADOS_RED")
@SequenceGenerator(name = "SEQ_NG_INTEGRACION_CIR_SOLICITADOS_RED", sequenceName = "SEQ_NG_INTEGRACION_CIR_SOLICITADOS_RED", allocationSize = 1)
@NamedQuery(name = "IntegracionCIRSolicitadosREDNg.findAll", query = "SELECT r FROM IntegracionCIRSolicitadosREDNg r")
public class IntegracionCIRSolicitadosREDNg implements Serializable, Cloneable {

	/** Serialización. */
	private static final long serialVersionUID = -3833541879532758743L;

	/** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_NG_INTEGRACION_CIR_SOLICITADOS_RED")
    @Column(name = "ID_NG_ICIR_SOL", unique = true, nullable = false)
    private BigDecimal id;

    /** Relación: Muchas Liberaciones Solicitadas pueden ser de una misma solicitud. */
    @ManyToOne
    @JoinColumn(name = "ID_SOL_SOLICITUD", nullable = false)
    private SolicitudIntegracionCIRRedNn solicitudIntegracionNNacional;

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
    private CatalogoCodigosPst codigoSolicitante;

    /** Identificador de NIR. */
    @Column(name = "ID_NIR", nullable = false)
    private BigDecimal idNir;

    /** Identificador de la Serie. */
    @Column(name = "ID_SERIE", nullable = false)
    private BigDecimal sna;

    /** Relación: Muchas Redistribuciones Solicitadas pueden tener el mismo tipo de red. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_RED", nullable = false)
    private TipoRed tipoRed;

    /** Relación: Muchas Redistribuciones Solicitadas pueden tener el mismo tipo de modalidad de red. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_MODALIDAD", nullable = true)
    private TipoModalidad tipoModalidad;

    /** Índice de inicio de la numeración a liberar. */
    @Column(name = "NUM_INICIO", length = 10)
    private String numInicio;

    /** Índice de final de la numeración a liberar. */
    @Column(name = "NUM_FINAL", length = 10)
    private String numFinal;

    /** Relación: Estatus de la integración solicitada. */
    @ManyToOne
    @JoinColumn(name = "ID_ESTATUS_INTEGRACION", nullable = false)
    private EstatusIntegracionNnCIR estatusIntegracion;

    /** Código de NIR. */
    @Column(name = "CDG_NIR", nullable = true, length = 3)
    private int cdgNir;

    /** IDO Plan de Numeración. */
    @Column(name = "IDO_PNN", nullable = true, length = 3)
    private BigDecimal idoPnn;
 
    /** IDA Plan de Numeración. */
    @Column(name = "IDA_PNN", nullable = true, length = 3)
    private BigDecimal idaPnn;

    /** Indica si la cesión genera fraccionamiento sobre la numeración. */
    @Column(name = "FRACCIONAMIENTO_RANGO", nullable = true, length = 1)
    private String fraccionamientoRango;

    /** Consecutivo del trámite de asignación que generó la numeración. */
    @Column(name = "CONSECUTIVO_ASIGNACION", nullable = true)
    private BigDecimal consecutivoAsignacion;

    @ManyToOne
    @JoinColumn(name = "ID_REGION", nullable = true)
    private Region idRegion;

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
    private List<IntegracionCIRRedistribuidosREDNg> numeracionesRedistribuidas;


    public IntegracionCIRSolicitadosREDNg() {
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
	 * @return the solicitudIntegracionNNacional
	 */
	public SolicitudIntegracionCIRRedNn getSolicitudIntegracionNNacional() {
		return solicitudIntegracionNNacional;
	}

	/**
	 * @param solicitudIntegracionNNacional the solicitudIntegracionNNacional to set
	 */
	public void setSolicitudIntegracionNNacional(SolicitudIntegracionCIRRedNn solicitudIntegracionNNacional) {
		this.solicitudIntegracionNNacional = solicitudIntegracionNNacional;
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
	 * @return the idNir
	 */
	public BigDecimal getIdNir() {
		return idNir;
	}

	/**
	 * @param idNir the idNir to set
	 */
	public void setIdNir(BigDecimal idNir) {
		this.idNir = idNir;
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
	 * @return the tipoRed
	 */
	public TipoRed getTipoRed() {
		return tipoRed;
	}

	/**
	 * @param tipoRed the tipoRed to set
	 */
	public void setTipoRed(TipoRed tipoRed) {
		this.tipoRed = tipoRed;
	}

	/**
	 * @return the tipoModalidad
	 */
	public TipoModalidad getTipoModalidad() {
		return tipoModalidad;
	}

	/**
	 * @param tipoModalidad the tipoModalidad to set
	 */
	public void setTipoModalidad(TipoModalidad tipoModalidad) {
		this.tipoModalidad = tipoModalidad;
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
	 * @return the estatusIntegracion
	 */
	public EstatusIntegracionNnCIR getEstatusIntegracion() {
		return estatusIntegracion;
	}

	/**
	 * @param estatusIntegracion the estatusIntegracion to set
	 */
	public void setEstatusIntegracion(EstatusIntegracionNnCIR estatusIntegracion) {
		this.estatusIntegracion = estatusIntegracion;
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
	 * @return the idRegion
	 */
	public Region getIdRegion() {
		return idRegion;
	}

	/**
	 * @param idRegion the idRegion to set
	 */
	public void setIdRegion(Region idRegion) {
		this.idRegion = idRegion;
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
	 * @return the cdgNir
	 */
	public int getCdgNir() {
		return cdgNir;
	}

	/**
	 * @param cdgNir the cdgNir to set
	 */
	public void setCdgNir(int cdgNir) {
		this.cdgNir = cdgNir;
	}

	/**
	 * @return the idaPnn
	 */
	public BigDecimal getIdaPnn() {
		return idaPnn;
	}

	/**
	 * @param idaPnn the idaPnn to set
	 */
	public void setIdaPnn(BigDecimal idaPnn) {
		this.idaPnn = idaPnn;
	}

	/**
	 * @return the idoPnn
	 */
	public BigDecimal getIdoPnn() {
		return idoPnn;
	}

	/**
	 * @param idoPnn the idoPnn to set
	 */
	public void setIdoPnn(BigDecimal idoPnn) {
		this.idoPnn = idoPnn;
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
	 * @return the numeracionesRedistribuidas
	 */
	public List<IntegracionCIRRedistribuidosREDNg> getNumeracionesRedistribuidas() {
		return numeracionesRedistribuidas;
	}

	/**
	 * @param numeracionesRedistribuidas the numeracionesRedistribuidas to set
	 */
	public void setNumeracionesRedistribuidas(List<IntegracionCIRRedistribuidosREDNg> numeracionesRedistribuidas) {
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

	/**
	 * @return the codigoSolicitante
	 */
	public CatalogoCodigosPst getCodigoSolicitante() {
		return codigoSolicitante;
	}

	/**
	 * @param codigoSolicitante the codigoSolicitante to set
	 */
	public void setCodigoSolicitante(CatalogoCodigosPst codigoSolicitante) {
		this.codigoSolicitante = codigoSolicitante;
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
		IntegracionCIRSolicitadosREDNg other = (IntegracionCIRSolicitadosREDNg) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
    public Object clone() throws CloneNotSupportedException {
        // Clonamos todas las variables exception el Id
		IntegracionCIRSolicitadosNg redistCloned = (IntegracionCIRSolicitadosNg) super.clone();
        redistCloned.setId(null);
        return redistCloned;
    }

	/**
     * Add numeracionesRedistribuidas.
     * @param pnumeracionesRedistribuidas IntegracionCIRRedistribuidosREDNg
     * @return IntegracionCIRRedistribuidosREDNg
     */
    public IntegracionCIRRedistribuidosREDNg addNumeracionRedistribuida(IntegracionCIRRedistribuidosREDNg pnumeracionesRedistribuidas) {
        getNumeracionesRedistribuidas().add(pnumeracionesRedistribuidas);
        pnumeracionesRedistribuidas.setRedistribucionSolicitada(this);
        return pnumeracionesRedistribuidas;
    }
}
