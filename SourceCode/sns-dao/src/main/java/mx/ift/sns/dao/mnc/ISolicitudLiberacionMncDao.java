package mx.ift.sns.dao.mnc;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.mnc.liberacion.DetalleConsultaLiberacionMNC;

/*
 * Interfaz del DAO de SolicitudLiberacionMnc que apoya en la consulta de base de datos de los MNC.
 * @author MAVO
 * @version 1.0
 * @since 20 de septiembre de 2023 
 */
public interface ISolicitudLiberacionMncDao extends IBaseDAO<SolicitudLiberacionMnc> {

	/**
     * Recupera una solicitud de liberación por su identificador.
     * @param pConsecutivo Identificador de la solicitud.
     * @return SolicitudLiberacionMnc
     */
	SolicitudLiberacionMnc getSolicitudLiberacionById(BigDecimal pConsecutivo);
	
    /***
     * Obtiene la lista solicitudes de liberación de MNC de la base de datos
     * @return lista de solicitudes de  liberación de MNC
     * @throws Exception
     */
     List<DetalleConsultaLiberacionMNC> getListSolicitudesLiberacionMnc(FiltroBusquedaSolicitudesMNC filtros)throws Exception;
    
    /**
     * Obtiene el número de Solicitudes de liberación de la base de datos
     * @return lista de solicitudes de  liberación de MNC
     * @throws Exception
     */
     Integer findAllSolicitudesLiberacioMnCCount (FiltroBusquedaSolicitudesMNC filtros)throws Exception;
    
    /**
     * Recupera una Solicitud de Liberación de Mnc  de la base de datos con todas sus dependencias cargadas.
     * @param pConsecutivo, consecutivo por el que se busca
     * @return lista de solicitudes de  liberación de MNC
     * @throws Exception
     */
     SolicitudLiberacionMnc getSolicitudLiberacionMncEagerLoad (BigDecimal pConsecutivo)throws Exception;
     

    
    
}
