package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedNN;

public interface ICIRIntegracionRedNnDAO extends IBaseDAO<CIRSolicitudIntegracionRedNN> {

	List<CIRSolicitudIntegracionRedNN> findAll();

	CIRSolicitudIntegracionRedNN saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionRedNN entidad);

    List<CIRSolicitudIntegracionRedNN> findByIdSolicitud(BigDecimal idSolicitud);
}
