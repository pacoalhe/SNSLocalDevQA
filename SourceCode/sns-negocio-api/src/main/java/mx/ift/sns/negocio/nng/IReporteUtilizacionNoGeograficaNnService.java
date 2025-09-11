package mx.ift.sns.negocio.nng;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.nng.ArchivoTramiteH3;
import mx.ift.sns.modelo.nng.ArchivoTramiteH4;
import mx.ift.sns.modelo.nng.ArchivoTramiteH5;
import mx.ift.sns.modelo.nng.ReporteUtilH3103NNG;
import mx.ift.sns.modelo.nng.ReporteUtilH3104NNGP;
import mx.ift.sns.modelo.nng.ReporteUtilH3105NNGE;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.IConfiguracionFacade;

public interface IReporteUtilizacionNoGeograficaNnService extends IConfiguracionFacade{

	List<Proveedor> findAllProveedores() throws Exception;
	
    List<ArchivoTramiteH3> findH3103NNG(FiltroReportesUtilizacion pFiltrosSolicitud);
    
    List<ArchivoTramiteH4> findH3104NNGP(FiltroReportesUtilizacion pFiltrosSolicitud);

	int findAllH3103NNGCount(FiltroReportesUtilizacion pFiltrosSolicitud);
	
	ArchivoTramiteH3 saveSolicitudRuBloque(ArchivoTramiteH3 pSolicitud) throws Exception;
	
	int findAllH3104NNGPCount(FiltroReportesUtilizacion pFiltrosSolicitud);
	
	int findAllH3105NNGECount(FiltroReportesUtilizacion pFiltrosSolicitud);
	
	ArchivoTramiteH3 getReportesH3ById(BigDecimal pConsecutivo);
	
	ArchivoTramiteH4 getReportesH4ById(BigDecimal pConsecutivo);

    List<EstadoSolicitud> findAllEstadosRU() throws Exception;
    
    ArchivoTramiteH3 getSolicitudReporteUtilBloqueEagerLoad(ArchivoTramiteH3 pArchivo);
    
    ArchivoTramiteH5 getSolicitudReporteUtilEagerLoadNNGE(ArchivoTramiteH5 pArchivo);
    
    ArchivoTramiteH5 saveSolicitudEspecificoNng(ArchivoTramiteH5 pSolicitud) throws Exception;
    
    List<ArchivoTramiteH5> findH3105NNGE(FiltroReportesUtilizacion pFiltrosSolicitud);
    
    ArchivoTramiteH5 getReportesH5ById(BigDecimal pConsecutivo);
	
    ArchivoTramiteH4 getSolicitudReporteUtilEagerLoadNNGP(ArchivoTramiteH4 pArchivo);

    ArchivoTramiteH4 saveSolicitudProvistaNng(ArchivoTramiteH4 pSolicitud) throws Exception;
    
    List<ReporteUtilH3103NNG> getListIdArchivoNng(BigDecimal idArchivo);
    List<ReporteUtilH3104NNGP> getListIdArchivoNngp(BigDecimal idArchivo);
    List<ReporteUtilH3105NNGE> getListIdArchivoNnge(BigDecimal idArchivo);
   
    List<Oficio> getOficiosBySolicitud(BigDecimal idSol);

}
