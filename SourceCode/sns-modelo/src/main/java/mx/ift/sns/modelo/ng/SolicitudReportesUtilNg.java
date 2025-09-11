package mx.ift.sns.modelo.ng;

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

/**
 * 
 */
@Entity
@Table(name = "NG_SOLICITUD_REPORTES_UTIL")
@Inheritance(strategy = InheritanceType.JOINED)
//@DiscriminatorValue("31")
@NamedQuery(name = "SolicitudReportesUtilNg.findAll", query = "SELECT s FROM SolicitudReportesUtilNg s")
public class SolicitudReportesUtilNg extends Solicitud implements Serializable {

    /** Serializacion. */
    private static final long serialVersionUID = 1L;
    
    
    /** Relación: Una solicitud de Reportes puede tener muchas solicitude de reportes de uti. */
    @OneToMany(mappedBy = "solicitudReportesUtil", cascade = CascadeType.ALL)
    @PrivateOwned
    private List<ReportesUtilSolicitud> reportesUtilSolicitados;

    /** Indicador de Liberación solicitada por IFT. */
    @Column(name = "REPORTES_UTIL_IFT", length = 1)
    private Boolean ReportesUtilIft;
    

    /** Version JPA. */
    @Version
    private long version;


    /** Constructor, por defecto vacío. */
    public SolicitudReportesUtilNg () {
    }

	public List<ReportesUtilSolicitud> getReportesUtilSolicitados() {
		return reportesUtilSolicitados;
	}

	public void setReportesUtilSolicitados(List<ReportesUtilSolicitud> reportesUtilSolicitados) {
		this.reportesUtilSolicitados = reportesUtilSolicitados;
	}


	public Boolean getReportesUtilIft() {
		return ReportesUtilIft;
	}

	public void setReportesUtilIft(Boolean liberacionIft) {
		this.ReportesUtilIft = liberacionIft;
	}

	public long getVersion() {
		return version;
	}


	public void setVersion(long version) {
		this.version = version;
	}



    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("Solicitud Reportes Util = {");
        builder.append("id: ").append(this.getId()).append(", ");
        if (this.getProveedorSolicitante() != null) {
            builder.append("solicitante: ").append(this.getProveedorSolicitante().getNombreCorto()).append(", ");
        }
        if (this.getEstadoSolicitud().getCodigo() != null) {
            builder.append("estado: ").append(this.getEstadoSolicitud().getDescripcion()).append(", ");
        }
        builder.append("fecha: ").append(this.getFechaSolicitud()).append("}");
        return builder.toString();
    }
}
