package mx.ift.sns.dao.ng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.ng.ArchivoTramiteH2;
import mx.ift.sns.modelo.ng.CatErrorReporteUtil;
import mx.ift.sns.modelo.ng.ReporteErrorUtilH3102NNP;
import mx.ift.sns.modelo.ng.ReporteUtilH3102NNP;
import mx.ift.sns.modelo.solicitud.Solicitud;

public interface IReporteUtilizacionGeograficaNgDao extends IBaseDAO<ArchivoTramiteH2> {

    List<ArchivoTramiteH2> findH3102(FiltroReportesUtilizacion pFiltrosSolicitud, String tipoTramite);
    
    int findAllH3102NgCount(FiltroReportesUtilizacion pFiltrosSolicitud, String tipoTramite);
    
    ArchivoTramiteH2 getReportesH2ById(BigDecimal idArchivo);
    
    List<ReporteUtilH3102NNP> getReporteUtilH3102Id(BigDecimal idArchivo);
	
	List<ReporteErrorUtilH3102NNP> getReporteUtilH3102ErrorId(BigDecimal idArchivo);

	ArchivoTramiteH2 getSolicitudReporteUtilProvistaEagerLoad(ArchivoTramiteH2 pArchivo);
    
    Solicitud getSolicitudIdTramControl(BigDecimal folioVE);
    
    Integer countRegistro(BigDecimal idArchivo, String tabla);
    
    Integer countRegistroError(BigDecimal idArchivo, String tabla);
    
    List<CatErrorReporteUtil> getErroresTramites(BigDecimal idArchivo);
	
    List<ReporteUtilH3102NNP> getListIdArchivoNg(BigDecimal idArchivo);
}
