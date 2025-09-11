package mx.ift.sns.modelo.cidn.devolucion;

import java.io.Serializable;
import java.util.ArrayList;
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

import org.eclipse.persistence.annotations.PrivateOwned;

import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.Solicitud;

/**
 * Solicitud de Devolucion-Liberacion de Codigos ID de PSTs H3122.
 */
@Entity
@Table(name = "CDG_SOLICITUD_DEVOLUCION")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorValue("27")
@NamedQuery(name = "SolicitudDevolucionCodId.findAll", query = "SELECT s FROM SolicitudDevolucionCodId s")
public class SolicitudDevolucionCodId extends Solicitud implements Serializable {
    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Solicitud del IFT. */
    public static final String ES_SOLICITUD_IFT = "1";

    /** Relación: una a muchas para solicitud de solicitudDevolucion. */
    @OneToMany(mappedBy = "solicitudDevolucion", cascade = CascadeType.PERSIST)
    @PrivateOwned
    private List<DevolucionSolicitud> devolucionesSolicitadas;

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

    public SolicitudDevolucionCodId() {
        this.devolucionesSolicitadas = new ArrayList<>();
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

    public List<DevolucionSolicitud> getDevolucionesSolicitadas() {
        return devolucionesSolicitadas;
    }

    public void setDevolucionesSolicitadas(List<DevolucionSolicitud> devolucionesSolicitadas) {
        this.devolucionesSolicitadas = devolucionesSolicitadas;
    }

    /**
     * Agrega una DevolucionSolicitud aplicada a la lista.
     * @param devolucionSolicitud Información de la devolucion
     * @return DevolucionSolicitud
     */
    public void addDevolucionesSolicitadas(DevolucionSolicitud devolucionSolicitud) {
        this.getDevolucionesSolicitadas().add(devolucionSolicitud);
        devolucionSolicitud.setSolicitudDevolucion(this);
    }

    /**
     * Elimina una DevolucionSolicitud Aplicada a la lista.
     * @param devolucionSolicitud Información de la devolucion
     * @return DevolucionSolicitud
     */
    public void romoveDevolucionesSolicitadas(DevolucionSolicitud devolucionSolicitud) {
        this.getDevolucionesSolicitadas().remove(devolucionSolicitud);
        devolucionSolicitud.setSolicitudDevolucion(null);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("Solicitud Devolucion: {");
        builder.append("id: ").append(this.getId()).append(", ");
        if (this.getProveedorSolicitante() != null) {
            builder.append("solicitante: ").append(this.getProveedorSolicitante().getNombreCorto()).append(", ");
        }
        builder.append("fecha: ").append(this.getFechaSolicitud()).append("}");
        return builder.toString();
    }

}
