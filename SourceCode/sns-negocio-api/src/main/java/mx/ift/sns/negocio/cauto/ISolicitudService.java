package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.SolicitudAutoEntity;
import mx.ift.sns.modelo.solicitud.Solicitud;

public interface ISolicitudService {

    /**
     * Consulta de todos las solicitudes en sol_solicitud
     * @return listado de solicitudes
     */
    List<Solicitud> findAll() throws Exception;

    /**
     * Consulta de info para la sol_solicitud mediante identificador de archivo
     * @return object solicitud
     */
    // SolicitudAutoEntity findByIdArchivo(BigDecimal idArchivo) throws Exception;

    /**
     * Metodo que permite realizar el guardado de una solicitud
     * @return object solicitud
     */
    SolicitudAutoEntity saveOrUpdateSolicitud(SolicitudAutoEntity entidad) throws Exception;

    /**
     * Consulta de info para la sol_solicitud mediante identificador del folioVE
     * @return object solicitud
     */
    SolicitudAutoEntity findByFolioVE(BigDecimal idFolio) throws Exception;

    /**
     * Consulta si existe sol_solicitud mediante identificador del folioVE
     * @return boolean
     */
    boolean existSolByFolioVE(BigDecimal idFolio) throws Exception;

    /**
     * Consulta si existe sol_solicitud mediante identificador del folioVE y que sea diferente a la solicitud
     * @return boolean
     */
    boolean existSolByFolioVEAndDiferentSolicitud(BigDecimal idFolio, BigDecimal idSolicitud);



}
