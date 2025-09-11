package mx.ift.sns.dao.cidn.implementation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
import mx.ift.sns.dao.cidn.IAsignacionCodigo;
import mx.ift.sns.modelo.cidn.CodAsignacionAsignada;
import mx.ift.sns.modelo.cidn.CodAsignacionSolicitada;
import mx.ift.sns.modelo.cidn.EstatusAsignacionCidn;
import mx.ift.sns.modelo.cidn.SolicitudAsignacionCodIdn;
import mx.ift.sns.modelo.cps.EstatusAsignacionCps;
import mx.ift.sns.modelo.filtros.FiltroBusqueda;
import mx.ift.sns.modelo.filtros.FiltrosBusquedaSolicitudesCodigoIdaIdo;
import mx.ift.sns.modelo.ng.RedistribucionSolicitadaNg;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

@Named
public class AsignacionCodigoImpl extends BaseDAO<SolicitudAsignacionCodIdn> implements IAsignacionCodigo {

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(AsignacionCodigoImpl.class);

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
    public List<SolicitudAsignacionCodIdn> findAllSolicitudesAsignacionCodigos(
    		FiltrosBusquedaSolicitudesCodigoIdaIdo pFiltrosSolicitud) {
        // Filtros de Búsqueda
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudAsignacionCodigosIdn();

        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

        // Query SELECT sl FROM SolicitudAsignacionCodIdn sl LEFT JOIN CodAsignacionSolicitada cl
        CriteriaQuery<SolicitudAsignacionCodIdn> cQueyData = cb.createQuery(SolicitudAsignacionCodIdn.class);
        CriteriaQuery<BigDecimal> cQueryIds = cb.createQuery(BigDecimal.class);
        Root<SolicitudAsignacionCodIdn> sl = cQueyData.from(SolicitudAsignacionCodIdn.class);
        Join<SolicitudAsignacionCodIdn, CodAsignacionSolicitada> rs = sl.join("asignacionesSolicitadas",
                JoinType.LEFT);
        Join<CodAsignacionSolicitada, Proveedor> pst = sl.join("proveedorSolicitante",
                JoinType.LEFT);
        Join<SolicitudAsignacionCodIdn, Oficio> of = sl.join("oficios", JoinType.LEFT);

        // WHERE
        Predicate wherePredicate = cb.conjunction();
        for (FiltroBusqueda filtro : filtros) {
            Predicate pred = null;
            if (filtro.getPrefijo().equals("sl")) {
                pred = this.getPredicateFromFiltro(filtro, sl, cb);
            } else if (filtro.getPrefijo().equals("rs")) {
                pred = this.getPredicateFromFiltro(filtro, rs, cb);
            } else if (filtro.getPrefijo().equals("pst")) {
                pred = this.getPredicateFromFiltro(filtro, pst, cb);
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

        // Primero seleccionamos todos los Identificadores de Solicitud que cumplen el WHERE
        cQueryIds.where(wherePredicate).select(sl.<BigDecimal> get("id")).distinct(true);
        cQueryIds.orderBy(cb.asc(sl.get("id")));
        TypedQuery<BigDecimal> tQueryIds = getEntityManager().createQuery(cQueryIds);

        // Lista de Solicitudes que cumplen los criterios de búsqueda.
        List<BigDecimal> listaIds = tQueryIds.getResultList();
        LOGGER.debug("listaIds=> " + listaIds.toString());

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
            TypedQuery<SolicitudAsignacionCodIdn> tQueryData = getEntityManager().createQuery(cQueyData);

            // Hacemos los fecth para mostrar la información de las tablas cruzadas, se haya buscado
            // algo en ellas o no.
            tQueryData.setHint("eclipselink.join-fetch", "sl.asignacionesSolicitadas");
            tQueryData.setHint("eclipselink.join-fetch", "sl.oficios");

            List<SolicitudAsignacionCodIdn> resultados = tQueryData.getResultList();
            if (LOGGER.isDebugEnabled()) {
                StringBuffer sbTraza = new StringBuffer();
                sbTraza.append("Solicitudes encontradas: ").append(resultados.size());
                sbTraza.append(", paginación: ").append(pFiltrosSolicitud.isUsarPaginacion());
                if (pFiltrosSolicitud.isUsarPaginacion()) {
                    sbTraza.append(" (Página: ").append(pFiltrosSolicitud.getNumeroPagina());
                    sbTraza.append(", MaxResult: ").append(pFiltrosSolicitud.getResultadosPagina()).append(")");
                }
                LOGGER.debug(sbTraza.toString());
            }

            return resultados;
        } else {
            return new ArrayList<SolicitudAsignacionCodIdn>(1);
        }
    }

    @Override
    public int findAllSolicitudesAsignacionCodigosCount(FiltrosBusquedaSolicitudesCodigoIdaIdo pFiltrosSolicitud) {
        // Filtros de Búsqueda
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudAsignacionCodigosIdn();

        // Query SELECT sl FROM SolicitudAsignacionCodIdn sl LEFT JOIN CodAsignacionSolicitada cl
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<Long> cQuery = cb.createQuery(Long.class);
        Root<SolicitudAsignacionCodIdn> sl = cQuery.from(SolicitudAsignacionCodIdn.class);
        Join<SolicitudAsignacionCodIdn, CodAsignacionSolicitada> rs = sl.join("asignacionesSolicitadas",
                JoinType.LEFT);
        Join<CodAsignacionSolicitada, Proveedor> pst = sl.join("proveedorSolicitante",
                JoinType.LEFT);
        Join<SolicitudAsignacionCodIdn, Oficio> of = sl.join("oficios", JoinType.LEFT);

        // WHERE
        Predicate wherePredicate = cb.conjunction();
        for (FiltroBusqueda filtro : filtros) {
            Predicate pred = null;
            if (filtro.getPrefijo().equals("sl")) {
                pred = this.getPredicateFromFiltro(filtro, sl, cb);
            } else if (filtro.getPrefijo().equals("rs")) {
                pred = this.getPredicateFromFiltro(filtro, rs, cb);
            } else if (filtro.getPrefijo().equals("pst")) {
                pred = this.getPredicateFromFiltro(filtro, pst, cb);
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
    public SolicitudAsignacionCodIdn saveOrUpdateCodigoAsignacion(SolicitudAsignacionCodIdn entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public SolicitudAsignacionCodIdn findSolicitudAsignacionCodById(BigDecimal pConsecutivo) {
        return getEntityManager().find(SolicitudAsignacionCodIdn.class, pConsecutivo);
    }

    @SuppressWarnings("unused")
    @Override
    public SolicitudAsignacionCodIdn getSolicitudAsignacionCdgEagerLoad(SolicitudAsignacionCodIdn pSolicitud) {
        // Select SL From SolicitudAsignacionCodIdn
        CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<SolicitudAsignacionCodIdn> cQuery = criteriaBuilder.createQuery(SolicitudAsignacionCodIdn.class);

        // Left Join
        Root<SolicitudAsignacionCodIdn> sl = cQuery.from(SolicitudAsignacionCodIdn.class);
        Fetch<SolicitudAsignacionCodIdn, RedistribucionSolicitadaNg> joinLibSol = sl.fetch("asignacionesSolicitadas",
                JoinType.LEFT);
        // Fetch<SolicitudAsignacionCodIdn, NumeracionRedistribuida> fetchLib = sl.fetch("numeracionesRedistribuidas",
        // JoinType.LEFT);
        Fetch<SolicitudAsignacionCodIdn, Oficio> fetchOfi = sl.fetch("oficios", JoinType.LEFT);

        // Where
        ParameterExpression<BigDecimal> idSol = criteriaBuilder.parameter(BigDecimal.class);
        cQuery.where(criteriaBuilder.equal(sl.get("id"), idSol)).distinct(true);

        TypedQuery<SolicitudAsignacionCodIdn> typedQuery = getEntityManager().createQuery(cQuery.select(sl));
        typedQuery.setParameter(idSol, pSolicitud.getId());

        // Distinct = true
        SolicitudAsignacionCodIdn solicitud = typedQuery.getSingleResult();
        getEntityManager().refresh(solicitud);

        return solicitud;
    }

    @Override
    public SolicitudAsignacionCodIdn cancelSolicitudAsignacionCodIdn(SolicitudAsignacionCodIdn pSolicitud) {
        // TODO VERIFICAR CON QUE ESTATOS SE VA A PODER PASAR LA SOLICITUD A CANCELADA
        // Arrays.asList(EstadoSolicitud.SOLICITUD_DESECHADO, EstadoSolicitud.SOLICITUD_CANCELADA)
        Set<String> edosACancelar = new HashSet<>(
                Arrays.asList(EstadoSolicitud.SOLICITUD_PREVENIDA,
                        EstadoSolicitud.SOLICITUD_PRORROGA,
                        EstadoSolicitud.SOLICITUD_CON_ERRORES,
                        EstadoSolicitud.SOLICITUD_EN_TRAMITE));

        if (edosACancelar.contains(pSolicitud.getEstadoSolicitud().getCodigo())) {
            EstadoSolicitud edoSol = new EstadoSolicitud();
            edoSol.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
            edoSol.setDescripcion(EstadoSolicitud.SOLICITUD_CANCELADA_STR);
            pSolicitud.setEstadoSolicitud(edoSol);
        }

        return this.saveOrUpdate(pSolicitud);
    }

    @Override
    public SolicitudAsignacionCodIdn applyAsignacionesAsignadas(SolicitudAsignacionCodIdn pSolicitud) {
        // Estado Asignado
        EstatusAsignacionCidn edoAsign = new EstatusAsignacionCidn();
        edoAsign.setCodigo(EstatusAsignacionCps.ASIGNADO);
        edoAsign.setDescripcion(EstatusAsignacionCps.TXT_ASIGNADO);

        List<CodAsignacionAsignada> asignAsignadas = new ArrayList<CodAsignacionAsignada>(
                pSolicitud.getAsignacionesAsignadas().size());
        asignAsignadas.addAll(pSolicitud.getAsignacionesAsignadas());

        // Si todo ha ido bien actualizamos los estados de las Asignaciones asginadas
        for (CodAsignacionAsignada codAsignacionAsignada : asignAsignadas) {
            // si su estado esta pendiente cmabiamos a assignado de manera contraria no hacer nada
            if (codAsignacionAsignada.getEstatus().getCodigo().equals(EstatusAsignacionCidn.PENDIENTE)) {
                codAsignacionAsignada.setEstatus(edoAsign);
            }
        }

        // Si existen cambios actualizamos la solicitud
        if (!asignAsignadas.isEmpty()) {
            // Guardamos los cambios
            pSolicitud.setFechaAsignacion(new Date());
            return this.saveOrUpdate(pSolicitud);
        } else {
            return pSolicitud;
        }
    }
}
