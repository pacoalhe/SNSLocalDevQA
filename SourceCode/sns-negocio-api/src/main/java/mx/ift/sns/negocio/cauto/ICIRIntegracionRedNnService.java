package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedNN;

public interface ICIRIntegracionRedNnService {

	/**
     * Consulta de todos los registros solicitados
     * @return listado de CIRSolicitudIntegracionRedNN
     */
    List<CIRSolicitudIntegracionRedNN> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object CIRSolicitudIntegracionRedNN
     */
    CIRSolicitudIntegracionRedNN saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionRedNN entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de CIRSolicitudIntegracionRedNN	
     */
    List<CIRSolicitudIntegracionRedNN> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
