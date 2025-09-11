package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NumAutoLiberacion;

public interface INumLiberacionDao extends IBaseDAO<NumAutoLiberacion> {

    List<NumAutoLiberacion> findAll();

    NumAutoLiberacion saveOrUpdateNumLiberacion(NumAutoLiberacion entidad);

    List<NumAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud);

}
