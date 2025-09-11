package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CPSNSolicitudRu;


public interface ICPSNSolicitudRuDao {
	
	/**
     * Consulta de todos los Reporte de Utilización de CPSN
     * @return listado de CPSNSolicitudRu
     */
    List<CPSNSolicitudRu> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de un Reporte de Utilización de CPSN
     * @return object CPSNSolicitudRu
     */
    CPSNSolicitudRu saveOrUpdateCpsnSolicitudRu(CPSNSolicitudRu entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @return listado de CPSNSolicitudRu
     */
    List<CPSNSolicitudRu> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

}
