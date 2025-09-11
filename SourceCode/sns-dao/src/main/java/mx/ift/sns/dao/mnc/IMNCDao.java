package mx.ift.sns.dao.mnc;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.MNCPK;

/** Interfaz del dao de código de red móvil. */
public interface IMNCDao extends IBaseDAO<MNC> {

	/**
	 * Método para obtener un registro por identificador/llave primaria
	 * @param id: identificador del registro que se busca
	 * @return MNC: entidad encontrada
	 */
	MNC getMNCbyId(MNCPK id);

	/***
	 * Método que permite la consulta del objeto MNC a partir del enetero mnc
	 * @param mnc los 3 dígitos del mnc en integer
	 * @return el objeto MNC con su estructura
	 */
	MNC findMNCComplete (Integer mnc);
	
	/**
	 * Método que obtiene todos los MNC que esten libres o 
	 * que ya esten asignados pero que tengan el 100% de los MSIN ocupados por id de la estructura
	 * 
	 * @param idEstructura: identificador del tipo de estructura
	 * @return List<MNC>: Lista de MNC encontrados
	 */
	List<MNC> obtenerMNCCompletosPorIdEstructura(BigDecimal idEstructura);

	/**
	 * Método que obtiene todos los MNC que esten asignados y que tengan menos del 100% de los MSIN ocupados
	 * por id de la estructura
	 * 
	 * @param idEstructura: identificador del tipo de estructura
	 * @return List<MNC>: Lista de MNC encontrados
	 */
	List<MNC> obtenerMNCIncompletosPorIdEstructura(BigDecimal idEstructura);

	/**
	 * Método que obtiene todos los MNC que esten asignados y que tengan menos del 100% de los MSIN ocupados
	 * por id del asignatario
	 * 
	 * @param idPSTAsignatario: identificador del proveedor asignado
	 * @return List<MNC>: Lista de MNC encontrados
	 */
	List<MNC> obtenerMNCIncompletosPorIdPSTAsignatario(BigDecimal idPSTAsignatario);

	/**
	 * Método que obtiene todos los MNC que esten asignados por id del asignatario
	 * 
	 * @param idPSTAsignatario: identificador del proveedor asignado
	 * @return List<MNC>: Lista de MNC encontrados
	 */
	List<MNC> obtenerMNCPorIdPSTAsignatario(BigDecimal idPSTAsignatario);
}
