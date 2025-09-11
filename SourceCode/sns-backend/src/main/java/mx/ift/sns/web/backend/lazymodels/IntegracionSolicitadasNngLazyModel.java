package mx.ift.sns.web.backend.lazymodels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaRangos;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.lazymodels.multiseleccion.ILazyModelRefreshable;

/**
 * Clase de implementación tipo LazyDataModel que carga la consulta de los datos de Series para 
 * el cambio de IDO de asignatario de CIR
 * @author MAVO
 * @since 27 de noviembre de 2023
 */
public class IntegracionSolicitadasNngLazyModel  extends LazyDataModel<IntegracionCIRSolicitadosNng> {

	/**
	 * 
	 */
	private static final long serialVersionUID = -2574088118309611565L;

	/**
	 * Identificador único de objeto de clase
	 */
	
	
	 private static final Logger logger = LoggerFactory.getLogger(IntegracionSolicitadasNngLazyModel.class);
	
	  /** Colección de objetos. */
    private List<IntegracionCIRSolicitadosNng> dataSource;

    /** Filtros de búsqueda. */
    private FiltroBusquedaRangos filtros;

    /** Facade de servicios. */
    private INumeracionNoGeograficaFacade nngFacade;

    /** Gestor de Selección Múltiple sobre la tabla Lazy. */
    private ILazyModelRefreshable multiSelectionManager;

    /** Indica si hay que resetear la paginación. */
    private boolean resetPaginacion = false;

    /** Indica que se trata de una búsqueda automática usando los filtros de columna. */
    private boolean busquedaFiltros = false;
    
       

	/**
	 * Constructor de la clase
	 */
	public IntegracionSolicitadasNngLazyModel() {
		 dataSource = new ArrayList<IntegracionCIRSolicitadosNng>(1);
	}


    @Override
    public IntegracionCIRSolicitadosNng getRowData(String rowKey) {
        for (IntegracionCIRSolicitadosNng integracion : dataSource) {
            if (integracion.getId().toString().equals(rowKey)) {
                return integracion;
            }
        }
        return null;
    }

    @Override
    public Object getRowKey(IntegracionCIRSolicitadosNng integracion) {
    	logger.debug("Entra al getRowKey de Rangos por cambiar");
        return integracion.getId().toString();
    }

    @Override
    public List<IntegracionCIRSolicitadosNng> load(int first, int pageSize, String sortField, SortOrder sortOrder,
            Map<String, Object> filters) {
    	logger.debug("Entra al load de integraciones solicitadas");
        if (filtros == null || nngFacade == null) {
            return new ArrayList<IntegracionCIRSolicitadosNng>(1);
        }

        try {

            // Si no se utilizan filtros de columna, se puede paginar.
            filtros.setUsarPaginacion(true);
            filtros.setResultadosPagina(pageSize);

            // Si la búsqueda anterior era por filtros hay que reiniciar los contadores. Si no,
            // dejamos el valor que tenga "resetPaginacion" por defecto.
            if (busquedaFiltros) {
                resetPaginacion = true;
                busquedaFiltros = false;
            }

            // Solo se resetea la paginación cuando se pulsa en buscar, no cuando se pagina.
            if (resetPaginacion) {
                filtros.setNumeroPagina(0);              
                resetPaginacion = false;
            } else {
                filtros.setNumeroPagina(first);
            }

            // Búsqueda normal sin filtros de columna. Solo con filtros de interfaz.
            dataSource.clear();
            //carga datos
            dataSource = nngFacade.findIntegracionesSolicitadasBySolicitud(filtros.getIdSolicitud());
            
            // CallBack para el gestor de selección múltiple que gestiona éste LazyModel. Por cada invocación Ajax
            // al método 'load' del LazyModel se invoca al método 'refreshLazyModelSeleccion' implementado en el
            // gestor para que actualice la selección múltiple que se ha de mostrar en la tabla.
            if (multiSelectionManager != null) {
                multiSelectionManager.refreshLazyModelSelection(first, pageSize, null);
            }
            logger.debug("-------Data source -tamaño de la lista de rangos"+ dataSource.size());
            this.setRowCount(dataSource.size());
            return dataSource;

        } catch (Exception e) {
        	logger.error("Error en el load: ", e);
            dataSource = new ArrayList<IntegracionCIRSolicitadosNng>(1);
            return dataSource;
        }
    }

    /** Resetea los valores de búsqueda y paginación. */
    public void clear() {
        resetPaginacion = true;
        busquedaFiltros = false;
    }


	/**Metodo que permite obtener el valor
	 * @return  dataSource
	 */
	public List<IntegracionCIRSolicitadosNng> getDataSource() {
		return dataSource;
	}


	/**Método que permite agregar el valor
	 * @param dataSource the dataSource to set
	 */
	public void setDataSource(List<IntegracionCIRSolicitadosNng> dataSource) {
		this.dataSource = dataSource;
	}


	/**Metodo que permite obtener el valor
	 * @return  filtros
	 */
	public FiltroBusquedaRangos getFiltros() {
		return filtros;
	}


	/**Método que permite agregar el valor
	 * @param filtros the filtros to set
	 */
	public void setFiltros(FiltroBusquedaRangos filtros) {
		this.filtros = filtros;
	}


	/**Metodo que permite obtener el valor
	 * @return  nngFacade
	 */
	public INumeracionNoGeograficaFacade getNngFacade() {
		return nngFacade;
	}


	/**Método que permite agregar el valor
	 * @param nngFacade the nngFacade to set
	 */
	public void setNngFacade(INumeracionNoGeograficaFacade nngFacade) {
		this.nngFacade = nngFacade;
	}


	/**Metodo que permite obtener el valor
	 * @return  multiSelectionManager
	 */
	public ILazyModelRefreshable getMultiSelectionManager() {
		return multiSelectionManager;
	}


	/**Método que permite agregar el valor
	 * @param multiSelectionManager the multiSelectionManager to set
	 */
	public void setMultiSelectionManager(ILazyModelRefreshable multiSelectionManager) {
		this.multiSelectionManager = multiSelectionManager;
	}


	/**Metodo que permite obtener el valor
	 * @return  resetPaginacion
	 */
	public boolean isResetPaginacion() {
		return resetPaginacion;
	}


	/**Método que permite agregar el valor
	 * @param resetPaginacion the resetPaginacion to set
	 */
	public void setResetPaginacion(boolean resetPaginacion) {
		this.resetPaginacion = resetPaginacion;
	}


	/**Metodo que permite obtener el valor
	 * @return  busquedaFiltros
	 */
	public boolean isBusquedaFiltros() {
		return busquedaFiltros;
	}


	/**Método que permite agregar el valor
	 * @param busquedaFiltros the busquedaFiltros to set
	 */
	public void setBusquedaFiltros(boolean busquedaFiltros) {
		this.busquedaFiltros = busquedaFiltros;
	}




}

