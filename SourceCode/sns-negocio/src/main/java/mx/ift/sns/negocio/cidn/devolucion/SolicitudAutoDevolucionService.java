package mx.ift.sns.negocio.cidn.devolucion;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cidn.devolucion.ISolicitudAutoDevolucionDao;
import mx.ift.sns.modelo.cauto.SolicitudAutoDevolucionLiberacion;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;

@Stateless(name = "SolicitudAutoDevolucionService", mappedName = "SolicitudAutoDevolucionService")
@Remote(ISolicitudAutoDevolucionService.class)
public class SolicitudAutoDevolucionService implements ISolicitudAutoDevolucionService {

    /** DAO de Solicitude de Devolucion Codigos ID Pst. */
    @Inject
    private ISolicitudAutoDevolucionDao solicitudDevolucionDao;

    public SolicitudAutoDevolucionLiberacion saveOrUptade(SolicitudAutoDevolucionLiberacion solicitud) {
        return solicitudDevolucionDao.saveOrUpdate(solicitud);
    }

    @Override
    public List<DevolucionSolicitud> findAllDevolucionesSolicitadas(BigDecimal idSolicitud) throws Exception {
        return solicitudDevolucionDao.findAllDevoluciones(idSolicitud);
    }

}
