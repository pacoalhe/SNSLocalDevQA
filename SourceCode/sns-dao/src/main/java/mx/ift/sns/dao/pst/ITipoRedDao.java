package mx.ift.sns.dao.pst;

import java.util.List;

import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.pst.TipoRedModalidad;

/**
 * Dao Tipo red.
 * @author 67059279
 */
public interface ITipoRedDao {

    /**
     * Método que devuelve los tipos de red.
     * @return List
     */
    List<TipoRed> findAllTiposRed();

    /**
     * Método que devuelve los tipos de red.
     * @return List
     */
    List<TipoRed> findAllTiposRedAux();

    /**
     * Método que devuelve el tipo red.
     * @param idTipoRed String
     * @return TipoRed
     */
    TipoRed getTipoRedById(String idTipoRed);

    /**
     * Método que devuelve los tipos de red válidos (desconocido no se muestra).
     * @return List
     */
    List<TipoRed> findAllTiposRedValidos();

    /**
     * Método que devuelve los tipos de red válidos que soportaan el tipo de red especificado.
     * @param tipoRed TipoRed
     * @return List
     */
    List<TipoRed> findAllTiposRedValidos(TipoRed tipoRed);

    /**
     * Método que devuelve el tipo de la red con su modalidad (en caso de tenerla)
     * @return List: registros encontrados
     */
    List<TipoRedModalidad> findAllTipoRedModalidad();

    /**
     * Método que devuelve el tipo de red y sus modalidades por el tipo de red que se le pase
     * @param tipoRed: tipo de red por el que se hace la consulta
     * @return List: registros encontrada
     */
    List<TipoRedModalidad> findTipoRedModalidadByTipoRed(String tipoRed);
}
