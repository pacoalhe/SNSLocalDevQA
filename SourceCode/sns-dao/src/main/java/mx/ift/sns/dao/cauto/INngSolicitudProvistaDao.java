package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NngSolicitudProvista;

public interface INngSolicitudProvistaDao {
	/**
     * Consulta de todos los Reportes de Utilización de Numeración No Geográfica Provista
     * @return listado de NngSolicitudProvista
     */
    List<NngSolicitudProvista> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de un reporte de utilizacion de numeracion nacional
     * @return object NumeracionSolicitada
     */
    NngSolicitudProvista saveOrUpdateSolicitudProvistaNng(NngSolicitudProvista entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @return listado de NngSolicitudProvista
     */
    List<NngSolicitudProvista> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
