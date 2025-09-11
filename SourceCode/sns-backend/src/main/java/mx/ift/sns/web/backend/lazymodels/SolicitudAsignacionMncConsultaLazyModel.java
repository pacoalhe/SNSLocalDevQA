package mx.ift.sns.web.backend.lazymodels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.asignacion.DetalleConsultaAsignacionMNC;
import mx.ift.sns.negocio.mnc.ICodigoMNCFacade;
import mx.ift.sns.web.backend.util.PaginatorUtil;

/**
 * Implementación LazyModel para consulta Lazy de Solicitudes de Asignación MNC.
 */
public class SolicitudAsignacionMncConsultaLazyModel extends LazyDataModel<DetalleConsultaAsignacionMNC> {

    /** Serialización. */
	private static final long serialVersionUID = 4977405836539233982L;

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudAsignacionMncConsultaLazyModel.class);

    /** Colección de objetos. */
    private List<DetalleConsultaAsignacionMNC> dataSource;

    /** Filtros de búsqueda. */
    private FiltroBusquedaSolicitudesMNC filtros;

    /** Servicio. */
    private ICodigoMNCFacade facade;

    /** Indica si hay que resetear la paginación. */
    private boolean resetPaginacion = true;

    /** Constructor. */
    public SolicitudAsignacionMncConsultaLazyModel() {
        dataSource = new ArrayList<DetalleConsultaAsignacionMNC>(1);
    }

    @Override
    public DetalleConsultaAsignacionMNC getRowData(String rowKey) {
        for (DetalleConsultaAsignacionMNC detalle : dataSource) {
            if (detalle.getConsecutivo().toString().equals(rowKey)) {
                return detalle;
            }
        }
        return null;
    }

    @Override
    public Object getRowKey(DetalleConsultaAsignacionMNC detalle) {
        return detalle.getConsecutivo().toString();
    }

    @Override
    public List<DetalleConsultaAsignacionMNC> load(int first, int pageSize, String sortField, SortOrder sortOrder,
            Map<String, Object> filters) {

        if (filtros == null || facade == null) {
            LOGGER.error("Error en la carga, el servicio o los filtros no se han definido.");
            return new ArrayList<DetalleConsultaAsignacionMNC>(1);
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
            this.setRowCount(facade.findAllSolicitudesAsignacionCount(filtros));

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
            dataSource = facade.findAllSolicitudesAsignacion(filtros);

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            dataSource = new ArrayList<DetalleConsultaAsignacionMNC>(1);
        }

        return dataSource;
    }


    /** Resetea los valores de búsqueda. */
    public void clear() {
        resetPaginacion = true;
    }

    // GETTERS & SETTERS

    /**
     * @param filtros the filtros to set
     */
    public void setFiltros(FiltroBusquedaSolicitudesMNC filtros) {
        this.filtros = filtros;
    }

    /**
     * Asocia el servicio que se usarán en las búsquedas.
     * @param facade INumeracionGeograficaService
     */
    public void setFacade(ICodigoMNCFacade facade) {
        this.facade = facade;
    }

}
