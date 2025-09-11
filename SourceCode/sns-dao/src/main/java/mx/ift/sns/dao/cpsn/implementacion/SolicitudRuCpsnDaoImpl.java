package mx.ift.sns.dao.cpsn.implementacion;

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
import mx.ift.sns.dao.cpsn.ISolicitudRuCpsanDao;
import mx.ift.sns.modelo.cpsn.RuSolicitadaCpsn;
import mx.ift.sns.modelo.cpsn.SolicitudRuCpsn;
import mx.ift.sns.modelo.filtros.FiltroBusqueda;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesCpsn;

public class SolicitudRuCpsnDaoImpl extends BaseDAO<SolicitudRuCpsn> implements
ISolicitudRuCpsanDao {
	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudRuCpsnDaoImpl.class);
    
    @Override
    public SolicitudRuCpsn getSolicitudRuById(BigDecimal pConsecutivo) {
        return getEntityManager().find(SolicitudRuCpsn.class, pConsecutivo);
    }
    
    @Override
    public List<SolicitudRuCpsn> findAllSolicitudesRu() {
        String consulta = "SELECT sl FROM SolicitudAsignacionCpsn sl";
        TypedQuery<SolicitudRuCpsn> query = getEntityManager().createQuery(consulta,
        		SolicitudRuCpsn.class);
        List<SolicitudRuCpsn> result = query.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Solicitudes encontradas: " + result.size());
        }
        return result;
    }
    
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
    public List<SolicitudRuCpsn> findAllSolicitudesReportesUtilizacion(FiltroBusquedaSolicitudesCpsn pFiltrosSolicitud) {

        // Filtros de Búsqueda
        ArrayList<FiltroBusqueda> pFiltros = pFiltrosSolicitud.getListaFiltrosSolicitudReportesUtilizacionCpsn();

        // Criteria Builder
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

        // Query SELECT sl FROM SolicitudAsignacionCpsi
        CriteriaQuery<SolicitudRuCpsn> cQueyData = cb.createQuery(SolicitudRuCpsn.class);

        if (pFiltros.isEmpty()) {
            TypedQuery<SolicitudRuCpsn> tquery = getEntityManager().createQuery(cQueyData);
            if (pFiltrosSolicitud.isUsarPaginacion()) {
                tquery.setFirstResult(pFiltrosSolicitud.getNumeroPagina()).setMaxResults(
                        pFiltrosSolicitud.getResultadosPagina());
            }
            return tquery.getResultList();

        } else {

            CriteriaQuery<BigDecimal> cQueryIds = cb.createQuery(BigDecimal.class);
            Root<SolicitudRuCpsn> sl = cQueyData.from(SolicitudRuCpsn.class);
            Join<SolicitudRuCpsn, RuSolicitadaCpsn> ns = sl.join("reportesUtilizacionCpsn", JoinType.LEFT);

            // WHERE
            Predicate wherePredicate = cb.conjunction();
            for (FiltroBusqueda filtro : pFiltros) {
                Predicate pred = null;
                if (filtro.getPrefijo().equals("sl")) {
                    pred = this.getPredicateFromFiltro(filtro, sl, cb);
                } else {
                    pred = this.getPredicateFromFiltro(filtro, ns, cb);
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
                TypedQuery<SolicitudRuCpsn> tQueryData = getEntityManager().createQuery(cQueyData);

                // Hacemos los fecth para mostrar la información de las tablas cruzadas, se haya buscado
                // algo en ellas o no.
                tQueryData.setHint("eclipselink.join-fetch", "sl.reportesUtilizacionCpsn");

                List<SolicitudRuCpsn> result = tQueryData.getResultList();

                if (LOGGER.isDebugEnabled()) {
                    StringBuffer sbTraza = new StringBuffer();
                    sbTraza.append("Solicitudes encontrados: ").append(result.size());
                    sbTraza.append(", paginación: ").append(pFiltrosSolicitud.isUsarPaginacion());
                    if (pFiltrosSolicitud.isUsarPaginacion()) {
                        sbTraza.append(" (Página: ").append(pFiltrosSolicitud.getNumeroPagina());
                        sbTraza.append(", MaxResult: ").append(pFiltrosSolicitud.getResultadosPagina()).append(")");
                    }
                    LOGGER.debug(sbTraza.toString());
                }

                return result;
            } else {
                return new ArrayList<SolicitudRuCpsn>(1);
            }
        }

    }
    
    @Override
    public int findAllSolicitudesReportesUtilizacionCount(FiltroBusquedaSolicitudesCpsn pFiltrosSolicitud) {
        // Filtros de Búsqueda
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudReportesUtilizacionCpsn();

        // Query SELECT COUNT(sl) FROM SolicitudAsignacionCpsi sl
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<Long> cQuery = cb.createQuery(Long.class);
        Root<SolicitudRuCpsn> sl = cQuery.from(SolicitudRuCpsn.class);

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
    public SolicitudRuCpsn getSolicitudReporteUtilEagerLoad(SolicitudRuCpsn pSolicitud) {
        // Select SL From SolicitudAsignacionCpsi
        CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<SolicitudRuCpsn> cQuery = criteriaBuilder.createQuery(SolicitudRuCpsn.class);

        // Left Join
        Root<SolicitudRuCpsn> sl = cQuery.from(SolicitudRuCpsn.class);
        Fetch<SolicitudRuCpsn, RuSolicitadaCpsn> joinLibSol = sl.fetch("reportesUtilizacionCpsn", JoinType.LEFT);
    

        // Where
        ParameterExpression<BigDecimal> idSol = criteriaBuilder.parameter(BigDecimal.class);
        cQuery.where(criteriaBuilder.equal(sl.get("id"), idSol)).distinct(true);
        cQuery.select(sl);

        TypedQuery<SolicitudRuCpsn> typedQuery = getEntityManager().createQuery(cQuery);
        typedQuery.setParameter(idSol, pSolicitud.getId());

        // Distinct = true
        SolicitudRuCpsn solicitud = typedQuery.getSingleResult();
        getEntityManager().refresh(solicitud);

        return solicitud;
    }
    
    @Override
    public List<RuSolicitadaCpsn> findAllRegistrosReporteUtilizacion(BigDecimal idSolicitud, BigDecimal fecha) {
    	String query = "SELECT t FROM RuSolicitadaCpsn t WHERE t.solicitudRuCpsn.id = :idSolicitud AND t.fecha > :fecha";

        TypedQuery<RuSolicitadaCpsn> consulta = getEntityManager().createQuery(query,
        		RuSolicitadaCpsn.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        consulta.setParameter("fecha", fecha);
        LOGGER.info("Query=> " + consulta.toString());
        List<RuSolicitadaCpsn> listado = consulta.getResultList();

        return listado;
    }
}
