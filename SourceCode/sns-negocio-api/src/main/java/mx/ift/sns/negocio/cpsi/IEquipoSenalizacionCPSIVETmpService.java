package mx.ift.sns.negocio.cpsi;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cpsi.EquipoSenalCPSIVETmp;

public interface IEquipoSenalizacionCPSIVETmpService {

	/**
	 * Método para guardar el registro de un equipo que proviene de la solicitud ventanilla electronica
	 * @param equipoVETmp
	 */
	EquipoSenalCPSIVETmp saveOrUpdateEquipoSenalizacionCPSIVETmp(EquipoSenalCPSIVETmp equipoVETmp);

	/**
	 * Método que obtiene los registros de la tabla de CPSI_EQUIPOS_VE_TMP por el identificador de la solicitud
	 * 
	 * @param idSolicitud: identificador de la solicitud relacionado a los registros de los equipos
	 * @return List<EquipoSenalCPSIVETmp>: lista encontrada
	 * @author Roberto Shirásago Domínguez
	 */
	List<EquipoSenalCPSIVETmp> findEquiposTmpPorIdSolicitud(BigDecimal idSolicitud);
}
