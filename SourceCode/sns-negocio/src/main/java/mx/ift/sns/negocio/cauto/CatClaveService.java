package mx.ift.sns.negocio.cauto;

import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.cauto.ICatClaveDao;
import mx.ift.sns.modelo.cauto.CatClaveServicio;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;

@Stateless(name = "CatClaveService", mappedName = "CatClaveService")
@Remote(ICatClaveService.class)
public class CatClaveService implements ICatClaveService {

    /** DAO de cat clave. */
    @Inject
    private ICatClaveDao claveDao;

    @Override
    public List<CatClaveServicio> findAll() throws Exception {
        return claveDao.findAll();
    }

    @Override
    public CatClaveServicio saveOrUpdateCatClaveServicio(CatClaveServicio entidad) throws Exception {
        return claveDao.saveOrUpdateCatClaveServicio(entidad);
    }

    @Override
    public List<CatClaveServicio> findAllCatClaveServicioBySolicitud(SolicitudClaveServicioNng solicitud) {
        return claveDao.findAllCatClaveServicioBySolicitud(solicitud);
    }

    @Override
    public CatClaveServicio findById(int idArchivo) throws Exception {
        return claveDao.findById(idArchivo);
    }

	@Override
	public List<CatClaveServicio> buscarCatClavePorIdSolicitudNativo(Long idSolicitud) {
		// TODO Auto-generated method stub
		return claveDao.buscarCatClavePorIdSolicitudNativo(idSolicitud);
	}

    
    
}
