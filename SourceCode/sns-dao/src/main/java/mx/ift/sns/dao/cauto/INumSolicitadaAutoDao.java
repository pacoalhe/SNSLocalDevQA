package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NumSolicitadaAutoEntity;
import mx.ift.sns.modelo.ng.NumeracionSolicitada;

public interface INumSolicitadaAutoDao extends IBaseDAO<NumSolicitadaAutoEntity> {

    List<NumeracionSolicitada> findAll();

    NumSolicitadaAutoEntity saveOrUpdateNumSolicitada(NumSolicitadaAutoEntity entidad);

    List<NumSolicitadaAutoEntity> findByIdSolicitud(BigDecimal idSolicitud);

}
