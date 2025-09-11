package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CPSIAutoCesion;

public interface ICPSICesionDAO extends IBaseDAO<CPSIAutoCesion> {

	List<CPSIAutoCesion> findAll();

	CPSIAutoCesion saveOrUpdateCPSICesion(CPSIAutoCesion entidad);

    List<CPSIAutoCesion> findByIdSolicitud(BigDecimal idSolicitud);
}
