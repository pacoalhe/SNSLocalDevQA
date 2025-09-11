package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.ProveedorEntity;

public interface IProveedorAutoDao extends IBaseDAO<ProveedorEntity> {

    List<ProveedorEntity> findAll();

    List<ProveedorEntity> findAllActivos();

    ProveedorEntity findProveedorById(BigDecimal idProveedor);
}
