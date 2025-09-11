package mx.ift.sns.dao.cidn.implementation;

import javax.inject.Named;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cidn.IAsignacionCodigoIdn;
import mx.ift.sns.modelo.cidn.AsignacionesCodigoIdn;

@Named
public class AsignacionCodigoIdnImpl extends BaseDAO<AsignacionesCodigoIdn> implements IAsignacionCodigoIdn {

    @Override
    public AsignacionesCodigoIdn saveOrUpdateAsignacionCodigoIdn(AsignacionesCodigoIdn entidad) {
        return this.saveOrUpdate(entidad);
    }

}
