package mx.ift.sns.dao.nng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.nng.IntegracionCIRRedistribuidosRedEspNg;

public interface IIntegracionCIRRedistribuidaRedEspDAO extends IBaseDAO<IntegracionCIRRedistribuidosRedEspNg> {

	/**
     * Recupera la lista de Numeraciones Redistribuidas asociadas a una Solicitud de Redistribución.
     * @param pIdRedistSol Identificador de la Solicitud de Redistribución.
     * @return List<NumeracionRedistribuida>
     */
    List<IntegracionCIRRedistribuidosRedEspNg> getNumeracionRedistribuidaById(BigDecimal pIdRedistSol);
}
