package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedEspNNG;

public interface ICIRIntegracionRedEspNngService {

	/**
     * Consulta de todos los registros solicitados
     * @return listado de CIRSolicitudIntegracionRedEspNNG
     */
    List<CIRSolicitudIntegracionRedEspNNG> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object CIRSolicitudIntegracionRedEspNNG
     */
    CIRSolicitudIntegracionRedEspNNG saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionRedEspNNG entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de CIRSolicitudIntegracionRedEspNNG	
     */
    List<CIRSolicitudIntegracionRedEspNNG> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
