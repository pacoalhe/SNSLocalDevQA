
package mx.ift.sns.web.backend.lazymodels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaRangos;
import mx.ift.sns.modelo.nng.EstatusIntegracionNngCIR;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.lazymodels.multiseleccion.ILazyModelRefreshable;
import mx.ift.sns.web.backend.nng.asignacion.DetalleSerieAnalisisNng;

/**
 * Clase de implementación tipo LazyDataModel que carga la consulta de los datos
 * de Series para el cambio de IDO de asignatario de CIR
 * 
 * @author MAVO
 * @since 27 de noviembre de 2023
 */
public class RangoNngIntegracionLazyModel extends LazyDataModel<DetalleSerieAnalisisNng> {

	/**
	 * Identificador único de objeto de clase
	 */
	private static final long serialVersionUID = 3951902744005199022L;

	private static final Logger logger = LoggerFactory.getLogger(RangoNngIntegracionLazyModel.class);

	/** Colección de objetos. */
	private List<DetalleSerieAnalisisNng> dataSource;

	/** Filtros de búsqueda. */
	private FiltroBusquedaRangos filtros;

	/** Facade de servicios. */
	private INumeracionNoGeograficaFacade nngFacade;

	/** Gestor de Selección Múltiple sobre la tabla Lazy. */
	private ILazyModelRefreshable multiSelectionManager;

	/** Indica si hay que resetear la paginación. */
	private boolean resetPaginacion = false;

	/**
	 * Indica que se trata de una búsqueda automática usando los filtros de columna.
	 */
	private boolean busquedaFiltros = false;

	/* Indica el tipo de consulta que se realizará para rangos */
	private int tipoConsulta = 0;

	/** Contiene la lista de rango fraccionados a mostrar **/
	private List<RangoSerieNng> listaRangoFraccionados;

	private List<IntegracionCIRSolicitadosNng> integracionesSolicitadas;

	/**
	 * Constructor de la clase
	 */
	public RangoNngIntegracionLazyModel() {
		dataSource = new ArrayList<DetalleSerieAnalisisNng>(1);
	}

	@Override
	public DetalleSerieAnalisisNng getRowData(String rowKey) {
		for (DetalleSerieAnalisisNng detalle : dataSource) {
			if (detalle.getRango().getId().getId().toString().equals(rowKey)) {
				return detalle;
			}
		}
		return null;
	}

	@Override
	public Object getRowKey(DetalleSerieAnalisisNng detalle) {
		if (detalle  == null) {
			return 1;
		}else if ( detalle.getRango() == null) {
			return detalle;
		}else if(detalle.getRango().getId() == null) {
			return detalle.getRango().toString();
		}else if (detalle.getRango().getId().getId()== null) {
			return detalle.getRango().getId().toString();
		}else{
			return detalle.getRango().getId().getId().toString();
		}
	}

	@Override
	public List<DetalleSerieAnalisisNng> load(int first, int pageSize, String sortField, SortOrder sortOrder,
			Map<String, Object> filters) {

		if (filtros == null || nngFacade == null) {
			logger.debug("Entra al default");
			return new ArrayList<DetalleSerieAnalisisNng>(1);
		}

		try {

			// Si no se utilizan filtros de columna, se puede paginar.
			filtros.setUsarPaginacion(true);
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
				resetPaginacion = false;
			} else {
				filtros.setNumeroPagina(first);
			}

			// Búsqueda normal sin filtros de columna. Solo con filtros de interfaz.
			dataSource.clear();

			List<RangoSerieNng> listaRangos = null;

			switch (tipoConsulta) {
			case 1: // Busca todos los rangos para la tabla de series en bloque
				logger.debug("Se carga tipo de consulta 1 para Rangos Serie");
				this.setRowCount(nngFacade.findAllRangosAsignadosByFiltroAndAgrupacionCount(filtros));
				listaRangos = nngFacade.findAllRangosAsignadosByFiltroAndAgrupacion(filtros);
				for (RangoSerieNng rango : listaRangos) {
					DetalleSerieAnalisisNng detalle = new DetalleSerieAnalisisNng();
					detalle.setRango(rango);
					dataSource.add(detalle);
				}
				break;
			case 2: // agrega unicamente el rango seleccionado para fraccionar
				logger.debug("Se carga tipo de consulta 2 rangos para fraccionar");
				dataSource.add(this.getRowData());
				this.setRowCount(dataSource.size());
				break;
			case 3: // Genera lista de rango fraccionado
				logger.debug("Se carga tipo de consulta 3 para rangos fraccionados");
				for (RangoSerieNng rango : listaRangoFraccionados) {
					DetalleSerieAnalisisNng detalle = new DetalleSerieAnalisisNng();
					detalle.setRango(rango);
					dataSource.add(detalle);
				}
				this.setRowCount(dataSource.size());
				break;
			case 4:
				if (integracionesSolicitadas != null) {
					dataSource.clear();
					logger.debug("Se carga tupo de consulta 4 para rangos de integraciones:"+integracionesSolicitadas.size());
					// Carga los rangos con base en una lista de integraciones solicitadas
					// existentes
					
					for (IntegracionCIRSolicitadosNng integracion : integracionesSolicitadas) {
						if (integracion.getEstatusIntegracion()
								.getIdEstatusIntegracion() != EstatusIntegracionNngCIR.CANCELADO) {
							RangoSerieNng rango = nngFacade
									.getRangoSerieById(integracion.getIdRangoSerieNng().getId().getId());
							DetalleSerieAnalisisNng detalle = new DetalleSerieAnalisisNng();
							detalle.setRango(rango);
							dataSource.add(detalle);
						}
					}
					this.setRowCount(dataSource.size());
				}
			default:
				listaRangos = new ArrayList<RangoSerieNng>();
				break;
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
			logger.debug("-------Data source -tamaño de la lista de rangos" + dataSource.size());
			
			return dataSource;

		} catch (Exception e) {
			logger.error("Error en el load: ", e);
			dataSource = new ArrayList<DetalleSerieAnalisisNng>(1);
			return dataSource;
		}
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return integracionesSolicitadas
	 */
	public List<IntegracionCIRSolicitadosNng> getIntegracionesSolicitadas() {
		return integracionesSolicitadas;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param integracionesSolicitadas the integracionesSolicitadas to set
	 */
	public void setIntegracionesSolicitadas(List<IntegracionCIRSolicitadosNng> integracionesSolicitadas) {
		this.integracionesSolicitadas = integracionesSolicitadas;
	}

	/** Resetea los valores de búsqueda y paginación. */
	public void clear() {
		resetPaginacion = true;
		busquedaFiltros = false;
		dataSource.clear();
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return filtros
	 */
	public FiltroBusquedaRangos getFiltros() {
		return filtros;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return nngFacade
	 */
	public INumeracionNoGeograficaFacade getNngFacade() {
		return nngFacade;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return multiSelectionManager
	 */
	public ILazyModelRefreshable getMultiSelectionManager() {
		return multiSelectionManager;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return resetPaginacion
	 */
	public boolean isResetPaginacion() {
		return resetPaginacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return busquedaFiltros
	 */
	public boolean isBusquedaFiltros() {
		return busquedaFiltros;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param filtros the filtros to set
	 */
	public void setFiltros(FiltroBusquedaRangos filtros) {
		this.filtros = filtros;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param nngFacade the nngFacade to set
	 */
	public void setNngFacade(INumeracionNoGeograficaFacade nngFacade) {
		this.nngFacade = nngFacade;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param multiSelectionManager the multiSelectionManager to set
	 */
	public void setMultiSelectionManager(ILazyModelRefreshable multiSelectionManager) {
		this.multiSelectionManager = multiSelectionManager;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param resetPaginacion the resetPaginacion to set
	 */
	public void setResetPaginacion(boolean resetPaginacion) {
		this.resetPaginacion = resetPaginacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param busquedaFiltros the busquedaFiltros to set
	 */
	public void setBusquedaFiltros(boolean busquedaFiltros) {
		this.busquedaFiltros = busquedaFiltros;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tipoConsulta
	 */
	public int getTipoConsulta() {
		return tipoConsulta;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tipoConsulta the tipoConsulta to set
	 */
	public void setTipoConsulta(int tipoConsulta) {
		this.tipoConsulta = tipoConsulta;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaRangoFraccionados
	 */
	public List<RangoSerieNng> getListaRangoFraccionados() {
		return listaRangoFraccionados;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaRangoFraccionados the listaRangoFraccionados to set
	 */
	public void setListaRangoFraccionados(List<RangoSerieNng> listaRangoFraccionados) {
		this.listaRangoFraccionados = listaRangoFraccionados;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return dataSource
	 */
	public List<DetalleSerieAnalisisNng> getDataSource() {
		return dataSource;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param dataSource the dataSource to set
	 */
	public void setDataSource(List<DetalleSerieAnalisisNng> dataSource) {
		this.dataSource = dataSource;
	}

}
