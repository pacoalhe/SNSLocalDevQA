package mx.ift.sns.dao.mnc;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;

@SuppressWarnings("rawtypes")
public interface IReporteAnalisisAsignacionMNCDao extends IBaseDAO {

	/**
	 * Método que obtiene la información para la tabla de MNC Asignados al PST
	 * 
	 * @param idPst: Identificado del proveedor
	 * @return List<Object[]> : Lista con los registros encontrados
	 * @throws Exception
	 */
	List<Object[]> obtenerInformacionMNCAsignadosPST(BigDecimal idPst) throws Exception;

	/**
	 * Método que obtiene la información para la tabla de MSIN Asignados al PST
	 * 
	 * @param idPst: Identificado del proveedor
	 * @return List<Object[]> : Lista con los registros encontrados
	 * @throws Exception
	 */
	List<Object[]> obtenerInformacionMSINAsignadosPST(BigDecimal idPst) throws Exception;

	/**
	 * Método que obtiene la información para la tabla de MSIN Adicionales
	 * 
	 * @param idPst: Identificado del proveedor
	 * @return List<Object[]> : Lista con los registros encontrados
	 * @throws Exception
	 */
	List<Object[]> obtenerInformacionMSINAdicionalesPST(BigDecimal idPst) throws Exception;
}
