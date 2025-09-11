package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;
import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cpsi.LiberacionSolicitadaCpsi;

public interface ICPSILiberacionSolicitadaDAO extends IBaseDAO<LiberacionSolicitadaCpsi> {

    List<LiberacionSolicitadaCpsi> buscarLiberacionSolicitadaPorId(BigDecimal idSolicitud);
}
