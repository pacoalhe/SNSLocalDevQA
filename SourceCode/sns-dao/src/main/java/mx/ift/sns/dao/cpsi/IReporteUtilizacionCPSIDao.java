package mx.ift.sns.dao.cpsi;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cpsi.ArchivoTramiteH6H2;
import mx.ift.sns.modelo.cpsi.ReporteErrorUtilH3106H2CPSI;
import mx.ift.sns.modelo.cpsi.ReporteUtilH3106H2CPSI;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesCPSI;
import mx.ift.sns.modelo.ng.CatErrorReporteUtil;

public interface IReporteUtilizacionCPSIDao extends IBaseDAO<ArchivoTramiteH6H2>{

	List<ArchivoTramiteH6H2> findH3106H2CPSI(FiltroBusquedaSolicitudesCPSI pFiltrosSolicitud, String tipoTramite);
	
    int findAllH3106H2CPSICount(FiltroBusquedaSolicitudesCPSI pFiltrosSolicitud, String tipoTramite);

    ArchivoTramiteH6H2 getSolicitudCpsiRuById(BigDecimal idArchivo);
    
    ArchivoTramiteH6H2 getSolicitudReporteUtilEagerLoad(ArchivoTramiteH6H2 pArchivo);
    
    Integer countRegistro(BigDecimal idArchivo, String tabla);
    
    Integer countRegistroError(BigDecimal idArchivo, String tabla);
    
    List<CatErrorReporteUtil> getErroresTramites(BigDecimal idArchivo);
    
    List<ReporteUtilH3106H2CPSI> getReporteUtilH3106H2Id(BigDecimal idArchivo);
    
    List<ReporteErrorUtilH3106H2CPSI> getReporteUtilH3106H2ErrorId(BigDecimal idArchivo);
    
    List<ReporteUtilH3106H2CPSI> getListIdArchivoCPSI(BigDecimal idArchivo);
}
