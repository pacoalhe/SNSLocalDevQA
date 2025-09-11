package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NngSolicitudAsignacion;

public interface INngSolicitudAsignacionService {

    List<NngSolicitudAsignacion> findAll() throws Exception;

    NngSolicitudAsignacion saveOrUpdateSolAsignacion(NngSolicitudAsignacion entidad) throws Exception;

    List<NngSolicitudAsignacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
