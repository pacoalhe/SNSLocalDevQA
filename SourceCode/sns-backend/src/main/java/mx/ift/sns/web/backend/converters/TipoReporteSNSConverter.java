package mx.ift.sns.web.backend.converters;

import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.reportes.ReportesGrupo;
import mx.ift.sns.negocio.reportes.IReportesSNSService;

/**
 * Clase converter para el tipo de reporte.
 */
@ManagedBean(name = "tipoReporteSNSConverter")
@RequestScoped
public class TipoReporteSNSConverter implements Converter {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(TipoReporteSNSConverter.class);

    /** Servicio de Reportes. */
    @EJB(mappedName = "ReportesSNSService")
    private IReportesSNSService iReportesService;
    
	@Override
	public Object getAsObject(FacesContext context, UIComponent component, String value) {

		ReportesGrupo tipoReporte = new ReportesGrupo();

		if (!value.isEmpty()) {
			try {
				tipoReporte = iReportesService.getTipoReporteById(Integer.valueOf(value));
			} catch (Exception e) {
                LOGGER.error("error", e);
            }
		}

		return tipoReporte;
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, Object value) throws ConverterException {

		String resultado = "";
		if (value != null) {
			resultado = ((ReportesGrupo) value).getIdReporteGrupo().toString();
		}

		return resultado;
	}

}
