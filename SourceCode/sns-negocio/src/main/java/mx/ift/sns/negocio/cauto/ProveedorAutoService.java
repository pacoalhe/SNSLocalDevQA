package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.IProveedorAutoDao;
import mx.ift.sns.modelo.cauto.ProveedorEntity;

@Stateless(name = "ProveedorAutoService", mappedName = "ProveedorAutoService")
@Remote(IProveedorAutoService.class)
public class ProveedorAutoService implements IProveedorAutoService {

    /** DAO de proveedor auto carga. */
    @Inject
    private IProveedorAutoDao provAutoDao;

    @Override
    public List<ProveedorEntity> findAll() throws Exception {
        return provAutoDao.findAll();
    }

    @Override
    public List<ProveedorEntity> findAllActivos() throws Exception {
        return provAutoDao.findAllActivos();
    }

    @Override
    public ProveedorEntity findProveedorById(BigDecimal idProveedor) throws Exception {
        return provAutoDao.findProveedorById(idProveedor);
    }

}
