package mx.ift.sns.modelo.nng;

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
@Table(name = "NNG_SOLICITUD_PROVISTA")
@Inheritance(strategy = InheritanceType.JOINED)
//@DiscriminatorValue("35")
@NamedQuery(name = "SolicitudProvistaNng.findAll", query = "SELECT s FROM SolicitudProvistaNng s")
public class SolicitudProvistaNng extends Solicitud implements Serializable {
	
	/** Serializacion. */
    private static final long serialVersionUID = 1L;
    
    /** Relación: Una solicitud de Reportes puede tener muchas solicitude de reportes de uti. */
    @OneToMany(mappedBy = "solicitudProvista", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<ProvistaSolicitadaNng> reportesUtilizacionNumNacionalProvista;
    
    
    /** Indicador de Liberación solicitada por IFT. */
    @Column(name = "REPORTES_UTIL_IFT", length = 1)
    private Boolean ReportesUtilIft;
    

    /** Version JPA. */
    @Version
    private long version;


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


	public List<ProvistaSolicitadaNng> getReportesUtilSolicitados() {
		return reportesUtilizacionNumNacionalProvista;
	}


	public void setReportesUtilSolicitados(List<ProvistaSolicitadaNng> reportesUtilSolicitados) {
		reportesUtilizacionNumNacionalProvista = reportesUtilSolicitados;
	}


	public List<ProvistaSolicitadaNng> getReportesUtilizacionNumNacionalProvista() {
		return reportesUtilizacionNumNacionalProvista;
	}


	public void setReportesUtilizacionNumNacionalProvista(
			List<ProvistaSolicitadaNng> reportesUtilizacionNumNacionalProvista) {
		this.reportesUtilizacionNumNacionalProvista = reportesUtilizacionNumNacionalProvista;
	}

    

}
