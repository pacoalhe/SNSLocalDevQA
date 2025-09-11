package mx.ift.sns.dao.nng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.ng.CatErrorReporteUtil;
import mx.ift.sns.modelo.nng.ArchivoTramiteH4;
import mx.ift.sns.modelo.nng.ReporteErrorUtilH3104NNGP;
import mx.ift.sns.modelo.nng.ReporteUtilH3104NNGP;

public interface IReporteUtilizacionNoGeograficaNnpDao extends IBaseDAO<ArchivoTramiteH4> {

    List<ArchivoTramiteH4> findH3104NNGP(FiltroReportesUtilizacion pFiltrosSolicitud, String tipoTramite);

    int findAllH3104NngpCount(FiltroReportesUtilizacion pFiltrosSolicitud, String tipoTramite);
    
    ArchivoTramiteH4 getSolicitudReporteUtilEagerLoadNNGP(ArchivoTramiteH4 pArchivo);
    
    ArchivoTramiteH4 getReportesH4ById(BigDecimal pIdArchivo);
    
    List<ReporteUtilH3104NNGP> getReporteUtilH3104Id(BigDecimal idArchivo);
    
    List<ReporteErrorUtilH3104NNGP> getReporteUtilH3104ErrorId(BigDecimal idArchivo);
    
    Integer countRegistro(BigDecimal idArchivo, String tabla);
    
    Integer countRegistroError(BigDecimal idArchivo, String tabla);
    
    List<CatErrorReporteUtil> getErroresTramites(BigDecimal idArchivo);
    
    List<ReporteUtilH3104NNGP> getListIdArchivoNngp(BigDecimal idArchivo);
	
}
