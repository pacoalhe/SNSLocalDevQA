package mx.ift.sns.negocio.ng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.ng.ArchivoDesconocido;
import mx.ift.sns.modelo.ng.ArchivoTramiteH1;
import mx.ift.sns.modelo.ng.ArchivoTramiteH2;
import mx.ift.sns.modelo.ng.ReporteUtilH3101NN;
import mx.ift.sns.modelo.ng.ReporteUtilH3102NNP;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.IConfiguracionFacade;

public interface IReporteUtilizacionGeograficaNnService extends IConfiguracionFacade{

	/**
     * Consulta de los archivos 
     * @return listado de numeracion nacional
     */
    List<ArchivoTramiteH1> findH3101(FiltroReportesUtilizacion pFiltrosSolicitud);
    
    /**
     * Recupera el número de solicitudes de reportes de utilizacion de numeraciones nacionales que cumplen los filtros
     * dados.
     * @param pFiltrosSolicitud filtros de busqueda
     * @return número de solicitudes de reportes de utilizacion
     */
    int findAllH3101NnCount(FiltroReportesUtilizacion pFiltrosSolicitud);
    
    ArchivoTramiteH1 getReportesH1ById(BigDecimal idArchivo);
    
    List<ArchivoTramiteH2> findH3102(FiltroReportesUtilizacion pFiltrosSolicitud);
    
    List<Proveedor> findAllProveedores() throws Exception;
    
    int findAllH3102NgCount(FiltroReportesUtilizacion pFiltrosSolicitud);
    
    /**
     * Recupera el catálogo de estados de RU.
     * @return List
     * @throws Exception en caso de error.
     */
    List<EstadoSolicitud> findAllEstadosRU() throws Exception;
    
    /**
     * Méotodo que salva una solicitud de reporte de utilizacion Numeros nacionales.
     * @param pSolicitud solicitud a salvar
     * @return SolicitudReportesUtilNg
     */
    ArchivoTramiteH1 saveSolicitudNN(ArchivoTramiteH1 pSolicitud) throws Exception;
    ArchivoTramiteH2 saveSolicitudNNP(ArchivoTramiteH2 pSolicitud) throws Exception;
    
    /**
     * Recupera una Solicitud de reportes utilizacion Nng con todas sus dependencias cargadas.
     * @param idSolicitud id de la solicitud
     * @return SolicitudReportesUtilNg
     */

    ArchivoTramiteH2 getReportesH2ById(BigDecimal idSolicitud) throws Exception;
    
    ArchivoTramiteH1 getReporteUtilidadEagerLoadNn(ArchivoTramiteH1 pArchivo);
    ArchivoTramiteH2 getReporteUtilidadEagerLoadNg(ArchivoTramiteH2 pArchivo);
    
    List<ReporteUtilH3101NN> getListIdArchivoNn(BigDecimal idArchivo);
    
    List<ReporteUtilH3102NNP> getListIdArchivoNg(BigDecimal idArchivo);

    List<Oficio> getOficiosBySolicitud(BigDecimal idSol);
    
    List<ArchivoDesconocido> findAllReporteDesc();
	
}
