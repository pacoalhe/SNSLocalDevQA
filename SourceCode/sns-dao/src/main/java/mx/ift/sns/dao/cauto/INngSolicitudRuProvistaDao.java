package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;


import mx.ift.sns.modelo.cauto.NngSolicitudRuProvista;

public interface INngSolicitudRuProvistaDao {
	/**
     * Consulta de todos los Reportes de Utilización de Numeración Nacional Provista
     * @return listado de NngSolicitudRuProvista
     */
    List<NngSolicitudRuProvista> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de un reporte de utilizacion de numeracion nacional
     * @return object NumeracionSolicitada
     */
    NngSolicitudRuProvista saveOrUpdateSolicitudRuProvistaNng(NngSolicitudRuProvista entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @return listado de NngSolicitudRuProvista
     */
    List<NngSolicitudRuProvista> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
