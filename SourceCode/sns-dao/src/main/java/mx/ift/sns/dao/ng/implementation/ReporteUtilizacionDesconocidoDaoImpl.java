package mx.ift.sns.dao.ng.implementation;

import java.util.List;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.ng.IReporteUtilizacionDesconocidoDao;
import mx.ift.sns.modelo.ng.ArchivoDesconocido;

public class ReporteUtilizacionDesconocidoDaoImpl extends BaseDAO<ArchivoDesconocido> implements IReporteUtilizacionDesconocidoDao {

	/** Logger de la clase. */
	private static final Logger LOGGER = LoggerFactory.getLogger(ReporteUtilizacionDesconocidoDaoImpl.class);
	
	@Override
	public List<ArchivoDesconocido> findAllAD() {
		
		List<ArchivoDesconocido> result = null;
		try {
			// Criteria Builder
			CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

			// Query SELECT sl FROM SolicitudRedistribucionNng sl LEFT JOIN
			CriteriaQuery<ArchivoDesconocido> cQueyData = cb.createQuery(ArchivoDesconocido.class);
			Root<ArchivoDesconocido> sl = cQueyData.from(ArchivoDesconocido.class);
				
				cQueyData.orderBy(cb.asc(sl.get("fecha")));
				
				TypedQuery<ArchivoDesconocido> tQueryData = getEntityManager().createQuery(cQueyData);

				result = tQueryData.getResultList();
				
				return result;

		} catch (Exception e) {
			LOGGER.error("Existio un error en el metodo de findAllAD, por la causa de "+e.getCause() +" el mensaje es "+e.getMessage());
		}
		return result;
		
	}

}
