package mx.ift.sns.web.backend.reportes;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

import mx.ift.sns.modelo.reportes.Reportes;
import mx.ift.sns.modelo.reportes.ReportesGrupo;
import mx.ift.sns.modelo.reportes.filtros.FiltrosCPSI;
import mx.ift.sns.negocio.reportes.IReportesCPSIService;
import mx.ift.sns.negocio.reportes.IReportesNNService;
import mx.ift.sns.negocio.reportes.IReportesSNSService;

/** Clase de soporte para el reporteador de NG por fechas. */
@ManagedBean(name = "reportesSNSBean")
@ViewScoped
public class ReportesSNSBean implements Serializable, IReportesSNSConstantes {

	/** Serialización. */
	private static final long serialVersionUID = -8786189742049110458L;
    
    /** Lista del grupo de reportes. */
    private List<ReportesGrupo> listaReportesGrupo;

    /** Tipo de reporte seleccionado */
    private ReportesGrupo tipoReporteSeleccionado;

    /** Lista de reportes. */
    private List<Reportes> listaReportes;

    /** Reporte seleccionado */
    private Reportes reporteSeleccionado;

    /** Filtros para los reportes de CPSI */
    private FiltrosCPSI filtrosCPSI;


    /** Servicio de Reportes. */
    @EJB(mappedName = "ReportesSNSService")
    private IReportesSNSService iReportesService;

    /** Servicio de Reportes de CPSI. */
    @EJB(mappedName = "ReportesCPSIService")
    private IReportesCPSIService iReportesCPSIService;

    /** Servicio de Reportes de NN. */
    @EJB(mappedName = "ReportesNNService")
    private IReportesNNService iReportesNNService;


    /**
     * Iniciamos variables y listas que van de inicio
     * @throws Exception error en inicio
     **/
    @PostConstruct
    public void init() throws Exception {

    	this.listaReportesGrupo = iReportesService.findAllReportesGrupo();
    	this.listaReportes = new ArrayList<Reportes>();
    	this.tipoReporteSeleccionado = null;
    	this.reporteSeleccionado = null;

    	this.inicializarFiltros();
    }

    /** Método que inicializa los objetos de los filtros */
    private void inicializarFiltros() {

    	this.filtrosCPSI = new FiltrosCPSI();
    }

    /** Método que se manda llamar al seleccionar un tipo de reporte */
    public void cargarReportes() {
    	
    	if (tipoReporteSeleccionado != null) {
    		this.listaReportes = iReportesService.findReporteByIdReporteGrupo(tipoReporteSeleccionado.getIdReporteGrupo());
    	} else {
    		this.listaReportes = new ArrayList<Reportes>();
    		this.reporteSeleccionado = null;
    	}
    }

    /** Método que se manda llamar al seleccionar un reporte especifico */
    public void generarFuncionalidadReporteSeleccionado() {
    	
    	//Inicializamos objetos de filtros
    	this.inicializarFiltros();

    	//Inicializamos atributos de los filtros
    	switch (tipoReporteSeleccionado.getIdReporteGrupo()) {

			case TIPO_REPORTE_CPSI:
				
				switch (reporteSeleccionado.getId().getIdReporte()) {
				
					case CPSI_REPORTE_CPSI_LIBERADOS:
						this.filtrosCPSI.setRenderedFiltrosCPSI(true);
						this.getFiltrosCPSI().setRenderedFechaInicioLiberacion(true);
						this.getFiltrosCPSI().setRenderedFechaFinLiberacion(true);
						break;
				}

				break;
    	}
    }
    
    /** Método que generara el reporte */
    public StreamedContent getReporteSNS() throws Exception {

    	InputStream stream = this.getFile();
    	
    	if (reporteSeleccionado.getFormatoReporte().equalsIgnoreCase(Reportes.FORMATO_CSV)) {

    		return generaReporteCsv(stream);

    	} else if (reporteSeleccionado.getFormatoReporte().equalsIgnoreCase(Reportes.FORMATO_ZIP)) {

    		return generaReporteZip(stream);
    	}

    	return null;
    }

    /** Método que genera los reportes en CSV */
	private StreamedContent generaReporteCsv(InputStream csvFile) {

    	Calendar fechaActual = Calendar.getInstance();
    	String nombreDocumento = reporteSeleccionado.getNombreDocumentoDescarga();
    	nombreDocumento = nombreDocumento.concat("_").concat(Integer.toString(fechaActual.get(Calendar.DAY_OF_MONTH)))
                			.concat(Integer.toString(fechaActual.get(Calendar.MONTH) + 1))
                			.concat(Integer.toString(fechaActual.get(Calendar.YEAR)));
    	nombreDocumento = nombreDocumento.concat(".csv");
    	
    	return new DefaultStreamedContent(csvFile, "text/csv; charset=UTF-8", nombreDocumento);
    }
    
	/** Método que genera los reportes en ZIP */
	private StreamedContent generaReporteZip(InputStream zipFile) {

		StringBuffer docName = new StringBuffer();
		docName.append(reporteSeleccionado.getNombreDocumentoDescarga() + ".zip");
		String wordMimeType = "application/zip";
		return new DefaultStreamedContent(zipFile, wordMimeType, docName.toString());
	}
    
    /** Método para obtener el contenido como un InputStream */
    private InputStream getFile() {

    	StringBuilder csvContent = null;

    	switch (tipoReporteSeleccionado.getIdReporteGrupo()) {

    		case TIPO_REPORTE_NN:
                    
                switch (reporteSeleccionado.getId().getIdReporte()) {

                	case NN_PLAN_NACIONAL_NUMERACION_PST:
                		return iReportesNNService.obtenerPlanNacionalNumeracionPST();

                	case NN_NNG_PLAN_NACIONAL_NUMERACION_CONSOLIDADO:
                		return iReportesNNService.obtenerPlanNacionalConsolidado();
                }
                            
            break;

    		case TIPO_REPORTE_CPSI:

				switch (reporteSeleccionado.getId().getIdReporte()) {

					case CPSI_REPORTE_ASIGNADOS_PST:
						csvContent = iReportesCPSIService.obtenerReporteCPSIAsignadosParaPST();
						break;

					case CPSI_REPORTE_ASIGNADOS_IFT:
						csvContent = iReportesCPSIService.obtenerReporteCPSIAsignadosParaIFT();
						break;

					case CPSI_REPORTE_CPSI_EN_RESERVA:
						csvContent = iReportesCPSIService.obtenerReporteCPSIEnReserva();
						break;

					case CPSI_REPORTE_CPSI_LIBERADOS:
						csvContent = iReportesCPSIService.obtenerReporteCPSILiberados(
								filtrosCPSI.getFechaInicioLiberacion(),filtrosCPSI.getFechaFinLiberacion());
						break;

					case CPSI_REPORTE_CPSI_DEVUELTOS_PST:
						csvContent = iReportesCPSIService.obtenerReporteCPSIDevueltosPST();
						break;

					case CPSI_REPORTE_PENDIENTES_DEVOLUCION:
						csvContent = iReportesCPSIService.obtenerReporteCPSIPendienteDevolucion();
						break;

					case CPSI_REPORTE_PENDIENTES_CESION:
						csvContent = iReportesCPSIService.obtenerReporteCPSIPendienteCesion();
						break;
				}

			break;
		}

        return new ByteArrayInputStream(csvContent.toString().getBytes(StandardCharsets.UTF_8));
    }

	/**
	 * @return the listaReportesGrupo
	 */
	public List<ReportesGrupo> getListaReportesGrupo() {
		return listaReportesGrupo;
	}

	/**
	 * @return the tipoReporteSeleccionado
	 */
	public ReportesGrupo getTipoReporteSeleccionado() {
		return tipoReporteSeleccionado;
	}

	/**
	 * @param tipoReporteSeleccionado the tipoReporteSeleccionado to set
	 */
	public void setTipoReporteSeleccionado(ReportesGrupo tipoReporteSeleccionado) {
		this.tipoReporteSeleccionado = tipoReporteSeleccionado;
	}

	/**
	 * @return the reporteSeleccionado
	 */
	public Reportes getReporteSeleccionado() {
		return reporteSeleccionado;
	}

	/**
	 * @param reporteSeleccionado the reporteSeleccionado to set
	 */
	public void setReporteSeleccionado(Reportes reporteSeleccionado) {
		this.reporteSeleccionado = reporteSeleccionado;
	}

	/**
	 * @return the listaReportes
	 */
	public List<Reportes> getListaReportes() {
		return listaReportes;
	}

	/**
	 * @return the filtrosCPSI
	 */
	public FiltrosCPSI getFiltrosCPSI() {
		return filtrosCPSI;
	}

	/**
	 * @param filtrosCPSI the filtrosCPSI to set
	 */
	public void setFiltrosCPSI(FiltrosCPSI filtrosCPSI) {
		this.filtrosCPSI = filtrosCPSI;
	}

}
