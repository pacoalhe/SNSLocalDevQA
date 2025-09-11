package mx.ift.sns.dao.cidn.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cidn.ICodIdentificacionConvenio;
import mx.ift.sns.modelo.cidn.CodAsignacionAsignada;

@Named
public class CodIdentificacionConvenioImpl extends BaseDAO<CodAsignacionAsignada>
        implements ICodIdentificacionConvenio {

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CodIdentificacionConvenioImpl.class);

    @Override
    public List<CodAsignacionAsignada> findAll() {
        String query = "SELECT t FROM CodIdentificacionConvenio t ORDER BY t.id ASC";

        TypedQuery<CodAsignacionAsignada> consulta = getEntityManager().createQuery(query,
                CodAsignacionAsignada.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CodAsignacionAsignada> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public CodAsignacionAsignada saveOrUpdateCodigoIdnConvenio(CodAsignacionAsignada entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public CodAsignacionAsignada findCodigoByPst(BigDecimal pstReq, String estatusCod) {
        String query = "SELECT id FROM CodAsignacionAsignada id "
                + "INNER JOIN id.proveedorSolicitante pst "
                + "INNER JOIN id.estatus est "
                + "WHERE pst.id = :pstSol "
                + "AND est.codigo = :estatusCod";

        TypedQuery<CodAsignacionAsignada> consulta = getEntityManager().createQuery(query,
                CodAsignacionAsignada.class);
        consulta.setParameter("pstSol", pstReq);
        consulta.setParameter("estatusCod", estatusCod);
        LOGGER.debug("Query=> " + consulta.toString());
        CodAsignacionAsignada result = consulta.getSingleResult();

        return result;
    }

}
