package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CPSNAutoCesion;

public interface ICPSNCesionService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de NgCesionSolicitada
     */
    List<CPSNAutoCesion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object NgCesionSolicitada
     */
    CPSNAutoCesion saveOrUpdateCPSNCesion(CPSNAutoCesion entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de NgCesionSolicitada
     */
    List<CPSNAutoCesion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
