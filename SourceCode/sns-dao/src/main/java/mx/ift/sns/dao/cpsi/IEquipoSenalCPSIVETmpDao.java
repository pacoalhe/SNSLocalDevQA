package mx.ift.sns.dao.cpsi;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cpsi.EquipoSenalCPSIVETmp;

/** Interfaz del dao de equipos de señalización TEMPORALES que vienen de solicitudes de la VE. */
public interface IEquipoSenalCPSIVETmpDao extends IBaseDAO<EquipoSenalCPSIVETmp> {

	/**
	 * Método que obtiene los registros de la tabla de CPSI_EQUIPOS_VE_TMP por el identificador de la solicitud
	 * 
	 * @param idSolicitud: identificador de la solicitud relacionado a los registros de los equipos
	 * @return List<EquipoSenalCPSNVETmp>: lista encontrada
	 * @author Roberto Shirásago Domínguez
	 */
	List<EquipoSenalCPSIVETmp> findEquiposTmpPorIdSolicitud(BigDecimal idSolicitud);

}
