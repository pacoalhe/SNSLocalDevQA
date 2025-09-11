package mx.ift.sns.web.backend.lazymodels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.liberacion.DetalleConsultaLiberacionMNC;
import mx.ift.sns.negocio.mnc.IDevolucionLiberacionFacade;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.util.PaginatorUtil;

public class SolicitudLiberacionMncLazyModel extends LazyDataModel<DetalleConsultaLiberacionMNC> {

	/** Serialización. */
	private static final long serialVersionUID = 8598117029305698741L;

	/** log de la clase. */
	private static final Logger log = LoggerFactory.getLogger(SolicitudLiberacionMncLazyModel.class);

	/** Colección de objetos. */
	private List<DetalleConsultaLiberacionMNC> dataSource;

	/** Identificador del Componente JSF de mensajes asociado a las búsquedas. */
	private String messagesId = null;

	/** Filtros de búsqueda. */
	private FiltroBusquedaSolicitudesMNC filtros;

	/** Servicio. */
	private IDevolucionLiberacionFacade facade;

	/** Indica si hay que resetear la paginación. */
	private boolean resetPaginacion = true;

	/** Constructor. */
	public SolicitudLiberacionMncLazyModel() {
		dataSource = new ArrayList<DetalleConsultaLiberacionMNC>(1);
	}

	@Override
	public DetalleConsultaLiberacionMNC getRowData(String rowKey) {
		for (DetalleConsultaLiberacionMNC detalle : dataSource) {
			if (detalle.getConsecutivo().toString().equals(rowKey)) {
				return detalle;
			}
		}
		return null;
	}

	@Override
	public Object getRowKey(DetalleConsultaLiberacionMNC detalle) {
		return detalle.getConsecutivo().toString();
	}

	@Override
	public List<DetalleConsultaLiberacionMNC> load(int first, int pageSize, String sortField, SortOrder sortOrder,
			Map<String, Object> filters) {
		log.debug("ENTRAR A CARGAR LA BUSQUEDA");
		if (filtros == null || facade == null) {
			log.error("Error en la carga, el servicio o los filtros no se han definido.");
			return new ArrayList<DetalleConsultaLiberacionMNC>(1);
		}

		try {
			// Información de paginación. El resto de filtros
			// viene dado por el bean que instancia el objeto.
			filtros.setUsarPaginacion(true);
			filtros.setResultadosPagina(pageSize);

			// Se saca la consulta del número de elementos para que se realice
			// independientemente de si
			// se está paginando, buscando o eliminando registros de la tabla, de forma que
			// el número de
			// elementos sea siempre el correcto y no pase que se queden páginas
			// inexistentes cuando se
			// eliminan registros.
			this.setRowCount(facade.findAllSolicitudesLiberacionCount(filtros));

			if (resetPaginacion) {
				filtros.setNumeroPagina(0);
				resetPaginacion = false;
			} else {
				// Se establece la página a mostrar dependiendo de los elementos totales, el
				// primer elemento
				// a mostrar y el número de elementos por página.
				filtros.setNumeroPagina(
						PaginatorUtil.getPagina(this.getRowCount(), first, filtros.getResultadosPagina()));
			}

			dataSource.clear();
			dataSource = facade.findAllSolicitudesLiberacion(filtros);

			// Indicaciones si no hay resultados
			if (dataSource.isEmpty() && (!StringUtils.isEmpty(messagesId))) {
				MensajesBean.addInfoMsg(messagesId, "No se han encontrado resultados para la búsqueda indicada");
			}

		} catch (Exception e) {
			log.error("Error inesperado: ", e);
			MensajesBean.addErrorMsg(messagesId, Errores.ERROR_0004);
			dataSource = new ArrayList<DetalleConsultaLiberacionMNC>(1);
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
	 * 
	 * @param filtros FiltroBusquedaSolicitudes
	 */
	public void setFiltros(FiltroBusquedaSolicitudesMNC filtros) {
		this.filtros = filtros;
	}

	/**
	 * Asocia el servicio que se usarán en las búsquedas.
	 * 
	 * @param facade INumeracionGeograficaService
	 */
	public void setService(IDevolucionLiberacionFacade facade) {
		this.facade = facade;
	}

	/**
	 * @return the resetPaginacion
	 */
	public boolean isResetPaginacion() {
		return resetPaginacion;
	}

	/**
	 * @param resetPaginacion the resetPaginacion to set
	 */
	public void setResetPaginacion(boolean resetPaginacion) {
		this.resetPaginacion = resetPaginacion;
	}

	/**
	 * @return the facade
	 */
	public IDevolucionLiberacionFacade getFacade() {
		return facade;
	}

	/**
	 * @param facade the facade to set
	 */
	public void setFacade(IDevolucionLiberacionFacade facade) {
		this.facade = facade;
	}

}
