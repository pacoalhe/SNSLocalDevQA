package mx.ift.sns.negocio.cidn.devolucion;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.SolicitudAutoDevolucionLiberacion;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;

/** Solicitud Auto Devolucion en Codigos de ID PSTs. */
public interface ISolicitudAutoDevolucionService {

    SolicitudAutoDevolucionLiberacion saveOrUptade(SolicitudAutoDevolucionLiberacion solicitud);

    List<DevolucionSolicitud> findAllDevolucionesSolicitadas(BigDecimal idSolicitud) throws Exception;
}
