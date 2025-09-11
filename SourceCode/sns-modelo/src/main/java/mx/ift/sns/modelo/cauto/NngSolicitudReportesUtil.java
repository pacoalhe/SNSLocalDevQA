package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "NNG_SOLICITUD_REPORTES_UTIL")
@NamedQuery(name = "NngSolicitudReportesUtil.findAll", query = "SELECT s FROM NngSolicitudReportesUtil s")
public class NngSolicitudReportesUtil implements Serializable {

    /**
     * Serial id.
     */
    private static final long serialVersionUID = 1L;
    
    /** Solicitud. */
    @Id
    @Column(name = "ID_SOL_SOLICITUD", nullable = false, unique = true)
    private BigDecimal idSolicitud;
    
    /** Indicador de Liberación solicitada por IFT. */
    @Column(name = "REPORTES_UTIL_IFT", length = 1)
    private Boolean ReportesUtilIft;
    
    /** Version JPA. */
    @Column(name = "VERSION")
    private int version;
    
    /**
     * Constructor NngSolicitudReportesUtil.
     */
    public NngSolicitudReportesUtil() {
    }

	public BigDecimal getIdSolicitud() {
		return idSolicitud;
	}

	public void setIdSolicitud(BigDecimal idSolicitud) {
		this.idSolicitud = idSolicitud;
	}

	public Boolean getReportesUtilIft() {
		return ReportesUtilIft;
	}

	public void setReportesUtilIft(Boolean reportesUtilIft) {
		ReportesUtilIft = reportesUtilIft;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}

	@Override
	public String toString() {
		return "NngSolicitudReportesUtil [idSolicitud=" + idSolicitud + ", ReportesUtilIft=" + ReportesUtilIft
				+ ", version=" + version + "]";
	}
    
    
    
}
