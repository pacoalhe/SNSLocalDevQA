package mx.ift.sns.dao.mnc;

import java.math.BigDecimal;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.mnc.RangoMNCBitacora;

/**
 * Interfaz IRangoMNCBitacoraDao DAO.
 */
public interface IRangoMNCBitacoraDao extends IBaseDAO<RangoMNCBitacora> {

	/**
	 * Método para encontrar el registro más reciente de la bitácora del rango mnc por id del mnc y id del pst asignado
	 * @param idMNC: Identificador del mnc del rango
	 * @param idPst: Identificador del proveedor
	 * @return RangoMNCBitacora registro encontrado
	 */
	RangoMNCBitacora findFirstBitacoraPorMNCyPorProveedor(BigDecimal idMNC, BigDecimal idPst);
}
