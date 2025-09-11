package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionIdaNN;

public interface ICIRIntegracionIdaNnDAO extends IBaseDAO<CIRSolicitudIntegracionIdaNN> {

	List<CIRSolicitudIntegracionIdaNN> findAll();

	CIRSolicitudIntegracionIdaNN saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionIdaNN entidad);

    List<CIRSolicitudIntegracionIdaNN> findByIdSolicitud(BigDecimal idSolicitud);
}
