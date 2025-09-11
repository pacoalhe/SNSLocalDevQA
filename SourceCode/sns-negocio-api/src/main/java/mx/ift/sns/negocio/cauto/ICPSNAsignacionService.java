package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CPSNAutoAsignacion;
import mx.ift.sns.modelo.cauto.CPSNNumeracionSolicitada;

public interface ICPSNAsignacionService {

    /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de CPSNAutoAsignacion
     */
    List<CPSNAutoAsignacion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object CPSNAutoAsignacion
     */
    CPSNAutoAsignacion saveOrUpdateCPSNAsignacion(CPSNAutoAsignacion entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de CPSNAutoAsignacion
     */
    List<CPSNAutoAsignacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

    /**
     * Método para obtener las numeraciones solicitadas
     * @param idSolicitud
     * @return
     * @throws Exception
     */
    List<CPSNNumeracionSolicitada> findNumeracionSolicitadaByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
