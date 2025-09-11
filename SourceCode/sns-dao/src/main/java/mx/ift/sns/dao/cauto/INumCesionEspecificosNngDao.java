package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NumAutoCesionEspecificosNngM;

public interface INumCesionEspecificosNngDao extends IBaseDAO<NumAutoCesionEspecificosNngM> {

    List<NumAutoCesionEspecificosNngM> findAll();

    NumAutoCesionEspecificosNngM saveOrUpdateNumCesion(NumAutoCesionEspecificosNngM entidad);

    List<NumAutoCesionEspecificosNngM> findByIdSolicitud(BigDecimal idSolicitud);

}
