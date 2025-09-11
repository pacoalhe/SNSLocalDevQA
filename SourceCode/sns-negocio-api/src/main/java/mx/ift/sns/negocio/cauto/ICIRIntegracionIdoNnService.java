package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionIdoNN;

public interface ICIRIntegracionIdoNnService {

	/**
     * Consulta de todos los registros solicitados
     * @return listado de CIRSolicitudIntegracionIdoNN
     */
    List<CIRSolicitudIntegracionIdoNN> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object CIRSolicitudIntegracionIdoNN
     */
    CIRSolicitudIntegracionIdoNN saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionIdoNN entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de CIRSolicitudIntegracionIdoNN	
     */
    List<CIRSolicitudIntegracionIdoNN> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
