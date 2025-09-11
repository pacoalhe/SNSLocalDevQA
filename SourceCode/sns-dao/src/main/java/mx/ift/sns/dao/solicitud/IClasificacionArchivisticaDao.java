package mx.ift.sns.dao.solicitud;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;

/**
 * Interfaz de definición de los métodos para base de datos de Clasificacion Archivistica CAT_CLASIFICACION_ARCHIVISTICA
 */
public interface IClasificacionArchivisticaDao {
	
	/**
	 * Recupera todos los registros del catálogo
	 * @return
	 */
	List<ClasificacionArchivistica> findAllClasificacionesArchivisticas();

	/**
	 * Método para obtener un registro por su identificador/llave primaria
	 * 
	 * @param pIdClasificacionArchivistica: identificador
	 * @return ClasificacionArchivistica: Objeto encontrado
	 */
	ClasificacionArchivistica getClasificacionArchivisticaById(BigDecimal pIdClasificacionArchivistica);

	/***
	 * Método para obtener un registro de clasificación archivistica por el campo de clave_tramite
	 * 
	 * @param claveTramite: Cadena que tiene la clave del tramite (H3101,H3102,H3103, etc)
	 * @return registro encontrado
	 */
	ClasificacionArchivistica getClasificacionArchivisticaByClaveTramite(String claveTramite);
}
