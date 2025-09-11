package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import mx.ift.sns.modelo.cpsn.TipoBloqueCPSN;

/**
 * Representa el bloque solicitado.
 */
@Entity
@Table(name = "CPSN_BLOQUE_SOLICITADO")
@SequenceGenerator(name = "SEQ_ID_BLOQUE_SOL_CPSN", sequenceName = "SEQ_ID_BLOQUE_SOL_CPSN", allocationSize = 1)
@NamedQuery(name = "CPSNNumeracionSolicitada.findAll", query = "SELECT n FROM CPSNNumeracionSolicitada n")
public class CPSNNumeracionSolicitada implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = 912902942829244800L;

	/**
     * ID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_BLOQUE_SOL_CPSN")
    @Column(name = "ID_CODIGO_SOLICITADO", unique = true, nullable = false)
    private BigDecimal id;

    /** Cantidad solicitada. */
    @Column(name = "CANTIDAD", nullable = false)
    private BigDecimal cantSolicitada;

    /** Solicitud. */
    @Column(name = "ID_SOL_SOLICITUD", nullable = false)
    private Integer idSolSolicitud;

    /** Tipo de Bloque. */
    @ManyToOne
    @JoinColumn(name = "ID_TIPO_BLOQUE", nullable = false)
    private TipoBloqueCPSN tipoBloque;

    /** Constructor. */
    public CPSNNumeracionSolicitada() {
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
	 * @return the cantSolicitada
	 */
	public BigDecimal getCantSolicitada() {
		return cantSolicitada;
	}

	/**
	 * @param cantSolicitada the cantSolicitada to set
	 */
	public void setCantSolicitada(BigDecimal cantSolicitada) {
		this.cantSolicitada = cantSolicitada;
	}

	/**
	 * @return the idSolSolicitud
	 */
	public Integer getIdSolSolicitud() {
		return idSolSolicitud;
	}

	/**
	 * @param idSolSolicitud the idSolSolicitud to set
	 */
	public void setIdSolSolicitud(Integer idSolSolicitud) {
		this.idSolSolicitud = idSolSolicitud;
	}

	/**
	 * @return the tipoBloque
	 */
	public TipoBloqueCPSN getTipoBloque() {
		return tipoBloque;
	}

	/**
	 * @param tipoBloque the tipoBloque to set
	 */
	public void setTipoBloque(TipoBloqueCPSN tipoBloque) {
		this.tipoBloque = tipoBloque;
	}

}
