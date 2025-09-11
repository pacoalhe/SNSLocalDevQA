package mx.ift.sns.negocio.cpsi;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cpsi.ArchivoTramiteH6H2;
import mx.ift.sns.modelo.cpsi.ReporteUtilH3106H2CPSI;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesCPSI;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.IConfiguracionFacade;

public interface IReporteUtilizacionCPSIService extends IConfiguracionFacade {

    List<Proveedor> findAllProveedores() throws Exception;
    
    List<EstadoSolicitud> findAllEstadosRU();
    
    List<ArchivoTramiteH6H2> findH3106H2CPSI(FiltroBusquedaSolicitudesCPSI pFiltrosSolicitud);
    
    int findH3106H2CPSICount(FiltroBusquedaSolicitudesCPSI pFiltrosSolicitud);
    
    ArchivoTramiteH6H2 getSolicitudCpsiRuById(BigDecimal idSolicitud) throws Exception;
    
    ArchivoTramiteH6H2 saveSolicitudRu(ArchivoTramiteH6H2 pArchivo)throws Exception;
    
    ArchivoTramiteH6H2 getSolicitudReporteUtilEagerLoad(ArchivoTramiteH6H2 pArchivo);
    
    List<ReporteUtilH3106H2CPSI> getListIdArchivoCPSI(BigDecimal idArchivo);

    List<Oficio> getOficiosBySolicitud(BigDecimal idSol);	

}
