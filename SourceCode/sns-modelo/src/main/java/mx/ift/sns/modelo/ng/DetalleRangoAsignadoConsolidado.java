package mx.ift.sns.modelo.ng;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.persistence.annotations.ReadOnly;

@Entity
@Table(name = "DETALLE_RANGO_ASIGNADO_CONSOLIDADO_VM")
@ReadOnly
@Cacheable(false)
public class DetalleRangoAsignadoConsolidado implements Serializable {

	/** Serial UID. */
	private static final long serialVersionUID = -2933248605540525610L;

	/** Pk de la vista. */
    @Id
    @Column(name = "ID_DET_RANG_ASIG_CONSOLIDADO")
    private String id;

    /** Descripcion de la region. */
    @Column(name = "ZONA")
    private String zona;

    /** Codigo del nir. */
    @Column(name = "NIR_CLAVE")
    private Integer nirClave;

    /** Id de la serie. */
    @Column(name = "SERIE")
    private BigDecimal idSerie;

    /** N_INICIO. */
    @Column(name = "NUM_INICIO")
    private String numInicio;

    /** N_FINAL. */
    @Column(name = "NUM_FINAL")
    private String numFinal;

    /** Descripcion del tipo de red. */
    @Column(name = "TIPO_RED")
    private String tipoRed;

    /** Descripcion modalidad. */
    @Column(name = "MODALIDAD")
    private String modalidad;

    /** Descripcion estatus. */
    @Column(name = "ESTATUS")
    private String estatus;

    /** Nombre completo del PST. */
    @Column(name = "RAZON_SOCIAL")
    private String razonSocial;

    /** Nombre corto del PST. */
    @Column(name = "NOMBRE_CORTO")
    private String nombreCorto;

    /** Nombre corto del PST. */
    @Column(name = "OFICIO_SOL_ASIG")
    private String oficioAsignacion;

    /** Fecha de la solicitud de asignacion. */
    @Column(name = "FECHA_ASIGNACION")
    @Temporal(TemporalType.DATE)
    private Date fechaSolAsig;

    /** Ido. */
    @Column(name = "IDO")
    private BigDecimal ido;

    /** Ida. */
    @Column(name = "IDA")
    private BigDecimal ida;

	/**
	 * @return the id
	 */
	public String getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(String id) {
		this.id = id;
	}

	/**
	 * @return the zona
	 */
	public String getZona() {
		return zona;
	}

	/**
	 * @param zona the zona to set
	 */
	public void setZona(String zona) {
		this.zona = zona;
	}

	/**
	 * @return the nirClave
	 */
	public Integer getNirClave() {
		return nirClave;
	}

	/**
	 * @param nirClave the nirClave to set
	 */
	public void setNirClave(Integer nirClave) {
		this.nirClave = nirClave;
	}

	/**
	 * @return the idSerie
	 */
	public BigDecimal getIdSerie() {
		return idSerie;
	}

	/**
	 * @param idSerie the idSerie to set
	 */
	public void setIdSerie(BigDecimal idSerie) {
		this.idSerie = idSerie;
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
	 * @return the tipoRed
	 */
	public String getTipoRed() {
		return tipoRed;
	}

	/**
	 * @param tipoRed the tipoRed to set
	 */
	public void setTipoRed(String tipoRed) {
		this.tipoRed = tipoRed;
	}

	/**
	 * @return the modalidad
	 */
	public String getModalidad() {
		return modalidad;
	}

	/**
	 * @param modalidad the modalidad to set
	 */
	public void setModalidad(String modalidad) {
		this.modalidad = modalidad;
	}

	/**
	 * @return the estatus
	 */
	public String getEstatus() {
		return estatus;
	}

	/**
	 * @param estatus the estatus to set
	 */
	public void setEstatus(String estatus) {
		this.estatus = estatus;
	}

	/**
	 * @return the razonSocial
	 */
	public String getRazonSocial() {
		return razonSocial;
	}

	/**
	 * @param razonSocial the razonSocial to set
	 */
	public void setRazonSocial(String razonSocial) {
		this.razonSocial = razonSocial;
	}

	/**
	 * @return the nombreCorto
	 */
	public String getNombreCorto() {
		return nombreCorto;
	}

	/**
	 * @param nombreCorto the nombreCorto to set
	 */
	public void setNombreCorto(String nombreCorto) {
		this.nombreCorto = nombreCorto;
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
	 * @return the fechaSolAsig
	 */
	public Date getFechaSolAsig() {
		return fechaSolAsig;
	}

	/**
	 * @param fechaSolAsig the fechaSolAsig to set
	 */
	public void setFechaSolAsig(Date fechaSolAsig) {
		this.fechaSolAsig = fechaSolAsig;
	}

	/**
	 * @return the ido
	 */
	public BigDecimal getIdo() {
		return ido;
	}

	/**
	 * @param ido the ido to set
	 */
	public void setIdo(BigDecimal ido) {
		this.ido = ido;
	}

	/**
	 * @return the ida
	 */
	public BigDecimal getIda() {
		return ida;
	}

	/**
	 * @param ida the ida to set
	 */
	public void setIda(BigDecimal ida) {
		this.ida = ida;
	}

	/**
     * Obtiene el ido con 0 delante.
     * @return ido
     */
    public String getIdoAsString() {
        return this.ido != null ? String.format("%03d", this.ido.intValue()) : "";
    }

    /**
     * Obtiene el ida con 0 delante.
     * @return ida
     */
    public String getIdaAsString() {
        return this.ida != null ? String.format("%03d", this.ida.intValue()) : "";
    }

    /**
     * Método que añade al SNA tantos 0 a la izquierda dependiendo del tamaño del NIR.
     * @return String
     * @throws Exception Exception
     */
    public String getSnaAsString() throws Exception {
    	if (zona != null) {
	        if (String.valueOf(this.nirClave).length() == 3) {
	            return StringUtils.leftPad(this.idSerie.toString(), 3, '0');
	        } else if (String.valueOf(this.nirClave).length() == 2) {
	            return StringUtils.leftPad(this.idSerie.toString(), 4, '0');
	        } else {
	            return StringUtils.leftPad(this.idSerie.toString(), 5, '0');
	        }
    	} else {
    		 return StringUtils.leftPad(this.idSerie.toString(), 3, '0');
    	}
    }
}
