package mx.ift.sns.web.backend.lazymodels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesRedistNng;
import mx.ift.sns.modelo.nng.cambiored.DetalleConsultaCambioRedBloNng;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.util.PaginatorUtil;

public class SolicitudCambioRedBloNngLazyModel extends LazyDataModel<DetalleConsultaCambioRedBloNng> {

	/** Serialización. */
	private static final long serialVersionUID = 2442124426591919858L;

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudCambioRedEspNngLazyModel.class);

    /** Colección de objetos. */
    private List<DetalleConsultaCambioRedBloNng> dataSource;
    
    /** Filtros de búsqueda. */
    private FiltroBusquedaSolicitudesRedistNng filtros;
    
    /** Servicio. */
    private INumeracionNoGeograficaFacade service;

    /** Indica si hay que resetear la paginación. */
    private boolean resetPaginacion = true;

    /** Constructor. */
    public SolicitudCambioRedBloNngLazyModel() {
        dataSource = new ArrayList<DetalleConsultaCambioRedBloNng>(1);
    }

    @Override
    public DetalleConsultaCambioRedBloNng getRowData(String rowKey) {
        for (DetalleConsultaCambioRedBloNng detalle : dataSource) {
            if (detalle.getConsecutivo().toString().equals(rowKey)) {
                return detalle;
            }
        }
        return null;
    }

    @Override
    public Object getRowKey(DetalleConsultaCambioRedBloNng detalle) {
        return detalle.getConsecutivo().toString();
    }

    @Override
    public List<DetalleConsultaCambioRedBloNng> load(int first, int pageSize, String sortField, SortOrder sortOrder,
            Map<String, Object> filters) {

        if (filtros == null || service == null) {
            LOGGER.error("Error en la carga, el servicio o los filtros no se han definido.");
            return new ArrayList<DetalleConsultaCambioRedBloNng>(1);
        }

        try {
            // Información de paginación. El resto de filtros
            // viene dado por el bean que instancia el objeto.
            filtros.setUsarPaginacion(true);
            // filtros.setResultadosPagina(pageSize);

            // Se saca la consulta del número de elementos para que se realice independientemente de si
            // se está paginando, buscando o eliminando registros de la tabla, de forma que el número de
            // elementos sea siempre el correcto y no pase que se queden páginas inexistentes cuando se
            // eliminan registros.
            
            this.setRowCount(service.findAllSolicitudesCambioConRedBloCount(filtros));

            if (resetPaginacion) {
                filtros.setNumeroPagina(0);
                resetPaginacion = false;
            } else {
                // Se establece la página a mostrar dependiendo de los elementos totales, el primer elemento
                // a mostrar y el número de elementos por página.
                filtros.setNumeroPagina(PaginatorUtil.getPagina(this.getRowCount(),
                        first, filtros.getResultadosPagina()));
            }

            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug(filtros.toString());
            }

            dataSource.clear(); 
            dataSource = service.findAllSolicitudesCambioConRedBlo(filtros);

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            dataSource = new ArrayList<DetalleConsultaCambioRedBloNng>(1);
        }

        return dataSource;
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
    public void setFiltros(FiltroBusquedaSolicitudesRedistNng filtros) {
        this.filtros = filtros;
    }

    /**
     * Asocia el servicio que se usarán en las búsquedas.
     * @param service INumeracionGeograficaService
     */
    public void setService(INumeracionNoGeograficaFacade service) {
        this.service = service;
    }
}
