package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;
import javax.inject.Named;
import javax.persistence.TypedQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICPSILiberacionSolicitadaDAO;
import mx.ift.sns.modelo.cpsi.LiberacionSolicitadaCpsi;

@Named
public class CPSILiberacionSolicitadaDAOImpl extends  BaseDAO<LiberacionSolicitadaCpsi> implements ICPSILiberacionSolicitadaDAO {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(CPSILiberacionSolicitadaDAOImpl.class);

	@Override
	public List<LiberacionSolicitadaCpsi> buscarLiberacionSolicitadaPorId(BigDecimal idSolicitud) {
		String query = "SELECT t FROM LiberacionSolicitadaCpsi t WHERE t.solicitudLiberacion.id = :idSolicitud";

        TypedQuery<LiberacionSolicitadaCpsi> consulta = getEntityManager().createQuery(query,
        		LiberacionSolicitadaCpsi.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<LiberacionSolicitadaCpsi> listado = consulta.getResultList();

        return listado;
	}

}
