package mx.ift.sns.dao.cidn.devolucion.implementation;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cidn.devolucion.IDevolucionSolicitudDao;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;

public class DevolucionSolicitudDaoImpl extends BaseDAO<DevolucionSolicitud> implements IDevolucionSolicitudDao {

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(DevolucionSolicitudDaoImpl.class);

    @Override
    public List<DevolucionSolicitud> findCodigosIdentificacionByCodeStatusAndPst(BigDecimal codigoSelect,
            String estadoCodigoId, BigDecimal proveedorSolicitante) {

        String query = "SELECT dev FROM DevolucionSolicitud dev "
                + "INNER JOIN dev.codigosPst cod "
                + "INNER JOIN cod.pst pst "
                + "INNER JOIN pst.estatus est "
                + "WHERE cod.codigo = :codigoReq "
                + "AND est.cdg = :estadoCodigo "
                + "AND pst.id = :pstSolicitante "
                + "AND dev.liberacionHabilitada = '1'";

        TypedQuery<DevolucionSolicitud> consulta = getEntityManager().createQuery(query, DevolucionSolicitud.class);

        consulta.setParameter("codigoReq", codigoSelect);
        consulta.setParameter("estadoCodigo", estadoCodigoId);
        consulta.setParameter("pstSolicitante", proveedorSolicitante);
        log.debug("Query=> " + consulta.toString());
        List<DevolucionSolicitud> result = consulta.getResultList();

        return result;
    }

    @Override
    public List<DevolucionSolicitud> findCodigosIdentificacionByCodePstAndSolicitud(
            BigDecimal solicitudId, BigDecimal codigoReq, BigDecimal pst) {

        String query = "SELECT dev FROM DevolucionSolicitud dev "
                + "INNER JOIN dev.solicitudDevolucion sol "
                + "INNER JOIN dev.codigosPst cod "
                + "INNER JOIN cod.pst pst "
                + "WHERE sol.id = :consecutivo "
                + "AND cod.codigo = :codigoReq "
                + "AND pst.id = :pstSolicitante "
                + "AND dev.liberacionHabilitada = '1'";

        TypedQuery<DevolucionSolicitud> consulta = getEntityManager().createQuery(query, DevolucionSolicitud.class);

        consulta.setParameter("consecutivo", solicitudId);
        consulta.setParameter("codigoReq", codigoReq);
        consulta.setParameter("pstSolicitante", pst);
        log.debug("Query ==> " + consulta.toString());
        List<DevolucionSolicitud> result = consulta.getResultList();

        return result;
    }

    @Override
    public List<DevolucionSolicitud> findCodigosIdentificacionByCodePstAndSolicitud(
            BigDecimal solicitudId, BigDecimal codigoReq, BigDecimal pst, String estadoHabilitado) {

        String query = "SELECT dev FROM DevolucionSolicitud dev "
                + "INNER JOIN dev.solicitudDevolucion sol "
                + "INNER JOIN dev.codigosPst cod "
                + "INNER JOIN cod.pst pst "
                + "WHERE sol.id = :consecutivo "
                + "AND cod.codigo = :codigoReq "
                + "AND pst.id = :pstSolicitante "
                + "AND dev.liberacionHabilitada = :estaHabilitada";

        TypedQuery<DevolucionSolicitud> consulta = getEntityManager().createQuery(query, DevolucionSolicitud.class);

        consulta.setParameter("consecutivo", solicitudId);
        consulta.setParameter("codigoReq", codigoReq);
        consulta.setParameter("pstSolicitante", pst);
        consulta.setParameter("estaHabilitada", estadoHabilitado);
        log.debug("Query ==> " + consulta.toString());
        List<DevolucionSolicitud> result = consulta.getResultList();

        return result;
    }

    @Override
    public void cambiaHabilitadoLiberacion(DevolucionSolicitud devolucionReq, String estatus) {
        DevolucionSolicitud devolucion = new DevolucionSolicitud();
        devolucion = getEntityManager().find(DevolucionSolicitud.class, devolucionReq.getId());
        devolucion.setLiberacionHabilitada(estatus);
        getEntityManager().merge(devolucion);
        getEntityManager().flush();
    }

    @Override
    public void cambiaEstadoLiberacion(DevolucionSolicitud devolucionReq, String estatusReq) {
        DevolucionSolicitud devolucion = new DevolucionSolicitud();
        devolucion = getEntityManager().find(DevolucionSolicitud.class, devolucionReq.getId());
        EstadoLiberacionSolicitada estatus = new EstadoLiberacionSolicitada();
        estatus.setCodigo(estatusReq);
        devolucion.setEstatus(estatus);
        getEntityManager().merge(devolucion);
        getEntityManager().flush();
    }

    @Override
    public List<DevolucionSolicitud> findDevolucionesPendientesLiberar(Date today) {
        String query = "SELECT dev FROM DevolucionSolicitud dev "
                + "WHERE dev.liberacionHabilitada = '1' "
                + "AND dev.fechaFinReserva = :hoy ";

        TypedQuery<DevolucionSolicitud> consulta = getEntityManager().createQuery(query, DevolucionSolicitud.class);
        consulta.setParameter("hoy", today);

        log.debug("Query ==> " + consulta.toString());
        List<DevolucionSolicitud> result = consulta.getResultList();

        return result;
    }

    @Override
    public boolean findPstCesionarioWithNumAsignNg(BigDecimal pstId) {
        String squery = "SELECT COUNT(num) FROM NumeracionSolicitada num "
                + "INNER JOIN num.rangos r "
                + "WHERE r.concesionario.id = :pstSolicitante ";
        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("pstSolicitante", pstId);

        Long result = query.getSingleResult();
        return (result != null && result > 0);
    }

    @Override
    public boolean findPstAsignatarioWithNumAsignNg(BigDecimal pstId) {
        String squery = "SELECT COUNT(num) FROM NumeracionSolicitada num "
                + "INNER JOIN num.rangos r "
                + "WHERE r.asignatario.id = :pstSolicitante ";
        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("pstSolicitante", pstId);

        Long result = query.getSingleResult();
        return (result != null && result > 0);
    }

    @Override
    public boolean findPstArrendatarioWithNumAsignNg(BigDecimal pstId) {
        String squery = "SELECT COUNT(num) FROM NumeracionSolicitada num "
                + "INNER JOIN num.rangos r "
                + "WHERE r.arrendatario.id = :pstSolicitante ";
        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("pstSolicitante", pstId);

        Long result = query.getSingleResult();
        return (result != null && result > 0);
    }

    @Override
    public boolean findPstArrendatarioWithNumAsignNng(BigDecimal pstId) {
        String squery = "SELECT COUNT(num) FROM NumeracionSolicitadaNng num "
                + "WHERE num.arrendatario.id = :pstSolicitante";
        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("pstSolicitante", pstId);

        Long result = query.getSingleResult();
        return (result != null && result > 0);
    }

    @Override
    public boolean findPstConcesionarioWithNumAsignNng(BigDecimal pstId) {
        String squery = "SELECT COUNT(num) FROM NumeracionSolicitadaNng num "
                + "WHERE num.concesionario.id = :pstSolicitante";
        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("pstSolicitante", pstId);

        Long result = query.getSingleResult();
        return (result != null && result > 0);
    }

    @Override
    public boolean findPstWithNumAsignMNC(BigDecimal pstId) {
        String squery = "SELECT COUNT(r) FROM RangoMNC r "
                + "WHERE r.asignatario.id = :pstSolicitante";
        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("pstSolicitante", pstId);

        Long result = query.getSingleResult();
        return (result != null && result > 0);
    }

    @Override
    public DevolucionSolicitud findLiberacionRealizadaByPstId(BigDecimal pst) {
        String query = "SELECT dev FROM DevolucionSolicitud dev "
                + "WHERE dev.proveedorSolicitante.id = :pstSol";

        TypedQuery<DevolucionSolicitud> tQuery = getEntityManager().createQuery(query, DevolucionSolicitud.class);
        tQuery.setParameter("pstSol", pst);

        DevolucionSolicitud devolucion = null;
        try {
            devolucion = tQuery.getSingleResult();
            if (log.isDebugEnabled()) {
                log.debug("ODevolucion con Proveedor: " + devolucion.getProveedorSolicitante().getNombreCorto()
                        + " Encontrado");
            }
        } catch (NoResultException nre) {
            if (log.isDebugEnabled()) {
                log.debug("Devolucion con Proveedor: " + devolucion.getProveedorSolicitante().getNombreCorto()
                        + ". No encontrada!");
            }
        }
        return devolucion;
    }

    @Override
    public boolean existeCodigoLiberado(BigDecimal codigoSelect, BigDecimal pstId) {
        String query = "SELECT COUNT(dev) FROM DevolucionSolicitud dev "
                + "INNER JOIN dev.codigosPst cod "
                + "WHERE cod.codigo = :codigoReq "
                + "AND cod.pst.id = :pstSolicitante "
                + "AND dev.fechaImplementacion IS NOT NULL";
        TypedQuery<Long> squery = getEntityManager().createQuery(query, Long.class);
        squery.setParameter("codigoReq", codigoSelect);
        squery.setParameter("pstSolicitante", pstId);

        Long result = squery.getSingleResult();
        return (result != null && result > 0);
    }

    @Override
    public void cambiaFechaLiberacion(DevolucionSolicitud devolucionReq, Date fechaImpl) {
        DevolucionSolicitud devolucion = new DevolucionSolicitud();
        devolucion = getEntityManager().find(DevolucionSolicitud.class, devolucionReq.getId());
        devolucion.setFechaImplementacion(fechaImpl);
        getEntityManager().merge(devolucion);
        getEntityManager().flush();
    }

    @Override
    public boolean checkIfPstHasNumeraciones(BigDecimal idPst){
        String query = "SELECT COUNT(RS)  FROM RangoSerie RS  WHERE RS.asignatario.id = :idCod ";
        String queryD = "SELECT COUNT(RSN) FROM RangoSerieNng RSN WHERE RSN.asignatario.id = :idCod ";
        TypedQuery<Long> squery = getEntityManager().createQuery(query, Long.class);
        squery.setParameter("idCod", idPst);
        Long result =  squery.getSingleResult().longValue();
        TypedQuery<Long> squeryD = getEntityManager().createQuery(queryD, Long.class);
        squeryD.setParameter("idCod", idPst);
        Long resultD = squeryD.getSingleResult();
        return ((result!=null && result > 0)  || (result!=null && resultD>0));

    }
    public boolean checkIfPstHasCPSN(BigDecimal idPst){
        String query = "SELECT COUNT(CCPSN) FROM CodigoCPSN CCPSN WHERE CCPSN.proveedor.id = :idCod" ;
        TypedQuery<Long> squery = getEntityManager().createQuery(query, Long.class);
        squery.setParameter("idCod", idPst);
        Long result = squery.getSingleResult();
        return (result != null && result > 0);
    }
    public boolean checkIfPstHasCPSI(BigDecimal idPst){
        String query = "SELECT COUNT(CCPSI) FROM CodigoCPSI CCPSI WHERE CCPSI.proveedor.id = :idCod ";
        TypedQuery<Long> squery = getEntityManager().createQuery(query, Long.class);
        squery.setParameter("idCod", idPst);
        Long result = squery.getSingleResult();
        return (result != null && result > 0);
    }
    public boolean checkIfPstHasMNC(BigDecimal idPst){
        String query = "SELECT  COUNT(RMNC) FROM RangoMNC RMNC WHERE RMNC.asignatario.id= :idCod" ;
        TypedQuery<Long> squery = getEntityManager().createQuery(query, Long.class);
        squery.setParameter("idCod", idPst);
        Long result = squery.getSingleResult();
        return (result != null && result > 0);
    }

    public boolean deleteDevolucionSolicitud(DevolucionSolicitud devolucionSolicitud){
        boolean eliminado = false;
        String strQuery = "DELETE FROM DevolucionSolicitud dS WHERE dS.id = :id";

        try {
            Query query = getEntityManager().createQuery(strQuery);
            query.setParameter("id", devolucionSolicitud.getId());
            query.executeUpdate();
            eliminado = true;
        } catch (Exception e) {
            log.error(e.toString());
        }
        return eliminado;
    }

    @Override
    public boolean liberarCodigo(BigDecimal idCodigo) {
        boolean actualizado=false;
        String strQuery = "UPDATE CatalogoCodigosPst CCP SET CCP.concesionVigente=0 " +
                " WHERE CCP.id= :idCodigo  " ;
        try {
            Query query = getEntityManager().createQuery(strQuery);
            query.setParameter("idCodigo", idCodigo);
            query.executeUpdate();
            actualizado = true;
        } catch (Exception e) {
            log.error(e.toString());
        }
        return actualizado;
    }

}
