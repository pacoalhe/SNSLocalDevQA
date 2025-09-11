package mx.ift.sns.modelo.cpsi;

import java.io.Serializable;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;

import org.eclipse.persistence.annotations.PrivateOwned;

import mx.ift.sns.modelo.solicitud.Solicitud;

@Entity
@Table(name = "CPSI_SOLICITUD_RU")
@Inheritance(strategy = InheritanceType.JOINED)
//@DiscriminatorValue("37")
@NamedQuery(name = "SolicitudRuCpsi.findAll", query = "SELECT s FROM SolicitudRuCpsi s")
public class SolicitudRuCpsi extends Solicitud implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;
    
    
    /** Relación: Una solicitud de Reportes puede tener muchas solicitude de reportes de uti. */
    @OneToMany(mappedBy = "solicitudRuCpsi", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<RuSolicitadaCpsi> reportesUtilizacionCpsi;
    
    
    /** Indicador de Liberación solicitada por IFT. */
    @Column(name = "REPORTES_UTIL_IFT", length = 1)
    private Boolean ReportesUtilIft;

    /** Version JPA. */
    @Version
    private long version;

	public List<RuSolicitadaCpsi> getReportesUtilizacionCpsi() {
		return reportesUtilizacionCpsi;
	}

	public void setReportesUtilizacionCpsi(List<RuSolicitadaCpsi> reportesUtilizacionCpsi) {
		this.reportesUtilizacionCpsi = reportesUtilizacionCpsi;
	}

	public Boolean getReportesUtilIft() {
		return ReportesUtilIft;
	}

	public void setReportesUtilIft(Boolean reportesUtilIft) {
		ReportesUtilIft = reportesUtilIft;
	}

	public long getVersion() {
		return version;
	}

	public void setVersion(long version) {
		this.version = version;
	}
    
    

}
