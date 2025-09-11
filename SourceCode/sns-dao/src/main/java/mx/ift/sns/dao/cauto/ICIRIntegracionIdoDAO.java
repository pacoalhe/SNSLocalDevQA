package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracion;

public interface ICIRIntegracionIdoDAO extends IBaseDAO<CIRSolicitudIntegracion> {

	List<CIRSolicitudIntegracion> findAll();

	CIRSolicitudIntegracion saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracion entidad);

    List<CIRSolicitudIntegracion> findByIdSolicitud(BigDecimal idSolicitud);
}
