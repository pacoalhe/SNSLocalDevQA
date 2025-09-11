package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NumAutoLiberacion;

public interface INumLiberacionService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de NumeracionSolicitada
     */
    List<NumAutoLiberacion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @return object NumeracionSolicitada
     */
    NumAutoLiberacion saveOrUpdateNumLiberacion(NumAutoLiberacion entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @return listado de NumeracionSolicitada
     */
    List<NumAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

}
