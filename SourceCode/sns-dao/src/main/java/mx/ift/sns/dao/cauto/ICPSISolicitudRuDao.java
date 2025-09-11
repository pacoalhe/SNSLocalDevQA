package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CPSISolcititudRu;


public interface ICPSISolicitudRuDao {
	/**
     * Consulta de todos los Reporte de Utilización de CPSN
     * @return listado de CPSNSolicitudRu
     */
    List<CPSISolcititudRu> findAll() throws Exception;

    /**
     * Metodo que permite realizar el guardado de un Reporte de Utilización de CPSN
     * @return object CPSNSolicitudRu
     */
    CPSISolcititudRu saveOrUpdateCpsiSolicitudRu(CPSISolcititudRu entidad) throws Exception;

    /**
     * Consulta de info para la numeracion solicitada mediante identificador de solicitud
     * @return listado de CPSNSolicitudRu
     */
    List<CPSISolcititudRu> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
