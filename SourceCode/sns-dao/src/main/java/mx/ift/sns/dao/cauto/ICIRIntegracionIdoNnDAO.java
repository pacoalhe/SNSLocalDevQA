package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionIdoNN;

public interface ICIRIntegracionIdoNnDAO extends IBaseDAO<CIRSolicitudIntegracionIdoNN> {

	List<CIRSolicitudIntegracionIdoNN> findAll();

	CIRSolicitudIntegracionIdoNN saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionIdoNN entidad);

    List<CIRSolicitudIntegracionIdoNN> findByIdSolicitud(BigDecimal idSolicitud);
}
