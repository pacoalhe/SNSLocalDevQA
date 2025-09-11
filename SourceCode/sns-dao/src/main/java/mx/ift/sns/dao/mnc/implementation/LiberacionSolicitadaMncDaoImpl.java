package mx.ift.sns.dao.mnc.implementation;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.mnc.ILiberacionSolicitadaMncDao;
import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;

/**
 * Implementación del DAO del listado de códigos a liberar de MNC que apoya en la consulta de base de datos.
 * @author MAVO
 * @since 26 de septiembre de 2023
 * @version 1.0
 */
public class LiberacionSolicitadaMncDaoImpl extends BaseDAO<LiberacionSolicitadaMnc>implements ILiberacionSolicitadaMncDao {
	
	@Override
    public LiberacionSolicitadaMnc getDatosSolicitud(SolicitudLiberacionMnc solicitud)throws Exception{
		//WTF -_-
		return null;
    }

}
