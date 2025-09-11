package mx.ift.sns.web.backend.lazymodels;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.nng.ArchivoTramiteH3;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.negocio.nng.IReporteUtilizacionNoGeograficaNnService;
import mx.ift.sns.web.backend.nng.reporteUtilizacion.bloque.DetalleConsultaReporteUtilizacionNngBloque;
import mx.ift.sns.web.backend.util.PaginatorUtil;



public class SolicitudReporteUtilizacionNngBloqueConsultaLazyModel extends LazyDataModel<DetalleConsultaReporteUtilizacionNngBloque>{
	
	/** Serialización. */
	private static final long serialVersionUID = 1L;

	/** Logger de la clase. */
	private static final Logger LOGGER = LoggerFactory
			.getLogger(SolicitudReporteUtilizacionNngBloqueConsultaLazyModel.class);
	
	private SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
	
    /** Valores de los colores que se guardan en el campo COLOR */
    private static final String VALOR_COLOR_SEMAFORO_VERDE = "V";
    private static final String VALOR_COLOR_SEMAFORO_ROJO = "R";
    private static final String VALOR_COLOR_SEMAFORO_AMARILLO = "A";

    /** Valores ruta imagenes para colores */
    private static final String RUTA_IMAGEN_SEMAFORO_VERDE = "/img/circulo_verde.png";
    private static final String RUTA_IMAGEN_SEMAFORO_ROJO = "/img/circulo_rojo.png";
    private static final String RUTA_IMAGEN_SEMAFORO_AMARILLO = "/img/circulo_amarillo.png";
	
	/** Colección de objetos. */
	private List<DetalleConsultaReporteUtilizacionNngBloque> dataSource;

	/** Filtros de búsqueda. */
	private FiltroReportesUtilizacion filtros;

	/** Facade de Servicios. */
	private IReporteUtilizacionNoGeograficaNnService facade;

	/** Indica si hay que resetear la paginación. */
	private boolean resetPaginacion = true;
	
	public SolicitudReporteUtilizacionNngBloqueConsultaLazyModel() {
		dataSource = new ArrayList<DetalleConsultaReporteUtilizacionNngBloque>(1);
	}
	
	@Override
	public DetalleConsultaReporteUtilizacionNngBloque getRowData(String rowKey) {
		for (DetalleConsultaReporteUtilizacionNngBloque detalle : dataSource) {
			if (detalle.getConsecutivo().toString().equals(rowKey)) {
				return detalle;
			}
		}
		return null;
	}
	
	@Override
	public Object getRowKey(DetalleConsultaReporteUtilizacionNngBloque detalle) {
		return detalle.getConsecutivo().toString();
	}
	
	
	@Override
	public List<DetalleConsultaReporteUtilizacionNngBloque> load(int first, int pageSize, String sortField,
			SortOrder sortOrder, Map<String, Object> filters) {

		if (filtros == null || facade == null) {
			LOGGER.error("Error en la carga, el servicio o los filtros no se han definido.");
			return new ArrayList<DetalleConsultaReporteUtilizacionNngBloque>(1);
		}

		try {
			// Información de paginación. El resto de filtros
			// viene dado por el bean que instancia el objeto.
			filtros.setUsarPaginacion(true);
			// filtros.setResultadosPagina(pageSize);

			// Se saca la consulta del número de elementos para que se realice
			// independientemente de si
			// se está paginando, buscando o eliminando registros de la tabla, de forma que
			// el número de
			// elementos sea siempre el correcto y no pase que se queden páginas
			// inexistentes cuando se
			// eliminan registros.
			this.setRowCount(facade.findAllH3103NNGCount(filtros));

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

			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug(filtros.toString());
			}

			dataSource.clear();
			List<ArchivoTramiteH3> listArchivo = facade.findH3103NNG(filtros);
			for (ArchivoTramiteH3 arc : listArchivo) {
				dataSource.add(this.getDetalleSolicitud(arc));
			}

		} catch (Exception e) {
			LOGGER.error("Error inesperado: ", e);
			dataSource = new ArrayList<DetalleConsultaReporteUtilizacionNngBloque>(1);
		}

		return dataSource;
	}
	
	
	private DetalleConsultaReporteUtilizacionNngBloque getDetalleSolicitud(ArchivoTramiteH3 pArchivo) {
		DetalleConsultaReporteUtilizacionNngBloque detRu = new DetalleConsultaReporteUtilizacionNngBloque();
		
		detRu.setIdArchivo(pArchivo.getIdArchivo());
		detRu.setConsecutivo(pArchivo.getId().toString());
		detRu.setSolicitante(pArchivo.getProveedorSolicitante().getNombre());
		detRu.setEstatusEntrega(pArchivo.getEstatusEntrega().compareTo(BigDecimal.ZERO) == 0 ? "En Tiempo" : "Fuera de tiempo");
		detRu.setEstatusReporte(pArchivo.getEstatusValidacion().compareTo(BigDecimal.ZERO) == 0 ? "Entregado" : "Entregado con errores");
		
		detRu.setFechaPresentacion(formato.format(pArchivo.getFechaVentanilla()));
		detRu.setFechaRevision(formato.format(pArchivo.getFechaVerificacion()));
		detRu.setBimestre(pArchivo.getPeriodoReporte() != null ? pArchivo.getPeriodoReporte().toString() : "");
		detRu.setAnio(pArchivo.getAnioReporte() != null ? pArchivo.getAnioReporte().toString() : "");
		
		if (pArchivo.getEstatusValidacion().compareTo(BigDecimal.ZERO) == 1) {
			detRu.setSemaforo(getRutaImagenBandColor("R"));
        }
		else {
			detRu.setSemaforo(getRutaImagenBandColor("V"));
		}

		detRu.setFolioVE(pArchivo.getIdTramiteControl().toString());
		detRu.setSolicitud(pArchivo);
		
		List<Oficio> getOficiosBySolicitud = facade.getOficiosBySolicitud(pArchivo.getId());
		if(!getOficiosBySolicitud.isEmpty()) {
			detRu.setNumOficio(getOficiosBySolicitud.get(0).getNumOficio());	
		}
		detRu.setEstatusSolicitud(pArchivo.getEstadoSolicitud().getDescripcion());
		
		detRu.setFechaPrevencion(pArchivo.getFechaPrevencion() != null ? formato.format(pArchivo.getFechaPrevencion()) : "");
		detRu.setFechaRespuestaPrevencion(pArchivo.getFechaRespuestaPrevencion() != null ? formato.format(pArchivo.getFechaRespuestaPrevencion()) : "");
		
		detRu.setFechaSolicitudProrroga(pArchivo.getFechaSolicitudProrroga() != null ? formato.format(pArchivo.getFechaSolicitudProrroga()) : "" );
		detRu.setFechaRespuestaSolicitudProrroga(pArchivo.getFechaRespuestaProrroga() != null ? formato.format(pArchivo.getFechaRespuestaProrroga()) : "" );
		
		
		return detRu;
	}

	/** Resetea los valores de búsqueda. */
	public void clear() {
		resetPaginacion = true;
	}
	
	public String getRutaImagenBandColor(String color) {

		if (color.equalsIgnoreCase(VALOR_COLOR_SEMAFORO_VERDE)) {
			return RUTA_IMAGEN_SEMAFORO_VERDE;
		} else if (color.equalsIgnoreCase(VALOR_COLOR_SEMAFORO_AMARILLO)) {
			return RUTA_IMAGEN_SEMAFORO_AMARILLO;
		} else if (color.equalsIgnoreCase(VALOR_COLOR_SEMAFORO_ROJO)) {
			return RUTA_IMAGEN_SEMAFORO_ROJO;
		}

		return null;
	}

	public List<DetalleConsultaReporteUtilizacionNngBloque> getDataSource() {
		return dataSource;
	}

	public void setDataSource(List<DetalleConsultaReporteUtilizacionNngBloque> dataSource) {
		this.dataSource = dataSource;
	}

	public FiltroReportesUtilizacion getFiltros() {
		return filtros;
	}

	public void setFiltros(FiltroReportesUtilizacion filtros) {
		this.filtros = filtros;
	}

	public IReporteUtilizacionNoGeograficaNnService getFacade() {
		return facade;
	}

	public void setFacade(IReporteUtilizacionNoGeograficaNnService facade) {
		this.facade = facade;
	}

	public boolean isResetPaginacion() {
		return resetPaginacion;
	}

	public void setResetPaginacion(boolean resetPaginacion) {
		this.resetPaginacion = resetPaginacion;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	
}
