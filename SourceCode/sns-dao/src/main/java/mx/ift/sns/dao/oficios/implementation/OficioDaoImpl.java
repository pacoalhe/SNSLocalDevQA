package mx.ift.sns.dao.oficios.implementation;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.ParameterExpression;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.oficios.IOficioDao;
import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.Solicitud;

/**
 * Implementación de los métodos para base de datos para la generación de Oficios.
 */
@Named
public class OficioDaoImpl extends BaseDAO<Oficio> implements IOficioDao {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioDaoImpl.class);

    @Override
    public Oficio getOficio(BigDecimal pIdOficio) {
        return getEntityManager().find(Oficio.class, pIdOficio);
    }

    @Override
    public Oficio getOficio(BigDecimal pidSolicitud, TipoDestinatario pTipoDestinatario) {
        // Query
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<Oficio> cQuery = cb.createQuery(Oficio.class);
        Root<Oficio> of = cQuery.from(Oficio.class);

        // Parámetros
        ParameterExpression<BigDecimal> idSolicitud = cb.parameter(BigDecimal.class);
        ParameterExpression<TipoDestinatario> tipoDest = cb.parameter(TipoDestinatario.class);
        cQuery.where(cb.equal(of.get("solicitud").get("id"), idSolicitud), cb.equal(of.get("tipoDestinatario"), tipoDest));

        TypedQuery<Oficio> tQuery = getEntityManager().createQuery(cQuery.select(of));
        tQuery.setParameter(idSolicitud, pidSolicitud);
        tQuery.setParameter(tipoDest, pTipoDestinatario);

        Oficio oficio = null;
        try {
            oficio = tQuery.getSingleResult();
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Oficio número {} encontrado para la solicitud {} ",
                        oficio.getNumOficio(), pidSolicitud);
            }
        } catch (NoResultException nre) {
            // Si no hay resultados devolvemos un null
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Oficio para tipo destinatario {} inexistente para la solicitud {} ",
                        pTipoDestinatario, pidSolicitud);
            }
        }

        return oficio;
    }

    @Override
    public Oficio getOficioByNumOficio(String numOficio, TipoDestinatario pTipoDestinatario) {

        String query = "SELECT o FROM Oficio o WHERE o.numOficio = :numOfi AND o.tipoDestinatario = :tipoDest";
        TypedQuery<Oficio> tQuery = getEntityManager().createQuery(query, Oficio.class);
        tQuery.setParameter("numOfi", numOficio);
        tQuery.setParameter("tipoDest", pTipoDestinatario);

        Oficio oficio = null;
        try {
            oficio = tQuery.getSingleResult();
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Oficio número: " + numOficio + " encontrado, id: " + oficio.getId());
            }
        } catch (NoResultException nre) {
            // Si no hay resultados devolvemos un null
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Oficio número: " + numOficio + " inexistente.");
            }
        }
        return oficio;
    }

    @Override
    public List<Oficio> getOficiosBySolicitud(BigDecimal idSolicitud) {

        String query = "SELECT o FROM Oficio o WHERE o.solicitud.id = :idSolicitud ";
        TypedQuery<Oficio> tQuery = getEntityManager().createQuery(query, Oficio.class);
        tQuery.setParameter("idSolicitud", idSolicitud);

        List<Oficio> oficios = tQuery.getResultList();
        return oficios;
    }

    @Override
    public int getOficiosCount() {
        Query query = getEntityManager().createQuery("SELECT COUNT(o.id) FROM Oficio o");
        return ((Long) query.getSingleResult()).intValue();
    }

    @Override
    public boolean existeNumeroOficio(String numeroOficio) {

        String squery = "SELECT COUNT(o) FROM Oficio o WHERE o.numOficio = :numero";
        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("numero", numeroOficio);

        Long resultado = query.getSingleResult();

        return (resultado != null && resultado > 0);
    }

    @Override
    public Solicitud findSolicitudOficioByIdArchivo(CargaAutoEntity cargaAuto) {

        String query = "SELECT s FROM CargaAutoEntity ca "
                + "INNER JOIN ca.solicitud s "
                + "WHERE ca.estatus = 'Con Errores' "
                + "AND ca.idArchivo = :archivoId";

        TypedQuery<Solicitud> tQuery = getEntityManager().createQuery(query, Solicitud.class);
        tQuery.setParameter("archivoId", cargaAuto.getIdArchivo());

        Solicitud solicitud = null;
        try {

            solicitud = tQuery.getSingleResult();
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Oficio con Solicitud: " + solicitud.getId(), ", Tramite CA: " + cargaAuto.getIdArchivo(),
                        " encontrado");
            }
        } catch (NoResultException nre) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Solicitud: " + solicitud.getId());
            }
        }
        return solicitud;
    }

    @Override
    public Solicitud findSolicitudOficioById(Solicitud solicitud) {

        String query = "SELECT s FROM Solicitud s "
                + "WHERE s.id = :solicitudId";

        TypedQuery<Solicitud> tQuery = getEntityManager().createQuery(query, Solicitud.class);
        tQuery.setParameter("solicitudId", solicitud.getId());

        try {

            solicitud = tQuery.getSingleResult();
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Oficio con Solicitud: " + solicitud.getId(),
                        ", Tramite: " + solicitud.getTipoSolicitud().getDescripcion(),
                        " Encontrado");
            }
        } catch (NoResultException nre) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Solicitud: " + solicitud.getId());
            }
        }
        return solicitud;
    }

    @SuppressWarnings("unchecked")
    // @Override
    public List<Oficio> findOficioDataByAsignacionCodIdUno(BigDecimal pstId) {
        String query = "SELECT sa FROM SolicitudAsignacionCodIdn sa"
                + "INNER JOIN sa.o "
                + "INNER JOIN o.solicitud sol "
                + "INNER JOIN sol.solicitud sol "
                + "INNER JOIN sol.asignacionesAsignadas convenio "
                + "WHERE convenio.proveedorSolicitante.id = :pst "
                + "AND convenio.codigoLibre IS NOT NULL "
                + "AND convenio.estatus = 'A' "
                + "AND o.fechaOficio IS NOT NULL "
                + "AND o.numOficio IS NOT NULL ";
        TypedQuery<Oficio> tQuery = getEntityManager().createQuery(query, Oficio.class);
        tQuery.setParameter("pst", pstId);

        List<Oficio> oficioDs = (List<Oficio>) tQuery.setMaxResults(1);

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Num. datos encontrados en la busqueda: " + oficioDs.size());
        }
        return oficioDs;
    }

    @SuppressWarnings("unchecked")
    @Override
    public Oficio findOficioDataByAsignacionCodId(BigDecimal pstId) {
        Oficio oficio = null;
        StringBuffer queryReq = new StringBuffer(
                "SELECT TO_CHAR(so.FECHA_OFICIO, 'DD/MM/YYYY') AS FECHA_OFICIO, so.NUM_OFICIO FROM SOL_OFICIO so ");
        queryReq.append("INNER JOIN SOL_SOLICITUD sol ON so.ID_SOL=sol.ID_SOL_SOLICITUD ");
        queryReq.append("INNER JOIN CDG_SOLICITUD_ASIGNACION sa ON sol.ID_SOL_SOLICITUD=sa.ID_SOL_SOLICITUD ");
        queryReq.append("INNER JOIN CDG_IDENTIFICACION_CONVENIO c ON sa.ID_SOL_SOLICITUD=c.ID_SOL_SOLICITUD ");
        queryReq.append("WHERE c.ID_PST = ? ");
        queryReq.append("AND c.ID_CODIGO IS NOT NULL ");
        queryReq.append("AND c.ID_ESTATUS_ASIGNACION = 'A' ");
        queryReq.append("AND so.FECHA_OFICIO IS NOT NULL ");
        queryReq.append("AND so.NUM_OFICIO IS NOT NULL ");
        Query query = getEntityManager().createNativeQuery(queryReq.toString());
        query.setParameter(1, pstId);

        List<Object[]> lista = query.getResultList();

        List<Oficio> oficioDs = convertToOficioData(lista);

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Num. datos encontrados en la busqueda: " + oficioDs.size());
        }

        oficio = oficioDs != null && oficioDs.size() > 0 ? oficioDs.get(0) : null;

        return oficio;
    }

    private List<Oficio> convertToOficioData(List<Object[]> lista) {
        List<Oficio> oficios = new ArrayList<Oficio>();
        Locale localeES = new Locale("es", "ES");
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", localeES);

        for (Object[] oficioNative : lista) {
            Oficio oficio = new Oficio();

            try {
                String fechaOficio = oficioNative[0] != null ? oficioNative[0].toString() : "";
                LOGGER.debug("Fecha String: " + fechaOficio);
                Date convertedDate = sdf.parse(fechaOficio);

                oficio.setFechaOficio(convertedDate);
                LOGGER.debug("Fecha Oficio: " + convertedDate);

            } catch (ParseException e) {
                e.printStackTrace();
            }

            oficio.setNumOficio(oficioNative[1] != null ? oficioNative[1].toString() : "");

            oficios.add(oficio);
        }
        return oficios;
    }

}
