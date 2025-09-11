package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "NG_SOLICITUD_REPORTES_UTIL")
@NamedQuery(name = "NgSolicitudReportesUtil.findAll", query = "SELECT s FROM NgSolicitudReportesUtil s")
public class NgSolicitudReportesUtil implements Serializable {

    /**
     * Serial id.
     */
    private static final long serialVersionUID = 1L;
    
    /** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;
    
    /** Version JPA. */
    @Column(name = "VERSION")
    private int version;
    
    /**
     * Constructor NgSolicitudReportesUtil.
     */
    public NgSolicitudReportesUtil() {
    }

	public BigDecimal getIdSolicitud() {
		return idSolicitud;
	}

	public void setId(BigDecimal idSolicitud) {
		this.idSolicitud = idSolicitud;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}
    
    


}
