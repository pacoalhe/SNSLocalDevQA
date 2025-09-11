package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NumAutoCesionNngM;

public interface INumCesionNngDao extends IBaseDAO<NumAutoCesionNngM> {

    List<NumAutoCesionNngM> findAll();

    NumAutoCesionNngM saveOrUpdateNumCesion(NumAutoCesionNngM entidad);

    List<NumAutoCesionNngM> findByIdSolicitud(BigDecimal idSolicitud);

}
