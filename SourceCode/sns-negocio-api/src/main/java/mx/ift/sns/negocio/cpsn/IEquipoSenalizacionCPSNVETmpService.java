package mx.ift.sns.negocio.cpsn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cpsn.EquipoSenalCPSNVETmp;

public interface IEquipoSenalizacionCPSNVETmpService {

	/**
	 * Método para guardar el registro de un equipo que proviene de la solicitud ventanilla electronica
	 * @param equipoVETmp
	 */
	EquipoSenalCPSNVETmp saveOrUpdateEquipoSenalizacionCPSNVETmp(EquipoSenalCPSNVETmp equipoVETmp);

	/**
	 * Método que obtiene los registros de la tabla de CPSN_EQUIPOS_VE_TMP por el identificador de la solicitud
	 * 
	 * @param idSolicitud: identificador de la solicitud relacionado a los registros de los equipos
	 * @return List<EquipoSenalCPSNVETmp>: lista encontrada
	 * @author Roberto Shirásago Domínguez
	 */
	List<EquipoSenalCPSNVETmp> findEquiposTmpPorIdSolicitud(BigDecimal idSolicitud);
}
