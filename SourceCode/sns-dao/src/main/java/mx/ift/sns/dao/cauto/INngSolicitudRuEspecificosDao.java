package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NngSolicitudRuEspecificos;

public interface INngSolicitudRuEspecificosDao {
	/**
     * Consulta de todos los Reportes de Utilización de Números No Geográficos Específicos
     * @return listado de NngSolicitudRuEspecificos
     */
    List<NngSolicitudRuEspecificos> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de un Reporte de Utilización de Números No Geográficos Específicos
     * @return object NngSolicitudRuEspecificos
     */
    NngSolicitudRuEspecificos saveOrUpdateSolicitudRuEspecificosNng(NngSolicitudRuEspecificos entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @return listado de NngSolicitudRuEspecificos
     */
    List<NngSolicitudRuEspecificos> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
