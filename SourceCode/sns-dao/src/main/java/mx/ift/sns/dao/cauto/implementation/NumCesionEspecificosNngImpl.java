package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.INumCesionEspecificosNngDao;
import mx.ift.sns.modelo.cauto.NumAutoCesionEspecificosNngM;

@Named
public class NumCesionEspecificosNngImpl extends BaseDAO<NumAutoCesionEspecificosNngM>
        implements INumCesionEspecificosNngDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(NumCesionImpl.class);

    @Override
    public List<NumAutoCesionEspecificosNngM> findAll() {
        String query = "SELECT t FROM NumeracionSolicitada t ORDER BY t.idSolicitud DESC";

        TypedQuery<NumAutoCesionEspecificosNngM> consulta = getEntityManager().createQuery(query,
                NumAutoCesionEspecificosNngM.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<NumAutoCesionEspecificosNngM> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public NumAutoCesionEspecificosNngM saveOrUpdateNumCesion(NumAutoCesionEspecificosNngM entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<NumAutoCesionEspecificosNngM> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM NumAutoCesion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<NumAutoCesionEspecificosNngM> consulta = getEntityManager().createQuery(query,
                NumAutoCesionEspecificosNngM.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<NumAutoCesionEspecificosNngM> listado = consulta.getResultList();

        return listado;
    }

}
