package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.ProveedorEntity;

public interface IProveedorAutoService {

    /**
     * Consulta de todos las los proveedores
     * @return listado de proveedores
     */
    List<ProveedorEntity> findAll() throws Exception;

    /**
     * Consulta de todos las los proveedores activos
     * @return listado de proveedores
     */
    List<ProveedorEntity> findAllActivos() throws Exception;

    /**
     * Consulta el proveedor mediante su idPST
     * @return Objeto proveedor
     */
    ProveedorEntity findProveedorById(BigDecimal idProveedor) throws Exception;
}
