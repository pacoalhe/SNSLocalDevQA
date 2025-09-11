package mx.ift.sns.web.backend.lazymodels;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import mx.ift.sns.modelo.cpsi.LiberacionSolicitadaCpsi;
import mx.ift.sns.modelo.cpsi.SolicitudLiberacionCpsi;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesCPSI;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.cpsi.ICodigoCPSIFacade;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.cpsi.liberacion.DetalleConsultaLiberacionCpsi;
import mx.ift.sns.web.backend.util.PaginatorUtil;

import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementación LazyModel para consulta Lazy de Solicitudes de Liberación CPSI.
 */
public class SolicitudLiberacionCpsiConsultaLazyModel extends LazyDataModel<DetalleConsultaLiberacionCpsi> {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudLiberacionCpsiConsultaLazyModel.class);

    /** Colección de objetos. */
    private List<DetalleConsultaLiberacionCpsi> dataSource;

    /** Filtros de búsqueda. */
    private FiltroBusquedaSolicitudesCPSI filtros;

    /** Facade de Servicios. */
    private ICodigoCPSIFacade facade;

    /** Indica si hay que resetear la paginación. */
    private boolean resetPaginacion = true;

    /** Parseador de fechas. */
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");


    /** Constructor. */
    public SolicitudLiberacionCpsiConsultaLazyModel() {
        dataSource = new ArrayList<DetalleConsultaLiberacionCpsi>(1);
    }

    @Override
    public DetalleConsultaLiberacionCpsi getRowData(String rowKey) {
        for (DetalleConsultaLiberacionCpsi detalle : dataSource) {
            if (detalle.getConsecutivo().toString().equals(rowKey)) {
                return detalle;
            }
        }
        return null;
    }

    @Override
    public Object getRowKey(DetalleConsultaLiberacionCpsi detalle) {
        return detalle.getConsecutivo().toString();
    }

    @Override
    public List<DetalleConsultaLiberacionCpsi> load(int first, int pageSize, String sortField, SortOrder sortOrder,
            Map<String, Object> filters) {

        if (filtros == null || facade == null) {
            LOGGER.error("Error en la carga, el servicio o los filtros no se han definido.");
            return new ArrayList<DetalleConsultaLiberacionCpsi>(1);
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
            this.setRowCount(facade.findAllSolicitudesLiberacionCount(filtros));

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
            List<SolicitudLiberacionCpsi> listaSolicitudes = facade.findAllSolicitudesLiberacion(filtros);
            for (SolicitudLiberacionCpsi sol : listaSolicitudes) {
                dataSource.add(this.getDetalleSolicitud(sol));
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            dataSource = new ArrayList<DetalleConsultaLiberacionCpsi>(1);
        }

        return dataSource;
    }

    /**
     * Genera las clases DetalleConsultaLiberacionCpsn con la información de las solicitudes de Liberación CPSN
     * encontradas.
     * @param pSolicitud Información de la Solicitud.
     * @return DetalleConsultaLiberacionCpsn
     */
    private DetalleConsultaLiberacionCpsi getDetalleSolicitud(SolicitudLiberacionCpsi pSolicitud) {
        DetalleConsultaLiberacionCpsi detLib = new DetalleConsultaLiberacionCpsi();
        detLib.setConsecutivo(pSolicitud.getId().toString());
        detLib.setEstatus(pSolicitud.getEstadoSolicitud().getDescripcion());
        detLib.setNumOficio(pSolicitud.getNumOficioSolicitante());
        detLib.setCancelarDisponible(!pSolicitud.getEstadoSolicitud().getCodigo()
                .equals(EstadoSolicitud.SOLICITUD_CANCELADA));
        detLib.setFechaSolicitud(FechasUtils.fechaToString(pSolicitud.getFechaSolicitud()));
        detLib.setFechaLiberacion(FechasUtils.fechaToString(pSolicitud.getFechaAsignacion()));
        detLib.setSolicitud(pSolicitud);
        
        if (pSolicitud.getProveedorSolicitante() != null) {
            detLib.setSolicitante(pSolicitud.getProveedorSolicitante().getNombre());
        }
        if (pSolicitud.getIdTramiteControl() != null) {
        	detLib.setFolioVE(pSolicitud.getIdTramiteControl().toString());
        }
        if (pSolicitud.getCalculoSolicitudSemaforo() != null) {
        	detLib.setSemaforo(pSolicitud.getCalculoSolicitudSemaforo().getRutaImagenBandColor());
        }
        if (pSolicitud.getFechaPrevencion() != null) {
        	detLib.setFechaPrevencion(sdf.format(pSolicitud.getFechaPrevencion()));
        }
        if (pSolicitud.getFechaRespuestaPrevencion() != null) {
        	detLib.setFechaRespuestaPrevencion(sdf.format(pSolicitud.getFechaRespuestaPrevencion()));
        }
        if (pSolicitud.getFechaSolicitudProrroga() != null) {
        	detLib.setFechaSolicitudProrroga(sdf.format(pSolicitud.getFechaSolicitudProrroga()));
        }
        if (pSolicitud.getFechaRespuestaProrroga() != null) {
        	detLib.setFechaRespuestaSolicitudProrroga(sdf.format(pSolicitud.getFechaRespuestaProrroga()));
        }
        if (pSolicitud.getFechaDesistimiento() != null) {
        	detLib.setFechaDesistimiento(sdf.format(pSolicitud.getFechaDesistimiento()));
        }
        if (pSolicitud.getFechaNegativa() != null) {
        	detLib.setFechaNegativa(sdf.format(pSolicitud.getFechaNegativa()));
        }

        if (pSolicitud.getLiberacionesSolicitadas() != null) {
            boolean multiples = false;
            Date fecha = null;
            for (LiberacionSolicitadaCpsi libSol : pSolicitud.getLiberacionesSolicitadas()) {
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
                detLib.setFechaImplementacion("Múltiples");
            } else {
                detLib.setFechaImplementacion(FechasUtils.fechaToString(fecha));
            }
        }

        if (pSolicitud.getLiberacionesSolicitadas() != null) {
            boolean multiples = false;
            Date fecha = null;
            for (LiberacionSolicitadaCpsi libSol : pSolicitud.getLiberacionesSolicitadas()) {
                if (fecha == null) {
                    fecha = libSol.getFechaFinCuarentena();
                } else {
                    if (fecha.compareTo(libSol.getFechaFinCuarentena()) != 0) {
                        multiples = true;
                        break;
                    }
                }
            }
            if (multiples) {
                detLib.setFechaFinReserva("Múltiples");
            } else {
                detLib.setFechaFinReserva(FechasUtils.fechaToString(fecha));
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
            	detLib.setTipoOficio("Múltiples");
            } else if (!multiples && tipoOficio != null) {
            	detLib.setTipoOficio(tipoOficio);
            }
        }

        return detLib;
    }

    /** Resetea los valores de búsqueda. */
    public void clear() {
        resetPaginacion = true;
    }

    // GETTERS & SETTERS

    /**
     * Filtros de búsqueda.
     * @param filtros FiltroBusquedaSolicitudesCPSI
     */
    public void setFiltros(FiltroBusquedaSolicitudesCPSI filtros) {
        this.filtros = filtros;
    }

    /**
     * Asocia el servicio que se usarán en las búsquedas.
     * @param facade INumeracionGeograficaService
     */
    public void setFacade(ICodigoCPSIFacade facade) {
        this.facade = facade;
    }
}
