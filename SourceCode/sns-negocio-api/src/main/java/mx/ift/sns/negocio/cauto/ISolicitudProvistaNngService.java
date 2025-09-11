package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.NngSolicitudProvista;

public interface ISolicitudProvistaNngService {
	
	List<NngSolicitudProvista> findAll() throws Exception;

	NngSolicitudProvista saveOrUpdateSolicitudProvistaNng(NngSolicitudProvista entidad) throws Exception;
    
    List<NngSolicitudProvista> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

}