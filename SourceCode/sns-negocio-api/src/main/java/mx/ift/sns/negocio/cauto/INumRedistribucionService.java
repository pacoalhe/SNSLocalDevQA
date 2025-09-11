package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NgAutoRedistribucion;

public interface INumRedistribucionService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de NumeracionSolicitada
     */
    List<NgAutoRedistribucion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @return object NumeracionSolicitada
     */
    NgAutoRedistribucion saveOrUpdateNumRedistribucion(NgAutoRedistribucion entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @return listado de NumeracionSolicitada
     */
    List<NgAutoRedistribucion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

}
