package mx.ift.sns.dao.cauto.implementation;

import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ISolicitudAutoAsignacionDao;
import mx.ift.sns.modelo.cauto.SolicitudAutoAsignacion;

@Named
public class SolicitudAsignacionAutomaticaImpl extends BaseDAO<SolicitudAutoAsignacion>
        implements ISolicitudAutoAsignacionDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudAsignacionAutomaticaImpl.class);

    @Override
    public List<SolicitudAutoAsignacion> findAll() {
        String query = "SELECT t FROM SolicitudAutoAsignacion t ORDER BY t.idSolicitud DESC";

        TypedQuery<SolicitudAutoAsignacion> consulta = getEntityManager().createQuery(query,
                SolicitudAutoAsignacion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<SolicitudAutoAsignacion> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public SolicitudAutoAsignacion saveOrUpdateSolAsignacion(SolicitudAutoAsignacion entidad) {
        return this.saveOrUpdate(entidad);
    }

}
