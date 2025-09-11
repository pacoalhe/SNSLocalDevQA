package mx.ift.sns.dao.cauto.implementation;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICatClaveDao;
import mx.ift.sns.modelo.cauto.CatClaveServicio;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;

@Named
public class CatClaveServicioImpl extends BaseDAO<CatClaveServicio> implements ICatClaveDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(CatClaveServicioImpl.class);

    @Override
    public List<CatClaveServicio> findAll() {
        String query = "SELECT t FROM CatClaveServicio t ORDER BY t.idClaveServicio DESC";

        TypedQuery<CatClaveServicio> consulta = getEntityManager().createQuery(query, CatClaveServicio.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CatClaveServicio> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public CatClaveServicio saveOrUpdateCatClaveServicio(CatClaveServicio entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<CatClaveServicio> findAllCatClaveServicioBySolicitud(SolicitudClaveServicioNng solicitud) {
        TypedQuery<CatClaveServicio> tQuery;
        try {
            StringBuffer sbQuery = new StringBuffer("SELECT na FROM CatClaveServicio na ");
            sbQuery.append("WHERE na.claveSolicitadas.claveServicio = :solicitud");
            tQuery = getEntityManager().createQuery(sbQuery.toString(),
                    CatClaveServicio.class);
            tQuery.setParameter("solicitud", solicitud);
        } catch (NoResultException e) {
            return new ArrayList<CatClaveServicio>();
        }
        return tQuery.getResultList();
    }

    @Override
    public CatClaveServicio findById(int idArchivo) {
        String query = "SELECT t FROM CatClaveServicio t WHERE t.idClaveServicio = :clave";

        TypedQuery<CatClaveServicio> consulta = getEntityManager().createQuery(query, CatClaveServicio.class);
        consulta.setParameter("clave", idArchivo);
        LOGGER.info("Query=> " + consulta.toString());
        CatClaveServicio objeto;
        try {
        objeto= consulta.getSingleResult();
        }
        catch(NoResultException e) {
        	objeto=null;
        }

        return objeto;
    }

    @SuppressWarnings("unchecked")
	@Override
    public List<CatClaveServicio> buscarCatClavePorIdSolicitudNativo(Long idSolicitud) {
        String sql = "SELECT * FROM CAT_CLAVE_SERVICIO WHERE ID_SOL_SOLICITUD = ? AND FECHA_BAJA IS NULL";

        return getEntityManager().createNativeQuery(sql, CatClaveServicio.class)
                 .setParameter(1, idSolicitud)
                 .getResultList();
    }
}
