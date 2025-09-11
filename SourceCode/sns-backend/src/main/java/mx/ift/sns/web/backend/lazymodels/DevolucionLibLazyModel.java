package mx.ift.sns.web.backend.lazymodels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.filtros.FiltrosBusquedaSolicitudesCodigoIdaIdo;
import mx.ift.sns.negocio.cidn.devolucion.ISolicitudDevolucionService;
import mx.ift.sns.web.backend.cidn.devolucion.SolicitudDevLibData;

public class DevolucionLibLazyModel extends LazyDataModel<SolicitudDevLibData> {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger log = LoggerFactory.getLogger(DevolucionLibLazyModel.class);

    /** Filtros de búsqueda. */
    private FiltrosBusquedaSolicitudesCodigoIdaIdo filter;

    private List<SolicitudDevLibData> dataSource;

    /** Indica si hay que resetear la paginación. */
    private boolean resetPaginacion = true;

    /** Devolucion Service. */
    private ISolicitudDevolucionService devolucionService;

    public DevolucionLibLazyModel() {
        dataSource = new ArrayList<SolicitudDevLibData>(1);
    }

    @Override
    public SolicitudDevLibData getRowData(String rowKey) {
        for (SolicitudDevLibData devLibSolData : dataSource) {
            if (devLibSolData.getConsecutivo().equals(rowKey)) {
                return devLibSolData;
            }
        }
        return null;
    }

    @Override
    public Object getRowKey(SolicitudDevLibData devLibSolData) {
        return devLibSolData.getConsecutivo();
    }

    @Override
    public List<SolicitudDevLibData> load(int first, int pageSize, String sortField, SortOrder sortOrder,
            Map<String, Object> filters) {
        log.debug("Iniciando load..........!");

        if ((filter == null) || (devolucionService == null)) {
            log.error("Error en la carga, el servicio o los filtros no se han definido.");
            return new ArrayList<SolicitudDevLibData>(1);
        }

        try {
            filter.setUsarPaginacion(true);
            filter.setResultadosPagina(pageSize);
            log.debug("Filter DATALAZYMODEL = " + filter.toString());
            if (resetPaginacion) {
                filter.setNumeroPagina(0);
                resetPaginacion = false;
                this.setRowCount(devolucionService.findAllDevolucionesCodigoCount(filter));
            } else {
                filter.setNumeroPagina(first);
            }

            if (log.isDebugEnabled()) {
                log.debug(filter.toString());
            }

            dataSource.clear();

            List<SolicitudDevolucionCodId> solicitudesList = devolucionService.findAllDevolucionesCodigo(filter);
            if (solicitudesList != null) {
                for (SolicitudDevolucionCodId solicitudDev : solicitudesList) {
                    dataSource.add(getDevolucionLibSolicitudData(solicitudDev));
                }
            }

            log.debug("dataSource size=> " + dataSource.size());

        } catch (Exception e) {
            log.error("Error inesperado", e);
            dataSource = new ArrayList<SolicitudDevLibData>(1);
        }

        return dataSource;
    }

    private SolicitudDevLibData getDevolucionLibSolicitudData(SolicitudDevolucionCodId solicitudDevolucion) {
        SolicitudDevLibData devSolicitudData = new SolicitudDevLibData();
        devSolicitudData.setConsecutivo(String.valueOf(solicitudDevolucion.getId()));
        devSolicitudData.setFolioVentanilla(solicitudDevolucion.getIdTramiteControl());
        devSolicitudData.setPstSolicitante(solicitudDevolucion.getProveedorSolicitante().getNombre());
        devSolicitudData.setFechaSolicitud(solicitudDevolucion.getFechaSolicitud());
        devSolicitudData.setEstatusSolicitud(solicitudDevolucion.getEstadoSolicitud().getDescripcion());
        devSolicitudData.setFechaPrevencion(solicitudDevolucion.getFechaPrevencion());
        devSolicitudData.setFechaRespuestaPrevencion(solicitudDevolucion.getFechaRespuestaPrevencion());
        devSolicitudData.setFechaSolicitudProrroga(solicitudDevolucion.getFechaSolicitudProrroga());
        devSolicitudData.setFechaRespuestaProrroga(solicitudDevolucion.getFechaRespuestaProrroga());
        devSolicitudData.setFechaSolicitudDesistimiento(solicitudDevolucion.getFechaDesistimiento());
        devSolicitudData.setFechaNegativa(solicitudDevolucion.getFechaNegativa());

        if (solicitudDevolucion.getCalculoSolicitudSemaforo() != null) {
        	devSolicitudData.setSemaforo(solicitudDevolucion.getCalculoSolicitudSemaforo().getRutaImagenBandColor());
        }

        devSolicitudData.setSolicitudDevolucion(solicitudDevolucion);

        return devSolicitudData;
    }

    /** Resetea los valores de búsqueda. */
    public void clear() {
        resetPaginacion = true;
    }

    public FiltrosBusquedaSolicitudesCodigoIdaIdo getFilter() {
        return filter;
    }

    public void setFilter(FiltrosBusquedaSolicitudesCodigoIdaIdo filter) {
        this.filter = filter;
    }

    public ISolicitudDevolucionService getDevolucionService() {
        return devolucionService;
    }

    public void setDevolucionService(ISolicitudDevolucionService devolucionService) {
        this.devolucionService = devolucionService;
    }

}
