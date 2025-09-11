package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cauto.CPSNSolicitudRu;


public interface ICPSNSolicitudRuService {
	
	List<CPSNSolicitudRu> findAll() throws Exception;

	CPSNSolicitudRu saveOrUpdateCpsnSolicitudRu(CPSNSolicitudRu entidad) throws Exception;
    
    List<CPSNSolicitudRu> findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

}
