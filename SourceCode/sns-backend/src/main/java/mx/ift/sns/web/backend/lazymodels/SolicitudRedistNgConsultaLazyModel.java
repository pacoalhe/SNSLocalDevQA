package mx.ift.sns.web.backend.lazymodels;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesRedistNg;
import mx.ift.sns.modelo.ng.RedistribucionSolicitadaNg;
import mx.ift.sns.modelo.ng.SolicitudRedistribucionNg;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.ng.redistribucion.DetalleConsultaRedistNg;
import mx.ift.sns.web.backend.util.PaginatorUtil;

/**
 * Implementación LazyModel para consulta Lazy de Solicitudes de Redistribucion.
 */
public class SolicitudRedistNgConsultaLazyModel extends LazyDataModel<DetalleConsultaRedistNg> {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudRedistNgConsultaLazyModel.class);

    /** Colección de objetos. */
    private List<DetalleConsultaRedistNg> dataSource;

    /** Filtros de búsqueda. */
    private FiltroBusquedaSolicitudesRedistNg filtros;

    /** Parseador de fechas. */
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    /** Servicio. */
    private INumeracionGeograficaService service;

    /** Indica si hay que resetear la paginación. */
    private boolean resetPaginacion = true;

    /** Constructor. */
    public SolicitudRedistNgConsultaLazyModel() {
        dataSource = new ArrayList<DetalleConsultaRedistNg>(1);
    }

    @Override
    public DetalleConsultaRedistNg getRowData(String rowKey) {
        for (DetalleConsultaRedistNg det : dataSource) {
            if (det.getConsecutivo().equals(rowKey)) {
                return det;
            }
        }
        return null;
    }

    @Override
    public Object getRowKey(DetalleConsultaRedistNg det) {
        return det.getConsecutivo();
    }

    @Override
    public List<DetalleConsultaRedistNg> load(int first, int pageSize, String sortField, SortOrder sortOrder,
            Map<String, Object> filters) {

        if (filtros == null || service == null) {
            LOGGER.error("Error en la carga, el servicio o los filtros no se han definido.");
            return new ArrayList<DetalleConsultaRedistNg>(1);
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
            this.setRowCount(service.findAllSolicitudesRedistribucionCount(filtros));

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
            List<SolicitudRedistribucionNg> listaSolicitudes = service.findAllSolicitudesRedistribucion(filtros);
            for (SolicitudRedistribucionNg pSolicitud : listaSolicitudes) {
                dataSource.add(this.getDetalleRedistribucion(pSolicitud));
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            dataSource = new ArrayList<DetalleConsultaRedistNg>(1);
        }

        return dataSource;
    }

    /**
     * Crea un objeto DetalleConsultaRedistNg con la información de la Solicitud de Redistribución dada.
     * @param pSolicitud Información de la Solicitud de Redistribución.
     * @return Objeto DetalleConsultaRedistNg con la información relevante para la tabla.
     */
    private DetalleConsultaRedistNg getDetalleRedistribucion(SolicitudRedistribucionNg pSolicitud) {
        DetalleConsultaRedistNg det = new DetalleConsultaRedistNg();
        det.setConsecutivo(pSolicitud.getId().toString());
        det.setEstatus(pSolicitud.getEstadoSolicitud().getDescripcion());
        det.setNumOficio(pSolicitud.getNumOficioSolicitante());
        det.setCancelarDisponible(!pSolicitud.getEstadoSolicitud().getCodigo()
                .equals(EstadoSolicitud.SOLICITUD_CANCELADA));
        det.setFechaSolicitud(FechasUtils.fechaToString(pSolicitud.getFechaSolicitud()));
        det.setFechaRedist(FechasUtils.fechaToString(pSolicitud.getFechaAsignacion()));
        det.setIdTramiteControl(pSolicitud.getIdTramiteControl());
        det.setSolicitante(pSolicitud.getProveedorSolicitante().getNombre());

        if (pSolicitud.getCalculoSolicitudSemaforo() != null) {
	            det.setSemaforo(pSolicitud.getCalculoSolicitudSemaforo().getRutaImagenBandColor());
	        det.setSolicitud(pSolicitud);
        }

        if (pSolicitud.getFechaPrevencion() != null) {
        	det.setFechaPrevencion(sdf.format(pSolicitud.getFechaPrevencion()));
        }
        if (pSolicitud.getFechaRespuestaPrevencion() != null) {
        	det.setFechaRespuestaPrevencion(sdf.format(pSolicitud.getFechaRespuestaPrevencion()));
        }
        if (pSolicitud.getFechaSolicitudProrroga() != null) {
        	det.setFechaSolicitudProrroga(sdf.format(pSolicitud.getFechaSolicitudProrroga()));
        }
        if (pSolicitud.getFechaRespuestaProrroga() != null) {
        	det.setFechaRespuestaSolicitudProrroga(sdf.format(pSolicitud.getFechaRespuestaProrroga()));
        }
        if (pSolicitud.getFechaDesistimiento() != null) {
        	det.setFechaDesistimiento(sdf.format(pSolicitud.getFechaDesistimiento()));
        }
        if (pSolicitud.getFechaNegativa() != null) {
        	det.setFechaNegativa(sdf.format(pSolicitud.getFechaNegativa()));
        }

        if (pSolicitud.getRedistribucionesSolicitadas() != null) {
            boolean multiples = false;
            Date fecha = null;
            for (RedistribucionSolicitadaNg libSol : pSolicitud.getRedistribucionesSolicitadas()) {
                if (fecha == null) {
                    fecha = libSol.getFechaImplementacion();
                } else {
                    if (fecha.compareTo(libSol.getFechaImplementacion()) != 0) {
                        multiples = true;
                        break;
                    }
                }
            }
            if (multiples) {
            	det.setFechaImplementacion("Múltiples");
            } else {
            	det.setFechaImplementacion(FechasUtils.fechaToString(fecha));
            }
        }

        if (pSolicitud.getOficios() != null && !pSolicitud.getOficios().isEmpty()) {
        	boolean multiples = false;
            String tipoOficioId = null;
            String tipoOficio = null;
            for (Oficio of : pSolicitud.getOficios()) {

            	//Filtramos los oficios que no son los que se ocupan en la busqueda
            	//ya que en la tabla de CAT_TIPO_DESTINATARIO hay de todo
            	if (of.getTipoDestinatario().getEsFiltroBusqueda() == null) {
            		continue;
            	}
            	
                if (tipoOficioId == null) {
                	tipoOficioId = of.getTipoDestinatario().getCdg();
                	tipoOficio = of.getTipoDestinatario().getDescripcion();
                } else {
                    if (!tipoOficioId.equalsIgnoreCase(of.getTipoDestinatario().getCdg())) {
                        multiples = true;
                        break;
                    }
                }
            }
            if (multiples) {
            	det.setTipoOficio("Múltiples");
            } else if (!multiples && tipoOficio != null) {
            	det.setTipoOficio(tipoOficio);
            }
        }

        return det;
    }

    /** Resetea los valores de búsqueda. */
    public void clear() {
        resetPaginacion = true;
    }

    // GETTERS & SETTERS

    /**
     * Asocia los filtros que se usarán en las búsquedas.
     * @param filtros FiltroBusquedaSolicitudesRedistNg
     */
    public void setFiltros(FiltroBusquedaSolicitudesRedistNg filtros) {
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
