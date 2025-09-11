package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;




/**
 * Interfaz que defina los métodos para obtener los datos del catátolo de Clasificacion archivistica 
 * @author Mayra Victoria
 */
public interface IClasificacionArchivisticaService {
	
	
	/**
	 * Obtiene todos los registros del catálogo
	 * @return la lista de Clasificaciones
	 */
	List<ClasificacionArchivistica> findAll() throws Exception;
	
	/**
	 * Método para obtener un registro por su identificador/llave primaria
	 * 
	 * @param pIdClasificacionArchivistica: identificador
	 * @return ClasificacionArchivistica: Objeto resultante
	 */
	ClasificacionArchivistica getClasificacionArchivisticaById(BigDecimal pIdClasificacionArchivistica) throws Exception;

}
