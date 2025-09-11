package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CPSIAutoLiberacion;

public interface ICPSILiberacionService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de CPSIAutoLiberacion
     */
    List<CPSIAutoLiberacion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object CPSIAutoLiberacion
     */
    CPSIAutoLiberacion saveOrUpdateCPSILiberacion(CPSIAutoLiberacion entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de CPSIAutoLiberacion
     */
    List<CPSIAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
