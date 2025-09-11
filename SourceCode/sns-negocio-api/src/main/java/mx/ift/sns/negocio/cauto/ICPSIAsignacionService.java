package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CPSIAutoAsignacion;

public interface ICPSIAsignacionService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de CPSIAutoAsignacion
     */
    List<CPSIAutoAsignacion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object CPSIAutoAsignacion
     */
    CPSIAutoAsignacion saveOrUpdateCPSIAsignacion(CPSIAutoAsignacion entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de CPSIAutoAsignacion
     */
    List<CPSIAutoAsignacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
