package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CPSNAutoLiberacion;

public interface ICPSNLiberacionService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de CPSNAutoLiberacion
     */
    List<CPSNAutoLiberacion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object CPSNAutoLiberacion
     */
    CPSNAutoLiberacion saveOrUpdateCPSNLiberacion(CPSNAutoLiberacion entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de CPSNAutoLiberacion
     */
    List<CPSNAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
