package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.apache.commons.lang3.StringUtils;

/**
 * Representa una Cesión Solicitada de Numeración No Geográfica. Contiene la información de la numeración seleccionada
 * para ceder y el estatus del proceso.
 */
@Entity
@Table(name = "NNG_CESION_SOLICITADA")
@SequenceGenerator(name = "SEQ_ID_NNG_CESION_SOL", sequenceName = "SEQ_ID_NNG_CESION_SOL", allocationSize = 1)
@NamedQuery(name = "NngCesionSolicitada.findAll", query = "SELECT n FROM NngCesionSolicitada n")
public class NngCesionSolicitada implements Serializable {

	/** Serialización. */
	private static final long serialVersionUID = -4756955074895416971L;

	/** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_NNG_CESION_SOL")
    @Column(name = "ID_NNG_CESION_SOL", unique = true, nullable = false)
    private BigDecimal id;

    @Column(name = "ID_SOL_SOLICITUD", nullable = false)
    private int idSolSolicitud;

    /** Identificador de la clave de servicio. */
    @Column(name = "ID_CLAVE_SERVICIO", nullable = false)
    private BigDecimal idClaveServicio;

    /** Identificador de la Serie de la Numeración. */
    @Column(nullable = false, precision = 4)
    private BigDecimal sna;

    /** Final de la Numeración Cedida. */
    @Column(name = "NUM_FINAL", length = 4)
    private String numFinal;

    /** Inicio de la Numeración Cedida. */
    @Column(name = "NUM_INICIO", length = 4)
    private String numInicio;

    /** Cliente de la numeración. */
    @Column(name = "CLIENTE", length = 128)
    private String cliente;
    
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
	 * @return the idSolSolicitud
	 */
	public int getIdSolSolicitud() {
		return idSolSolicitud;
	}

	/**
	 * @param idSolSolicitud the idSolSolicitud to set
	 */
	public void setIdSolSolicitud(int idSolSolicitud) {
		this.idSolSolicitud = idSolSolicitud;
	}

	/**
	 * @return the numInicioCompleto
	 */
	public String getNumInicioCompleto() {
		return String.valueOf(idClaveServicio + StringUtils.leftPad(this.sna.toString(), 3, '0') + StringUtils.leftPad(this.numInicio.toString(), 4, '0'));
	}

	/**
	 * @return the numFinCompleto
	 */
	public String getNumFinCompleto() {
		return String.valueOf(idClaveServicio + StringUtils.leftPad(this.sna.toString(), 3, '0') + StringUtils.leftPad(this.numFinal.toString(), 4, '0'));
	}
}
