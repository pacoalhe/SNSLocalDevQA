package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracion;

public interface ICIRIntegracionService {

	/**
     * Consulta de todos los registros solicitados
     * @return listado de CIRSolicitudIntegracionIdoNN
     */
    List<CIRSolicitudIntegracion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object CIRSolicitudIntegracionIdoNN
     */
    CIRSolicitudIntegracion saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracion entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de CIRSolicitudIntegracionIdoNN	
     */
    List<CIRSolicitudIntegracion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
