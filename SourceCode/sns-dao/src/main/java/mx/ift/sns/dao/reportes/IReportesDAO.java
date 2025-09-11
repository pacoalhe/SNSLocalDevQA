package mx.ift.sns.dao.reportes;

import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.reportes.Reportes;
import mx.ift.sns.modelo.reportes.ReportesPK;

/**
 * Interfaz con la firma de los métodos de la clase ReportesDAO.
 * @author Silvia Esther Miranda Bravo
 */
public interface IReportesDAO extends IBaseDAO<Reportes> {

	/**
	 * Método para obtener un registro por su identificador
	 * @param idReporte Identificador por el que se hace la búsqueda
	 * @return registro encontrado
	 */
	Reportes getReporteById(ReportesPK idReporte);

	/**
	 * Método que busca todos los reportes pertenecientes a un grupo
	 * @param idReporteGrupo Identificador del grupo de reportes
	 * @return registros encontrados
	 */
	List<Reportes> findReporteByIdReporteGrupo(Integer idReporteGrupo);
}
