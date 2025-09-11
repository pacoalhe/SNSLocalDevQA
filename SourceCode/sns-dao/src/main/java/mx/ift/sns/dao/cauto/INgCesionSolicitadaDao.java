package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NgCesionSolicitada;

public interface INgCesionSolicitadaDao extends IBaseDAO<NgCesionSolicitada> {

    List<NgCesionSolicitada> findAll();

    NgCesionSolicitada saveOrUpdateCesion(NgCesionSolicitada entidad);

    List<NgCesionSolicitada> findByIdSolicitud(BigDecimal idSolicitud);
}
