package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CPSNAutoCesion;

public interface ICPSNCesionDAO extends IBaseDAO<CPSNAutoCesion> {

	List<CPSNAutoCesion> findAll();

	CPSNAutoCesion saveOrUpdateCPSNCesion(CPSNAutoCesion entidad);

    List<CPSNAutoCesion> findByIdSolicitud(BigDecimal idSolicitud);
}
