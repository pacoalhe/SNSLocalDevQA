package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.MNCAutoCesion;

public interface IMNCCesionDAO extends IBaseDAO<MNCAutoCesion> {

	List<MNCAutoCesion> findAll();

	MNCAutoCesion saveOrUpdateMNCCesion(MNCAutoCesion entidad);

    List<MNCAutoCesion> findByIdSolicitud(BigDecimal idSolicitud);
}
