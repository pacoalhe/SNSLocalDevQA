package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.MNCAutoAsignacion;

public interface IMNCAsignacionDAO extends IBaseDAO<MNCAutoAsignacion> {

	List<MNCAutoAsignacion> findAll();

	MNCAutoAsignacion saveOrUpdateMNCAsignacion(MNCAutoAsignacion entidad);

    List<MNCAutoAsignacion> findByIdSolicitud(BigDecimal idSolicitud);
}
