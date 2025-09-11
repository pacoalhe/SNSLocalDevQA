package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CPSNAutoLiberacion;

public interface ICPSNLiberacionDAO extends IBaseDAO<CPSNAutoLiberacion> {

	List<CPSNAutoLiberacion> findAll();

	CPSNAutoLiberacion saveOrUpdateCPSNLiberacion(CPSNAutoLiberacion entidad);

    List<CPSNAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud);
}
