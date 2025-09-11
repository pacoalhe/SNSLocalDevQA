package mx.ift.sns.dao.cidn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cidn.CodAsignacionAsignada;

public interface ICodIdentificacionConvenio {

    List<CodAsignacionAsignada> findAll();

    CodAsignacionAsignada saveOrUpdateCodigoIdnConvenio(CodAsignacionAsignada entidad);

    CodAsignacionAsignada findCodigoByPst(BigDecimal pstReq, String estatusCod);
}
