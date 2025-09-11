package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NngCesionSolicitada;
import mx.ift.sns.modelo.cauto.NngLiberacionCancelacionSolicitada;
import mx.ift.sns.modelo.cauto.NngLiberacionDevolucionSolicitada;
import mx.ift.sns.modelo.cauto.NumSolicitadaNngAutoEntity;
import mx.ift.sns.modelo.nng.NumeracionSolicitadaNng;

public interface INumNngSolicitadaService {

    /**
     * Consulta de todos las numeraciones no geográfica solicitadas
     * @return listado de NumeracionSolicitadaNng
     */
    List<NumeracionSolicitadaNng> findAll() throws Exception;

    /**
     * Consulta de info para la numeracion no geográfica solicitada mediante identificador de solicitud
     * @return listado de NumeracionSolicitadaNng
     */
    List<NumSolicitadaNngAutoEntity> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

    /**
     * Obtiene los datos de la numeración de una solicitud
     * @param idSolicitud 
     * @return lista de nuemraciones pertenecientes a la solicitud 
     */
    List<NngLiberacionCancelacionSolicitada> findByIdSolicitudLiberacionCancelacion(BigDecimal idSolicitud);

    /**
     * Obtiene los datos de la numeración de una solicitud
     * @param idSolicitud 
     * @return lista de nuemraciones pertenecientes a la solicitud 
     */
    List<NngCesionSolicitada> findByIdSolicitudCesionNNGEsp(BigDecimal idSolicitud);
    
    /**
     * Obtiene los datos de la numeración de una solicitud
     * @param idSolicitud 
     * @return lista de nuemraciones pertenecientes a la solicitud 
     */
    List<NngCesionSolicitada> findByIdSolicitudCesionNNGBlo(BigDecimal idSolicitud);


    /**
     * Obtiene los datos de la numeración de una solicitud
     * @param idSolicitud 
     * @return lista de nuemraciones pertenecientes a la solicitud 
     */
    List<NngLiberacionDevolucionSolicitada> findByIdSolicitudLiberacionDevolucion(BigDecimal idSolicitud);
}
