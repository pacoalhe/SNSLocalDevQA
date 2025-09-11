package mx.ift.sns.dao.cidn;

import java.util.List;

import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;

public interface ICatalogoTipoCodigo {

    List<CatalogoTipoCodigo> findAll();

    CatalogoTipoCodigo saveOrUpdateTipoCodigo(CatalogoTipoCodigo entidad);

    CatalogoTipoCodigo findTipoCodigoByTipo(String tipoCodigo);

    List<Integer> findAllInteger();

    List<String> findAllValores();
}
