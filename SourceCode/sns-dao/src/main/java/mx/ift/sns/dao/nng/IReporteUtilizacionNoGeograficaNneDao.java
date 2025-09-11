package mx.ift.sns.dao.nng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.ng.CatErrorReporteUtil;
import mx.ift.sns.modelo.nng.ArchivoTramiteH5;
import mx.ift.sns.modelo.nng.ReporteErrorUtilH3105NNGE;
import mx.ift.sns.modelo.nng.ReporteUtilH3105NNGE;

public interface IReporteUtilizacionNoGeograficaNneDao extends IBaseDAO<ArchivoTramiteH5> {

    List<ArchivoTramiteH5> findH3105NNGE(FiltroReportesUtilizacion pFiltrosSolicitud, String tipoTramite);
    
    ArchivoTramiteH5 getReportesH5ById(BigDecimal pIdArchivo);
    
    List<ReporteUtilH3105NNGE> getReporteUtilH3105Id(BigDecimal idArchivo);
    
    List<ReporteErrorUtilH3105NNGE> getReporteUtilH3105ErrorId(BigDecimal idArchivo);
    
    ArchivoTramiteH5 getSolicitudReporteUtilEagerLoadNNGE(ArchivoTramiteH5 pArchivo);
    
    Integer countRegistro(BigDecimal idArchivo, String tabla);
    
    Integer countRegistroError(BigDecimal idArchivo, String tabla);	
    
    List<CatErrorReporteUtil> getErroresTramites(BigDecimal idArchivo);
    
    List<ReporteUtilH3105NNGE> getListIdArchivoNnge(BigDecimal idArchivo);

}
