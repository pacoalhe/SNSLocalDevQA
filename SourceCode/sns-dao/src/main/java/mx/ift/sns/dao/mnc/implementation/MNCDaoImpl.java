package mx.ift.sns.dao.mnc.implementation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.mnc.IMNCDao;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.MNCPK;

/**
 * Implementación de los métodos para base de datos de códigos de red moviles.
 */
@Named
public class MNCDaoImpl extends BaseDAO<MNC> implements IMNCDao {

	private static final Logger log = LoggerFactory.getLogger(MNCDaoImpl.class);

	@Override
	public MNC findMNCComplete (Integer mnc) {
		String query = "SELECT t FROM MNC t WHERE t.id.idMNC = :mnc";

        TypedQuery<MNC> consulta = getEntityManager().createQuery(query,MNC.class);
        consulta.setParameter("mnc", mnc);
        log.info("Query=> " + consulta.toString());
        return consulta.getSingleResult();
	}

	@Override
	public MNC getMNCbyId(MNCPK id) {
		
		String query = "SELECT m FROM MNC m WHERE m.id.idMCC = :idMCC AND m.id.idEstructuraMNC = :idEstructuraMNC AND m.id.idMNC = :idMNC";
		MNC codigoEncontrado = null;
		try {
			Query nativeQuery = getEntityManager().createQuery(query);
            nativeQuery.setParameter("idMCC", id.getIdMCC());
            nativeQuery.setParameter("idEstructuraMNC", id.getIdEstructuraMNC());
            nativeQuery.setParameter("idMNC", id.getIdMNC());
            codigoEncontrado = (MNC) nativeQuery.getSingleResult();
		} catch (NoResultException nre) {
			
			log.error("",nre);
			
            if (log.isDebugEnabled()) {
                log.debug("Municipio no encontrado para el id {}", id);
            }
            return null;
        }
		
		if (log.isDebugEnabled()) {
            log.debug("MNC {} encontrado ", codigoEncontrado.getId().getIdMNC(), id);
        }

		return codigoEncontrado;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<MNC> obtenerMNCCompletosPorIdEstructura(BigDecimal idEstructura) {

		List<MNC> listadoMNCResultado = new ArrayList<MNC>();

		StringBuffer sbquery = new StringBuffer(" ");
		sbquery.append("SELECT cm.ID_MCC, cm.ID_ESTRUCTURA_MNC, cm.ID_MNC, ");
		sbquery.append("CASE WHEN rm.ID_ESTATUS_RANGO_MNC IS NULL THEN 'LIBRE' ELSE ");
		sbquery.append("CASE WHEN rm.ID_ESTATUS_RANGO_MNC = 'A' THEN 'ASIGNADO A '||cp.NOMBRE_CORTO ELSE cerm.DESCRIPCION END END AS estatusDescripcionMNC ");
		sbquery.append("FROM CAT_MNC cm ");
		sbquery.append("LEFT OUTER JOIN RANGO_MNC rm ON rm.ID_MCC = cm.ID_MCC AND rm.ID_ESTRUCTURA_MNC = cm.ID_ESTRUCTURA_MNC AND rm.ID_MNC = cm.ID_MNC ");
		sbquery.append("LEFT OUTER JOIN CAT_PST cp ON rm.ID_PST_ASIGNATARIO = cp.ID_PST ");
		sbquery.append("LEFT OUTER JOIN CAT_ESTATUS_RANGO_MNC cerm ON cerm.ID_ESTATUS_RANGO_MNC = rm.ID_ESTATUS_RANGO_MNC ");
		sbquery.append("WHERE cm.ID_MCC||cm.ID_ESTRUCTURA_MNC||cm.ID_MNC NOT IN ( ");
		sbquery.append("SELECT rm2.ID_MCC||rm2.ID_ESTRUCTURA_MNC||rm2.ID_MNC ");
		sbquery.append("FROM RANGO_MNC rm2 ");
		sbquery.append("WHERE 1 = 1 ");
		sbquery.append("AND rm2.MSIN_INICIO = '000000000' ");
		sbquery.append("AND rm2.MSIN_FIN != '999999999' ");
		sbquery.append(")");
		sbquery.append("AND cm.ID_ESTATUS = 1 ");
		sbquery.append("AND cm.ID_ESTRUCTURA_MNC = ").append(idEstructura.intValue());
		sbquery.append(" ORDER BY ID_MNC ");

		if (log.isDebugEnabled()) {
			log.debug("QUERY MNC completos : " + sbquery.toString());
        }

		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();

    	try {
	        for (Object[] fila : lista) {
	        	MNC mnc = new MNC();
	        	MNCPK mncPk = new MNCPK();

	        	mncPk.setIdMCC(new BigDecimal(fila[0].toString()));
	        	mncPk.setIdEstructuraMNC(new BigDecimal(fila[1].toString()));
	        	mncPk.setIdMNC(new BigDecimal(fila[2].toString()));
	        	mnc.setId(mncPk);
	        	mnc.setEstatusDescripcionMNC(fila[3].toString());

	        	listadoMNCResultado.add(mnc);
	        }
    	} catch (Exception e) {
        	log.error("Ocurrio un error al transformar la lista resultado del query a objetos MNC en el metodo obtenerMNCCompletosPorIdEstructura",e);
        }

		return listadoMNCResultado;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<MNC> obtenerMNCIncompletosPorIdEstructura(BigDecimal idEstructura) {

		List<MNC> listadoMNCResultado = new ArrayList<MNC>();

		StringBuffer sbquery = new StringBuffer(" ");
		sbquery.append("SELECT cm.ID_MCC, cm.ID_ESTRUCTURA_MNC, cm.ID_MNC,");
		sbquery.append("CASE WHEN rm.ID_ESTATUS_RANGO_MNC = 'A' THEN 'ASIGNADO A '||cp.NOMBRE_CORTO ELSE cerm.DESCRIPCION END AS estatusDescripcionMNC ");
		sbquery.append("FROM CAT_MNC cm ");
		sbquery.append("INNER JOIN RANGO_MNC rm ON cm.ID_MCC = rm.ID_MCC AND cm.ID_ESTRUCTURA_MNC = rm.ID_ESTRUCTURA_MNC AND cm.ID_MNC = rm.ID_MNC ");
		sbquery.append("INNER JOIN CAT_PST cp ON rm.ID_PST_ASIGNATARIO = cp.ID_PST ");
		sbquery.append("INNER JOIN CAT_ESTATUS_RANGO_MNC cerm ON cerm.ID_ESTATUS_RANGO_MNC = rm.ID_ESTATUS_RANGO_MNC ");
		sbquery.append("WHERE 1 = 1 ");
		sbquery.append("AND rm.MSIN_INICIO = '000000000' ");
		sbquery.append("AND rm.MSIN_FIN != '999999999' ");
		sbquery.append("AND cm.ID_ESTRUCTURA_MNC = ").append(idEstructura.intValue());
		sbquery.append(" ORDER BY ID_MNC ");
		
		if (log.isDebugEnabled()) {
			log.debug("QUERY MNC incompletos por id estructura : " + sbquery.toString());
        }

		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();

    	try {
	        for (Object[] fila : lista) {
	        	MNC mnc = new MNC();
	        	MNCPK mncPk = new MNCPK();

	        	mncPk.setIdMCC(new BigDecimal(fila[0].toString()));
	        	mncPk.setIdEstructuraMNC(new BigDecimal(fila[1].toString()));
	        	mncPk.setIdMNC(new BigDecimal(fila[2].toString()));
	        	mnc.setId(mncPk);
	        	mnc.setEstatusDescripcionMNC(fila[3].toString());

	        	listadoMNCResultado.add(mnc);
	        }
    	} catch (Exception e) {
        	log.error("Ocurrio un error al transformar la lista resultado del query a objetos MNC en el metodo obtenerMNCIncompletosPorIdEstructura",e);
        }

		return listadoMNCResultado;
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<MNC> obtenerMNCIncompletosPorIdPSTAsignatario(BigDecimal idPSTAsignatario) {

		List<MNC> listadoMNCResultado = new ArrayList<MNC>();

		StringBuffer sbquery = new StringBuffer(" ");
		sbquery.append("SELECT cm.ID_MCC, cm.ID_ESTRUCTURA_MNC, cm.ID_MNC,");
		sbquery.append("CASE WHEN rm.ID_ESTATUS_RANGO_MNC = 'A' THEN 'ASIGNADO A '||cp.NOMBRE_CORTO ELSE cerm.DESCRIPCION END AS estatusDescripcionMNC ");
		sbquery.append("FROM CAT_MNC cm ");
		sbquery.append("INNER JOIN RANGO_MNC rm ON cm.ID_MCC = rm.ID_MCC AND cm.ID_ESTRUCTURA_MNC = rm.ID_ESTRUCTURA_MNC AND cm.ID_MNC = rm.ID_MNC ");
		sbquery.append("INNER JOIN CAT_PST cp ON rm.ID_PST_ASIGNATARIO = cp.ID_PST ");
		sbquery.append("INNER JOIN CAT_ESTATUS_RANGO_MNC cerm ON cerm.ID_ESTATUS_RANGO_MNC = rm.ID_ESTATUS_RANGO_MNC ");
		sbquery.append("WHERE 1 = 1 ");
		sbquery.append("AND rm.MSIN_INICIO = '000000000' ");
		sbquery.append("AND rm.MSIN_FIN != '999999999' ");
		sbquery.append("AND rm.ID_PST_ASIGNATARIO = ").append(idPSTAsignatario.intValue());
		sbquery.append(" ORDER BY ID_MNC ");
		
		if (log.isDebugEnabled()) {
			log.debug("QUERY MNC incompletos por id pst asignatario : " + sbquery.toString());
        }

		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();

    	try {
	        for (Object[] fila : lista) {
	        	MNC mnc = new MNC();
	        	MNCPK mncPk = new MNCPK();

	        	mncPk.setIdMCC(new BigDecimal(fila[0].toString()));
	        	mncPk.setIdEstructuraMNC(new BigDecimal(fila[1].toString()));
	        	mncPk.setIdMNC(new BigDecimal(fila[2].toString()));
	        	mnc.setId(mncPk);
	        	mnc.setEstatusDescripcionMNC(fila[3].toString());

	        	listadoMNCResultado.add(mnc);
	        }
    	} catch (Exception e) {
        	log.error("Ocurrio un error al transformar la lista resultado del query a objetos MNC en el metodo obtenerMNCIncompletosPorIdPSTAsignatario",e);
        }

		return listadoMNCResultado;
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<MNC> obtenerMNCPorIdPSTAsignatario(BigDecimal idPSTAsignatario) {

		List<MNC> listadoMNCResultado = new ArrayList<MNC>();

		StringBuffer sbquery = new StringBuffer(" ");
		sbquery.append("SELECT cm.ID_MCC, cm.ID_ESTRUCTURA_MNC, cm.ID_MNC ");
		sbquery.append("FROM CAT_MNC cm ");
		sbquery.append("INNER JOIN RANGO_MNC rm ON cm.ID_MCC = rm.ID_MCC AND cm.ID_ESTRUCTURA_MNC = rm.ID_ESTRUCTURA_MNC AND cm.ID_MNC = rm.ID_MNC ");
		sbquery.append("INNER JOIN CAT_PST cp ON rm.ID_PST_ASIGNATARIO = cp.ID_PST ");
		sbquery.append("INNER JOIN CAT_ESTATUS_RANGO_MNC cerm ON cerm.ID_ESTATUS_RANGO_MNC = rm.ID_ESTATUS_RANGO_MNC ");
		sbquery.append("WHERE 1 = 1 ");
		sbquery.append("AND rm.ID_PST_ASIGNATARIO = ").append(idPSTAsignatario.intValue());
		sbquery.append(" ORDER BY ID_MNC ");

		if (log.isDebugEnabled()) {
			log.debug("QUERY MNC por id pst asignatario : " + sbquery.toString());
        }

		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();

    	try {
	        for (Object[] fila : lista) {
	        	MNC mnc = new MNC();
	        	MNCPK mncPk = new MNCPK();

	        	mncPk.setIdMCC(new BigDecimal(fila[0].toString()));
	        	mncPk.setIdEstructuraMNC(new BigDecimal(fila[1].toString()));
	        	mncPk.setIdMNC(new BigDecimal(fila[2].toString()));
	        	mnc.setId(mncPk);

	        	listadoMNCResultado.add(mnc);
	        }
    	} catch (Exception e) {
        	log.error("Ocurrio un error al transformar la lista resultado del query a objetos MNC en el metodo obtenerMNCPorIdPSTAsignatario",e);
        }

		return listadoMNCResultado;
	}
}
