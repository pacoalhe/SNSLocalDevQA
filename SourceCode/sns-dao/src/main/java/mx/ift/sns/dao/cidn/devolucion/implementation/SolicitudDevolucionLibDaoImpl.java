package mx.ift.sns.dao.cidn.devolucion.implementation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Named;
import javax.persistence.NoResultException;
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
import mx.ift.sns.dao.cidn.devolucion.ISolicitudDevolucionDao;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.filtros.FiltroBusqueda;
import mx.ift.sns.modelo.filtros.FiltrosBusquedaSolicitudesCodigoIdaIdo;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

@Named
public class SolicitudDevolucionLibDaoImpl extends BaseDAO<SolicitudDevolucionCodId> implements ISolicitudDevolucionDao {

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(SolicitudDevolucionLibDaoImpl.class);

    /**
     * Traduce un filtro a un Predicado de CriteriaQuery.
     * @param filter Información del Filtro
     * @param from Tabla a la que se aplica el filtro
     * @param criteriaBuilder CriteriaBuilder en uso
     * @return Predicate
     * @throws Exception en caso de error
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private Predicate getPredicateFromFiltro(FiltroBusqueda filter, From from, CriteriaBuilder criteriaBuilder)
            throws Exception {

        if (filter.getClase().equals(Date.class)) {
            Path<Date> comparableDate = from.get(filter.getCampo());
            if (filter.isFechaDesde()) {
                return criteriaBuilder.greaterThanOrEqualTo(comparableDate, (java.util.Date) filter.getValor());
            } else if (filter.isFechaHasta()) {
                return criteriaBuilder.lessThan(comparableDate, (java.util.Date) filter.getValor());
            } else {
                return criteriaBuilder.equal(comparableDate, (java.util.Date) filter.getValor());
            }
        } else {
            return criteriaBuilder.equal(from.get(filter.getCampo()), filter.getValor());
        }
    }

    @Override
    public Integer getAllDevolucionesCodigoCount(FiltrosBusquedaSolicitudesCodigoIdaIdo filter) throws Exception {
        ArrayList<FiltroBusqueda> filtros = filter.getListaFiltrosSolicitudDevolucionCodigosIdPst();

        // Query SELECT sl FROM SolicitudDevolucionCIP sl LEFT JOIN DevolucionSolicitud cl
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<Long> cQuery = cb.createQuery(Long.class);
        Root<SolicitudDevolucionCodId> sl = cQuery.from(SolicitudDevolucionCodId.class);
        Join<SolicitudDevolucionCodId, DevolucionSolicitud> rs = sl.join("devolucionesSolicitadas",
                JoinType.LEFT);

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
        cQuery.where(wherePredicate);

        TypedQuery<Long> tQuery = getEntityManager().createQuery(cQuery.select(cb.countDistinct(sl)));
        int rowCount = tQuery.getSingleResult().intValue();
        if (log.isDebugEnabled()) {
            log.debug("Solicitudes contadas: " + rowCount);
        }

        return rowCount;
    }

    @Override
    public List<SolicitudDevolucionCodId> getDevolucionesCodigo(FiltrosBusquedaSolicitudesCodigoIdaIdo solictudesFilter) {
        // Filtros de Búsqueda
        ArrayList<FiltroBusqueda> filtros = solictudesFilter.getListaFiltrosSolicitudDevolucionCodigosIdPst();

        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

        // Query SELECT sl FROM SolicitudDevolucionCIP sl JOIN DevolucionSolicitud cl
        CriteriaQuery<SolicitudDevolucionCodId> cQueyData = cb.createQuery(SolicitudDevolucionCodId.class);
        CriteriaQuery<BigDecimal> cQueryIds = cb.createQuery(BigDecimal.class);
        Root<SolicitudDevolucionCodId> sl = cQueyData.from(SolicitudDevolucionCodId.class);
        Join<SolicitudDevolucionCodId, DevolucionSolicitud> rs = sl.join("devolucionesSolicitadas",
                JoinType.LEFT);

        // WHERE
        Predicate wherePredicate = cb.conjunction();
        for (FiltroBusqueda filtro : filtros) {
            Predicate pred = null;
            if (filtro.getPrefijo().equals("sl"))
                try {
                    pred = this.getPredicateFromFiltro(filtro, sl, cb);
                } catch (Exception e) {
                    log.error("Error " + e.getMessage());
                }
            else
                try {
                    pred = this.getPredicateFromFiltro(filtro, rs, cb);
                } catch (Exception e) {
                    log.error("Error " + e.getMessage());
                }
            wherePredicate = cb.and(wherePredicate, pred);
        }

        // Identificadores de Solicitud que cumplen el WHERE
        cQueryIds.where(wherePredicate).select(sl.<BigDecimal> get("id")).distinct(true);
        cQueryIds.orderBy(cb.asc(sl.get("id")));
        TypedQuery<BigDecimal> tQueryIds = getEntityManager().createQuery(cQueryIds);

        // Lista de Solicitudes que cumplen los criterios de búsqueda.
        List<BigDecimal> listaIds = tQueryIds.getResultList();
        log.debug("listado ==> " + listaIds.toString());

        if (!listaIds.isEmpty()) {
            if (solictudesFilter.isUsarPaginacion()) {
                // Seleccionamos los Ids de solicitud que entran dentro de la paginación.
                Integer from = solictudesFilter.getNumeroPagina();
                Integer to = (from + solictudesFilter.getResultadosPagina());
                BigDecimal[] idsPaginados = Arrays.copyOfRange(
                        listaIds.toArray(new BigDecimal[listaIds.size()]), from, to);
                listaIds = Arrays.asList(idsPaginados);
            }

            // Recogemos la información de las N solicitudes que cumplen el WHERE
            cQueyData.select(sl).distinct(true);
            cQueyData.where(wherePredicate).where(sl.get("id").in(listaIds));
            cQueyData.orderBy(cb.asc(sl.get("id")));
            TypedQuery<SolicitudDevolucionCodId> tQueryData = getEntityManager().createQuery(cQueyData);

            // Hacemos los fecth para mostrar la información de las tablas cruzadas, se haya buscado
            // algo en ellas o no.
            tQueryData.setHint("eclipselink.join-fetch", "sl.devolucionesSolicitadas");

            List<SolicitudDevolucionCodId> result = tQueryData.getResultList();
            if (log.isDebugEnabled()) {
                StringBuffer sbTraza = new StringBuffer();
                sbTraza.append("Solicitudes encontradas: ").append(result.size());
                sbTraza.append(", paginación: ").append(solictudesFilter.isUsarPaginacion());
                if (solictudesFilter.isUsarPaginacion()) {
                    sbTraza.append(" (Página: ").append(solictudesFilter.getNumeroPagina());
                    sbTraza.append(", MaxResult: ").append(solictudesFilter.getResultadosPagina()).append(")");
                }
                log.debug(sbTraza.toString());
            }

            return result;
        } else {
            return new ArrayList<SolicitudDevolucionCodId>();
        }
    }

    @Override
    public SolicitudDevolucionCodId saveOrUpdateCodigoDev(SolicitudDevolucionCodId solicitudDev) {
        return this.saveOrUpdate(solicitudDev);
    }

    @Override
    public Integer getAllSolicitudesDevolucionCodigosCount(FiltrosBusquedaSolicitudesCodigoIdaIdo filtrosSolicitud) {
        // Filtros de Búsqueda
        ArrayList<FiltroBusqueda> filtros = filtrosSolicitud.getListaFiltrosSolicitudDevolucionCodigosIdPst();

        // Query SELECT sl FROM SolicitudDevolucionCIP sl LEFT JOIN DevolucionSolicitud cl
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<Long> cQuery = cb.createQuery(Long.class);
        Root<SolicitudDevolucionCodId> sl = cQuery.from(SolicitudDevolucionCodId.class);
        Join<SolicitudDevolucionCodId, DevolucionSolicitud> rs = sl.join("devolucionesSolicitadas",
                JoinType.LEFT);

        // WHERE
        Predicate wherePredicate = cb.conjunction();
        for (FiltroBusqueda filtro : filtros) {
            Predicate pred = null;
            if (filtro.getPrefijo().equals("sl")) {
                try {
                    pred = this.getPredicateFromFiltro(filtro, sl, cb);
                } catch (Exception e) {
                    log.error("Error " + e.getMessage());
                }
            } else {
                try {
                    pred = this.getPredicateFromFiltro(filtro, rs, cb);
                } catch (Exception e) {
                    log.error("Error " + e.getMessage());
                }
            }
            wherePredicate = cb.and(wherePredicate, pred);
        }
        cQuery.where(wherePredicate);

        TypedQuery<Long> tQuery = getEntityManager().createQuery(cQuery.select(cb.countDistinct(sl)));
        int rowCount = tQuery.getSingleResult().intValue();
        if (log.isDebugEnabled()) {
            log.debug("Solicitudes contadas: " + rowCount);
        }

        return rowCount;
    }

    @Override
    public SolicitudDevolucionCodId findDevolucionesById(BigDecimal consecutivo) {
        String query = "SELECT s FROM SolicitudDevolucionCodId s WHERE s.id = :idSolicitud";

        TypedQuery<SolicitudDevolucionCodId> consulta = getEntityManager().createQuery(query,
                SolicitudDevolucionCodId.class);
        consulta.setParameter("idSolicitud", consecutivo);
        log.info("Query=> " + consulta.toString());
        SolicitudDevolucionCodId objeto = consulta.getSingleResult();

        return objeto;
    }

    @SuppressWarnings("unused")
    @Override
    public SolicitudDevolucionCodId getSolicitudDevolucionLiberacionEagerLoad(SolicitudDevolucionCodId solicitudReq) {
        // Select SL From SolicitudDevolucionCIP
        CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<SolicitudDevolucionCodId> cQuery = criteriaBuilder.createQuery(SolicitudDevolucionCodId.class);

        // Left Join
        Root<SolicitudDevolucionCodId> sl = cQuery.from(SolicitudDevolucionCodId.class);
        Fetch<SolicitudDevolucionCodId, DevolucionSolicitud> joinLibSol = sl.fetch("devolucionesSolicitadas",
                JoinType.LEFT);
        // Fetch<SolicitudCambioIdoRedNg, CambioIdoRedSolicitadaNg> joinLibSol = sl.fetch("cambiosIdoRedSolicitadas",
        // JoinType.LEFT);
        // Fetch<SolicitudCambioIdoRedNg, NumeracionCambioIdoRed> fetchLib = sl.fetch("numeracionesCambioIdoRed",
        // JoinType.LEFT);
        Fetch<SolicitudDevolucionCodId, Oficio> fetchOfi = sl.fetch("oficios", JoinType.LEFT);

        // Where
        ParameterExpression<BigDecimal> idSol = criteriaBuilder.parameter(BigDecimal.class);
        cQuery.where(criteriaBuilder.equal(sl.get("id"), idSol)).distinct(true);

        TypedQuery<SolicitudDevolucionCodId> typedQuery = getEntityManager().createQuery(cQuery.select(sl));
        typedQuery.setParameter(idSol, solicitudReq.getId());

        // Distinct = true
        SolicitudDevolucionCodId solicitud = typedQuery.getSingleResult();
        getEntityManager().refresh(solicitud);

        return solicitud;
    }

    @Override
    public SolicitudDevolucionCodId aplicaDevolucionCodigosAsignados(SolicitudDevolucionCodId solicitud) {
        // Estado Asignado
        EstadoLiberacionSolicitada edoAsign = new EstadoLiberacionSolicitada();
        edoAsign.setCodigo(EstadoLiberacionSolicitada.LIBERADO);

        List<DevolucionSolicitud> solDevueltas = new ArrayList<DevolucionSolicitud>(
                solicitud.getDevolucionesSolicitadas().size());
        solDevueltas.addAll(solicitud.getDevolucionesSolicitadas());

        // Si todo ha ido bien actualizamos los estados de las devoluciones.
        for (DevolucionSolicitud solDevs : solDevueltas) {
            // si su estado esta pendiente
            if (solDevs.getEstatus().getCodigo().equals(EstadoLiberacionSolicitada.PENDIENTE)) {
                solDevs.setEstatus(edoAsign);
            }
        }

        // Si existen cambios actualizamos la solicitud
        if (!solDevueltas.isEmpty()) {
            // Guardamos los cambios
            return this.saveOrUpdate(solicitud);
        } else {
            return solicitud;
        }
    }

    @Override
    public List<DevolucionSolicitud> findAllDevolucionesLiberacion(BigDecimal idSolicitud) {
        String query = "SELECT s FROM DevolucionSolicitud s WHERE s.solicitudDevolucion.id = :idSolicitud";

        TypedQuery<DevolucionSolicitud> consulta = getEntityManager().createQuery(query,
                DevolucionSolicitud.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        log.info("Query => " + consulta.toString());
        List<DevolucionSolicitud> lista = consulta.getResultList();

        return lista;
    }

    @Override
    public List<DevolucionSolicitud> findAllDevolucionesLiberacionSolicitadas(BigDecimal idSolicitud) {
        String query = "SELECT s FROM DevolucionSolicitud s WHERE s.solicitudDevolucion.id = :idSolicitud";

        TypedQuery<DevolucionSolicitud> consulta = getEntityManager().createQuery(query,
                DevolucionSolicitud.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        log.info("Query => " + consulta.toString());
        List<DevolucionSolicitud> lista = consulta.getResultList();

        return lista;
    }

    @Override
    public SolicitudDevolucionCodId findCodigosIdByCodigoId(BigDecimal codigoId) {
        String query = "SELECT s FROM DevolucionSolicitud s WHERE s.solicitudDevolucion.id = :idSolicitud";

        TypedQuery<SolicitudDevolucionCodId> consulta = getEntityManager().createQuery(query,
                SolicitudDevolucionCodId.class);
        consulta.setParameter("idSolicitud", codigoId);
        log.info("Query => " + consulta.toString());
        SolicitudDevolucionCodId result = consulta.getSingleResult();

        return result;
    }

    @Override
    public SolicitudDevolucionCodId cancelaSolcitudDevolucion(SolicitudDevolucionCodId solicitud) {
        // TODO VERIFICAR CON QUE ESTATOS SE VA A PODER PASAR LA SOLICITUD A CANCELADA
        // Arrays.asList(EstadoSolicitud.SOLICITUD_DESECHADO, EstadoSolicitud.SOLICITUD_CANCELADA)
        Set<String> edosToCancel = new HashSet<>(
                Arrays.asList(EstadoSolicitud.SOLICITUD_PREVENIDA,
                        EstadoSolicitud.SOLICITUD_PRORROGA,
                        EstadoSolicitud.SOLICITUD_EN_TRAMITE));

        if (edosToCancel.contains(solicitud.getEstadoSolicitud().getCodigo())) {
            EstadoSolicitud edoSol = new EstadoSolicitud();
            edoSol.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
            edoSol.setDescripcion(EstadoSolicitud.SOLICITUD_CANCELADA_STR);
            solicitud.setEstadoSolicitud(edoSol);
        }

        // return this.saveOrUpdate(solicitud);
        getEntityManager().merge(solicitud);
        getEntityManager().flush();

        return solicitud;
    }

    @Override
    public List<SolicitudDevolucionCodId> findCodigosIdentificacionByCodeStatusAndPst(BigDecimal codigoSelect,
            String estadoCodigoId, BigDecimal proveedorSolicitante) {

        String query = "SELECT sol FROM SolicitudDevolucionCodId sol "
                + "INNER JOIN sol.devolucionesSolicitadas dev "
                + "INNER JOIN dev.codigosPst cod "
                + "INNER JOIN cod.pst pst "
                + "INNER JOIN pst.estatus est "
                + "WHERE cod.codigo = :codigoReq "
                + "AND est.cdg = :estadoCodigo "
                + "AND pst.id = :pstSolicitante";

        TypedQuery<SolicitudDevolucionCodId> consulta = getEntityManager().createQuery(query,
                SolicitudDevolucionCodId.class);

        consulta.setParameter("codigoReq", codigoSelect);
        consulta.setParameter("estadoCodigo", estadoCodigoId);
        consulta.setParameter("pstSolicitante", proveedorSolicitante);
        log.info("Query=> " + consulta.toString());
        List<SolicitudDevolucionCodId> result = consulta.getResultList();

        return result;
    }

    // test
    @Override
    public List<DevolucionSolicitud> findCodigosIdentificacionByCodeStatusAndPstDos(BigDecimal codigoSelect,
            String estadoCodigoId, BigDecimal proveedorSolicitante) {

        String query = "SELECT dev FROM DevolucionSolicitud dev "
                + "INNER JOIN dev.codigosPst cod "
                + "INNER JOIN cod.pst pst "
                + "INNER JOIN pst.estatus est "
                + "WHERE cod.codigo = :codigoReq "
                + "AND est.cdg = :estadoCodigo "
                + "AND pst.id = :pstSolicitante";

        TypedQuery<DevolucionSolicitud> consulta = getEntityManager().createQuery(query, DevolucionSolicitud.class);

        consulta.setParameter("codigoReq", codigoSelect);
        consulta.setParameter("estadoCodigo", estadoCodigoId);
        consulta.setParameter("pstSolicitante", proveedorSolicitante);
        log.info("Query=> " + consulta.toString());
        List<DevolucionSolicitud> result = consulta.getResultList();

        return result;
    }

    @Override
    public SolicitudDevolucionCodId findSolicitudDevolucionById(BigDecimal solicitudId) {
        String query = "SELECT s FROM SolicitudDevolucionCodId s WHERE s.id = :idSol";
        TypedQuery<SolicitudDevolucionCodId> tQuery = getEntityManager().createQuery(query,
                SolicitudDevolucionCodId.class);
        tQuery.setParameter("idSol", solicitudId);

        SolicitudDevolucionCodId solicitud = null;
        try {
            solicitud = tQuery.getSingleResult();
            if (log.isDebugEnabled()) {
                log.debug("SOLICITID ID: " + solicitud.getId());
            }
        } catch (NoResultException nre) {
            // Si no hay resultados devolvemos un null
            if (log.isDebugEnabled()) {
                log.debug("SOLICITID ID: " + solicitud.getId() + " inexistente.");
            }
        }

        return solicitud;
    }

}
