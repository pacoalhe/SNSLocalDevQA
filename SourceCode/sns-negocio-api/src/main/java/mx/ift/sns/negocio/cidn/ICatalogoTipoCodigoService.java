package mx.ift.sns.negocio.cidn;

import java.util.List;

import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;

public interface ICatalogoTipoCodigoService {

    /**
     * Consulta de todos los tipos de codigo
     * @return listado de tipos de codigo
     */
    List<CatalogoTipoCodigo> findAll() throws Exception;

    /**
     * Método para mandar a guardar Tipo Codigo
     * @param entidad
     * @return
     */
    CatalogoTipoCodigo saveOrUpdateTipoCodigo(CatalogoTipoCodigo entidad) throws Exception;

    /**
     * Metodo para obtener el codigo mediante su identificador
     * @param idTipoCodigo
     * @return
     */
    CatalogoTipoCodigo findTipoCodigoByTipo(String tipoCodigo) throws Exception;
}
