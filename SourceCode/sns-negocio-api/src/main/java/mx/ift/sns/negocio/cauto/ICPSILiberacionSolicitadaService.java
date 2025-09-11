package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;
import mx.ift.sns.modelo.cpsi.LiberacionSolicitadaCpsi;

public interface ICPSILiberacionSolicitadaService {

    /**
     * Consulta dlos datos de liberacion solicitada psi. Del formato h3131.
     * @return listado de CPSIAutoLiberacion
     */
	public List<LiberacionSolicitadaCpsi> buscarLiberacionSolicitadaPorId(BigDecimal idSolicitud);
}
