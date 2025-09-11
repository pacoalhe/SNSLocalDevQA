package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INngSolicitudAsignacionDao;
import mx.ift.sns.modelo.cauto.NngSolicitudAsignacion;

@Named
public class NngSolicitudAsignacionImpl extends BaseDAO<NngSolicitudAsignacion> implements INngSolicitudAsignacionDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(NngSolicitudAsignacionImpl.class);

    @Override
    public List<NngSolicitudAsignacion> findAll() {
        String query = "SELECT t FROM NngSolicitudAsignacion t ORDER BY t.idSolicitud DESC";

        TypedQuery<NngSolicitudAsignacion> consulta = getEntityManager().createQuery(query,
                NngSolicitudAsignacion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<NngSolicitudAsignacion> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public NngSolicitudAsignacion saveOrUpdateSolAsignacion(NngSolicitudAsignacion entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<NngSolicitudAsignacion> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM NngSolicitudAsignacion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<NngSolicitudAsignacion> consulta = getEntityManager().createQuery(query,
                NngSolicitudAsignacion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<NngSolicitudAsignacion> listado = consulta.getResultList();

        return listado;
    }

}
