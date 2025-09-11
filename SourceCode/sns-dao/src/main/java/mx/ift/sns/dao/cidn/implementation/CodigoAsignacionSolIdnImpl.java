package mx.ift.sns.dao.cidn.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cidn.ICodigoAsignacionSolIdn;
import mx.ift.sns.modelo.cidn.CodAsignacionSolicitada;

public class CodigoAsignacionSolIdnImpl extends BaseDAO<CodAsignacionSolicitada> implements ICodigoAsignacionSolIdn {

    private static final Logger LOGGER = LoggerFactory.getLogger(CodigoAsignacionSolIdnImpl.class);

    @Override
    public CodAsignacionSolicitada saveOrUpdateCodAsignacionSolicitada(CodAsignacionSolicitada entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<CodAsignacionSolicitada> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM CodAsignacionSolicitada t WHERE t.solicitudAsignacion.id = :idSolicitud";

        TypedQuery<CodAsignacionSolicitada> consulta = getEntityManager().createQuery(query,
                CodAsignacionSolicitada.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CodAsignacionSolicitada> listado = consulta.getResultList();

        return listado;
    }

}
