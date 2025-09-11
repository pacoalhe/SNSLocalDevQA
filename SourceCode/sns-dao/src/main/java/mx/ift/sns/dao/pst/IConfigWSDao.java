package mx.ift.sns.dao.pst;

import javax.persistence.NoResultException;

/**
 * Interfaz del DAO de Config WS.
 */
public interface IConfigWSDao {

    /**
     * Devuelve el valor de un parametro por su nombre.
     * @param name nombre
     * @return valor
     */
    String getParamByName(String name) throws NoResultException;

}
