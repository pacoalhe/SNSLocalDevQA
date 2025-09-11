package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedBloNNG;

public interface ICIRIntegracionRedBloNngDAO extends IBaseDAO<CIRSolicitudIntegracionRedBloNNG> {

	List<CIRSolicitudIntegracionRedBloNNG> findAll();

	CIRSolicitudIntegracionRedBloNNG saveOrUpdateCIRSolicitudIntegracion(CIRSolicitudIntegracionRedBloNNG entidad);

    List<CIRSolicitudIntegracionRedBloNNG> findByIdSolicitud(BigDecimal idSolicitud);
}
