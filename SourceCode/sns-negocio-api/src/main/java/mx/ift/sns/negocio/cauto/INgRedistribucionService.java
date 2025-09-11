package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NgRedistribucionSolicitada;

public interface INgRedistribucionService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de NgRedistribucionSolicitada
     */
    List<NgRedistribucionSolicitada> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objeto entidad
     * @return object NgRedistribucionSolicitada
     */
    NgRedistribucionSolicitada saveOrUpdateRedistSolicitada(NgRedistribucionSolicitada entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param BigDecimal idSolicitud
     * @return listado de NgRedistribucionSolicitada
     */
    List<NgRedistribucionSolicitada> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
