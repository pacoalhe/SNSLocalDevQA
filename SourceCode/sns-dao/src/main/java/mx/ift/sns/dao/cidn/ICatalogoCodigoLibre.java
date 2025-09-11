package mx.ift.sns.dao.cidn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cidn.CatalogoCodigosLibres;

public interface ICatalogoCodigoLibre {

    List<CatalogoCodigosLibres> findAll();

    CatalogoCodigosLibres saveOrUpdateCodigoLibre(CatalogoCodigosLibres entidad);

    CatalogoCodigosLibres findCodigoLibreById(BigDecimal idCodigoLibre);

    CatalogoCodigosLibres findCodigoLibreByCodigo(BigDecimal codigoLibre);

    Boolean eliminarCodigoLibre(BigDecimal idCodigoLibre);

    Integer countCodigosLibresDisponibles();

    List<Integer> findAllInteger();

    Boolean existeCodigoLibre(BigDecimal codigoLibre);
}
