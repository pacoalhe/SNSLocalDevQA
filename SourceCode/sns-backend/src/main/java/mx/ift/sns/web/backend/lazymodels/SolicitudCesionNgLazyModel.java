package mx.ift.sns.web.backend.lazymodels;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.ng.SolicitudCesionNg;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.web.backend.ng.cesion.DetalleConsultaCesionNg;

import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementación LazyModel para consulta Lazy de Solicitudes de Cesión.
 */
public class SolicitudCesionNgLazyModel extends LazyDataModel<DetalleConsultaCesionNg> {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudCesionNgLazyModel.class);

    /** Colección de objetos. */
    private List<DetalleConsultaCesionNg> dataSource;

    /** Filtros de búsqueda. */
    private FiltroBusquedaSolicitudes filtros;

    /** Parseador de fechas. */
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    /** Servicio. */
    private INumeracionGeograficaService service;

    /** Indica si hay que resetear la paginación. */
    private boolean resetPaginacion = true;

    /** Constructor. */
    public SolicitudCesionNgLazyModel() {
        dataSource = new ArrayList<DetalleConsultaCesionNg>(1);
    }

    @Override
    public DetalleConsultaCesionNg getRowData(String rowKey) {
        for (DetalleConsultaCesionNg solicitud : dataSource) {
            if (solicitud.getConsecutivo().toString().equals(rowKey)) {
                return solicitud;
            }
        }
        return null;
    }

    @Override
    public Object getRowKey(DetalleConsultaCesionNg pSolicitud) {
        return pSolicitud.getConsecutivo().toString();
    }

    @Override
    public List<DetalleConsultaCesionNg> load(int first, int pageSize, String sortField, SortOrder sortOrder,
            Map<String, Object> filters) {

        if (filtros == null || service == null) {
            LOGGER.error("Error en la carga, el servicio o los filtros no se han definido.");
            return new ArrayList<DetalleConsultaCesionNg>(1);
        }

        try {
            // Información de paginación. El resto de filtros
            // viene dado por el bean que instancia el objeto.
            filtros.setUsarPaginacion(true);
            filtros.setResultadosPagina(pageSize);
            if (resetPaginacion) {
                filtros.setNumeroPagina(0);
                resetPaginacion = false;
                this.setRowCount(service.findAllSolicitudesCesionCount(filtros));
            } else {
                filtros.setNumeroPagina(first);
            }

            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug(filtros.toString());
            }

            dataSource.clear();
            
            // Búsqueda con paginación
            List<SolicitudCesionNg> listaSolicitudes = service.findAllSolicitudesCesion(filtros);
            
            for (SolicitudCesionNg sol : listaSolicitudes) {
                dataSource.add(this.getDetalleSolicitud(sol));
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            dataSource = new ArrayList<DetalleConsultaCesionNg>(1);
        }

        return dataSource;
    }
    
    /**
     * Obtiene el detalle.
     * @param sol solicitud
     * @return DetalleConsultaAsignacion
     */
    private DetalleConsultaCesionNg getDetalleSolicitud(SolicitudCesionNg sol) {

    	DetalleConsultaCesionNg detSol = new DetalleConsultaCesionNg();
        detSol.setConsecutivo(sol.getId().toString());
        detSol.setEstatus(sol.getEstadoSolicitud().getDescripcion());
        detSol.setNumOficio(sol.getNumOficioSolicitante());

        if (sol.getProveedorSolicitante() != null) {
            detSol.setCedente(sol.getProveedorSolicitante().getNombre());
        }
        if (sol.getFechaSolicitud() != null) {
            detSol.setFechaSolicitud(sdf.format(sol.getFechaSolicitud()));
        }
        if (sol.getFechaAsignacion() != null) {
            detSol.setFechaAsignacion(sdf.format(sol.getFechaAsignacion()));
        }
        if (sol.getIdTramiteControl() != null) {
        	detSol.setIdTramiteControl(sol.getIdTramiteControl());
        }
        if (sol.getCalculoSolicitudSemaforo() != null) {
        	detSol.setSemaforo(sol.getCalculoSolicitudSemaforo().getRutaImagenBandColor());
        }

        detSol.setSolicitud(sol);

        return detSol;
    }

    /** Resetea los valores de búsqueda. */
    public void clear() {
        resetPaginacion = true;
    }

    // GETTERS & SETTERS

    /**
     * Asocia los filtros que se usarán en las búsquedas.
     * @param filtros FiltroBusquedaSolicitudes
     */
    public void setFiltros(FiltroBusquedaSolicitudes filtros) {
        this.filtros = filtros;
    }

    /**
     * Asocia el servicio que se usarán en las búsquedas.
     * @param service INumeracionGeograficaService
     */
    public void setService(INumeracionGeograficaService service) {
        this.service = service;
    }
}
