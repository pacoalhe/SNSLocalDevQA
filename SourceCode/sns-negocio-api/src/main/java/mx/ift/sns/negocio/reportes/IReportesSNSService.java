package mx.ift.sns.negocio.reportes;

import java.util.List;

import mx.ift.sns.modelo.reportes.Reportes;
import mx.ift.sns.modelo.reportes.ReportesGrupo;
import mx.ift.sns.modelo.reportes.ReportesPK;

/**
 * Servicio de reportes del SNS.
 * @author Sivia Esther Miranda Bravo
 */
public interface IReportesSNSService {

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
