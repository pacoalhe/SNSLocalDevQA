package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CPSNAutoAsignacion;
import mx.ift.sns.modelo.cauto.CPSNNumeracionSolicitada;

public interface ICPSNAsignacionDAO extends IBaseDAO<CPSNAutoAsignacion> {

	List<CPSNAutoAsignacion> findAll();

	CPSNAutoAsignacion saveOrUpdateCPSNAsignacion(CPSNAutoAsignacion entidad);

    List<CPSNAutoAsignacion> findByIdSolicitud(BigDecimal idSolicitud);

    List<CPSNNumeracionSolicitada> findNumeracionSolicitadaByIdSolicitud(BigDecimal idSolicitud);
}
