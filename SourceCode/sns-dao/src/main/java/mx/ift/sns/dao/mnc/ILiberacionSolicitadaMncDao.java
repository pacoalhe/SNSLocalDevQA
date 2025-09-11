package mx.ift.sns.dao.mnc;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;

/**
 * Interfaz del DAO del listado de códigos a liberar de MNC que apoya en la consulta de base de datos.
 * @author MAVO
 * @since 26 de septiembre de 2023
 * @version 1.0
 */
public interface ILiberacionSolicitadaMncDao extends IBaseDAO<LiberacionSolicitadaMnc>{

	/**
	 * Método que obtiene los datos solicitados de una liberación MNC
	 * @param solicitud de liberación MNC
	 * @return los datos a liberar de la solicitud
	 * @throws Exception
	 */
	LiberacionSolicitadaMnc getDatosSolicitud(SolicitudLiberacionMnc solicitud)throws Exception;
}
