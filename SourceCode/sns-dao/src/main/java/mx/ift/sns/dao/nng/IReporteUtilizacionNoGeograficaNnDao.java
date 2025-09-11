package mx.ift.sns.dao.nng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.ng.CatErrorReporteUtil;
import mx.ift.sns.modelo.nng.ArchivoTramiteH3;
import mx.ift.sns.modelo.nng.ReporteErrorUtilH3103NNG;
import mx.ift.sns.modelo.nng.ReporteUtilH3103NNG;

public interface IReporteUtilizacionNoGeograficaNnDao extends IBaseDAO<ArchivoTramiteH3>{
	
    List<ArchivoTramiteH3> findH3103NNG(FiltroReportesUtilizacion pFiltrosSolicitud, String tipoTramite);
    
    int findAllH3103NngCount(FiltroReportesUtilizacion pFiltrosSolicitud, String tipoTramite);
    
    int findAllH3105NngeCount(FiltroReportesUtilizacion pFiltrosSolicitud, String tipoTramite);
    
    ArchivoTramiteH3 getReportesH3ById(BigDecimal pIdArchivo);
    
    ArchivoTramiteH3 getSolicitudReporteUtilBloqueEagerLoad(ArchivoTramiteH3 pArchivo);
    
    List<ReporteUtilH3103NNG> getReporteUtilH3103Id(BigDecimal idArchivo);
    
    List<ReporteErrorUtilH3103NNG> getReporteUtilH3103ErrorId(BigDecimal idArchivo);
    
    Integer countRegistro(BigDecimal idArchivo, String tabla);
    
    Integer countRegistroError(BigDecimal idArchivo, String tabla);
    
    List<CatErrorReporteUtil> getErroresTramites(BigDecimal idArchivo);
    
    List<ReporteUtilH3103NNG> getListIdArchivoNng(BigDecimal idArchivo);

}
