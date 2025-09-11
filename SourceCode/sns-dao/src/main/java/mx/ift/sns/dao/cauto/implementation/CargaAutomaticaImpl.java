package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICargaAutoDao;
import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

@Named
public class CargaAutomaticaImpl extends BaseDAO<CargaAutoEntity> implements ICargaAutoDao {

	/** Logger. */
	private static final Logger LOGGER = LoggerFactory.getLogger(CargaAutomaticaImpl.class);

	@Override
	public List<CargaAutoEntity> findAll() {
		String query = "SELECT t FROM CargaAutoEntity t WHERE t.isProcesado = 1 ORDER BY t.idArchivo DESC";

		TypedQuery<CargaAutoEntity> consulta = getEntityManager().createQuery(query, CargaAutoEntity.class);
		LOGGER.info("Query=> " + consulta.toString());
		List<CargaAutoEntity> listado = consulta.getResultList();

		return listado;

	}

	@Override
	public CargaAutoEntity saveOrUpdateArchivo(CargaAutoEntity entidad) {
		return this.saveOrUpdate(entidad);
	}

	@Override
	public CargaAutoEntity findByIdArchivo(BigDecimal idArchivo) {
		String query = "SELECT t FROM CargaAutoEntity t WHERE t.isProcesado = 1 AND t.idArchivo = :idArchivo";

		TypedQuery<CargaAutoEntity> consulta = getEntityManager().createQuery(query, CargaAutoEntity.class);
		consulta.setParameter("idArchivo", idArchivo);
		LOGGER.info("Query=> " + consulta.toString());
		CargaAutoEntity objeto = consulta.getSingleResult();

		return objeto;
	}

	@Override
	public CargaAutoEntity findByIdSolicitud(BigDecimal idSolicitud) {
		String query = "SELECT t FROM CargaAutoEntity t WHERE t.solicitud.id = :idSolicitud";

		TypedQuery<CargaAutoEntity> consulta = getEntityManager().createQuery(query, CargaAutoEntity.class);
		consulta.setParameter("idSolicitud", idSolicitud);
		LOGGER.info("Query=> " + consulta.toString());
		CargaAutoEntity objeto = consulta.getSingleResult();

		return objeto;
	}

	@Override
	public List<CargaAutoEntity> findNoProcesados() {
		String query = "SELECT t FROM CargaAutoEntity t WHERE t.isProcesado = 0";

		TypedQuery<CargaAutoEntity> consulta = getEntityManager().createQuery(query, CargaAutoEntity.class);
		LOGGER.info("Query=> " + consulta.toString());
		List<CargaAutoEntity> listado = consulta.getResultList();

		return listado;
	}

	@Override
	public TipoSolicitud findTipoSolicitudByCodigoEFormato(String codigoFormato) throws Exception {

		String query = "SELECT t FROM TipoSolicitud t WHERE t.codigoTramite = :tipoSol";

		TypedQuery<TipoSolicitud> consulta = getEntityManager().createQuery(query, TipoSolicitud.class);
		consulta.setParameter("tipoSol", codigoFormato);
		LOGGER.info("Parametro:" + codigoFormato + " Query=> " + consulta.toString());
		TipoSolicitud objeto = consulta.getSingleResult();

		return objeto;
	}

	@Override
	public List<TipoSolicitud> findAllTipoSolicitudes() {
		String query = "SELECT t FROM TipoSolicitud t";

		TypedQuery<TipoSolicitud> consulta = getEntityManager().createQuery(query, TipoSolicitud.class);
		LOGGER.info("Query=> " + consulta.toString());
		List<TipoSolicitud> listado = consulta.getResultList();

		return listado;
	}

	@Override
	public TipoSolicitud findTipoSolicitudById(BigDecimal idTipoSolicitud) {
		String query = "SELECT t FROM TipoSolicitud t WHERE t.cdg = :idTipoSol";

		TypedQuery<TipoSolicitud> consulta = getEntityManager().createQuery(query, TipoSolicitud.class);
		consulta.setParameter("idTipoSol", idTipoSolicitud);
		LOGGER.info("Query=> " + consulta.toString());
		TipoSolicitud objeto = consulta.getSingleResult();

		return objeto;
	}

	@Override
	public List<CargaAutoEntity> findWithQuery(Proveedor prov, TipoSolicitud tipoSol, java.sql.Date fechaSolIni,
											   java.sql.Date fechaSolFin, BigDecimal folioVE, EstadoSolicitud estadoSolicitud) {
		StringBuilder query = new StringBuilder();
		query.append("SELECT t FROM CargaAutoEntity t WHERE ");
		List<String> listWhereAux = new ArrayList<>();

		TypedQuery<CargaAutoEntity> consulta = null;
		if (prov != null){
			listWhereAux.add(" t.solicitud.proveedorSolicitante = :proveedor ");
		}
		if (tipoSol != null){
			listWhereAux.add(" t.solicitud.tipoSolicitud = :tipoSolicitud ");
		}
		if (fechaSolIni != null && fechaSolFin != null){
			listWhereAux.add(" t.fechaRegistro BETWEEN :fechSolIni AND :fechSolFin ");
		}
		if (folioVE != null){
			listWhereAux.add(" t.solicitud.idTramiteControl = :folioVE ");
		}
		if (estadoSolicitud != null){
			listWhereAux.add(" t.solicitud.estadoSolicitud = :estadoSolicitud ");
		}
		listWhereAux.add(" t.isProcesado = 1 ORDER BY t.idArchivo DESC");
		query.append(String.join(" AND ", listWhereAux));
		consulta = getEntityManager().createQuery(query.toString(), CargaAutoEntity.class);


		if (prov != null) {
			consulta.setParameter("proveedor", prov);
		}
		if (tipoSol != null){
			consulta.setParameter("tipoSolicitud", tipoSol);
		}
		if (fechaSolIni != null && fechaSolFin != null) {
			consulta.setParameter("fechSolIni", fechaSolIni);
			consulta.setParameter("fechSolFin", fechaSolFin);
		}
		if (folioVE != null) {
			consulta.setParameter("folioVE", folioVE);
		}
		if (estadoSolicitud != null) {
			consulta.setParameter("estadoSolicitud", estadoSolicitud);
		}

		LOGGER.info("Query=> " + consulta.toString());

        return consulta.getResultList();
	}

	@Override
	public boolean existCargaAutoByIdSolicitud(BigDecimal idSolicitud) {
		String strQuery = "SELECT COUNT(ca) FROM CargaAutoEntity ca WHERE ca.solicitud.id = :idSol";
		TypedQuery<Long> tQuery = getEntityManager().createQuery(strQuery, Long.class);
		tQuery.setParameter("idSol", idSolicitud);
		LOGGER.info("Query=> " + tQuery.toString());
		return tQuery.getSingleResult() > 0;
	}

}
