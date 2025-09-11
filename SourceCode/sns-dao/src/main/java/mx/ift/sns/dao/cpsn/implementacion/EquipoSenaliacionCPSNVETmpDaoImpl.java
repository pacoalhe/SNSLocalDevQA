package mx.ift.sns.dao.cpsn.implementacion;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cpsn.IEquipoSenalCPSNVETmpDao;
import mx.ift.sns.modelo.cpsn.EquipoSenalCPSNVETmp;

/**
 * Implementación de los métodos para base de datos de equipos de señalización TMP que provienen de las solicitudes de VE.
 */
@Named
public class EquipoSenaliacionCPSNVETmpDaoImpl extends BaseDAO<EquipoSenalCPSNVETmp> implements IEquipoSenalCPSNVETmpDao {

	/** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(EquipoSenalizacionCPSNDaoImpl.class);

	@Override
	public List<EquipoSenalCPSNVETmp> findEquiposTmpPorIdSolicitud(BigDecimal idSolicitud) {

		String query = "SELECT t FROM EquipoSenalCPSNVETmp t WHERE t.idSolicitud = :idSolicitud ORDER BY t.idCPSNEquiposVETmp ";
		TypedQuery<EquipoSenalCPSNVETmp> consulta = getEntityManager().createQuery(query,EquipoSenalCPSNVETmp.class);
		consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<EquipoSenalCPSNVETmp> listadoEncontrado = consulta.getResultList();
        
		return listadoEncontrado;
	}
}
