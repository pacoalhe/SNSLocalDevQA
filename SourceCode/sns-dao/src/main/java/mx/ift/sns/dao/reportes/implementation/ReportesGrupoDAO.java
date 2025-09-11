package mx.ift.sns.dao.reportes.implementation;

import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.reportes.IReportesGrupoDAO;
import mx.ift.sns.modelo.reportes.ReportesGrupo;

/**
 * Implementación de los métodos para base de datos de los reportes
 * @author Silvia Esther Miranda Bravo
 */
@Named
public class ReportesGrupoDAO extends BaseDAO<ReportesGrupo> implements IReportesGrupoDAO {

	/** Logger de la clase. */
    private static final Logger log = LoggerFactory.getLogger(ReportesGrupoDAO.class);

    @Override
	public List<ReportesGrupo> findAllReportesGrupo() {

		String query = "SELECT rg FROM ReportesGrupo rg ORDER BY rg.idReporteGrupo ";

		TypedQuery<ReportesGrupo> tQuery = getEntityManager().createQuery(query, ReportesGrupo.class);
		
		List<ReportesGrupo> grupos = null;
		
		try {
			grupos = tQuery.getResultList();
            if (log.isDebugEnabled()) {
                log.debug("Grupos reportes encontrados: {}", grupos.size());
            }
        } catch (NoResultException nre) {
            if (log.isDebugEnabled()) {
            	log.debug("Grupos reportes no encontrado. tamaño {}", grupos.size());
            }
        }
		
		return grupos;
	}

    @Override
    public ReportesGrupo getTipoReporteById(Integer idTipoReporte) {
    	return getEntityManager().find(ReportesGrupo.class, idTipoReporte);
    }
}
