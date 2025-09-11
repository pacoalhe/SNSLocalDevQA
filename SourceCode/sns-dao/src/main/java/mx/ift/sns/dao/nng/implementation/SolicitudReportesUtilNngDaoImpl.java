 package mx.ift.sns.dao.nng.implementation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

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
import mx.ift.sns.dao.nng.ISolicitudReportesUtilNngDao;
import mx.ift.sns.modelo.filtros.FiltroBusqueda;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.nng.ReportesUtilSolicitudNng;
import mx.ift.sns.modelo.nng.SolicitudReportesUtilNng;


public class SolicitudReportesUtilNngDaoImpl  extends BaseDAO<SolicitudReportesUtilNng> implements
ISolicitudReportesUtilNngDao {
	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudReportesUtilNng.class);
    
    
    @Override
    public List<SolicitudReportesUtilNng> findAllSolicitudesReportesUtilNng() {
        String consulta = "SELECT sl FROM SolicitudReportesUtilNng sl";
        TypedQuery<SolicitudReportesUtilNng> query =
                getEntityManager().createQuery(consulta, SolicitudReportesUtilNng.class);
        List<SolicitudReportesUtilNng> result = query.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Solicitudes encontradas: " + result.size());
        }
        return result;
    }
    
    
    @Override
    public SolicitudReportesUtilNng getSolicitudReportesNngUtilById(BigDecimal pConsecutivo) {
        return getEntityManager().find(SolicitudReportesUtilNng.class, pConsecutivo);
    }
    
    /**
     * Traduce un filtro a un Predicado de CriteriaQuery.
     * @param pFiltro Información del Filtro
     * @param pFrom Tabla a la que se aplica el filtro
     * @param pCriteriaBuilder CriteriaBuilder en uso
     * @return Predicate
     * @throws Exception en caso de error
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
            return pCriteriaBuilder.equal(pFrom.get(pFiltro.getCampo()), pFiltro.getValor());
        }
    }
    
    
    @Override
    public List<SolicitudReportesUtilNng> findAllSolicitudesReportesUtilizacionBloque(
    		FiltroReportesUtilizacion pFiltrosSolicitud) {

        // Filtros de Búsqueda
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudReportesUtilizacionNng();

        // Criteria Builder
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

        // Query SELECT sl FROM SolicitudRedistribucionNng sl LEFT JOIN RedistribucionSolicitadaNng rs
        CriteriaQuery<SolicitudReportesUtilNng> cQueyData = cb.createQuery(SolicitudReportesUtilNng.class);
        CriteriaQuery<BigDecimal> cQueryIds = cb.createQuery(BigDecimal.class);
        Root<SolicitudReportesUtilNng> sl = cQueyData.from(SolicitudReportesUtilNng.class);
        Join<SolicitudReportesUtilNng, ReportesUtilSolicitudNng> rs =
                sl.join("reportesUtilSolicitados", JoinType.LEFT);

        // WHERE
        Predicate wherePredicate = cb.conjunction();
        for (FiltroBusqueda filtro : filtros) {
            Predicate pred = null;
            if (filtro.getPrefijo().equals("sl")) {
                pred = this.getPredicateFromFiltro(filtro, sl, cb);
            } else {
                pred = this.getPredicateFromFiltro(filtro, rs, cb);
            }
            wherePredicate = cb.and(wherePredicate, pred);
        }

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
            TypedQuery<SolicitudReportesUtilNng> tQueryData = getEntityManager().createQuery(cQueyData);

            // Hacemos los fecth para mostrar la información de las tablas cruzadas, se haya buscado
            // algo en ellas o no.
            tQueryData.setHint("eclipselink.join-fetch", "sl.reportesUtilSolicitados");

            List<SolicitudReportesUtilNng> result = tQueryData.getResultList();
            if (LOGGER.isDebugEnabled()) {
                StringBuffer sbTraza = new StringBuffer();
                sbTraza.append("Solicitudes encontradas: ").append(result.size());
                sbTraza.append(", paginación: ").append(pFiltrosSolicitud.isUsarPaginacion());
                if (pFiltrosSolicitud.isUsarPaginacion()) {
                    sbTraza.append(" (Página: ").append(pFiltrosSolicitud.getNumeroPagina());
                    sbTraza.append(", MaxResult: ").append(pFiltrosSolicitud.getResultadosPagina()).append(")");
                }
                LOGGER.debug(sbTraza.toString());
                // LOGGER.debug(tQueryData.toString());
            }

            return result;
        } else {
            return new ArrayList<SolicitudReportesUtilNng>(1);
        }
    }
    
    @Override
    public int findAllSolicitudesReportesUtilizacionBloqueCount(FiltroReportesUtilizacion pFiltrosSolicitud) {
        // Filtros de Búsqueda
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudReportesUtilizacionNng();

        // Query SELECT COUNT(sl) FROM SolicitudAsignacionCpsi sl
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<Long> cQuery = cb.createQuery(Long.class);
        Root<SolicitudReportesUtilNng> sl = cQuery.from(SolicitudReportesUtilNng.class);

        // Where
        Predicate wherePredicate = cb.conjunction();
        for (FiltroBusqueda filtro : filtros) {
            wherePredicate = cb.and(wherePredicate, this.getPredicateFromFiltro(filtro, sl, cb));
        }
        cQuery.where(wherePredicate);

        TypedQuery<Long> tQuery = getEntityManager().createQuery(cQuery.select(cb.countDistinct(sl)));
        int rowCount = tQuery.getSingleResult().intValue();

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Solicitudes contadas: " + rowCount);
        }

        return rowCount;
    }
    
    @SuppressWarnings("unused")
    @Override
    public SolicitudReportesUtilNng getSolicitudReporteUtilBloqueEagerLoad(SolicitudReportesUtilNng pSolicitud) {
        // Select SL From SolicitudAsignacionCpsi
        CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<SolicitudReportesUtilNng> cQuery = criteriaBuilder.createQuery(SolicitudReportesUtilNng.class);

        // Left Join
        Root<SolicitudReportesUtilNng> sl = cQuery.from(SolicitudReportesUtilNng.class);
        Fetch<SolicitudReportesUtilNng, ReportesUtilSolicitudNng> joinLibSol = sl.fetch("reportesUtilSolicitados", JoinType.LEFT);
    

        // Where
        ParameterExpression<BigDecimal> idSol = criteriaBuilder.parameter(BigDecimal.class);
        cQuery.where(criteriaBuilder.equal(sl.get("id"), idSol)).distinct(true);
        cQuery.select(sl);

        TypedQuery<SolicitudReportesUtilNng> typedQuery = getEntityManager().createQuery(cQuery);
        typedQuery.setParameter(idSol, pSolicitud.getId());

        // Distinct = true
        SolicitudReportesUtilNng solicitud = typedQuery.getSingleResult();
        getEntityManager().refresh(solicitud);

        return solicitud;
    }
}
