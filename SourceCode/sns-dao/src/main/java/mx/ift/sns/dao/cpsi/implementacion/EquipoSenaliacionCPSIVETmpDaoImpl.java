package mx.ift.sns.dao.cpsi.implementacion;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cpsi.IEquipoSenalCPSIVETmpDao;
import mx.ift.sns.modelo.cpsi.EquipoSenalCPSIVETmp;

/**
 * Implementación de los métodos para base de datos de equipos de señalización TMP que provienen de las solicitudes de VE.
 */
@Named
public class EquipoSenaliacionCPSIVETmpDaoImpl extends BaseDAO<EquipoSenalCPSIVETmp> implements IEquipoSenalCPSIVETmpDao {

	/** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(EquipoSenaliacionCPSIVETmpDaoImpl.class);

	@Override
	public List<EquipoSenalCPSIVETmp> findEquiposTmpPorIdSolicitud(BigDecimal idSolicitud) {

		String query = "SELECT t FROM EquipoSenalCPSIVETmp t WHERE t.idSolicitud = :idSolicitud ORDER BY t.idCPSIEquiposVETmp ";
		TypedQuery<EquipoSenalCPSIVETmp> consulta = getEntityManager().createQuery(query,EquipoSenalCPSIVETmp.class);
		consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        List<EquipoSenalCPSIVETmp> listadoEncontrado = consulta.getResultList();
        
		return listadoEncontrado;
	}
}
