package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NngSolcitudClaveServicio;

public interface INngSolicitudClaveServicioService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de NumeracionSolicitada
     */
    List<NngSolcitudClaveServicio> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @return object NumeracionSolicitada
     */
    NngSolcitudClaveServicio saveOrUpdateSolClaveServicio(NngSolcitudClaveServicio entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @return listado de NumeracionSolicitada
     */
    List<NngSolcitudClaveServicio> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
