package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INumCesionNngDao;
import mx.ift.sns.modelo.cauto.NumAutoCesionNngM;

@Named
public class NumCesionNngImpl extends BaseDAO<NumAutoCesionNngM> implements INumCesionNngDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(NumCesionImpl.class);

    @Override
    public List<NumAutoCesionNngM> findAll() {
        String query = "SELECT t FROM NumeracionSolicitada t ORDER BY t.idSolicitud DESC";

        TypedQuery<NumAutoCesionNngM> consulta = getEntityManager().createQuery(query,
                NumAutoCesionNngM.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<NumAutoCesionNngM> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public NumAutoCesionNngM saveOrUpdateNumCesion(NumAutoCesionNngM entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<NumAutoCesionNngM> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM NumAutoCesion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<NumAutoCesionNngM> consulta = getEntityManager().createQuery(query,
                NumAutoCesionNngM.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<NumAutoCesionNngM> listado = consulta.getResultList();

        return listado;
    }

}
