/**
 * 
 */
package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.IMNCLiberacionDAO;
import mx.ift.sns.modelo.cauto.MNCAutoLiberacion;
import mx.ift.sns.modelo.cauto.MNCAutoLiberacionSolicitada;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

/**
 * Clase que implementa los métodos para el consumo y guardado de los datos referentes a la liberación de los códigos de red móvil
 * @author MAVO
 *
 */
@Named
public class MNCLiberacionDAOImpl extends BaseDAO<MNCAutoLiberacion> implements IMNCLiberacionDAO {
	
	private static final Logger log = LoggerFactory.getLogger(MNCLiberacionDAOImpl.class);


	@Override
	public List<MNCAutoLiberacion> findAll() {
		String query = "SELECT t FROM MNCAutoLiberacion t ORDER BY t.idSolicitud DESC";

        TypedQuery<MNCAutoLiberacion> consulta = getEntityManager().createQuery(query,
        		MNCAutoLiberacion.class);
        log.debug("Query=> " + consulta.toString());
        List<MNCAutoLiberacion> listado = consulta.getResultList();
        return listado;
	}

	@Override
	public MNCAutoLiberacion saveOrUpdateMNCLiberacion(MNCAutoLiberacion entidad){
		return this.saveOrUpdate(entidad);
	}

	@Override
	public List<MNCAutoLiberacion> findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM MNCAutoLiberacion t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<MNCAutoLiberacion> consulta = getEntityManager().createQuery(query,
        		MNCAutoLiberacion.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        log.info("Query=> " + consulta.toString());
        List<MNCAutoLiberacion> listado = consulta.getResultList();

        return listado;
	}
	

	public List<MNCAutoLiberacionSolicitada> findLiberacionByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM MNCAutoLiberacionSolicitada t WHERE t.idSolicitud = :idSolicitud";

        TypedQuery<MNCAutoLiberacionSolicitada> consulta = getEntityManager().createQuery(query,
        		MNCAutoLiberacionSolicitada.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        log.info("Query=> " + consulta.toString());
        List<MNCAutoLiberacionSolicitada> listado = consulta.getResultList();

        return listado;
	}
	
	
	public EstadoSolicitud getEstatusSolicitud(SolicitudLiberacionMnc solicitud) throws Exception{
		return null;
	}
}
