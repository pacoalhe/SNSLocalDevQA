package mx.ift.sns.dao.reportes;

import java.util.List;

public interface IReporteCodigosLibresPSTDAO {
	
	List<Object[]> obtenerReporteCodigosLibresPST();
	
	int saveReportCodigosLibresPST(String nameFile, byte[] fileInBytes);

}
