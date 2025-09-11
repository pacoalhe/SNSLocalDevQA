package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "CPSI_SOLICITUD_CESION")
@NamedQuery(name = "CPSIAutoCesion.findAll", query = "SELECT s FROM CPSIAutoCesion s")
public class CPSIAutoCesion implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -9117071026481752336L;

    /** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;
    
    /** Relación: Un proveedor puede ser solicitante de muchas solicitudes. */
    @Column(name = "ID_PST_CESIONARIO", nullable = false)
    private int idProveedorSolicitante;
    
    @Column(name = "ID_REP_LEGAL_CESIONARIO")
    private int idRepresenanteLegal;

    @Column(name = "ID_REP_SUPLENTE_CESIONARIO")
    private int idRepresenanteLegalSuplente;
    
    /** Version JPA. */
    @Column(name = "VERSION")
    private int version;
    
    public CPSIAutoCesion() {
    	super();
    }
    
	public CPSIAutoCesion(BigDecimal idSolicitud, int idProveedorSolicitante, int idRepresenanteLegal,
			int idRepresenanteLegalSuplente, int version) {
		super();
		this.idSolicitud = idSolicitud;
		this.idProveedorSolicitante = idProveedorSolicitante;
		this.idRepresenanteLegal = idRepresenanteLegal;
		this.idRepresenanteLegalSuplente = idRepresenanteLegalSuplente;
		this.version = version;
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

	/**
	 * @return the idRepresenanteLegalSuplente
	 */
	public int getIdRepresenanteLegalSuplente() {
		return idRepresenanteLegalSuplente;
	}

	/**
	 * @param idRepresenanteLegalSuplente the idRepresenanteLegalSuplente to set
	 */
	public void setIdRepresenanteLegalSuplente(int idRepresenanteLegalSuplente) {
		this.idRepresenanteLegalSuplente = idRepresenanteLegalSuplente;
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
    
}
