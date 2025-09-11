package mx.ift.sns.negocio.cidn;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cidn.ICatalogoCodigoPst;
import mx.ift.sns.dao.pst.IProveedorConvenioDao;
import mx.ift.sns.dao.pst.IProveedorDao;
import mx.ift.sns.dao.pst.ITipoRedDao;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.ProveedorConvenio;
import mx.ift.sns.modelo.pst.TipoRed;

@Stateless(name = "CrearConvenioService", mappedName = "CrearConvenioService")
@Remote(ICrearConvenioService.class)
public class CrearConvenioService implements ICrearConvenioService {

    /** Dao tipo red. */
    @Inject
    private ITipoRedDao tipoRedDao;

    /** DAO de proveedores. */
    @Inject
    private IProveedorDao proveedorDao;

    /** Dao para ProveedorConvenio */
    @Inject
    private IProveedorConvenioDao provConvenioDao;

    /** Dao para catalogos códigos pst */
    @Inject
    private ICatalogoCodigoPst catCodigosPst;

    @Override
    public List<Proveedor> findAllProveedoresActivos() throws Exception {
        return proveedorDao.findAllProveedoresActivos();
    }

    @Override
    public List<TipoRed> findAllTiposRed() {
        return tipoRedDao.findAllTiposRedAux();
    }

    @Override
    public ProveedorConvenio saveOrUpdateProveedorConvenio(ProveedorConvenio entity) {
        return provConvenioDao.saveOrUpdateProveedorConvenio(entity);
    }

    @Override
    public List<CatalogoCodigosPst> findCodigosPstByIdProvedor(BigDecimal idProveedor) {
        return catCodigosPst.findCodigosPstByIdProveedor(idProveedor);
    }

}
