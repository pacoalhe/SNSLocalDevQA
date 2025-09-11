package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NumAutoCesion;

public interface INumCesionDao extends IBaseDAO<NumAutoCesion> {

    List<NumAutoCesion> findAll();

    NumAutoCesion saveOrUpdateNumCesion(NumAutoCesion entidad);

    List<NumAutoCesion> findByIdSolicitud(BigDecimal idSolicitud);

}
