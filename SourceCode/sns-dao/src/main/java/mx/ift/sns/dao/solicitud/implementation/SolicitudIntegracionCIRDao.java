package mx.ift.sns.dao.solicitud.implementation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.persistence.Cacheable;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Fetch;
import javax.persistence.criteria.From;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.ParameterExpression;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.solicitud.ISolicitudIntegracionCIRDao;
import mx.ift.sns.modelo.filtros.FiltroBusqueda;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;

/**
 * Implementación del DAO de la tabla de Solicitud de Integración CIR
 * 
 * @author MAVO
 *
 */
@Cacheable
public class SolicitudIntegracionCIRDao extends BaseDAO<SolicitudIntegracionCIR>
		implements ISolicitudIntegracionCIRDao {

	/** Logger de la clase. */
	private static final Logger logger = LoggerFactory.getLogger(SolicitudIntegracionCIRDao.class);

	public List<SolicitudIntegracionCIR> findAllSolicitudesIntegraBloque(FiltroBusquedaSolicitudes filtros)
			throws Exception {

		// Filtros de Búsqueda
		ArrayList<FiltroBusqueda> pFiltros = filtros.getListaFiltrosSolicitudIntegracion();

		// Si hay que cruzar por varias tablas la paginación falla ya que se haría un
		// distinct sobre el resultado de la paginación y el resultado no sería válido.
		// Por eso, buscamos primero la lista de id's que cuadran y sobre ellos
		// hacemos la paginación para traer la información.

		CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
		CriteriaQuery<SolicitudIntegracionCIR> cQueyData = cb.createQuery(SolicitudIntegracionCIR.class);

		if (pFiltros.isEmpty()) {
			TypedQuery<SolicitudIntegracionCIR> tquery = getEntityManager().createQuery(cQueyData);
			if (filtros.isUsarPaginacion()) {
				tquery.setFirstResult(filtros.getNumeroPagina()).setMaxResults(filtros.getResultadosPagina());
			}
			return tquery.getResultList();
		} else {

			CriteriaQuery<BigDecimal> cQueryIds = cb.createQuery(BigDecimal.class);
			Root<SolicitudIntegracionCIR> sl = cQueyData.from(SolicitudIntegracionCIR.class);
			Join<SolicitudIntegracionCIR, IntegracionCIRSolicitadosNng> ns = sl.join("integracionesSolicitadas",
					JoinType.LEFT);
			Join<SolicitudIntegracionCIR, Oficio> of = sl.join("oficios", JoinType.LEFT);
			

			// WHERE
			Predicate wherePredicate = cb.conjunction();
			for (FiltroBusqueda filtro : pFiltros) {
				Predicate pred = null;
				if (filtro.getPrefijo().equals("sl")) {
					pred = this.getPredicateFromFiltro(filtro, sl, cb);
				} else if (filtro.getPrefijo().equals("ns")) {
					pred = this.getPredicateFromFiltro(filtro, ns, cb);
				} else if (filtro.getPrefijo().equals("of")) {
					pred = this.getPredicateFromFiltro(filtro, of, cb);
				}

				wherePredicate = cb.and(wherePredicate, pred);
			}
			
			EstadoSolicitud estatusConErrores = new EstadoSolicitud();
	        estatusConErrores.setCodigo(EstadoSolicitud.SOLICITUD_CON_ERRORES);
	        Predicate pCe = cb.notEqual(sl.get("estadoSolicitud"),estatusConErrores);
	        wherePredicate = cb.and(wherePredicate, pCe);

	        EstadoSolicitud estatusIniciada = new EstadoSolicitud();
	        estatusIniciada.setCodigo(EstadoSolicitud.SOLICITUD_INICIADA);
	        Predicate pI = cb.notEqual(sl.get("estadoSolicitud"),estatusIniciada);
	        wherePredicate = cb.and(wherePredicate, pI);
			
			// Primero seleccionamos todos los Identificadores de Solicitud que cumplen el
			// WHERE
			cQueryIds.where(wherePredicate).select(sl.<BigDecimal>get("id")).distinct(true);
			cQueryIds.orderBy(cb.asc(sl.get("id")));
			TypedQuery<BigDecimal> tQueryIds = getEntityManager().createQuery(cQueryIds);
			// Lista de Solicitudes que cumplen los criterios de búsqueda.
			List<BigDecimal> listaIds = tQueryIds.getResultList();
			if (!listaIds.isEmpty()) {
				if (filtros.isUsarPaginacion()) {
					// Seleccionamos los Ids de solicitud que entran dentro de la paginación.
					int from = filtros.getNumeroPagina();
					int to = (from + filtros.getResultadosPagina());
					BigDecimal[] idsPaginados = Arrays.copyOfRange(listaIds.toArray(new BigDecimal[listaIds.size()]),
							from, to);
					listaIds = Arrays.asList(idsPaginados);
				}

				// Recogemos la información de las N solicitudes que cumplen el WHERE
				cQueyData.select(sl).distinct(true);
				cQueyData.where(wherePredicate).where(sl.get("id").in(listaIds));
				cQueyData.orderBy(cb.desc(sl.get("id")));
				TypedQuery<SolicitudIntegracionCIR> tQueryData = getEntityManager().createQuery(cQueyData);

				// Hacemos los fecth para mostrar la información de las tablas cruzadas, se haya buscado
	            // algo en ellas o no.
	            tQueryData.setHint("eclipselink.join-fetch", "sl.integracionesSolicitadas");
	            tQueryData.setHint("eclipselink.join-fetch", "sl.oficios");
				
				List<SolicitudIntegracionCIR> result = tQueryData.getResultList();

				if (logger.isDebugEnabled()) {
					StringBuffer sbTraza = new StringBuffer();
					sbTraza.append("Solicitudes encontrados: ").append(result.size());
					sbTraza.append(", paginación: ").append(filtros.isUsarPaginacion());
					if (filtros.isUsarPaginacion()) {
						sbTraza.append(" (Página: ").append(filtros.getNumeroPagina());
						sbTraza.append(", MaxResult: ").append(filtros.getResultadosPagina()).append(")");
					}
					logger.debug(sbTraza.toString());

				}

				return result;
			} else {
				return new ArrayList<SolicitudIntegracionCIR>(1);
			}
		}
	}

	public Integer findAllSolicitudesIntegraBloqueCount(FiltroBusquedaSolicitudes filtros) throws Exception {

		ArrayList<FiltroBusqueda> listaFiltros = filtros.getListaFiltrosSolicitudIntegracion();

		// Query SELECT sl FROM SolicitudAsignacion sl
		CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
		CriteriaQuery<Long> cQuery = cb.createQuery(Long.class);
		Root<SolicitudIntegracionCIR> sl = cQuery.from(SolicitudIntegracionCIR.class);
		Join<SolicitudIntegracionCIR, IntegracionCIRSolicitadosNng> ns = sl.join("integracionesSolicitadas",
				JoinType.LEFT);
		logger.debug("Entra a agregar join para tipo de oficio");
		Join<SolicitudIntegracionCIR, Oficio> of = sl.join("oficios", JoinType.LEFT);

		// WHERE
		Predicate wherePredicate = cb.conjunction();
		for (FiltroBusqueda filtro : listaFiltros) {
			Predicate pred = null;
			if (filtro.getPrefijo().equals("sl")) {
				pred = this.getPredicateFromFiltro(filtro, sl, cb);
			} else if (filtro.getPrefijo().equals("ns")) {
				pred = this.getPredicateFromFiltro(filtro, ns, cb);
			} else if (filtro.getPrefijo().equals("of")) {
				pred = this.getPredicateFromFiltro(filtro, of, cb);
			}

			wherePredicate = cb.and(wherePredicate, pred);
		}

		EstadoSolicitud estatusConErrores = new EstadoSolicitud();
        estatusConErrores.setCodigo(EstadoSolicitud.SOLICITUD_CON_ERRORES);
        Predicate pCe = cb.notEqual(sl.get("estadoSolicitud"),estatusConErrores);
        wherePredicate = cb.and(wherePredicate, pCe);

        EstadoSolicitud estatusIniciada = new EstadoSolicitud();
        estatusIniciada.setCodigo(EstadoSolicitud.SOLICITUD_INICIADA);
        Predicate pI = cb.notEqual(sl.get("estadoSolicitud"),estatusIniciada);
        wherePredicate = cb.and(wherePredicate, pI);

		cQuery.where(wherePredicate);

		TypedQuery<Long> tQuery = getEntityManager().createQuery(cQuery.select(cb.countDistinct(sl)));
		int rowCount = tQuery.getSingleResult().intValue();

		if (logger.isDebugEnabled()) {
			logger.debug("Solicitudes contadas: " + rowCount);
		}

		return rowCount;
	}

	/**
	 * Traduce un filtro a un Predicado de CriteriaQuery.
	 * 
	 * @param pFiltro          Información del Filtro
	 * @param pFrom            Tabla a la que se aplica el filtro
	 * @param pCriteriaBuilder CriteriaBuilder en uso
	 * @return Predicate
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	private Predicate getPredicateFromFiltro(FiltroBusqueda pFiltro, From pFrom, CriteriaBuilder pCriteriaBuilder) {
		if (pFiltro.getClase().equals(Date.class)) {
			Path<Date> comparableDate = pFrom.get(pFiltro.getCampo());
			if (pFiltro.isFechaDesde()) {
				return pCriteriaBuilder.greaterThanOrEqualTo(comparableDate, (java.util.Date) pFiltro.getValor());
			} else if (pFiltro.isFechaHasta()) {
				return pCriteriaBuilder.lessThan(comparableDate, (java.util.Date) pFiltro.getValor());
			} else {
				return pCriteriaBuilder.equal(comparableDate, pFiltro.getValor());
			}
		} else {
			return pCriteriaBuilder.equal(pFrom.get(pFiltro.getCampo()), pFiltro.getValor());
		}
	}

	@SuppressWarnings("unused")
	@Override
	public SolicitudIntegracionCIR getSolicitudCambioIdoBloqueEagerLoad(SolicitudIntegracionCIR pSolicitud)
			throws Exception {

		// Select SL From SolicitudAsignacionNng
		CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
		CriteriaQuery<SolicitudIntegracionCIR> cQuery = criteriaBuilder.createQuery(SolicitudIntegracionCIR.class);

		// Left Join
		Root<SolicitudIntegracionCIR> sl = cQuery.from(SolicitudIntegracionCIR.class);
		Fetch<SolicitudIntegracionCIR, IntegracionCIRSolicitadosNng> fetchNumSol = sl.fetch("integracionesSolicitadas",
				JoinType.LEFT);

		Fetch<SolicitudIntegracionCIR, Oficio> fetchOfi = sl.fetch("oficios", JoinType.LEFT);

		// Where
		ParameterExpression<BigDecimal> idSol = criteriaBuilder.parameter(BigDecimal.class);
		cQuery.where(criteriaBuilder.equal(sl.get("id"), idSol)).distinct(true);

		TypedQuery<SolicitudIntegracionCIR> typedQuery = getEntityManager().createQuery(cQuery.select(sl));
		typedQuery.setParameter(idSol, pSolicitud.getId());

		List<SolicitudIntegracionCIR> results = typedQuery.getResultList();
		return results.get(0);

	}
}
