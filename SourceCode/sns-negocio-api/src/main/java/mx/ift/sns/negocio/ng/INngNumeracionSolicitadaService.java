package mx.ift.sns.negocio.ng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NumSolicitadaNngAutoEntity;
import mx.ift.sns.modelo.nng.NumeracionSolicitadaNng;

public interface INngNumeracionSolicitadaService {
	 /**
     * Consulta de todos las numeraciones no geográficas solicitadas
     * @return listado de NumeracionSolicitada
     */
    List<NumeracionSolicitadaNng> findAll() throws Exception;

    /**
     * Consulta de info para la numeracion no geográficas solicitada mediante identificador de solicitud
     * @return listado de NumeracionSolicitada
     */
    List<NumSolicitadaNngAutoEntity> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
