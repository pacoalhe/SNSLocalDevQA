package mx.ift.sns.negocio.reportes;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.pnn.Plan;
import mx.ift.sns.modelo.pnn.TipoPlan;
import mx.ift.sns.negocio.IConsultaPublicaFacade;

/**
 * Implementación del servicio de Reportes de NN.
 * @author Roberto Shirásago Domínguez
 */
@Stateless(name = "ReportesNNService", mappedName = "ReportesNNService")
@Remote(IReportesNNService.class)
public class ReportesNNService implements IReportesNNService {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ReportesNNService.class);

	/** Servicio de Busqueda Publica. */
	@EJB(mappedName = "ConsultaPublicaFacade")
    private IConsultaPublicaFacade ngPublicService;
	
	@Override
	public InputStream obtenerPlanNacionalNumeracionPST() {
		
		Plan planPublico = ngPublicService.getPlanByTipo(TipoPlan.TIPO_PLAN_NG_PUBLICO);
		if (planPublico != null) {
			
			InputStream stream = new ByteArrayInputStream(planPublico.getFichero());
			return stream;
			
		} else {
			if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("No existe achivo para la descarga");
            }
		}
		
		return null;
	}

	@Override
	public InputStream obtenerPlanNacionalConsolidado() {

		Plan planPublico = ngPublicService.getPlanByTipo(TipoPlan.TIPO_PLAN_CONSOLIDADO);
		if (planPublico != null) {
			
			InputStream stream = new ByteArrayInputStream(planPublico.getFichero());
			return stream;
			
		} else {
			if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("No existe achivo para la descarga");
            }
		}
		
		return null;
	}
}
