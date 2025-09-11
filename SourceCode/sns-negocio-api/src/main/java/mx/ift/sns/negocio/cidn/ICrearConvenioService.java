package mx.ift.sns.negocio.cidn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.ProveedorConvenio;
import mx.ift.sns.modelo.pst.TipoRed;

public interface ICrearConvenioService {

    /**
     * Método para obtener todas los proveedores activos
     * @return List: Lista de registros encontrados
     * @throws Exception
     */
    List<Proveedor> findAllProveedoresActivos() throws Exception;

    /**
     * Método que devuelve los tipos de red.
     * @return List
     */
    List<TipoRed> findAllTiposRed();

    /**
     * Método para guardar un objeto de tipo ProveedorConvenio
     * @param entity
     * @return objeto ProveedorConvenio
     */
    ProveedorConvenio saveOrUpdateProveedorConvenio(ProveedorConvenio entity);

    /**
     * Método que permite buscar una lista de los codigos del pst mediante el id
     * @param idProveedor
     * @return
     */
    List<CatalogoCodigosPst> findCodigosPstByIdProvedor(BigDecimal idProveedor);
}
