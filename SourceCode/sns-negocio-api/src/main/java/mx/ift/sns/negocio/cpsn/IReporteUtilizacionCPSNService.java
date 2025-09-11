package mx.ift.sns.negocio.cpsn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cpsn.ArchivoTramiteH6H1;
import mx.ift.sns.modelo.cpsn.ReporteUtilH3106H1CPSN;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesCpsn;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.IConfiguracionFacade;

public interface IReporteUtilizacionCPSNService extends IConfiguracionFacade {

    List<Proveedor> findAllProveedores() throws Exception;
    
    List<EstadoSolicitud> findAllEstadosRU() throws Exception;
	
    List<ArchivoTramiteH6H1> findH3106H1CPSN(FiltroBusquedaSolicitudesCpsn pFiltrosSolicitud);
    
	int findH3106H1CPSNCount(FiltroBusquedaSolicitudesCpsn pFiltrosSolicitud);
		
	ArchivoTramiteH6H1 getReportesH6H1ById(BigDecimal idArchivo);
	
	ArchivoTramiteH6H1 getSolicitudReporteUtilEagerLoad(ArchivoTramiteH6H1 pArchivo);
	
	ArchivoTramiteH6H1 saveSolicitudRu(ArchivoTramiteH6H1 pArchivo);
	
	List<ReporteUtilH3106H1CPSN> getListIdArchivoCPSN(BigDecimal idArchivo);
	
	List<Oficio> getOficiosBySolicitud(BigDecimal idSol);

}
