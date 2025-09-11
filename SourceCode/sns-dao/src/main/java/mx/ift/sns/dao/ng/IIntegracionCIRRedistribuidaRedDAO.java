package mx.ift.sns.dao.ng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.ng.IntegracionCIRRedistribuidosREDNg;

public interface IIntegracionCIRRedistribuidaRedDAO extends IBaseDAO<IntegracionCIRRedistribuidosREDNg> {

	/**
     * Recupera la lista de Numeraciones Redistribuidas asociadas a una Solicitud de Redistribución.
     * @param pIdRedistSol Identificador de la Solicitud de Redistribución.
     * @return List<IntegracionCIRSolicitadosREDNg>
     */
    List<IntegracionCIRRedistribuidosREDNg> getNumeracionRedistribuidaById(BigDecimal pIdRedistSol);
}
