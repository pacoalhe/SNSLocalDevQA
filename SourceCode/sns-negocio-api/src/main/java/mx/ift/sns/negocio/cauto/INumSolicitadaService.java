package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NumSolicitadaAutoEntity;
import mx.ift.sns.modelo.ng.NumeracionSolicitada;

public interface INumSolicitadaService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de NumeracionSolicitada
     */
    List<NumeracionSolicitada> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @return object NumeracionSolicitada
     */
    NumSolicitadaAutoEntity saveOrUpdateNumSolicitada(NumSolicitadaAutoEntity entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @return listado de NumeracionSolicitada
     */
    List<NumSolicitadaAutoEntity> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

}
