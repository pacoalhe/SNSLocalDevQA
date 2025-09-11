package mx.ift.sns.dao.solicitud.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.solicitud.IClasificacionArchivisticaDao;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;

/**
 * Implementación de los métodos para base de datos de la clasificacion archivistica
 */
@Named
public class ClasificacionArchivisticaDaoImpl extends BaseDAO<ClasificacionArchivistica> implements IClasificacionArchivisticaDao {

	/** Logger de la clase. */
    private static final Logger log = LoggerFactory.getLogger(ClasificacionArchivistica.class);

	@Override
	public ClasificacionArchivistica getClasificacionArchivisticaById(BigDecimal pIdClasificacionArchivistica) {
		return getEntityManager().find(ClasificacionArchivistica.class, pIdClasificacionArchivistica);
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<ClasificacionArchivistica> findAllClasificacionesArchivisticas() {
		return getEntityManager().createQuery("SELECT ca FROM ClasificacionArchivistica ca ORDER BY ca.clasificacion, ca.tramite")
                .getResultList();
	}

	@Override
	public ClasificacionArchivistica getClasificacionArchivisticaByClaveTramite(String claveTramite) {

		StringBuilder sbQuery = new StringBuilder();
        sbQuery.append("SELECT ca FROM ClasificacionArchivistica ca WHERE ca.claveTramite = :claveTramite ");
	
        TypedQuery<ClasificacionArchivistica> tQuery = getEntityManager().createQuery(sbQuery.toString(), ClasificacionArchivistica.class);
        tQuery.setParameter("claveTramite", claveTramite);

        ClasificacionArchivistica clasificacion = null;

        try {
        	clasificacion = tQuery.getSingleResult();
            if (log.isDebugEnabled()) {
                log.debug("Clasificación encontrada: {}", clasificacion);
            }
        } catch (NoResultException nre) {
            if (log.isDebugEnabled()) {
            	log.debug("Clasificación no encontrada. Clave del tramite {}", claveTramite);
            }
        }
		
		return clasificacion;
	}
}
