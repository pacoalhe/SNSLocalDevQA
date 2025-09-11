package mx.ift.sns.negocio.cidn;

import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cidn.ICatalogoTipoCodigo;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;

@Stateless(name = "CatalogoTiposCodigosService", mappedName = "CatalogoTiposCodigosService")
@Remote(ICatalogoTipoCodigoService.class)
public class CatalogoTiposCodigosService implements ICatalogoTipoCodigoService {

    /** DAO de proveedor auto carga. */
    @Inject
    private ICatalogoTipoCodigo catTipoCodigo;

    @Override
    public List<CatalogoTipoCodigo> findAll() throws Exception {
        return catTipoCodigo.findAll();
    }

    @Override
    public CatalogoTipoCodigo saveOrUpdateTipoCodigo(CatalogoTipoCodigo entidad) {
        return catTipoCodigo.saveOrUpdateTipoCodigo(entidad);
    }

    @Override
    public CatalogoTipoCodigo findTipoCodigoByTipo(String tipoCodigo) throws Exception {
        return catTipoCodigo.findTipoCodigoByTipo(tipoCodigo);
    }

}
