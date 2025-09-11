package mx.ift.sns.dao.reportes;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.ng.RangoSerie;

/**
 * Interfaz con la firma de los métodos de la clase ReportesNNDAOImpl.
 * NOTA Se pone como entidad RangoSerie por si se ocupa hacer queries con criteria
 * @author Roberto Shirásago Domínguez
 */
public interface IReportesNNDAO extends IBaseDAO<RangoSerie> {

	/**
	 * Método para obtener el Plan Nacional de Numeración para PST,
	 * en cadena para generar en formato CSV.
	 * @return Cadena con todos los valores.
	 */
	StringBuilder obtenerPlanNacionalNumeracionPST();
}
