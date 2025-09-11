package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CPSIAutoCesion;

public interface ICPSICesionService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de NgCesionSolicitada
     */
    List<CPSIAutoCesion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object NgCesionSolicitada
     */
    CPSIAutoCesion saveOrUpdateCPSICesion(CPSIAutoCesion entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de NgCesionSolicitada
     */
    List<CPSIAutoCesion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
