package mx.ift.sns.dao.cidn.devolucion;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.SolicitudAutoDevolucionLiberacion;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;

public interface ISolicitudAutoDevolucionDao extends IBaseDAO<SolicitudAutoDevolucionLiberacion> {

    List<DevolucionSolicitud> findAllDevoluciones(BigDecimal idSolicitud);

}
