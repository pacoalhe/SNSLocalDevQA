package mx.ift.sns.dao.reportes;

import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.reportes.ReportesGrupo;

/**
 * Interfaz con la firma de los métodos de la clase ReportesGrupoDAO.
 * @author Silvia Esther Miranda Bravo
 */
public interface IReportesGrupoDAO extends IBaseDAO<ReportesGrupo> {

	/**
	 * Método para buscar todos los registros del catálogo
	 * 
	 * @return registros encontrados
	 */
	List<ReportesGrupo> findAllReportesGrupo();

	/**
	 * Método para obtener tipo de reporte
	 * 
	 * @param idTipoReporte: identificador del registro que se va a obtener
	 * @return registro encotrado
	 */
	ReportesGrupo getTipoReporteById(Integer idTipoReporte);
}
