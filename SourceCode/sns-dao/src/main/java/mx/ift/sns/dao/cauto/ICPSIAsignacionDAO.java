package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CPSIAutoAsignacion;

public interface ICPSIAsignacionDAO extends IBaseDAO<CPSIAutoAsignacion> {

	List<CPSIAutoAsignacion> findAll();

	CPSIAutoAsignacion saveOrUpdateCPSIAsignacion(CPSIAutoAsignacion entidad);

    List<CPSIAutoAsignacion> findByIdSolicitud(BigDecimal idSolicitud);
}
