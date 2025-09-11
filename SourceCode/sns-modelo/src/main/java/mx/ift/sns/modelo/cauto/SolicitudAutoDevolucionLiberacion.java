package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;

/**
 * Solicitud de Devolucion-Liberacion de Codigos ID para carga automatica.
 */
@Entity
@Table(name = "CDG_SOLICITUD_DEVOLUCION")
@NamedQuery(name = "SolicitudAutoDevolucionLiberacion.findAll", query = "SELECT s FROM SolicitudAutoDevolucionLiberacion s")
public class SolicitudAutoDevolucionLiberacion implements Serializable {

    /**
     * Serial Version.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Solicitud IFT por defecto.
     */
    public static final String SOLICITUD_IFT = "1";

    /** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;

    /**
     * Relación: Una solicitud puede tener una clasificación archivistica
     */
    @ManyToOne
    @JoinColumn(name = "ID_CLASIFICACION_ARCHIVISTICA", nullable = true)
    private ClasificacionArchivistica clasificacionArchivistica;

    /** Version JPA. */
    @Column(name = "VERSION")
    private Integer version;

    /** Es solicitud IFT. Indica si es Solicitud Realizada por el IFT. */
    @Column(name = "ES_SOLICITUD_IFT")
    private String esSolicitudIFT;

    public SolicitudAutoDevolucionLiberacion() {
    }

    public BigDecimal getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(BigDecimal idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public ClasificacionArchivistica getClasificacionArchivistica() {
        return clasificacionArchivistica;
    }

    public void setClasificacionArchivistica(ClasificacionArchivistica clasificacionArchivistica) {
        this.clasificacionArchivistica = clasificacionArchivistica;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getEsSolicitudIFT() {
        return esSolicitudIFT;
    }

    public void setEsSolicitudIFT(String esSolicitudIFT) {
        this.esSolicitudIFT = esSolicitudIFT;
    }

    @Override
    public String toString() {
        return "SolicitudAutoDevolucion [idSolicitud=" + idSolicitud + ", clasificacionArchivistica="
                + clasificacionArchivistica + ", version=" + version + ", esSolicitudIFT=" + esSolicitudIFT + "]";
    }

}
