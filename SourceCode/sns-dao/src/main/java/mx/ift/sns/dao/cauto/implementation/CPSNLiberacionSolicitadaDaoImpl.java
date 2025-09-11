package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICPSNLiberacionSolicitadaDao;
import mx.ift.sns.modelo.cpsn.LiberacionSolicitadaCpsn;

@Named
public class CPSNLiberacionSolicitadaDaoImpl extends BaseDAO<LiberacionSolicitadaCpsn> implements ICPSNLiberacionSolicitadaDao{

	
	private static final Logger LOGGER = LoggerFactory.getLogger(CPSNLiberacionSolicitadaDaoImpl.class);
	
	@Override
	public List<LiberacionSolicitadaCpsn> findById(BigDecimal idSolicitud) {
		
		String query = "SELECT t FROM LiberacionSolicitadaCpsn t WHERE t.solicitudLiberacion.id = :idSolicitud";

        TypedQuery<LiberacionSolicitadaCpsn> consulta = getEntityManager().createQuery(query,
        		LiberacionSolicitadaCpsn.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<LiberacionSolicitadaCpsn> listado = consulta.getResultList();

        return listado != null ? listado : Collections.emptyList();
	}

}
