package mx.ift.sns.web.backend.nng.redistribucion.integracion;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSeries;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.web.backend.lazymodels.multiseleccion.ILazyModelRefreshable;

/**
 * Implementación LazyModel para consulta Lazy del detalle de Rangos
 * Fraccionados para la integración bloque IDO e IDA CIR
 * 
 */
public class DetalleRangosFraccionadosNngLazyModel extends LazyDataModel<RangoSerieNng> {

	/** Serialización. */
	private static final long serialVersionUID = -8631139164823709886L;

	/** Logger de la clase. */
	private static final Logger LOGGER = LoggerFactory.getLogger(DetalleRangosFraccionadosNngLazyModel.class);

	/** Colección de objetos. */
	private List<RangoSerieNng> dataSource;

	/** Filtros de búsqueda. */
	private FiltroBusquedaSeries filtros;

	/** Gestor de Selección Múltiple sobre la tabla Lazy. */
	private ILazyModelRefreshable multiSelectionManager;

	/** Indica si hay que resetear la paginación. */
	private boolean resetPaginacion = false;

	/**
	 * Indica que se trata de una búsqueda automática usando los filtros de columna.
	 */
	private boolean busquedaFiltros = false;

	private RangoSerieNng rangoQuitar;

	/** Constructor. */
	public DetalleRangosFraccionadosNngLazyModel() {
		dataSource = new ArrayList<RangoSerieNng>(1);
	}

	@Override
	public RangoSerieNng getRowData(String rowKey) {
		for (RangoSerieNng detalle : dataSource) {
			if (detalle.getSerie().getId().toString().equals(rowKey)) {
				return detalle;
			}
		}
		return null;
	}

	@Override
	public Object getRowKey(RangoSerieNng detalle) {
		return detalle.getSerie().getId().toString();
	}

	@Override
	public List<RangoSerieNng> load(int first, int pageSize, String sortField, SortOrder sortOrder,
			Map<String, Object> filters) {

		try {

			// Si no se utilizan filtros de columna, se puede paginar.
			filtros.setUsarPaginacion(false);
			filtros.setResultadosPagina(pageSize);

			// Si la búsqueda anterior era por filtros hay que reiniciar los contadores. Si
			// no,
			// dejamos el valor que tenga "resetPaginacion" por defecto.
			if (busquedaFiltros) {
				resetPaginacion = true;
				busquedaFiltros = false;
			}

			// Solo se resetea la paginación cuando se pulsa en buscar, no cuando se pagina.
			if (resetPaginacion) {
				filtros.setNumeroPagina(0);
				this.setRowCount(dataSource.size());
				resetPaginacion = false;
			} else {
				filtros.setNumeroPagina(first);
			}

			// Se llena la lista
			LOGGER.debug("La lista tiene el tamaño de: " + dataSource.size());

			if (rangoQuitar != null) {
				LOGGER.debug("este es el que se va a quitar:" + rangoQuitar.getId().getIdClaveServicio()
						+ rangoQuitar.getId().getSna() + rangoQuitar.getNumInicio() + "-" + rangoQuitar.getNumFinal());
				if (!dataSource.isEmpty()) {
					dataSource.remove(rangoQuitar);
				}
			}
			// CallBack para el gestor de selección múltiple que gestiona éste LazyModel.
			// Por cada invocación Ajax
			// al método 'load' del LazyModel se invoca al método
			// 'refreshLazyModelSeleccion' implementado en el
			// gestor para que actualice la selección múltiple que se ha de mostrar en la
			// tabla.
			if (multiSelectionManager != null) {
				multiSelectionManager.refreshLazyModelSelection(first, pageSize, null);
			}
			LOGGER.debug("-------Data source -tamaño de la lista de FRACCIONES" + dataSource.size());
			return dataSource;

		} catch (Exception e) {
			LOGGER.error("Error en el load: ", e);
			dataSource = new ArrayList<RangoSerieNng>(1);
			return dataSource;
		}
	}

	/** Resetea los valores de búsqueda y paginación. */
	public void clear() {
		resetPaginacion = true;
		busquedaFiltros = false;
	}

	public void removeRangoFromList(RangoSerieNng rango) {
		rangoQuitar = new RangoSerieNng();
		rangoQuitar = rango;
	}
	// GETTERS & SETTERS

	/**
	 * Asocia los filtros que se usarán en las búsquedas.
	 * 
	 * @param filtros FiltroBusquedaSeries
	 */
	public void setFiltros(FiltroBusquedaSeries filtros) {
		this.filtros = filtros;
	}

	/**
	 * @return the filtros
	 */
	public FiltroBusquedaSeries getFiltros() {
		return filtros;
	}

	/**
	 * Gestor de Selección Múltiple sobre la tabla Lazy.
	 * 
	 * @return multiSelectionManager
	 */
	public ILazyModelRefreshable getMultiSelectionManager() {
		return multiSelectionManager;
	}

	/**
	 * Gestor de Selección Múltiple sobre la tabla Lazy.
	 * 
	 * @param multiSelectionManager multiSelectionManager to set
	 */
	public void setMultiSelectionManager(ILazyModelRefreshable multiSelectionManager) {
		this.multiSelectionManager = multiSelectionManager;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return dataSource
	 */
	public List<RangoSerieNng> getDataSource() {
		return dataSource;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param dataSource the dataSource to set
	 */
	public void setDataSource(List<RangoSerieNng> dataSource) {
		this.dataSource = dataSource;
	}

}
