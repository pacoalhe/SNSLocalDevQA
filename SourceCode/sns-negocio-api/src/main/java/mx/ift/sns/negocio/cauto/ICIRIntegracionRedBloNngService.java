package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedBloNNG;

public interface ICIRIntegracionRedBloNngService {

	/**
     * Consulta de todos los registros solicitados
     * @return listado de CIRSolicitudIntegracionRedBloNNG
     */
    List<CIRSolicitudIntegracionRedBloNNG> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object CIRSolicitudIntegracionRedBloNNG
     */
    CIRSolicitudIntegracionRedBloNNG saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionRedBloNNG entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de CIRSolicitudIntegracionRedBloNNG	
     */
    List<CIRSolicitudIntegracionRedBloNNG> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
