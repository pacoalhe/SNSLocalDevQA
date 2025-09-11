package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INngSolicitudLiberacionDao;
import mx.ift.sns.modelo.cauto.NngSolcitudLiberacion;

@Named
public class NngSolicitudLiberacionImpl extends BaseDAO<NngSolcitudLiberacion> implements INngSolicitudLiberacionDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(NngSolicitudLiberacionImpl.class);

    @Override
    public List<NngSolcitudLiberacion> findAll() {
        String query = "SELECT t FROM NumeracionSolicitada t ORDER BY t.idSolicitud DESC";

        TypedQuery<NngSolcitudLiberacion> consulta = getEntityManager().createQuery(query,
                NngSolcitudLiberacion.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<NngSolcitudLiberacion> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public NngSolcitudLiberacion saveOrUpdateSolLiberacion(NngSolcitudLiberacion entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<NngSolcitudLiberacion> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM NngSolcitudLiberacion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<NngSolcitudLiberacion> consulta = getEntityManager().createQuery(query,
                NngSolcitudLiberacion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<NngSolcitudLiberacion> listado = consulta.getResultList();

        return listado;
    }

}
