package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import mx.ift.sns.modelo.ng.NumeracionRedistribuida;
import mx.ift.sns.modelo.ot.Region;
import mx.ift.sns.modelo.pst.TipoModalidad;
import mx.ift.sns.modelo.solicitud.Solicitud;

@Entity
@Table(name = "NG_REDISTRIBUCION_SOL")
@SequenceGenerator(name = "SEQ_ID_REDIST_SOLI", sequenceName = "SEQ_ID_REDIST_SOLI", allocationSize = 1)
public class NgRedistribucionSolicitada implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_REDIST_SOLI")
    @Column(name = "ID_NG_REDISTRIBUCION_SOL", unique = true, nullable = false)
    private BigDecimal id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_SOL", nullable = false)
    private Solicitud solicitud;

    /** Relación: Una redistribución solicitada puede tener muchas numeraciones redistribuidas. */
    @OneToMany(mappedBy = "redistribucionSolicitada", fetch = FetchType.EAGER)
    private List<NumeracionRedistribuida> numeracionesRedistribuidas;

    /** Tipo modalidad. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_MODALIDAD", nullable = true)
    private TipoModalidad tipoModalidad;

    /** Tipo de red. */
    @Column(name = "ID_TIPO_RED", nullable = false, length = 1)
    private char tipoRed;
    
    /** Tipo modalidad asignada. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_MODALIDAD_ASIGNADA", nullable = true)
    private TipoModalidad tipoModalidadAsignada;

    /** Tipo de red asignada. */
    @Column(name = "ID_TIPO_RED_ASIGNADA", nullable = false, length = 1)
    private char tipoRedAsignada;

    /** Índice de final de la numeración. */
    @Column(name = "NUM_FINAL", length = 4)
    private String numFinal;

    /** Índice de inicio de la numeración. */
    @Column(name = "NUM_INICIO", length = 4)
    private String numInicio;

    @ManyToOne
    @JoinColumn(name = "ID_REGION", nullable = true)
    private Region idRegion;

    /** Identificador de NIR. */
    @Column(name = "ID_NIR", nullable = false)
    private BigDecimal idNir;

    /** Identificador de la Serie. */
    @Column(name = "ID_SERIE", nullable = false)
    private BigDecimal sna;

    /** Referencia del identificador de la Serie con la que se creó la redistribución solicitada. */
    @Column(name = "ID_SERIE_INICIAL", nullable = true, length = 5)
    private BigDecimal idSerieInicial;

    /** Código de NIR. */
    @Column(name = "CDG_NIR", nullable = true, length = 3)
    private int cdgNir;

    @Transient
    private String strNoInicialCompleto;

    @Transient
    private String strNoFinalCompleto;


    public NgRedistribucionSolicitada() {
        // TODO Auto-generated constructor stub
    }

    // GETTERS Y SETTERS
    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public Solicitud getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(Solicitud solicitud) {
        this.solicitud = solicitud;
    }

    public List<NumeracionRedistribuida> getNumeracionesRedistribuidas() {
        return numeracionesRedistribuidas;
    }

    public void setNumeracionesRedistribuidas(List<NumeracionRedistribuida> numeracionesRedistribuidas) {
        this.numeracionesRedistribuidas = numeracionesRedistribuidas;
    }

    public TipoModalidad getTipoModalidad() {
        return tipoModalidad;
    }

    public void setTipoModalidad(TipoModalidad tipoModalidad) {
        this.tipoModalidad = tipoModalidad;
    }

    public char getTipoRed() {
        return tipoRed;
    }

    public void setTipoRed(char tipoRed) {
        this.tipoRed = tipoRed;
    }

    public String getNumFinal() {
        return numFinal;
    }

    public void setNumFinal(String numFinal) {
        this.numFinal = numFinal;
    }

    public String getNumInicio() {
        return numInicio;
    }

    public void setNumInicio(String numInicio) {
        this.numInicio = numInicio;
    }

    public Region getIdRegion() {
        return idRegion;
    }

    public void setIdRegion(Region idRegion) {
        this.idRegion = idRegion;
    }

    public BigDecimal getIdNir() {
        return idNir;
    }

    public void setIdNir(BigDecimal idNir) {
        this.idNir = idNir;
    }

    public BigDecimal getSna() {
        return sna;
    }

    public void setSna(BigDecimal sna) {
        this.sna = sna;
    }

    public BigDecimal getIdSerieInicial() {
        return idSerieInicial;
    }

    public void setIdSerieInicial(BigDecimal idSerieInicial) {
        this.idSerieInicial = idSerieInicial;
    }

    public int getCdgNir() {
        return cdgNir;
    }

    public void setCdgNir(int cdgNir) {
        this.cdgNir = cdgNir;
    }

    /**
	 * @return the tipoModalidadAsignada
	 */
	public TipoModalidad getTipoModalidadAsignada() {
		return tipoModalidadAsignada;
	}

	/**
	 * @param tipoModalidadAsignada the tipoModalidadAsignada to set
	 */
	public void setTipoModalidadAsignada(TipoModalidad tipoModalidadAsignada) {
		this.tipoModalidadAsignada = tipoModalidadAsignada;
	}

	/**
	 * @return the tipoRedAsignada
	 */
	public char getTipoRedAsignada() {
		return tipoRedAsignada;
	}

	/**
	 * @param tipoRedAsignada the tipoRedAsignada to set
	 */
	public void setTipoRedAsignada(char tipoRedAsignada) {
		this.tipoRedAsignada = tipoRedAsignada;
	}

	public String getStrNoInicialCompleto() {
        strNoInicialCompleto = String.valueOf(cdgNir + "" + sna + "") + numInicio;
        return strNoInicialCompleto;
    }

    public void setStrNoInicialCompleto(String strNoInicialCompleto) {
        this.strNoInicialCompleto = strNoInicialCompleto;
    }

    public String getStrNoFinalCompleto() {
        strNoFinalCompleto = String.valueOf(cdgNir + "" + sna + "") + numFinal;
        return strNoFinalCompleto;
    }

    public void setStrNoFinalCompleto(String strNoFinalCompleto) {
        this.strNoFinalCompleto = strNoFinalCompleto;
    }

    @Override
    public String toString() {
        return "NgRedistribucionSolicitada [id=" + id + ", solicitud=" + solicitud
                + ", numFinal=" + numFinal + ", numInicio="
                + numInicio + ", idRegion=" + idRegion + ", tipoRed=" + tipoRed + ", tipoModalidad=" + tipoModalidad
                + "]";
    }

}
