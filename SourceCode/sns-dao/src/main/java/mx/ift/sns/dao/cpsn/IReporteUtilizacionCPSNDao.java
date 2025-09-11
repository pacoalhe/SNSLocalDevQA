package mx.ift.sns.dao.cpsn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cpsn.ArchivoTramiteH6H1;
import mx.ift.sns.modelo.cpsn.ReporteErrorUtilH3106H1CPSN;
import mx.ift.sns.modelo.cpsn.ReporteUtilH3106H1CPSN;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesCpsn;
import mx.ift.sns.modelo.ng.CatErrorReporteUtil;

public interface IReporteUtilizacionCPSNDao extends IBaseDAO<ArchivoTramiteH6H1>{
	
	List<ArchivoTramiteH6H1> findH3106H1CPSN(FiltroBusquedaSolicitudesCpsn pFiltrosSolicitud, String tipoTramite);
	
    int findAllH3106H1CPSNCount(FiltroBusquedaSolicitudesCpsn pFiltrosSolicitud, String tipoTramite);

    ArchivoTramiteH6H1 getReportesH1ById(BigDecimal idArchivo);
    
    ArchivoTramiteH6H1 getSolicitudReporteUtilEagerLoad(ArchivoTramiteH6H1 pArchivo);
    
    Integer countRegistro(BigDecimal idArchivo, String tabla);
    
    Integer countRegistroError(BigDecimal idArchivo, String tabla);
    
    List<CatErrorReporteUtil> getErroresTramites(BigDecimal idArchivo);
    
    List<ReporteUtilH3106H1CPSN> getReporteUtilH3106H1Id(BigDecimal idArchivo);
    
    List<ReporteErrorUtilH3106H1CPSN> getReporteUtilH3106H1ErrorId(BigDecimal idArchivo);
    
    List<ReporteUtilH3106H1CPSN> getListIdArchivoCPSN(BigDecimal idArchivo);

}
