package mx.ift.sns.dao.nng.implementation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.inject.Named;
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
import mx.ift.sns.dao.nng.ISolicitudLiberacionNngDao;
import mx.ift.sns.modelo.filtros.FiltroBusqueda;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.nng.LiberacionSolicitadaNng;
import mx.ift.sns.modelo.nng.SolicitudCesionNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionNng;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

/**
 * Clase que implementa la interfaz de solicitudes de liberación no geográfica.
 */
@Named
public class SolicitudLiberacionNngDaoImpl extends BaseDAO<SolicitudLiberacionNng>
        implements ISolicitudLiberacionNngDao {

	/**
     * Traduce un filtro a un Predicado de CriteriaQuery.
     * @param pFiltro Información del Filtro
     * @param pFrom Tabla a la que se aplica el filtro
     * @param pCriteriaBuilder CriteriaBuilder en uso
     * @return Predicate
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private Predicate getPredicateFromFiltro(FiltroBusqueda pFiltro, From pFrom, CriteriaBuilder pCriteriaBuilder) {

        if (pFiltro.getClase().equals(Date.class)) {
            Path<Date> comparableDate = pFrom.get(pFiltro.getCampo());
            if (pFiltro.isFechaDesde()) {
                return pCriteriaBuilder.greaterThanOrEqualTo(comparableDate, (java.util.Date) pFiltro.getValor());
            } else if (pFiltro.isFechaHasta()) {
                return pCriteriaBuilder.lessThan(comparableDate, (java.util.Date) pFiltro.getValor());
            } else {
                return pCriteriaBuilder.equal(comparableDate, (java.util.Date) pFiltro.getValor());
            }
        } else {
        	
        	if (pFiltro.isLike()) {
        		return pCriteriaBuilder.like(pFrom.get(pFiltro.getCampo()), "%"+pFiltro.getValor().toString()+"%");
        	} else {
        		return pCriteriaBuilder.equal(pFrom.get(pFiltro.getCampo()), pFiltro.getValor());
        	}
        }
    }

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudLiberacionNngDaoImpl.class);

    @Override
    public List<SolicitudLiberacionNng> findAllSolicitudesLiberacion() {

        String consulta = "SELECT sl FROM SolicitudLiberacionNng sl";
        TypedQuery<SolicitudLiberacionNng> query = getEntityManager()
                .createQuery(consulta, SolicitudLiberacionNng.class);
        List<SolicitudLiberacionNng> retult = query.getResultList();

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Solicitudes NNG encontradas: " + retult.size());
        }

        return retult;
    }

    @Override
    public List<SolicitudLiberacionNng> findAllSolicitudesLiberacion(FiltroBusquedaSolicitudes pFiltrosSolicitud) {

        // Filtros de Búsqueda
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudLiberacionNng();

        // Criteria Builder
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

        // Query SELECT sl FROM SolicitudLiberacionNng sl LEFT JOIN LiberacionSolicitadaNng ls
        CriteriaQuery<SolicitudLiberacionNng> cQueyData = cb.createQuery(SolicitudLiberacionNng.class);
        CriteriaQuery<BigDecimal> cQueryIds = cb.createQuery(BigDecimal.class);
        Root<SolicitudLiberacionNng> sl = cQueyData.from(SolicitudLiberacionNng.class);
        Join<SolicitudLiberacionNng, LiberacionSolicitadaNng> ls =
                sl.join("liberacionesSolicitadas", JoinType.LEFT);
        Join<SolicitudCesionNng, Oficio> of = sl.join("oficios", JoinType.LEFT);

        // WHERE
        Predicate wherePredicate = cb.conjunction();
        for (FiltroBusqueda filtro : filtros) {
            Predicate pred = null;
            if (filtro.getPrefijo().equals("sl")) {
                pred = this.getPredicateFromFiltro(filtro, sl, cb);
            } else if (filtro.getPrefijo().equals("of")) {
                pred = this.getPredicateFromFiltro(filtro, of, cb);
            } else {
                pred = this.getPredicateFromFiltro(filtro, ls, cb);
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


        // Si hay que cruzar por varias tablas la paginación falla ya que se haría un
        // distinct sobre el resultado de la paginación y el resultado no sería válido.
        // Por eso, buscamos primero la lista de id's que cuadran y sobre ellos
        // hacemos la paginación para traer la información.

        // Primero seleccionamos todos los Identificadores de Solicitud que cumplen el WHERE
        cQueryIds.where(wherePredicate).select(sl.<BigDecimal> get("id")).distinct(true);
        cQueryIds.orderBy(cb.asc(sl.get("id")));
        TypedQuery<BigDecimal> tQueryIds = getEntityManager().createQuery(cQueryIds);

        // Lista de Solicitudes que cumplen los criterios de búsqueda.
        List<BigDecimal> listaIds = tQueryIds.getResultList();

        if (!listaIds.isEmpty()) {
            if (pFiltrosSolicitud.isUsarPaginacion()) {
                // Seleccionamos los Ids de solicitud que entran dentro de la paginación.
                int from = pFiltrosSolicitud.getNumeroPagina();
                int to = (from + pFiltrosSolicitud.getResultadosPagina());
                BigDecimal[] idsPaginados = Arrays.copyOfRange(
                        listaIds.toArray(new BigDecimal[listaIds.size()]), from, to);
                listaIds = Arrays.asList(idsPaginados);
            }

            // Recogemos la información de las N solicitudes que cumplen el WHERE
            cQueyData.select(sl).distinct(true);
            cQueyData.where(wherePredicate).where(sl.get("id").in(listaIds));
            cQueyData.orderBy(cb.asc(sl.get("id")));
            TypedQuery<SolicitudLiberacionNng> tQueryData = getEntityManager().createQuery(cQueyData);

            // Hacemos los fecth para mostrar la información de las tablas cruzadas, se haya buscado
            // algo en ellas o no.
            tQueryData.setHint("eclipselink.join-fetch", "sl.liberacionesSolicitadas");
            tQueryData.setHint("eclipselink.join-fetch", "sl.oficios");

            List<SolicitudLiberacionNng> result = tQueryData.getResultList();
            if (LOGGER.isDebugEnabled()) {
                StringBuffer sbTraza = new StringBuffer();
                sbTraza.append("Solicitudes NNG encontradas: ").append(result.size());
                sbTraza.append(", paginación: ").append(pFiltrosSolicitud.isUsarPaginacion());
                if (pFiltrosSolicitud.isUsarPaginacion()) {
                    sbTraza.append(" (Página: ").append(pFiltrosSolicitud.getNumeroPagina());
                    sbTraza.append(", MaxResult: ").append(pFiltrosSolicitud.getResultadosPagina()).append(")");
                }
                LOGGER.debug(sbTraza.toString());
            }

            return result;
        } else {
            // Lista vacía.
            return new ArrayList<SolicitudLiberacionNng>(1);
        }
    }

    @Override
    public int findAllSolicitudesLiberacionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
        // Filtros de Búsqueda
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudLiberacionNng();

        // Query SELECT sl FROM SolicitudLiberacionNng sl LEFT JOIN LiberacionSolicitadaNng ls
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<Long> cQuery = cb.createQuery(Long.class);
        Root<SolicitudLiberacionNng> sl = cQuery.from(SolicitudLiberacionNng.class);
        Join<SolicitudLiberacionNng, LiberacionSolicitadaNng> ls = sl.join("liberacionesSolicitadas", JoinType.LEFT);
        Join<SolicitudLiberacionNng, Oficio> of = sl.join("oficios", JoinType.LEFT);
        
        // WHERE
        Predicate wherePredicate = cb.conjunction();
        for (FiltroBusqueda filtro : filtros) {
            Predicate pred = null;
            if (filtro.getPrefijo().equals("sl")) {
                pred = this.getPredicateFromFiltro(filtro, sl, cb);
            } else if(filtro.getPrefijo().equals("of")) {
           	 	pred = this.getPredicateFromFiltro(filtro, of, cb);
            } else {
                pred = this.getPredicateFromFiltro(filtro, ls, cb);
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

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Solicitudes NNG contadas: " + rowCount);
        }

        return rowCount;
    }

    @Override
    public SolicitudLiberacionNng getSolicitudLiberacionById(BigDecimal pConsecutivo) {
        return getEntityManager().find(SolicitudLiberacionNng.class, pConsecutivo);
    }

    @SuppressWarnings("unused")
    @Override
    public SolicitudLiberacionNng getSolicitudLiberacionEagerLoad(SolicitudLiberacionNng pSolicitud) {
        // Select SL From SolicitudLiberacionNng
        CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<SolicitudLiberacionNng> cQuery = criteriaBuilder.createQuery(SolicitudLiberacionNng.class);

        // Left Join
        Root<SolicitudLiberacionNng> sl = cQuery.from(SolicitudLiberacionNng.class);
        Fetch<SolicitudLiberacionNng, LiberacionSolicitadaNng> joinLibSol =
                sl.fetch("liberacionesSolicitadas", JoinType.LEFT);
        Fetch<SolicitudLiberacionNng, Oficio> fetchOfi = sl.fetch("oficios", JoinType.LEFT);

        // Where
        ParameterExpression<BigDecimal> idSol = criteriaBuilder.parameter(BigDecimal.class);
        cQuery.where(criteriaBuilder.equal(sl.get("id"), idSol)).distinct(true);

        TypedQuery<SolicitudLiberacionNng> typedQuery = getEntityManager().createQuery(cQuery.select(sl));
        typedQuery.setParameter(idSol, pSolicitud.getId());

        // Distinct = true
        SolicitudLiberacionNng solicitud = typedQuery.getSingleResult();
        getEntityManager().refresh(solicitud);

        return solicitud;
    }
}
