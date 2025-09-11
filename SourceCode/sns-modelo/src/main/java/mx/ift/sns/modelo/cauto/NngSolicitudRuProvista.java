package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "NNG_SOLICITUD_RU_PROVISTA")
@NamedQuery(name = "NngSolicitudRuProvista.findAll", query = "SELECT s FROM NngSolicitudRuProvista s")
public class NngSolicitudRuProvista implements Serializable {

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
	    
	    

}
