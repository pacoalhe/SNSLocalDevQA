package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NgLiberacionSolicitada;

public interface INgLiberacionSolicitadaDao extends IBaseDAO<NgLiberacionSolicitada> {

    List<NgLiberacionSolicitada> findAll();

    NgLiberacionSolicitada saveOrUpdateLibSolicitada(NgLiberacionSolicitada entidad);

    List<NgLiberacionSolicitada> findByIdSolicitud(BigDecimal idSolicitud);

}
