package mx.ift.sns.web.backend.ng.reporteUtilizacion;

import java.io.Serializable;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import mx.ift.sns.modelo.ng.ArchivoDesconocido;
import mx.ift.sns.negocio.ng.IReporteUtilizacionGeograficaNnService;
import mx.ift.sns.web.backend.ng.reporteUtilizacion.numerosNacionales.GeneralesReporteUtilizacionNnTab;

/** Bean asociado a los trámites de Asignación de CPSI. */
@ManagedBean(name = "consultaArchivoDesconocidoBean")
@ViewScoped
public class ConsultaArchivoDesconocidoBean implements Serializable{

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

    @EJB(mappedName = "ReporteUtilizacionGeograficaNnService")
    private IReporteUtilizacionGeograficaNnService nnFacade;
    
    private List<ArchivoDesconocido> listReporteDesc;

    @PostConstruct
    public void init() {
    	listReporteDesc = nnFacade.findAllReporteDesc();
    }

//	public ConsultaArchivoDesconocidoBean(IReporteUtilizacionGeograficaNnService pNngFacade) {
//		// Asociamos el Facade de servicios
//		 nngFacade = pNngFacade;
//		 listReporteDesc = nngFacade.findAllReporteDesc();
//	}
	
	public void cargaDatos(){
		
	}

	
	public IReporteUtilizacionGeograficaNnService getNnFacade() {
		return nnFacade;
	}

	public void setNnFacade(IReporteUtilizacionGeograficaNnService nnFacade) {
		this.nnFacade = nnFacade;
	}

	public List<ArchivoDesconocido> getListReporteDesc() {
		return listReporteDesc;
	}

	public void setListReporteDesc(List<ArchivoDesconocido> listReporteDesc) {
		this.listReporteDesc = listReporteDesc;
	}
	
	
	
}
