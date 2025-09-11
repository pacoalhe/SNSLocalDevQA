package mx.ift.sns.dao.pst;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.pst.DomicilioProveedor;

/**
 * Interfaz de definición de los métodos para base de datos de Proveedores.
 */
public interface IDomicilioProveedorDao extends IBaseDAO<DomicilioProveedor> {

    /**
     * Recupera el Domicilio del Proveedor por el id correspondiente.
     * @return DomicilioProveedor del proveedor
     */
    DomicilioProveedor findDomicilioProveedor(Long idProveedor);
    
    /**
     * Persiste el Domicilio del Proveedor
     * @param DomicilioProovedor entidad a almacenar
     * @return DomicilioProveedor del proveedor
     */
    DomicilioProveedor saveOrUpdateDomicilioProveedor(DomicilioProveedor entity);

}
