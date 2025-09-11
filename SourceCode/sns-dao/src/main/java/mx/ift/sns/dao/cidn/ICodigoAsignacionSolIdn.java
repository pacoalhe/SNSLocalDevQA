package mx.ift.sns.dao.cidn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cidn.CodAsignacionSolicitada;

public interface ICodigoAsignacionSolIdn {

    CodAsignacionSolicitada saveOrUpdateCodAsignacionSolicitada(CodAsignacionSolicitada entidad);

    List<CodAsignacionSolicitada> findByIdSolicitud(BigDecimal idSolicitud);

}
