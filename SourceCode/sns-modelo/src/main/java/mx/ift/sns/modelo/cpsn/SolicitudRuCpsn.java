package mx.ift.sns.modelo.cpsn;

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
@Table(name = "CPSN_SOLICITUD_RU")
@Inheritance(strategy = InheritanceType.JOINED)
//@DiscriminatorValue("36")
@NamedQuery(name = "SolicitudRuCpsn.findAll", query = "SELECT s FROM SolicitudRuCpsn s")
public class SolicitudRuCpsn extends Solicitud implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;
    
    /** Relación: Una solicitud de Reportes puede tener muchas solicitude de reportes de uti. */
    @OneToMany(mappedBy = "solicitudRuCpsn", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<RuSolicitadaCpsn> reportesUtilizacionCpsn;
    
    
    /** Indicador de Liberación solicitada por IFT. */
    @Column(name = "REPORTES_UTIL_IFT", length = 1)
    private Boolean ReportesUtilIft;

    /** Version JPA. */
    @Version
    private long version;

	public List<RuSolicitadaCpsn> getReportesUtilizacionCpsn() {
		return reportesUtilizacionCpsn;
	}


	public void setReportesUtilizacionCpsn(List<RuSolicitadaCpsn> reportesUtilizacionCpsn) {
		this.reportesUtilizacionCpsn = reportesUtilizacionCpsn;
	}


	public Boolean getReportesUtilIft() {
		return ReportesUtilIft;
	}


	public void setReportesUtilIft(Boolean reportesUtilIft) {
		ReportesUtilIft = reportesUtilIft;
	}
    
    

}
