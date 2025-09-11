package mx.ift.sns.negocio.cidn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cidn.CatalogoCodigosLibres;

public interface ICodigosLibresService {

    /**
     * Consulta de todos los tipos de codigo
     * @return listado de codigos libres
     */
    List<CatalogoCodigosLibres> findAll() throws Exception;

    /**
     * Método para mandar a guardar Codigo libre
     * @param entidad
     * @return
     */
    CatalogoCodigosLibres saveOrUpdateCodigoLibre(CatalogoCodigosLibres entidad) throws Exception;

    /**
     * Metodo para obtener el codigo mediante su identificador
     * @param idTipoCodigo
     * @return
     */
    CatalogoCodigosLibres findCodigoLibreById(BigDecimal idCodigo) throws Exception;
}
