package mx.ift.sns.dao.reportes.implementation;

import java.util.List;

import javax.persistence.Query;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.reportes.IReporteCodigosLibresPSTDAO;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;

public class ReporteCodigosLibresPSTDAOImpl extends BaseDAO<CatalogoCodigosPst> implements IReporteCodigosLibresPSTDAO {
	private static final Logger LOGGER = LoggerFactory.getLogger(ReporteCodigosLibresPSTDAOImpl.class);

	@Override
	public List<Object[]> obtenerReporteCodigosLibresPST() {
		StringBuffer sbquery = new StringBuffer(" ");
		sbquery.append("SELECT CCP.CODIGO, CP.NOMBRE, CTC.TIPO_CODIGO FROM CAT_CODIGOS_PST CCP "
				+ "    INNER JOIN CAT_PST CP ON CCP.ID_PST= CP.ID_PST "
				+ "    INNER JOIN CAT_TIPO_CODIGO CTC ON CCP.ID_TIPO_CODIGO= CTC.ID_TIPO_CODIGO "
				+ "    ORDER BY CODIGO");

		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("QUERY reporte códigos PST " + sbquery.toString());
		}
		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
		return (List<Object[]>) tquery.getResultList();
	}

	@Override
	public int saveReportCodigosLibresPST(String nameFile, byte[] fileInBytes) {
		String squery = "INSERT INTO PNN_PLAN (ID_PNN_PLAN, ID_TIPO_PLAN, NOMBRE, FECHA_GENERACION, FICHERO) "
				+ "values (SEQ_ID_PNN_PLAN.nextval, 'I', ?, SYSDATE, ?)";
		Query query = getEntityManager().createNativeQuery(squery);
		query.setParameter(1, nameFile);
		query.setParameter(2, fileInBytes);
		return query.executeUpdate();
	}

}
