package mx.ift.sns.dao.cidn.devolucion.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cidn.devolucion.ISolicitudAutoDevolucionDao;
import mx.ift.sns.modelo.cauto.SolicitudAutoDevolucionLiberacion;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;

public class SolicitudAutoDevolucionImpl extends BaseDAO<SolicitudAutoDevolucionLiberacion>
        implements ISolicitudAutoDevolucionDao {

    /** Logger. */
    private static final Logger log = LoggerFactory.getLogger(SolicitudAutoDevolucionImpl.class);

    @Override
    public List<DevolucionSolicitud> findAllDevoluciones(BigDecimal idSolicitud) {
        String query = "SELECT d FROM DevolucionSolicitud d WHERE d.solicitudDevolucion.id = :idSolicitud";

        TypedQuery<DevolucionSolicitud> consulta = getEntityManager().createQuery(query,
                DevolucionSolicitud.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        log.info("Query=> " + consulta.toString());
        List<DevolucionSolicitud> listado = consulta.getResultList();

        return listado;
    }

}
