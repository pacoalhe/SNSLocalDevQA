package mx.ift.sns.dao.ng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.ng.ArchivoTramiteH1;
import mx.ift.sns.modelo.ng.CatErrorReporteUtil;
import mx.ift.sns.modelo.ng.ReporteErrorUtilH3101NN;
import mx.ift.sns.modelo.ng.ReporteUtilH3101NN;
import mx.ift.sns.modelo.solicitud.Solicitud;

public interface IReporteUtilizacionGeograficaNnDao extends IBaseDAO<ArchivoTramiteH1>{
	/**
     * Consulta de los archivos 
     * @return listado de numeracion nacional
     */
    List<ArchivoTramiteH1> findH3101(FiltroReportesUtilizacion pFiltrosSolicitud, String tipoTramite);
   
    /**
     * Recupera el número de solicitudes de reportes de utilizacion de numeraciones nacionales que cumplen los filtros dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de reportes de utilizacion
     */
    int findAllH3101NnCount(FiltroReportesUtilizacion pFiltrosSolicitud, String tipoTramite);
    
    ArchivoTramiteH1 getReportesH1ById(BigDecimal idArchivo);
    
    ArchivoTramiteH1 getReporteUtilidadEagerLoad(ArchivoTramiteH1 pArchivo);
 
	List<ReporteUtilH3101NN> getReporteUtilId(BigDecimal idArchivo);

	List<ReporteErrorUtilH3101NN> getReporteUtilErrorId(BigDecimal idArchivo);
    
    Solicitud getSolicitudIdTramControl(BigDecimal folioVE);
    
    Integer countRegistro(BigDecimal idArchivo, String tabla);
    
    Integer countRegistroError(BigDecimal idArchivo, String tabla);
    
    List<CatErrorReporteUtil> getErroresTramites(BigDecimal idArchivo);
    
    List<ReporteUtilH3101NN> getListIdArchivoNn(BigDecimal idArchivo);

}
