package mx.ift.sns.dao.solicitud.implementation;

import java.util.Collections;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.solicitud.IEstadoSolicitudDao;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

/**
 * Implementación de los métodos para base de datos de estados de solicitud.
 */
@Named
public class EstadoSolicitudDaoImpl extends BaseDAO<EstadoSolicitud> implements IEstadoSolicitudDao {

    @SuppressWarnings("unchecked")
    @Override
    public List<EstadoSolicitud> findAllEstadosSolicitud() {
        return getEntityManager().createQuery("SELECT es FROM EstadoSolicitud es ORDER BY es.descripcion")
                .getResultList();
    }
    
    @SuppressWarnings("unchecked")
	@Override
    public List<EstadoSolicitud> findAllEstadosTramiteSolicitud() {
        return getEntityManager().createQuery("SELECT es FROM EstadoSolicitud es "
        		+ "WHERE es.tipoTramite = '" + EstadoSolicitud.TIPO_TRAMITE_SOLICITUD + "' "
        		+ "OR es.tipoTramite = '" + EstadoSolicitud.TIPO_TRAMITE_AMBOS + "' "
        		+ "ORDER BY es.descripcion")
                .getResultList();
    }
    
    @SuppressWarnings("unchecked")
	@Override
    public List<EstadoSolicitud> findAllEstadosTramiteRU() {
        return getEntityManager().createQuery("SELECT es FROM EstadoSolicitud es "
        		+ "WHERE es.tipoTramite = '" + EstadoSolicitud.TIPO_TRAMITE_REPORTE + "' "
        		+ "OR es.tipoTramite = '" + EstadoSolicitud.TIPO_TRAMITE_AMBOS + "' "
        		+ "ORDER BY es.descripcion")
                .getResultList();
    }

    @Override
    public EstadoSolicitud getEstadoSolicitudById(String pIdSolicitud) {
        return getEntityManager().find(EstadoSolicitud.class, pIdSolicitud);
    }

    @Override
    public List<EstadoSolicitud> findAllEstadosTramiteSolicitudAndErrores() {
        Query query = getEntityManager().createQuery("SELECT es FROM EstadoSolicitud es WHERE es.tipoTramite = :tipoTramite1 or es.tipoTramite = :tipoTramite2 or es.codigo= :idError");
        query.setParameter("tipoTramite1", EstadoSolicitud.TIPO_TRAMITE_SOLICITUD);
        query.setParameter("tipoTramite2", EstadoSolicitud.TIPO_TRAMITE_AMBOS);
        query.setParameter("idError", EstadoSolicitud.SOLICITUD_CON_ERRORES);
        return query.getResultList();
    }
}
