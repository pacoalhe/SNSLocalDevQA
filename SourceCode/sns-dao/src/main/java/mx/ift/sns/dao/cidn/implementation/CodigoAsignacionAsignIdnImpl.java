package mx.ift.sns.dao.cidn.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cidn.ICodigoAsignacionAsignIdn;
import mx.ift.sns.modelo.cidn.CodAsignacionAsignada;

public class CodigoAsignacionAsignIdnImpl extends BaseDAO<CodAsignacionAsignada> implements ICodigoAsignacionAsignIdn {

    private static final Logger LOGGER = LoggerFactory.getLogger(CodigoAsignacionAsignIdnImpl.class);

    @Override
    public CodAsignacionAsignada saveOrUpdateCodAsignacionAsignada(CodAsignacionAsignada entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<CodAsignacionAsignada> findByIdSolicitud(BigDecimal idSolicitud) {
        String query = "SELECT t FROM CodAsignacionAsignada t WHERE t.solicitudAsignacion.id = :idSolicitud";

        TypedQuery<CodAsignacionAsignada> consulta = getEntityManager().createQuery(query,
                CodAsignacionAsignada.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<CodAsignacionAsignada> listado = consulta.getResultList();

        return listado;
    }

}
