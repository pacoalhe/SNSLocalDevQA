package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NgAutoRedistribucion;

public interface INgRedistribucionDao extends IBaseDAO<NgAutoRedistribucion> {

    List<NgAutoRedistribucion> findAll();

    NgAutoRedistribucion saveOrUpdateNumRedistribucion(NgAutoRedistribucion entidad);

    List<NgAutoRedistribucion> findByIdSolicitud(BigDecimal idSolicitud);
}
