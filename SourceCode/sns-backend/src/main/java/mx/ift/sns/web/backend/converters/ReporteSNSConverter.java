package mx.ift.sns.web.backend.converters;

import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.reportes.Reportes;
import mx.ift.sns.modelo.reportes.ReportesPK;
import mx.ift.sns.negocio.reportes.IReportesSNSService;

/**
 * Clase converter para el tipo de reporte.
 */
@ManagedBean(name = "reporteSNSConverter")
@RequestScoped
public class ReporteSNSConverter implements Converter {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ReporteSNSConverter.class);

    /** Servicio de Reportes. */
    @EJB(mappedName = "ReportesSNSService")
    private IReportesSNSService iReportesService;

	@Override
	public Object getAsObject(FacesContext context, UIComponent component, String value) {

		Reportes reporte = new Reportes();

		if (StringUtils.isNotEmpty(value)) {
			try {
				String[] values = value.split("-");
            	String idReporte = values[0];
                String idReporteGrupo = values[1];
                ReportesPK id = new ReportesPK();
                id.setIdReporte(Integer.valueOf(idReporte));
                id.setIdReporteGrupo(Integer.valueOf(idReporteGrupo));
				reporte = iReportesService.getReporteById(id);
			} catch (Exception e) {
                LOGGER.error("error", e);
            }
		}

		return reporte;
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, Object value) {

		String resultado = "";
		if (value != null) {
			resultado = ((Reportes) value).getId().toString();
		}

		return resultado;
	}
}
