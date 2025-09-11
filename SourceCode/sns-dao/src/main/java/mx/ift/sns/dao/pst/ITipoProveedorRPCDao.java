package mx.ift.sns.dao.pst;

import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.pst.TipoProveedorRPC;

/**
 * Interfaz de definición de los métodos para base de datos de Tipos de Proveedor.
 */
public interface ITipoProveedorRPCDao extends IBaseDAO<TipoProveedorRPC>{

    /**
     * Recupera el catálogo de tipos de proveedor RPC.
     * @return List
     */
    List<TipoProveedorRPC> findAllTiposProveedorRPC();

    /**
     * Recupera un tipo de Proveedor RPC por los parametros del RPC.
     * @param tipo Tipo.
     * @param uso Uso.
     * @param tipoConcesion Tipo de Concesión.
     * @return TipoProveedorRPC
     */
    TipoProveedorRPC getTipoProveedorByParamsRpc(String tipo, String uso, String tipoConcesion);

}
