package mx.ift.sns.negocio.reportes;

import java.io.InputStream;

/**
 * Servicio de reportes de CPSI.
 * @author Roberto Shirasago Domínguez
 */
public interface IReportesNNService {

	/**
	 * Método para obtener el plan nacional de numeración para PST
	 * @return Inputstream con el archivo generado por el cron.
	 */
	InputStream obtenerPlanNacionalNumeracionPST();

	/**
	 * Método para obtener el Plan Nacional de Numeración Consolidado para el Instituto 
	 * (contiene Numeración Nacional y Numeración No Geográfica) 
	 * @return Inputstream con el archivo generado por el cron.
	 */
	InputStream obtenerPlanNacionalConsolidado();
}
