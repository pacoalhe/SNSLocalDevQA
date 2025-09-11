package mx.ift.sns.negocio.reportes;

import java.util.Date;

/**
 * Servicio de reportes de CPSI.
 * @author Sivia Esther Miranda Bravo
 */
public interface IReportesCPSIService {

	/**
	 * Método para obtener el reporte de Reporte de CPSI asignados para PST,
	 * en cadena para generar en CSV.
	 * @return Cadena con todos los valores.
	 */
	StringBuilder obtenerReporteCPSIAsignadosParaPST();

	/**
	 * Método para obtener el reporte de Reporte de CPSI asignados para IFT,
	 * en cadena para generar en CSV.
	 * @return Cadena con todos los valores.
	 */
	StringBuilder obtenerReporteCPSIAsignadosParaIFT();

	/**
	 * Método para obtener el reporte de Reporte de CPSI en reserva,
	 * en cadena para generar en CSV.
	 * @return Cadena con todos los valores.
	 */
	StringBuilder obtenerReporteCPSIEnReserva();

	/**
	 * Método para obtener el reporte de Reporte de CPSI liberados por el Instituto,
	 * en cadena para generar en CSV.
	 * @return Cadena con todos los valores.
	 */
	StringBuilder obtenerReporteCPSILiberados(Date fechaInicioLiberacion, Date fechaFinLiberacion);

	/**
	 * Método para obtener el reporte de Reporte de CPSI devueltos por los PST
	 * @return Cadena con todos los valores.
	 */
	StringBuilder obtenerReporteCPSIDevueltosPST();

	/**
	 * Método para obtener el reporte de CPSI pendiente de devolución
	 * @return Cadena con todos los valores.
	 */
	StringBuilder obtenerReporteCPSIPendienteDevolucion();

	/**
	 * Método para obtener el reporte de CPSI pendiente de cesión
	 * @return Cadena con todos los valores.
	 */
	StringBuilder obtenerReporteCPSIPendienteCesion();
}
