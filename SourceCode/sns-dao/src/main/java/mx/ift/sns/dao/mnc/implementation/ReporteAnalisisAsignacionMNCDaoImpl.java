package mx.ift.sns.dao.mnc.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.mnc.IReporteAnalisisAsignacionMNCDao;

/**
 * Implementación de los métodos para consulta que cargan la información al reporte de análisis de asignación de MNC 
 */
@SuppressWarnings("rawtypes")
@Named
public class ReporteAnalisisAsignacionMNCDaoImpl extends BaseDAO implements IReporteAnalisisAsignacionMNCDao {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ReporteAnalisisAsignacionMNCDaoImpl.class);

    @Override
	@SuppressWarnings("unchecked")
	public List<Object[]> obtenerInformacionMNCAsignadosPST(BigDecimal idPst) throws Exception {

		StringBuffer sbquery = new StringBuffer(" ");
		sbquery.append("SELECT cem.DESCRIPCION, rm.ID_MCC, rm.ID_MNC, TO_CHAR(rm.FECHA_SOL_ASIG ,'DD/MM/YYYY') AS FECHA_ASIGNACION, rm.OFICIO_SOL_ASIG  ");
		sbquery.append("FROM RANGO_MNC rm ");
		sbquery.append("INNER JOIN CAT_ESTRUCTURA_MNC cem ON rm.ID_ESTRUCTURA_MNC = cem.ID_ESTRUCTURA_MNC ");
		sbquery.append("WHERE 1 = 1 ");
		sbquery.append("AND rm.ID_PST_ASIGNATARIO =  ").append(idPst.intValue()).append(" ");
		sbquery.append("ORDER BY rm.ID_MNC ");

		if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY obtenerInformacionMNCAsignadosPST: " + sbquery.toString());
        }

		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	return tquery.getResultList();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<Object[]> obtenerInformacionMSINAsignadosPST(BigDecimal idPst) throws Exception {

		StringBuffer sbquery = new StringBuffer(" ");
		sbquery.append("SELECT rmb.ID_MNC, rmb.MSIN_CANTIDAD, rmb.MSIN_INICIO, rmb.MSIN_FIN, rmb.MSIN_COMPLETOS, ");
		sbquery.append("TO_CHAR(rmb.FECHA_CREACION ,'DD/MM/YYYY') AS FECHA_CAPTURA, ");
		sbquery.append("CASE WHEN rm.ID_RANGO_MNC IS NOT NULL THEN 'ASIGNADO' ELSE 'LIBRE/CEDIDO' END AS ESTATUS_ASIGNACION ");
		sbquery.append("FROM RANGO_MNC_BITACORA rmb ");
		sbquery.append("LEFT OUTER JOIN RANGO_MNC rm ON rmb.ID_MCC = rm.ID_MCC ");
		sbquery.append("AND rmb.ID_MNC = rm.ID_MNC AND rmb.ID_ESTRUCTURA_MNC = rm.ID_ESTRUCTURA_MNC AND rmb.ID_PST_ASIGNATARIO = rm.ID_PST_ASIGNATARIO ");
		sbquery.append("WHERE 1 = 1 ");
		sbquery.append("AND rmb.ID_PST_ASIGNATARIO = ").append(idPst.intValue()).append(" ");
		sbquery.append("ORDER BY rmb.ID_MNC ");

		if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY obtenerInformacionMSINAsignadosPST: " + sbquery.toString());
        }

		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	return tquery.getResultList();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<Object[]> obtenerInformacionMSINAdicionalesPST(BigDecimal idPst) throws Exception {

		StringBuffer sbquery = new StringBuffer(" ");
		sbquery.append("SELECT msa.ID_SOL_SOLICITUD, msa.MSIN_UTILIZADOS, msa.MSIN_NO_UTILIZADOS, msa.MSIN_PORCENTAJE_UTILIZADOS, ces.DESCRIPCION ");
		sbquery.append("FROM MNC_SOLICITUD_ASIGNACION msa ");
		sbquery.append("INNER JOIN SOL_SOLICITUD ss ON msa.ID_SOL_SOLICITUD = ss.ID_SOL_SOLICITUD ");
		sbquery.append("INNER JOIN CAT_ESTATUS_SOLICITUD ces ON ss.ID_ESTADO_SOLICITUD = ces.ID_ESTATUS_SOLICITUD ");
		sbquery.append("WHERE 1 = 1 ");
		sbquery.append("AND MSIN_ADICIONALES = 'SI' ");
		sbquery.append("AND ss.ID_ESTADO_SOLICITUD IN ('E','T') ");
		sbquery.append("AND ss.ID_PST_SOLICITANTE = ").append(idPst.intValue()).append(" ");

		if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY obtenerInformacionMSINAdicionalesPST: " + sbquery.toString());
        }
		
		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	return tquery.getResultList();
	}
}
