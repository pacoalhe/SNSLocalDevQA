package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NumAutoCesion;

public interface INumCesionService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de NumeracionSolicitada
     */
    List<NumAutoCesion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @return object NumeracionSolicitada
     */
    NumAutoCesion saveOrUpdateNumCesion(NumAutoCesion entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @return listado de NumeracionSolicitada
     */
    List<NumAutoCesion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

}
