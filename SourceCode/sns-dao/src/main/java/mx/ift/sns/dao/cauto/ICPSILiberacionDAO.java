package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CPSIAutoLiberacion;

public interface ICPSILiberacionDAO extends IBaseDAO<CPSIAutoLiberacion> {

	List<CPSIAutoLiberacion> findAll();

	CPSIAutoLiberacion saveOrUpdateCPSILiberacion(CPSIAutoLiberacion entidad);

    List<CPSIAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud);
}
