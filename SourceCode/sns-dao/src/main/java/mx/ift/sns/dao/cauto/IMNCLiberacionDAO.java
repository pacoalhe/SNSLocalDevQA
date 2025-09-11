package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.MNCAutoLiberacion;
import mx.ift.sns.modelo.cauto.MNCAutoLiberacionSolicitada;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

public interface IMNCLiberacionDAO extends IBaseDAO<MNCAutoLiberacion> {
	
	 /**
     * Consulta de todos las numeraciones solicitadas
     * @return listado de MNCAutoLiberacion
     */
    List<MNCAutoLiberacion> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de una numeracion solicitada
     * @param objetct entidad
     * @return object MNCAutoLiberacion
     */
    MNCAutoLiberacion saveOrUpdateMNCLiberacion(MNCAutoLiberacion entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de MNCAutoLiberacion
     */
    List<MNCAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
    
    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @param Bigdecimal idSolicitud
     * @return objeto de MNCAutoLiberacionSolicitada
     */
    List<MNCAutoLiberacionSolicitada> findLiberacionByIdSolicitud(BigDecimal idSolicitud) throws Exception;
    
    /**
     * Obtiene el estatus de una solicitud de liberación de MNC
     * @param solicitud de liberación de MNC
     * @return Estatus de la solicitud
     * @throws Exception
     */
    public EstadoSolicitud getEstatusSolicitud(SolicitudLiberacionMnc solicitud) throws Exception;
}
