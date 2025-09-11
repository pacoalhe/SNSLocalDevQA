package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.MNCAutoCesion;

public interface IMNCCesionService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de MNCAutoCesion
     */
    List<MNCAutoCesion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object MNCAutoCesion
     */
    MNCAutoCesion saveOrUpdateMNCCesion(MNCAutoCesion entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de MNCAutoCesion
     */
    List<MNCAutoCesion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
