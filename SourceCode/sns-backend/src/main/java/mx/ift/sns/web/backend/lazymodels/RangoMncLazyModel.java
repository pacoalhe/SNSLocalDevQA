package mx.ift.sns.web.backend.lazymodels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaRangosMnc;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.negocio.mnc.IDevolucionLiberacionFacade;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.lazymodels.multiseleccion.ILazyModelRefreshable;


/**
 * Implementación LazyModel para consulta Lazy de Rangos de MNC
 */
public class RangoMncLazyModel  extends LazyDataModel<RangoMNC> {

	/**
	 * Identificador único de clase  para identificar el objeto al cálsulo del tiempo de ejecución
	 */
	private static final long serialVersionUID = -4853468676940539929L;
	
	 /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(RangoMncLazyModel.class);

    /** Colección de objetos. */
    private List<RangoMNC> dataSource;

    /** Filtros de búsqueda. */
    private FiltroBusquedaRangosMnc filtros;

    /** Facade de servicios. */
    private IDevolucionLiberacionFacade facade;

    /** Indica si hay que resetear la paginación. */
    private boolean resetPaginacion = false;

    /** Indica que se trata de una búsqueda automática usando los filtros de columna. */
    private boolean busquedaFiltros = false;
    
    private RangoMNC mncQuitar;

    /** Gestor de Selección Múltiple sobre la tabla Lazy. */
    private ILazyModelRefreshable multiSelectionManager;

    

	public RangoMncLazyModel() {
		 dataSource = new ArrayList<RangoMNC>(1);
		 
	}
	 @Override
	    public RangoMNC getRowData(String rowKey) {
	        for (RangoMNC rango : dataSource) {
	            if (rango.getId().getIdMNC().toString().equals(rowKey)) {
	                return rango;
	            }
	        }
	        return null;
	    }

	    @Override
	    public Object getRowKey(RangoMNC pRango) {
	        return pRango.getId().getIdMNC().toString();
	    }

	    @Override
	    public List<RangoMNC> load(int first, int pageSize, String sortField, SortOrder sortOrder,
	            Map<String, Object> filters) {
	    	LOGGER.debug("eNTRA A LOAD!!!!!");
	        if (filtros == null || facade == null) {
	            LOGGER.error("Error en la carga. El servicio o los filtros no se han definido.");
	            return new ArrayList<RangoMNC>(1);
	        }

	        try {

                // Si no se utilizan filtros de columna, se puede paginar.
                filtros.setUsarPaginacion(true);
                filtros.setResultadosPagina(pageSize);
                LOGGER.debug("Entra a paso6");
               
                // Si la búsqueda anterior era por filtros hay que reiniciar los contadores. Si no,
                // dejamos el valor que tenga "resetPaginacion" por defecto.
                if (busquedaFiltros) {
                    resetPaginacion = true;
                    busquedaFiltros = false;
                }

                LOGGER.debug("Entra a paso6--a");
                // Si la búsqueda es sin filtros de campo, la ordenación se hace en la query
                // al buscar los resueltados.
                if (sortField != null) {
                    filtros.getOrdenCampos().clear();
                    if (sortOrder.name().equals("ASCENDING")) {
                        filtros.setOrdernarPor(sortField, FiltroBusquedaRangosMnc.ORDEN_ASC);
                    } else if (sortOrder.name().equals("DESCENDING")) {
                        filtros.setOrdernarPor(sortField, FiltroBusquedaRangosMnc.ORDEN_DESC);
                    }
                }

                // Solo se resetea la paginación cuando se pulsa en buscar, no cuando se pagina.
                if (resetPaginacion) {
                    filtros.setNumeroPagina(0);
                    this.setRowCount(facade.findAllMncAsignadosCount(filtros));
                    resetPaginacion = false;
                } else {
                    // this.setRowCount(dataSource.size());
                    filtros.setNumeroPagina(first);
                }

                // Búsqueda normal sin filtros de columna. Solo con filtros de interfaz.
                if (LOGGER.isDebugEnabled()) {
                    LOGGER.debug(filtros.toString());
                }
                //dataSource.clear();
                //Buscamos un rango
                List<RangoMNC> rangoEncontrado = facade.findAllMncAsignados(filtros);
                LOGGER.debug("Entra a paso7");
                for (RangoMNC range : rangoEncontrado) {
                	if (dataSource.isEmpty()) {
                		LOGGER.debug("la lista está vacía , se debe agregar el primero");
                		 dataSource.addAll(facade.findAllMncAsignados(filtros));
                	}else {
                		//se busca entre los rangos ya buscados
                		if(dataSource.contains(range)) {
                			LOGGER.debug("si lo contiene");	                			
                		}else {
                			LOGGER.debug("no lo contiene");
                			dataSource.add(range);
                		}
                	}
                }
               
                if (mncQuitar != null) {
                	LOGGER.debug("este es el que se va a quitar:"+mncQuitar.getId().getIdMNC());
                	if (!dataSource.isEmpty()) {
                		dataSource.remove(mncQuitar);
                	}
                }
                // CallBack para el gestor de selección múltiple que gestiona éste LazyModel. Por cada invocación Ajax
                // al método 'load' del LazyModel se invoca al método 'refreshLazyModelSeleccion' implementado en el
                // gestor para que actualice la selección múltiple que se ha de mostrar en la tabla.
                if (multiSelectionManager != null) {
                    multiSelectionManager.refreshLazyModelSelection(first, pageSize, null);
                    LOGGER.debug("Entra a paso 8");
                }

                return dataSource;

	        } catch (Exception e) {
	            LOGGER.error("load: " + e.getMessage());
	            dataSource = new ArrayList<RangoMNC>(1);
	            return dataSource;
	        }
	    }

	    /** Resetea los valores de búsqueda y paginación. */
	    public void clear() {
	        resetPaginacion = true;
	        busquedaFiltros = false;
	    }
	    
	    public void removeMNCFromList(RangoMNC rango) {
	    	mncQuitar = new RangoMNC();
	    	mncQuitar= rango;
	    }

	    /**
	     * Recupera el valor de un campo específico de un rango.
	     * @param pRango Información del Rango.
	     * @param pCampo Valor del campo a recuperar.
	     * @return String con el valor del campo a recuperar.
	     */
	    public String getFieldValue(RangoMNC pRango, String pCampo) {

	        // Se podría utilizar reflection para obtener los campos pero es
	        // muy costoso computacionalmente y no merece la pena ya que sabemos
	        // de antemano qué campos se van a requerir y es más rápido usar
	        // los if's.

	        // En RangoSerieCampoComparator existe el mismo método. Si se modifica
	        // éste hay que modificar el homónimo en RangoSerieCampoComparator

	        String fieldValue = "";
	        try {
	            if (pCampo.equals("mcc.codigo")) {
	                fieldValue = String.valueOf(pRango.getId().getIdMCC());
	            } else if (pCampo.equals("serie.id.sna")) {
	                fieldValue =  String.valueOf(pRango.getMnc().getId().getIdMNC());
	            } else if (pCampo.equals("numInicio")) {
	                fieldValue = pRango.getMsinInicio();
	            } else if (pCampo.equals("numFinal")) {
	                fieldValue = pRango.getMsinFin();
	            } else if (pCampo.equals("asignatario.nombre")) {
	                fieldValue = pRango.getAsignatario().getNombre();
	            } else if (pCampo.equals("consecutivoAsignacion")) {
	                fieldValue = String.valueOf(pRango.getConsecutivoAsignacion());
	            } else if (pCampo.equals("fechaAsignacion")) {
	                if (pRango.getFechaAsignacion() != null) {
	                    fieldValue = FechasUtils.fechaToString(pRango.getFechaAsignacion());
	                }
	            } else if (pCampo.equals("oficioAsignacion")) {
	                fieldValue = pRango.getOficioAsignacion();
	            } else if (pCampo.equals("asignatario.ida")) {
	                if (pRango.getAsignatario().getIda() != null) {
	                    fieldValue = String.valueOf(pRango.getAsignatario().getIda());
	                }
	            }
	        } catch (NullPointerException npe) {
	            fieldValue = "";
	        }

	        if (fieldValue == null) {
	            fieldValue = "";
	        }

	        return fieldValue;
	    }

	    // GETTERS & SETTERS

	    /**
	     * Asocia los filtros que se usarán en las búsquedas.
	     * @param filtros FiltroBusquedaSeries
	     */
	    public void setFiltros(FiltroBusquedaRangosMnc filtros) {
	        this.filtros = filtros;
	    }

	    /**
	     * Asocia el Facade de Servicios que utilizarán las búsquedas.
	     * @param nngFacade INumeracionNoGeograficaFacade
	     */
	    public void setFacadeServicios(IDevolucionLiberacionFacade facade) {
	        this.facade = facade;
	    }

	    /**
	     * Gestor de Selección Múltiple sobre la tabla Lazy.
	     * @param multiSelectionManager ILazyModelRefreshable
	     */
	    public void setMultiSelectionManager(ILazyModelRefreshable multiSelectionManager) {
	        this.multiSelectionManager = multiSelectionManager;
	    }
}
