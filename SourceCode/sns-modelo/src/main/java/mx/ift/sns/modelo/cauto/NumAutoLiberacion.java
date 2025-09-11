package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "NG_SOLICITUD_LIBERACION")
@NamedQuery(name = "SolicitudLiberacionNg.findAll", query = "SELECT s FROM SolicitudLiberacionNg s")
public class NumAutoLiberacion implements Serializable {

    /** Serializacion. */
    private static final long serialVersionUID = 1L;

    /** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;

    /** Relación: Un proveedor puede ser solicitante de muchas solicitudes. */
    @Column(name = "LIBERACION_IFT")
    private int liberacionIFT;

    /** Relación: Un proveedor puede ser solicitante de muchas solicitudes. */
    @Column(name = "VERSION")
    private int version;

    public NumAutoLiberacion() {
        super();
    }

    public NumAutoLiberacion(BigDecimal idSolicitud, int liberacionIFT, int version) {
        super();
        this.idSolicitud = idSolicitud;
        this.liberacionIFT = liberacionIFT;
        this.version = version;
    }

    public BigDecimal getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(BigDecimal idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public int getLiberacionIFT() {
        return liberacionIFT;
    }

    public void setLiberacionIFT(int liberacionIFT) {
        this.liberacionIFT = liberacionIFT;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    @Override
    public String toString() {
        return "NumAutoLiberacion [idSolicitud=" + idSolicitud + ", liberacionIFT=" + liberacionIFT
                + ", version=" + version + "]";
    }

}
