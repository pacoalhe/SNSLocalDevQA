package mx.ift.sns.dao.ng.implementation;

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
import mx.ift.sns.dao.ng.ISolicitudLiberacionNgDao;
import mx.ift.sns.modelo.filtros.FiltroBusqueda;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.ng.Liberacion;
import mx.ift.sns.modelo.ng.LiberacionSolicitadaNg;
import mx.ift.sns.modelo.ng.SolicitudLiberacionNg;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

/**
 * Clase que implementa la interfaz de solicitudes de liberación.
 */
@Named
public class SolicitudLiberacionNgDaoImpl extends BaseDAO<SolicitudLiberacionNg> implements ISolicitudLiberacionNgDao {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudLiberacionNgDaoImpl.class);

    /**
     * Traduce un filtro a un Predicado de CriteriaQuery.
     * @param pFiltro Información del Filtro
     * @param pFrom Tabla a la que se aplica el filtro
     * @param pCriteriaBuilder CriteriaBuilder en uso
     * @param queryPrincipal Objeto con el query principal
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
        	if (pFiltro.isZonaExiste()) {
        		return pCriteriaBuilder.equal(pCriteriaBuilder.substring(pFrom.get(pFiltro.getCampo()), 0, 1), pFiltro.getValor());
            } else {
            	return pCriteriaBuilder.equal(pFrom.get(pFiltro.getCampo()), pFiltro.getValor());
            }
        }
    }

    @Override
    public List<SolicitudLiberacionNg> findAllSolicitudesLiberacion() {

        String consulta = "SELECT sl FROM SolicitudLiberacionNg sl";
        TypedQuery<SolicitudLiberacionNg> query = getEntityManager().createQuery(consulta, SolicitudLiberacionNg.class);

        List<SolicitudLiberacionNg> retult = query.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Solicitudes encontradas: " + retult.size());
        }

        return retult;
    }

    @Override
    public List<SolicitudLiberacionNg> findAllSolicitudesLiberacion(FiltroBusquedaSolicitudes pFiltrosSolicitud) {

        // Filtros de Búsqueda
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudLiberacionNg();

        // Criteria Builder
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

        // Query SELECT sl FROM SolicitudLiberacionNg sl LEFT JOIN LiberacionSolicitadaNg ls
        CriteriaQuery<SolicitudLiberacionNg> cQueyData = cb.createQuery(SolicitudLiberacionNg.class);
        CriteriaQuery<BigDecimal> cQueryIds = cb.createQuery(BigDecimal.class);
        Root<SolicitudLiberacionNg> sl = cQueyData.from(SolicitudLiberacionNg.class);
        Join<SolicitudLiberacionNg, LiberacionSolicitadaNg> ls = null;
        Join<SolicitudLiberacionNg, Oficio> of = sl.join("oficios", JoinType.LEFT);
        if (pFiltrosSolicitud.getZona() == null) {
        	ls = sl.join("liberacionesSolicitadas", JoinType.LEFT);
        } else {
        	ls = sl.join("liberacionesSolicitadas", JoinType.INNER);
        }

        // WHERE
        Predicate wherePredicate = cb.conjunction();
        for (FiltroBusqueda filtro : filtros) {
            Predicate pred = null;
            if (filtro.getPrefijo().equals("sl")) {
                pred = this.getPredicateFromFiltro(filtro, sl, cb);
            } else if (filtro.getPrefijo().equals("ls")) {
                pred = this.getPredicateFromFiltro(filtro, ls, cb);
            } else {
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
            TypedQuery<SolicitudLiberacionNg> tQueryData = getEntityManager().createQuery(cQueyData);

            // Hacemos los fecth para mostrar la información de las tablas cruzadas, se haya buscado
            // algo en ellas o no.
            tQueryData.setHint("eclipselink.join-fetch", "sl.liberacionesSolicitadas");
            tQueryData.setHint("eclipselink.join-fetch", "sl.oficios");

            List<SolicitudLiberacionNg> result = tQueryData.getResultList();
            if (LOGGER.isDebugEnabled()) {
                StringBuffer sbTraza = new StringBuffer();
                sbTraza.append("Solicitudes NG encontradas: ").append(result.size());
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
            return new ArrayList<SolicitudLiberacionNg>(1);
        }
    }

    @Override
    public int findAllSolicitudesLiberacionCount(FiltroBusquedaSolicitudes pFiltrosSolicitud) {
        // Filtros de Búsqueda
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudLiberacionNg();

        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<Long> cQuery = cb.createQuery(Long.class);
        Root<SolicitudLiberacionNg> sl = cQuery.from(SolicitudLiberacionNg.class);
        Join<SolicitudLiberacionNg, LiberacionSolicitadaNg> ls = null;
        Join<SolicitudLiberacionNg, Oficio> of = sl.join("oficios", JoinType.LEFT);
        
        if (pFiltrosSolicitud.getZona() == null) {
        	ls = sl.join("liberacionesSolicitadas", JoinType.LEFT);
        } else {
        	ls = sl.join("liberacionesSolicitadas", JoinType.INNER);
        }
        		
        // WHERE
        Predicate wherePredicate = cb.conjunction();
        for (FiltroBusqueda filtro : filtros) {
            Predicate pred = null;
            if (filtro.getPrefijo().equals("sl")) {
                pred = this.getPredicateFromFiltro(filtro, sl, cb);
            } else if (filtro.getPrefijo().equals("ls")) {
                pred = this.getPredicateFromFiltro(filtro, ls, cb);
            } else {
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

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Solicitudes contadas: " + rowCount);
        }

        return rowCount;
    }

    @Override
    public SolicitudLiberacionNg getSolicitudLiberacionById(BigDecimal pConsecutivo) {
        return getEntityManager().find(SolicitudLiberacionNg.class, pConsecutivo);
    }

    @SuppressWarnings("unused")
    @Override
    public SolicitudLiberacionNg getSolicitudLiberacionEagerLoad(SolicitudLiberacionNg pSolicitud) {
        // Select SL From SolicitudLiberacionNg
        CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<SolicitudLiberacionNg> cQuery = criteriaBuilder.createQuery(SolicitudLiberacionNg.class);

        // Left Join
        Root<SolicitudLiberacionNg> sl = cQuery.from(SolicitudLiberacionNg.class);
        Fetch<SolicitudLiberacionNg, LiberacionSolicitadaNg> joinLibSol =
                sl.fetch("liberacionesSolicitadas", JoinType.LEFT);
        Fetch<SolicitudLiberacionNg, Liberacion> fetchLib = sl.fetch("liberacionesAplicadas", JoinType.LEFT);
        Fetch<SolicitudLiberacionNg, Oficio> fetchOfi = sl.fetch("oficios", JoinType.LEFT);

        // Where
        ParameterExpression<BigDecimal> idSol = criteriaBuilder.parameter(BigDecimal.class);
        cQuery.where(criteriaBuilder.equal(sl.get("id"), idSol)).distinct(true);

        TypedQuery<SolicitudLiberacionNg> typedQuery = getEntityManager().createQuery(cQuery.select(sl));
        typedQuery.setParameter(idSol, pSolicitud.getId());

        // Distinct = true
        SolicitudLiberacionNg solicitud = typedQuery.getSingleResult();
        getEntityManager().refresh(solicitud);

        return solicitud;
    }

}
