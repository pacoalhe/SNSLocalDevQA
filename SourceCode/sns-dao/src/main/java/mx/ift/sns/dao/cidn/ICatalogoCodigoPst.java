package mx.ift.sns.dao.cidn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.pst.Proveedor;

public interface ICatalogoCodigoPst {

    List<CatalogoCodigosPst> findAll();

    CatalogoCodigosPst saveOrUpdateCatCodigoPst(CatalogoCodigosPst entidad);

    List<CatalogoCodigosPst> findCodigosPstByIdProveedor(BigDecimal idProveedor);

    CatalogoCodigosPst findCodigoPstByCodigoAndProv(BigDecimal codigoLibre, BigDecimal idProveedor);

    Boolean eliminarCodigoPst(BigDecimal idCodigoPst);

    boolean existeCodigoId(BigDecimal codigoReq, BigDecimal pstReq);

    List<CatalogoCodigosPst> findCodigosPstByCodigo(BigDecimal codigoReq);

    List<CatalogoCodigosPst> findCodigosByPst(BigDecimal pstReq, String estatus);

    List<CatalogoCodigosPst> findCodigosIdentificacionByCodeAndPst(BigDecimal codigoSelect, String estadoCodigoId,
            BigDecimal proveedorSolicitante);

    boolean isCodigoActivo(BigDecimal codigoReq, String estatusReq, BigDecimal pstReq);

    CatalogoCodigosPst getCodigoByPst(BigDecimal pst, BigDecimal codigo);

    CatalogoCodigosPst findCodigoPstByCodigo(BigDecimal codigoReq);

    CatalogoCodigosPst findCodigoPstByCodigo(BigDecimal codigoReq, BigDecimal codigoReq2);

    // Integer countCodigosPstAsignados();
    /**
     * Método que permite obtener el listado de códigos filtrado por proveedor y por tipo
     * @param idProveedor identificador del proveedor al que pertenecen los códigos
     * @param tipoCodigo tipo de código a buscar
     * @return listado de códigos encontrados
     * @throws Exception
     */
    List<CatalogoCodigosPst> findCodigosPstByIdProveedorAndTipo(BigDecimal idProveedor, BigDecimal tipoCodigo ) throws Exception;
    
    /**
     * Método que recupera la lista de códigos de la agrupación a la que pertenece un proveedor y por tipo de código
     * @param tipoCodigo tipo de código del que se desea la lista
     * @param proveedor deseado
     * @return lista de códigos de la agrupación
     */
    List<CatalogoCodigosPst> getListaIdosAgrupada(Proveedor proveedor, int tipoCodigo);

    /**
     * Método para obtener todos los IDO´s que le pertenecen a un proveedor
     * @param idPst: Identificador del pst
     * @return lista de IDO´s encontrada
     */
    List<CatalogoCodigosPst> findAllIdosByIdPst(BigDecimal idPst);

    /**
     * Método para obtener todos los IDA´s que le pertenecen a un proveedor
     * @param idPst: Identificador del pst
     * @return lista de IDA´s encontrada
     */
    List<CatalogoCodigosPst> findAllIdasByIdPst(BigDecimal idPst);
 
    /**
     * Método para obtener un código por el id del proveedor, el codigo y el tipo de codigo
     * @param codigo Valor IDO, IDA, etc por el que se hace la busqueda
     * @param tipoCodigo Tipo del codigo, si es IDO, IDA, etc.
     * @return codigo pst encontrado
     */
    CatalogoCodigosPst getCodigoByCodigoTipoCodigo(BigDecimal codigo, BigDecimal tipoCodigo);
   
    /**
     * Método para obtener un código pst por el FET y el campo código
     * @param folioElectronico FET
     * @param codigo valor del codigo
     * @return codigo pst encontrado
     */
    CatalogoCodigosPst getCodigoByFETAndCodigo(String folioElectronico, BigDecimal codigo);

    /**
     * Método para obtener un código pst por el FET
     * @param folioElectronico FET
     * @return codigo pst encontrado
     */
    CatalogoCodigosPst findCodigoByFET(String folioElectronico);
    
    /**
     * Método para obtener un código por el id del proveedor, el codigo y el tipo de codigo
     * @param codigo Valor IDO, IDA, etc por el que se hace la busqueda
     * @param tipoCodigo Tipo del codigo, si es IDO, IDA, etc.
     * @return codigo pst encontrado
     */
    CatalogoCodigosPst getCodigoByCodigo(BigDecimal codigo);



    CatalogoCodigosPst findCodigoByIdCodigo(Long idCodigo);

    
    List<CatalogoCodigosPst> getCodigoByFet(String fet);
    
    CatalogoCodigosPst findCodigoPstByIdAndFetIsNotNull(BigDecimal id);
   

}
