package mx.ift.sns.dao.reportes.implementation;

import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.reportes.IReportesDAO;
import mx.ift.sns.modelo.reportes.Reportes;
import mx.ift.sns.modelo.reportes.ReportesPK;

/**
 * Implementación de los métodos para base de datos de los reportes
 * @author Silvia Esther Miranda Bravo
 */
@Named
public class ReportesDAO extends BaseDAO<Reportes> implements IReportesDAO {

	/** Logger de la clase. */
    private static final Logger log = LoggerFactory.getLogger(ReportesDAO.class);

    @Override
    public Reportes getReporteById(ReportesPK idReporte) {
    	return getEntityManager().find(Reportes.class, idReporte);
    }

    public List<Reportes> findReporteByIdReporteGrupo(Integer idReporteGrupo) {

    	String query = "SELECT rg FROM Reportes rg WHERE rg.grupo.idReporteGrupo = :idReporteGrupo ";

    	TypedQuery<Reportes> tQuery = getEntityManager().createQuery(query.toString(), Reportes.class);
    	tQuery.setParameter("idReporteGrupo", idReporteGrupo);

    	List<Reportes> reportes = null;

    	try {
    		reportes = tQuery.getResultList();
            if (log.isDebugEnabled()) {
                log.debug("Reportes encontrados: {}", reportes.size());
            }
    	} catch (NoResultException nre) {
            if (log.isDebugEnabled()) {
            	log.debug("Reportes no encontrados. tamaño {}, ", reportes.size());
            }
        }
    	
    	return reportes;
    }
}
