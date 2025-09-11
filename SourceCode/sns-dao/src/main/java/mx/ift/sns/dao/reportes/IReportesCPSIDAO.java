package mx.ift.sns.dao.reportes;

import java.util.Date;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cpsi.CodigoCPSI;

/**
 * Interfaz con la firma de los métodos de la clase ReportesCPSIDAO.
 * NOTA Se pone como entidad CodigoCPSI por si se ocupa hacer queries con criteria
 * @author Silvia Esther Miranda Bravo
 */
public interface IReportesCPSIDAO extends IBaseDAO<CodigoCPSI> {

	/**
	 * Método para obtener el reporte de CPSI asignados para PST,
	 * en cadena para generar en CSV.
	 * @return Cadena con todos los valores.
	 */
	StringBuilder obtenerReporteCPSIAsignadosParaPST();
	
	/**
	 * Método para obtener el reporte de CPSI asignados para IFT,
	 * en cadena para generar en CSV.
	 * @return Cadena con todos los valores.
	 */
	StringBuilder obtenerReporteCPSIAsignadosParaIFT();

	/**
	 * Método para obtener el reporte de CPSI en reserva,
	 * en cadena para generar en CSV.
	 * @return Cadena con todos los valores.
	 */
	StringBuilder obtenerReporteCPSIEnReserva();
	
	/**
	 * Método para obtener el reporte de CPSI liberados por IFT,
	 * en cadena para generar en CSV.
	 * @return Cadena con todos los valores.
	 */
	StringBuilder obtenerReporteCPSILiberados(Date fechaInicioLiberacion, Date fechaFinLiberacion);

	/**
	 * Método para obtener el reporte de CPSI devueltos por PST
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
