package mx.ift.sns.web.backend.lazymodels;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesClavesServicio;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.claveser.DetalleConsultaClaveServicioNng;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.util.PaginatorUtil;

/**
 * Implementación LazyModel para consulta Lazy de Solicitudes de Clave Servicio no Geografica.
 */
public class SolicitudClaveServicioNngLazyModel extends LazyDataModel<DetalleConsultaClaveServicioNng> {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudClaveServicioNngLazyModel.class);

    /** Colección de objetos. */
    private List<DetalleConsultaClaveServicioNng> dataSource;

    /** Identificador del Componente JSF de mensajes asociado a las búsquedas. */
    private String messagesId = null;

    /** Filtros de búsqueda. */
    private FiltroBusquedaSolicitudesClavesServicio filtros;
    
    /** Parseador de fechas. */
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    /** Servicio. */
    private INumeracionNoGeograficaFacade facade;

    /** Indica si hay que resetear la paginación. */
    private boolean resetPaginacion = true;

    /** Constructor. */
    public SolicitudClaveServicioNngLazyModel() {
        dataSource = new ArrayList<DetalleConsultaClaveServicioNng>(1);
    }

    @Override
    public DetalleConsultaClaveServicioNng getRowData(String rowKey) {
        for (DetalleConsultaClaveServicioNng detalle : dataSource) {
            if (detalle.getSolicitud().getId().toString().equals(rowKey)) {
                return detalle;
            }
        }
        return null;
    }

    @Override
    public Object getRowKey(DetalleConsultaClaveServicioNng detalle) {
        return detalle.getSolicitud().getId().toString();
    }

    @Override
    public List<DetalleConsultaClaveServicioNng> load(int first, int pageSize, String sortField, SortOrder sortOrder,
            Map<String, Object> filters) {

        if (filtros == null || facade == null) {
            LOGGER.error("Error en la carga, el servicio o los filtros no se han definido.");
            return new ArrayList<DetalleConsultaClaveServicioNng>(1);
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
            this.setRowCount(facade.findAllSolicitudesClaveServicioCount(filtros));

            if (resetPaginacion) {
                filtros.setNumeroPagina(0);
                resetPaginacion = false;
            } else {
                // Se establece la página a mostrar dependiendo de los elementos totales, el primer elemento
                // a mostrar y el número de elementos por página.
                filtros.setNumeroPagina(PaginatorUtil.getPagina(this.getRowCount(),
                        first, filtros.getResultadosPagina()));
            }

            dataSource.clear();

            // Búsqueda con paginación
            List<SolicitudClaveServicioNng> listaSolicitudes = facade.findAllSolicitudesClaveServicio(filtros);
            for (SolicitudClaveServicioNng sol : listaSolicitudes) {
                dataSource.add(this.getDetalleSolicitud(sol));
            }

            if (LOGGER.isDebugEnabled()) {
                StringBuffer trace = new StringBuffer("Paginando, ");
                trace.append("First(").append(first).append("), ");
                trace.append("PageSize(").append(pageSize).append("), ");
                trace.append("Filters: ").append(filtros.toString());
                LOGGER.debug(trace.toString());
            }

            // Indicaciones si no hay resultados
            if (dataSource.isEmpty() && (!StringUtils.isEmpty(messagesId))) {
                MensajesBean.addInfoMsg(messagesId, "No se han encontrado resultados para la búsqueda indicada");
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado: ", e);
            MensajesBean.addErrorMsg(messagesId, Errores.ERROR_0004);
            dataSource = new ArrayList<DetalleConsultaClaveServicioNng>(1);
        }

        return dataSource;
    }

    /**
     * Obtiene el detalle.
     * @param sol solicitud
     * @return DetalleConsultaAsignacion
     */
    private DetalleConsultaClaveServicioNng getDetalleSolicitud(SolicitudClaveServicioNng pSolicitud) {

        DetalleConsultaClaveServicioNng detSol = new DetalleConsultaClaveServicioNng();
        detSol.setConsecutivo(pSolicitud.getId().toString());
        detSol.setIdTramiteControl(pSolicitud.getIdTramiteControl());
        detSol.setClaveServicio(pSolicitud.getClaveSolicitada() != null ? String.valueOf(pSolicitud.getClaveSolicitada().getCodigo()) : "");
        detSol.setSolicitante(pSolicitud.getProveedorSolicitante().getNombre());
        detSol.setFechaSolicitud(FechasUtils.fechaToString(pSolicitud.getFechaSolicitud()));
        detSol.setNumOficio(pSolicitud.getNumOficioSolicitante());
        detSol.setVisibleWeb(pSolicitud.getClaveSolicitada() != null ? (pSolicitud.getClaveSolicitada().getVisibleWeb() ? "Sí" : "No") : "");
        detSol.setEstatusSolicitud(pSolicitud.getEstadoSolicitud().getDescripcion());
        detSol.setSolicitud(pSolicitud);
        detSol.setCancelarDisponible(!pSolicitud.getEstadoSolicitud().getCodigo()
                .equals(EstadoSolicitud.SOLICITUD_CANCELADA));
        detSol.setEstatus(pSolicitud.getClaveSolicitada().getEstatus().getDescripcion());

        if (pSolicitud.getCalculoSolicitudSemaforo() != null) {
        	detSol.setSemaforo(pSolicitud.getCalculoSolicitudSemaforo().getRutaImagenBandColor());
        }
        if (pSolicitud.getFechaPrevencion() != null) {
        	detSol.setFechaPrevencion(sdf.format(pSolicitud.getFechaPrevencion()));
        }
        if (pSolicitud.getFechaRespuestaPrevencion() != null) {
        	detSol.setFechaRespuestaPrevencion(sdf.format(pSolicitud.getFechaRespuestaPrevencion()));
        }
        if (pSolicitud.getFechaSolicitudProrroga() != null) {
        	detSol.setFechaSolicitudProrroga(sdf.format(pSolicitud.getFechaSolicitudProrroga()));
        }
        if (pSolicitud.getFechaRespuestaProrroga() != null) {
        	detSol.setFechaRespuestaSolicitudProrroga(sdf.format(pSolicitud.getFechaRespuestaProrroga()));
        }
        if (pSolicitud.getFechaDesistimiento() != null) {
        	detSol.setFechaDesistimiento(sdf.format(pSolicitud.getFechaDesistimiento()));
        }
        if (pSolicitud.getFechaNegativa() != null) {
        	detSol.setFechaNegativa(sdf.format(pSolicitud.getFechaNegativa()));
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
            	detSol.setTipoOficio("Múltiples");
            } else if (!multiples && tipoOficio != null) {
            	detSol.setTipoOficio(tipoOficio);
            }
        }
 
        return detSol;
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
    public void setFiltros(FiltroBusquedaSolicitudesClavesServicio filtros) {
        this.filtros = filtros;
    }

    /**
     * Asocia el servicio que se usarán en las búsquedas.
     * @param facade INumeracionGeograficaService
     */
    public void setService(INumeracionNoGeograficaFacade facade) {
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
    public INumeracionNoGeograficaFacade getFacade() {
        return facade;
    }

    /**
     * @param facade the facade to set
     */
    public void setFacade(INumeracionNoGeograficaFacade facade) {
        this.facade = facade;
    }
}
