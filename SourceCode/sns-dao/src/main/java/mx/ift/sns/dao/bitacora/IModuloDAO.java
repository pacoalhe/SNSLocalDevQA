package mx.ift.sns.dao.bitacora;

import java.util.List;

import mx.ift.sns.modelo.bitacora.CatalogoModulo;

/**
 * Interfaz del DAO de Modulo.
 */
public interface IModuloDAO {

    /**
     * Devuelve el modulo por su identificador.
     * @param idModulo
     * @return CatalogoModulo
     */
    CatalogoModulo findModulo(Integer idModulo);
    
    /**
     * Devuelve la lista de módulos.
     * 
     * @return List<CatalogoModulo>
     */
    List<CatalogoModulo> findAllModulos();
}
