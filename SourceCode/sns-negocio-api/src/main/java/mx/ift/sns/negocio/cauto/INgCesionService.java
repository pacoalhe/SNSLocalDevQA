package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NgCesionSolicitada;

public interface INgCesionService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de NgCesionSolicitada
     */
    List<NgCesionSolicitada> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object NgCesionSolicitada
     */
    NgCesionSolicitada saveOrUpdateNgCesion(NgCesionSolicitada entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de NgCesionSolicitada
     */
    List<NgCesionSolicitada> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

}
