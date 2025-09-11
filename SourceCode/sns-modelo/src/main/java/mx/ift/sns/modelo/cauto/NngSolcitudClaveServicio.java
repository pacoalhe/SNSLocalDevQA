package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "NNG_SOLICITUD_CLAVE_SERVICIO")
@NamedQuery(name = "NngSolcitudClaveServicio.findAll", query = "SELECT s FROM NngSolcitudClaveServicio s")
public class NngSolcitudClaveServicio implements Serializable {

    /**
     * Serializacion
     */
    private static final long serialVersionUID = 1L;

    /** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;

    /** Relación: Un proveedor puede ser solicitante de muchas solicitudes. */
    @Column(name = "VERSION")
    private int version;

    public NngSolcitudClaveServicio() {
        super();
    }

    public NngSolcitudClaveServicio(BigDecimal idSolicitud, int liberacionIFT, int version) {
        super();
        this.idSolicitud = idSolicitud;
        this.version = version;
    }

    public BigDecimal getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(BigDecimal idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }
}
