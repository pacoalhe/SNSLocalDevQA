package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NngSolicitudAsignacion;

public interface INngSolicitudAsignacionDao extends IBaseDAO<NngSolicitudAsignacion> {

    List<NngSolicitudAsignacion> findAll();

    NngSolicitudAsignacion saveOrUpdateSolAsignacion(NngSolicitudAsignacion entidad);

    List<NngSolicitudAsignacion> findByIdSolicitud(BigDecimal idSolicitud);

}
