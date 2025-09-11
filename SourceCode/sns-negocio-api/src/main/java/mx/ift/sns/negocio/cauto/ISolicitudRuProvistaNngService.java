package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;


import mx.ift.sns.modelo.cauto.NngSolicitudRuProvista;

public interface ISolicitudRuProvistaNngService {
	
	List<NngSolicitudRuProvista> findAll() throws Exception;

	NngSolicitudRuProvista saveOrUpdateSolicitudRuProvistaNng(NngSolicitudRuProvista entidad) throws Exception;
    
    List<NngSolicitudRuProvista> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
}
