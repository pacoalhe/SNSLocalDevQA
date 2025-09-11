package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INngSolicitudClaveServicioDao;
import mx.ift.sns.modelo.cauto.NngSolcitudClaveServicio;

@Named
public class NngSolicitudClaveServicioImpl extends BaseDAO<NngSolcitudClaveServicio>
        implements INngSolicitudClaveServicioDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(NngSolicitudClaveServicioImpl.class);

    @Override
    public List<NngSolcitudClaveServicio> findAll() {
        String query = "SELECT t FROM NumeracionSolicitada t ORDER BY t.idSolicitud DESC";

        TypedQuery<NngSolcitudClaveServicio> consulta = getEntityManager().createQuery(query,
                NngSolcitudClaveServicio.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<NngSolcitudClaveServicio> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public NngSolcitudClaveServicio saveOrUpdateSolClaveServicio(NngSolcitudClaveServicio entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<NngSolcitudClaveServicio> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM NngSolcitudClaveServicio t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<NngSolcitudClaveServicio> consulta = getEntityManager().createQuery(query,
                NngSolcitudClaveServicio.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<NngSolcitudClaveServicio> listado = consulta.getResultList();

        return listado;
    }

}
