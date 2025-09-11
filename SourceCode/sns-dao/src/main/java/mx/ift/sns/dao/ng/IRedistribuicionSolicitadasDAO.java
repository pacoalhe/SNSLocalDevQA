package mx.ift.sns.dao.ng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.ng.RedistribucionSolicitadaNg;

public interface IRedistribuicionSolicitadasDAO extends IBaseDAO<RedistribucionSolicitadaNg> {

    /**
     * Recupera la lista de Redistribuiciones solicitadas a una Solicitud de Redistribución.
     * @param pIdRedistSol Identificador de la Solicitud de Redistribución.
     * @return List<RedistribucionSolicitadaNg>
     */
    List<RedistribucionSolicitadaNg> getRedistribuicionSolicitadasById(BigDecimal pIdRedistSol);

}
