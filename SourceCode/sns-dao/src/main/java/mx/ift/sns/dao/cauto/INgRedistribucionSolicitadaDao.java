package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NgRedistribucionSolicitada;

public interface INgRedistribucionSolicitadaDao extends IBaseDAO<NgRedistribucionSolicitada> {

    List<NgRedistribucionSolicitada> findAll();

    NgRedistribucionSolicitada saveOrUpdateRedistSolicitada(NgRedistribucionSolicitada entidad);

    List<NgRedistribucionSolicitada> findByIdSolicitud(BigDecimal idSolicitud);

}
