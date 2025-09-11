package mx.ift.sns.modelo.nng;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Version;

import org.eclipse.persistence.annotations.PrivateOwned;

import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.Solicitud;

/**
 * Representa una Solicitud de Cesión de Numeración No Geográfica. Contiene la información del trámite, información de
 * las cesiones solicitadas y el estatus del proceso.
 */
@Entity
@Table(name = "NNG_SOLICITUD_CESION")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("22")
@NamedQuery(name = "SolicitudCesionEspecificosNng.findAll", query = "SELECT n FROM SolicitudCesionEspecificosNng n")
public class SolicitudCesionEspecificosNng extends Solicitud implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;
    
    /** Tipo de numeración POR BLOQUE. */
    public static final String TIPO_NUMERACION_ESPECIFICA= "E";

    /** Fecha de Autorización. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_AUTORIZACION")
    private Date fechaAutorizacion;

    /** Relación: Muchas solicitudes de cesión pueden ser para mismo Proveedor Cesionario. */
    @ManyToOne
    @JoinColumn(name = "ID_PST_CESIONARIO")
    private Proveedor proveedorCesionario;

    /** Relación: Muchas solicitudes de cesión pueden tener el mismo representante Legal del Cesionario. */
    @ManyToOne
    @JoinColumn(name = "ID_REP_LEGAL_CESIONARIO", nullable = true)
    private Contacto representanteLegalCesionario;

    /** Relación: Muchas solicitudes de cesión pueden tener el mismo representante Suplente del Cesionario. */
    @ManyToOne
    @JoinColumn(name = "ID_REP_SUPLENTE_CESIONARIO", nullable = true)
    private Contacto representanteSuplenteCesionario;

    /** Relación: Una solicitud de cesión puede tener muchas cesiones solicitadas. */
    @OneToMany(mappedBy = "solicitudCesionEspecificos", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<CesionSolicitadaEspecificosNng> cesionesSolicitadasEspecificos;
    
    /** Folio del expediente. */
    @Column(name = "FET_CESIONARIO")
    private String FETCesionario;
    
    /**
     * Relación: Una solicitud puede tener una clasificación archivistica
     */
    @ManyToOne
    @JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA", nullable = true)
    private ClasificacionArchivistica clasificacionArchivistica;
    
    /** Referencia de Solicitud. */
    @Column(name = "TIPO_NUMERACION", length = 1)
    private String tipoNumeracion;

    /** Version JPA. */
    @Version
    private long version;

    /** Constructor, por defecto vacío. */
    public SolicitudCesionEspecificosNng() {
    }

    // GETTERS & SETTERS

    /**
     * Fecha de Autorización.
     * @return Date
     */
    public Date getFechaAutorizacion() {
        return fechaAutorizacion;
    }

    /**
     * Fecha de Autorización.
     * @param fechaAutorizacion Date
     */
    public void setFechaAutorizacion(Date fechaAutorizacion) {
        this.fechaAutorizacion = fechaAutorizacion;
    }

    /**
     * Proveedor Cesionario de la Numeración.
     * @return Proveedor
     */
    public Proveedor getProveedorCesionario() {
        return proveedorCesionario;
    }

    /**
     * Proveedor Cesionario de la Numeración.
     * @param proveedorCesionario Proveedor
     */
    public void setProveedorCesionario(Proveedor proveedorCesionario) {
        this.proveedorCesionario = proveedorCesionario;
    }

    /**
     * Representante Legal del Proveedor Cesionario.
     * @return Contacto
     */
    public Contacto getRepresentanteLegalCesionario() {
        return representanteLegalCesionario;
    }

    /**
     * Representante Legal del Proveedor Cesionario.
     * @param representanteLegalCesionario Contacto
     */
    public void setRepresentanteLegalCesionario(Contacto representanteLegalCesionario) {
        this.representanteLegalCesionario = representanteLegalCesionario;
    }

    /**
     * Representante Suplente del Proveedor Cesionario.
     * @return Contacto
     */
    public Contacto getRepresentanteSuplenteCesionario() {
        return representanteSuplenteCesionario;
    }

    /**
     * Representante Suplente del Proveedor Cesionario.
     * @param representanteSuplenteCesionario Contacto
     */
    public void setRepresentanteSuplenteCesionario(Contacto representanteSuplenteCesionario) {
        this.representanteSuplenteCesionario = representanteSuplenteCesionario;
    }

    /**
     * Lista de Cesiones Solicitadas por la Solicitud de Cesión.
     * @return List
     */
    public List<CesionSolicitadaEspecificosNng> getCesionesSolicitadasEspecificos() {
        return cesionesSolicitadasEspecificos;
    }

    /**
     * Lista de Cesiones Solicitadas por la Solicitud de Cesión.
     * @param cesionesSolicitadas List
     */
    public void setCesionesSolicitadasEspecificos(List<CesionSolicitadaEspecificosNng> cesionesSolicitadasEspecificos) {
        this.cesionesSolicitadasEspecificos = cesionesSolicitadasEspecificos;
    }

    /**
	 * @return the fETCesionario
	 */
	public String getFETCesionario() {
		return FETCesionario;
	}

	/**
	 * @param fETCesionario the fETCesionario to set
	 */
	public void setFETCesionario(String fETCesionario) {
		FETCesionario = fETCesionario;
	}

	/**
	 * @return the clasificacionArchivistica
	 */
	public ClasificacionArchivistica getClasificacionArchivistica() {
		return clasificacionArchivistica;
	}

	/**
	 * @param clasificacionArchivistica the clasificacionArchivistica to set
	 */
	public void setClasificacionArchivistica(ClasificacionArchivistica clasificacionArchivistica) {
		this.clasificacionArchivistica = clasificacionArchivistica;
	}

	/**
	 * @return the tipoNumeracion
	 */
	public String getTipoNumeracion() {
		return tipoNumeracion;
	}

	/**
	 * @param tipoNumeracion the tipoNumeracion to set
	 */
	public void setTipoNumeracion(String tipoNumeracion) {
		this.tipoNumeracion = tipoNumeracion;
	}

	/**
     * Añade una Cesión Solicitada a la Solicitud de Cesión.
     * @param cesionSolicitadaNng Información de la Cesión Solicitada.
     * @return CesionSolicitadaNng
     */
    public CesionSolicitadaEspecificosNng addCesionSolicitadaEspecificos(
            CesionSolicitadaEspecificosNng cesionSolicitadaEspecificosNng) {
        this.getCesionesSolicitadasEspecificos().add(cesionSolicitadaEspecificosNng);
        cesionSolicitadaEspecificosNng.setSolicitudCesionEspecificos(this);
        return cesionSolicitadaEspecificosNng;
    }

    /**
     * Elimina una Cesión Solicitada a la Solicitud de Cesión.
     * @param cesionSolicitadaNng Información de la Cesión Solicitada.
     * @return CesionSolicitadaNng
     */
    public CesionSolicitadaEspecificosNng removeCesionSolicitadaEspecificos(
            CesionSolicitadaEspecificosNng cesionSolicitadaEspecificosNng) {
        this.getCesionesSolicitadasEspecificos().remove(cesionSolicitadaEspecificosNng);
        cesionSolicitadaEspecificosNng.setSolicitudCesionEspecificos(null);
        return cesionSolicitadaEspecificosNng;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("SolicitudCesionNng = {");
        builder.append("id: ").append(this.getId()).append(", ");
        if (this.getProveedorSolicitante() != null) {
            builder.append("solicitante: ").append(this.getProveedorSolicitante().getNombreCorto()).append(", ");
        }
        builder.append("fecha: ").append(this.getFechaSolicitud()).append("}");
        return builder.toString();
    }
}
