package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedEspNNG;

public interface ICIRIntegracionRedEspNngDAO extends IBaseDAO<CIRSolicitudIntegracionRedEspNNG> {

	List<CIRSolicitudIntegracionRedEspNNG> findAll();

	CIRSolicitudIntegracionRedEspNNG saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionRedEspNNG entidad);

    List<CIRSolicitudIntegracionRedEspNNG> findByIdSolicitud(BigDecimal idSolicitud);
}
