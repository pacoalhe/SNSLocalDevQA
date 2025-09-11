package mx.ift.sns.negocio.reportes;

import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import mx.ift.sns.dao.reportes.IReportesDAO;
import mx.ift.sns.dao.reportes.IReportesGrupoDAO;
import mx.ift.sns.modelo.reportes.Reportes;
import mx.ift.sns.modelo.reportes.ReportesGrupo;
import mx.ift.sns.modelo.reportes.ReportesPK;

/**
 * Implementación del servicio de Reportes del SNS.
 * @author Silvia Esther Miranda Bravo
 */
@Stateless(name = "ReportesSNSService", mappedName = "ReportesSNSService")
@Remote(IReportesSNSService.class)
public class ReportesSNSService implements IReportesSNSService {

	/** DAO Grupo de reportes. */
    @Inject
	private IReportesGrupoDAO reportesGrupoDAO;

    /** DAO reportes. */
    @Inject
    private IReportesDAO reportesDAO;

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public List<ReportesGrupo> findAllReportesGrupo() {
		return reportesGrupoDAO.findAllReportesGrupo();
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public ReportesGrupo getTipoReporteById(Integer idTipoReporte) {
		return reportesGrupoDAO.getTipoReporteById(idTipoReporte);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public Reportes getReporteById(ReportesPK idReporte) {
		return reportesDAO.getReporteById(idReporte);
	}

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public List<Reportes> findReporteByIdReporteGrupo(Integer idReporteGrupo) {
		return reportesDAO.findReporteByIdReporteGrupo(idReporteGrupo);
	}
}
