package mx.ift.sns.dao.cidn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cidn.CodAsignacionAsignada;

public interface ICodigoAsignacionAsignIdn {

    CodAsignacionAsignada saveOrUpdateCodAsignacionAsignada(CodAsignacionAsignada entidad);

    List<CodAsignacionAsignada> findByIdSolicitud(BigDecimal idSolicitud);

}
