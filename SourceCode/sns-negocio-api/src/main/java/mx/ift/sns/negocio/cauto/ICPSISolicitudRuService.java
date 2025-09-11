package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CPSISolcititudRu;


public interface ICPSISolicitudRuService {
	
	List<CPSISolcititudRu> findAll() throws Exception;

	CPSISolcititudRu saveOrUpdateCpsiSolicitudRu(CPSISolcititudRu entidad) throws Exception;
    
    List<CPSISolcititudRu> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;
    
}
