package mx.ift.sns.negocio.cauto;

import java.util.List;

import mx.ift.sns.modelo.cauto.SolicitudAutoAsignacion;

public interface ISolicitudAutoAsignacionService {

    /**
     * Consulta de todos las solicitudes en sol_solicitud
     * @return listado de solicitudes
     */
    List<SolicitudAutoAsignacion> findAll() throws Exception;

    SolicitudAutoAsignacion saveOrUpdateSolAsignacion(SolicitudAutoAsignacion entidad) throws Exception;

}
