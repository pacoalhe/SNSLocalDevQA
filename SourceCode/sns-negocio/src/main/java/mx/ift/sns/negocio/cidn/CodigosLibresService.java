package mx.ift.sns.negocio.cidn;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cidn.ICatalogoCodigoLibre;
import mx.ift.sns.modelo.cidn.CatalogoCodigosLibres;

@Stateless(name = "CodigosLibresService", mappedName = "CodigosLibresService")
@Remote(ICodigosLibresService.class)
public class CodigosLibresService implements ICodigosLibresService {

    @Inject
    private ICatalogoCodigoLibre catCodLibre;

    @Override
    public List<CatalogoCodigosLibres> findAll() throws Exception {
        return catCodLibre.findAll();
    }

    @Override
    public CatalogoCodigosLibres saveOrUpdateCodigoLibre(CatalogoCodigosLibres entidad) throws Exception {
        return catCodLibre.saveOrUpdateCodigoLibre(entidad);
    }

    @Override
    public CatalogoCodigosLibres findCodigoLibreById(BigDecimal idCodigo) throws Exception {
        return catCodLibre.findCodigoLibreById(idCodigo);
    }

}
