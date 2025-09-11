package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionIdaNN;

public interface ICIRIntegracionIdaNnService {

	/**
     * Consulta de todos los registros solicitados
     * @return listado de CIRSolicitudIntegracionIdaNN
     */
    List<CIRSolicitudIntegracionIdaNN> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object CIRSolicitudIntegracionIdaNN
     */
    CIRSolicitudIntegracionIdaNN saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionIdaNN entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de CIRSolicitudIntegracionIdaNN	
     */
    List<CIRSolicitudIntegracionIdaNN> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
