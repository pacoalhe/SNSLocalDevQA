package mx.ift.sns.dao.cauto;

import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CatClaveServicio;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;

public interface ICatClaveDao extends IBaseDAO<CatClaveServicio> {

    List<CatClaveServicio> findAll();

    CatClaveServicio findById(int idClave);

    CatClaveServicio saveOrUpdateCatClaveServicio(CatClaveServicio entidad);

    List<CatClaveServicio> findAllCatClaveServicioBySolicitud(SolicitudClaveServicioNng solicitud);
    
    List<CatClaveServicio> buscarCatClavePorIdSolicitudNativo(Long idSolicitud) ;
    

}
