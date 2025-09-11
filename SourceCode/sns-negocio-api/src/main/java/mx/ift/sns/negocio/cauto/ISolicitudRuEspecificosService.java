package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NngSolicitudRuEspecificos;

public interface ISolicitudRuEspecificosService {

	List<NngSolicitudRuEspecificos> findAll() throws Exception;

	NngSolicitudRuEspecificos saveOrUpdateSolicitudRuEspecificosNng(NngSolicitudRuEspecificos entidad) throws Exception;

	List<NngSolicitudRuEspecificos> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
