package mx.ift.sns.dao.mnc;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.mnc.EstructuraMNC;

/**
 * Interfaz EstructuraMNC DAO.
 */
public interface IEstructuraMNCDao extends IBaseDAO<EstructuraMNC> {
	
	/**
	 * Método para obtener un registro por identificador/llave primaria
	 * 
	 * @param idEstructuraMNC: identificador del registro que se busca
	 * @return EstructuraMNC: entidad encontrada
	 */
	EstructuraMNC getTipoEstructuraById(BigDecimal idEstructuraMNC);

	/**
	 * Método para obtener todos los tipos de estructuras programaticas ordenadas por id
	 * 
	 * @return List<EstructuraMNC>: lista encontrada
	 */
	public List<EstructuraMNC> findAllTiposEstructuras();
}
