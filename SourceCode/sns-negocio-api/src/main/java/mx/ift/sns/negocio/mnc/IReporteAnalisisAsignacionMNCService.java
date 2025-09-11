package mx.ift.sns.negocio.mnc;

import mx.ift.sns.modelo.pst.Proveedor;

/**
 * Interfaz del servicio del reporte para análisis de la información de MNC del solicitante
 * @author Roberto Shirásago Domínguez
 *
 */
public interface IReporteAnalisisAsignacionMNCService {

	/**
	 * Método para generar el excel/reporte de análisis de la información del solicitante
	 * con respecto a los códigos de red móvil que tiene asignado.
	 * 
	 * @param pstSolicitante
	 * @return
	 * @throws Exception
	 */
	byte[] generarReporteDeAnalisisDeAsignacion(Proveedor pstSolicitante) throws Exception;
			
}
