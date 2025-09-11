package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NgLiberacionSolicitada;

public interface INgLiberacionSolicitadaService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de NumeracionSolicitada
     */
    List<NgLiberacionSolicitada> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objeto entidad
     * @return object NumeracionSolicitada
     */
    NgLiberacionSolicitada saveOrUpdateLibSolicitada(NgLiberacionSolicitada entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param BigDecimal idSolicitud
     * @return listado de NumeracionSolicitada
     */
    List<NgLiberacionSolicitada> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

}
