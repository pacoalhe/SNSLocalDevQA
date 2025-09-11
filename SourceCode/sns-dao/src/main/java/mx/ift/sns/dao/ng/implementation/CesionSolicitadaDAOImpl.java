package mx.ift.sns.dao.ng.implementation;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.ng.ICesionSolicitadaDAO;
import mx.ift.sns.dao.ng.INumeracionSolicitadaDAO;
import mx.ift.sns.modelo.ng.CesionSolicitadaNg;
import mx.ift.sns.modelo.ng.NumeracionSolicitada;
import mx.ift.sns.modelo.ng.SolicitudAsignacion;
import mx.ift.sns.modelo.pst.Proveedor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de los métodos para base de datos de Numeración Solicitada.
 */
@Named
public class CesionSolicitadaDAOImpl extends BaseDAO<CesionSolicitadaNg> implements ICesionSolicitadaDAO {
    private static final Logger LOGGER = LoggerFactory.getLogger(CesionSolicitadaDAOImpl.class);

    @Override
    public void deleteCesionSolicitada(BigDecimal idSolicitud) {
        String strQuery = "DELETE FROM CesionSolicitadaNg n WHERE n.solicitudCesion.id = :idSolicitud";
        try {
            Query query = getEntityManager().createQuery(strQuery);
            query.setParameter("idSolicitud", idSolicitud);
            query.executeUpdate();
        } catch (NoResultException e) {
            LOGGER.error(e.getMessage());
        }
    }
}
