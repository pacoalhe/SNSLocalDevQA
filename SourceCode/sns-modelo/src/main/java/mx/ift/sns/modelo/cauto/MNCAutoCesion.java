package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "MNC_SOLICITUD_CESION")
@NamedQuery(name = "MNCAutoCesion.findAll", query = "SELECT s FROM MNCAutoCesion s")
public class MNCAutoCesion implements Serializable {

	/** Número serial */
	private static final long serialVersionUID = -2123204968819965795L;

	/** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;
    
    /** Relación: Un proveedor puede ser solicitante de muchas solicitudes. */
    @Column(name = "ID_PST_CESIONARIO", nullable = false)
    private int idProveedorSolicitante;
    
    @Column(name = "ID_REP_LEGAL_CESIONARIO")
    private int idRepresenanteLegal;
    
    /** Version JPA. */
    @Column(name = "VERSION")
    private int version;

	public MNCAutoCesion() {
		super();
	}

	public MNCAutoCesion(BigDecimal idSolicitud, int version, int idProveedorSolicitante, int idRepresenanteLegal) {
		super();
		this.idSolicitud = idSolicitud;
		this.version = version;
		this.idProveedorSolicitante = idProveedorSolicitante;
		this.idRepresenanteLegal = idRepresenanteLegal;
	}

	/**
	 * @return the idSolicitud
	 */
	public BigDecimal getIdSolicitud() {
		return idSolicitud;
	}

	/**
	 * @param idSolicitud the idSolicitud to set
	 */
	public void setIdSolicitud(BigDecimal idSolicitud) {
		this.idSolicitud = idSolicitud;
	}

	/**
	 * @return the version
	 */
	public int getVersion() {
		return version;
	}

	/**
	 * @param version the version to set
	 */
	public void setVersion(int version) {
		this.version = version;
	}

	/**
	 * @return the idProveedorSolicitante
	 */
	public int getIdProveedorSolicitante() {
		return idProveedorSolicitante;
	}

	/**
	 * @param idProveedorSolicitante the idProveedorSolicitante to set
	 */
	public void setIdProveedorSolicitante(int idProveedorSolicitante) {
		this.idProveedorSolicitante = idProveedorSolicitante;
	}

	/**
	 * @return the idRepresenanteLegal
	 */
	public int getIdRepresenanteLegal() {
		return idRepresenanteLegal;
	}

	/**
	 * @param idRepresenanteLegal the idRepresenanteLegal to set
	 */
	public void setIdRepresenanteLegal(int idRepresenanteLegal) {
		this.idRepresenanteLegal = idRepresenanteLegal;
	}

}
